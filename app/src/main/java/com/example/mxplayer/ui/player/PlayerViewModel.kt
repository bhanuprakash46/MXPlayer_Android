package com.example.mxplayer.ui.player

import android.app.Application
import android.media.AudioManager
import android.net.Uri
import android.view.Window
import android.view.WindowManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.exoplayer.ExoPlayer
import com.example.mxplayer.data.PlaybackPreferences
import com.example.mxplayer.data.VideoItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PlayerViewModel(application: Application) : AndroidViewModel(application) {

    private var playerInitialized = false
    val exoPlayer: ExoPlayer by lazy {
        playerInitialized = true
        ExoPlayer.Builder(application).build().also { player ->
            player.addListener(playerListener)
        }
    }
    private val prefs = PlaybackPreferences(application)

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    private var updateProgressJob: Job? = null

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _uiState.update { it.copy(isPlaying = isPlaying) }
            if (isPlaying) {
                startProgressTracker()
            } else {
                stopProgressTracker()
                saveCurrentPosition()
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            val isBuffering = playbackState == Player.STATE_BUFFERING
            _uiState.update {
                it.copy(
                    isBuffering = isBuffering,
                    durationMs = exoPlayer.duration.coerceAtLeast(0L)
                )
            }

            if (playbackState == Player.STATE_ENDED) {
                when (_uiState.value.loopMode) {
                    LoopMode.ONE -> {
                        exoPlayer.seekTo(0)
                        exoPlayer.play()
                    }
                    LoopMode.ALL -> {
                        playNextVideo()
                    }
                    LoopMode.OFF -> {
                        if (_uiState.value.currentIndex < _uiState.value.playlist.size - 1) {
                            playNextVideo()
                        }
                    }
                }
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val index = exoPlayer.currentMediaItemIndex
            val playlist = _uiState.value.playlist
            if (index in playlist.indices) {
                _uiState.update {
                    it.copy(
                        currentIndex = index,
                        currentVideo = playlist[index],
                        currentPositionMs = 0L,
                        durationMs = exoPlayer.duration.coerceAtLeast(playlist[index].durationMs),
                        errorMessage = null
                    )
                }
            }
        }

        override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
            stopProgressTracker()
            val message = when {
                error.cause?.message?.contains("Cleartext", ignoreCase = true) == true ->
                    "Cleartext HTTP stream blocked."
                _uiState.value.currentVideo?.isNetworkStream == true ->
                    "Unable to stream video. Check your internet connection or URL."
                else ->
                    "Cannot play this video (${error.errorCodeName})."
            }
            _uiState.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    errorMessage = message
                )
            }
        }

        override fun onTracksChanged(tracks: Tracks) {
            extractTracks(tracks)
        }
    }

    fun loadVideo(video: VideoItem, playlist: List<VideoItem> = listOf(video)) {
        val validPlaylist = playlist.filter { it.uri != Uri.EMPTY }
        if (video.uri == Uri.EMPTY) {
            _uiState.update {
                it.copy(
                    currentVideo = video,
                    playlist = validPlaylist,
                    currentIndex = 0,
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = "Video source is unavailable.",
                    showResumePrompt = false,
                    controlsVisible = true
                )
            }
            return
        }

        val effectivePlaylist = if (validPlaylist.isNotEmpty()) validPlaylist else listOf(video)
        val index = effectivePlaylist.indexOfFirst { it.uri == video.uri }.coerceAtLeast(0)
        val savedPos = prefs.getPosition(video.uri.toString())
        val shouldPromptResume = savedPos > 5000L && prefs.autoResume

        _uiState.update {
            it.copy(
                currentVideo = video,
                playlist = effectivePlaylist,
                currentIndex = index,
                isPlaying = false,
                isBuffering = true,
                currentPositionMs = 0L,
                durationMs = video.durationMs.coerceAtLeast(0L),
                bufferedPositionMs = 0L,
                isLocked = false,
                controlsVisible = true,
                showSpeedDialog = false,
                showTrackDialog = false,
                audioTracks = emptyList(),
                subtitleTracks = emptyList(),
                selectedAudioTrackIndex = -1,
                selectedSubtitleTrackIndex = -1,
                gestureBrightness = null,
                gestureVolume = null,
                gestureSeekDelta = null,
                showResumePrompt = shouldPromptResume,
                savedResumePositionMs = if (shouldPromptResume) savedPos else 0L,
                errorMessage = null
            )
        }

        val mediaItems = effectivePlaylist.map { v ->
            MediaItem.Builder()
                .setUri(v.uri)
                .setMediaId(v.id.toString())
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(v.title)
                        .build()
                )
                .build()
        }

        exoPlayer.playWhenReady = !shouldPromptResume
        exoPlayer.setMediaItems(mediaItems, index, 0L)
        exoPlayer.prepare()
    }

    fun retryPlayback() {
        val video = _uiState.value.currentVideo ?: return
        loadVideo(video, _uiState.value.playlist)
    }

    fun resumeFromSavedPosition() {
        val pos = _uiState.value.savedResumePositionMs
        exoPlayer.seekTo(pos)
        _uiState.update { it.copy(showResumePrompt = false, currentPositionMs = pos) }
        exoPlayer.playWhenReady = true
    }

    fun dismissResumePrompt() {
        _uiState.update { it.copy(showResumePrompt = false) }
        exoPlayer.playWhenReady = true
    }

    fun togglePlayPause() {
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
        } else {
            exoPlayer.play()
        }
    }

    fun seekTo(positionMs: Long) {
        exoPlayer.seekTo(positionMs)
        _uiState.update { it.copy(currentPositionMs = positionMs) }
    }

    fun seekRelative(offsetMs: Long) {
        val target = (exoPlayer.currentPosition + offsetMs).coerceIn(0L, exoPlayer.duration.coerceAtLeast(0L))
        seekTo(target)
        val text = if (offsetMs > 0) "+${offsetMs / 1000}s" else "${offsetMs / 1000}s"
        _uiState.update { it.copy(doubleTapSeekText = text) }
        viewModelScope.launch {
            delay(1000)
            _uiState.update { it.copy(doubleTapSeekText = null) }
        }
    }

    fun playNextVideo() {
        val state = _uiState.value
        if (state.playlist.isEmpty()) return
        val nextIndex = (state.currentIndex + 1) % state.playlist.size
        val nextVideo = state.playlist[nextIndex]
        _uiState.update { it.copy(currentIndex = nextIndex, currentVideo = nextVideo, errorMessage = null) }
        exoPlayer.seekToDefaultPosition(nextIndex)
        exoPlayer.playWhenReady = true
    }

    fun playPrevVideo() {
        val state = _uiState.value
        if (state.playlist.isEmpty()) return
        val prevIndex = if (state.currentIndex - 1 < 0) state.playlist.size - 1 else state.currentIndex - 1
        val prevVideo = state.playlist[prevIndex]
        _uiState.update { it.copy(currentIndex = prevIndex, currentVideo = prevVideo, errorMessage = null) }
        exoPlayer.seekToDefaultPosition(prevIndex)
        exoPlayer.playWhenReady = true
    }

    fun setPlaybackSpeed(speed: Float) {
        exoPlayer.playbackParameters = PlaybackParameters(speed)
        _uiState.update { it.copy(playbackSpeed = speed, showSpeedDialog = false) }
    }

    fun cycleAspectRatio(): AspectRatioMode {
        val current = _uiState.value.aspectRatioMode
        val next = when (current) {
            AspectRatioMode.FIT -> AspectRatioMode.FILL
            AspectRatioMode.FILL -> AspectRatioMode.STRETCH
            AspectRatioMode.STRETCH -> AspectRatioMode.ZOOM_16_9
            AspectRatioMode.ZOOM_16_9 -> AspectRatioMode.ZOOM_4_3
            AspectRatioMode.ZOOM_4_3 -> AspectRatioMode.FIT
        }
        _uiState.update { it.copy(aspectRatioMode = next) }
        return next
    }

    fun cycleLoopMode() {
        val next = when (_uiState.value.loopMode) {
            LoopMode.OFF -> LoopMode.ONE
            LoopMode.ONE -> LoopMode.ALL
            LoopMode.ALL -> LoopMode.OFF
        }
        _uiState.update { it.copy(loopMode = next) }
    }

    fun toggleLock() {
        val newLock = !_uiState.value.isLocked
        _uiState.update { it.copy(isLocked = newLock, controlsVisible = !newLock) }
    }

    fun toggleControlsVisibility() {
        if (!_uiState.value.isLocked) {
            _uiState.update { it.copy(controlsVisible = !it.controlsVisible) }
        }
    }

    fun showSpeedDialog(show: Boolean) {
        _uiState.update { it.copy(showSpeedDialog = show) }
    }

    fun showTrackDialog(show: Boolean) {
        _uiState.update { it.copy(showTrackDialog = show) }
    }

    // Gesture Handlers
    fun onGestureBrightness(value: Float?) {
        _uiState.update { it.copy(gestureBrightness = value) }
    }

    fun onGestureVolume(value: Float?) {
        _uiState.update { it.copy(gestureVolume = value) }
    }

    fun onGestureSeek(deltaMs: Long?) {
        _uiState.update { it.copy(gestureSeekDelta = deltaMs) }
    }

    // Audio & Subtitle Track Switching
    fun selectAudioTrack(index: Int) {
        val tracks = exoPlayer.currentTracks
        var audioGroupCount = 0
        for (group in tracks.groups) {
            if (group.type == C.TRACK_TYPE_AUDIO) {
                if (audioGroupCount == index) {
                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                        .buildUpon()
                        .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, 0))
                        .build()
                    _uiState.update { it.copy(selectedAudioTrackIndex = index) }
                    break
                }
                audioGroupCount++
            }
        }
    }

    fun selectSubtitleTrack(index: Int) {
        if (index == -1) {
            // Disable subtitles
            exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                .buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                .build()
            _uiState.update { it.copy(selectedSubtitleTrackIndex = -1) }
            return
        }

        val tracks = exoPlayer.currentTracks
        var subGroupCount = 0
        for (group in tracks.groups) {
            if (group.type == C.TRACK_TYPE_TEXT) {
                if (subGroupCount == index) {
                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                        .buildUpon()
                        .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                        .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, 0))
                        .build()
                    _uiState.update { it.copy(selectedSubtitleTrackIndex = index) }
                    break
                }
                subGroupCount++
            }
        }
    }

    private fun extractTracks(tracks: Tracks) {
        val audioList = mutableListOf<AudioTrackInfo>()
        val subList = mutableListOf<SubtitleTrackInfo>()

        var aIdx = 0
        var sIdx = 0

        for (group in tracks.groups) {
            val mediaTrackGroup = group.mediaTrackGroup
            val format = mediaTrackGroup.getFormat(0)

            if (group.type == C.TRACK_TYPE_AUDIO) {
                val lang = format.language ?: "Undetermined"
                val name = format.label ?: "Audio Track ${aIdx + 1} ($lang)"
                audioList.add(AudioTrackInfo(aIdx, name, lang, group.isSelected))
                aIdx++
            } else if (group.type == C.TRACK_TYPE_TEXT) {
                val lang = format.language ?: "Undetermined"
                val name = format.label ?: "Subtitle ${sIdx + 1} ($lang)"
                subList.add(SubtitleTrackInfo(sIdx, name, lang, group.isSelected))
                sIdx++
            }
        }

        _uiState.update {
            it.copy(
                audioTracks = audioList,
                subtitleTracks = subList,
                selectedAudioTrackIndex = audioList.indexOfFirst { a -> a.isSelected },
                selectedSubtitleTrackIndex = subList.indexOfFirst { s -> s.isSelected }
            )
        }
    }

    private fun startProgressTracker() {
        stopProgressTracker()
        updateProgressJob = viewModelScope.launch {
            while (true) {
                _uiState.update {
                    it.copy(
                        currentPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L),
                        bufferedPositionMs = exoPlayer.bufferedPosition.coerceAtLeast(0L),
                        durationMs = exoPlayer.duration.coerceAtLeast(0L)
                    )
                }
                delay(300)
            }
        }
    }

    private fun stopProgressTracker() {
        updateProgressJob?.cancel()
        updateProgressJob = null
    }

    private fun saveCurrentPosition() {
        _uiState.value.currentVideo?.let { video ->
            val pos = exoPlayer.currentPosition
            if (pos > 1000L) {
                prefs.savePosition(video.uri.toString(), pos)
            }
        }
    }

    override fun onCleared() {
        if (playerInitialized) {
            saveCurrentPosition()
            exoPlayer.release()
        }
        super.onCleared()
    }
}
