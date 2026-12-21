package com.velotube.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.velotube.app.data.VideoRepository
import com.velotube.app.data.local.AppDatabase
import com.velotube.app.data.local.HistoryEntity
import com.velotube.app.data.local.SubscriptionEntity
import com.velotube.app.data.models.StreamDetail
import com.velotube.app.data.models.VideoItem
import com.velotube.app.player.PlayerManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab { HOME, SUBSCRIPTIONS, LIBRARY }

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = VideoRepository()
    private val db = AppDatabase.getInstance(application)
    val playerManager = PlayerManager(application)

    private val _activeTab = MutableStateFlow(AppTab.HOME)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Semua")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _homeVideos = MutableStateFlow<List<VideoItem>>(emptyList())
    val homeVideos: StateFlow<List<VideoItem>> = _homeVideos.asStateFlow()

    private val _searchResults = MutableStateFlow<List<VideoItem>>(emptyList())
    val searchResults: StateFlow<List<VideoItem>> = _searchResults.asStateFlow()

    private val _isSearchOpen = MutableStateFlow(false)
    val isSearchOpen: StateFlow<Boolean> = _isSearchOpen.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _activeStream = MutableStateFlow<StreamDetail?>(null)
    val activeStream: StateFlow<StreamDetail?> = _activeStream.asStateFlow()

    private val _isPlayerExpanded = MutableStateFlow(false)
    val isPlayerExpanded: StateFlow<Boolean> = _isPlayerExpanded.asStateFlow()

    private val _lastSkippedCategory = MutableStateFlow<String?>(null)
    val lastSkippedCategory: StateFlow<String?> = _lastSkippedCategory.asStateFlow()

    val history = db.historyDao().observeHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val subscriptions = db.subscriptionDao().observeSubscriptions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        loadHome("Semua")
        startSponsorBlockMonitor()
    }

    private fun startSponsorBlockMonitor() {
        viewModelScope.launch {
            while (true) {
                val skipped = playerManager.checkAndSkipSponsor()
                if (skipped != null) {
                    _lastSkippedCategory.value = skipped
                    delay(3_000)
                    _lastSkippedCategory.value = null
                }
                delay(500)
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
        _isSearchOpen.value = false
    }

    fun setSearchOpen(open: Boolean) {
        _isSearchOpen.value = open
        if (!open) _searchResults.value = emptyList()
    }

    fun loadHome(category: String) {
        _selectedCategory.value = category
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            repository.getHomeFeed(category)
                .onSuccess { _homeVideos.value = it }
                .onFailure { _errorMessage.value = "Gagal memuat feed: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun search(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            repository.searchVideos(query.trim())
                .onSuccess { _searchResults.value = it }
                .onFailure { _errorMessage.value = "Pencarian gagal: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun openVideo(videoUrl: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            repository.getStreamDetail(videoUrl)
                .onSuccess { detail ->
                    _activeStream.value = detail
                    _isPlayerExpanded.value = true
                    val playUrl = detail.bestVideoUrl ?: detail.hlsUrl ?: detail.bestAudioUrl
                    if (playUrl != null) {
                        playerManager.loadMedia(playUrl, detail.sponsorSegments)
                    }
                    db.historyDao().insert(
                        HistoryEntity(
                            videoId = detail.id,
                            url = detail.url,
                            title = detail.title,
                            channelName = detail.channelName,
                            channelUrl = detail.channelUrl,
                            thumbnailUrl = detail.thumbnailUrl,
                            durationSeconds = 0
                        )
                    )
                }
                .onFailure { _errorMessage.value = "Gagal membuka video: ${it.message}" }
            _isLoading.value = false
        }
    }

    fun minimizePlayer() {
        _isPlayerExpanded.value = false
    }

    fun expandPlayer() {
        if (_activeStream.value != null) _isPlayerExpanded.value = true
    }

    fun closePlayer() {
        playerManager.exoPlayer.stop()
        _activeStream.value = null
        _isPlayerExpanded.value = false
    }

    fun toggleSubscription(detail: StreamDetail, currentlySubscribed: Boolean) {
        viewModelScope.launch {
            if (currentlySubscribed) {
                db.subscriptionDao().unsubscribe(detail.channelUrl)
            } else {
                db.subscriptionDao().subscribe(
                    SubscriptionEntity(
                        channelUrl = detail.channelUrl,
                        channelName = detail.channelName,
                        avatarUrl = detail.channelAvatarUrl
                    )
                )
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            db.historyDao().clearAll()
        }
    }

    override fun onCleared() {
        super.onCleared()
        playerManager.release()
    }
}
