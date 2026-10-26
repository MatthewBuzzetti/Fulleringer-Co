package com.example.emptyactivity.feature.authentication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

/**
 * A basic login screen for user authentication.
 *
 * @param onLoginSuccess A callback lambda triggered after successful
 * authentication. Returns the entered username, display name, and relic ownership list.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginSuccess: (enteredUsername: String, displayName: String, relicOwnership: List<Boolean>) -> Unit,
    onCreateAccount: () -> Unit = {},
) {
    val userProvider = LocalUserProvider.current
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    var usernameHasError by rememberSaveable { mutableStateOf(false) }
    var passwordHasError by rememberSaveable { mutableStateOf(false) }
    var loginErrorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Welcome Back",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 32.dp),
        )

        Text(
            text = "App uses a mock database of users",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(bottom = 32.dp),
        )

        Text(
            text = "Try Username: alice and Password: password123",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(bottom = 32.dp),
        )

        OutlinedTextField(
            value = username,
            onValueChange = {
                username = it
                usernameHasError = false
            },
            label = { Text("Username") },
            singleLine = true,
            isError = usernameHasError,
            supportingText = {
                if (usernameHasError) Text("Username cannot be blank")
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
        )

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                passwordHasError = false
            },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            isError = passwordHasError,
            supportingText = {
                if (passwordHasError) Text("Password cannot be blank")
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
        )

        if (loginErrorMessage != null) {
            Text(
                text = loginErrorMessage!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 16.dp),
            )
        }

        Button(
            onClick = {
                usernameHasError = username.isBlank()
                passwordHasError = password.isBlank()

                if (!usernameHasError && !passwordHasError) {
                    val authenticatedUser = userProvider.authenticate(username, password)
                    if (authenticatedUser != null) {
                        loginErrorMessage = null
                        // Pass exact typed username alongside the display name
                        onLoginSuccess(username, authenticatedUser.displayName, authenticatedUser.relicOwnership)
                    } else {
                        loginErrorMessage = "Invalid username or password"
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
        ) {
            Text(
                text = "Login",
                style = MaterialTheme.typography.titleMedium,
            )
        }

        TextButton(onClick = onCreateAccount) {
            Text("Don't have an account? Create one")
        }
    }
}
