package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface KeywordDao {
    @Query("SELECT * FROM keywords ORDER BY dateAdded DESC")
    fun getAllKeywords(): Flow<List<KeywordEntity>>

    @Query("SELECT * FROM keywords WHERE isEnabled = 1")
    fun getActiveKeywords(): Flow<List<KeywordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKeyword(keyword: KeywordEntity)

    @Query("DELETE FROM keywords WHERE keyword = :keyword")
    suspend fun deleteKeyword(keyword: String)

    @Query("UPDATE keywords SET isEnabled = :isEnabled WHERE keyword = :keyword")
    suspend fun updateKeywordStatus(keyword: String, isEnabled: Boolean)
}
