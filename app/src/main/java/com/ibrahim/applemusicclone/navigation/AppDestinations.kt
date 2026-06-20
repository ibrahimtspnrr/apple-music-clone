package com.ibrahim.applemusicclone.navigation

object AppDestinations {
    const val LIBRARY_PLAYLISTS = "library_playlists"
    const val LIBRARY_ARTISTS = "library_artists"
    const val LIBRARY_ALBUMS = "library_albums"
    const val LIBRARY_SONGS = "library_songs"
    const val LISTEN_NOW = "listen_now"
    const val BROWSE = "browse"
    const val LIBRARY = "library"
    const val SEARCH = "search"
    const val PLAYER = "player"
    const val QUEUE = "queue"
    const val ALBUM_DETAIL_DYNAMIC = "album_detail_dynamic/{albumId}"

    fun createAlbumDetailDynamicRoute(albumId: String): String {
        return "album_detail_dynamic/$albumId"
    }
}