package com.goksongitty.trackx

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.goksongitty.trackx.di.AppContainer
import com.goksongitty.trackx.ui.TrackXNavHost
import com.goksongitty.trackx.ui.theme.TrackXTheme

class MainActivity : ComponentActivity() {
    private var appContainer: AppContainer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = AppContainer(applicationContext)
        this.appContainer = appContainer

        setContent {
            TrackXTheme {
                TrackXNavHost(appContainer)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        appContainer?.notifyAppRefresh()
    }
}