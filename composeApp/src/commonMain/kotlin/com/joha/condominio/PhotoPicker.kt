package com.joha.condominio

import androidx.compose.runtime.Composable

@Composable
expect fun rememberPhotoPicker(
    onPhotoPicked: (ByteArray, String) -> Unit,
    onError: (String) -> Unit,
): () -> Unit
