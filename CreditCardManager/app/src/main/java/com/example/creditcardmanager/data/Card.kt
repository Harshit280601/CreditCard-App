package com.example.creditcardmanager.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Model for one card. Sensitive fields (number, cvv, expiry) are stored encrypted in Room;
 * we encrypt before insert and decrypt after read in the app layer.
 */
@Entity(tableName = "cards")
data class Card(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    /** Stored encrypted; decrypt in repository before showing in UI. */
    val number: String,
    /** Stored encrypted. */
    val expiry: String,
    /** Stored encrypted. */
    val cvv: String,
    val holderName: String,
    val bankName: String? = null,
    /** Visa, Mastercard, RuPay, etc. — used for card background styling. */
    val network: String? = null,
    /** Optional label e.g. "Personal", "Travel". */
    val nickname: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
