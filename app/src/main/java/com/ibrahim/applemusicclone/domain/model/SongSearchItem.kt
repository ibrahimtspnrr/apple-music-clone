package com.ibrahim.applemusicclone.domain.model

data class SongSearchItem(
    val id: String,
    val name: String,
    val artistName: String,
    val artworkUrl: String?,
    val previewUrl: String?
)

//Bu model search ekranında şarkı sekmesinde kullanılıyor.

//Search ve chart kullanım senaryolarını ayrı tutmak için
// farklı domain modeller kullandım. Böylece ekran mantıkları birbirine karışmadı.