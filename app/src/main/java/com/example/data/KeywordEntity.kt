package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "keywords")
data class KeywordEntity(
    @PrimaryKey val keyword: String,
    val dateAdded: Long = System.currentTimeMillis(),
    val isEnabled: Boolean = true,
    val category: String = "Cartoons"
)
