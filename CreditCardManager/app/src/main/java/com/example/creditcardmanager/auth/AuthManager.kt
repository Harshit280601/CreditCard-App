package com.example.creditcardmanager.auth

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.MessageDigest

/**
 * Stores hashed PIN in EncryptedSharedPreferences. Session valid for 30s after auth;
 * then we require re-auth for revealing card details.
 */
class AuthManager(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "auth_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private val pinHashKey = "pin_hash"
    private val pinSetKey = "pin_set"
    private val fingerprintEnabledKey = "fingerprint_enabled"

    /** Session expiry time (millis). When past, session is invalid. */
    @Volatile
    var sessionExpiresAt: Long = 0
        private set

    fun isPinSet(): Boolean = prefs.getBoolean(pinSetKey, false)

    fun isFingerprintEnabled(): Boolean = prefs.getBoolean(fingerprintEnabledKey, false)

    fun setFingerprintEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(fingerprintEnabledKey, enabled).apply()
    }

    /** Set PIN on first launch. Stores only hash; never store plain PIN. */
    fun setPin(pin: String) {
        prefs.edit()
            .putString(pinHashKey, hashPin(pin))
            .putBoolean(pinSetKey, true)
            .apply()
    }

    fun checkPin(pin: String): Boolean {
        val stored = prefs.getString(pinHashKey, null) ?: return false
        return stored == hashPin(pin)
    }

    /** Call after successful PIN or fingerprint. Session expiry = now + 30s. */
    fun startSession() {
        sessionExpiresAt = System.currentTimeMillis() + SESSION_DURATION_MS
    }

    fun isSessionValid(): Boolean = System.currentTimeMillis() < sessionExpiresAt

    fun invalidateSession() {
        sessionExpiresAt = 0
    }

    private fun hashPin(pin: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    companion object {
        private const val SESSION_DURATION_MS = 30_000L
    }
}
