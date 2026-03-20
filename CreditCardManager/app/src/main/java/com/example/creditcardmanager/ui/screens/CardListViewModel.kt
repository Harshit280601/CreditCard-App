package com.example.creditcardmanager.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.creditcardmanager.AppHolder
import com.example.creditcardmanager.auth.AuthManager
import com.example.creditcardmanager.data.Card
import com.example.creditcardmanager.data.CardRepository
import com.example.creditcardmanager.ui.components.RevealedField
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Loads cards from Room; decrypts for UI. Reveal is gated by session; re-auth if expired.
 */
class CardListViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = CardRepository(application.applicationContext)
    val authManager: AuthManager = AppHolder.authManager

    val cards: StateFlow<List<Card>> = repository.getAllCards()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _revealedCardId = MutableStateFlow<Long?>(null)
    val revealedCardId: StateFlow<Long?> = _revealedCardId.asStateFlow()
    private val _revealedField = MutableStateFlow(RevealedField.None)
    val revealedField: StateFlow<RevealedField> = _revealedField.asStateFlow()

    fun isSessionValid(): Boolean = authManager.isSessionValid()

    /** Call when user taps reveal; only sets state if session is valid. Returns true if session was valid. */
    fun onRevealRequest(cardId: Long, field: RevealedField): Boolean {
        if (!authManager.isSessionValid()) return false
        _revealedCardId.value = cardId
        _revealedField.value = field
        return true
    }

    fun setRevealed(cardId: Long, field: RevealedField) {
        _revealedCardId.value = cardId
        _revealedField.value = field
    }

    fun clearRevealed() {
        _revealedCardId.value = null
        _revealedField.value = RevealedField.None
    }

    fun deleteCard(card: Card) {
        viewModelScope.launch {
            repository.deleteCard(card)
        }
    }

    fun invalidateSession() {
        authManager.invalidateSession()
        clearRevealed()
    }

    /** On dismiss we delete from DB and show Snackbar; Undo re-inserts the card. */
    var pendingDeleteCard: Card? = null
        private set

    fun deleteCardForUndo(card: Card) {
        pendingDeleteCard = card
        deleteCard(card)
    }

    fun undoDelete() {
        val card = pendingDeleteCard ?: return
        pendingDeleteCard = null
        viewModelScope.launch {
            repository.insertCard(card.copy(id = 0))
        }
    }

    /** Pending reveal after re-auth: cardId and field to reveal once user authenticates. */
    var pendingRevealCardId: Long? = null
        private set
    var pendingRevealField: RevealedField = RevealedField.None
        private set

    fun setPendingReveal(cardId: Long, field: RevealedField) {
        pendingRevealCardId = cardId
        pendingRevealField = field
    }

    fun clearPendingReveal() {
        pendingRevealCardId = null
        pendingRevealField = RevealedField.None
    }
}
