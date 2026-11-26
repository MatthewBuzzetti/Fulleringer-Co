package com.example.kotlinkeep.feature.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.kotlinkeep.feature.authentication.LocalUserProvider
import com.example.kotlinkeep.feature.authentication.LoginScreen
import com.example.kotlinkeep.feature.authentication.SignUpScreen
import com.example.kotlinkeep.feature.authentication.UserProvider

private enum class AuthStage { LOGIN, SIGN_UP, LOGGED_IN }

/**
 * Entry point of the UI: checks Firebase Auth state, starts on the login screen if signed out,
 * and shows the full app navigation once logged in or signed up.
 */
@Composable
fun AppRoot() {
    val userProvider = remember { UserProvider() }
    var stage by rememberSaveable { mutableStateOf(AuthStage.LOGIN) }
    var currentUsername by rememberSaveable { mutableStateOf("") }

    // Check if user is already signed in with Firebase Auth on launch
    LaunchedEffect(Unit) {
        val currentUser = userProvider.authRepository.currentUser
        if (currentUser != null) {
            currentUsername = currentUser.email?.substringBefore("@") ?: currentUser.uid
            stage = AuthStage.LOGGED_IN
        }
    }

    CompositionLocalProvider(LocalUserProvider provides userProvider) {
        when (stage) {
            AuthStage.LOGIN -> LoginScreen(
                onLoginSuccess = { username, _ ->
                    currentUsername = username.trim()
                    stage = AuthStage.LOGGED_IN
                },
                onCreateAccount = { stage = AuthStage.SIGN_UP }
            )
            AuthStage.SIGN_UP -> SignUpScreen(
                onSignUpSuccess = { username, _ ->
                    currentUsername = username.trim()
                    stage = AuthStage.LOGGED_IN
                },
                onBackToLogin = { stage = AuthStage.LOGIN }
            )
            AuthStage.LOGGED_IN -> MainNavigation(
                username = currentUsername,
                onSignOut = {
                    userProvider.signOut()
                    currentUsername = ""
                    stage = AuthStage.LOGIN
                }
            )
        }
    }
}
