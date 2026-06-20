package com.ibrahim.applemusicclone.domain.model

data class SongChartItem(
    val id: String,
    val name: String,
    val artistName: String,
    val artworkUrl: String?,
    val previewUrl: String?
)

//Bu model chart ekranlarında gelen şarkılar için kullanılıyor.
//Yani: Listen Now Browse ekranlarında gelen “Top Songs” listelerinde
// bu model kullanılıyor.
// Song modelinden farkı:burada artistName ve artworkUrl da var
//Çünkü chart listesinde şarkı yanında sanatçı ve kapak da gösteriliyor.