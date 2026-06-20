package com.ibrahim.applemusicclone.ui.screens.library

import com.ibrahim.applemusicclone.domain.model.Album

data class LibraryUiState(
    val isLoading: Boolean = false,
    val recentAlbums: List<Album> = emptyList(),
    val errorMessage: String? = null
)