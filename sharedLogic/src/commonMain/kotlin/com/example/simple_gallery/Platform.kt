package com.example.simple_gallery

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
