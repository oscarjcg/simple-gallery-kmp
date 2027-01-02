package com.example.simple_gallery.browse

import com.example.simple_gallery.channelJson
import com.example.simple_gallery.respondJson
import com.example.simple_gallery.testApi
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class BrowseViewModelTest {

    private var oneCategoryFails = false

    private val api = testApi { request ->
        when (request.url.encodedPath) {
            "/api/channel" -> respondJson(channelsJson(5, 1, 4, 2, 3))
            "/api/category" -> respondJson(
                """[{"id":1,"name":"Many","image":"a"},{"id":2,"name":"One","image":"b"},""" +
                    """{"id":3,"name":"Empty","image":"c"}]""",
            )
            "/api/category/byname/Many/channels" -> respondJson(channelsJson(4, 2, 3))
            "/api/category/byname/One/channels" ->
                if (oneCategoryFails) respondError(HttpStatusCode.InternalServerError) else respondJson(channelsJson(5))
            "/api/category/byname/Empty/channels" -> respondJson("[]")
            else -> respondError(HttpStatusCode.NotFound)
        }
    }

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun summarizesEachCategory() = runTest {
        val content = assertIs<BrowseUiState.Content>(BrowseViewModel(api).awaitResult())

        assertEquals(listOf("Many", "One", "Empty"), content.categories.map { it.category.name })
        assertEquals(listOf(3, 1, 0), content.categories.map { it.channelCount })
        assertEquals(
            listOf(listOf("preview4", "preview2"), listOf("preview5"), emptyList()),
            content.categories.map { it.coverPreviews },
        )
    }

    @Test
    fun listsAllChannelsInApiOrder() = runTest {
        val content = assertIs<BrowseUiState.Content>(BrowseViewModel(api).awaitResult())

        assertEquals(listOf(5, 1, 4, 2, 3), content.channels.map { it.id })
    }

    @Test
    fun retryLoadsContentAfterOneCategoryFails() = runTest {
        oneCategoryFails = true
        val viewModel = BrowseViewModel(api)
        assertEquals(BrowseUiState.Failed, viewModel.awaitResult())

        oneCategoryFails = false
        viewModel.retry()

        assertIs<BrowseUiState.Content>(viewModel.awaitResult())
    }

    private fun channelsJson(vararg ids: Int) = ids.joinToString(",", "[", "]") { channelJson(it) }

    private suspend fun BrowseViewModel.awaitResult() = state.first { it != BrowseUiState.Loading }
}
