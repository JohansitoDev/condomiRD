package com.joha.condominio

import androidx.compose.runtime.Composable

actual val nativePushPlatform: String = "ios"

@Composable
actual fun rememberNativePushRegistration(
    onTokenReady: (String) -> Unit,
    onError: (String) -> Unit,
): () -> Unit = {
    onError("Configura el proyecto iOS con APNs/Firebase para activar notificaciones push.")
}
