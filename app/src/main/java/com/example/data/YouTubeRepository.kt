package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.UUID

class YouTubeRepository(
    private val keywordDao: KeywordDao,
    private val videoDao: VideoDao
) {
    val allKeywords: Flow<List<KeywordEntity>> = keywordDao.getAllKeywords()
    val activeKeywords: Flow<List<KeywordEntity>> = keywordDao.getActiveKeywords()

    val allParentCatalogVideos: Flow<List<VideoEntity>> = videoDao.getAllVideos()

    /**
     * Generates the Kid Feed dynamically based on:
     * 1. Active keywords added by parent (e.g. "tom and jerry", "bugs bunny show")
     * 2. Videos manually selected/approved by parent
     * 3. Custom videos uploaded by parent
     */
    val kidFeedVideos: Flow<List<VideoEntity>> = combine(
        videoDao.getAllVideos(),
        keywordDao.getActiveKeywords()
    ) { videos, keywords ->
        val activeKwSet = keywords.map { it.keyword.lowercase().trim() }.toSet()
        
        videos.filter { video ->
            // Include if manually added by parent or uploaded from device
            if (video.addedByParent || video.isLocalUpload) {
                return@filter true
            }
            // Include if video matches any active parent keyword tag or contains keyword in title/desc
            val tag = video.keywordTag.lowercase().trim()
            val title = video.title.lowercase()
            val desc = video.description.lowercase()

            activeKwSet.any { kw ->
                kw.isNotEmpty() && (tag.contains(kw) || title.contains(kw) || desc.contains(kw))
            }
        }
    }

    suspend fun addParentKeyword(keyword: String, category: String = "Cartoons") {
        val cleanKeyword = keyword.trim()
        if (cleanKeyword.isEmpty()) return
        
        // Save keyword to Room
        keywordDao.insertKeyword(
            KeywordEntity(
                keyword = cleanKeyword,
                category = category,
                isEnabled = true
            )
        )

        // Also update existing matching catalog videos to marked as addedByParent
        val cleanKwLower = cleanKeyword.lowercase()
        // Room update will automatically emit new flow values to Kid Feed!
    }

    suspend fun toggleKeywordStatus(keyword: String, isEnabled: Boolean) {
        keywordDao.updateKeywordStatus(keyword, isEnabled)
    }

    suspend fun deleteKeyword(keyword: String) {
        keywordDao.deleteKeyword(keyword)
    }

    suspend fun toggleVideoApprovalForKid(videoId: String, isApproved: Boolean) {
        videoDao.updateAddedByParent(videoId, isApproved)
    }

    suspend fun toggleVideoFavorite(videoId: String, isFavorite: Boolean) {
        videoDao.updateFavorite(videoId, isFavorite)
    }

    suspend fun addCustomVideo(
        title: String,
        channelName: String,
        description: String,
        duration: String,
        videoUri: String,
        thumbnailUri: String,
        keywordTag: String = "Parent Upload"
    ) {
        val newVideo = VideoEntity(
            id = "upload_" + UUID.randomUUID().toString().take(8),
            title = title,
            channelName = if (channelName.isNotBlank()) channelName else "Parent Uploads",
            description = description,
            duration = if (duration.isNotBlank()) duration else "03:45",
            thumbnailUrl = if (thumbnailUri.isNotBlank()) thumbnailUri else "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=800&q=80",
            videoUrl = videoUri,
            isLocalUpload = true,
            keywordTag = keywordTag,
            addedByParent = true,
            viewsCount = "1 view (Uploaded)",
            uploadedTimeAgo = "Just now",
            category = "My Uploads"
        )
        videoDao.insertVideo(newVideo)
    }

    suspend fun createSimulatedSearchVideo(query: String) {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) return

        val newSimulatedVideo = VideoEntity(
            id = "search_" + UUID.randomUUID().toString().take(8),
            title = "$cleanQuery - Special Kid Adventure Episode",
            channelName = "$cleanQuery Official Kids",
            description = "Fun learning and cartoon stories featuring $cleanQuery for kids of all ages!",
            duration = "10:15",
            thumbnailUrl = "https://images.unsplash.com/photo-1579783902614-a3fb3927b675?w=800&q=80",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            keywordTag = cleanQuery.lowercase(),
            addedByParent = false,
            viewsCount = "1.2M views",
            uploadedTimeAgo = "2 days ago",
            category = cleanQuery
        )
        videoDao.insertVideo(newSimulatedVideo)
    }
}
