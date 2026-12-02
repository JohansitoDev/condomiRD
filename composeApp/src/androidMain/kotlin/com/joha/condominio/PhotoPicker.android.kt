package com.joha.condominio

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import java.io.ByteArrayOutputStream

@Composable
actual fun rememberPhotoPicker(
    onPhotoPicked: (ByteArray, String) -> Unit,
    onError: (String) -> Unit,
): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val contentType = context.contentResolver.getType(uri)
            if (contentType == null || contentType !in setOf("image/jpeg", "image/png", "image/webp")) {
                onError("Selecciona una imagen JPG, PNG o WebP.")
            } else {
                val stream = context.contentResolver.openInputStream(uri)
                if (stream == null) {
                    onError("No se pudo leer la imagen seleccionada.")
                } else {
                    stream.use { input ->
                        val output = ByteArrayOutputStream()
                        val buffer = ByteArray(8192)
                        var total = 0
                        var tooLarge = false
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            total += count
                            if (total > 5 * 1024 * 1024) {
                                tooLarge = true
                                break
                            }
                            output.write(buffer, 0, count)
                        }
                        if (tooLarge) {
                            onError("La imagen no puede superar 5 MB.")
                        } else {
                            onPhotoPicked(output.toByteArray(), contentType)
                        }
                    }
                }
            }
        }
    }
    return { launcher.launch("image/*") }
}
