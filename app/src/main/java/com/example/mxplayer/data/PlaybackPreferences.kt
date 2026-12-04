package com.example.mxplayer.data

import android.content.Context
import android.content.SharedPreferences

class PlaybackPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("mx_player_prefs", Context.MODE_PRIVATE)

    fun savePosition(videoUri: String, positionMs: Long) {
        prefs.edit().putLong("pos_$videoUri", positionMs).apply()
    }

    fun getPosition(videoUri: String): Long {
        return prefs.getLong("pos_$videoUri", 0L)
    }

    fun setFavorite(videoUri: String, isFav: Boolean) {
        val currentFavs = getFavorites().toMutableSet()
        if (isFav) {
            currentFavs.add(videoUri)
        } else {
            currentFavs.remove(videoUri)
        }
        prefs.edit().putStringSet("favorites", currentFavs).apply()
    }

    fun isFavorite(videoUri: String): Boolean {
        return getFavorites().contains(videoUri)
    }

    fun getFavorites(): Set<String> {
        return prefs.getStringSet("favorites", emptySet()) ?: emptySet()
    }

    fun addRecentStream(url: String) {
        val currentStreams = getRecentStreams().toMutableList()
        currentStreams.remove(url)
        currentStreams.add(0, url)
        if (currentStreams.size > 20) {
            currentStreams.removeAt(currentStreams.size - 1)
        }
        prefs.edit().putStringSet("recent_streams", currentStreams.toSet()).apply()
    }

    fun getRecentStreams(): List<String> {
        val set = prefs.getStringSet("recent_streams", emptySet()) ?: emptySet()
        return set.toList()
    }

    var defaultAspectRatio: Int
        get() = prefs.getInt("default_aspect_ratio", 0)
        set(value) = prefs.edit().putInt("default_aspect_ratio", value).apply()

    var autoResume: Boolean
        get() = prefs.getBoolean("auto_resume", true)
        set(value) = prefs.edit().putBoolean("auto_resume", value).apply()

    fun getPrivateVideoUris(): Set<String> {
        return prefs.getStringSet("private_video_uris", emptySet()) ?: emptySet()
    }

    fun addPrivateVideoUri(uri: String) {
        val set = getPrivateVideoUris().toMutableSet()
        set.add(uri)
        prefs.edit().putStringSet("private_video_uris", set).apply()
    }

    fun removePrivateVideoUri(uri: String) {
        val set = getPrivateVideoUris().toMutableSet()
        set.remove(uri)
        prefs.edit().putStringSet("private_video_uris", set).apply()
    }

    fun isPrivateVideo(uri: String): Boolean {
        return getPrivateVideoUris().contains(uri)
    }
}
