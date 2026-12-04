package com.example.mxplayer.data

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MediaRepository(private val context: Context) {

    private val sampleVideos = listOf(
        VideoItem(
            id = -101L,
            title = "Big Buck Bunny 4K (Demo)",
            path = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            uri = Uri.parse("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"),
            durationMs = 596000L,
            sizeBytes = 158000000L,
            dateAddedSec = System.currentTimeMillis() / 1000,
            resolution = "1920x1080",
            folderName = "Demo Stream",
            folderPath = "Demo Stream",
            isNetworkStream = true
        ),
        VideoItem(
            id = -102L,
            title = "Elephant Dream (Demo)",
            path = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
            uri = Uri.parse("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"),
            durationMs = 653000L,
            sizeBytes = 180000000L,
            dateAddedSec = System.currentTimeMillis() / 1000 - 1000,
            resolution = "1920x1080",
            folderName = "Demo Stream",
            folderPath = "Demo Stream",
            isNetworkStream = true
        ),
        VideoItem(
            id = -103L,
            title = "For Bigger Blazes (Demo)",
            path = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            uri = Uri.parse("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"),
            durationMs = 15000L,
            sizeBytes = 15000000L,
            dateAddedSec = System.currentTimeMillis() / 1000 - 2000,
            resolution = "1280x720",
            folderName = "Demo Stream",
            folderPath = "Demo Stream",
            isNetworkStream = true
        ),
        VideoItem(
            id = -104L,
            title = "Tears of Steel 4K (Demo)",
            path = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
            uri = Uri.parse("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"),
            durationMs = 734000L,
            sizeBytes = 220000000L,
            dateAddedSec = System.currentTimeMillis() / 1000 - 3000,
            resolution = "1920x1080",
            folderName = "Demo Stream",
            folderPath = "Demo Stream",
            isNetworkStream = true
        ),
        VideoItem(
            id = -105L,
            title = "Sintel Animated Film (Demo)",
            path = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
            uri = Uri.parse("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4"),
            durationMs = 522000L,
            sizeBytes = 140000000L,
            dateAddedSec = System.currentTimeMillis() / 1000 - 4000,
            resolution = "1920x1080",
            folderName = "Demo Stream",
            folderPath = "Demo Stream",
            isNetworkStream = true
        )
    )

    suspend fun loadMediaLibrary(): Pair<List<VideoItem>, List<VideoFolder>> = withContext(Dispatchers.IO) {
        val videos = getAllVideos()
        val folders = buildFolders(videos)
        videos to folders
    }

    suspend fun getAllVideos(): List<VideoItem> = withContext(Dispatchers.IO) {
        val videoList = mutableListOf<VideoItem>()
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.TITLE,
            MediaStore.Video.Media.DATA,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.DATE_ADDED,
            MediaStore.Video.Media.RESOLUTION
        )

        try {
            val cursor = context.contentResolver.query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                "${MediaStore.Video.Media.DATE_ADDED} DESC"
            )

            cursor?.use { c ->
                val idColumn = c.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                val titleColumn = c.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE)
                val dataColumn = c.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)
                val durationColumn = c.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                val sizeColumn = c.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
                val dateColumn = c.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)
                val resColumn = c.getColumnIndex(MediaStore.Video.Media.RESOLUTION)

                while (c.moveToNext()) {
                    val id = c.getLong(idColumn)
                    val title = c.getString(titleColumn) ?: "Video $id"
                    val path = c.getString(dataColumn) ?: ""
                    val duration = c.getLong(durationColumn)
                    val size = c.getLong(sizeColumn)
                    val dateAdded = c.getLong(dateColumn)
                    val res = if (resColumn != -1) c.getString(resColumn) ?: "" else ""

                    val contentUri = ContentUris.withAppendedId(
                        MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                        id
                    )

                    val parentPath = path.substringBeforeLast('/', "")
                    val folderName = parentPath.substringAfterLast('/', "").ifEmpty { "Internal Storage" }

                    videoList.add(
                        VideoItem(
                            id = id,
                            title = title,
                            path = path,
                            uri = contentUri,
                            durationMs = duration,
                            sizeBytes = size,
                            dateAddedSec = dateAdded,
                            resolution = res,
                            folderName = folderName,
                            folderPath = parentPath,
                            isNetworkStream = false
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Include sample demo videos so user can test player immediately even without local files
        return@withContext (videoList + sampleVideos)
    }

    fun buildFolders(videos: List<VideoItem>): List<VideoFolder> {
        val folderMap = mutableMapOf<String, MutableList<VideoItem>>()

        for (v in videos) {
            val key = v.folderPath.ifEmpty { v.folderName }
            folderMap.getOrPut(key) { mutableListOf() }.add(v)
        }

        return folderMap.map { (path, videoGroup) ->
            val firstVideo = videoGroup.first()
            val totalSize = videoGroup.sumOf { it.sizeBytes }
            VideoFolder(
                name = firstVideo.folderName,
                path = path,
                videoCount = videoGroup.size,
                totalSizeBytes = totalSize,
                coverVideo = firstVideo
            )
        }.sortedByDescending { it.videoCount }
    }

    suspend fun getFolders(): List<VideoFolder> = withContext(Dispatchers.IO) {
        buildFolders(getAllVideos())
    }
}
