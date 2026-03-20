package com.example.creditcardmanager.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.creditcardmanager.AppHolder
import com.example.creditcardmanager.data.Card
import com.example.creditcardmanager.data.CardRepository
import com.example.creditcardmanager.util.CardNetworkDetector
import com.example.creditcardmanager.util.Luhn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Form state and save. Network is detected from first digits. Never pass plain number/cvv/expiry to Room; encrypt in repository.
 */
class AddEditCardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CardRepository = AppHolder.cardRepository

    private val _saveSuccess = MutableStateFlow(false)
    val saveSuccess = _saveSuccess.asStateFlow()

    fun saveCard(
        number: String,
        expiry: String,
        cvv: String,
        holderName: String,
        bankName: String?,
        nickname: String?
    ): String? {
        val digits = number.replace(" ", "").filter { it.isDigit() }
        // Standard card numbers are 13–19 digits (Visa, Mastercard, Amex, RuPay, etc.).
        if (digits.length !in 13..19) return "Invalid card number length (must be 13–19 digits)"
        if (!Luhn.isValid(number)) return "Invalid card number"
        val exp = expiry.replace("/", "").trim()
        if (exp.length != 4) return "Expiry must be MM/YY"
        if (cvv.length !in 3..4) return "Invalid CVV (must be 3 or 4 digits)"
        if (holderName.isBlank()) return "Enter holder name"
        val network = CardNetworkDetector.detect(number).name.lowercase()
        val card = Card(
            number = digits,
            expiry = expiry.trim(),
            cvv = cvv,
            holderName = holderName.trim(),
            bankName = bankName?.takeIf { it.isNotBlank() },
            network = network.takeIf { it != "unknown" },
            nickname = nickname?.takeIf { it.isNotBlank() }
        )
        viewModelScope.launch {
            repository.insertCard(card)
            _saveSuccess.value = true
        }
        return null
    }
}
