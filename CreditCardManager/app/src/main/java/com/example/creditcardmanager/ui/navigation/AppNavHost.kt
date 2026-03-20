package com.example.creditcardmanager.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.creditcardmanager.AppHolder
import com.example.creditcardmanager.auth.AuthManager
import com.example.creditcardmanager.auth.AuthScreen
import com.example.creditcardmanager.auth.CreatePinScreen
import com.example.creditcardmanager.ui.screens.AddEditCardScreen
import com.example.creditcardmanager.ui.screens.CardListScreen
import com.example.creditcardmanager.ui.screens.SplashScreen

/**
 * Single Activity: one NavHost, all screens are composables.
 * Routes: splash -> create_pin (first launch) or auth (PIN set); after auth -> card_list.
 * Navigating to a route pushes that screen; popBackStack goes back.
 */
@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val authManager = remember { AppHolder.authManager }

    NavHost(
        navController = navController,
        startDestination = NavRoutes.Splash
    ) {
        composable(NavRoutes.Splash) {
            SplashScreen(
                onSplashDone = {
                    if (!authManager.isPinSet()) {
                        navController.navigate(NavRoutes.CreatePin) {
                            popUpTo(NavRoutes.Splash) { inclusive = true }
                        }
                    } else {
                        navController.navigate(NavRoutes.Auth) {
                            popUpTo(NavRoutes.Splash) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(NavRoutes.CreatePin) {
            CreatePinScreen(
                authManager = authManager,
                onPinCreated = {
                    navController.navigate(NavRoutes.CardList) {
                        popUpTo(NavRoutes.CreatePin) { inclusive = true }
                    }
                }
            )
        }

        composable(NavRoutes.Auth) {
            AuthScreen(
                authManager = authManager,
                onAuthSuccess = {
                    navController.navigate(NavRoutes.CardList) {
                        popUpTo(NavRoutes.Auth) { inclusive = true }
                    }
                }
            )
        }

        composable(NavRoutes.CardList) {
            CardListScreen(
                authManager = authManager,
                onAddCard = { navController.navigate(NavRoutes.AddEditCard) }
            )
        }

        composable(NavRoutes.AddEditCard) {
            AddEditCardScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
