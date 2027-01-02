package com.example.simple_gallery.browse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.simple_gallery.data.Category
import com.example.simple_gallery.data.Channel
import com.example.simple_gallery.data.GalleryApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface BrowseUiState {
    data object Loading : BrowseUiState

    data object Failed : BrowseUiState

    data class Content(
        val categories: List<CategorySummary>,
        val channels: List<Channel>,
    ) : BrowseUiState
}

/** @property coverPreviews previews that make up the cover, at most two and empty when there are no channels */
data class CategorySummary(
    val category: Category,
    val channelCount: Int,
    val coverPreviews: List<String>,
)

class BrowseViewModel(private val api: GalleryApi) : ViewModel() {

    private val _state = MutableStateFlow<BrowseUiState>(BrowseUiState.Loading)
    val state: StateFlow<BrowseUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun retry() {
        if (_state.value == BrowseUiState.Failed) load()
    }

    private fun load() {
        _state.value = BrowseUiState.Loading
        viewModelScope.launch {
            _state.value = try {
                fetchContent()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                BrowseUiState.Failed
            }
        }
    }

    private suspend fun fetchContent(): BrowseUiState.Content = coroutineScope {
        val channels = async { api.channels() }
        // The category list has no channels, so each category needs its own call.
        val categories = api.categories().map { async { summarize(it) } }
        BrowseUiState.Content(categories = categories.awaitAll(), channels = channels.await())
    }

    private suspend fun summarize(category: Category): CategorySummary {
        val channels = api.categoryChannels(category.name)
        return CategorySummary(
            category = category,
            channelCount = channels.size,
            coverPreviews = channels.take(COVER_PREVIEWS).map { it.preview },
        )
    }

    private companion object {
        const val COVER_PREVIEWS = 2
    }
}
