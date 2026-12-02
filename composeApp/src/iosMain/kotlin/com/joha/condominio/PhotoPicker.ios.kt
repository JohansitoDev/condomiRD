package com.joha.condominio

import androidx.compose.runtime.Composable

@Composable
actual fun rememberPhotoPicker(
    onPhotoPicked: (ByteArray, String) -> Unit,
    onError: (String) -> Unit,
): () -> Unit = {
    onError("La selección de fotos todavía no está disponible en iOS.")
}
