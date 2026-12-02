package com.joha.condominio

import androidx.compose.runtime.Composable

expect val nativePushPlatform: String

@Composable
expect fun rememberNativePushRegistration(
    onTokenReady: (String) -> Unit,
    onError: (String) -> Unit,
): () -> Unit
