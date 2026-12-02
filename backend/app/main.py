import hashlib
import hmac
import json
import os
import secrets
import sqlite3
from contextlib import asynccontextmanager, contextmanager
from datetime import datetime, timedelta, timezone
from pathlib import Path
from typing import Literal

import jwt
from fastapi import Depends, FastAPI, HTTPException, status
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from pydantic import BaseModel, EmailStr, Field

from .features import create_feature_router

DATABASE_PATH = Path(os.getenv("CONDO_DATABASE", Path(__file__).parent.parent / "condominio.db"))
JWT_SECRET = os.getenv("JWT_SECRET")
JWT_SECRET_PATH = Path(os.getenv("CONDO_JWT_SECRET_FILE", Path(__file__).parent.parent / ".jwt_secret"))
ADMIN_CREDENTIALS_PATH = Path(
    os.getenv("CONDO_ADMIN_CREDENTIALS_FILE", Path(__file__).parent.parent / ".admin_credentials")
)
SECURITY_CREDENTIALS_PATH = Path(
    os.getenv("CONDO_SECURITY_CREDENTIALS_FILE", Path(__file__).parent.parent / ".security_credentials")
)
JWT_ALGORITHM = "HS256"
PASSWORD_ITERATIONS = 310_000
bearer = HTTPBearer(auto_error=False)


def connect() -> sqlite3.Connection:
    connection = sqlite3.connect(DATABASE_PATH)
    connection.row_factory = sqlite3.Row
    connection.execute("PRAGMA foreign_keys = ON")
    return connection


@contextmanager
def database():
    connection = connect()
    try:
        with connection:
            yield connection
    finally:
        connection.close()


def initialize_database() -> None:
    DATABASE_PATH.parent.mkdir(parents=True, exist_ok=True)
    with database() as db:
        db.executescript(
            """
            CREATE TABLE IF NOT EXISTS residents (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                full_name TEXT NOT NULL,
                email TEXT NOT NULL UNIQUE COLLATE NOCASE,
                apartment TEXT NOT NULL,
                password_salt TEXT NOT NULL,
                password_hash TEXT NOT NULL,
                role TEXT NOT NULL DEFAULT 'resident',
                profile_photo_file TEXT,
                created_at TEXT NOT NULL
            );
            CREATE TABLE IF NOT EXISTS notices (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                body TEXT NOT NULL,
                photo_file TEXT,
                created_at TEXT NOT NULL
            );
            CREATE TABLE IF NOT EXISTS push_tokens (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                resident_id INTEGER NOT NULL REFERENCES residents(id) ON DELETE CASCADE,
                token TEXT NOT NULL UNIQUE,
                platform TEXT NOT NULL CHECK(platform IN ('android', 'ios')),
                created_at TEXT NOT NULL
            );
            CREATE TABLE IF NOT EXISTS payments (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                resident_id INTEGER NOT NULL REFERENCES residents(id) ON DELETE CASCADE,
                period TEXT NOT NULL,
                amount_cents INTEGER NOT NULL,
                currency TEXT NOT NULL DEFAULT 'dop',
                method TEXT NOT NULL CHECK(method IN ('card', 'transfer')),
                status TEXT NOT NULL DEFAULT 'pending' CHECK(status IN ('pending', 'paid')),
                receipt_code TEXT UNIQUE,
                stripe_session_id TEXT UNIQUE,
                checkout_url TEXT,
                created_at TEXT NOT NULL,
                paid_at TEXT
            );
            CREATE TABLE IF NOT EXISTS visits (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                resident_id INTEGER NOT NULL REFERENCES residents(id) ON DELETE CASCADE,
                visitor_name TEXT NOT NULL,
                scheduled_at TEXT NOT NULL,
                vehicle_plate TEXT,
                parking_space TEXT,
                status TEXT NOT NULL DEFAULT 'scheduled'
                    CHECK(status IN ('scheduled', 'checked_in', 'checked_out', 'cancelled')),
                checked_in_at TEXT,
                checked_out_at TEXT,
                created_at TEXT NOT NULL
            );
            CREATE TABLE IF NOT EXISTS issues (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                resident_id INTEGER NOT NULL REFERENCES residents(id) ON DELETE CASCADE,
                title TEXT NOT NULL,
                details TEXT NOT NULL,
                photo_file TEXT,
                status TEXT NOT NULL DEFAULT 'open'
                    CHECK(status IN ('open', 'in_progress', 'resolved')),
                created_at TEXT NOT NULL,
                updated_at TEXT NOT NULL
            );
            CREATE TABLE IF NOT EXISTS packages (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                resident_id INTEGER NOT NULL REFERENCES residents(id) ON DELETE CASCADE,
                description TEXT NOT NULL,
                photo_file TEXT,
                status TEXT NOT NULL DEFAULT 'waiting'
                    CHECK(status IN ('waiting', 'received')),
                created_at TEXT NOT NULL,
                received_at TEXT
            );
            CREATE TABLE IF NOT EXISTS notifications (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                resident_id INTEGER NOT NULL REFERENCES residents(id) ON DELETE CASCADE,
                title TEXT NOT NULL,
                body TEXT NOT NULL,
                created_at TEXT NOT NULL,
                read_at TEXT
            );
            CREATE TABLE IF NOT EXISTS rental_listings (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                owner_id INTEGER NOT NULL REFERENCES residents(id) ON DELETE CASCADE,
                apartment TEXT NOT NULL,
                title TEXT NOT NULL,
                description TEXT NOT NULL,
                monthly_price_cents INTEGER NOT NULL CHECK(monthly_price_cents > 0),
                photo_file TEXT,
                status TEXT NOT NULL DEFAULT 'available' CHECK(status IN ('available', 'rented')),
                created_at TEXT NOT NULL,
                updated_at TEXT NOT NULL
            );
            CREATE TABLE IF NOT EXISTS rental_chats (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                listing_id INTEGER NOT NULL REFERENCES rental_listings(id) ON DELETE CASCADE,
                owner_id INTEGER NOT NULL REFERENCES residents(id) ON DELETE CASCADE,
                renter_id INTEGER NOT NULL REFERENCES residents(id) ON DELETE CASCADE,
                created_at TEXT NOT NULL,
                UNIQUE(listing_id, renter_id)
            );
            CREATE TABLE IF NOT EXISTS chat_messages (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                chat_id INTEGER NOT NULL REFERENCES rental_chats(id) ON DELETE CASCADE,
                sender_id INTEGER NOT NULL REFERENCES residents(id) ON DELETE CASCADE,
                body TEXT NOT NULL,
                created_at TEXT NOT NULL
            );
            CREATE TABLE IF NOT EXISTS community_chats (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                resident_id INTEGER NOT NULL REFERENCES residents(id) ON DELETE CASCADE,
                security_id INTEGER REFERENCES residents(id) ON DELETE SET NULL,
                kind TEXT NOT NULL CHECK(kind IN ('security', 'delivery')),
                delivery_person_name TEXT,
                delivery_company TEXT,
                tower TEXT,
                floor TEXT,
                status TEXT NOT NULL DEFAULT 'open' CHECK(status IN ('open', 'resolved')),
                created_at TEXT NOT NULL,
                updated_at TEXT NOT NULL
            );
            CREATE TABLE IF NOT EXISTS community_chat_messages (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                chat_id INTEGER NOT NULL REFERENCES community_chats(id) ON DELETE CASCADE,
                sender_id INTEGER NOT NULL REFERENCES residents(id) ON DELETE CASCADE,
                body TEXT NOT NULL,
                created_at TEXT NOT NULL
            );
            """
        )
        resident_columns = {row["name"] for row in db.execute("PRAGMA table_info(residents)")}
        if "role" not in resident_columns:
            db.execute("ALTER TABLE residents ADD COLUMN role TEXT NOT NULL DEFAULT 'resident'")
        if "profile_photo_file" not in resident_columns:
            db.execute("ALTER TABLE residents ADD COLUMN profile_photo_file TEXT")
        notice_columns = {row["name"] for row in db.execute("PRAGMA table_info(notices)")}
        if "photo_file" not in notice_columns:
            db.execute("ALTER TABLE notices ADD COLUMN photo_file TEXT")
        visit_columns = {row["name"] for row in db.execute("PRAGMA table_info(visits)")}
        if "parking_space" not in visit_columns:
            db.execute("ALTER TABLE visits ADD COLUMN parking_space TEXT")
        count = db.execute("SELECT COUNT(*) FROM notices").fetchone()[0]
        if count == 0:
            now = datetime.now(timezone.utc).isoformat()
            db.executemany(
                "INSERT INTO notices (title, body, created_at) VALUES (?, ?, ?)",
                [
                    ("Bienvenido a tu comunidad", "Ya puedes consultar los servicios y avisos de tu condominio desde la aplicación.", now),
                    ("Áreas comunes", "Próximamente podrás gestionar las reservas de las áreas comunes desde tu cuenta.", now),
                ],
            )
        sample_notices = [
            ("Recordatorio de mantenimiento", "Consulta en la aplicación el estado y las fechas de pago de tu cuota de mantenimiento."),
            ("Uso de estacionamientos", "Utiliza únicamente el espacio asignado a tu apartamento y mantén libres las áreas de circulación."),
            ("Registro de visitas", "Registra las visitas con anticipación e incluye los datos del vehículo cuando corresponda."),
            ("Recepción de paquetes", "Revisa tus notificaciones cuando seguridad registre un paquete a tu nombre."),
            ("Cuidado de áreas comunes", "Ayúdanos a mantener limpios y en buen estado los espacios compartidos del condominio."),
            ("Reporte de averías", "Reporta daños o situaciones que requieran mantenimiento desde la sección de servicios."),
            ("Convivencia y horarios", "Mantén el volumen moderado y respeta los horarios de descanso de tus vecinos."),
            ("Manejo de residuos", "Deposita la basura en los lugares indicados y evita dejar bolsas en pasillos o escaleras."),
            ("Acceso de delivery", "Coordina el ingreso de entregas con seguridad e indica torre, piso y apartamento de destino."),
            ("Canales de comunicación", "Utiliza los avisos y el chat de la aplicación para comunicarte con administración y seguridad."),
        ]
        now = datetime.now(timezone.utc).isoformat()
        for title, body in sample_notices:
            exists = db.execute("SELECT 1 FROM notices WHERE title = ? LIMIT 1", (title,)).fetchone()
            if exists is None:
                db.execute(
                    "INSERT INTO notices (title, body, created_at) VALUES (?, ?, ?)",
                    (title, body, now),
                )


def admin_credentials() -> tuple[str, str, bool]:
    configured_password = os.getenv("ADMIN_PASSWORD")
    if configured_password is not None:
        email = os.getenv("ADMIN_EMAIL", "admin@condominio.example.com").strip().lower()
        if len(configured_password) < 12:
            raise RuntimeError("ADMIN_PASSWORD debe tener al menos 12 caracteres.")
        return email, configured_password, True

    ADMIN_CREDENTIALS_PATH.parent.mkdir(parents=True, exist_ok=True)
    try:
        saved = json.loads(ADMIN_CREDENTIALS_PATH.read_text(encoding="utf-8"))
    except FileNotFoundError:
        email = os.getenv("ADMIN_EMAIL", "admin@condominio.example.com").strip().lower()
        password = secrets.token_urlsafe(24)
        try:
            with ADMIN_CREDENTIALS_PATH.open("x", encoding="utf-8") as credentials_file:
                json.dump({"email": email, "password": password}, credentials_file, indent=2)
                credentials_file.write("\n")
        except FileExistsError:
            saved = json.loads(ADMIN_CREDENTIALS_PATH.read_text(encoding="utf-8"))
            return str(saved["email"]).lower(), str(saved["password"]), False
        return email, password, True

    email = str(saved["email"]).strip().lower()
    password = str(saved["password"])
    if email == "admin@condominio.local":
        email = os.getenv("ADMIN_EMAIL", "admin@condominio.example.com").strip().lower()
        with ADMIN_CREDENTIALS_PATH.open("w", encoding="utf-8") as credentials_file:
            json.dump({"email": email, "password": password}, credentials_file, indent=2)
            credentials_file.write("\n")
    return email, password, False


def initialize_admin() -> None:
    email, password, reset_password = admin_credentials()
    if not email or len(password) < 12:
        raise RuntimeError(f"Las credenciales de administrador en {ADMIN_CREDENTIALS_PATH} no son válidas.")
    salt, password_hash = hash_password(password)
    with database() as db:
        existing = db.execute("SELECT id FROM residents WHERE email = ?", (email,)).fetchone()
        if existing is None:
            legacy_admin = db.execute(
                "SELECT id FROM residents WHERE email = ? AND role = 'admin'",
                ("admin@condominio.local",),
            ).fetchone()
            if legacy_admin is not None:
                db.execute(
                    "UPDATE residents SET email = ? WHERE id = ?",
                    (email, legacy_admin["id"]),
                )
            else:
                db.execute(
                    """INSERT INTO residents
                       (full_name, email, apartment, password_salt, password_hash, role, created_at)
                       VALUES (?, ?, ?, ?, ?, 'admin', ?)""",
                    ("Administrador", email, "ADMIN", salt, password_hash, datetime.now(timezone.utc).isoformat()),
                )
        elif reset_password:
            db.execute(
                """UPDATE residents SET full_name = ?, apartment = ?, password_salt = ?,
                   password_hash = ?, role = 'admin' WHERE id = ?""",
                ("Administrador", "ADMIN", salt, password_hash, existing["id"]),
            )
        else:
            db.execute("UPDATE residents SET role = 'admin' WHERE id = ?", (existing["id"],))


def security_credentials() -> tuple[str, str, bool]:
    configured_password = os.getenv("SECURITY_PASSWORD")
    email = os.getenv("SECURITY_EMAIL", "guardia@condominio.example.com").strip().lower()
    if configured_password is not None:
        if len(configured_password) < 12:
            raise RuntimeError("SECURITY_PASSWORD debe tener al menos 12 caracteres.")
        return email, configured_password, True

    SECURITY_CREDENTIALS_PATH.parent.mkdir(parents=True, exist_ok=True)
    try:
        saved = json.loads(SECURITY_CREDENTIALS_PATH.read_text(encoding="utf-8"))
    except FileNotFoundError:
        password = secrets.token_urlsafe(24)
        try:
            with SECURITY_CREDENTIALS_PATH.open("x", encoding="utf-8") as credentials_file:
                json.dump({"email": email, "password": password}, credentials_file, indent=2)
                credentials_file.write("\n")
        except FileExistsError:
            saved = json.loads(SECURITY_CREDENTIALS_PATH.read_text(encoding="utf-8"))
            return str(saved["email"]).lower(), str(saved["password"]), False
        return email, password, True
    return str(saved["email"]).strip().lower(), str(saved["password"]), False


def initialize_security() -> None:
    email, password, reset_password = security_credentials()
    if not email or len(password) < 12:
        raise RuntimeError(f"Las credenciales de seguridad en {SECURITY_CREDENTIALS_PATH} no son válidas.")
    salt, password_hash = hash_password(password)
    with database() as db:
        existing = db.execute("SELECT id, role FROM residents WHERE email = ?", (email,)).fetchone()
        if existing is not None and existing["role"] not in ("security",):
            raise RuntimeError(f"SECURITY_EMAIL ya pertenece a un usuario con rol {existing['role']}.")
        if existing is None:
            db.execute(
                """INSERT INTO residents
                   (full_name, email, apartment, password_salt, password_hash, role, created_at)
                   VALUES (?, ?, ?, ?, ?, 'security', ?)""",
                ("Seguridad", email, "GARITA", salt, password_hash, datetime.now(timezone.utc).isoformat()),
            )
        elif reset_password:
            db.execute(
                """UPDATE residents SET full_name = ?, apartment = ?, password_salt = ?,
                   password_hash = ?, role = 'security' WHERE id = ?""",
                ("Seguridad", "GARITA", salt, password_hash, existing["id"]),
            )


def load_jwt_secret() -> str:
    configured_secret = os.getenv("JWT_SECRET")
    if configured_secret:
        if len(configured_secret) < 32:
            raise RuntimeError("JWT_SECRET debe tener al menos 32 caracteres.")
        return configured_secret
    if os.getenv("CONDO_ENV", "").lower() == "production":
        raise RuntimeError("Configura JWT_SECRET en producción.")

    JWT_SECRET_PATH.parent.mkdir(parents=True, exist_ok=True)
    try:
        secret = JWT_SECRET_PATH.read_text(encoding="utf-8").strip()
    except FileNotFoundError:
        secret = secrets.token_urlsafe(48)
        try:
            with JWT_SECRET_PATH.open("x", encoding="utf-8") as secret_file:
                secret_file.write(secret + "\n")
        except FileExistsError:
            secret = JWT_SECRET_PATH.read_text(encoding="utf-8").strip()
    if len(secret) < 32:
        raise RuntimeError(f"El secreto de desarrollo en {JWT_SECRET_PATH} no es válido.")
    return secret


@asynccontextmanager
async def lifespan(_: FastAPI):
    global JWT_SECRET
    JWT_SECRET = load_jwt_secret()
    initialize_database()
    initialize_admin()
    initialize_security()
    yield


app = FastAPI(title="Condominio API", version="1.2.0", lifespan=lifespan)


class RegisterInput(BaseModel):
    full_name: str = Field(min_length=2, max_length=100)
    email: EmailStr
    apartment: str = Field(min_length=1, max_length=30)
    password: str = Field(min_length=8, max_length=128)


class LoginInput(BaseModel):
    email: EmailStr
    password: str = Field(min_length=8, max_length=128)


class PushTokenInput(BaseModel):
    token: str = Field(min_length=10, max_length=4096)
    platform: str = Field(pattern="^(android|ios)$")


class ResidentRoleInput(BaseModel):
    role: Literal["resident", "security", "plumber"]


def hash_password(password: str, salt: bytes | None = None) -> tuple[str, str]:
    salt = salt or secrets.token_bytes(16)
    digest = hashlib.pbkdf2_hmac("sha256", password.encode(), salt, PASSWORD_ITERATIONS)
    return salt.hex(), digest.hex()


def public_resident(row: sqlite3.Row) -> dict:
    return {
        "id": row["id"],
        "full_name": row["full_name"],
        "email": row["email"],
        "apartment": row["apartment"],
        "role": row["role"],
        "has_profile_photo": bool(row["profile_photo_file"]),
    }


def create_access_token(resident_id: int) -> str:
    expires = datetime.now(timezone.utc) + timedelta(hours=12)
    return jwt.encode({"sub": str(resident_id), "exp": expires}, JWT_SECRET, algorithm=JWT_ALGORITHM)


def authenticated_resident(
    credentials: HTTPAuthorizationCredentials | None = Depends(bearer),
) -> sqlite3.Row:
    if credentials is None:
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Autenticación requerida")
    try:
        payload = jwt.decode(credentials.credentials, JWT_SECRET, algorithms=[JWT_ALGORITHM])
        resident_id = int(payload["sub"])
    except (jwt.PyJWTError, KeyError, TypeError, ValueError):
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Sesión inválida o vencida")
    with database() as db:
        resident = db.execute("SELECT * FROM residents WHERE id = ?", (resident_id,)).fetchone()
    if resident is None:
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Residente no encontrado")
    return resident


def auth_response(resident: sqlite3.Row) -> dict:
    return {"access_token": create_access_token(resident["id"]), "token_type": "bearer", "resident": public_resident(resident)}


@app.get("/health")
def health() -> dict:
    return {"status": "ok"}


@app.post("/auth/register", status_code=status.HTTP_201_CREATED)
def register(payload: RegisterInput) -> dict:
    salt, password_hash = hash_password(payload.password)
    try:
        with database() as db:
            cursor = db.execute(
                """INSERT INTO residents (full_name, email, apartment, password_salt, password_hash, created_at)
                   VALUES (?, ?, ?, ?, ?, ?)""",
                (
                    payload.full_name.strip(),
                    str(payload.email).lower(),
                    payload.apartment.strip(),
                    salt,
                    password_hash,
                    datetime.now(timezone.utc).isoformat(),
                ),
            )
            resident = db.execute("SELECT * FROM residents WHERE id = ?", (cursor.lastrowid,)).fetchone()
    except sqlite3.IntegrityError:
        raise HTTPException(status_code=status.HTTP_409_CONFLICT, detail="Ya existe una cuenta con ese correo")
    return auth_response(resident)


@app.post("/auth/login")
def login(payload: LoginInput) -> dict:
    with database() as db:
        resident = db.execute("SELECT * FROM residents WHERE email = ?", (str(payload.email).lower(),)).fetchone()
    if resident is None:
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Correo o contraseña incorrectos")
    salt, expected_hash = hash_password(payload.password, bytes.fromhex(resident["password_salt"]))
    if not hmac.compare_digest(expected_hash, resident["password_hash"]):
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Correo o contraseña incorrectos")
    return auth_response(resident)


@app.get("/me")
def me(resident: sqlite3.Row = Depends(authenticated_resident)) -> dict:
    return public_resident(resident)


@app.get("/admin/residents")
def admin_residents(admin: sqlite3.Row = Depends(authenticated_resident)) -> list[dict]:
    if admin["role"] != "admin":
        raise HTTPException(status_code=status.HTTP_403_FORBIDDEN, detail="No tienes permiso para esta acción")
    with database() as db:
        rows = db.execute(
            """SELECT id, full_name, email, apartment, role, profile_photo_file
               FROM residents WHERE role != 'admin' ORDER BY apartment COLLATE NOCASE"""
        ).fetchall()
    return [public_resident(row) for row in rows]


@app.patch("/admin/residents/{resident_id}/role")
def update_resident_role(
    resident_id: int,
    payload: ResidentRoleInput,
    admin: sqlite3.Row = Depends(authenticated_resident),
) -> dict:
    if admin["role"] != "admin":
        raise HTTPException(status_code=status.HTTP_403_FORBIDDEN, detail="No tienes permiso para esta acción")
    if resident_id == admin["id"]:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="No puedes cambiar tu propio rol")
    with database() as db:
        cursor = db.execute("UPDATE residents SET role = ? WHERE id = ?", (payload.role, resident_id))
        if cursor.rowcount == 0:
            raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Usuario no encontrado")
        row = db.execute(
            "SELECT id, full_name, email, apartment, role, profile_photo_file FROM residents WHERE id = ?",
            (resident_id,),
        ).fetchone()
    return public_resident(row)


@app.get("/notices")
def list_notices(_: sqlite3.Row = Depends(authenticated_resident)) -> list[dict]:
    with database() as db:
        rows = db.execute("SELECT id, title, body, created_at, photo_file FROM notices ORDER BY id DESC").fetchall()
    return [{**dict(row), "has_photo": row["photo_file"] is not None} for row in rows]


@app.post("/push-tokens", status_code=status.HTTP_204_NO_CONTENT)
def register_push_token(
    payload: PushTokenInput,
    resident: sqlite3.Row = Depends(authenticated_resident),
) -> None:
    with database() as db:
        db.execute(
            """INSERT INTO push_tokens (resident_id, token, platform, created_at)
               VALUES (?, ?, ?, ?)
               ON CONFLICT(token) DO UPDATE SET resident_id = excluded.resident_id, platform = excluded.platform""",
            (resident["id"], payload.token, payload.platform, datetime.now(timezone.utc).isoformat()),
        )


@app.delete("/push-tokens", status_code=status.HTTP_204_NO_CONTENT)
def unregister_push_token(
    payload: PushTokenInput,
    resident: sqlite3.Row = Depends(authenticated_resident),
) -> None:
    with database() as db:
        db.execute("DELETE FROM push_tokens WHERE resident_id = ? AND token = ?", (resident["id"], payload.token))


@app.get("/push/config")
def push_config(_: sqlite3.Row = Depends(authenticated_resident)) -> dict:
    from .push import push_delivery_available

    return {"available": push_delivery_available()}


app.include_router(create_feature_router(database, authenticated_resident))
