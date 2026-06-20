package com.ibrahim.applemusicclone.ui.screens.browse

import com.ibrahim.applemusicclone.domain.model.Album
import com.ibrahim.applemusicclone.domain.model.SongChartItem

data class BrowseUiState(
    val isLoading: Boolean = false,
    val topSongs: List<SongChartItem> = emptyList(),
    val topAlbums: List<Album> = emptyList(),
    val errorMessage: String? = null
)