package com.velotube.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.velotube.app.ui.components.MiniPlayerBar
import com.velotube.app.ui.screens.HomeScreen
import com.velotube.app.ui.screens.LibraryScreen
import com.velotube.app.ui.screens.PlayerScreen
import com.velotube.app.ui.screens.SearchScreen
import com.velotube.app.ui.screens.SubscriptionsScreen
import com.velotube.app.ui.theme.BackgroundDark
import com.velotube.app.ui.theme.BrandRed
import com.velotube.app.ui.theme.TextPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VeloTubeScaffold(
    viewModel: MainViewModel,
    onEnterPip: () -> Unit
) {
    val activeTab by viewModel.activeTab.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val homeVideos by viewModel.homeVideos.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val isSearchOpen by viewModel.isSearchOpen.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val activeStream by viewModel.activeStream.collectAsState()
    val isPlayerExpanded by viewModel.isPlayerExpanded.collectAsState()
    val lastSkippedCategory by viewModel.lastSkippedCategory.collectAsState()
    val history by viewModel.history.collectAsState()
    val subscriptions by viewModel.subscriptions.collectAsState()

    Box(modifier = Modifier.fillMaxSize().background(BackgroundDark)) {
        Scaffold(
            containerColor = BackgroundDark,
            topBar = {
                if (!isSearchOpen && !isPlayerExpanded) {
                    TopAppBar(
                        title = {
                            Text(
                                text = "VeloTube",
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        navigationIcon = {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = BrandRed
                            )
                        },
                        actions = {
                            IconButton(onClick = { viewModel.setSearchOpen(true) }) {
                                Icon(Icons.Default.Search, contentDescription = "Cari", tint = TextPrimary)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundDark)
                    )
                }
            },
            bottomBar = {
                if (!isPlayerExpanded) {
                    Column {
                        activeStream?.let { stream ->
                            MiniPlayerBar(
                                stream = stream,
                                isPlaying = viewModel.playerManager.isPlaying(),
                                onExpand = { viewModel.expandPlayer() },
                                onTogglePlay = { viewModel.playerManager.togglePlayPause() },
                                onClose = { viewModel.closePlayer() }
                            )
                        }
                        NavigationBar(containerColor = BackgroundDark) {
                            NavigationBarItem(
                                selected = activeTab == AppTab.HOME,
                                onClick = { viewModel.selectTab(AppTab.HOME) },
                                icon = { Icon(Icons.Default.Home, contentDescription = "Beranda") },
                                label = { Text("Beranda") }
                            )
                            NavigationBarItem(
                                selected = activeTab == AppTab.SUBSCRIPTIONS,
                                onClick = { viewModel.selectTab(AppTab.SUBSCRIPTIONS) },
                                icon = { Icon(Icons.Default.Subscriptions, contentDescription = "Langganan") },
                                label = { Text("Langganan") }
                            )
                            NavigationBarItem(
                                selected = activeTab == AppTab.LIBRARY,
                                onClick = { viewModel.selectTab(AppTab.LIBRARY) },
                                icon = { Icon(Icons.Default.VideoLibrary, contentDescription = "Koleksi") },
                                label = { Text("Koleksi") }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isSearchOpen) {
                    SearchScreen(
                        results = searchResults,
                        isLoading = isLoading,
                        onSearch = { viewModel.search(it) },
                        onClose = { viewModel.setSearchOpen(false) },
                        onVideoClick = { viewModel.openVideo(it.url) }
                    )
                } else {
                    when (activeTab) {
                        AppTab.HOME -> HomeScreen(
                            videos = homeVideos,
                            selectedCategory = selectedCategory,
                            isLoading = isLoading,
                            errorMessage = errorMessage,
                            onSelectCategory = { viewModel.loadHome(it) },
                            onVideoClick = { viewModel.openVideo(it.url) }
                        )
                        AppTab.SUBSCRIPTIONS -> SubscriptionsScreen(subscriptions = subscriptions)
                        AppTab.LIBRARY -> LibraryScreen(
                            history = history,
                            onHistoryClick = { viewModel.openVideo(it) },
                            onClearHistory = { viewModel.clearHistory() }
                        )
                    }
                }
            }
        }

        if (isPlayerExpanded && activeStream != null) {
            val stream = activeStream!!
            val isSub = subscriptions.any { it.channelUrl == stream.channelUrl }
            PlayerScreen(
                stream = stream,
                playerManager = viewModel.playerManager,
                isSubscribed = isSub,
                lastSkippedCategory = lastSkippedCategory,
                onMinimize = { viewModel.minimizePlayer() },
                onEnterPip = onEnterPip,
                onToggleSubscribe = { viewModel.toggleSubscription(stream, isSub) },
                onRelatedClick = { viewModel.openVideo(it.url) }
            )
        }
    }
}
