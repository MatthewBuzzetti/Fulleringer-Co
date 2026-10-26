package com.example.assignment2_login_screen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Logic will change once we start to move all our pages into one project.
 * Right now it's just an if/else.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppLayout()
                }
            }
        }
    }
}

/**
 * A screen that shows the user's username on successful sign in.
 *
 * @param username the user's username
 * @param displayName the exact string the user entered. (For assignment requirements)
 * @param imageUrl the URL of the user's profile image; nothing is shown if blank.
 * @param onLogout a callback lambda triggered when the user clicks the logout button
 * and sends the user back to the login screen.
 */
@Composable
fun HomeScreen(
    username: String,
    displayName: String,
    imageUrl: String,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (imageUrl.isNotBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = "Profile picture of $displayName",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .size(120.dp)
                    .clip(CircleShape)
            )
        }

        Text(
            text = "Welcome, $displayName!",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Username: $username",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
        )

        Button(onClick = onLogout) {
            Text("Log Out")
        }
    }
}

/**
 * Sources:
 *
 * Objects used for mock database: https://kotlinlang.org/docs/object-declarations.html#object-declarations-overview
 * isBlank used when checking user input: https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.text/is-blank.html
 * TextField used for user input: https://kotlinlang.org/api/compose-multiplatform/material3/androidx.compose.material3/-text-field.html
 *
 * I used Gemini to help with the error messaging for invalid password and/or username and styling of the pages.
 */