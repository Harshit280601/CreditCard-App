package com.example.creditcardmanager

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ProcessLifecycleOwner
import com.example.creditcardmanager.ui.navigation.AppNavHost
import com.example.creditcardmanager.ui.theme.CreditCardManagerTheme

/**
 * Single Activity: all UI is Compose. NavHost decides which screen is shown (splash, list, add card, etc.).
 * AppCompatActivity for BiometricPrompt (requires FragmentActivity).
 * When app comes back to foreground, we check session expiry and invalidate if needed.
 */
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppHolder.init(applicationContext)
        val authManager = AppHolder.authManager
        ProcessLifecycleOwner.get().lifecycle.addObserver(LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    if (System.currentTimeMillis() > authManager.sessionExpiresAt) {
                        authManager.invalidateSession()
                    }
                }
                Lifecycle.Event.ON_STOP -> {
                    (getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager)?.setPrimaryClip(ClipData.newPlainText("", ""))
                }
                else -> {}
            }
        })
        // Dark scrim → light (white) status bar / nav bar icons; fixes icons invisible on black with edge-to-edge.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            CreditCardManagerTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    AppNavHost()
                }
            }
        }
    }
}