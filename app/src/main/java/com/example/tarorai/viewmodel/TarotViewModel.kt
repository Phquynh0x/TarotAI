package com.example.tarorai.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.tarorai.data.TarotCard
import com.example.tarorai.data.TarotRepository
import com.example.tarorai.db.HistoryDao
import com.example.tarorai.db.ReadingHistory
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class DailyReadingState {
    object Initial : DailyReadingState()
    object Loading : DailyReadingState()
    data class Revealed(val card: TarotCard, val isRevealed: Boolean = false) : DailyReadingState()
}

sealed class ThreeCardReadingState {
    object Initial : ThreeCardReadingState()
    object Shuffling : ThreeCardReadingState()
    object Dealing : ThreeCardReadingState()
    data class Dealt(
        val cards: List<TarotCard>,
        val flipped: List<Boolean> = listOf(false, false, false)
    ) : ThreeCardReadingState()
}

class TarotViewModel(
    private val repository: TarotRepository,
    private val historyDao: HistoryDao
) : ViewModel() {

    private val _dailyReadingState = MutableStateFlow<DailyReadingState>(DailyReadingState.Initial)
    val dailyReadingState: StateFlow<DailyReadingState> = _dailyReadingState.asStateFlow()

    private val _threeCardReadingState = MutableStateFlow<ThreeCardReadingState>(ThreeCardReadingState.Initial)
    val threeCardReadingState: StateFlow<ThreeCardReadingState> = _threeCardReadingState.asStateFlow()

    // Cards loaded from Firestore (or fallback)
    private val _cards = MutableStateFlow<List<TarotCard>>(emptyList())
    val cards: StateFlow<List<TarotCard>> = _cards.asStateFlow()

    private val _isLoadingCards = MutableStateFlow(true)
    val isLoadingCards: StateFlow<Boolean> = _isLoadingCards.asStateFlow()

    val history: StateFlow<List<ReadingHistory>> = historyDao.getAllHistory()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        fetchCardsFromFirestore()
    }

    /**
     * Fetch cards from Firestore on ViewModel init.
     * Falls back to local data if Firestore is unavailable.
     */
    private fun fetchCardsFromFirestore() {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoadingCards.value = true
            try {
                val fetchedCards = repository.fetchCardsFromFirestore()
                _cards.value = fetchedCards
                Log.d("TarotVM", "Loaded ${fetchedCards.size} cards")
            } catch (e: Exception) {
                Log.e("TarotVM", "Failed to fetch cards", e)
                _cards.value = repository.majorArcanaFallback
            } finally {
                _isLoadingCards.value = false
            }
        }
    }

    /**
     * Draw a daily card:
     * - Initially isRevealed = false (show card back)
     * - When user taps, call revealDailyCard() to flip
     */
    fun drawDailyCard() {
        val cardList = _cards.value.ifEmpty { repository.majorArcanaFallback }
        val card = repository.drawDailyCard(cardList)
        _dailyReadingState.value = DailyReadingState.Revealed(card, isRevealed = false)
    }

    /**
     * Reveal the daily card (trigger flip animation).
     */
    fun revealDailyCard() {
        val currentState = _dailyReadingState.value
        if (currentState is DailyReadingState.Revealed && !currentState.isRevealed) {
            _dailyReadingState.value = currentState.copy(isRevealed = true)
        }
    }

    fun resetDailyReading() {
        _dailyReadingState.value = DailyReadingState.Initial
    }

    // ---- Three Card Spread ----

    fun startShuffle() {
        viewModelScope.launch {
            _threeCardReadingState.value = ThreeCardReadingState.Shuffling
            delay(2000)

            _threeCardReadingState.value = ThreeCardReadingState.Dealing
            delay(500)

            val cardList = _cards.value.ifEmpty { repository.majorArcanaFallback }
            val drawnCards = repository.drawThreeCardSpread(cardList)
            if (drawnCards.size == 3) {
                _threeCardReadingState.value = ThreeCardReadingState.Dealt(drawnCards)
            }
        }
    }

    fun flipCard(index: Int) {
        val currentState = _threeCardReadingState.value
        if (currentState is ThreeCardReadingState.Dealt) {
            val newFlipped = currentState.flipped.toMutableList()
            newFlipped[index] = true
            _threeCardReadingState.value = currentState.copy(flipped = newFlipped)
        }
    }

    fun resetThreeCardReading() {
        _threeCardReadingState.value = ThreeCardReadingState.Initial
    }

    // ---- Save Reading (Room + Firestore) ----

    fun saveDailyReading(card: TarotCard) {
        viewModelScope.launch(Dispatchers.IO) {
            // Save to local Room DB
            historyDao.insertReading(
                ReadingHistory(
                    timestamp = System.currentTimeMillis(),
                    spreadType = "DAILY",
                    cardIds = listOf(card.id)
                )
            )

            // Save to Firestore
            val userId = FirebaseAuth.getInstance().currentUser?.uid
            if (userId != null) {
                repository.saveReadingToFirestore(
                    userId = userId,
                    cardId = card.id,
                    type = "daily"
                )
            }
        }
    }

    fun saveThreeCardReading(cards: List<TarotCard>) {
        viewModelScope.launch(Dispatchers.IO) {
            // Save to local Room DB
            historyDao.insertReading(
                ReadingHistory(
                    timestamp = System.currentTimeMillis(),
                    spreadType = "THREE_CARD",
                    cardIds = cards.map { it.id }
                )
            )

            // Save to Firestore
            val userId = FirebaseAuth.getInstance().currentUser?.uid
            if (userId != null) {
                repository.saveThreeCardReadingToFirestore(
                    userId = userId,
                    cardIds = cards.map { it.id }
                )
            }
        }
    }

    fun getCardById(id: Int): TarotCard? {
        val cardList = _cards.value.ifEmpty { repository.majorArcanaFallback }
        return repository.getCardById(cardList, id)
    }

    fun resetStates() {
        _dailyReadingState.value = DailyReadingState.Initial
        _threeCardReadingState.value = ThreeCardReadingState.Initial
    }
}

class TarotViewModelFactory(
    private val repository: TarotRepository,
    private val historyDao: HistoryDao
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TarotViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TarotViewModel(repository, historyDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
