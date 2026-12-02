package com.joha.condominio

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp

expect fun decodePhoto(bytes: ByteArray): ImageBitmap?

@Composable
fun PhotoImage(
    bytes: ByteArray?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val bitmap = remember(bytes) { bytes?.let(::decodePhoto) }
    if (bitmap == null) {
        Box(
            modifier.clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF2878FF).copy(alpha = 0.16f)),
        )
    } else {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            modifier = modifier.clip(RoundedCornerShape(18.dp)),
            contentScale = ContentScale.Crop,
        )
    }
}
