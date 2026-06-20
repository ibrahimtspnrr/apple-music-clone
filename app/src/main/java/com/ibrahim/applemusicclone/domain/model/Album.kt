package com.ibrahim.applemusicclone.domain.model

data class Album(
    val id: String,
    val name: String,
    val artistName: String,
    val artworkUrl: String?,
    val releaseYear: String?
)

//Bu model uygulamadaki temel albüm kartlarını temsil ediyor.