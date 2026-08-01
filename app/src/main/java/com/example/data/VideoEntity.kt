package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "videos")
data class VideoEntity(
    @PrimaryKey val id: String,
    val title: String,
    val channelName: String,
    val description: String,
    val duration: String,
    val thumbnailUrl: String,
    val videoUrl: String,
    val isLocalUpload: Boolean = false,
    val keywordTag: String = "",
    val addedByParent: Boolean = false,
    val dateAdded: Long = System.currentTimeMillis(),
    val viewsCount: String = "150K views",
    val uploadedTimeAgo: String = "1 day ago",
    val category: String = "Entertainment",
    val isFavorite: Boolean = false
)
