package com.example.mxplayer.ui.folders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mxplayer.data.VideoFolder
import com.example.mxplayer.data.VideoItem
import com.example.mxplayer.ui.videos.VideoListItem

@Composable
fun FolderDetailScreen(
    folder: VideoFolder,
    videosInFolder: List<VideoItem>,
    onBack: () -> Unit,
    onVideoClick: (VideoItem, List<VideoItem>) -> Unit,
    onToggleFavorite: (VideoItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1E1E1E))
                .padding(horizontal = 8.dp, vertical = 12.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = folder.name,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${videosInFolder.size} videos",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }

            if (videosInFolder.isNotEmpty()) {
                IconButton(onClick = { onVideoClick(videosInFolder.first(), videosInFolder) }) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "Play All", tint = Color(0xFF00E5FF))
                }
                IconButton(onClick = { onVideoClick(videosInFolder.shuffled().first(), videosInFolder.shuffled()) }) {
                    Icon(Icons.Default.Shuffle, contentDescription = "Shuffle", tint = Color.White)
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(videosInFolder, key = { it.id }) { video ->
                VideoListItem(
                    video = video,
                    onClick = { onVideoClick(video, videosInFolder) },
                    onToggleFavorite = { onToggleFavorite(video) }
                )
            }
        }
    }
}
