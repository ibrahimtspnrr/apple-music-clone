package com.ibrahim.applemusicclone.data.remote.interceptor

import okhttp3.Interceptor
import okhttp3.Response

class AppleMusicAuthInterceptor(
    private val developerTokenProvider: () -> String
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = developerTokenProvider()

        val request = chain.request()
            .newBuilder()
            .addHeader("Authorization", "Bearer $token")
            .addHeader("Accept", "application/json")
            .build()

        return chain.proceed(request)
    }
}