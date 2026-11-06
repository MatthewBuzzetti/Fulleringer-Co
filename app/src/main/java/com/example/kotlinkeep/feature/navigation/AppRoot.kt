package com.example.kotlinkeep.feature.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
 * Entry point of the UI: starts on the login screen, lets the user create an account,
 * and shows the full app navigation once they are logged in or signed up.
 */
@Composable
fun AppRoot() {
    val userProvider = remember { UserProvider() }
    var stage by rememberSaveable { mutableStateOf(AuthStage.LOGIN) }
    var currentUsername by rememberSaveable { mutableStateOf("") }

    CompositionLocalProvider(LocalUserProvider provides userProvider) {
        when (stage) {
            AuthStage.LOGIN -> LoginScreen(
                onLoginSuccess = { username, _, _ ->
                    currentUsername = username.trim()
                    stage = AuthStage.LOGGED_IN
                },
                onCreateAccount = { stage = AuthStage.SIGN_UP }
            )
            AuthStage.SIGN_UP -> SignUpScreen(
                onSignUpSuccess = { username, _, _ ->
                    currentUsername = username.trim()
                    stage = AuthStage.LOGGED_IN
                },
                onBackToLogin = { stage = AuthStage.LOGIN }
            )
            AuthStage.LOGGED_IN -> MainNavigation(
                username = currentUsername,
                onSignOut = {
                    currentUsername = ""
                    stage = AuthStage.LOGIN
                }
            )
        }
    }
}
