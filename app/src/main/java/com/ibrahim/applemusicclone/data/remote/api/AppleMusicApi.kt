package com.ibrahim.applemusicclone.data.remote.api

import com.ibrahim.applemusicclone.data.remote.dto.AppleMusicAlbumDetailResponse
import com.ibrahim.applemusicclone.data.remote.dto.AppleMusicAlbumTracksResponse
import com.ibrahim.applemusicclone.data.remote.dto.AppleMusicChartsResponse
import com.ibrahim.applemusicclone.data.remote.dto.AppleMusicSearchResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface AppleMusicApi {  //Apple Music API’ye atılacak HTTP isteklerini tanımlıyor.

    @GET("v1/catalog/{storefront}/search")  //Bu endpoint Apple Music kataloğunda arama yapıyor.
    suspend fun search(
        @Path("storefront") storefront: String, //ülke/bölge kodu, örneğin tr ya da us
        @Query("term") term: String,             //kullanıcının aradığı metin
        @Query("types") types: String = "albums", //ne arandığı (albums, songs, artists)
        @Query("limit") limit: Int = 10           //kaç sonuç döneceği
    ): AppleMusicSearchResponse

    @GET("v1/catalog/{storefront}/albums/{id}")  //Belirli bir albümün temel detay bilgisini getiriyor.
    suspend fun getAlbumById(                            //Bu endpoint:albüm adı sanatçı  kapak çıkış tarihi gibi bilgileri getiriyor.
        @Path("storefront") storefront: String,
        @Path("id") albumId: String
    ): AppleMusicAlbumDetailResponse

    @GET("v1/catalog/{storefront}/albums/{id}/tracks")  //Belirli bir albümün şarkı listesini getiriyor.
    suspend fun getAlbumTracks(                                 //Bu iki endpoint neden ayrı?
                                //Çünkü Apple Music API’de albüm detayı ve track listesi ayrı uçlardan gelebiliyor
        @Path("storefront") storefront: String,
        @Path("id") albumId: String
    ): AppleMusicAlbumTracksResponse

    @GET("v1/catalog/{storefront}/charts")
    suspend fun getTopAlbums(
        @Path("storefront") storefront: String,
        @Query("types") types: String = "albums",
        @Query("limit") limit: Int = 10
    ): AppleMusicChartsResponse

    @GET("v1/catalog/{storefront}/charts")
    suspend fun getTopSongs(
        @Path("storefront") storefront: String,
        @Query("types") types: String = "songs",
        @Query("limit") limit: Int = 10
    ): AppleMusicChartsResponse

}

