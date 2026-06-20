package com.ibrahim.applemusicclone.data.remote.dto

data class AppleMusicAlbumDetailResponse(
    val data: List<AlbumDataDto> = emptyList()
)

data class AppleMusicAlbumTracksResponse(
    val data: List<SongDataDto> = emptyList()
)

data class SongDataDto(
    val id: String,
    val attributes: SongAttributesDto?
)

data class SongAttributesDto(
    val name: String?,
    val trackNumber: Int?,
    val previews: List<PreviewDto> = emptyList()
)

data class PreviewDto(
    val url: String?
)