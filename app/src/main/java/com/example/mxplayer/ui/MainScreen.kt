package com.example.mxplayer.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mxplayer.data.AuthPreferences
import com.example.mxplayer.data.MediaRepository
import com.example.mxplayer.data.PlaybackPreferences
import com.example.mxplayer.data.VideoFolder
import com.example.mxplayer.data.VideoItem
import com.example.mxplayer.ui.auth.AuthFlowScreen
import com.example.mxplayer.ui.comparison.FeatureComparisonScreen
import com.example.mxplayer.ui.components.PermissionHandler
import com.example.mxplayer.ui.dashboard.DashboardScreen
import com.example.mxplayer.ui.downloads.DownloadsScreen
import com.example.mxplayer.ui.favorites.FavoritesScreen
import com.example.mxplayer.ui.folders.FolderDetailScreen
import com.example.mxplayer.ui.folders.FoldersScreen
import com.example.mxplayer.ui.navigation.AppNavigationDrawerContent
import com.example.mxplayer.ui.network.NetworkStreamScreen
import com.example.mxplayer.ui.privatevideos.PrivateVideosScreen
import com.example.mxplayer.ui.profile.ProfileScreen
import com.example.mxplayer.ui.search.SearchScreen
import com.example.mxplayer.ui.settings.SettingsScreen
import com.example.mxplayer.ui.videos.VideosScreen
import kotlinx.coroutines.launch

enum class MainTab(val title: String) {
    DASHBOARD("Home"),
    LIBRARY("Library"),
    VIDEOS("Videos"),
    DOWNLOADS("Downloads"),
    PROFILE("Profile")
}

enum class ExtraScreen {
    NONE,
    PRIVATE_VIDEOS,
    FEATURE_COMPARISON,
    SEARCH,
    SETTINGS,
    STREAM,
    FAVORITES
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onPlayVideo: (VideoItem, List<VideoItem>) -> Unit,
    isPlayerActive: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repository = remember { MediaRepository(context) }
    val prefs = remember { PlaybackPreferences(context) }
    val authPrefs = remember { AuthPreferences(context) }
    val coroutineScope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    var currentTab by remember { mutableStateOf(MainTab.DASHBOARD) }
    var currentExtraScreen by remember { mutableStateOf(ExtraScreen.NONE) }
    var selectedFolder by remember { mutableStateOf<VideoFolder?>(null) }
    var isLoggedIn by remember { mutableStateOf(authPrefs.isLoggedIn) }
    var showGuestLoginPrompt by remember { mutableStateOf(false) }

    var videos by remember { mutableStateOf<List<VideoItem>>(emptyList()) }
    var folders by remember { mutableStateOf<List<VideoFolder>>(emptyList()) }
    var isLoadingMedia by remember { mutableStateOf(false) }
    var recentStreams by remember { mutableStateOf(prefs.getRecentStreams()) }
    var privateVideoUris by remember { mutableStateOf(prefs.getPrivateVideoUris()) }

    fun loadData() {
        coroutineScope.launch {
            isLoadingMedia = true
            try {
                val (rawVideos, builtFolders) = repository.loadMediaLibrary()
                val favSet = prefs.getFavorites()
                videos = rawVideos.map { v ->
                    v.copy(isFavorite = favSet.contains(v.uri.toString()))
                }
                folders = builtFolders
                privateVideoUris = prefs.getPrivateVideoUris()
            } finally {
                isLoadingMedia = false
            }
        }
    }

    fun toggleFavorite(video: VideoItem) {
        val newFav = !video.isFavorite
        val uriKey = video.uri.toString()
        prefs.setFavorite(uriKey, newFav)
        videos = videos.map { v ->
            if (v.uri.toString() == uriKey) v.copy(isFavorite = newFav) else v
        }
    }

    val favoriteVideos = remember(videos) {
        videos.filter { it.isFavorite }
    }

    val downloadedVideos = remember(videos) {
        videos.filter { video ->
            !video.isNetworkStream && (
                video.folderName.equals("Download", ignoreCase = true) ||
                    video.folderName.equals("Downloads", ignoreCase = true) ||
                    video.folderPath.split('/').any {
                        it.equals("Download", ignoreCase = true) || it.equals("Downloads", ignoreCase = true)
                    }
                )
        }
    }

    // System Back Press Navigation Handler
    val isBackHandlerEnabled = !isPlayerActive && (
        currentExtraScreen != ExtraScreen.NONE ||
            selectedFolder != null ||
            currentTab != MainTab.DASHBOARD ||
            drawerState.isOpen
        )

    BackHandler(enabled = isBackHandlerEnabled) {
        when {
            drawerState.isOpen -> {
                coroutineScope.launch { drawerState.close() }
            }
            currentExtraScreen != ExtraScreen.NONE -> {
                currentExtraScreen = ExtraScreen.NONE
            }
            selectedFolder != null -> {
                selectedFolder = null
            }
            currentTab != MainTab.DASHBOARD -> {
                currentTab = MainTab.DASHBOARD
            }
        }
    }

    if (!isLoggedIn) {
        AuthFlowScreen(
            authPrefs = authPrefs,
            onLoginSuccess = {
                isLoggedIn = true
                currentTab = MainTab.DASHBOARD
                currentExtraScreen = ExtraScreen.NONE
            },
            onContinueAsGuest = {
                isLoggedIn = true
                currentTab = MainTab.DASHBOARD
                currentExtraScreen = ExtraScreen.NONE
            }
        )
        return
    }

    // Guest Restricted Navigation Guard
    fun navigateWithGuestGuard(targetExtra: ExtraScreen? = null, targetTab: MainTab? = null) {
        if (authPrefs.isGuestMode) {
            showGuestLoginPrompt = true
        } else {
            if (targetExtra != null) currentExtraScreen = targetExtra
            if (targetTab != null) {
                currentTab = targetTab
                currentExtraScreen = ExtraScreen.NONE
            }
        }
    }

    PermissionHandler(
        onPermissionGranted = { loadData() }
    ) {
        LaunchedEffect(Unit) {
            if (videos.isEmpty() && !isLoadingMedia) {
                loadData()
            }
        }

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                AppNavigationDrawerContent(
                    profile = authPrefs.getUserProfile(),
                    isGuestMode = authPrefs.isGuestMode,
                    onNavigate = { route ->
                        when (route) {
                            "internal_videos" -> {
                                currentTab = MainTab.VIDEOS
                                currentExtraScreen = ExtraScreen.NONE
                            }
                            "downloads" -> {
                                navigateWithGuestGuard(targetTab = MainTab.DOWNLOADS)
                            }
                            "private_videos" -> {
                                currentExtraScreen = ExtraScreen.PRIVATE_VIDEOS
                            }
                            "playlists" -> {
                                navigateWithGuestGuard(targetTab = MainTab.VIDEOS)
                            }
                            "history" -> {
                                navigateWithGuestGuard(targetTab = MainTab.VIDEOS)
                            }
                            "favorites" -> {
                                navigateWithGuestGuard(targetExtra = ExtraScreen.FAVORITES)
                            }
                            "network_stream" -> {
                                currentExtraScreen = ExtraScreen.STREAM
                            }
                            "feature_comparison" -> {
                                currentExtraScreen = ExtraScreen.FEATURE_COMPARISON
                            }
                            "settings" -> {
                                currentExtraScreen = ExtraScreen.SETTINGS
                            }
                            "local_files" -> {
                                currentTab = MainTab.LIBRARY
                                currentExtraScreen = ExtraScreen.NONE
                            }
                            else -> {
                                currentTab = MainTab.DASHBOARD
                                currentExtraScreen = ExtraScreen.NONE
                            }
                        }
                    },
                    onCloseDrawer = {
                        coroutineScope.launch { drawerState.close() }
                    }
                )
            }
        ) {
            Scaffold(
                topBar = {
                    if (selectedFolder == null && currentExtraScreen == ExtraScreen.NONE) {
                        TopAppBar(
                            navigationIcon = {
                                IconButton(onClick = {
                                    coroutineScope.launch { drawerState.open() }
                                }) {
                                    Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White)
                                }
                            },
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "MX",
                                        color = Color(0xFF00E5FF),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 22.sp
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "PLAYER",
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 22.sp
                                    )
                                }
                            },
                            actions = {
                                IconButton(onClick = { currentExtraScreen = ExtraScreen.SEARCH }) {
                                    Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.White)
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1E1E1E))
                        )
                    }
                },
                bottomBar = {
                    if (selectedFolder == null && currentExtraScreen == ExtraScreen.NONE) {
                        NavigationBar(containerColor = Color(0xFF1E1E1E)) {
                            MainTab.values().forEach { tab ->
                                NavigationBarItem(
                                    selected = currentTab == tab,
                                    onClick = {
                                        if (tab == MainTab.DOWNLOADS && authPrefs.isGuestMode) {
                                            showGuestLoginPrompt = true
                                        } else {
                                            currentTab = tab
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = when (tab) {
                                                MainTab.DASHBOARD -> Icons.Default.Home
                                                MainTab.LIBRARY -> Icons.Default.Folder
                                                MainTab.VIDEOS -> Icons.Default.Movie
                                                MainTab.DOWNLOADS -> Icons.Default.Download
                                                MainTab.PROFILE -> Icons.Default.Person
                                            },
                                            contentDescription = tab.title
                                        )
                                    },
                                    label = { Text(tab.title, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color(0xFF00E5FF),
                                        selectedTextColor = Color(0xFF00E5FF),
                                        indicatorColor = Color(0xFF00E5FF).copy(alpha = 0.2f),
                                        unselectedIconColor = Color.Gray,
                                        unselectedTextColor = Color.Gray
                                    )
                                )
                            }
                        }
                    }
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(Color(0xFF121212))
                ) {
                    if (currentExtraScreen != ExtraScreen.NONE) {
                        when (currentExtraScreen) {
                            ExtraScreen.PRIVATE_VIDEOS -> {
                                PrivateVideosScreen(
                                    authPrefs = authPrefs,
                                    allVideos = videos,
                                    privateVideoUris = privateVideoUris,
                                    onTogglePrivateVideo = { video ->
                                        if (prefs.isPrivateVideo(video.uri.toString())) {
                                            prefs.removePrivateVideoUri(video.uri.toString())
                                        } else {
                                            prefs.addPrivateVideoUri(video.uri.toString())
                                        }
                                        privateVideoUris = prefs.getPrivateVideoUris()
                                    },
                                    onPlayVideo = onPlayVideo,
                                    onBack = { currentExtraScreen = ExtraScreen.NONE },
                                    isPlayerActive = isPlayerActive
                                )
                            }
                            ExtraScreen.FEATURE_COMPARISON -> {
                                FeatureComparisonScreen(
                                    onBack = { currentExtraScreen = ExtraScreen.NONE }
                                )
                            }
                            ExtraScreen.SEARCH -> {
                                SearchScreen(
                                    folders = folders,
                                    videos = videos,
                                    onFolderClick = { folder ->
                                        selectedFolder = folder
                                        currentExtraScreen = ExtraScreen.NONE
                                    },
                                    onVideoClick = onPlayVideo,
                                    onToggleFavorite = { video -> toggleFavorite(video) },
                                    onBack = { currentExtraScreen = ExtraScreen.NONE }
                                )
                            }
                            ExtraScreen.SETTINGS -> {
                                SettingsScreen(
                                    prefs = prefs,
                                    authPrefs = authPrefs,
                                    onBack = { currentExtraScreen = ExtraScreen.NONE }
                                )
                            }
                            ExtraScreen.STREAM -> {
                                NetworkStreamScreen(
                                    recentStreams = recentStreams,
                                    onPlayStream = { streamVideo ->
                                        prefs.addRecentStream(streamVideo.path)
                                        recentStreams = prefs.getRecentStreams()
                                        onPlayVideo(streamVideo, listOf(streamVideo))
                                    },
                                    onBack = { currentExtraScreen = ExtraScreen.NONE }
                                )
                            }
                            ExtraScreen.FAVORITES -> {
                                FavoritesScreen(
                                    favoriteVideos = favoriteVideos,
                                    onVideoClick = onPlayVideo,
                                    onToggleFavorite = { video -> toggleFavorite(video) },
                                    onBack = { currentExtraScreen = ExtraScreen.NONE }
                                )
                            }
                            else -> {}
                        }
                    } else if (selectedFolder != null) {
                        val folderVideos = remember(videos, selectedFolder) {
                            videos.filter { it.folderPath == selectedFolder!!.path || it.folderName == selectedFolder!!.name }
                        }
                        FolderDetailScreen(
                            folder = selectedFolder!!,
                            videosInFolder = folderVideos,
                            onBack = { selectedFolder = null },
                            onVideoClick = onPlayVideo,
                            onToggleFavorite = { video -> toggleFavorite(video) }
                        )
                    } else {
                        when (currentTab) {
                            MainTab.DASHBOARD -> {
                                DashboardScreen(
                                    userProfile = authPrefs.getUserProfile(),
                                    videos = videos,
                                    onPlayVideo = onPlayVideo,
                                    isLoading = isLoadingMedia,
                                    privateCount = privateVideoUris.size,
                                    favoriteCount = favoriteVideos.size,
                                    onNavigateTab = { target ->
                                        when (target.lowercase()) {
                                            "videos", "internal", "playlists" -> currentTab = MainTab.VIDEOS
                                            "favorites" -> navigateWithGuestGuard(targetExtra = ExtraScreen.FAVORITES)
                                            "folders", "library" -> currentTab = MainTab.LIBRARY
                                            "downloads" -> navigateWithGuestGuard(targetTab = MainTab.DOWNLOADS)
                                            "private" -> currentExtraScreen = ExtraScreen.PRIVATE_VIDEOS
                                            "stream" -> currentExtraScreen = ExtraScreen.STREAM
                                            "comparison" -> currentExtraScreen = ExtraScreen.FEATURE_COMPARISON
                                            "login" -> isLoggedIn = false
                                            else -> currentTab = MainTab.VIDEOS
                                        }
                                    }
                                )
                            }
                            MainTab.LIBRARY -> {
                                FoldersScreen(
                                    folders = folders,
                                    onFolderClick = { selectedFolder = it }
                                )
                            }
                            MainTab.VIDEOS -> {
                                VideosScreen(
                                    videos = videos,
                                    onVideoClick = onPlayVideo,
                                    onToggleFavorite = { video -> toggleFavorite(video) },
                                    isLoading = isLoadingMedia
                                )
                            }
                            MainTab.DOWNLOADS -> {
                                DownloadsScreen(
                                    downloadedVideos = downloadedVideos,
                                    onPlayVideo = onPlayVideo,
                                    onToggleFavorite = { video -> toggleFavorite(video) },
                                    isLoading = isLoadingMedia,
                                    onBack = null,
                                    onSearchClick = { currentExtraScreen = ExtraScreen.SEARCH }
                                )
                            }
                            MainTab.PROFILE -> {
                                ProfileScreen(
                                    authPrefs = authPrefs,
                                    onLogout = {
                                        authPrefs.logout()
                                        isLoggedIn = false
                                    },
                                    onNavigateSettings = { currentExtraScreen = ExtraScreen.SETTINGS },
                                    onNavigateDownloads = { navigateWithGuestGuard(targetTab = MainTab.DOWNLOADS) },
                                    onNavigatePlaylists = { currentTab = MainTab.VIDEOS },
                                    onNavigatePrivateFolder = { currentExtraScreen = ExtraScreen.PRIVATE_VIDEOS },
                                    onNavigateCloudDrive = { currentExtraScreen = ExtraScreen.STREAM }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Guest Mode Login Required Dialog
    if (showGuestLoginPrompt) {
        AlertDialog(
            onDismissRequest = { showGuestLoginPrompt = false },
            containerColor = Color(0xFF1E1E1E),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF00E5FF))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Login Required", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(
                    "You are currently using Guest Mode. Please login to access Private Videos, Downloads, Playlists, and cloud sync.",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showGuestLoginPrompt = false
                        authPrefs.logout()
                        isLoggedIn = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF), contentColor = Color.Black)
                ) {
                    Text("Login Now", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showGuestLoginPrompt = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        )
    }
}
