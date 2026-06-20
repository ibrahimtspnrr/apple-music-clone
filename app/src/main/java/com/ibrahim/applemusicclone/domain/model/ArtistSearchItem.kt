package com.ibrahim.applemusicclone.domain.model

data class ArtistSearchItem(
    val id: String,
    val name: String,
    val artworkUrl: String?
)

//Search ekranında artist sekmesinin veri modeli.
//Yani:artist adı artist görseli bu model üzerinden gösteriliyor.