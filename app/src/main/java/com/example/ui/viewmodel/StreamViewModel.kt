package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.Playlist
import com.example.data.model.StreamItem
import com.example.data.repository.StreamRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class StreamViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: StreamRepository
    private val database: AppDatabase

    init {
        database = AppDatabase.getDatabase(application)
        repository = StreamRepository(database.streamDao())
        
        // Initial setup
        viewModelScope.launch(Dispatchers.IO) {
            repository.prepopulateIfEmpty()
        }
    }

    // Playlists & Streams Flow
    val playlists: StateFlow<List<Playlist>> = repository.allPlaylists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<List<StreamItem>> = repository.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentStreams: StateFlow<List<StreamItem>> = repository.recentStreams
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filter and Categories state
    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Combined stream list based on selected category & search query
    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    val streams: StateFlow<List<StreamItem>> = combine(
        repository.allStreams,
        _selectedCategory,
        _searchQuery
    ) { all, category, search ->
        var list = all
        if (category != "All") {
            list = list.filter { it.category.equals(category, ignoreCase = true) }
        }
        if (search.isNotEmpty()) {
            list = list.filter { it.name.contains(search, ignoreCase = true) || it.category.contains(search, ignoreCase = true) }
        }
        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Player States
    private val _currentPlayingStream = MutableStateFlow<StreamItem?>(null)
    val currentPlayingStream: StateFlow<StreamItem?> = _currentPlayingStream.asStateFlow()

    // Analytics Model
    private val _networkLatency = MutableStateFlow(42) // ms
    val networkLatency: StateFlow<Int> = _networkLatency.asStateFlow()

    private val _streamBitrate = MutableStateFlow("6.2 Mbps")
    val streamBitrate: StateFlow<String> = _streamBitrate.asStateFlow()

    private val _audioCodec = MutableStateFlow("AAC stereo")
    val audioCodec: StateFlow<String> = _audioCodec.asStateFlow()

    private val _videoCodec = MutableStateFlow("H.264 Main")
    val videoCodec: StateFlow<String> = _videoCodec.asStateFlow()

    private val _fps = MutableStateFlow(60)
    val fps: StateFlow<Int> = _fps.asStateFlow()

    private val _bufferHealth = MutableStateFlow(100f) // percent
    val bufferHealth: StateFlow<Float> = _bufferHealth.asStateFlow()

    fun updateSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavorite(stream: StreamItem) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateStream(stream.copy(isFavorite = !stream.isFavorite))
        }
    }

    fun handleStreamPlayback(stream: StreamItem) {
        _currentPlayingStream.value = stream
        // Update stream statistics and history
        viewModelScope.launch(Dispatchers.IO) {
            val updated = stream.copy(lastWatched = System.currentTimeMillis())
            repository.updateStream(updated)
            
            // Randomize analytics state to simulate real ExoPlayer network polling
            _networkLatency.value = (20..85).random()
            _streamBitrate.value = stream.bitrate ?: "${(1..8).random()}.${(0..9).random()} Mbps"
            _audioCodec.value = stream.audioCodec ?: "AAC 5.1 Stereo"
            _videoCodec.value = stream.videoCodec ?: "H.264 High"
            _fps.value = if (stream.name.contains("60FPS")) 60 else listOf(24, 30, 60).random()
            _bufferHealth.value = (85..100).random().toFloat()
        }
    }

    fun updatePlaybackProgress(positionMs: Long, durationMs: Long) {
        val stream = _currentPlayingStream.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateStream(stream.copy(resumePosition = positionMs, duration = durationMs))
        }
    }

    fun importM3UPlaylist(name: String, url: String) {
        _isLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            repository.importM3UFromUrl(name, url)
            _isLoading.value = false
        }
    }

    fun deletePlaylist(playlistId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deletePlaylist(playlistId)
        }
    }

    fun quickConnect(
        url: String, 
        name: String = "Quick Network Stream", 
        category: String = "Quick Play",
        cookieValue: String? = null,
        refererValue: String? = null,
        originValue: String? = null,
        drmLicenceUrl: String? = null,
        userAgent: String? = null,
        drmScheme: String? = null
    ) {
        if (url.isEmpty()) {
            _currentPlayingStream.value = null
            return
        }
        _isLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            val streamId = repository.insertStream(
                StreamItem(
                    playlistId = 0, // Quick connect playlist
                    name = name.ifEmpty { "External Feed" },
                    url = url,
                    category = category,
                    logo = "https://images.unsplash.com/photo-1542204172-e7052809a9db?w=400&q=80",
                    isLive = url.contains(".m3u8") || url.contains(".mpd") || url.contains(".ism"),
                    resolution = "Auto Detect",
                    bitrate = "Adaptive",
                    audioCodec = "Detecting...",
                    videoCodec = "Detecting...",
                    cookieValue = cookieValue,
                    refererValue = refererValue,
                    originValue = originValue,
                    drmLicenceUrl = drmLicenceUrl,
                    userAgent = userAgent,
                    drmScheme = drmScheme
                )
            )
            val insertedStream = repository.getStreamById(streamId.toInt())
            if (insertedStream != null) {
                _currentPlayingStream.value = insertedStream
            }
            _isLoading.value = false
        }
    }
}
