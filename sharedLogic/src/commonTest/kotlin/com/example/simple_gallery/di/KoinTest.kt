package com.example.simple_gallery.di

import com.example.simple_gallery.CATEGORIES_JSON
import com.example.simple_gallery.browse.BrowseUiState
import com.example.simple_gallery.browse.BrowseViewModel
import com.example.simple_gallery.category.CategoryViewModel
import com.example.simple_gallery.channelJson
import com.example.simple_gallery.data.Category
import com.example.simple_gallery.data.GalleryApi
import com.example.simple_gallery.discover.DiscoverUiState
import com.example.simple_gallery.discover.DiscoverViewModel
import com.example.simple_gallery.respondJson
import com.example.simple_gallery.testApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertSame

@OptIn(ExperimentalCoroutinesApi::class)
class KoinTest {

    private val gallery = galleryModule("https://example.test/", emptyMap())

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun sharesOneApi() {
        val koin = koinApplication { modules(gallery) }.koin

        assertSame(koin.get<GalleryApi>(), koin.get<GalleryApi>())
    }

    @Test
    fun givesTheApiToTheViewModels() = runTest {
        val fakeApi = testApi { request ->
            respondJson(if (request.url.encodedPath == "/api/category") CATEGORIES_JSON else "[${channelJson(1)}]")
        }
        val koin = koinApplication { modules(gallery, module { single { fakeApi } }) }.koin

        val discover = koin.get<DiscoverViewModel>().state.first { it != DiscoverUiState.Loading }
        val browse = koin.get<BrowseViewModel>().state.first { it != BrowseUiState.Loading }

        assertIs<DiscoverUiState.Content>(discover)
        assertIs<BrowseUiState.Content>(browse)
    }

    @Test
    fun givesTheOpenedCategoryToTheCategoryViewModel() {
        val fakeApi = testApi { respondJson("[]") }
        val koin = koinApplication { modules(gallery, module { single { fakeApi } }) }.koin
        val category = Category(2, "3D Models", "image")

        assertEquals(category, koin.get<CategoryViewModel> { parametersOf(category) }.category)
    }
}
