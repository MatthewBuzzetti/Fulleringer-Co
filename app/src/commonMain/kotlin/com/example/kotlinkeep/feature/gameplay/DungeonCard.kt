package com.example.kotlinkeep.feature.gameplay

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.emptyactivity.feature.gameplay.models.cards.Card
import com.example.emptyactivity.feature.gameplay.models.cards.Potion
import com.example.kotlinkeep.core.ui.NameplateDark
import com.example.kotlinkeep.core.ui.TextMuted
import org.jetbrains.compose.resources.painterResource

private const val SPENT_ALPHA = 0.45f
private val CardShape = RoundedCornerShape(10.dp)
private val NAMEPLATE_HEIGHT = 24.dp

/**
 * Draws one card: a dark body with a frame, glow and value badge in the colour of the card's
 * type (see [style]), the artwork in the middle and the name along the bottom.
 * Used for room cards, cards sitting in slots, and the floating drag copy.
 */
@Composable
internal fun DungeonCard(card: Card, modifier: Modifier = Modifier) {
    val style = card.style()
    // a drunk potion waiting in a hand for the room to clear is drawn as an empty bottle
    val isSpent = card is Potion && card.isSpent

    Box(
        modifier = modifier
            .aspectRatio(0.72f)
            .background(style.background, CardShape)
            .border(2.dp, style.accent, CardShape)
            // thin inner line, so the frame reads as a double border
            .padding(3.dp)
            .border(1.dp, style.accent.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
    ) {
        CardArt(
            style = style,
            name = card.name,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = NAMEPLATE_HEIGHT)
                .alpha(if (isSpent) SPENT_ALPHA else 1f)
        )

        if (isSpent) {
            EmptyTag(Modifier.align(Alignment.Center))
        } else {
            // what the number does, top-left
            Text(
                style.valueIcon,
                fontSize = 11.sp,
                color = style.accent,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 4.dp, top = 2.dp)
            )
            ValueBadge(
                value = card.value,
                color = style.accent,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 2.dp, end = 2.dp)
            )
        }

        Nameplate(
            name = card.name,
            accent = style.accent,
            dimmed = isSpent,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

/** The artwork, with a soft glow of the card's colour behind it. */
@Composable
private fun CardArt(style: CardStyle, name: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.drawBehind {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(style.accent.copy(alpha = 0.35f), Color.Transparent),
                    center = center,
                    radius = size.minDimension * 0.6f
                ),
                radius = size.minDimension * 0.6f
            )
        },
        contentAlignment = Alignment.Center
    ) {
        if (style.imageRes != null) {
            Image(painterResource(style.imageRes), name, contentScale = ContentScale.Fit)
        } else {
            Text(style.emoji, fontSize = 36.sp)
        }
    }
}

/** The card's value in a small round badge of the card's colour. */
@Composable
private fun ValueBadge(value: Int, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(24.dp)
            .background(color, CircleShape)
            .border(1.5.dp, NameplateDark, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text("$value", color = NameplateDark, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
    }
}

/** "EMPTY" label laid over a drunk potion. */
@Composable
private fun EmptyTag(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(NameplateDark.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
            .border(1.dp, TextMuted, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text("EMPTY", color = TextMuted, fontWeight = FontWeight.Bold, fontSize = 10.sp)
    }
}

/** Name along the bottom of the card, with a thin line of the card's colour above it. */
@Composable
private fun Nameplate(name: String, accent: Color, dimmed: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(NAMEPLATE_HEIGHT)
            .background(NameplateDark, RoundedCornerShape(bottomStart = 7.dp, bottomEnd = 7.dp))
            .drawBehind {
                drawLine(
                    color = accent.copy(alpha = 0.6f),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx()
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            name,
            color = if (dimmed) TextMuted else Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
