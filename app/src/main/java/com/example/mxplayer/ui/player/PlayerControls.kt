package com.example.mxplayer.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerControls(
    uiState: PlayerUiState,
    onBack: () -> Unit,
    onPlayPause: () -> Unit,
    onSeek: (Long) -> Unit,
    onSeekRelative: (Long) -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onCycleAspectRatio: () -> Unit,
    onCycleLoopMode: () -> Unit,
    onToggleLock: () -> Unit,
    onOpenSpeedDialog: () -> Unit,
    onOpenTrackDialog: () -> Unit,
    onEnterPiP: () -> Unit,
    onSpeedSelected: (Float) -> Unit,
    onAudioTrackSelected: (Int) -> Unit,
    onSubtitleTrackSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {

        // Floating Lock Button when controls are locked
        if (uiState.isLocked) {
            IconButton(
                onClick = onToggleLock,
                modifier = Modifier
                    .padding(24.dp)
                    .align(Alignment.TopStart)
                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                    .size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Unlock Controls",
                    tint = Color.Yellow
                )
            }
            return@Box
        }

        AnimatedVisibility(
            visible = uiState.controlsVisible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
            ) {
                // Top Toolbar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .background(Color.Black.copy(alpha = 0.7f))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    Text(
                        text = uiState.currentVideo?.title ?: "MX Player",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                    )

                    // Track selector (Audio / Subtitles)
                    IconButton(onClick = onOpenTrackDialog) {
                        Icon(
                            imageVector = Icons.Default.Subtitles,
                            contentDescription = "Audio & Subtitles",
                            tint = if (uiState.selectedSubtitleTrackIndex != -1) Color(0xFF00E5FF) else Color.White
                        )
                    }

                    // Speed selector
                    IconButton(onClick = onOpenSpeedDialog) {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = "Playback Speed",
                            tint = if (uiState.playbackSpeed != 1.0f) Color(0xFF00E5FF) else Color.White
                        )
                    }

                    // Aspect ratio cycle
                    IconButton(onClick = onCycleAspectRatio) {
                        Icon(
                            imageVector = Icons.Default.AspectRatio,
                            contentDescription = "Aspect Ratio: ${uiState.aspectRatioMode.displayName}",
                            tint = Color.White
                        )
                    }

                    // Lock button
                    IconButton(onClick = onToggleLock) {
                        Icon(
                            imageVector = Icons.Default.LockOpen,
                            contentDescription = "Lock",
                            tint = Color.White
                        )
                    }
                }

                // Center Playback Buttons
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                ) {
                    // Prev Video
                    IconButton(
                        onClick = onPrev,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipPrevious,
                            contentDescription = "Previous Video",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // Rewind 10s
                    IconButton(
                        onClick = { onSeekRelative(-10000L) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Replay10,
                            contentDescription = "Rewind 10s",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    // Play/Pause Main Button
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(68.dp)
                            .background(Color(0xFF00E5FF), CircleShape)
                            .clickable { onPlayPause() }
                    ) {
                        if (uiState.isBuffering) {
                            CircularProgressIndicator(
                                color = Color.Black,
                                modifier = Modifier.size(36.dp)
                            )
                        } else {
                            Icon(
                                imageVector = if (uiState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (uiState.isPlaying) "Pause" else "Play",
                                tint = Color.Black,
                                modifier = Modifier.size(42.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    // Forward 10s
                    IconButton(
                        onClick = { onSeekRelative(10000L) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Forward10,
                            contentDescription = "Forward 10s",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // Next Video
                    IconButton(
                        onClick = onNext,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = "Next Video",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                // Bottom Scrubber Bar & Controls
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(Color.Black.copy(alpha = 0.7f))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = formatTime(uiState.currentPositionMs),
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )

                        Slider(
                            value = uiState.currentPositionMs.toFloat(),
                            onValueChange = { onSeek(it.toLong()) },
                            valueRange = 0f..uiState.durationMs.coerceAtLeast(1L).toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF00E5FF),
                                activeTrackColor = Color(0xFF00E5FF),
                                inactiveTrackColor = Color.Gray.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp)
                        )

                        Text(
                            text = formatTime(uiState.durationMs),
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    ) {
                        // Loop mode toggle
                        TextButton(onClick = onCycleLoopMode) {
                            Icon(
                                imageVector = when (uiState.loopMode) {
                                    LoopMode.ONE -> Icons.Default.RepeatOne
                                    LoopMode.ALL -> Icons.Default.Repeat
                                    LoopMode.OFF -> Icons.Default.Repeat
                                },
                                contentDescription = "Loop Mode",
                                tint = if (uiState.loopMode != LoopMode.OFF) Color(0xFF00E5FF) else Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = uiState.loopMode.displayName,
                                color = if (uiState.loopMode != LoopMode.OFF) Color(0xFF00E5FF) else Color.Gray,
                                fontSize = 12.sp
                            )
                        }

                        // Display aspect ratio badge
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.15f),
                            modifier = Modifier.clickable { onCycleAspectRatio() }
                        ) {
                            Text(
                                text = uiState.aspectRatioMode.displayName,
                                color = Color.White,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        // PiP Mode button
                        IconButton(onClick = onEnterPiP) {
                            Icon(
                                imageVector = Icons.Default.PictureInPictureAlt,
                                contentDescription = "Picture in Picture",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }

        // Speed Dialog
        if (uiState.showSpeedDialog) {
            AlertDialog(
                onDismissRequest = { onOpenSpeedDialog() },
                title = { Text("Playback Speed", color = Color.White) },
                containerColor = Color(0xFF1E1E1E),
                text = {
                    Column {
                        val speeds = listOf(0.25f, 0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f)
                        speeds.forEach { speed ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSpeedSelected(speed) }
                                    .padding(vertical = 12.dp, horizontal = 8.dp)
                            ) {
                                RadioButton(
                                    selected = uiState.playbackSpeed == speed,
                                    onClick = { onSpeedSelected(speed) },
                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF00E5FF))
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (speed == 1.0f) "Normal (1.0x)" else "${speed}x",
                                    color = Color.White,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                },
                confirmButton = {}
            )
        }

        // Tracks Bottom Sheet / Dialog
        if (uiState.showTrackDialog) {
            AlertDialog(
                onDismissRequest = { onOpenTrackDialog() },
                title = { Text("Audio & Subtitles", color = Color.White) },
                containerColor = Color(0xFF1E1E1E),
                text = {
                    LazyColumn(modifier = Modifier.heightIn(max = 350.dp)) {
                        item {
                            Text(
                                text = "Audio Tracks",
                                color = Color(0xFF00E5FF),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        if (uiState.audioTracks.isEmpty()) {
                            item {
                                Text("Default Audio", color = Color.Gray, fontSize = 14.sp)
                            }
                        } else {
                            items(uiState.audioTracks) { track ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onAudioTrackSelected(track.index) }
                                        .padding(vertical = 8.dp)
                                ) {
                                    RadioButton(
                                        selected = uiState.selectedAudioTrackIndex == track.index,
                                        onClick = { onAudioTrackSelected(track.index) },
                                        colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF00E5FF))
                                    )
                                    Text(track.name, color = Color.White)
                                }
                            }
                        }

                        item {
                            Divider(
                                color = Color.Gray.copy(alpha = 0.3f),
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                            Text(
                                text = "Subtitle Tracks",
                                color = Color(0xFF00E5FF),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }

                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSubtitleTrackSelected(-1) }
                                    .padding(vertical = 8.dp)
                            ) {
                                RadioButton(
                                    selected = uiState.selectedSubtitleTrackIndex == -1,
                                    onClick = { onSubtitleTrackSelected(-1) },
                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF00E5FF))
                                )
                                Text("Disable Subtitles", color = Color.White)
                            }
                        }

                        items(uiState.subtitleTracks) { track ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSubtitleTrackSelected(track.index) }
                                    .padding(vertical = 8.dp)
                            ) {
                                RadioButton(
                                    selected = uiState.selectedSubtitleTrackIndex == track.index,
                                    onClick = { onSubtitleTrackSelected(track.index) },
                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF00E5FF))
                                )
                                Text(track.name, color = Color.White)
                            }
                        }
                    }
                },
                confirmButton = {}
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
