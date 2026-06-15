package com.example.playlistmaker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.playlistmaker.navigation.PlaylistHost
import com.example.playlistmaker.ui.theme.PlaylistMakerTheme

class MainActivity : ComponentActivity() {

    private lateinit var appContainer: AppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        appContainer = AppContainer(applicationContext)

        enableEdgeToEdge()

        setContent {
            PlaylistMakerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    PlaylistHost(
                        tracksRepository = appContainer.tracksRepository,
                        playlistsRepository = appContainer.playlistsRepository,
                        searchHistoryRepository = appContainer.searchHistoryRepository
                    )
                }
            }
        }
    }
}