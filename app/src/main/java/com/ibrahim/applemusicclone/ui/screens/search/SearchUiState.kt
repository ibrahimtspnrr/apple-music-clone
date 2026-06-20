package com.ibrahim.applemusicclone.ui.screens.search

import com.ibrahim.applemusicclone.domain.model.Album
import com.ibrahim.applemusicclone.domain.model.ArtistSearchItem
import com.ibrahim.applemusicclone.domain.model.SongSearchItem

enum class SearchTab {
    ALBUMS,
    SONGS,
    ARTISTS
}

data class SearchUiState(
    val query: String = "",
    val selectedTab: SearchTab = SearchTab.ALBUMS,
    val isLoading: Boolean = false,
    val albums: List<Album> = emptyList(),
    val songs: List<SongSearchItem> = emptyList(),
    val artists: List<ArtistSearchItem> = emptyList(),
    val errorMessage: String? = null
)