import logging
import os
from pathlib import Path

logger = logging.getLogger(__name__)


def service_account_path() -> Path | None:
    configured_path = os.getenv("FIREBASE_SERVICE_ACCOUNT_FILE")
    if not configured_path:
        return None
    path = Path(configured_path)
    return path if path.is_file() else None


def push_delivery_available() -> bool:
    return service_account_path() is not None


def send_push(tokens: list[str], title: str, body: str) -> None:
    if not tokens:
        return
    credentials_path = service_account_path()
    if credentials_path is None:
        return

    import firebase_admin
    from firebase_admin import credentials, messaging
    from firebase_admin.exceptions import FirebaseError

    try:
        try:
            firebase_app = firebase_admin.get_app()
        except ValueError:
            firebase_app = firebase_admin.initialize_app(
                credentials.Certificate(str(credentials_path)),
            )
        response = messaging.send_each_for_multicast(
            messaging.MulticastMessage(
                tokens=tokens,
                notification=messaging.Notification(title=title, body=body),
            ),
            app=firebase_app,
        )
    except (FirebaseError, OSError, ValueError):
        logger.exception("No se pudo enviar la notificación push de Firebase.")
        return

    for index, result in enumerate(response.responses):
        if not result.success:
            logger.error(
                "Firebase rechazó una notificación; índice de token %s. Error: %s",
                index,
                result.exception,
            )
