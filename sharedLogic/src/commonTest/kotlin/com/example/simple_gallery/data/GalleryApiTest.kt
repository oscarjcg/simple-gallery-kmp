package com.example.simple_gallery.data

import com.example.simple_gallery.CATEGORIES_JSON
import com.example.simple_gallery.channelJson
import com.example.simple_gallery.respondJson
import com.example.simple_gallery.testApi
import io.ktor.client.engine.mock.respondError
import io.ktor.client.plugins.ServerResponseException
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class GalleryApiTest {

    @Test
    fun readsChannelsAndTheirTypes() = runTest {
        val api = testApi { request ->
            assertEquals("https://example.test/api/channel", request.url.toString())
            respondJson("[${channelJson(1, typeId = 1)},${channelJson(2, typeId = 2)},${channelJson(3, typeId = 9)}]")
        }

        val channels = api.channels()

        assertEquals(Channel(1, "Channel 1", "image1", "preview1", 1, "content1"), channels.first())
        assertEquals(
            listOf(ChannelType.Video, ChannelType.Model3D, ChannelType.Unknown),
            channels.map { it.type },
        )
    }

    @Test
    fun readsCategoriesWithoutChannels() = runTest {
        val api = testApi { request ->
            assertEquals("https://example.test/api/category", request.url.toString())
            respondJson(CATEGORIES_JSON)
        }

        assertEquals(listOf(Category(1, "Particules", "particules.jpeg")), api.categories())
    }

    @Test
    fun encodesTheCategoryNameInTheAddress() = runTest {
        val api = testApi { request ->
            assertEquals("https://example.test/api/category/byname/3D%20Models/channels", request.url.toString())
            respondJson("[${channelJson(6)}]")
        }

        assertEquals(listOf(6), api.categoryChannels("3D Models").map { it.id })
    }

    @Test
    fun sendsExtraHeaders() = runTest {
        val api = testApi(headers = mapOf("X-Test" to "yes")) { request ->
            assertEquals("yes", request.headers["X-Test"])
            respondJson("[]")
        }

        assertEquals(emptyList(), api.channels())
    }

    @Test
    fun failsOnServerError() = runTest {
        val api = testApi { respondError(HttpStatusCode.InternalServerError) }

        assertFailsWith<ServerResponseException> { api.channels() }
    }
}
