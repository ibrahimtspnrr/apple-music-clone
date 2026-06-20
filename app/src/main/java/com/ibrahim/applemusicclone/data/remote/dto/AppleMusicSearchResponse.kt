package com.ibrahim.applemusicclone.data.remote.dto

data class AppleMusicSearchResponse(  //Bu dosya search endpoint’inin JSON cevabını karşılıyor.
    val results: SearchResultsDto?
)

data class SearchResultsDto(
    val albums: AlbumsContainerDto?,
    val songs: SongsContainerDto?,
    val artists: ArtistsContainerDto?
)

data class AlbumsContainerDto(
    val data: List<AlbumDataDto> = emptyList()
)

data class SongsContainerDto(
    val data: List<SearchSongDataDto> = emptyList()
)

data class ArtistsContainerDto(
    val data: List<SearchArtistDataDto> = emptyList()
)

data class AlbumDataDto(
    val id: String,
    val attributes: AlbumAttributesDto?
)

data class AlbumAttributesDto(
    val name: String?,
    val artistName: String?,
    val artwork: ArtworkDto?,
    val releaseDate: String?
)

data class SearchSongDataDto(
    val id: String,
    val attributes: SearchSongAttributesDto?
)

data class SearchSongAttributesDto(
    val name: String?,
    val artistName: String?,
    val artwork: ArtworkDto?,
    val previews: List<PreviewDto> = emptyList()
)

data class SearchArtistDataDto(
    val id: String,
    val attributes: SearchArtistAttributesDto?
)

data class SearchArtistAttributesDto(
    val name: String?,
    val artwork: ArtworkDto?
)

data class ArtworkDto(
    val url: String?,
    val width: Int?,
    val height: Int?
)