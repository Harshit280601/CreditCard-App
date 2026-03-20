package com.example.creditcardmanager.util

/**
 * BIN-based detection; no API. Visa 4; Mastercard 51–55 or 2221–2720; RuPay 60/65/...
 */
object CardNetworkDetector {

    fun detect(cardNumber: String): CardNetwork {
        val digits = cardNumber.replace(" ", "").filter { it.isDigit() }
        if (digits.length < 2) return CardNetwork.Unknown

        return when {
            digits.startsWith("4") && digits.length in 13..19 -> CardNetwork.Visa
            digits.startsWith("5") && digits[1] in '1'..'5' && digits.length == 16 -> CardNetwork.Mastercard
            digits.length >= 4 && digits.take(4).toIntOrNull()?.let { it in 2221..2720 } == true && digits.length == 16 -> CardNetwork.Mastercard
            digits.startsWith("60") && digits.length == 16 -> CardNetwork.RuPay
            digits.startsWith("65") && digits.length == 16 -> CardNetwork.RuPay
            digits[0] in "3568" && digits.length == 16 -> CardNetwork.RuPay
            else -> CardNetwork.Unknown
        }
    }
}

enum class CardNetwork {
    Visa,
    Mastercard,
    RuPay,
    Unknown
}
