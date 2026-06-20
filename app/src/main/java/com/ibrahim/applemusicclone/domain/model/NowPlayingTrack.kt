package com.ibrahim.applemusicclone.domain.model

data class NowPlayingTrack(
    val id: String,
    val title: String,
    val artist: String,
    val artworkUrl: String?,
    val previewUrl: String?
)

//Bu model çalma sistemi için en kritik modellerden biri.
//Mini player ve player ekranı doğrudan Album SongChartItem SongSearchItem ile çalışmıyor.