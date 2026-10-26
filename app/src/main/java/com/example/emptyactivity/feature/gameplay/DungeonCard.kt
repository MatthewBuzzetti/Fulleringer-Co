package com.example.emptyactivity.feature.gameplay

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.emptyactivity.core.model.CardKind
import com.example.emptyactivity.core.model.DungeonCardUi
import com.example.emptyactivity.core.ui.Gold
import com.example.emptyactivity.core.ui.NameplateDark
import com.example.emptyactivity.core.ui.TealFrame

/**
 * Draws one card: its frame colour and gradient depend on DungeonCardUi.kind, with the artwork
 * (image or emoji) in the middle, a value top-right and a name along the bottom.
 * Used for board cards, cards sitting in slots, and the floating drag copy
 */
@Composable
internal fun DungeonCard(card: DungeonCardUi, modifier: Modifier = Modifier) {
    val frameColor = when (card.kind) {
        CardKind.MONSTER -> Color(0xFF4A5566)
        CardKind.SHIELD -> TealFrame
        CardKind.POTION -> Color(0xFF66D96B)
        CardKind.GOLD -> Gold
    }

    // AI was used in determining color
    val bg = when (card.kind) {
        CardKind.MONSTER -> Brush.verticalGradient(
            listOf(Color(0xFFFF9A5A), Color(0xFFD64F86), Color(0xFF6A2F86)),
        )
        CardKind.SHIELD -> Brush.verticalGradient(
            listOf(Color(0xFF35B7DA), Color(0xFF1B7FA0)),
        )
        CardKind.POTION -> Brush.verticalGradient(
            listOf(Color(0xFFB07CFF), Color(0xFF7B3FD1), Color(0xFF3E1F7A)),
        )
        CardKind.GOLD -> Brush.verticalGradient(
            listOf(Color(0xFFFFE27A), Color(0xFFE0A62B), Color(0xFF8A5A12)),
        )
    }

    Box(
        modifier = modifier
            .aspectRatio(0.72f)
            .background(bg, RoundedCornerShape(10.dp))
            .border(BorderStroke(3.dp, frameColor), RoundedCornerShape(10.dp)),
    ) {
        // Art
        Box(
            Modifier
                .fillMaxSize()
                .padding(bottom = 26.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (card.imageRes != null) {
                Image(painterResource(card.imageRes), card.name, contentScale = ContentScale.Fit)
            } else {
                Text(card.emoji, fontSize = 40.sp)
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
                    RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "${card.value}",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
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
                    RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                card.name,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                maxLines = 1,
            )
        }
    }
}
