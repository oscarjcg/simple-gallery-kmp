package com.example.simple_gallery.discover

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.simple_gallery.components.CategoryCard
import com.example.simple_gallery.components.ChannelCard
import com.example.simple_gallery.components.ErrorMessage
import com.example.simple_gallery.components.RemoteImage
import com.example.simple_gallery.components.SectionTitle
import com.example.simple_gallery.data.Category
import com.example.simple_gallery.data.Channel
import com.example.simple_gallery.theme.GalleryColors
import com.example.simple_gallery.theme.GalleryTheme
import org.jetbrains.compose.resources.stringResource
import simple_gallery.sharedui.generated.resources.Res
import simple_gallery.sharedui.generated.resources.app_name
import simple_gallery.sharedui.generated.resources.discover_error_message
import simple_gallery.sharedui.generated.resources.discover_error_title
import simple_gallery.sharedui.generated.resources.loading
import simple_gallery.sharedui.generated.resources.popular_channels
import simple_gallery.sharedui.generated.resources.recommended
import simple_gallery.sharedui.generated.resources.recommended_categories
import simple_gallery.sharedui.generated.resources.recommended_simulation
import simple_gallery.sharedui.generated.resources.show_more
import simple_gallery.sharedui.generated.resources.tab_discover

private val SideMargin = 16.dp
private val SectionGap = 22.dp
private val TitleGap = 14.dp
private const val CATEGORY_COLUMNS = 2

@Composable
fun DiscoverScreen(viewModel: DiscoverViewModel, onShowMore: () -> Unit, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DiscoverScreen(state = state, onRetry = viewModel::retry, onShowMore = onShowMore, modifier = modifier)
}

@Composable
private fun DiscoverScreen(
    state: DiscoverUiState,
    onRetry: () -> Unit,
    onShowMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state) {
        DiscoverUiState.Loading -> Loading(modifier)
        DiscoverUiState.Failed -> ErrorMessage(
            title = stringResource(Res.string.discover_error_title),
            message = stringResource(Res.string.discover_error_message),
            onRetry = onRetry,
            modifier = modifier,
        )
        is DiscoverUiState.Content -> Content(state, onShowMore, modifier)
    }
}

@Composable
private fun Loading(modifier: Modifier = Modifier) {
    val description = stringResource(Res.string.loading)
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(Modifier.semantics { contentDescription = description })
    }
}

@Composable
private fun Content(content: DiscoverUiState.Content, onShowMore: () -> Unit, modifier: Modifier = Modifier) {
    val sideMargin = Modifier.padding(horizontal = SideMargin)

    LazyColumn(modifier = modifier.fillMaxSize(), contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)) {
        item { Header(sideMargin) }

        item {
            SectionTitle(
                text = stringResource(Res.string.popular_channels),
                modifier = sideMargin.padding(top = SectionGap, bottom = TitleGap),
            )
        }
        item { PopularChannels(content.popularChannels) }

        item {
            SectionTitle(
                text = stringResource(Res.string.recommended),
                highlight = stringResource(Res.string.recommended_categories),
                modifier = sideMargin.padding(top = SectionGap, bottom = TitleGap),
            )
        }
        items(content.categories.chunked(CATEGORY_COLUMNS)) { CategoryRow(it, sideMargin) }

        item {
            SectionTitle(
                text = stringResource(Res.string.recommended),
                highlight = stringResource(Res.string.recommended_simulation),
                // Category rows already leave 12 below them.
                modifier = sideMargin.padding(top = SectionGap - 12.dp, bottom = TitleGap),
            )
        }
        items(content.recommendedChannels, key = { it.id }) { channel ->
            ChannelCard(channel, sideMargin.padding(bottom = 24.dp))
        }

        item { ShowMoreButton(onShowMore, sideMargin) }
    }
}

@Composable
private fun Header(modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = stringResource(Res.string.app_name),
            style = MaterialTheme.typography.titleSmall,
            color = GalleryColors.TextMuted,
        )
        Text(
            text = stringResource(Res.string.tab_discover),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Composable
private fun PopularChannels(channels: List<Channel>, modifier: Modifier = Modifier) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = SideMargin),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        items(channels, key = { it.id }) { channel ->
            Column(
                modifier = Modifier.width(68.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                RemoteImage(url = channel.image, shape = CircleShape, modifier = Modifier.size(64.dp))
                // Always two lines high, so the row keeps its height while it scrolls.
                Text(
                    text = channel.name,
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun CategoryRow(categories: List<Category>, modifier: Modifier = Modifier) {
    Row(modifier = modifier.padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        categories.forEach { CategoryCard(it, Modifier.weight(1f)) }
        repeat(CATEGORY_COLUMNS - categories.size) { Spacer(Modifier.weight(1f)) }
    }
}

@Composable
private fun ShowMoreButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        border = BorderStroke(1.dp, GalleryColors.OutlineButton),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = GalleryColors.PrimaryLight),
        modifier = modifier.fillMaxWidth().heightIn(min = 50.dp),
    ) {
        Text(stringResource(Res.string.show_more))
    }
}

@Preview
@Composable
private fun DiscoverContentPreview() {
    val channels = listOf("Cup", "Blue particules", "Oscar", "Bowling", "Ice cube").mapIndexed { index, name ->
        Channel(id = index, name = name, image = "", preview = "", channelTypeId = 1 + index % 2, content = "")
    }
    GalleryTheme {
        DiscoverScreen(
            state = DiscoverUiState.Content(
                popularChannels = channels,
                categories = listOf(Category(1, "Particules", ""), Category(2, "3D Models", "")),
                recommendedChannels = channels.take(4),
            ),
            onRetry = {},
            onShowMore = {},
        )
    }
}

@Preview
@Composable
private fun DiscoverFailedPreview() {
    GalleryTheme {
        DiscoverScreen(state = DiscoverUiState.Failed, onRetry = {}, onShowMore = {})
    }
}
