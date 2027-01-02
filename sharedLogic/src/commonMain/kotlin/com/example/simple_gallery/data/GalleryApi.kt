package com.example.simple_gallery.data

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.encodeURLPathPart
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class GalleryApi internal constructor(private val client: HttpClient) {

    suspend fun channels(): List<Channel> = client.get("api/channel").body()

    suspend fun categories(): List<Category> = client.get("api/category").body()

    suspend fun categoryChannels(categoryName: String): List<Channel> =
        client.get("api/category/byname/${categoryName.encodeURLPathPart()}/channels").body()
}

/** @param baseUrl must end with a slash */
internal fun HttpClientConfig<*>.configureGalleryClient(
    baseUrl: String,
    headers: Map<String, String> = emptyMap(),
) {
    expectSuccess = true
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
    install(HttpTimeout) {
        connectTimeoutMillis = 10_000
        requestTimeoutMillis = 15_000
    }
    defaultRequest {
        url(baseUrl)
        headers.forEach { (name, value) -> header(name, value) }
    }
}
