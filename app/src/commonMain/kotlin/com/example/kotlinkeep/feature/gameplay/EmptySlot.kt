package com.example.kotlinkeep.feature.gameplay

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.emptyactivity.feature.gameplay.models.cards.Card
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/**
 * function that represnts a side slot for our main hero. shows a faded placeholder emoji when empty and the placed card when occupied.
 *
 * @param emoji placeholder shown while the slot is empty
 * @param content the card sitting in this slot, or null if empty
 * @param highlight outline colour while a card hovers over the slot; null leaves the normal border
 * @param imageRes optional drawable used instead of the emoji
 */
@Composable
internal fun EmptySlot(
    emoji: String,
    modifier: Modifier = Modifier,
    content: Card? = null, // AI: card currently sitting in this slot, if any
    highlight: Color? = null, // AI: outline colour while a card hovers over the slot
    imageRes: DrawableResource? = null
) {
    Box(
        modifier = modifier
            .aspectRatio(0.72f)
            .background(Color(0xFF0E0E10), RoundedCornerShape(14.dp))
            .border(
                if (highlight != null) 4.dp else 2.dp,
                highlight ?: Color(0xFF2A2A2E),
                RoundedCornerShape(14.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (content != null) {
            DungeonCard(content, Modifier.fillMaxSize())
        } else if (imageRes != null) {
            Image(painterResource(imageRes), null, modifier = Modifier.alpha(0.5f))
        } else {
            Text(emoji, fontSize = 40.sp, modifier = Modifier.alpha(0.35f))
        }
    }
}
