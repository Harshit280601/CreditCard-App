package com.example.creditcardmanager

import android.content.Context
import com.example.creditcardmanager.auth.AuthManager
import com.example.creditcardmanager.data.CardRepository

/**
 * Holds app-wide AuthManager and CardRepository. Initialized from MainActivity
 * so we don't rely on a custom Application class (avoids ClassNotFoundException on some devices).
 */
object AppHolder {
    private var _appContext: Context? = null

    val appContext: Context
        get() = _appContext
            ?: throw IllegalStateException("AppHolder not initialized. Call AppHolder.init(context) in MainActivity.onCreate.")

    fun init(context: Context) {
        if (_appContext == null) {
            _appContext = context.applicationContext
        }
    }

    val authManager: AuthManager by lazy { AuthManager(appContext) }
    val cardRepository: CardRepository by lazy { CardRepository(appContext) }
}
