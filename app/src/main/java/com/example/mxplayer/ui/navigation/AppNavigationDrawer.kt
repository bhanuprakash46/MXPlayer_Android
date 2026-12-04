package com.example.mxplayer.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mxplayer.data.UserProfile

@Composable
fun AppNavigationDrawerContent(
    profile: UserProfile,
    isGuestMode: Boolean,
    onNavigate: (String) -> Unit,
    onCloseDrawer: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = Color(0xFF1E1E1E),
        drawerContentColor = Color.White,
        modifier = Modifier.width(300.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            // Profile Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                val initials = if (isGuestMode) "G" else {
                    profile.name.split(" ")
                        .filter { it.isNotBlank() }
                        .take(2)
                        .map { it.first().uppercaseChar() }
                        .joinToString("")
                        .ifEmpty { "U" }
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(52.dp)
                        .background(Color(0xFF00E5FF), shape = CircleShape)
                ) {
                    Text(
                        text = initials,
                        color = Color.Black,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.name,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = profile.email,
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }

            HorizontalDivider(color = Color.Gray.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(16.dp))

            // Navigation Items List matching Screen 4 wireframe
            DrawerMenuItem("Internal Videos", Icons.Default.OndemandVideo, locked = false) {
                onNavigate("internal_videos")
                onCloseDrawer()
            }
            DrawerMenuItem("Downloads", Icons.Default.Download, locked = isGuestMode) {
                onNavigate("downloads")
                onCloseDrawer()
            }
            DrawerMenuItem("Playlists", Icons.Default.QueueMusic, locked = isGuestMode) {
                onNavigate("playlists")
                onCloseDrawer()
            }
            DrawerMenuItem("Private Videos", Icons.Default.Lock, locked = isGuestMode) {
                onNavigate("private_videos")
                onCloseDrawer()
            }
            DrawerMenuItem("Watch History", Icons.Default.History, locked = isGuestMode) {
                onNavigate("history")
                onCloseDrawer()
            }
            DrawerMenuItem("Favorites", Icons.Default.Favorite, locked = isGuestMode) {
                onNavigate("favorites")
                onCloseDrawer()
            }
            DrawerMenuItem("Local Files", Icons.Default.Folder, locked = false) {
                onNavigate("local_files")
                onCloseDrawer()
            }
            DrawerMenuItem("Network Stream", Icons.Default.Link, locked = false) {
                onNavigate("network_stream")
                onCloseDrawer()
            }
            DrawerMenuItem("Feature Comparison", Icons.Default.Compare, locked = false) {
                onNavigate("feature_comparison")
                onCloseDrawer()
            }
            DrawerMenuItem("Settings", Icons.Default.Settings, locked = false) {
                onNavigate("settings")
                onCloseDrawer()
            }

            Spacer(modifier = Modifier.weight(1f))

            // Storage Used Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF121212)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Storage Used",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "${profile.storageUsedGb.toInt()} GB / ${profile.storageTotalGb.toInt()} GB",
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val usagePercent = profile.storageUsedGb / profile.storageTotalGb
                    LinearProgressIndicator(
                        progress = { usagePercent },
                        color = Color(0xFF00E5FF),
                        trackColor = Color.Gray.copy(alpha = 0.3f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "${(usagePercent * 100).toInt()}% used",
                        color = Color(0xFF00E5FF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }
    }
}

@Composable
fun DrawerMenuItem(
    label: String,
    icon: ImageVector,
    locked: Boolean,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Text(label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        if (locked) {
            Icon(Icons.Default.Lock, contentDescription = "Locked", tint = Color.Red.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
        } else {
            Icon(Icons.Default.LockOpen, contentDescription = "Unlocked", tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
        }
    }
}
