package com.example.simple_gallery

import com.example.simple_gallery.data.GalleryApi
import com.example.simple_gallery.data.configureGalleryClient
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf

internal fun testApi(
    headers: Map<String, String> = emptyMap(),
    handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
) = GalleryApi(HttpClient(MockEngine(handler)) { configureGalleryClient("https://example.test/", headers) })

internal fun MockRequestHandleScope.respondJson(body: String) =
    respond(body, headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))

internal fun channelJson(id: Int, typeId: Int = 1) =
    """{"id":$id,"name":"Channel $id","image":"image$id","preview":"preview$id","channelTypeId":$typeId,""" +
        """"content":"content$id","createdAt":"2021-07-12T22:29:44","updatedAt":"2021-07-12T22:29:44"}"""

internal const val CATEGORIES_JSON =
    """[{"id":1,"name":"Particules","image":"particules.jpeg","channels":null,""" +
        """"createdAt":"2021-01-04T22:05:34","updatedAt":"2021-08-05T19:09:42"}]"""
