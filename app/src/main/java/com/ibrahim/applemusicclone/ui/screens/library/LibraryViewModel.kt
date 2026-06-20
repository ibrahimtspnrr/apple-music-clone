package com.ibrahim.applemusicclone.ui.screens.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ibrahim.applemusicclone.data.remote.provider.NetworkModule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

class LibraryViewModel : ViewModel() {

    private val repository = NetworkModule.musicRepository

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    init {
        loadRecentAlbums()
    }

    fun loadRecentAlbums() {
        viewModelScope.launch {
            _uiState.value = LibraryUiState(isLoading = true)

            repository.getTopAlbums(limit = 6).fold(
                onSuccess = { albums ->
                    _uiState.value = LibraryUiState(
                        isLoading = false,
                        recentAlbums = albums
                    )
                },
                onFailure = { throwable ->
                    val message = when (throwable) {
                        is HttpException -> "HTTP ${throwable.code()}"
                        else -> throwable.message ?: "Something went wrong"
                    }
                    _uiState.value = LibraryUiState(
                        isLoading = false,
                        errorMessage = message
                    )
                }
            )
        }
    }
}