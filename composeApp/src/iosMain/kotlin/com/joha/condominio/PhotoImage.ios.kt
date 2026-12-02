package com.joha.condominio

import androidx.compose.ui.graphics.ImageBitmap
import org.jetbrains.skia.Image
import org.jetbrains.skia.toComposeImageBitmap

actual fun decodePhoto(bytes: ByteArray): ImageBitmap? =
    Image.makeFromEncoded(bytes).toComposeImageBitmap()
