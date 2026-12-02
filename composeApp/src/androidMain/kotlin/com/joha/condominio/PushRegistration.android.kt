package com.joha.condominio

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging

actual val nativePushPlatform: String = "android"

@Composable
actual fun rememberNativePushRegistration(
    onTokenReady: (String) -> Unit,
    onError: (String) -> Unit,
): () -> Unit {
    val context = LocalContext.current
    val fetchToken = {
        val firebaseApp = FirebaseApp.initializeApp(context)
        if (firebaseApp == null) {
            onError("Falta composeApp/google-services.json para configurar Firebase.")
        } else {
            FirebaseMessaging.getInstance().token
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val token = task.result
                        if (token.isNullOrBlank()) {
                            onError("Firebase no devolvió un token para este dispositivo.")
                        } else {
                            onTokenReady(token)
                        }
                    } else {
                        onError(task.exception?.message ?: "No se pudo obtener el token push de Firebase.")
                    }
                }
        }
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) fetchToken() else onError("Permite las notificaciones para activar push.")
    }
    return {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            fetchToken()
        }
    }
}
