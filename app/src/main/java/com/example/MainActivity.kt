package com.example

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.player.VideoPlayer
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.StreamViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: StreamViewModel = viewModel()
                
                // Active stream observer
                val activeStream by viewModel.currentPlayingStream.collectAsStateWithLifecycle()

                // Analytics parameters
                val latency by viewModel.networkLatency.collectAsStateWithLifecycle()
                val bitrate by viewModel.streamBitrate.collectAsStateWithLifecycle()
                val audioCodec by viewModel.audioCodec.collectAsStateWithLifecycle()
                val videoCodec by viewModel.videoCodec.collectAsStateWithLifecycle()
                val fps by viewModel.fps.collectAsStateWithLifecycle()
                val bufferHealth by viewModel.bufferHealth.collectAsStateWithLifecycle()

                // Dynamic landscape orienting for active media player
                LaunchedEffect(activeStream) {
                    requestedOrientation = if (activeStream != null) {
                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    } else {
                        ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    }
                }

                if (activeStream != null) {
                    val stream = activeStream!!
                    
                    // Hardware back press releases player
                    BackHandler {
                        viewModel.handleStreamPlayback(stream.copy(id = -1)) // Custom clean signal
                        viewModel.quickConnect("") // Reset current state
                    }

                    VideoPlayer(
                        stream = stream,
                        onBack = {
                            viewModel.quickConnect("") // Reset active playing state to return home
                        },
                        analyticsLatency = latency,
                        analyticsBitrate = bitrate,
                        analyticsAudio = audioCodec,
                        analyticsVideo = videoCodec,
                        analyticsFps = fps,
                        analyticsBuffer = bufferHealth,
                        onProgressUpdate = { position, duration ->
                            viewModel.updatePlaybackProgress(position, duration)
                        }
                    )
                } else {
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        // Suppress direct scaffold padding consumption inside full-bleed edge home layout
                        HomeScreen(
                            viewModel = viewModel,
                            onPlayStream = { selectedStream ->
                                viewModel.handleStreamPlayback(selectedStream)
                            }
                        )
                    }
                }
            }
        }
    }
}
