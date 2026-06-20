package com.ibrahim.applemusicclone

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.ibrahim.applemusicclone.data.player.PreviewPlayerManager
import com.ibrahim.applemusicclone.navigation.AppNavigation
import com.ibrahim.applemusicclone.ui.theme.AppleMusicCloneTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        PreviewPlayerManager.initialize(applicationContext)

        setContent {
            AppleMusicCloneTheme {
                AppNavigation()
            }
        }
    }
}