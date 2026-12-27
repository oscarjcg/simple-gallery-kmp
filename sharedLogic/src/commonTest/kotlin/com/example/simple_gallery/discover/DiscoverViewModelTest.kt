package com.example.simple_gallery.discover

import com.example.simple_gallery.CATEGORIES_JSON
import com.example.simple_gallery.channelJson
import com.example.simple_gallery.data.GalleryApi
import com.example.simple_gallery.respondJson
import com.example.simple_gallery.testApi
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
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
class DiscoverViewModelTest {

    private var categoriesFail = false

    private val api: GalleryApi = testApi { request ->
        when {
            request.url.encodedPath == "/api/channel" ->
                respondJson((1..6).joinToString(",", "[", "]") { channelJson(it) })
            categoriesFail -> respondError(HttpStatusCode.InternalServerError)
            else -> respondJson(CATEGORIES_JSON)
        }
    }

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun recommendsFirstFourChannelsInApiOrder() = runTest {
        val content = assertIs<DiscoverUiState.Content>(DiscoverViewModel(api).awaitResult())

        assertEquals((1..6).toList(), content.popularChannels.map { it.id })
        assertEquals(listOf(1, 2, 3, 4), content.recommendedChannels.map { it.id })
        assertEquals(listOf("Particules"), content.categories.map { it.name })
    }

    @Test
    fun retryLoadsContentAfterAFailure() = runTest {
        categoriesFail = true
        val viewModel = DiscoverViewModel(api)
        assertEquals(DiscoverUiState.Failed, viewModel.awaitResult())

        categoriesFail = false
        viewModel.retry()

        assertIs<DiscoverUiState.Content>(viewModel.awaitResult())
    }

    @Test
    fun webPageInsteadOfDataIsAFailure() = runTest {
        val htmlApi = testApi {
            respond("<html></html>", headers = headersOf(HttpHeaders.ContentType, ContentType.Text.Html.toString()))
        }

        assertEquals(DiscoverUiState.Failed, DiscoverViewModel(htmlApi).awaitResult())
    }

    private suspend fun DiscoverViewModel.awaitResult() = state.first { it != DiscoverUiState.Loading }
}
