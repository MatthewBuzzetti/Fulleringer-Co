package com.example.kotlinkeep.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

/**
 * A layout container that locks the UI into a mobile portrait screen box (9:16 aspect ratio,
 * max 450dp width) centered on a dark letterboxed background.
 *
 * Ensures the game maintains its mobile portrait aesthetic when hosted on Itch.io in a browser window.
 */
@Composable
fun WebPortraitContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = 450.dp)
                .aspectRatio(9f / 16f, matchHeightConstraintsFirst = true)
                .padding(vertical = 8.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, EnchantedGold.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                .background(DarkSurface)
        ) {
            content()
        }
    }
}
