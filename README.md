# Condominio

Aplicación móvil Kotlin Multiplatform (Compose Multiplatform para Android/iOS) y API FastAPI con SQLite. La interfaz usa una estética oscura con acentos azules y el tema puede cambiarse desde **Ajustes**.

## Backend

Requiere Python 3.10+.

```powershell
cd backend
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
uvicorn app.main:app --reload
```

En desarrollo, el primer arranque genera y guarda automáticamente un secreto aleatorio en `backend/.jwt_secret`, así que el comando básico de Uvicorn funciona. La API crea `backend/condominio.db` y publica documentación en `http://127.0.0.1:8000/docs`. En producción, configura `JWT_SECRET` con un valor aleatorio de al menos 32 caracteres antes de iniciar.

### Acceso remoto con Cloudflare Tunnel

Android e iOS apuntan actualmente al Quick Tunnel `https://baker-prominent-gather-alert.trycloudflare.com`, conectado al backend local. Para crear otro, inicia Uvicorn y ejecuta:

```powershell
cloudflared tunnel --url http://127.0.0.1:8000 --no-autoupdate
```

Los Quick Tunnels son públicos, temporales y pueden cambiar de URL al reiniciar. Si cambia, actualiza `apiBaseUrl` en `MainActivity.kt` y `MainViewController.kt` y recompila; para producción usa un túnel nombrado con dominio propio. Mantén Uvicorn y `cloudflared` activos para que la URL responda. La API solo debe exponerse así para pruebas; no compartas la URL si no quieres exponerla.

## Aplicación móvil

Abre la carpeta raíz en Android Studio con soporte para Kotlin Multiplatform y ejecuta la configuración `composeApp`. Asegúrate de iniciar primero el backend local y mantener Cloudflare Tunnel activo.

Android usa el icono moderno de edificios en el launcher y el splash screen. La versión actual es `1.2.0` (código Android `12`) y se muestra en **Ajustes**. La interfaz incluye tema oscuro/claro e idiomas español, inglés, francés e italiano, configurables desde **Ajustes**.
La opción **Continuar como invitado** permite explorar una vista de solo lectura; los avisos privados y las funciones de residente requieren iniciar sesión.

Al iniciar el backend por primera vez se crea una cuenta administradora con contraseña aleatoria en `backend/.admin_credentials`. El archivo es local y está excluido de Git. También puedes definir `ADMIN_EMAIL` y `ADMIN_PASSWORD` antes de iniciar; la contraseña configurada debe tener al menos 12 caracteres.

También se crea una cuenta de seguridad en `backend/.security_credentials` (predeterminada: `guardia@condominio.example.com`). El archivo contiene la contraseña generada y está excluido de Git. Para producción, configura `SECURITY_EMAIL` y `SECURITY_PASSWORD` (mínimo 12 caracteres).

## Funciones MVP

La app incluye servicios según el rol: residentes registran pagos, visitas, averías con foto y consultan paquetes; administración publica avisos, confirma transferencias y actualiza averías; seguridad consulta visitas, registra paquetes y responde chats. El chat de seguridad permite coordinar deliveries e incluye nombre del repartidor, torre, piso y apartamento. El backend agrega avisos comunitarios iniciales sin duplicarlos y administración puede publicar otros desde **Servicios > Avisos**. La app Android acepta imágenes JPG, PNG y WebP de hasta 5 MB. El selector de fotos para iOS todavía no está disponible.

Los pagos permanecen desactivados hasta configurar `MAINTENANCE_FEE_DOP`. Para tarjeta, configura además `STRIPE_SECRET_KEY`, `STRIPE_SUCCESS_URL`, `STRIPE_CANCEL_URL` y `STRIPE_WEBHOOK_SECRET`; registra `/payments/stripe/webhook` en Stripe. Una transferencia queda pendiente hasta que administración la confirme; el recibo solo se genera al confirmar el pago. El día de vencimiento se configura con `MAINTENANCE_DUE_DAY` (por defecto, día 5). Los avisos de vencimiento y de paquetes se guardan como notificaciones dentro de la app.

Para compilar el APK debug desde Windows, usa `.\gradlew.bat :composeApp:assembleDebug` con JDK 21. El proyecto declara los targets Android y iOS y comparte la interfaz Compose; el target iOS incluye el `MainViewController`, pero requiere un proyecto host de Xcode para empaquetarlo como aplicación. La compilación/ejecución iOS requiere macOS con Xcode.

## Notificaciones push

Android usa Firebase Cloud Messaging y muestra mensajes como notificaciones nativas. Para habilitar la entrega:

1. Registra el paquete `com.joha.condominio` en Firebase y coloca el `google-services.json` privado en `composeApp/google-services.json`.
2. Descarga una clave de cuenta de servicio de Firebase y guarda el JSON fuera del repositorio. Define `FIREBASE_SERVICE_ACCOUNT_FILE` apuntando a ese archivo antes de iniciar el backend.
3. Inicia sesión en la app y activa las notificaciones desde **Ajustes**. El endpoint autenticado `/push/config` indica si el backend detecta la credencial.

Los archivos de credenciales Firebase están excluidos de Git. Sin ambos ajustes, el registro/entrega remota no está habilitado; la app conserva sus notificaciones internas. iOS muestra la configuración pendiente: todavía requiere host Xcode, registro APNs/Firebase y entitlement de push, por lo que la entrega push en iOS no está implementada.
