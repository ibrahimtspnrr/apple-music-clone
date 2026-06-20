package com.ibrahim.applemusicclone.domain.model

data class AlbumDetail(
    val id: String,
    val name: String,
    val artistName: String,
    val artworkUrl: String?,
    val releaseYear: String?,
    val tracks: List<Song>
)

//Bu model albüm detay ekranı için kullanılıyor.