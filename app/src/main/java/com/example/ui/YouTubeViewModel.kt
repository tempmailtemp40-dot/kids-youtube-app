package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.KeywordEntity
import com.example.data.VideoEntity
import com.example.data.YouTubeRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class AppMode {
    PARENT,
    KID
}

class YouTubeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: YouTubeRepository

    private val _appMode = MutableStateFlow(AppMode.PARENT)
    val appMode: StateFlow<AppMode> = _appMode.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedKidCategory = MutableStateFlow("All")
    val selectedKidCategory: StateFlow<String> = _selectedKidCategory.asStateFlow()

    private val _currentlyPlayingVideo = MutableStateFlow<VideoEntity?>(null)
    val currentlyPlayingVideo: StateFlow<VideoEntity?> = _currentlyPlayingVideo.asStateFlow()

    val keywords: StateFlow<List<KeywordEntity>>
    val allCatalogVideos: StateFlow<List<VideoEntity>>
    val kidFeedVideos: StateFlow<List<VideoEntity>>
    val parentSearchResults: StateFlow<List<VideoEntity>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = YouTubeRepository(database.keywordDao(), database.videoDao())

        keywords = repository.allKeywords
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allCatalogVideos = repository.allParentCatalogVideos
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        kidFeedVideos = repository.kidFeedVideos
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        parentSearchResults = combine(allCatalogVideos, searchQuery) { videos, query ->
            if (query.isBlank()) {
                videos
            } else {
                val qLower = query.lowercase().trim()
                val filtered = videos.filter { video ->
                    video.title.lowercase().contains(qLower) ||
                            video.description.lowercase().contains(qLower) ||
                            video.channelName.lowercase().contains(qLower) ||
                            video.keywordTag.lowercase().contains(qLower)
                }
                
                // If query returns no results, trigger simulated auto-generation of matching search video!
                if (filtered.isEmpty()) {
                    viewModelScope.launch {
                        repository.createSimulatedSearchVideo(query)
                    }
                }
                filtered
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun setAppMode(mode: AppMode) {
        _appMode.value = mode
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addKeyword(keyword: String, category: String = "Cartoons") {
        viewModelScope.launch {
            repository.addParentKeyword(keyword, category)
        }
    }

    fun toggleKeywordStatus(keyword: String, isEnabled: Boolean) {
        viewModelScope.launch {
            repository.toggleKeywordStatus(keyword, isEnabled)
        }
    }

    fun deleteKeyword(keyword: String) {
        viewModelScope.launch {
            repository.deleteKeyword(keyword)
        }
    }

    fun toggleVideoApproval(videoId: String, isApproved: Boolean) {
        viewModelScope.launch {
            repository.toggleVideoApprovalForKid(videoId, isApproved)
        }
    }

    fun toggleVideoFavorite(videoId: String, isFavorite: Boolean) {
        viewModelScope.launch {
            repository.toggleVideoFavorite(videoId, isFavorite)
        }
    }

    fun selectKidCategory(category: String) {
        _selectedKidCategory.value = category
    }

    fun playVideo(video: VideoEntity?) {
        _currentlyPlayingVideo.value = video
    }

    fun uploadVideo(
        title: String,
        channelName: String,
        description: String,
        duration: String,
        videoUri: String,
        thumbnailUri: String
    ) {
        viewModelScope.launch {
            repository.addCustomVideo(
                title = title,
                channelName = channelName,
                description = description,
                duration = duration,
                videoUri = videoUri,
                thumbnailUri = thumbnailUri
            )
        }
    }
}
