package com.example.mxplayer

import android.app.PictureInPictureParams
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Rational
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.mxplayer.data.VideoItem
import com.example.mxplayer.ui.MainScreen
import com.example.mxplayer.ui.player.PlayerScreen
import com.example.mxplayer.ui.player.PlayerViewModel
import com.example.mxplayer.ui.theme.MXPlayerTheme

enum class ScreenState {
    MAIN,
    PLAYER
}

class MainActivity : ComponentActivity() {

    private val playerViewModel: PlayerViewModel by viewModels()

    private var currentScreen by mutableStateOf(ScreenState.MAIN)
    private var inPiPMode by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Handle Intent if app was launched by clicking a video file
        handleIntent(intent)

        setContent {
            LaunchedEffect(currentScreen) {
                if (currentScreen == ScreenState.PLAYER) {
                    enterFullScreenMode()
                } else {
                    exitFullScreenMode()
                }
            }
            MXPlayerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF121212)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        MainScreen(
                            isPlayerActive = currentScreen == ScreenState.PLAYER,
                            onPlayVideo = { video, playlist ->
                                playerViewModel.loadVideo(video, playlist)
                                currentScreen = ScreenState.PLAYER
                            }
                        )

                        if (currentScreen == ScreenState.PLAYER) {
                            PlayerScreen(
                                viewModel = playerViewModel,
                                onBack = {
                                    playerViewModel.exoPlayer.pause()
                                    currentScreen = ScreenState.MAIN
                                },
                                onEnterPiP = {
                                    enterPiPMode()
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VIEW && intent.data != null) {
            val uri: Uri = intent.data!!
            val videoItem = VideoItem(
                id = System.currentTimeMillis(),
                title = uri.lastPathSegment ?: "External Video",
                path = uri.toString(),
                uri = uri,
                durationMs = 0L,
                sizeBytes = 0L,
                dateAddedSec = System.currentTimeMillis() / 1000,
                folderName = "External"
            )
            playerViewModel.loadVideo(videoItem)
            currentScreen = ScreenState.PLAYER
        }
    }

    private fun enterPiPMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val aspectRatio = Rational(16, 9)
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(aspectRatio)
                .build()
            enterPictureInPictureMode(params)
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (currentScreen == ScreenState.PLAYER && playerViewModel.exoPlayer.isPlaying) {
            enterPiPMode()
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        inPiPMode = isInPictureInPictureMode
        if (isInPictureInPictureMode) {
            playerViewModel.uiState.value.let { state ->
                if (!state.isLocked) {
                    playerViewModel.toggleControlsVisibility()
                }
            }
        }
    }

    private fun enterFullScreenMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.let { controller ->
                controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                controller.systemBarsBehavior =
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_FULLSCREEN
                            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    )
        }
    }

    private fun exitFullScreenMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.show(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
        }
    }
}