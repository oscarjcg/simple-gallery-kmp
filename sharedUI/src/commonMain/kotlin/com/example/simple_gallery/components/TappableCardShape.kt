package com.example.simple_gallery.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** Keeps the touch effect inside a card. Only the top is rounded, because the bottom corners would cut into the text. */
internal val TappableCardShape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
