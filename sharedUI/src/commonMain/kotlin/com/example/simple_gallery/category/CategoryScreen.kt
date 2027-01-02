package com.example.simple_gallery.category

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.simple_gallery.components.CategoryImage
import com.example.simple_gallery.components.ChannelCard
import com.example.simple_gallery.components.ErrorMessage
import com.example.simple_gallery.components.LoadingIndicator
import com.example.simple_gallery.data.Category
import com.example.simple_gallery.data.Channel
import com.example.simple_gallery.theme.GalleryColors
import com.example.simple_gallery.theme.GalleryTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import simple_gallery.sharedui.generated.resources.Res
import simple_gallery.sharedui.generated.resources.back
import simple_gallery.sharedui.generated.resources.gallery_error_message
import simple_gallery.sharedui.generated.resources.gallery_error_title
import simple_gallery.sharedui.generated.resources.ic_arrow_back
import simple_gallery.sharedui.generated.resources.live_channels_count

@Composable
fun CategoryScreen(viewModel: CategoryViewModel, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CategoryScreen(
        category = viewModel.category,
        state = state,
        onBack = onBack,
        onRetry = viewModel::retry,
        modifier = modifier,
    )
}

@Composable
private fun CategoryScreen(
    category: Category,
    state: CategoryUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize()) {
        IconButton(onClick = onBack, modifier = Modifier.padding(start = 4.dp, top = 12.dp).size(48.dp)) {
            Icon(painter = painterResource(Res.drawable.ic_arrow_back), contentDescription = stringResource(Res.string.back))
        }
        when (state) {
            CategoryUiState.Loading -> {
                Header(category, channelCount = null, modifier = HeaderPadding)
                LoadingIndicator()
            }
            CategoryUiState.Failed -> {
                Header(category, channelCount = null, modifier = HeaderPadding)
                ErrorMessage(
                    title = stringResource(Res.string.gallery_error_title),
                    message = stringResource(Res.string.gallery_error_message),
                    onRetry = onRetry,
                )
            }
            is CategoryUiState.Content -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                item { Header(category, channelCount = state.channels.size, modifier = HeaderPadding) }
                items(state.channels, key = { it.id }) { channel ->
                    ChannelCard(channel, Modifier.padding(start = 16.dp, end = 16.dp, bottom = 24.dp))
                }
            }
        }
    }
}

private val HeaderPadding = Modifier.padding(horizontal = 16.dp, vertical = 20.dp)

/** @param channelCount null until the channels are loaded */
@Composable
private fun Header(category: Category, channelCount: Int?, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryImage(url = category.image, modifier = Modifier.size(width = 112.dp, height = 70.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = category.name,
                style = MaterialTheme.typography.headlineMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.semantics { heading() },
            )
            // Empty text keeps the line, so the name doesn't move when the count appears.
            Text(
                text = channelCount?.let { pluralStringResource(Res.plurals.live_channels_count, it, it) }.orEmpty(),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                color = GalleryColors.TextMuted,
            )
        }
    }
}

private val PreviewCategory = Category(2, "3D Models", "")

@Preview
@Composable
private fun CategoryContentPreview() {
    val channels = listOf("Bowling", "Microwave").mapIndexed { index, name ->
        Channel(id = index, name = name, image = "", preview = "", channelTypeId = 2, content = "")
    }
    GalleryTheme {
        CategoryScreen(PreviewCategory, CategoryUiState.Content(channels), onBack = {}, onRetry = {})
    }
}

@Preview
@Composable
private fun CategoryFailedPreview() {
    GalleryTheme {
        CategoryScreen(PreviewCategory, CategoryUiState.Failed, onBack = {}, onRetry = {})
    }
}
