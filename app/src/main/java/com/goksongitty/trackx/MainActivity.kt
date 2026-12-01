package com.goksongitty.trackx

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.goksongitty.trackx.di.AppContainer
import com.goksongitty.trackx.ui.theme.TrackXTheme
import com.goksongitty.trackx.ui.TrackXNavHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = AppContainer(applicationContext)

        setContent {
            TrackXTheme {
                TrackXNavHost(appContainer)
            }
        }
    }
}