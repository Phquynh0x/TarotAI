package com.example.tarorai.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reading_history")
data class ReadingHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long,
    val spreadType: String, // "DAILY" or "THREE_CARD"
    val cardIds: List<Int>
)
