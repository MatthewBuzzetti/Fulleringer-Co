package com.example.kotlinkeep

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import com.example.kotlinkeep.core.ui.AppBackground
import com.example.kotlinkeep.core.ui.GameTheme
import com.example.kotlinkeep.feature.navigation.AppRoot
import kotlinx.coroutines.delay

private const val SPLASH_DURATION_MS = 1400L

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GameTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Transparent
                ) {
                    AppBackground {
                        var showSplash by rememberSaveable { mutableStateOf(true) }
                        LaunchedEffect(Unit) {
                            if (showSplash) {
                                delay(SPLASH_DURATION_MS)
                                showSplash = false
                            }
                        }
                        if (showSplash) {
                            SplashScreen()
                        } else {
                            AppRoot()
                        }
                    }
                }
            }
        }
    }
}

/** Launch screen showing the game artwork while the app starts up. */
@Composable
private fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.splash_background)),
        contentAlignment = Alignment.Center
    ) {
        // Blurred copy fills the screen so the artwork's edges blend into the backdrop.
        Image(
            painter = painterResource(R.drawable.splash_backdrop),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Image(
            painter = painterResource(R.drawable.splash_art),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}
