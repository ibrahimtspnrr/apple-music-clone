package com.ibrahim.applemusicclone.domain.model

data class Song(
    val id: String,  //şarkının benzersiz kimliği
    val name: String,  //şarkının adı
    val trackNumber: Int?, //albümde kaçıncı sırada olduğu
    val previewUrl: String? //30 saniyelik Apple Music preview linki
)

//Bu model albüm içindeki şarkıları temsil ediyor.
//Özellikle AlbumDetailScreen içinde track listesi gösterilirken kullanılıyor.