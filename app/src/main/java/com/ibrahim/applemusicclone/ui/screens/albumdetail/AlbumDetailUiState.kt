package com.ibrahim.applemusicclone.ui.screens.albumdetail

import com.ibrahim.applemusicclone.domain.model.AlbumDetail

data class AlbumDetailUiState(
    val isLoading: Boolean = false,
    val album: AlbumDetail? = null,
    val errorMessage: String? = null
)