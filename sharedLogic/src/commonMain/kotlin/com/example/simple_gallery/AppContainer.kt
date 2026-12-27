package com.example.simple_gallery

import com.example.simple_gallery.data.GalleryApi
import com.example.simple_gallery.data.configureGalleryClient
import io.ktor.client.HttpClient

/**
 * Holds the objects that live as long as the app.
 *
 * @param baseUrl address of the gallery API, ending with a slash
 * @param headers extra headers sent with every API request
 */
class AppContainer(baseUrl: String, headers: Map<String, String> = emptyMap()) {
    val api: GalleryApi = GalleryApi(HttpClient { configureGalleryClient(baseUrl, headers) })
}
