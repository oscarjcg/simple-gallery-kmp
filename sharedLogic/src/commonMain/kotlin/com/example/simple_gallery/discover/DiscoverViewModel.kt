package com.example.simple_gallery.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.simple_gallery.data.Category
import com.example.simple_gallery.data.Channel
import com.example.simple_gallery.data.GalleryApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DiscoverUiState {
    data object Loading : DiscoverUiState

    data object Failed : DiscoverUiState

    data class Content(
        val popularChannels: List<Channel>,
        val categories: List<Category>,
        val recommendedChannels: List<Channel>,
    ) : DiscoverUiState
}

class DiscoverViewModel(private val api: GalleryApi) : ViewModel() {

    private val _state = MutableStateFlow<DiscoverUiState>(DiscoverUiState.Loading)
    val state: StateFlow<DiscoverUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun retry() {
        if (_state.value == DiscoverUiState.Failed) load()
    }

    private fun load() {
        _state.value = DiscoverUiState.Loading
        viewModelScope.launch {
            _state.value = try {
                fetchContent()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                DiscoverUiState.Failed
            }
        }
    }

    private suspend fun fetchContent(): DiscoverUiState.Content = coroutineScope {
        val channels = async { api.channels() }
        val categories = async { api.categories() }
        DiscoverUiState.Content(
            popularChannels = channels.await(),
            categories = categories.await(),
            recommendedChannels = channels.await().take(RECOMMENDED_CHANNELS),
        )
    }

    private companion object {
        const val RECOMMENDED_CHANNELS = 4
    }
}
