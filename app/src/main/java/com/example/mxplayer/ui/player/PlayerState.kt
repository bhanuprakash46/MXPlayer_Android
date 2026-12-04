package com.example.mxplayer.ui.player

import androidx.media3.common.TrackGroup
import com.example.mxplayer.data.VideoItem

enum class AspectRatioMode(val displayName: String) {
    FIT("Fit Screen"),
    FILL("Crop / Fill"),
    STRETCH("Stretch"),
    ZOOM_16_9("16:9"),
    ZOOM_4_3("4:3")
}

enum class LoopMode(val displayName: String) {
    OFF("Loop Off"),
    ONE("Repeat One"),
    ALL("Repeat All")
}

data class AudioTrackInfo(
    val index: Int,
    val name: String,
    val language: String,
    val isSelected: Boolean
)

data class SubtitleTrackInfo(
    val index: Int,
    val name: String,
    val language: String,
    val isSelected: Boolean
)

data class PlayerUiState(
    val currentVideo: VideoItem? = null,
    val playlist: List<VideoItem> = emptyList(),
    val currentIndex: Int = 0,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = true,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val bufferedPositionMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val aspectRatioMode: AspectRatioMode = AspectRatioMode.FIT,
    val loopMode: LoopMode = LoopMode.OFF,
    val isLocked: Boolean = false,
    val controlsVisible: Boolean = true,
    
    // Gesture overlays
    val gestureBrightness: Float? = null, // 0.0 to 1.0
    val gestureVolume: Float? = null,     // 0.0 to 1.0
    val gestureSeekDelta: Long? = null,   // Seeking offset in ms
    val doubleTapSeekText: String? = null,
    
    // Track selections
    val audioTracks: List<AudioTrackInfo> = emptyList(),
    val subtitleTracks: List<SubtitleTrackInfo> = emptyList(),
    val selectedAudioTrackIndex: Int = -1,
    val selectedSubtitleTrackIndex: Int = -1,

    // Dialog & UI overlays
    val showSpeedDialog: Boolean = false,
    val showTrackDialog: Boolean = false,
    val showResumePrompt: Boolean = false,
    val savedResumePositionMs: Long = 0L,
    val errorMessage: String? = null
)
