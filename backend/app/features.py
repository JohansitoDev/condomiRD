import calendar
import hashlib
import hmac
import json
import os
import secrets
import sqlite3
import time
import urllib.error
import urllib.parse
import urllib.request
import uuid
from contextlib import AbstractContextManager
from datetime import date, datetime, timedelta, timezone
from decimal import Decimal, InvalidOperation, ROUND_HALF_UP
from pathlib import Path
from typing import Callable, Literal

from fastapi import APIRouter, Depends, File, Form, Header, HTTPException, Request, UploadFile, status
from fastapi.responses import FileResponse
from pydantic import BaseModel, Field

UPLOAD_DIRECTORY = Path(os.getenv("CONDO_UPLOAD_DIR", Path(__file__).parent.parent / "uploads"))
MAX_IMAGE_BYTES = 5 * 1024 * 1024
DOMINICAN_TIME = timezone(timedelta(hours=-4))
IMAGE_TYPES = {
    "image/jpeg": ".jpg",
    "image/png": ".png",
    "image/webp": ".webp",
}


class PaymentInput(BaseModel):
    period: str = Field(pattern=r"^\d{4}-(0[1-9]|1[0-2])$")
    method: Literal["card", "transfer"]


class VisitInput(BaseModel):
    visitor_name: str = Field(min_length=2, max_length=100)
    scheduled_at: datetime
    vehicle_plate: str | None = Field(default=None, max_length=20)
    parking_space: str | None = Field(default=None, max_length=60)


class IssueStatusInput(BaseModel):
    status: Literal["open", "in_progress", "resolved"]


class ProfileInput(BaseModel):
    full_name: str = Field(min_length=2, max_length=100)


class ChatMessageInput(BaseModel):
    body: str = Field(min_length=1, max_length=2000)


class CommunityChatInput(BaseModel):
    kind: Literal["security", "delivery"]
    message: str = Field(min_length=1, max_length=2000)
    delivery_person_name: str | None = Field(default=None, max_length=100)
    delivery_company: str | None = Field(default=None, max_length=100)
    tower: str | None = Field(default=None, max_length=50)
    floor: str | None = Field(default=None, max_length=30)


def create_feature_router(
    database: Callable[[], AbstractContextManager[sqlite3.Connection]],
    authenticated_resident: Callable,
) -> APIRouter:
    router = APIRouter()

    def require_role(*allowed_roles: str):
        def dependency(resident: sqlite3.Row = Depends(authenticated_resident)) -> sqlite3.Row:
            if resident["role"] not in allowed_roles:
                raise HTTPException(status_code=status.HTTP_403_FORBIDDEN, detail="No tienes permiso para esta acción")
            return resident

        return dependency

    def now_iso() -> str:
        return datetime.now(timezone.utc).isoformat()

    def image_file(photo: UploadFile | None) -> str | None:
        if photo is None:
            return None
        extension = IMAGE_TYPES.get(photo.content_type or "")
        if extension is None:
            raise HTTPException(status_code=415, detail="La foto debe ser JPG, PNG o WebP")
        return extension

    async def save_image(photo: UploadFile | None) -> str | None:
        extension = image_file(photo)
        if photo is None or extension is None:
            return None
        contents = await photo.read(MAX_IMAGE_BYTES + 1)
        if not contents:
            raise HTTPException(status_code=400, detail="El archivo de foto está vacío")
        if len(contents) > MAX_IMAGE_BYTES:
            raise HTTPException(status_code=413, detail="La foto no puede superar 5 MB")
        is_jpeg = contents.startswith(b"\xff\xd8\xff")
        is_png = contents.startswith(b"\x89PNG\r\n\x1a\n")
        is_webp = contents.startswith(b"RIFF") and contents[8:12] == b"WEBP"
        if not ((extension == ".jpg" and is_jpeg) or (extension == ".png" and is_png) or (extension == ".webp" and is_webp)):
            raise HTTPException(status_code=415, detail="El contenido no coincide con el tipo de imagen declarado")
        UPLOAD_DIRECTORY.mkdir(parents=True, exist_ok=True)
        filename = f"{uuid.uuid4().hex}{extension}"
        (UPLOAD_DIRECTORY / filename).write_bytes(contents)
        return filename

    def money_to_cents() -> int:
        configured_amount = os.getenv("MAINTENANCE_FEE_DOP")
        if not configured_amount:
            raise HTTPException(
                status_code=503,
                detail="Los pagos están desactivados hasta configurar MAINTENANCE_FEE_DOP.",
            )
        try:
            amount = Decimal(configured_amount)
        except InvalidOperation:
            raise HTTPException(status_code=500, detail="MAINTENANCE_FEE_DOP debe ser un monto numérico")
        cents = int((amount * 100).quantize(Decimal("1"), rounding=ROUND_HALF_UP))
        if cents <= 0:
            raise HTTPException(status_code=500, detail="MAINTENANCE_FEE_DOP debe ser mayor que cero")
        return cents

    def payment_dict(row: sqlite3.Row) -> dict:
        return {
            "id": row["id"],
            "period": row["period"],
            "amount_cents": row["amount_cents"],
            "currency": row["currency"],
            "method": row["method"],
            "status": row["status"],
            "receipt_code": row["receipt_code"],
            "checkout_url": row["checkout_url"],
            "created_at": row["created_at"],
            "paid_at": row["paid_at"],
        }

    def issue_dict(row: sqlite3.Row) -> dict:
        return {
            "id": row["id"],
            "resident_id": row["resident_id"],
            "title": row["title"],
            "details": row["details"],
            "status": row["status"],
            "has_photo": row["photo_file"] is not None,
            "created_at": row["created_at"],
            "updated_at": row["updated_at"],
        }

    def package_dict(row: sqlite3.Row) -> dict:
        return {
            "id": row["id"],
            "resident_id": row["resident_id"],
            "resident_name": row["full_name"],
            "apartment": row["apartment"],
            "description": row["description"],
            "status": row["status"],
            "has_photo": row["photo_file"] is not None,
            "created_at": row["created_at"],
            "received_at": row["received_at"],
        }

    def rental_dict(row: sqlite3.Row) -> dict:
        return {
            "id": row["id"],
            "owner_id": row["owner_id"],
            "owner_name": row["owner_name"],
            "apartment": row["apartment"],
            "title": row["title"],
            "description": row["description"],
            "monthly_price_cents": row["monthly_price_cents"],
            "has_photo": row["photo_file"] is not None,
            "status": row["status"],
            "created_at": row["created_at"],
        }

    def add_notification(db: sqlite3.Connection, resident_id: int, title: str, body: str) -> None:
        db.execute(
            "INSERT INTO notifications (resident_id, title, body, created_at) VALUES (?, ?, ?, ?)",
            (resident_id, title, body, now_iso()),
        )
        tokens = db.execute(
            "SELECT token FROM push_tokens WHERE resident_id = ?",
            (resident_id,),
        ).fetchall()
        if tokens:
            from .push import send_push

            send_push([row["token"] for row in tokens], title, body)

    def create_stripe_checkout(payment_id: int, resident_id: int, amount_cents: int, period: str) -> dict:
        secret_key = os.getenv("STRIPE_SECRET_KEY")
        success_url = os.getenv("STRIPE_SUCCESS_URL")
        cancel_url = os.getenv("STRIPE_CANCEL_URL")
        webhook_secret = os.getenv("STRIPE_WEBHOOK_SECRET")
        if not all((secret_key, success_url, cancel_url, webhook_secret)):
            raise HTTPException(
                status_code=503,
                detail="Stripe requiere STRIPE_SECRET_KEY, STRIPE_SUCCESS_URL, STRIPE_CANCEL_URL y STRIPE_WEBHOOK_SECRET.",
            )
        fields = {
            "mode": "payment",
            "success_url": success_url,
            "cancel_url": cancel_url,
            "client_reference_id": str(payment_id),
            "line_items[0][price_data][currency]": "dop",
            "line_items[0][price_data][unit_amount]": str(amount_cents),
            "line_items[0][price_data][product_data][name]": f"Mantenimiento {period}",
            "line_items[0][quantity]": "1",
            "metadata[payment_id]": str(payment_id),
            "metadata[resident_id]": str(resident_id),
        }
        request = urllib.request.Request(
            "https://api.stripe.com/v1/checkout/sessions",
            data=urllib.parse.urlencode(fields).encode(),
            headers={
                "Authorization": f"Bearer {secret_key}",
                "Content-Type": "application/x-www-form-urlencoded",
            },
            method="POST",
        )
        try:
            with urllib.request.urlopen(request, timeout=20) as response:
                return json.loads(response.read())
        except urllib.error.HTTPError as error:
            detail = error.read().decode("utf-8", errors="replace")[:300]
            raise HTTPException(status_code=502, detail=f"Stripe rechazó la solicitud: {detail}")
        except urllib.error.URLError as error:
            raise HTTPException(status_code=502, detail=f"No se pudo conectar con Stripe: {error.reason}")

    def verify_stripe_signature(payload: bytes, signature_header: str | None) -> bool:
        secret = os.getenv("STRIPE_WEBHOOK_SECRET")
        if not secret or not signature_header:
            return False
        parts = {}
        for item in signature_header.split(","):
            key, separator, value = item.partition("=")
            if separator:
                parts.setdefault(key, []).append(value)
        timestamps = parts.get("t", [])
        signatures = parts.get("v1", [])
        if not timestamps or not signatures:
            return False
        try:
            timestamp = int(timestamps[0])
        except ValueError:
            return False
        if abs(time.time() - timestamp) > 300:
            return False
        signed_payload = timestamps[0].encode() + b"." + payload
        expected = hmac.new(secret.encode(), signed_payload, hashlib.sha256).hexdigest()
        return any(hmac.compare_digest(expected, signature) for signature in signatures)

    @router.get("/payments/config")
    def payment_config(_: sqlite3.Row = Depends(authenticated_resident)) -> dict:
        fee_configured = bool(os.getenv("MAINTENANCE_FEE_DOP"))
        stripe_configured = all(
            os.getenv(key)
            for key in ("STRIPE_SECRET_KEY", "STRIPE_SUCCESS_URL", "STRIPE_CANCEL_URL", "STRIPE_WEBHOOK_SECRET")
        )
        return {
            "currency": "DOP",
            "fee_configured": fee_configured,
            "fee_cents": money_to_cents() if fee_configured else None,
            "card_enabled": fee_configured and stripe_configured,
            "transfer_enabled": fee_configured,
        }

    @router.get("/payments/maintenance-status")
    def maintenance_status(resident: sqlite3.Row = Depends(require_role("resident", "admin"))) -> dict:
        fee_configured = bool(os.getenv("MAINTENANCE_FEE_DOP"))
        now = datetime.now(DOMINICAN_TIME).date()
        due_day = min(max(int(os.getenv("MAINTENANCE_DUE_DAY", "5")), 1), calendar.monthrange(now.year, now.month)[1])
        due_date = date(now.year, now.month, due_day)
        period = now.strftime("%Y-%m")
        with database() as db:
            paid = db.execute(
                "SELECT 1 FROM payments WHERE resident_id = ? AND period = ? AND status = 'paid'",
                (resident["id"], period),
            ).fetchone()
        days_remaining = (due_date - now).days
        reminder_due = paid is None and 0 <= days_remaining <= 3
        if reminder_due:
            title = "Mantenimiento próximo a vencer"
            body = f"El mantenimiento de {period} vence el {due_date.isoformat()}."
            with database() as db:
                already_notified = db.execute(
                    """SELECT 1 FROM notifications
                       WHERE resident_id = ? AND title = ? AND body = ? AND substr(created_at, 1, 10) = ?""",
                    (resident["id"], title, body, now.isoformat()),
                ).fetchone()
                if already_notified is None:
                    add_notification(db, resident["id"], title, body)
        return {
            "period": period,
            "due_date": due_date.isoformat(),
            "days_remaining": days_remaining,
            "reminder_due": reminder_due,
            "paid": paid is not None,
            "fee_configured": fee_configured,
            "currency": "DOP",
        }

    @router.get("/payments")
    def list_payments(resident: sqlite3.Row = Depends(require_role("resident", "admin"))) -> list[dict]:
        with database() as db:
            rows = db.execute(
                "SELECT * FROM payments WHERE resident_id = ? ORDER BY created_at DESC",
                (resident["id"],),
            ).fetchall()
        return [payment_dict(row) for row in rows]

    @router.post("/payments", status_code=status.HTTP_201_CREATED)
    def create_payment(payload: PaymentInput, resident: sqlite3.Row = Depends(require_role("resident", "admin"))) -> dict:
        amount_cents = money_to_cents()
        if payload.method == "card" and not all(
            os.getenv(key)
            for key in ("STRIPE_SECRET_KEY", "STRIPE_SUCCESS_URL", "STRIPE_CANCEL_URL", "STRIPE_WEBHOOK_SECRET")
        ):
            raise HTTPException(
                status_code=503,
                detail="El pago con tarjeta se habilitará al configurar Stripe.",
            )
        with database() as db:
            existing = db.execute(
                "SELECT * FROM payments WHERE resident_id = ? AND period = ? AND status = 'paid'",
                (resident["id"], payload.period),
            ).fetchone()
            if existing is not None:
                raise HTTPException(status_code=409, detail="Este período ya está pagado")
            pending = db.execute(
                "SELECT * FROM payments WHERE resident_id = ? AND period = ? AND status = 'pending'",
                (resident["id"], payload.period),
            ).fetchone()
            if pending is not None:
                if pending["method"] != payload.method:
                    raise HTTPException(status_code=409, detail="Ya existe un pago pendiente para este período")
                return payment_dict(pending)
            cursor = db.execute(
                """INSERT INTO payments (resident_id, period, amount_cents, currency, method, created_at)
                   VALUES (?, ?, ?, 'dop', ?, ?)""",
                (resident["id"], payload.period, amount_cents, payload.method, now_iso()),
            )
            payment_id = cursor.lastrowid
        if payload.method == "card":
            try:
                checkout = create_stripe_checkout(payment_id, resident["id"], amount_cents, payload.period)
            except HTTPException:
                with database() as db:
                    db.execute("DELETE FROM payments WHERE id = ? AND status = 'pending'", (payment_id,))
                raise
            with database() as db:
                db.execute(
                    "UPDATE payments SET stripe_session_id = ?, checkout_url = ? WHERE id = ?",
                    (checkout["id"], checkout["url"], payment_id),
                )
        with database() as db:
            row = db.execute("SELECT * FROM payments WHERE id = ?", (payment_id,)).fetchone()
        return payment_dict(row)

    @router.get("/payments/{payment_id}/receipt")
    def get_receipt(
        payment_id: int,
        resident: sqlite3.Row = Depends(authenticated_resident),
    ) -> dict:
        with database() as db:
            payment = db.execute("SELECT * FROM payments WHERE id = ?", (payment_id,)).fetchone()
        if payment is None:
            raise HTTPException(status_code=404, detail="Pago no encontrado")
        if payment["resident_id"] != resident["id"] and resident["role"] != "admin":
            raise HTTPException(status_code=403, detail="No puedes ver este recibo")
        if payment["status"] != "paid":
            raise HTTPException(status_code=409, detail="El recibo estará disponible cuando se confirme el pago")
        return {
            "receipt_code": payment["receipt_code"],
            "period": payment["period"],
            "amount_cents": payment["amount_cents"],
            "currency": payment["currency"],
            "paid_at": payment["paid_at"],
        }

    @router.get("/admin/payments")
    def admin_payments(_: sqlite3.Row = Depends(require_role("admin"))) -> list[dict]:
        with database() as db:
            rows = db.execute(
                """SELECT payments.*, residents.full_name, residents.apartment
                   FROM payments JOIN residents ON residents.id = payments.resident_id
                   ORDER BY payments.created_at DESC"""
            ).fetchall()
        return [
            {**payment_dict(row), "resident_name": row["full_name"], "apartment": row["apartment"]}
            for row in rows
        ]

    @router.post("/admin/payments/{payment_id}/confirm")
    def confirm_transfer(payment_id: int, admin: sqlite3.Row = Depends(require_role("admin"))) -> dict:
        with database() as db:
            payment = db.execute("SELECT * FROM payments WHERE id = ?", (payment_id,)).fetchone()
            if payment is None:
                raise HTTPException(status_code=404, detail="Pago no encontrado")
            if payment["status"] == "paid":
                return payment_dict(payment)
            if payment["method"] != "transfer":
                raise HTTPException(status_code=409, detail="Los pagos con tarjeta se confirman mediante Stripe")
            receipt_code = f"CON-{datetime.now().year}-{secrets.token_hex(4).upper()}"
            paid_at = now_iso()
            db.execute(
                "UPDATE payments SET status = 'paid', receipt_code = ?, paid_at = ? WHERE id = ?",
                (receipt_code, paid_at, payment_id),
            )
            add_notification(
                db,
                payment["resident_id"],
                "Pago confirmado",
                f"El mantenimiento de {payment['period']} fue confirmado. Recibo: {receipt_code}",
            )
            updated = db.execute("SELECT * FROM payments WHERE id = ?", (payment_id,)).fetchone()
        return payment_dict(updated)

    @router.post("/payments/stripe/webhook")
    async def stripe_webhook(
        request: Request,
        stripe_signature: str | None = Header(default=None, alias="Stripe-Signature"),
    ) -> dict:
        payload = await request.body()
        if not verify_stripe_signature(payload, stripe_signature):
            raise HTTPException(status_code=400, detail="Firma Stripe inválida")
        try:
            event = json.loads(payload)
        except json.JSONDecodeError:
            raise HTTPException(status_code=400, detail="El evento Stripe no contiene JSON válido")
        if event.get("type") not in ("checkout.session.completed", "checkout.session.async_payment_succeeded"):
            return {"received": True}
        session = event.get("data", {}).get("object", {})
        if session.get("payment_status") != "paid":
            return {"received": True}
        try:
            payment_id = int(session.get("metadata", {}).get("payment_id", ""))
        except ValueError:
            raise HTTPException(status_code=400, detail="El evento no contiene un pago válido")
        with database() as db:
            payment = db.execute("SELECT * FROM payments WHERE id = ?", (payment_id,)).fetchone()
            if payment is None:
                raise HTTPException(status_code=404, detail="Pago asociado no encontrado")
            if payment["stripe_session_id"] != session.get("id"):
                raise HTTPException(status_code=400, detail="La sesión de Stripe no corresponde al pago")
            if payment["status"] != "paid":
                receipt_code = f"CON-{datetime.now().year}-{secrets.token_hex(4).upper()}"
                cursor = db.execute(
                    """UPDATE payments SET status = 'paid', receipt_code = ?, paid_at = ?
                       WHERE id = ? AND stripe_session_id = ?""",
                    (receipt_code, now_iso(), payment_id, session.get("id")),
                )
                if cursor.rowcount:
                    add_notification(
                        db,
                        payment["resident_id"],
                        "Pago confirmado",
                        f"El mantenimiento de {payment['period']} fue pagado con tarjeta.",
                    )
        return {"received": True}

    @router.get("/admin/dashboard")
    def admin_dashboard(_: sqlite3.Row = Depends(require_role("admin"))) -> dict:
        period = datetime.now().strftime("%Y-%m")
        with database() as db:
            totals = db.execute(
                """SELECT COUNT(*) AS payments_count, COALESCE(SUM(amount_cents), 0) AS collected_cents
                   FROM payments WHERE period = ? AND status = 'paid'""",
                (period,),
            ).fetchone()
            residents = db.execute("SELECT COUNT(*) FROM residents WHERE role = 'resident'").fetchone()[0]
            paid_residents = db.execute(
                """SELECT COUNT(DISTINCT resident_id) FROM payments
                   WHERE period = ? AND status = 'paid'""",
                (period,),
            ).fetchone()[0]
            residents_owing = db.execute(
                """SELECT residents.id, residents.full_name, residents.apartment
                   FROM residents
                   WHERE residents.role = 'resident'
                     AND NOT EXISTS (
                         SELECT 1 FROM payments
                         WHERE payments.resident_id = residents.id
                           AND payments.period = ? AND payments.status = 'paid'
                     )
                   ORDER BY residents.apartment COLLATE NOCASE""",
                (period,),
            ).fetchall()
            open_issues = db.execute("SELECT COUNT(*) FROM issues WHERE status != 'resolved'").fetchone()[0]
            pending_payments = db.execute("SELECT COUNT(*) FROM payments WHERE status = 'pending'").fetchone()[0]
            pending_records = db.execute(
                """SELECT payments.id, payments.resident_id, residents.full_name, residents.apartment,
                          payments.period, payments.amount_cents, payments.currency, payments.method,
                          payments.status
                   FROM payments JOIN residents ON residents.id = payments.resident_id
                   WHERE payments.status = 'pending'
                   ORDER BY payments.created_at""",
            ).fetchall()
        return {
            "period": period,
            "collected_cents": totals["collected_cents"],
            "payments_count": totals["payments_count"],
            "residents_owing": max(residents - paid_residents, 0),
            "owing_residents": [dict(row) for row in residents_owing],
            "pending_payment_records": [dict(row) for row in pending_records],
            "open_issues": open_issues,
            "pending_payments": pending_payments,
            "currency": "DOP",
        }

    @router.post("/visits", status_code=status.HTTP_201_CREATED)
    def create_visit(payload: VisitInput, resident: sqlite3.Row = Depends(require_role("resident"))) -> dict:
        scheduled = payload.scheduled_at
        if scheduled.tzinfo is None:
            scheduled = scheduled.replace(tzinfo=timezone.utc)
        vehicle_plate = (payload.vehicle_plate or "").strip().upper() or None
        parking_space = (payload.parking_space or "").strip() or None if vehicle_plate else None
        with database() as db:
            cursor = db.execute(
                """INSERT INTO visits
                   (resident_id, visitor_name, scheduled_at, vehicle_plate, parking_space, created_at)
                   VALUES (?, ?, ?, ?, ?, ?)""",
                (
                    resident["id"],
                    payload.visitor_name.strip(),
                    scheduled.astimezone(timezone.utc).isoformat(),
                    vehicle_plate,
                    parking_space,
                    now_iso(),
                ),
            )
            visit = db.execute("SELECT * FROM visits WHERE id = ?", (cursor.lastrowid,)).fetchone()
        return dict(visit)

    @router.get("/visits")
    def list_visits(resident: sqlite3.Row = Depends(require_role("resident"))) -> list[dict]:
        with database() as db:
            rows = db.execute(
                "SELECT * FROM visits WHERE resident_id = ? ORDER BY scheduled_at DESC",
                (resident["id"],),
            ).fetchall()
        return [dict(row) for row in rows]

    @router.get("/guard/visits/today")
    def guard_visits(_: sqlite3.Row = Depends(require_role("admin", "security"))) -> list[dict]:
        local_now = datetime.now(DOMINICAN_TIME)
        local_start = datetime.combine(local_now.date(), datetime.min.time(), DOMINICAN_TIME)
        local_end = datetime.combine(
            local_now.date() + timedelta(days=1),
            datetime.min.time(),
            DOMINICAN_TIME,
        )
        with database() as db:
            rows = db.execute(
                """SELECT visits.*, residents.full_name AS resident_name, residents.apartment
                   FROM visits JOIN residents ON residents.id = visits.resident_id
                   WHERE visits.scheduled_at >= ? AND visits.scheduled_at < ?
                     AND visits.status IN ('scheduled', 'checked_in')
                   ORDER BY visits.scheduled_at""",
                (
                    local_start.astimezone(timezone.utc).isoformat(),
                    local_end.astimezone(timezone.utc).isoformat(),
                ),
            ).fetchall()
        return [dict(row) for row in rows]

    @router.get("/guard/visits/history")
    def guard_visit_history(_: sqlite3.Row = Depends(require_role("admin", "security"))) -> list[dict]:
        with database() as db:
            rows = db.execute(
                """SELECT visits.*, residents.full_name AS resident_name, residents.apartment
                   FROM visits JOIN residents ON residents.id = visits.resident_id
                   ORDER BY visits.scheduled_at DESC LIMIT 50"""
            ).fetchall()
        return [dict(row) for row in rows]

    @router.post("/guard/visits/{visit_id}/check-in")
    def check_in(visit_id: int, _: sqlite3.Row = Depends(require_role("admin", "security"))) -> dict:
        with database() as db:
            visit = db.execute("SELECT * FROM visits WHERE id = ?", (visit_id,)).fetchone()
            if visit is None:
                raise HTTPException(status_code=404, detail="Visita no encontrada")
            if visit["status"] != "scheduled":
                raise HTTPException(status_code=409, detail="La visita no está pendiente de entrada")
            db.execute(
                "UPDATE visits SET status = 'checked_in', checked_in_at = ? WHERE id = ?",
                (now_iso(), visit_id),
            )
            updated = db.execute("SELECT * FROM visits WHERE id = ?", (visit_id,)).fetchone()
        return dict(updated)

    @router.post("/guard/visits/{visit_id}/check-out")
    def check_out(visit_id: int, _: sqlite3.Row = Depends(require_role("admin", "security"))) -> dict:
        with database() as db:
            visit = db.execute("SELECT * FROM visits WHERE id = ?", (visit_id,)).fetchone()
            if visit is None:
                raise HTTPException(status_code=404, detail="Visita no encontrada")
            if visit["status"] != "checked_in":
                raise HTTPException(status_code=409, detail="La visita no tiene una entrada registrada")
            db.execute(
                "UPDATE visits SET status = 'checked_out', checked_out_at = ? WHERE id = ?",
                (now_iso(), visit_id),
            )
            updated = db.execute("SELECT * FROM visits WHERE id = ?", (visit_id,)).fetchone()
        return dict(updated)

    @router.post("/issues", status_code=status.HTTP_201_CREATED)
    async def create_issue(
        title: str = Form(...),
        details: str = Form(...),
        photo: UploadFile | None = File(default=None),
        resident: sqlite3.Row = Depends(require_role("resident")),
    ) -> dict:
        if len(title.strip()) < 3 or len(details.strip()) < 3:
            raise HTTPException(status_code=422, detail="Agrega un título y una descripción")
        photo_file = await save_image(photo)
        created_at = now_iso()
        with database() as db:
            cursor = db.execute(
                """INSERT INTO issues (resident_id, title, details, photo_file, created_at, updated_at)
                   VALUES (?, ?, ?, ?, ?, ?)""",
                (resident["id"], title.strip()[:150], details.strip()[:5000], photo_file, created_at, created_at),
            )
            admins = db.execute("SELECT id FROM residents WHERE role IN ('admin', 'plumber')").fetchall()
            for admin in admins:
                add_notification(
                    db,
                    admin["id"],
                    "Nueva avería reportada",
                    f"{title.strip()[:150]}: {details.strip()[:200]}",
                )
            issue = db.execute("SELECT * FROM issues WHERE id = ?", (cursor.lastrowid,)).fetchone()
        return issue_dict(issue)

    @router.get("/issues")
    def list_my_issues(resident: sqlite3.Row = Depends(require_role("resident"))) -> list[dict]:
        with database() as db:
            rows = db.execute(
                "SELECT * FROM issues WHERE resident_id = ? ORDER BY created_at DESC",
                (resident["id"],),
            ).fetchall()
        return [issue_dict(row) for row in rows]

    @router.get("/admin/issues")
    def admin_issues(_: sqlite3.Row = Depends(require_role("admin", "plumber"))) -> list[dict]:
        with database() as db:
            rows = db.execute(
                """SELECT issues.*, residents.full_name AS resident_name, residents.apartment
                   FROM issues JOIN residents ON residents.id = issues.resident_id
                   ORDER BY issues.created_at DESC"""
            ).fetchall()
        return [
            {**issue_dict(row), "resident_name": row["resident_name"], "apartment": row["apartment"]}
            for row in rows
        ]

    @router.patch("/admin/issues/{issue_id}")
    def update_issue(
        issue_id: int,
        payload: IssueStatusInput,
        _: sqlite3.Row = Depends(require_role("admin", "plumber")),
    ) -> dict:
        with database() as db:
            cursor = db.execute(
                "UPDATE issues SET status = ?, updated_at = ? WHERE id = ?",
                (payload.status, now_iso(), issue_id),
            )
            if cursor.rowcount == 0:
                raise HTTPException(status_code=404, detail="Reporte no encontrado")
            issue = db.execute("SELECT * FROM issues WHERE id = ?", (issue_id,)).fetchone()
            add_notification(
                db,
                issue["resident_id"],
                "Actualización de avería",
                f"El reporte «{issue['title']}» ahora está {payload.status.replace('_', ' ')}.",
            )
        return issue_dict(issue)

    @router.get("/issues/{issue_id}/photo")
    def issue_photo(issue_id: int, resident: sqlite3.Row = Depends(authenticated_resident)):
        with database() as db:
            issue = db.execute("SELECT * FROM issues WHERE id = ?", (issue_id,)).fetchone()
        if issue is None:
            raise HTTPException(status_code=404, detail="Reporte no encontrado")
        if issue["resident_id"] != resident["id"] and resident["role"] not in ("admin", "plumber"):
            raise HTTPException(status_code=403, detail="No tienes permiso para ver esta foto")
        if not issue["photo_file"]:
            raise HTTPException(status_code=404, detail="El reporte no tiene foto")
        path = UPLOAD_DIRECTORY / issue["photo_file"]
        if not path.is_file():
            raise HTTPException(status_code=404, detail="Foto no encontrada")
        return FileResponse(path)

    @router.patch("/me/profile")
    def update_profile(payload: ProfileInput, resident: sqlite3.Row = Depends(authenticated_resident)) -> dict:
        full_name = payload.full_name.strip()
        if len(full_name) < 2:
            raise HTTPException(status_code=422, detail="El nombre debe tener al menos 2 caracteres")
        with database() as db:
            db.execute("UPDATE residents SET full_name = ? WHERE id = ?", (full_name, resident["id"]))
            updated = db.execute("SELECT * FROM residents WHERE id = ?", (resident["id"],)).fetchone()
        return {
            "id": updated["id"],
            "full_name": updated["full_name"],
            "email": updated["email"],
            "apartment": updated["apartment"],
            "role": updated["role"],
            "has_profile_photo": bool(updated["profile_photo_file"]),
        }

    @router.get("/me/photo")
    def profile_photo(resident: sqlite3.Row = Depends(authenticated_resident)):
        with database() as db:
            filename = db.execute(
                "SELECT profile_photo_file FROM residents WHERE id = ?",
                (resident["id"],),
            ).fetchone()["profile_photo_file"]
        if not filename:
            raise HTTPException(status_code=404, detail="No hay foto de perfil")
        path = UPLOAD_DIRECTORY / filename
        if not path.is_file():
            raise HTTPException(status_code=404, detail="Foto de perfil no encontrada")
        return FileResponse(path)

    @router.post("/me/photo")
    async def upload_profile_photo(
        photo: UploadFile = File(...),
        resident: sqlite3.Row = Depends(authenticated_resident),
    ) -> dict:
        filename = await save_image(photo)
        if filename is None:
            raise HTTPException(status_code=400, detail="Selecciona una foto de perfil")
        with database() as db:
            old_filename = db.execute(
                "SELECT profile_photo_file FROM residents WHERE id = ?",
                (resident["id"],),
            ).fetchone()["profile_photo_file"]
            db.execute("UPDATE residents SET profile_photo_file = ? WHERE id = ?", (filename, resident["id"]))
        if old_filename and old_filename != filename:
            old_path = UPLOAD_DIRECTORY / old_filename
            if old_path.is_file():
                old_path.unlink()
        return {"has_profile_photo": True}

    @router.delete("/me/photo", status_code=status.HTTP_204_NO_CONTENT)
    def delete_profile_photo(resident: sqlite3.Row = Depends(authenticated_resident)) -> None:
        with database() as db:
            row = db.execute(
                "SELECT profile_photo_file FROM residents WHERE id = ?",
                (resident["id"],),
            ).fetchone()
            db.execute("UPDATE residents SET profile_photo_file = NULL WHERE id = ?", (resident["id"],))
        if row["profile_photo_file"]:
            path = UPLOAD_DIRECTORY / row["profile_photo_file"]
            if path.is_file():
                path.unlink()

    @router.get("/notices/{notice_id}/photo")
    def notice_photo(notice_id: int, _: sqlite3.Row = Depends(authenticated_resident)):
        with database() as db:
            notice = db.execute("SELECT photo_file FROM notices WHERE id = ?", (notice_id,)).fetchone()
        if notice is None:
            raise HTTPException(status_code=404, detail="Aviso no encontrado")
        if not notice["photo_file"]:
            raise HTTPException(status_code=404, detail="Este aviso no tiene imagen")
        path = UPLOAD_DIRECTORY / notice["photo_file"]
        if not path.is_file():
            raise HTTPException(status_code=404, detail="Imagen del aviso no encontrada")
        return FileResponse(path)

    @router.post("/admin/notices", status_code=status.HTTP_201_CREATED)
    async def create_notice(
        title: str = Form(...),
        body: str = Form(...),
        photo: UploadFile | None = File(default=None),
        _: sqlite3.Row = Depends(require_role("admin")),
    ) -> dict:
        if len(title.strip()) < 3 or len(body.strip()) < 3:
            raise HTTPException(status_code=422, detail="El aviso requiere título y mensaje")
        photo_file = await save_image(photo)
        created_at = now_iso()
        with database() as db:
            cursor = db.execute(
                "INSERT INTO notices (title, body, photo_file, created_at) VALUES (?, ?, ?, ?)",
                (title.strip(), body.strip(), photo_file, created_at),
            )
            row = db.execute(
                "SELECT id, title, body, photo_file, created_at FROM notices WHERE id = ?",
                (cursor.lastrowid,),
            ).fetchone()
            residents = db.execute("SELECT id FROM residents WHERE role = 'resident'").fetchall()
            for resident in residents:
                add_notification(db, resident["id"], title.strip(), body.strip())
        return {**dict(row), "has_photo": photo_file is not None}

    @router.get("/rentals")
    def list_rentals(_: sqlite3.Row = Depends(authenticated_resident)) -> list[dict]:
        with database() as db:
            rows = db.execute(
                """SELECT listings.*, residents.full_name AS owner_name
                   FROM rental_listings AS listings
                   JOIN residents ON residents.id = listings.owner_id
                   WHERE listings.status = 'available'
                   ORDER BY listings.created_at DESC"""
            ).fetchall()
        return [rental_dict(row) for row in rows]

    @router.post("/rentals", status_code=status.HTTP_201_CREATED)
    async def create_rental(
        title: str = Form(...),
        description: str = Form(...),
        monthly_price: str = Form(...),
        photo: UploadFile | None = File(default=None),
        owner: sqlite3.Row = Depends(require_role("resident")),
    ) -> dict:
        if len(title.strip()) < 4 or len(description.strip()) < 10:
            raise HTTPException(status_code=422, detail="Agrega título y una descripción completa")
        try:
            price = Decimal(monthly_price)
            if not price.is_finite():
                raise InvalidOperation
            amount_cents = int((price * 100).quantize(Decimal("1"), rounding=ROUND_HALF_UP))
        except (InvalidOperation, ValueError, OverflowError):
            raise HTTPException(status_code=422, detail="El precio mensual debe ser numérico")
        if amount_cents <= 0 or amount_cents > 100_000_000_00:
            raise HTTPException(status_code=422, detail="El precio mensual no es válido")
        photo_file = await save_image(photo)
        created_at = now_iso()
        with database() as db:
            cursor = db.execute(
                """INSERT INTO rental_listings
                   (owner_id, apartment, title, description, monthly_price_cents, photo_file, created_at, updated_at)
                   VALUES (?, ?, ?, ?, ?, ?, ?, ?)""",
                (
                    owner["id"],
                    owner["apartment"],
                    title.strip()[:120],
                    description.strip()[:2000],
                    amount_cents,
                    photo_file,
                    created_at,
                    created_at,
                ),
            )
            row = db.execute(
                """SELECT listings.*, residents.full_name AS owner_name
                   FROM rental_listings AS listings JOIN residents ON residents.id = listings.owner_id
                   WHERE listings.id = ?""",
                (cursor.lastrowid,),
            ).fetchone()
        return rental_dict(row)

    @router.get("/rentals/{listing_id}/photo")
    def rental_photo(listing_id: int, _: sqlite3.Row = Depends(authenticated_resident)):
        with database() as db:
            listing = db.execute(
                "SELECT photo_file FROM rental_listings WHERE id = ?",
                (listing_id,),
            ).fetchone()
        if listing is None:
            raise HTTPException(status_code=404, detail="Anuncio de alquiler no encontrado")
        if not listing["photo_file"]:
            raise HTTPException(status_code=404, detail="Este anuncio no tiene imagen")
        path = UPLOAD_DIRECTORY / listing["photo_file"]
        if not path.is_file():
            raise HTTPException(status_code=404, detail="Imagen del anuncio no encontrada")
        return FileResponse(path)

    @router.post("/rentals/{listing_id}/chat", status_code=status.HTTP_201_CREATED)
    def start_rental_chat(
        listing_id: int,
        renter: sqlite3.Row = Depends(require_role("resident")),
    ) -> dict:
        with database() as db:
            listing = db.execute(
                "SELECT id, owner_id, status FROM rental_listings WHERE id = ?",
                (listing_id,),
            ).fetchone()
            if listing is None or listing["status"] != "available":
                raise HTTPException(status_code=404, detail="El apartamento ya no está disponible")
            if listing["owner_id"] == renter["id"]:
                raise HTTPException(status_code=400, detail="No puedes iniciar un chat contigo mismo")
            db.execute(
                """INSERT INTO rental_chats (listing_id, owner_id, renter_id, created_at)
                   VALUES (?, ?, ?, ?)
                   ON CONFLICT(listing_id, renter_id) DO NOTHING""",
                (listing_id, listing["owner_id"], renter["id"], now_iso()),
            )
            chat = db.execute(
                "SELECT id, listing_id, owner_id, renter_id, created_at FROM rental_chats WHERE listing_id = ? AND renter_id = ?",
                (listing_id, renter["id"]),
            ).fetchone()
        return dict(chat)

    @router.get("/chats")
    def list_rental_chats(resident: sqlite3.Row = Depends(require_role("resident"))) -> list[dict]:
        with database() as db:
            rows = db.execute(
                """SELECT chats.id, chats.listing_id, listings.title AS listing_title,
                          CASE WHEN chats.owner_id = ? THEN renter.full_name ELSE owner.full_name END AS other_name,
                          latest.body AS last_message, latest.created_at AS last_message_at
                   FROM rental_chats AS chats
                   JOIN rental_listings AS listings ON listings.id = chats.listing_id
                   JOIN residents AS owner ON owner.id = chats.owner_id
                   JOIN residents AS renter ON renter.id = chats.renter_id
                   LEFT JOIN chat_messages AS latest ON latest.id = (
                       SELECT MAX(id) FROM chat_messages WHERE chat_id = chats.id
                   )
                   WHERE chats.owner_id = ? OR chats.renter_id = ?
                   ORDER BY COALESCE(latest.created_at, chats.created_at) DESC""",
                (resident["id"], resident["id"], resident["id"]),
            ).fetchall()
        return [dict(row) for row in rows]

    @router.get("/chats/{chat_id}/messages")
    def rental_chat_messages(
        chat_id: int,
        resident: sqlite3.Row = Depends(require_role("resident")),
    ) -> list[dict]:
        with database() as db:
            chat = db.execute(
                "SELECT owner_id, renter_id FROM rental_chats WHERE id = ?",
                (chat_id,),
            ).fetchone()
            if chat is None:
                raise HTTPException(status_code=404, detail="Conversación no encontrada")
            if resident["id"] not in (chat["owner_id"], chat["renter_id"]):
                raise HTTPException(status_code=403, detail="No tienes acceso a esta conversación")
            rows = db.execute(
                """SELECT messages.id, messages.chat_id, messages.sender_id, residents.full_name AS sender_name,
                          messages.body, messages.created_at
                   FROM chat_messages AS messages
                   JOIN residents ON residents.id = messages.sender_id
                   WHERE messages.chat_id = ? ORDER BY messages.id""",
                (chat_id,),
            ).fetchall()
        return [dict(row) for row in rows]

    @router.post("/chats/{chat_id}/messages", status_code=status.HTTP_201_CREATED)
    def send_rental_chat_message(
        chat_id: int,
        payload: ChatMessageInput,
        sender: sqlite3.Row = Depends(require_role("resident")),
    ) -> dict:
        body = payload.body.strip()
        if not body:
            raise HTTPException(status_code=422, detail="El mensaje no puede estar vacío")
        with database() as db:
            chat = db.execute(
                "SELECT owner_id, renter_id FROM rental_chats WHERE id = ?",
                (chat_id,),
            ).fetchone()
            if chat is None:
                raise HTTPException(status_code=404, detail="Conversación no encontrada")
            if sender["id"] not in (chat["owner_id"], chat["renter_id"]):
                raise HTTPException(status_code=403, detail="No tienes acceso a esta conversación")
            cursor = db.execute(
                "INSERT INTO chat_messages (chat_id, sender_id, body, created_at) VALUES (?, ?, ?, ?)",
                (chat_id, sender["id"], body, now_iso()),
            )
            recipient_id = chat["renter_id"] if sender["id"] == chat["owner_id"] else chat["owner_id"]
            add_notification(db, recipient_id, f"Mensaje de {sender['full_name']}", body[:180])
            row = db.execute(
                """SELECT messages.id, messages.chat_id, messages.sender_id, residents.full_name AS sender_name,
                          messages.body, messages.created_at
                   FROM chat_messages AS messages JOIN residents ON residents.id = messages.sender_id
                   WHERE messages.id = ?""",
                (cursor.lastrowid,),
            ).fetchone()
        return dict(row)

    @router.get("/support/chats")
    def list_community_chats(resident: sqlite3.Row = Depends(authenticated_resident)) -> list[dict]:
        if resident["role"] == "resident":
            condition = "chats.resident_id = ?"
            parameters = (resident["id"],)
        elif resident["role"] == "security":
            condition = "(chats.security_id = ? OR chats.security_id IS NULL)"
            parameters = (resident["id"],)
        elif resident["role"] == "admin":
            condition = "1 = 1"
            parameters = ()
        else:
            raise HTTPException(status_code=403, detail="No tienes permiso para consultar estos chats")
        with database() as db:
            rows = db.execute(
                f"""SELECT chats.*, residents.full_name AS resident_name,
                           residents.apartment AS resident_apartment,
                           security.full_name AS security_name,
                           latest.body AS last_message, latest.created_at AS last_message_at
                    FROM community_chats AS chats
                    JOIN residents ON residents.id = chats.resident_id
                    LEFT JOIN residents AS security ON security.id = chats.security_id
                    LEFT JOIN community_chat_messages AS latest ON latest.id = (
                        SELECT MAX(id) FROM community_chat_messages WHERE chat_id = chats.id
                    )
                    WHERE {condition}
                    ORDER BY chats.updated_at DESC""",
                parameters,
            ).fetchall()
        return [dict(row) for row in rows]

    @router.post("/support/chats", status_code=status.HTTP_201_CREATED)
    def create_community_chat(
        payload: CommunityChatInput,
        resident: sqlite3.Row = Depends(require_role("resident")),
    ) -> dict:
        message = payload.message.strip()
        if not message:
            raise HTTPException(status_code=422, detail="El mensaje inicial no puede estar vacío")
        delivery_person = (payload.delivery_person_name or "").strip()
        tower = (payload.tower or "").strip()
        floor = (payload.floor or "").strip()
        if payload.kind == "delivery" and not all((delivery_person, tower, floor)):
            raise HTTPException(
                status_code=422,
                detail="Para un delivery indica el nombre de quien entrega, la torre y el piso",
            )

        created_at = now_iso()
        if payload.kind == "delivery":
            company = (payload.delivery_company or "").strip()
            message = (
                f"Solicitud de ingreso de delivery: {delivery_person}"
                f"{f' ({company})' if company else ''}. Destino: torre {tower}, piso {floor}, "
                f"apartamento {resident['apartment']}. Recibe {resident['full_name']}. "
                f"Mensaje: {message}"
            )
        else:
            company = ""
        with database() as db:
            cursor = db.execute(
                """INSERT INTO community_chats
                   (resident_id, kind, delivery_person_name, delivery_company, tower, floor, created_at, updated_at)
                   VALUES (?, ?, ?, ?, ?, ?, ?, ?)""",
                (
                    resident["id"],
                    payload.kind,
                    delivery_person or None,
                    company or None,
                    tower or None,
                    floor or None,
                    created_at,
                    created_at,
                ),
            )
            chat_id = cursor.lastrowid
            db.execute(
                """INSERT INTO community_chat_messages (chat_id, sender_id, body, created_at)
                   VALUES (?, ?, ?, ?)""",
                (chat_id, resident["id"], message, created_at),
            )
            staff = db.execute(
                "SELECT id FROM residents WHERE role IN ('security', 'admin')",
            ).fetchall()
            title = "Nuevo aviso de delivery" if payload.kind == "delivery" else "Nuevo mensaje para seguridad"
            for account in staff:
                add_notification(db, account["id"], title, message[:180])
            row = db.execute(
                """SELECT chats.*, residents.full_name AS resident_name,
                          residents.apartment AS resident_apartment,
                          NULL AS security_name, ? AS last_message, ? AS last_message_at
                   FROM community_chats AS chats JOIN residents ON residents.id = chats.resident_id
                   WHERE chats.id = ?""",
                (message, created_at, chat_id),
            ).fetchone()
        return dict(row)

    def get_community_chat(db: sqlite3.Connection, chat_id: int) -> sqlite3.Row:
        chat = db.execute("SELECT * FROM community_chats WHERE id = ?", (chat_id,)).fetchone()
        if chat is None:
            raise HTTPException(status_code=404, detail="Conversación no encontrada")
        return chat

    def can_access_community_chat(resident: sqlite3.Row, chat: sqlite3.Row) -> bool:
        return (
            (resident["role"] == "resident" and resident["id"] == chat["resident_id"])
            or (
                resident["role"] == "security"
                and chat["security_id"] in (None, resident["id"])
            )
            or resident["role"] == "admin"
        )

    @router.get("/support/chats/{chat_id}/messages")
    def community_chat_messages(
        chat_id: int,
        resident: sqlite3.Row = Depends(authenticated_resident),
    ) -> list[dict]:
        with database() as db:
            chat = get_community_chat(db, chat_id)
            if not can_access_community_chat(resident, chat):
                raise HTTPException(status_code=403, detail="No tienes acceso a esta conversación")
            rows = db.execute(
                """SELECT messages.id, messages.chat_id, messages.sender_id,
                          residents.full_name AS sender_name, messages.body, messages.created_at
                   FROM community_chat_messages AS messages
                   JOIN residents ON residents.id = messages.sender_id
                   WHERE messages.chat_id = ? ORDER BY messages.id""",
                (chat_id,),
            ).fetchall()
        return [dict(row) for row in rows]

    @router.post("/support/chats/{chat_id}/messages", status_code=status.HTTP_201_CREATED)
    def send_community_chat_message(
        chat_id: int,
        payload: ChatMessageInput,
        sender: sqlite3.Row = Depends(authenticated_resident),
    ) -> dict:
        body = payload.body.strip()
        if not body:
            raise HTTPException(status_code=422, detail="El mensaje no puede estar vacío")
        with database() as db:
            chat = get_community_chat(db, chat_id)
            if not can_access_community_chat(sender, chat):
                raise HTTPException(status_code=403, detail="No tienes acceso a esta conversación")
            if sender["role"] == "security" and chat["security_id"] is None:
                db.execute(
                    "UPDATE community_chats SET security_id = ? WHERE id = ?",
                    (sender["id"], chat_id),
                )
            cursor = db.execute(
                """INSERT INTO community_chat_messages (chat_id, sender_id, body, created_at)
                   VALUES (?, ?, ?, ?)""",
                (chat_id, sender["id"], body, now_iso()),
            )
            db.execute(
                "UPDATE community_chats SET updated_at = ? WHERE id = ?",
                (now_iso(), chat_id),
            )
            recipient_ids = (
                [chat["resident_id"]]
                if sender["role"] in ("security", "admin")
                else (
                    [chat["security_id"]]
                    if chat["security_id"] is not None
                    else [
                        row["id"]
                        for row in db.execute(
                            "SELECT id FROM residents WHERE role IN ('security', 'admin')",
                        ).fetchall()
                    ]
                )
            )
            for recipient_id in recipient_ids:
                if recipient_id != sender["id"]:
                    add_notification(db, recipient_id, f"Mensaje de {sender['full_name']}", body[:180])
            row = db.execute(
                """SELECT messages.id, messages.chat_id, messages.sender_id,
                          residents.full_name AS sender_name, messages.body, messages.created_at
                   FROM community_chat_messages AS messages
                   JOIN residents ON residents.id = messages.sender_id
                   WHERE messages.id = ?""",
                (cursor.lastrowid,),
            ).fetchone()
        return dict(row)

    @router.get("/packages")
    def resident_packages(resident: sqlite3.Row = Depends(require_role("resident"))) -> list[dict]:
        with database() as db:
            rows = db.execute(
                """SELECT packages.*, residents.full_name, residents.apartment
                   FROM packages JOIN residents ON residents.id = packages.resident_id
                   WHERE packages.resident_id = ? ORDER BY packages.created_at DESC""",
                (resident["id"],),
            ).fetchall()
        return [package_dict(row) for row in rows]

    @router.post("/staff/packages", status_code=status.HTTP_201_CREATED)
    async def register_package(
        apartment: str = Form(...),
        description: str = Form(...),
        photo: UploadFile | None = File(default=None),
        _: sqlite3.Row = Depends(require_role("admin", "security")),
    ) -> dict:
        if not apartment.strip() or len(description.strip()) < 3:
            raise HTTPException(status_code=422, detail="Indica la unidad y una descripción del paquete")
        photo_file = await save_image(photo)
        with database() as db:
            residents = db.execute(
                "SELECT id, full_name, apartment FROM residents WHERE apartment = ? COLLATE NOCASE AND role = 'resident'",
                (apartment.strip(),),
            ).fetchall()
            if not residents:
                raise HTTPException(status_code=404, detail="No hay residentes registrados en esa unidad")
            created_at = now_iso()
            package_ids = []
            for target in residents:
                cursor = db.execute(
                    """INSERT INTO packages (resident_id, description, photo_file, created_at)
                       VALUES (?, ?, ?, ?)""",
                    (target["id"], description.strip()[:200], photo_file, created_at),
                )
                package_ids.append(cursor.lastrowid)
                add_notification(
                    db,
                    target["id"],
                    "Paquete recibido en garita",
                    f"Se registró un paquete para la unidad {target['apartment']}.",
                )
            result = db.execute(
                """SELECT packages.*, residents.full_name, residents.apartment
                   FROM packages JOIN residents ON residents.id = packages.resident_id
                   WHERE packages.id = ?""",
                (package_ids[0],),
            ).fetchone()
        return {**package_dict(result), "notified_residents": len(package_ids)}

    @router.get("/staff/packages")
    def staff_packages(_: sqlite3.Row = Depends(require_role("admin", "security"))) -> list[dict]:
        with database() as db:
            rows = db.execute(
                """SELECT packages.*, residents.full_name, residents.apartment
                   FROM packages JOIN residents ON residents.id = packages.resident_id
                   ORDER BY packages.created_at DESC"""
            ).fetchall()
        return [package_dict(row) for row in rows]

    @router.post("/packages/{package_id}/received")
    def mark_package_received(
        package_id: int,
        resident: sqlite3.Row = Depends(authenticated_resident),
    ) -> dict:
        with database() as db:
            package = db.execute("SELECT * FROM packages WHERE id = ?", (package_id,)).fetchone()
            if package is None:
                raise HTTPException(status_code=404, detail="Paquete no encontrado")
            if package["resident_id"] != resident["id"] and resident["role"] not in ("admin", "security"):
                raise HTTPException(status_code=403, detail="No puedes actualizar este paquete")
            received_at = now_iso()
            db.execute(
                "UPDATE packages SET status = 'received', received_at = ? WHERE id = ?",
                (received_at, package_id),
            )
            updated = db.execute(
                """SELECT packages.*, residents.full_name, residents.apartment
                   FROM packages JOIN residents ON residents.id = packages.resident_id
                   WHERE packages.id = ?""",
                (package_id,),
            ).fetchone()
        return package_dict(updated)

    @router.get("/packages/{package_id}/photo")
    def package_photo(package_id: int, resident: sqlite3.Row = Depends(authenticated_resident)):
        with database() as db:
            package = db.execute("SELECT * FROM packages WHERE id = ?", (package_id,)).fetchone()
        if package is None:
            raise HTTPException(status_code=404, detail="Paquete no encontrado")
        if package["resident_id"] != resident["id"] and resident["role"] not in ("admin", "security"):
            raise HTTPException(status_code=403, detail="No tienes permiso para ver esta foto")
        if not package["photo_file"]:
            raise HTTPException(status_code=404, detail="El paquete no tiene foto")
        path = UPLOAD_DIRECTORY / package["photo_file"]
        if not path.is_file():
            raise HTTPException(status_code=404, detail="Foto no encontrada")
        return FileResponse(path)

    @router.get("/notifications")
    def list_notifications(resident: sqlite3.Row = Depends(authenticated_resident)) -> list[dict]:
        with database() as db:
            rows = db.execute(
                """SELECT id, title, body, created_at, read_at
                   FROM notifications WHERE resident_id = ? ORDER BY created_at DESC""",
                (resident["id"],),
            ).fetchall()
        return [dict(row) for row in rows]

    @router.post("/notifications/{notification_id}/read", status_code=status.HTTP_204_NO_CONTENT)
    def mark_notification_read(
        notification_id: int,
        resident: sqlite3.Row = Depends(authenticated_resident),
    ) -> None:
        with database() as db:
            cursor = db.execute(
                "UPDATE notifications SET read_at = ? WHERE id = ? AND resident_id = ?",
                (now_iso(), notification_id, resident["id"]),
            )
        if cursor.rowcount == 0:
            raise HTTPException(status_code=404, detail="Notificación no encontrada")

    return router
