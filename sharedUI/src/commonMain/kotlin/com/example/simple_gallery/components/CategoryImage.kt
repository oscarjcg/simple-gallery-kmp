package com.example.simple_gallery.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.Image
import coil3.compose.AsyncImage
import com.example.simple_gallery.theme.GalleryColors

private const val LOGO_SCALE = 0.83f

/** Photos fill the card. Transparent images are logos, so they get some space around them. */
@Composable
fun CategoryImage(url: String, modifier: Modifier = Modifier) {
    var isLogo by remember(url) { mutableStateOf(false) }

    Box(
        modifier = modifier.clip(RoundedCornerShape(12.dp)).background(GalleryColors.SurfaceRaised),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = url,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            onSuccess = { isLogo = it.result.image.hasTransparency() },
            modifier = Modifier.fillMaxSize(if (isLogo) LOGO_SCALE else 1f),
        )
    }
}

internal expect fun Image.hasTransparency(): Boolean
