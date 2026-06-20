package com.ibrahim.applemusicclone.ui.screens.listennow

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ibrahim.applemusicclone.data.remote.provider.NetworkModule
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

class ListenNowViewModel : ViewModel() { //Bu ViewModel Listen Now ekranının veri kaynağı.

    private val repository = NetworkModule.musicRepository

    private val _uiState = MutableStateFlow(ListenNowUiState())
    val uiState: StateFlow<ListenNowUiState> = _uiState.asStateFlow()

    init {
        loadListenNowData() //Ekranla ilişkili ViewModel oluşturulduğunda veri otomatik yükleniyor.
    }

    fun loadListenNowData() { //_uiState loading yapılıyor
        viewModelScope.launch {
            _uiState.value = ListenNowUiState(isLoading = true)

            try {
                val albumsDeferred = async { repository.getTopAlbums(limit = 12) } //top albums
                val songsDeferred = async { repository.getTopSongs(limit = 10) }//top songs
                //async çünkü Aynı anda gidip daha hızlı sonuç dönebiliyorlar.

                val albumsResult = albumsDeferred.await() // bekliyor
                val songsResult = songsDeferred.await() // bekliyor

                val albums = albumsResult.getOrElse { throw it }
                val songs = songsResult.getOrElse { throw it }

                _uiState.value = ListenNowUiState(
                    isLoading = false,
                    topAlbums = albums,
                    topSongs = songs
                )
            } catch (throwable: Throwable) {
                val message = when (throwable) {
                    is HttpException -> "HTTP ${throwable.code()}"
                    else -> throwable.message ?: "Something went wrong"
                }

                _uiState.value = ListenNowUiState(
                    isLoading = false,
                    topAlbums = emptyList(),
                    topSongs = emptyList(),
                    errorMessage = message
                )
            }
        }
    }
}