package com.ibrahim.applemusicclone.domain.repository

import com.ibrahim.applemusicclone.domain.model.Album
import com.ibrahim.applemusicclone.domain.model.AlbumDetail
import com.ibrahim.applemusicclone.domain.model.ArtistSearchItem
import com.ibrahim.applemusicclone.domain.model.SongChartItem
import com.ibrahim.applemusicclone.domain.model.SongSearchItem

interface MusicRepository {
    suspend fun searchAlbums(  //Kullanıcının yazdığı metne göre albüm araması yapar.
        term: String,
        storefront: String = "us",
        limit: Int = 10
    ): Result<List<Album>>

    suspend fun searchSongs(  //Şarkı araması yapar.
        term: String,
        storefront: String = "us",
        limit: Int = 10
    ): Result<List<SongSearchItem>>

    suspend fun searchArtists(  //Artist araması yapar.
        term: String,
        storefront: String = "us",
        limit: Int = 10
    ): Result<List<ArtistSearchItem>>

    suspend fun getAlbumDetail( //Belirli bir albümün detay bilgisini ve track listesini getirir.
        albumId: String,
        storefront: String = "us"
    ): Result<AlbumDetail>

    suspend fun getTopAlbums( //Apple Music charts üzerinden top albums getirir.
        storefront: String = "us",
        limit: Int = 10
    ): Result<List<Album>>

    suspend fun getTopSongs( //Apple Music charts üzerinden top songs getirir.
        storefront: String = "us",
        limit: Int = 10
    ): Result<List<SongChartItem>>


    //Fonksiyonların dönüş tipi doğrudan liste ya da model değil, Result<T>.
    //Bunun anlamı şu: işlem başarılı olabilir işlem hata verebilir
    //Bu yüzden repository üst katmana: ya başarılı veri ya da hata döndürüyor.
    //Sonra ViewModel bunu fold, onSuccess, onFailure gibi yapılarla işliyor.
}