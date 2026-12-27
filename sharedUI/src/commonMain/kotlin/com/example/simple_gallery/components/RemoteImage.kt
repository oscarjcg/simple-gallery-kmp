package com.example.simple_gallery.components

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.example.simple_gallery.theme.GalleryColors

/** Image from the network. It has no description because the name is always shown next to it. */
@Composable
fun RemoteImage(url: String, shape: Shape, modifier: Modifier = Modifier) {
    AsyncImage(
        model = url,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.clip(shape).background(GalleryColors.SurfaceRaised),
    )
}
