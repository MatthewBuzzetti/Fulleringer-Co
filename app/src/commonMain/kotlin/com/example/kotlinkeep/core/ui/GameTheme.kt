package com.example.kotlinkeep.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import com.example.kotlinkeep.generated.resources.Res
import com.example.kotlinkeep.generated.resources.brick_wall
import org.jetbrains.compose.resources.painterResource

private val GameColorScheme = darkColorScheme(
    primary = EnchantedGold,
    onPrimary = DarkBackground,
    background = DarkBackground,
    onBackground = TextWhite,
    surface = DarkSurface,
    onSurface = TextWhite,
    error = HeartRed,
    onError = TextWhite
)

/**
 * Applies the shared dark dungeon colour scheme to the whole app.
 *
 * @param content Screen content drawn inside the theme.
 */
@Composable
fun GameTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = GameColorScheme, content = content)
}

/**
 * Brick wall backdrop shared by every screen.
 *
 * Screens draw their own dark surfaces on top with a little transparency so the wall shows
 * through, which keeps the game screens feeling like they are inside the dungeon.
 *
 * @param modifier Modifier applied to the backdrop container.
 * @param content Screen content drawn on top of the wall.
 */
@Composable
fun AppBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(Res.drawable.brick_wall),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground.copy(alpha = 0.25f))
        )
        content()
    }
}
