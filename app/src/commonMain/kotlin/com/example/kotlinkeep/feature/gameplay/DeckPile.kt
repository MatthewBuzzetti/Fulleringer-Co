package com.example.kotlinkeep.feature.gameplay

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/**
 * The face-down deck with tilted rounded card with emoji (its just a placeholder for artwork).
 *
 * @param imageRes optional drawable shown instead of the emoji
 * @param modifier applied before the tilt (so a position read from it is the untilted one)
 */
@Composable
internal fun DeckPile(modifier: Modifier = Modifier, imageRes: DrawableResource? = null) {
    Box(
        modifier = modifier
            .width(150.dp)
            .height(100.dp)
            .rotate(-8f)
            .shadow(10.dp, RoundedCornerShape(12.dp))
            .background(CardBackBrush, RoundedCornerShape(12.dp))
            .border(3.dp, CardBackBorder, RoundedCornerShape(12.dp))
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        if (imageRes != null) {
            Image(painterResource(imageRes), null, contentScale = ContentScale.Fit)
        } else {
            Text("🔥", fontSize = 44.sp)
        }
    }
}

// the back of every card: the same look as the deck pile
private val CardBackBrush = Brush.linearGradient(listOf(Color(0xFF4F7C74), Color(0xFF2E4E4A)))
private val CardBackBorder = Color(0xFFCFE3E0)

/** A face-down card, drawn while a card flies from the deck to the dungeon row. */
@Composable
internal fun CardBack(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(CardBackBrush, RoundedCornerShape(10.dp))
            .border(2.dp, CardBackBorder, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text("🔥", fontSize = 32.sp)
    }
}
