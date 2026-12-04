package com.example.mxplayer.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mxplayer.data.UserProfile
import com.example.mxplayer.data.VideoItem
import com.example.mxplayer.ui.videos.VideoThumbnail

@Composable
fun DashboardScreen(
    userProfile: UserProfile,
    videos: List<VideoItem>,
    onPlayVideo: (VideoItem, List<VideoItem>) -> Unit,
    onNavigateTab: (String) -> Unit,
    isLoading: Boolean = false,
    privateCount: Int = 0,
    favoriteCount: Int = 0,
    modifier: Modifier = Modifier
) {
    val recentVideos = remember(videos) {
        videos.take(6)
    }
    val localVideoCount = remember(videos) {
        videos.count { !it.isNetworkStream }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Section: Continue Watching
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Continue Watching", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.weight(1f))
            Text("See All", color = Color(0xFF00E5FF), fontSize = 13.sp, modifier = Modifier.clickable { onNavigateTab("videos") })
        }

        if (isLoading && recentVideos.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                CircularProgressIndicator(color = Color(0xFF00E5FF), modifier = Modifier.size(32.dp))
            }
        } else if (recentVideos.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No videos available yet. Open Network Stream or add local videos.",
                    color = Color.Gray,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(recentVideos, key = { it.id }) { video ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .width(150.dp)
                            .clickable { onPlayVideo(video, recentVideos) }
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(80.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF2A2A2A))
                            ) {
                                VideoThumbnail(
                                    video = video,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Surface(
                                    color = Color.Black.copy(alpha = 0.7f),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(4.dp)
                                ) {
                                    Text(video.formattedDuration, color = Color.White, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(video.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(video.folderName, color = Color.Gray, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Guest Warning Banner if in Guest Mode
        if (userProfile.name == "Guest User") {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF00E5FF).copy(alpha = 0.12f)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00E5FF)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF00E5FF))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Login to access more features", color = Color(0xFF00E5FF), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Login to unlock private videos, downloads, playlists and more.", color = Color.Gray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { onNavigateTab("login") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF), contentColor = Color.Black),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Login Now", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Section: Categories (2x2 Grid)
        Text("Categories", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                CategoryCard(
                    title = "Internal Videos",
                    subtitle = "$localVideoCount Local • ${videos.size} Total",
                    icon = Icons.Default.CameraAlt,
                    bgGradient = listOf(Color(0xFF2563EB), Color(0xFF1D4ED8)),
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTab("internal") }
                )
                CategoryCard(
                    title = "Private Videos",
                    subtitle = "$privateCount Videos",
                    icon = Icons.Default.Lock,
                    bgGradient = listOf(Color(0xFF7C3AED), Color(0xFF6D28D9)),
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTab("private") }
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                CategoryCard(
                    title = "Downloads",
                    subtitle = "Manage Downloads",
                    icon = Icons.Default.Download,
                    bgGradient = listOf(Color(0xFF059669), Color(0xFF047857)),
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTab("downloads") }
                )
                CategoryCard(
                    title = "Network Stream",
                    subtitle = "Play URL / HLS",
                    icon = Icons.Default.Link,
                    bgGradient = listOf(Color(0xFFE11D48), Color(0xFFBE123C)),
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTab("stream") }
                )
            }
        }

        // Section: Quick Access
        Text("Quick Access", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceAround,
                modifier = Modifier.fillMaxWidth().padding(14.dp)
            ) {
                QuickAccessItem("Recent", Icons.Default.History) { onNavigateTab("videos") }
                QuickAccessItem("Favorites ($favoriteCount)", Icons.Default.Favorite) { onNavigateTab("favorites") }
                QuickAccessItem("Stream", Icons.Default.Link) { onNavigateTab("stream") }
                QuickAccessItem("Local Files", Icons.Default.Folder) { onNavigateTab("folders") }
            }
        }
    }
}

@Composable
fun CategoryCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    bgGradient: List<Color>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = bgGradient.first()),
        modifier = modifier
            .height(100.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
            Column {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(subtitle, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun QuickAccessItem(label: String, icon: ImageVector, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .background(Color(0xFF00E5FF).copy(alpha = 0.15f), shape = CircleShape)
        ) {
            Icon(icon, contentDescription = label, tint = Color(0xFF00E5FF), modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}
