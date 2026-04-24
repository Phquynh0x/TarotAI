package com.example.tarorai.data

enum class ArcanaType {
    MAJOR,
    MINOR
}

data class TarotCard(
    val id: Int = 0,
    val name: String = "",
    val imageRes: Int = 0,          // Local drawable resource
    val imageUrl: String = "",      // Firestore image URL (optional)
    val arcanaType: ArcanaType = ArcanaType.MAJOR,
    val essence: String = "",
    val message: String = ""
)
