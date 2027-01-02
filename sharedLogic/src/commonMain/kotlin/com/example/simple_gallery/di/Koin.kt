package com.example.simple_gallery.di

import com.example.simple_gallery.browse.BrowseViewModel
import com.example.simple_gallery.category.CategoryViewModel
import com.example.simple_gallery.data.GalleryApi
import com.example.simple_gallery.data.configureGalleryClient
import com.example.simple_gallery.discover.DiscoverViewModel
import io.ktor.client.HttpClient
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * Call once when the app starts, before any screen is shown.
 *
 * @param baseUrl address of the gallery API, ending with a slash
 * @param headers extra headers sent with every API request
 */
fun initKoin(baseUrl: String, headers: Map<String, String> = emptyMap()) {
    startKoin { modules(galleryModule(baseUrl, headers)) }
}

internal fun galleryModule(baseUrl: String, headers: Map<String, String>): Module = module {
    single { GalleryApi(HttpClient { configureGalleryClient(baseUrl, headers) }) }
    viewModelOf(::DiscoverViewModel)
    viewModelOf(::BrowseViewModel)
    // The category comes from the screen that opens it, with parametersOf(category).
    viewModelOf(::CategoryViewModel)
}
