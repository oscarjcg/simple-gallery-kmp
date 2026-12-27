package com.example.simple_gallery.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.example.simple_gallery.theme.GalleryColors

/** @param highlight extra words shown in teal after [text] */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, highlight: String? = null) {
    Text(
        text = buildAnnotatedString {
            append(text)
            if (highlight != null) {
                append(" ")
                withStyle(SpanStyle(color = GalleryColors.Primary)) { append(highlight) }
            }
        },
        style = MaterialTheme.typography.titleLarge,
        modifier = modifier.semantics { heading() },
    )
}
