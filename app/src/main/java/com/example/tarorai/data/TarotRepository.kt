package com.example.tarorai.data

import android.util.Log
import com.example.tarorai.R
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.security.SecureRandom

class TarotRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val secureRandom = SecureRandom()

    // Map card id -> local drawable resource
    private val localImageMap = mapOf(
        0 to R.drawable.arcana_00,
        1 to R.drawable.arcana_01,
        2 to R.drawable.arcana_02,
        3 to R.drawable.arcana_03,
        4 to R.drawable.arcana_04,
        5 to R.drawable.arcana_05,
        6 to R.drawable.arcana_06,
        7 to R.drawable.arcana_07,
        8 to R.drawable.arcana_08,
        9 to R.drawable.arcana_09,
        10 to R.drawable.arcana_10,
        11 to R.drawable.arcana_11,
        12 to R.drawable.arcana_12,
        13 to R.drawable.arcana_13,
        14 to R.drawable.arcana_14,
        15 to R.drawable.arcana_15,
        16 to R.drawable.arcana_16,
        17 to R.drawable.arcana_17,
        18 to R.drawable.arcana_18,
        19 to R.drawable.arcana_19,
        20 to R.drawable.arcana_20,
        21 to R.drawable.arcana_21
    )

    // Fallback: hardcoded 22 Major Arcana Cards (used if Firestore fails)
    val majorArcanaFallback = listOf(
        TarotCard(id = 0, name = "The Fool", imageRes = R.drawable.arcana_00, arcanaType = ArcanaType.MAJOR, essence = "New Beginnings", message = "A journey into the unknown. Trust your intuition and embrace fresh starts without fear. Let the universe guide your steps."),
        TarotCard(id = 1, name = "The Magician", imageRes = R.drawable.arcana_01, arcanaType = ArcanaType.MAJOR, essence = "Manifestation", message = "You hold the power to shape your reality. The tools for success are already within your grasp. Tap into your infinite potential."),
        TarotCard(id = 2, name = "The High Priestess", imageRes = R.drawable.arcana_02, arcanaType = ArcanaType.MAJOR, essence = "Wisdom gained through silence and intuition. You have recently unlocked a hidden truth.", message = "Look beyond the veil of the material world. Your subconscious mind holds the answers you seek. Listen to your inner voice."),
        TarotCard(id = 3, name = "The Empress", imageRes = R.drawable.arcana_03, arcanaType = ArcanaType.MAJOR, essence = "Abundance", message = "A time of great growth and nurturing. Cultivate the beauty around you and allow your creativity to blossom. Nurture your soul."),
        TarotCard(id = 4, name = "The Emperor", imageRes = R.drawable.arcana_04, arcanaType = ArcanaType.MAJOR, essence = "Structure", message = "Establish order in chaos. Leadership and stability will form the foundation of your future achievements. Take command of your destiny."),
        TarotCard(id = 5, name = "The Hierophant", imageRes = R.drawable.arcana_05, arcanaType = ArcanaType.MAJOR, essence = "Tradition", message = "Seek wisdom from established institutions and learned mentors. Align with core beliefs that stand the test of time."),
        TarotCard(id = 6, name = "The Lovers", imageRes = R.drawable.arcana_06, arcanaType = ArcanaType.MAJOR, essence = "Harmony", message = "A powerful bond or significant choice approaches. Seek unity and trust the power of true emotional connection."),
        TarotCard(id = 7, name = "The Chariot", imageRes = R.drawable.arcana_07, arcanaType = ArcanaType.MAJOR, essence = "Determination", message = "Overcome obstacles through sheer force of will. Stay focused on your goals and charge forward to victory. Harness conflicting energies."),
        TarotCard(id = 8, name = "Strength", imageRes = R.drawable.arcana_08, arcanaType = ArcanaType.MAJOR, essence = "Courage", message = "True strength lies in quiet resilience and compassionate control. Subdue raw impulses with gentle understanding."),
        TarotCard(id = 9, name = "The Hermit", imageRes = R.drawable.arcana_09, arcanaType = ArcanaType.MAJOR, essence = "Introspection", message = "Withdraw from the noise seeking inner illumination. Solitude will light the path toward profound personal truth."),
        TarotCard(id = 10, name = "Wheel of Fortune", imageRes = R.drawable.arcana_10, arcanaType = ArcanaType.MAJOR, essence = "A turning point is here. Fate is moving in your favor, bringing unexpected cycles of change.", message = "The cosmic wheel turns constantly. Embrace change and adapt to shifting currents; luck and destiny are intertwined."),
        TarotCard(id = 11, name = "Justice", imageRes = R.drawable.arcana_11, arcanaType = ArcanaType.MAJOR, essence = "Equilibrium", message = "Actions carry consequences. Seek fairness and uncover the truth. Balance will be restored in time."),
        TarotCard(id = 12, name = "The Hanged Man", imageRes = R.drawable.arcana_12, arcanaType = ArcanaType.MAJOR, essence = "Surrender", message = "Pause and view the world from a new perspective. Letting go brings profound clarity and spiritual enlightenment."),
        TarotCard(id = 13, name = "Death", imageRes = R.drawable.arcana_13, arcanaType = ArcanaType.MAJOR, essence = "Transformation", message = "The end of one cycle heralds the beginning of another. Do not fear letting go; embrace the necessary metamorphosis."),
        TarotCard(id = 14, name = "Temperance", imageRes = R.drawable.arcana_14, arcanaType = ArcanaType.MAJOR, essence = "Moderation", message = "Blend opposing forces to find the middle path. Patience and moderation are key to restoring inner peace."),
        TarotCard(id = 15, name = "The Devil", imageRes = R.drawable.arcana_15, arcanaType = ArcanaType.MAJOR, essence = "Illusion", message = "Break free from the chains holding you back. Identify toxic attachments and reclaim your personal freedom."),
        TarotCard(id = 16, name = "The Tower", imageRes = R.drawable.arcana_16, arcanaType = ArcanaType.MAJOR, essence = "Upheaval", message = "False foundations must fall to rebuild stronger ones. Sudden change brings liberation disguised as chaos."),
        TarotCard(id = 17, name = "The Star", imageRes = R.drawable.arcana_17, arcanaType = ArcanaType.MAJOR, essence = "Hope and renewal on the horizon. Your path leads towards a period of spiritual healing.", message = "Follow your guiding light. Inspiration and hope pour forth, renewing your spirit after challenging times."),
        TarotCard(id = 18, name = "The Moon", imageRes = R.drawable.arcana_18, arcanaType = ArcanaType.MAJOR, essence = "Mystery", message = "Things are not as they seem. Navigate through the shadows of uncertainty using your untamed intuition."),
        TarotCard(id = 19, name = "The Sun", imageRes = R.drawable.arcana_19, arcanaType = ArcanaType.MAJOR, essence = "Vitality", message = "Joy, success, and positivity radiate in your life. Basking in this warm energy reveals your authentic self."),
        TarotCard(id = 20, name = "Judgement", imageRes = R.drawable.arcana_20, arcanaType = ArcanaType.MAJOR, essence = "Reawakening", message = "Heed the call of your higher self. Absolute clarity and spiritual absolution invite a total life transformation."),
        TarotCard(id = 21, name = "The World", imageRes = R.drawable.arcana_21, arcanaType = ArcanaType.MAJOR, essence = "Fulfillment", message = "A glorious cycle concludes. Wholeness and successful culmination bring the universe to your fingertips.")
    )

    /**
     * Fetch tarot cards from Firestore collection "tarot_cards".
     * Falls back to local hardcoded data if Firestore fails.
     */
    suspend fun fetchCardsFromFirestore(): List<TarotCard> {
        return try {
            val snapshot = firestore.collection("tarot_cards")
                .get()
                .await()

            if (snapshot.isEmpty) {
                Log.d("TarotRepo", "Firestore empty, using fallback data")
                majorArcanaFallback
            } else {
                snapshot.documents.mapNotNull { doc ->
                    val id = (doc.getLong("id") ?: return@mapNotNull null).toInt()
                    val name = doc.getString("name") ?: return@mapNotNull null
                    val essence = doc.getString("essence") ?: ""
                    val message = doc.getString("message") ?: ""
                    val imageUrl = doc.getString("imageUrl") ?: ""

                    TarotCard(
                        id = id,
                        name = name,
                        imageRes = localImageMap[id] ?: R.drawable.ic_launcher_foreground,
                        imageUrl = imageUrl,
                        arcanaType = ArcanaType.MAJOR,
                        essence = essence,
                        message = message
                    )
                }.sortedBy { it.id }
            }
        } catch (e: Exception) {
            Log.e("TarotRepo", "Firestore fetch failed, using fallback", e)
            majorArcanaFallback
        }
    }

    /**
     * Save a reading record to Firestore "user_readings" collection.
     */
    suspend fun saveReadingToFirestore(
        userId: String,
        cardId: Int,
        type: String // "daily" or "three_card"
    ) {
        try {
            val reading = hashMapOf(
                "userId" to userId,
                "cardId" to cardId,
                "timestamp" to com.google.firebase.Timestamp.now(),
                "type" to type
            )
            firestore.collection("user_readings").add(reading).await()
            Log.d("TarotRepo", "Reading saved to Firestore")
        } catch (e: Exception) {
            Log.e("TarotRepo", "Failed to save reading to Firestore", e)
        }
    }

    /**
     * Save multiple cards (for 3-card spread) to Firestore.
     */
    suspend fun saveThreeCardReadingToFirestore(
        userId: String,
        cardIds: List<Int>
    ) {
        try {
            val reading = hashMapOf(
                "userId" to userId,
                "cardIds" to cardIds,
                "timestamp" to com.google.firebase.Timestamp.now(),
                "type" to "three_card"
            )
            firestore.collection("user_readings").add(reading).await()
            Log.d("TarotRepo", "Three card reading saved to Firestore")
        } catch (e: Exception) {
            Log.e("TarotRepo", "Failed to save 3-card reading to Firestore", e)
        }
    }

    // ---- Local utility functions (still used by ViewModel) ----

    fun drawDailyCard(cards: List<TarotCard>): TarotCard {
        val index = secureRandom.nextInt(cards.size)
        return cards[index]
    }

    fun drawThreeCardSpread(cards: List<TarotCard>): List<TarotCard> {
        val shuffledDeck = cards.toMutableList()
        for (i in shuffledDeck.size - 1 downTo 1) {
            val j = secureRandom.nextInt(i + 1)
            val temp = shuffledDeck[i]
            shuffledDeck[i] = shuffledDeck[j]
            shuffledDeck[j] = temp
        }
        return shuffledDeck.take(3)
    }

    fun getCardById(cards: List<TarotCard>, id: Int): TarotCard? {
        return cards.find { it.id == id }
    }
}
