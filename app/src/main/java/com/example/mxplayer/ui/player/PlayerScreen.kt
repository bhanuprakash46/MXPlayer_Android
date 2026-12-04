package com.example.mxplayer.ui.player

import android.app.Activity
import android.content.Context
import android.media.AudioManager
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView

@Composable
fun PlayerScreen(
    viewModel: PlayerViewModel,
    onBack: () -> Unit,
    onEnterPiP: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val activity = context as? Activity
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }

    var dragStartPos by remember { mutableStateOf<Pair<Float, Float>?>(null) }
    var cumulativeDragX by remember { mutableFloatStateOf(0f) }
    var pendingSeekTarget by remember { mutableStateOf<Long?>(null) }
    var initialBrightness by remember { mutableFloatStateOf(0.5f) }
    var initialVolume by remember { mutableFloatStateOf(0.5f) }
    var initialSeekPos by remember { mutableLongStateOf(0L) }

    BackHandler {
        onBack()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(uiState.isLocked) {
                detectTapGestures(
                    onTap = {
                        viewModel.toggleControlsVisibility()
                    },
                    onDoubleTap = { offset ->
                        if (!uiState.isLocked) {
                            val screenWidth = size.width
                            if (offset.x < screenWidth / 2) {
                                viewModel.seekRelative(-10000L)
                            } else {
                                viewModel.seekRelative(10000L)
                            }
                        }
                    }
                )
            }
            .pointerInput(uiState.isLocked) {
                detectDragGestures(
                    onDragStart = { offset ->
                        if (!uiState.isLocked) {
                            dragStartPos = Pair(offset.x, offset.y)
                            cumulativeDragX = 0f
                            pendingSeekTarget = null
                            activity?.let { act ->
                                val lp = act.window.attributes
                                initialBrightness = if (lp.screenBrightness < 0) 0.5f else lp.screenBrightness
                            }
                            val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).toFloat()
                            val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat()
                            initialVolume = if (maxVol > 0) curVol / maxVol else 0.5f
                            initialSeekPos = viewModel.exoPlayer.currentPosition
                        }
                    },
                    onDragEnd = {
                        pendingSeekTarget?.let { target ->
                            viewModel.seekTo(target)
                        }
                        dragStartPos = null
                        cumulativeDragX = 0f
                        pendingSeekTarget = null
                        viewModel.onGestureBrightness(null)
                        viewModel.onGestureVolume(null)
                        viewModel.onGestureSeek(null)
                    },
                    onDragCancel = {
                        dragStartPos = null
                        cumulativeDragX = 0f
                        pendingSeekTarget = null
                        viewModel.onGestureBrightness(null)
                        viewModel.onGestureVolume(null)
                        viewModel.onGestureSeek(null)
                    },
                    onDrag = { _, dragAmount ->
                        if (uiState.isLocked || dragStartPos == null) return@detectDragGestures
                        val screenWidth = size.width
                        val screenHeight = size.height
                        val startX = dragStartPos!!.first

                        // Horizontal Drag -> Seek
                        if (kotlin.math.abs(dragAmount.x) > kotlin.math.abs(dragAmount.y) * 1.5f || pendingSeekTarget != null) {
                            cumulativeDragX += dragAmount.x
                            val seekOffset = (cumulativeDragX / screenWidth * 90000L).toLong()
                            val duration = viewModel.exoPlayer.duration.coerceAtLeast(0L)
                            val target = (initialSeekPos + seekOffset).coerceIn(0L, duration)
                            val delta = target - initialSeekPos
                            pendingSeekTarget = target
                            viewModel.onGestureSeek(delta)
                        }
                        // Vertical Drag Left -> Brightness
                        else if (startX < screenWidth * 0.4f) {
                            val delta = -dragAmount.y / screenHeight
                            val newBrightness = (initialBrightness + delta).coerceIn(0.05f, 1.0f)
                            initialBrightness = newBrightness
                            activity?.let { act ->
                                val lp = act.window.attributes
                                lp.screenBrightness = newBrightness
                                act.window.attributes = lp
                            }
                            viewModel.onGestureBrightness(newBrightness)
                        }
                        // Vertical Drag Right -> Volume
                        else if (startX > screenWidth * 0.6f) {
                            val delta = -dragAmount.y / screenHeight
                            val newVolRatio = (initialVolume + delta).coerceIn(0.0f, 1.0f)
                            initialVolume = newVolRatio
                            val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                            val targetVol = (newVolRatio * maxVol).toInt()
                            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0)
                            viewModel.onGestureVolume(newVolRatio)
                        }
                    }
                )
            }
    ) {
        val targetResizeMode = when (uiState.aspectRatioMode) {
            AspectRatioMode.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
            AspectRatioMode.FILL -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
            AspectRatioMode.STRETCH -> AspectRatioFrameLayout.RESIZE_MODE_FILL
            AspectRatioMode.ZOOM_16_9 -> AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH
            AspectRatioMode.ZOOM_4_3 -> AspectRatioFrameLayout.RESIZE_MODE_FIXED_HEIGHT
        }

        // Media3 ExoPlayer AndroidView
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = viewModel.exoPlayer
                    useController = false
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    resizeMode = targetResizeMode
                }
            },
            update = { playerView ->
                if (playerView.player !== viewModel.exoPlayer) {
                    playerView.player = viewModel.exoPlayer
                }
                if (playerView.resizeMode != targetResizeMode) {
                    playerView.resizeMode = targetResizeMode
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Gesture Overlay HUD (Brightness %, Volume %, Seek delta, Double tap)
        GestureOverlay(
            brightness = uiState.gestureBrightness,
            volume = uiState.gestureVolume,
            seekDeltaMs = uiState.gestureSeekDelta,
            currentPosMs = uiState.currentPositionMs,
            totalDurationMs = uiState.durationMs,
            doubleTapText = uiState.doubleTapSeekText,
            isLocked = uiState.isLocked
        )

        // MX Player Controls Overlay
        PlayerControls(
            uiState = uiState,
            onBack = onBack,
            onPlayPause = { viewModel.togglePlayPause() },
            onSeek = { viewModel.seekTo(it) },
            onSeekRelative = { viewModel.seekRelative(it) },
            onNext = { viewModel.playNextVideo() },
            onPrev = { viewModel.playPrevVideo() },
            onCycleAspectRatio = { viewModel.cycleAspectRatio() },
            onCycleLoopMode = { viewModel.cycleLoopMode() },
            onToggleLock = { viewModel.toggleLock() },
            onOpenSpeedDialog = { viewModel.showSpeedDialog(!uiState.showSpeedDialog) },
            onOpenTrackDialog = { viewModel.showTrackDialog(!uiState.showTrackDialog) },
            onEnterPiP = onEnterPiP,
            onSpeedSelected = { viewModel.setPlaybackSpeed(it) },
            onAudioTrackSelected = { viewModel.selectAudioTrack(it) },
            onSubtitleTrackSelected = { viewModel.selectSubtitleTrack(it) }
        )

        // Playback Error Overlay
        uiState.errorMessage?.let { errorMsg ->
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.8f))
                    .padding(24.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = "Playback Error",
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Playback Failed",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = errorMsg,
                            color = Color.LightGray,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(onClick = onBack) {
                                Text("Back", color = Color.White)
                            }
                            Button(
                                onClick = { viewModel.retryPlayback() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF00E5FF),
                                    contentColor = Color.Black
                                )
                            ) {
                                Text("Retry", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Resume Playback Prompt Dialog
        if (uiState.showResumePrompt) {
            AlertDialog(
                onDismissRequest = { viewModel.dismissResumePrompt() },
                containerColor = Color(0xFF1E1E1E),
                title = { Text("Resume Video?", color = Color.White) },
                text = {
                    Text(
                        "Would you like to resume playback from where you left off at ${formatTime(uiState.savedResumePositionMs)}?",
                        color = Color.LightGray
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.resumeFromSavedPosition() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF), contentColor = Color.Black)
                    ) {
                        Text("Resume")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.dismissResumePrompt() }) {
                        Text("Start Over", color = Color.White)
                    }
                }
            )
        }
    }
}

private fun formatTime(ms: Long): String {
    if (ms <= 0) return "00:00"
    val seconds = (ms / 1000) % 60
    val minutes = (ms / (1000 * 60)) % 60
    val hours = (ms / (1000 * 60 * 60))
    return if (hours > 0) {
        String.format("%02d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
}
