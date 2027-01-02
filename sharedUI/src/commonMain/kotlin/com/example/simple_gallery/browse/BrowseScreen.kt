package com.example.simple_gallery.browse

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.simple_gallery.components.CategoryCoverCard
import com.example.simple_gallery.components.ChannelCard
import com.example.simple_gallery.components.ErrorMessage
import com.example.simple_gallery.components.LoadingIndicator
import com.example.simple_gallery.data.Category
import com.example.simple_gallery.data.Channel
import com.example.simple_gallery.theme.GalleryColors
import com.example.simple_gallery.theme.GalleryTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import simple_gallery.sharedui.generated.resources.Res
import simple_gallery.sharedui.generated.resources.browse_categories
import simple_gallery.sharedui.generated.resources.browse_live_channels
import simple_gallery.sharedui.generated.resources.gallery_error_message
import simple_gallery.sharedui.generated.resources.gallery_error_title
import simple_gallery.sharedui.generated.resources.tab_browse

enum class BrowseTab(val label: StringResource) {
    Categories(Res.string.browse_categories),
    LiveChannels(Res.string.browse_live_channels),
}

@Composable
fun BrowseScreen(
    viewModel: BrowseViewModel,
    selectedTab: BrowseTab,
    onSelectTab: (BrowseTab) -> Unit,
    onOpenCategory: (Category) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    BrowseScreen(
        state = state,
        selectedTab = selectedTab,
        onSelectTab = onSelectTab,
        onOpenCategory = onOpenCategory,
        onRetry = viewModel::retry,
        modifier = modifier,
    )
}

@Composable
private fun BrowseScreen(
    state: BrowseUiState,
    selectedTab: BrowseTab,
    onSelectTab: (BrowseTab) -> Unit,
    onOpenCategory: (Category) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Remembered here, so each list keeps its position while the other one is shown.
    val categoriesListState = rememberLazyListState()
    val channelsListState = rememberLazyListState()

    Column(modifier.fillMaxSize()) {
        Text(
            text = stringResource(Res.string.tab_browse),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier
                .padding(start = 16.dp, top = 20.dp, end = 16.dp, bottom = 16.dp)
                .semantics { heading() },
        )
        BrowseTabs(selected = selectedTab, onSelect = onSelectTab)
        when (state) {
            BrowseUiState.Loading -> LoadingIndicator()
            BrowseUiState.Failed -> ErrorMessage(
                title = stringResource(Res.string.gallery_error_title),
                message = stringResource(Res.string.gallery_error_message),
                onRetry = onRetry,
            )
            is BrowseUiState.Content -> when (selectedTab) {
                BrowseTab.Categories -> Categories(state.categories, onOpenCategory, categoriesListState)
                BrowseTab.LiveChannels -> LiveChannels(state.channels, channelsListState)
            }
        }
    }
}

@Composable
private fun BrowseTabs(selected: BrowseTab, onSelect: (BrowseTab) -> Unit, modifier: Modifier = Modifier) {
    PrimaryTabRow(
        selectedTabIndex = selected.ordinal,
        modifier = modifier,
        containerColor = GalleryColors.Background,
        indicator = {
            TabRowDefaults.PrimaryIndicator(
                modifier = Modifier.tabIndicatorOffset(selected.ordinal, matchContentSize = true),
                width = Dp.Unspecified,
                shape = RectangleShape,
            )
        },
        divider = { HorizontalDivider(color = GalleryColors.SurfaceHover) },
    ) {
        BrowseTab.entries.forEach { tab ->
            Tab(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                selectedContentColor = GalleryColors.Primary,
                unselectedContentColor = GalleryColors.TextMuted,
                text = {
                    Text(
                        text = stringResource(tab.label),
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
        }
    }
}

@Composable
private fun Categories(
    categories: List<CategorySummary>,
    onOpenCategory: (Category) -> Unit,
    listState: LazyListState,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        contentPadding = ListPadding,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        items(categories, key = { it.category.id }) { summary ->
            CategoryCoverCard(summary, onClick = { onOpenCategory(summary.category) })
        }
    }
}

@Composable
private fun LiveChannels(channels: List<Channel>, listState: LazyListState, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        contentPadding = ListPadding,
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        items(channels, key = { it.id }) { ChannelCard(it) }
    }
}

private val ListPadding = PaddingValues(start = 16.dp, top = 20.dp, end = 16.dp, bottom = 24.dp)

private val PreviewContent = BrowseUiState.Content(
    categories = listOf(
        CategorySummary(Category(1, "Particules", ""), channelCount = 2, coverPreviews = listOf("", "")),
        CategorySummary(Category(2, "3D Models", ""), channelCount = 1, coverPreviews = listOf("")),
    ),
    channels = listOf("Cup", "Blue particules", "Oscar").mapIndexed { index, name ->
        Channel(id = index, name = name, image = "", preview = "", channelTypeId = 1, content = "")
    },
)

@Preview
@Composable
private fun BrowseCategoriesPreview() {
    GalleryTheme {
        BrowseScreen(
            state = PreviewContent,
            selectedTab = BrowseTab.Categories,
            onSelectTab = {},
            onOpenCategory = {},
            onRetry = {},
        )
    }
}

@Preview
@Composable
private fun BrowseLiveChannelsPreview() {
    GalleryTheme {
        BrowseScreen(
            state = PreviewContent,
            selectedTab = BrowseTab.LiveChannels,
            onSelectTab = {},
            onOpenCategory = {},
            onRetry = {},
        )
    }
}
