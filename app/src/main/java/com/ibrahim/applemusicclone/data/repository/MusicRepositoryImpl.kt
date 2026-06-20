package com.ibrahim.applemusicclone.data.repository

import com.ibrahim.applemusicclone.data.remote.api.AppleMusicApi
import com.ibrahim.applemusicclone.domain.model.Album
import com.ibrahim.applemusicclone.domain.model.AlbumDetail
import com.ibrahim.applemusicclone.domain.model.ArtistSearchItem
import com.ibrahim.applemusicclone.domain.model.Song
import com.ibrahim.applemusicclone.domain.model.SongChartItem
import com.ibrahim.applemusicclone.domain.model.SongSearchItem
import com.ibrahim.applemusicclone.domain.repository.MusicRepository

class MusicRepositoryImpl(
    private val api: AppleMusicApi
) : MusicRepository {

    override suspend fun searchAlbums(
        term: String,
        storefront: String,
        limit: Int
    ): Result<List<Album>> {
        return try {
            val response = api.search(
                storefront = storefront,
                term = term,
                types = "albums",
                limit = limit
            )

            val albums = response.results
                ?.albums
                ?.data
                ?.mapNotNull { item ->
                    val attributes = item.attributes ?: return@mapNotNull null

                    Album(
                        id = item.id,
                        name = attributes.name.orEmpty(),
                        artistName = attributes.artistName.orEmpty(),
                        artworkUrl = attributes.artwork?.url
                            ?.replace("{w}", "600")
                            ?.replace("{h}", "600"),
                        releaseYear = attributes.releaseDate?.take(4)
                    )
                }
                .orEmpty()

            Result.success(albums)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }




    override suspend fun searchSongs(
        term: String,
        storefront: String,
        limit: Int
    ): Result<List<SongSearchItem>> {
        return try {
            val response = api.search(
                storefront = storefront,
                term = term,
                types = "songs",
                limit = limit
            )

            val songs = response.results
                ?.songs
                ?.data
                ?.mapNotNull { item ->
                    val attributes = item.attributes ?: return@mapNotNull null

                    SongSearchItem(
                        id = item.id,
                        name = attributes.name.orEmpty(),
                        artistName = attributes.artistName.orEmpty(),
                        artworkUrl = attributes.artwork?.url
                            ?.replace("{w}", "400")
                            ?.replace("{h}", "400"),
                        previewUrl = attributes.previews.firstOrNull()?.url
                    )
                }
                .orEmpty()

            Result.success(songs)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }





    override suspend fun searchArtists(
        term: String,
        storefront: String,
        limit: Int
    ): Result<List<ArtistSearchItem>> {
        return try {
            val response = api.search(
                storefront = storefront,
                term = term,
                types = "artists",
                limit = limit
            )

            val artists = response.results
                ?.artists
                ?.data
                ?.mapNotNull { item ->
                    val attributes = item.attributes ?: return@mapNotNull null

                    ArtistSearchItem(
                        id = item.id,
                        name = attributes.name.orEmpty(),
                        artworkUrl = attributes.artwork?.url
                            ?.replace("{w}", "400")
                            ?.replace("{h}", "400")
                    )
                }
                .orEmpty()

            Result.success(artists)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }





    override suspend fun getAlbumDetail(
        albumId: String,
        storefront: String
    ): Result<AlbumDetail> {
        return try {
            val albumResponse = api.getAlbumById(
                storefront = storefront,
                albumId = albumId
            )

            val tracksResponse = api.getAlbumTracks(
                storefront = storefront,
                albumId = albumId
            )

            val albumItem = albumResponse.data.firstOrNull()
                ?: return Result.failure(IllegalStateException("Album not found"))

            val attributes = albumItem.attributes
                ?: return Result.failure(IllegalStateException("Album attributes not found"))

            val tracks = tracksResponse.data.mapNotNull { item ->
                val songAttributes = item.attributes ?: return@mapNotNull null

                Song(
                    id = item.id,
                    name = songAttributes.name.orEmpty(),
                    trackNumber = songAttributes.trackNumber,
                    previewUrl = songAttributes.previews.firstOrNull()?.url
                )
            }

            val albumDetail = AlbumDetail(
                id = albumItem.id,
                name = attributes.name.orEmpty(),
                artistName = attributes.artistName.orEmpty(),
                artworkUrl = attributes.artwork?.url
                    ?.replace("{w}", "800")
                    ?.replace("{h}", "800"),
                releaseYear = attributes.releaseDate?.take(4),
                tracks = tracks
            )

            Result.success(albumDetail)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }






    override suspend fun getTopAlbums(
        storefront: String,
        limit: Int
    ): Result<List<Album>> {
        return try {
            val response = api.getTopAlbums(
                storefront = storefront,
                limit = limit
            )

            val albums = response.results
                ?.albums
                ?.firstOrNull()
                ?.data
                ?.mapNotNull { item ->
                    val attributes = item.attributes ?: return@mapNotNull null

                    Album(
                        id = item.id,
                        name = attributes.name.orEmpty(),
                        artistName = attributes.artistName.orEmpty(),
                        artworkUrl = attributes.artwork?.url
                            ?.replace("{w}", "600")
                            ?.replace("{h}", "600"),
                        releaseYear = attributes.releaseDate?.take(4)
                    )
                }
                .orEmpty()

            Result.success(albums)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }





    override suspend fun getTopSongs(
        storefront: String,
        limit: Int
    ): Result<List<SongChartItem>> {
        return try {
            val response = api.getTopSongs(
                storefront = storefront,
                limit = limit
            )

            val songs = response.results
                ?.songs
                ?.firstOrNull()
                ?.data
                ?.mapNotNull { item ->
                    val attributes = item.attributes ?: return@mapNotNull null

                    SongChartItem(
                        id = item.id,
                        name = attributes.name.orEmpty(),
                        artistName = attributes.artistName.orEmpty(),
                        artworkUrl = attributes.artwork?.url
                            ?.replace("{w}", "300")
                            ?.replace("{h}", "300"),
                        previewUrl = attributes.previews.firstOrNull()?.url
                    )
                }
                .orEmpty()

            Result.success(songs)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}