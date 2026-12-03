package com.example.kotlinkeep.feature.authentication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.kotlinkeep.BuildConfig
import kotlinx.coroutines.launch

/**
 * Login screen powered by Firebase Authentication & Google Sign-In.
 *
 * @param onLoginSuccess Lambda triggered after successful authentication.
 * Returns the logged-in email/username and display name.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginSuccess: (enteredEmail: String, displayName: String) -> Unit,
    onCreateAccount: () -> Unit = {}
) {
    val userProvider = LocalUserProvider.current
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    var emailHasError by rememberSaveable { mutableStateOf(false) }
    var passwordHasError by rememberSaveable { mutableStateOf(false) }
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var loginErrorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome Back",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Text(
            text = "Sign in with your Firebase account",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                emailHasError = false
                loginErrorMessage = null
            },
            label = { Text("Email Address") },
            singleLine = true,
            isError = emailHasError,
            supportingText = {
                if (emailHasError) Text("Please enter a valid email address")
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                passwordHasError = false
                loginErrorMessage = null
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
                .padding(bottom = 16.dp)
        )

        if (loginErrorMessage != null) {
            Text(
                text = loginErrorMessage!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        Button(
            onClick = {
                emailHasError = email.isBlank()
                passwordHasError = password.isBlank()

                if (!emailHasError && !passwordHasError) {
                    isLoading = true
                    scope.launch {
                        val result = userProvider.authenticate(email.trim(), password)
                        isLoading = false
                        result.onSuccess { user ->
                            loginErrorMessage = null
                            onLoginSuccess(user.username, user.displayName)
                        }.onFailure { exception ->
                            loginErrorMessage = exception.localizedMessage ?: "Invalid email or password"
                        }
                    }
                }
            },
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.height(24.dp)
                )
            } else {
                Text(
                    text = "Login",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                isLoading = true
                scope.launch {
                    val result = userProvider.signInWithGoogle(context)
                    isLoading = false
                    result.onSuccess { user ->
                        loginErrorMessage = null
                        onLoginSuccess(user.username, user.displayName)
                    }.onFailure { exception ->
                        loginErrorMessage = exception.localizedMessage ?: "Google Sign-In canceled or failed"
                    }
                }
            },
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(
                text = "Sign in with Google",
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (BuildConfig.DEBUG) {
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    onLoginSuccess("admin", "Admin (Offline)")
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = "Offline Admin Login (Dev Only)",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = onCreateAccount) {
            Text("Don't have an account? Create one")
        }
    }
}
