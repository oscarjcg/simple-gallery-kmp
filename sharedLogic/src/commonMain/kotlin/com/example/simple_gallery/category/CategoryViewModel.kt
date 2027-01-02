package com.example.simple_gallery.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.simple_gallery.data.Category
import com.example.simple_gallery.data.Channel
import com.example.simple_gallery.data.GalleryApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface CategoryUiState {
    data object Loading : CategoryUiState

    data object Failed : CategoryUiState

    data class Content(val channels: List<Channel>) : CategoryUiState
}

/** @property category known before loading, because the user opened this screen from its card */
class CategoryViewModel(val category: Category, private val api: GalleryApi) : ViewModel() {

    private val _state = MutableStateFlow<CategoryUiState>(CategoryUiState.Loading)
    val state: StateFlow<CategoryUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun retry() {
        if (_state.value == CategoryUiState.Failed) load()
    }

    private fun load() {
        _state.value = CategoryUiState.Loading
        viewModelScope.launch {
            _state.value = try {
                CategoryUiState.Content(api.categoryChannels(category.name))
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                CategoryUiState.Failed
            }
        }
    }
}
