package com.example.simple_gallery.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.simple_gallery.browse.CategorySummary
import com.example.simple_gallery.theme.GalleryColors
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import simple_gallery.sharedui.generated.resources.Res
import simple_gallery.sharedui.generated.resources.ic_chevron_right
import simple_gallery.sharedui.generated.resources.live_channels_count

/** Category with a cover made from the previews of its channels. */
@Composable
fun CategoryCoverCard(summary: CategorySummary, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.clip(TappableCardShape).clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Cover(summary.coverPreviews)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = summary.category.name,
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp, lineHeight = 24.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = pluralStringResource(
                        Res.plurals.live_channels_count,
                        summary.channelCount,
                        summary.channelCount,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = GalleryColors.TextMuted,
                )
            }
            Icon(
                painter = painterResource(Res.drawable.ic_chevron_right),
                contentDescription = null,
                tint = GalleryColors.TextMuted,
            )
        }
    }
}

@Composable
private fun Cover(previews: List<String>, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(12.dp)
    // Without channels there is nothing to show, so the empty cover gets the placeholder colour.
    val background = if (previews.isEmpty()) GalleryColors.SurfaceRaised else GalleryColors.Background

    Row(
        modifier = modifier.fillMaxWidth().height(176.dp).clip(shape).background(background),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        previews.forEach { RemoteImage(url = it, shape = RectangleShape, modifier = Modifier.weight(1f).fillMaxHeight()) }
    }
}
