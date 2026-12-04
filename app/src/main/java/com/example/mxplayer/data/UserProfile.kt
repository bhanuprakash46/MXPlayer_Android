package com.example.mxplayer.data

data class UserProfile(
    val name: String = "Khadeer Baba",
    val email: String = "khadeer.baba@company.com",
    val isVip: Boolean = true,
    val watchTimeHours: Float = 42.5f,
    val videosWatchedCount: Int = 128,
    val totalPlaylists: Int = 8,
    val storageUsedGb: Float = 100.0f,
    val storageTotalGb: Float = 128.0f,
    val avatarUrl: String = ""
)
