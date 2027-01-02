package com.example.simple_gallery.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.serialization.NavBackStackSerializer
import com.example.simple_gallery.components.Tab

/** The selected tab and the open screens of each tab. Every stack starts with the tab's first screen. */
@Stable
class Navigator(selectedTab: MutableState<Tab>, private val stacks: Map<Tab, NavBackStack<Screen>>) {

    var selectedTab by selectedTab
        private set

    fun stack(tab: Tab): List<Screen> = stacks.getValue(tab)

    /** Selecting the tab that is already selected returns to its first screen. */
    fun select(tab: Tab) {
        if (tab == selectedTab) closeAll(tab) else selectedTab = tab
    }

    /** Selects [tab] and shows its first screen, whatever was open there. */
    fun selectFirstScreen(tab: Tab) {
        closeAll(tab)
        selectedTab = tab
    }

    /** Opens [screen] in the selected tab. Does nothing when it is already on top, as after a double tap. */
    fun open(screen: Screen) {
        val stack = stacks.getValue(selectedTab)
        if (stack.last() != screen) stack.add(screen)
    }

    /** Closes the top screen or, on a tab's first screen, returns to Discover. */
    fun back() {
        val stack = stacks.getValue(selectedTab)
        if (stack.size > 1) stack.removeAt(stack.lastIndex) else selectedTab = Tab.Discover
    }

    private fun closeAll(tab: Tab) {
        val stack = stacks.getValue(tab)
        while (stack.size > 1) stack.removeAt(stack.lastIndex)
    }
}

@Composable
fun rememberNavigator(): Navigator {
    val selectedTab = rememberSaveable { mutableStateOf(Tab.Discover) }
    val stacks = Tab.entries.associateWith { tab ->
        key(tab) {
            rememberSerializable(serializer = NavBackStackSerializer(Screen.serializer())) {
                NavBackStack(tab.firstScreen)
            }
        }
    }
    return remember { Navigator(selectedTab, stacks) }
}

internal val Tab.firstScreen: Screen
    get() = when (this) {
        Tab.Discover -> Screen.Discover
        Tab.Browse -> Screen.Browse
        Tab.Search -> Screen.Search
    }
