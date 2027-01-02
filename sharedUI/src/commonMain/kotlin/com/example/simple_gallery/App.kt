package com.example.simple_gallery

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.simple_gallery.browse.BrowseScreen
import com.example.simple_gallery.browse.BrowseTab
import com.example.simple_gallery.category.CategoryScreen
import com.example.simple_gallery.components.BottomBar
import com.example.simple_gallery.components.Tab
import com.example.simple_gallery.discover.DiscoverScreen
import com.example.simple_gallery.navigation.Navigator
import com.example.simple_gallery.navigation.Screen
import com.example.simple_gallery.navigation.rememberNavigator
import com.example.simple_gallery.theme.GalleryColors
import com.example.simple_gallery.theme.GalleryTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private const val FADE_MILLIS = 200

@Composable
fun App() {
    GalleryTheme {
        val navigator = rememberNavigator()

        Column(Modifier.fillMaxSize().background(GalleryColors.Background)) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
            ) {
                NavDisplay(
                    entries = rememberVisibleEntries(navigator),
                    modifier = Modifier.fillMaxSize(),
                    transitionSpec = { fade() },
                    popTransitionSpec = { fade() },
                    onBack = navigator::back,
                )
            }
            BottomBar(selected = navigator.selectedTab, onSelect = navigator::select)
        }
    }
}

private fun fade() = ContentTransform(fadeIn(tween(FADE_MILLIS)), fadeOut(tween(FADE_MILLIS)))

/** Entries of the selected tab, on top of those of Discover, which is where going back ends. */
@Composable
private fun rememberVisibleEntries(navigator: Navigator): List<NavEntry<Screen>> {
    var browseTab by rememberSaveable { mutableStateOf(BrowseTab.Categories) }

    @Composable
    fun Content(screen: Screen) {
        when (screen) {
            Screen.Discover -> DiscoverScreen(
                viewModel = koinViewModel(),
                onOpenCategory = { navigator.open(Screen.CategoryDetail(it)) },
                onShowMore = {
                    browseTab = BrowseTab.LiveChannels
                    navigator.selectFirstScreen(Tab.Browse)
                },
            )
            Screen.Browse -> BrowseScreen(
                viewModel = koinViewModel(),
                selectedTab = browseTab,
                onSelectTab = { browseTab = it },
                onOpenCategory = { navigator.open(Screen.CategoryDetail(it)) },
            )
            // Replaced when the Search design is built.
            Screen.Search -> Text(
                text = stringResource(Tab.Search.label),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
            is Screen.CategoryDetail -> CategoryScreen(
                viewModel = koinViewModel { parametersOf(screen.category) },
                onBack = navigator::back,
            )
        }
    }

    // Entries of every tab are remembered, also the hidden ones, so they keep their view models and scroll positions.
    val entries = Tab.entries.associateWith { tab ->
        key(tab) {
            rememberDecoratedNavEntries(
                backStack = navigator.stack(tab),
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                // The tab is part of the key, because the same category can be open in two tabs.
                entryProvider = { screen -> NavEntry(screen, contentKey = "$tab/$screen") { Content(it) } },
            )
        }
    }
    val discover = entries.getValue(Tab.Discover)
    return if (navigator.selectedTab == Tab.Discover) discover else discover + entries.getValue(navigator.selectedTab)
}
