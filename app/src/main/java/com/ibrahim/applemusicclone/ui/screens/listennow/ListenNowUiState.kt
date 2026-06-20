package com.ibrahim.applemusicclone.ui.screens.listennow

import com.ibrahim.applemusicclone.domain.model.Album
import com.ibrahim.applemusicclone.domain.model.SongChartItem

data class ListenNowUiState(
    val isLoading: Boolean = false,
    val topAlbums: List<Album> = emptyList(),
    val topSongs: List<SongChartItem> = emptyList(),
    val errorMessage: String? = null
)
//ListenNowUiState, Listen Now ekranının loading,
// hata ve içerik state’lerini tek bir modelde topluyor.