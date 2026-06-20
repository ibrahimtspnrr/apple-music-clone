package com.ibrahim.applemusicclone.data.remote.provider

import com.ibrahim.applemusicclone.BuildConfig

class AppleMusicTokenProvider {
    fun getDeveloperToken(): String {
        return BuildConfig.APPLE_MUSIC_DEVELOPER_TOKEN
    }
}