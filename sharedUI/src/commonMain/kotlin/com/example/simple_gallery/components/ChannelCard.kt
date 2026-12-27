package com.example.simple_gallery.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.simple_gallery.data.Channel
import com.example.simple_gallery.data.ChannelType
import com.example.simple_gallery.theme.GalleryColors
import org.jetbrains.compose.resources.stringResource
import simple_gallery.sharedui.generated.resources.Res
import simple_gallery.sharedui.generated.resources.channel_type_model_3d
import simple_gallery.sharedui.generated.resources.channel_type_video

@Composable
fun ChannelCard(channel: Channel, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        RemoteImage(
            url = channel.preview,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RemoteImage(url = channel.image, shape = CircleShape, modifier = Modifier.size(40.dp))
            Column {
                Text(
                    text = channel.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                channel.type.label()?.let {
                    Text(text = it, style = MaterialTheme.typography.bodySmall, color = GalleryColors.TextMuted)
                }
            }
        }
    }
}

@Composable
private fun ChannelType.label(): String? = when (this) {
    ChannelType.Video -> stringResource(Res.string.channel_type_video)
    ChannelType.Model3D -> stringResource(Res.string.channel_type_model_3d)
    ChannelType.Unknown -> null
}
