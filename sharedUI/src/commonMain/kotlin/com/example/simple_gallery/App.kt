package com.example.simple_gallery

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.simple_gallery.browse.BrowseScreen
import com.example.simple_gallery.browse.BrowseTab
import com.example.simple_gallery.components.BottomBar
import com.example.simple_gallery.components.Tab
import com.example.simple_gallery.discover.DiscoverScreen
import com.example.simple_gallery.theme.GalleryColors
import com.example.simple_gallery.theme.GalleryTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun App() {
    GalleryTheme {
        var selectedTab by rememberSaveable { mutableStateOf(Tab.Discover) }
        var browseTab by rememberSaveable { mutableStateOf(BrowseTab.Categories) }
        // Keeps each tab's scroll position while another tab is open.
        val tabStates = rememberSaveableStateHolder()

        Column(Modifier.fillMaxSize().background(GalleryColors.Background)) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
            ) {
                tabStates.SaveableStateProvider(selectedTab) {
                    when (selectedTab) {
                        Tab.Discover -> DiscoverScreen(
                            viewModel = koinViewModel(),
                            onShowMore = {
                                browseTab = BrowseTab.LiveChannels
                                selectedTab = Tab.Browse
                            },
                        )
                        Tab.Browse -> BrowseScreen(
                            viewModel = koinViewModel(),
                            selectedTab = browseTab,
                            onSelectTab = { browseTab = it },
                        )
                        // Replaced when the Search design is built.
                        Tab.Search -> Text(
                            text = stringResource(selectedTab.label),
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        )
                    }
                }
            }
            BottomBar(selected = selectedTab, onSelect = { selectedTab = it })
        }
    }
}
