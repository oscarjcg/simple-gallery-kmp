package com.example.simple_gallery.navigation

import androidx.compose.runtime.mutableStateOf
import androidx.navigation3.runtime.NavBackStack
import com.example.simple_gallery.components.Tab
import com.example.simple_gallery.data.Category
import kotlin.test.Test
import kotlin.test.assertEquals

class NavigatorTest {

    private val navigator = Navigator(
        selectedTab = mutableStateOf(Tab.Discover),
        stacks = Tab.entries.associateWith { NavBackStack(it.firstScreen) },
    )
    private val particules = Screen.CategoryDetail(Category(1, "Particules", "a"))
    private val models = Screen.CategoryDetail(Category(2, "3D Models", "b"))

    @Test
    fun eachTabKeepsItsOwnScreens() {
        navigator.open(particules)
        navigator.select(Tab.Browse)
        navigator.open(models)
        navigator.select(Tab.Discover)

        assertEquals(Tab.Discover, navigator.selectedTab)
        assertEquals(listOf(Screen.Discover, particules), navigator.stack(Tab.Discover))
        assertEquals(listOf(Screen.Browse, models), navigator.stack(Tab.Browse))
    }

    @Test
    fun backClosesTheScreenThenReturnsToDiscover() {
        navigator.select(Tab.Browse)
        navigator.open(models)

        navigator.back()
        assertEquals(Tab.Browse, navigator.selectedTab)
        assertEquals(listOf<Screen>(Screen.Browse), navigator.stack(Tab.Browse))

        navigator.back()
        assertEquals(Tab.Discover, navigator.selectedTab)
        assertEquals(listOf<Screen>(Screen.Browse), navigator.stack(Tab.Browse))
    }

    @Test
    fun selectingTheSelectedTabReturnsToItsFirstScreen() {
        navigator.open(particules)

        navigator.select(Tab.Discover)

        assertEquals(listOf<Screen>(Screen.Discover), navigator.stack(Tab.Discover))
    }

    @Test
    fun selectFirstScreenClosesWhatWasOpenInThatTab() {
        navigator.select(Tab.Browse)
        navigator.open(models)
        navigator.select(Tab.Discover)

        navigator.selectFirstScreen(Tab.Browse)

        assertEquals(Tab.Browse, navigator.selectedTab)
        assertEquals(listOf<Screen>(Screen.Browse), navigator.stack(Tab.Browse))
    }

    @Test
    fun openingTheSameScreenTwiceAddsItOnce() {
        navigator.open(models)
        navigator.open(models)

        assertEquals(listOf(Screen.Discover, models), navigator.stack(Tab.Discover))
    }
}
