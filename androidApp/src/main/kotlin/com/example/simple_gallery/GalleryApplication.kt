package com.example.simple_gallery

import android.app.Application
import com.example.simple_gallery.di.initKoin

class GalleryApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        initKoin(
            baseUrl = BuildConfig.API_URL,
            // The development API is behind ngrok, which can answer with a warning page without this.
            headers = if (BuildConfig.DEBUG) mapOf("ngrok-skip-browser-warning" to "1") else emptyMap(),
        )
    }
}
