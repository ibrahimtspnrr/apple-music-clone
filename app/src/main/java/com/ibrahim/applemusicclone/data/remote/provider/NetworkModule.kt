package com.ibrahim.applemusicclone.data.remote.provider

import com.ibrahim.applemusicclone.data.remote.api.AppleMusicApi
import com.ibrahim.applemusicclone.data.remote.interceptor.AppleMusicAuthInterceptor
import com.ibrahim.applemusicclone.data.repository.MusicRepositoryImpl
import com.ibrahim.applemusicclone.domain.repository.MusicRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object NetworkModule { //Bu dosya ağ katmanının merkezi kurulum dosyası.

    private const val BASE_URL = "https://api.music.apple.com/"

    private val tokenProvider by lazy {
        AppleMusicTokenProvider()
    }

    private val loggingInterceptor by lazy { //Bu interceptor bütün request/response loglarını gösteriyor.
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    private val authInterceptor by lazy { //auth interceptor burada client’a ekleniyor.
        AppleMusicAuthInterceptor(
            developerTokenProvider = { tokenProvider.getDeveloperToken() }
        )
    }

    private val okHttpClient: OkHttpClient by lazy { //auth interceptor-logging interceptor aynı client içine ekleniyor.
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    private val retrofit: Retrofit by lazy { //Burada Retrofit oluşturuluyor:base url client gson converter bağlanıyor.
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val appleMusicApi: AppleMusicApi by lazy { //Retrofit API interface implementasyonu burada oluşuyor.
        retrofit.create(AppleMusicApi::class.java)
    }

    val musicRepository: MusicRepository by lazy { //Repository implementation da burada üretiliyor.
                                                    //Bu sayede ViewModel’ler gidip doğrudan:
                                                    //NetworkModule.musicRepository kullanabiliyor.
        MusicRepositoryImpl(appleMusicApi)
    }
}