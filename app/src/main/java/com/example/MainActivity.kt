package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppMode
import com.example.ui.YouTubeViewModel
import com.example.ui.components.VideoPlayerDialog
import com.example.ui.kid.KidAppScreen
import com.example.ui.parent.ParentAppScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    YouTubeAppMain()
                }
            }
        }
    }
}

@Composable
fun YouTubeAppMain(
    viewModel: YouTubeViewModel = viewModel()
) {
    val appMode by viewModel.appMode.collectAsState()
    val playingVideo by viewModel.currentlyPlayingVideo.collectAsState()
    val kidFeedVideos by viewModel.kidFeedVideos.collectAsState()

    Crossfade(targetState = appMode, label = "AppModeTransition") { mode ->
        when (mode) {
            AppMode.PARENT -> {
                ParentAppScreen(
                    viewModel = viewModel,
                    onSwitchToKidMode = { viewModel.setAppMode(AppMode.KID) }
                )
            }
            AppMode.KID -> {
                KidAppScreen(
                    viewModel = viewModel,
                    onSwitchToParentMode = { viewModel.setAppMode(AppMode.PARENT) }
                )
            }
        }
    }

    // Modal Video Player overlay when a video is selected
    playingVideo?.let { video ->
        VideoPlayerDialog(
            video = video,
            relatedVideos = kidFeedVideos,
            isKidMode = appMode == AppMode.KID,
            onDismiss = { viewModel.playVideo(null) },
            onVideoSelected = { newVideo -> viewModel.playVideo(newVideo) }
        )
    }
}
