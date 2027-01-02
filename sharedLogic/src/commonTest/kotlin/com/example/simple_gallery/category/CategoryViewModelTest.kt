package com.example.simple_gallery.category

import com.example.simple_gallery.channelJson
import com.example.simple_gallery.data.Category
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

@OptIn(ExperimentalCoroutinesApi::class)
class CategoryViewModelTest {

    private val category = Category(2, "3D Models", "image")

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun listsTheChannelsOfTheCategoryInApiOrder() = runTest {
        val api = testApi { request ->
            assertEquals("/api/category/byname/3D%20Models/channels", request.url.encodedPath)
            respondJson("[${channelJson(8)},${channelJson(6)}]")
        }

        assertEquals(listOf(8, 6), CategoryViewModel(category, api).awaitChannelIds())
    }

    @Test
    fun categoryWithoutChannelsIsNotAFailure() = runTest {
        val api = testApi { respondJson("[]") }

        assertEquals(CategoryUiState.Content(emptyList()), CategoryViewModel(category, api).awaitResult())
    }

    @Test
    fun retryLoadsChannelsAfterAFailure() = runTest {
        var fails = true
        val api = testApi {
            if (fails) respondError(HttpStatusCode.InternalServerError) else respondJson("[${channelJson(6)}]")
        }
        val viewModel = CategoryViewModel(category, api)
        assertEquals(CategoryUiState.Failed, viewModel.awaitResult())

        fails = false
        viewModel.retry()

        assertEquals(listOf(6), viewModel.awaitChannelIds())
    }

    private suspend fun CategoryViewModel.awaitResult() = state.first { it != CategoryUiState.Loading }

    private suspend fun CategoryViewModel.awaitChannelIds() =
        (awaitResult() as? CategoryUiState.Content)?.channels?.map { it.id }
}
