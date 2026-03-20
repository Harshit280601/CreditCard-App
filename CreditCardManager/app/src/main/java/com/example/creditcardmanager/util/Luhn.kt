package com.example.creditcardmanager.util

/**
 * Luhn checksum for basic card number validity (no API).
 */
object Luhn {

    fun isValid(cardNumber: String): Boolean {
        val digits = cardNumber.replace(" ", "").filter { it.isDigit() }
        if (digits.length !in 13..19) return false
        var sum = 0
        var alternate = false
        for (i in digits.indices.reversed()) {
            var n = Character.getNumericValue(digits[i])
            if (alternate) {
                n *= 2
                if (n > 9) n -= 9
            }
            sum += n
            alternate = !alternate
        }
        return sum % 10 == 0
    }
}
