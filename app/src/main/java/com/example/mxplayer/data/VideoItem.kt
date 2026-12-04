package com.example.mxplayer.data

import android.net.Uri

data class VideoItem(
    val id: Long,
    val title: String,
    val path: String,
    val uri: Uri = Uri.EMPTY,
    val durationMs: Long,
    val sizeBytes: Long,
    val dateAddedSec: Long,
    val resolution: String = "",
    val folderName: String = "Internal",
    val folderPath: String = "",
    val isFavorite: Boolean = false,
    val isNetworkStream: Boolean = false
) {
    val formattedDuration: String
        get() {
            if (durationMs <= 0) return "00:00"
            val seconds = (durationMs / 1000) % 60
            val minutes = (durationMs / (1000 * 60)) % 60
            val hours = (durationMs / (1000 * 60 * 60))
            return if (hours > 0) {
                String.format("%02d:%02d:%02d", hours, minutes, seconds)
            } else {
                String.format("%02d:%02d", minutes, seconds)
            }
        }

    val formattedSize: String
        get() {
            if (sizeBytes <= 0) return ""
            val kb = sizeBytes / 1024.0
            val mb = kb / 1024.0
            val gb = mb / 1024.0
            return when {
                gb >= 1.0 -> String.format("%.2f GB", gb)
                mb >= 1.0 -> String.format("%.1f MB", mb)
                else -> String.format("%.0f KB", kb)
            }
        }

    val durationFormatted: String get() = formattedDuration
    val sizeFormatted: String get() = formattedSize
}
