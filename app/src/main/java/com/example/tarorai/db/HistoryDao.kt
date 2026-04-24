package com.example.tarorai.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertReading(reading: ReadingHistory): Long

    @Query("SELECT * FROM reading_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<ReadingHistory>>

    @Query("DELETE FROM reading_history")
    fun clearHistory(): Int
}
