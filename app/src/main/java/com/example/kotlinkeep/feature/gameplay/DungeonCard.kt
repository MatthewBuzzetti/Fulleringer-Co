package com.example.kotlinkeep.feature.gameplay

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.emptyactivity.feature.gameplay.models.cards.Card
import com.example.emptyactivity.feature.gameplay.models.cards.Potion
import com.example.kotlinkeep.core.ui.NameplateDark

private const val SPENT_ALPHA = 0.4f

/**
 * Draws one card: its frame colour, gradient and artwork come from the card's class (see
 * [style]), with the value top-right and the name along the bottom.
 * Used for room cards, cards sitting in slots, and the floating drag copy
 */
@Composable
internal fun DungeonCard(card: Card, modifier: Modifier = Modifier) {
    val style = card.style()
    // a drunk potion waiting in a hand for the room to clear is drawn faded
    val isSpent = card is Potion && card.isSpent

    Box(
        modifier = modifier
            .alpha(if (isSpent) SPENT_ALPHA else 1f)
            .aspectRatio(0.72f)
            .background(style.background, RoundedCornerShape(10.dp))
            .border(BorderStroke(3.dp, style.frame), RoundedCornerShape(10.dp))
    ) {
        // Art
        Box(
            Modifier
                .fillMaxSize()
                .padding(bottom = 26.dp),
            contentAlignment = Alignment.Center
        ) {
            if (style.imageRes != null) {
                Image(painterResource(style.imageRes), card.name, contentScale = ContentScale.Fit)
            } else {
                Text(style.emoji, fontSize = 40.sp)
            }
        }

        // Value banner (top-right)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 4.dp)
                .size(width = 26.dp, height = 30.dp)
                .background(
                    NameplateDark.copy(alpha = 0.9f),
                    RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "${card.value}",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        // Name plate (bottom)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(26.dp)
                .background(
                    NameplateDark,
                    RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                card.name,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
