package com.example.simple_gallery.components

import coil3.BitmapImage
import coil3.Image

internal actual fun Image.hasTransparency(): Boolean = this is BitmapImage && bitmap.hasAlpha()
