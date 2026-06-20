package com.ibrahim.applemusicclone.ui.screens.albumdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ibrahim.applemusicclone.data.remote.provider.NetworkModule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

class AlbumDetailViewModel : ViewModel() {

    private val repository = NetworkModule.musicRepository

    private val _uiState = MutableStateFlow(AlbumDetailUiState())
    val uiState: StateFlow<AlbumDetailUiState> = _uiState.asStateFlow()

    fun loadAlbum(albumId: String) {

        if (albumId.isBlank()) return

        viewModelScope.launch {
            _uiState.value = AlbumDetailUiState(isLoading = true)

            repository.getAlbumDetail(albumId).fold(
                onSuccess = { album ->
                    _uiState.value = AlbumDetailUiState(
                        isLoading = false,
                        album = album,
                        errorMessage = null
                    )
                },
                onFailure = { throwable ->
                    val message = when (throwable) {
                        is HttpException -> "HTTP ${throwable.code()}"
                        else -> throwable.message ?: "Something went wrong"
                    }

                    _uiState.value = AlbumDetailUiState(
                        isLoading = false,
                        album = null,
                        errorMessage = message
                    )
                }
            )
        }
    }
}
//boş id’yi engelliyor
//loading state set ediyor
//repository.getAlbumDetail(albumId) çağırıyor
//success ise album state’e yazılıyor
//failure ise hata mesajı set ediliyor