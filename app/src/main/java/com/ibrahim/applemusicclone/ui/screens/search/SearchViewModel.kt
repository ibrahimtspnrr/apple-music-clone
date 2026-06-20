package com.ibrahim.applemusicclone.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ibrahim.applemusicclone.data.remote.provider.NetworkModule
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

class SearchViewModel : ViewModel() {

    private val repository = NetworkModule.musicRepository

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun onTabSelected(tab: SearchTab) { //Kullanıcı Albums / Songs / Artists sekmesine bastığında çalışıyor.
        _uiState.value = _uiState.value.copy(
            selectedTab = tab,
            errorMessage = null,
            albums = if (tab == SearchTab.ALBUMS) _uiState.value.albums else emptyList(),
            songs = if (tab == SearchTab.SONGS) _uiState.value.songs else emptyList(),
            artists = if (tab == SearchTab.ARTISTS) _uiState.value.artists else emptyList()
            //selectedTab değişiyor
            //eski tab verileri temizleniyor
            //query boş değilse yeni tab için tekrar search tetikleniyor
            //Yani kullanıcı arama yaptıktan sonra tab değiştirirse yeni API çağrısı doğru tipte gidiyor.
        )

        if (_uiState.value.query.isNotBlank()) {
            triggerSearch(_uiState.value.query)
        }
    }

    fun onQueryChange(query: String) { //Kullanıcı text field’a yazdıkça çalışıyor.
        _uiState.value = _uiState.value.copy(
            query = query,
            errorMessage = null
        )

        searchJob?.cancel()

        if (query.isBlank()) {
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                albums = emptyList(),
                songs = emptyList(),
                artists = emptyList(),
                errorMessage = null
            )
            return
        }

        searchJob = viewModelScope.launch {
            delay(500)
            triggerSearch(query)
        }
    }
    //query state güncelleniyor
    //eski arama job’u iptal ediliyor
    //query boşsa sonuçlar temizleniyor
    //boş değilse 500 ms bekleyip arama yapılıyor

    private fun triggerSearch(term: String) { //Burada seçili tab’a göre yönlendirme yapılıyor:
        when (_uiState.value.selectedTab) {
            SearchTab.ALBUMS -> searchAlbums(term) //albümü seçerse albüm arama yapılıyor
            SearchTab.SONGS -> searchSongs(term) //şarkıyı seçerse şarkı arama yapılıyor
            SearchTab.ARTISTS -> searchArtists(term)//artist’i seçerse artist arama yapılıyor
        }
    }

    private fun searchAlbums(term: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                albums = emptyList(),
                songs = emptyList(),
                artists = emptyList(),
                errorMessage = null
            )

            val result = repository.searchAlbums(term = term)

            result.fold(
                onSuccess = { albums ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        albums = albums,
                        songs = emptyList(),
                        artists = emptyList(),
                        errorMessage = null
                    )
                },
                onFailure = { throwable ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        albums = emptyList(),
                        songs = emptyList(),
                        artists = emptyList(),
                        errorMessage = mapError(throwable)
                    )
                }
            )
        }
    }
    //loading state’i set ediyor
    //repository’den album search çağırıyor
    //sonuçları albums listesine yazıyor
    //diğer listeleri temizliyor

    private fun searchSongs(term: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                albums = emptyList(),
                songs = emptyList(),
                artists = emptyList(),
                errorMessage = null
            )

            val result = repository.searchSongs(term = term)

            result.fold(
                onSuccess = { songs ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        albums = emptyList(),
                        songs = songs,
                        artists = emptyList(),
                        errorMessage = null
                    )
                },
                onFailure = { throwable ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        albums = emptyList(),
                        songs = emptyList(),
                        artists = emptyList(),
                        errorMessage = mapError(throwable)
                    )
                }
            )
        }
    }

    private fun searchArtists(term: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                albums = emptyList(),
                songs = emptyList(),
                artists = emptyList(),
                errorMessage = null
            )

            val result = repository.searchArtists(term = term)

            result.fold(
                onSuccess = { artists ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        albums = emptyList(),
                        songs = emptyList(),
                        artists = artists,
                        errorMessage = null
                    )
                },
                onFailure = { throwable ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        albums = emptyList(),
                        songs = emptyList(),
                        artists = emptyList(),
                        errorMessage = mapError(throwable)
                    )
                }
            )
        }
    }

    private fun mapError(throwable: Throwable): String {
        return when (throwable) {
            is HttpException -> {
                when (throwable.code()) {
                    401 -> "Apple Music developer token eksik, hatalı veya süresi dolmuş."
                    403 -> "Bu isteğe erişim yetkin yok."
                    else -> "HTTP ${throwable.code()}"
                }
            }
            else -> throwable.message ?: "Something went wrong"
        }
    }
}
//Apple Music token sorunları için özel hata mesajları üretiyor: