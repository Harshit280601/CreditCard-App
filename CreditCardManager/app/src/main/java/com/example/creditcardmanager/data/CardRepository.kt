package com.example.creditcardmanager.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Single place for card CRUD. Encrypts before insert, decrypts after getAll.
 */
class CardRepository(context: Context) {
    private val db = CardDatabase.getInstance(context)
    private val dao = db.cardDao()
    private val encryption = EncryptionHelper(context)

    fun getAllCards(): Flow<List<Card>> = dao.getAll().map { list ->
        list.map { card ->
            card.copy(
                number = encryption.decrypt(card.number),
                cvv = encryption.decrypt(card.cvv),
                expiry = encryption.decrypt(card.expiry)
            )
        }
    }

    suspend fun insertCard(card: Card) {
        val encrypted = card.copy(
            number = encryption.encrypt(card.number),
            cvv = encryption.encrypt(card.cvv),
            expiry = encryption.encrypt(card.expiry)
        )
        dao.insert(encrypted)
    }

    suspend fun updateCard(card: Card) {
        val encrypted = card.copy(
            number = encryption.encrypt(card.number),
            cvv = encryption.encrypt(card.cvv),
            expiry = encryption.encrypt(card.expiry)
        )
        dao.update(encrypted)
    }

    suspend fun deleteCard(card: Card) {
        dao.delete(card)
    }

    suspend fun getCardById(id: Long): Card? {
        val card = dao.getById(id) ?: return null
        return card.copy(
            number = encryption.decrypt(card.number),
            cvv = encryption.decrypt(card.cvv),
            expiry = encryption.decrypt(card.expiry)
        )
    }
}
