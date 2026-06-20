package com.ibrahim.applemusicclone.ui.screens.browse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ibrahim.applemusicclone.data.remote.provider.NetworkModule
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

class BrowseViewModel : ViewModel() {

    private val repository = NetworkModule.musicRepository

    private val _uiState = MutableStateFlow(BrowseUiState())
    val uiState: StateFlow<BrowseUiState> = _uiState.asStateFlow()

    init {
        loadBrowseData()
    }

    fun loadBrowseData() {
        viewModelScope.launch {
            _uiState.value = BrowseUiState(isLoading = true)

            try {
                val songsDeferred = async { repository.getTopSongs(limit = 10) }
                val albumsDeferred = async { repository.getTopAlbums(limit = 10) }

                val songsResult = songsDeferred.await()
                val albumsResult = albumsDeferred.await()

                val songs = songsResult.getOrElse { throw it }
                val albums = albumsResult.getOrElse { throw it }

                _uiState.value = BrowseUiState(
                    isLoading = false,
                    topSongs = songs,
                    topAlbums = albums
                )
            } catch (throwable: Throwable) {
                val message = when (throwable) {
                    is HttpException -> "HTTP ${throwable.code()}"
                    else -> throwable.message ?: "Something went wrong"
                }

                _uiState.value = BrowseUiState(
                    isLoading = false,
                    errorMessage = message
                )
            }
        }
    }
}