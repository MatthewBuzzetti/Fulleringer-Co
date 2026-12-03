package com.example.kotlinkeep.feature.gameplay

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kotlinkeep.core.ui.GlowOrange
import com.example.kotlinkeep.core.ui.Gold
import com.example.kotlinkeep.core.ui.HeartRed
import com.example.kotlinkeep.core.ui.WoodDark
import com.example.kotlinkeep.core.ui.WoodLight

/**
 * The hero card: orange glow behind it, a name input at the top, the hero img in the
 * middle and an HP at the bottom.
 *
 * @param heroName current text of the name field (state is hoisted to the caller)
 * @param onHeroNameChange called whenever the user edits the name
 * @param highlight outline colour while a card hovers over the hero; null leaves the normal border
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HeroCard(
    hp: Int,
    maxHp: Int,
    heroName: String,
    onHeroNameChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    highlight: Color? = null // AI: outline colour while a monster hovers over the hero
) {
    // every health change floats a "-4" / "+3" off the card and flashes it red / green
    val feedback = rememberHpFeedback(hp)
    // the number counts up or down to the new health instead of jumping
    val shownHp by animateIntAsState(hp, tween(HP_COUNT_MILLIS), label = "hp")

    Box(
        modifier = modifier
            .aspectRatio(0.72f)
            // this is for the Orange glow behind the card (needed to look up how to do it, not Ai)
            .drawBehind {
                drawRoundRect(
                    brush = Brush.radialGradient(
                        listOf(GlowOrange.copy(alpha = 0.55f), Color.Transparent)
                    ),
                    topLeft = Offset(-24.dp.toPx(), -24.dp.toPx()),
                    size = Size(
                        size.width + 48.dp.toPx(),
                        size.height + 48.dp.toPx()
                    )
                )
            }
            .background(
                Brush.verticalGradient(listOf(Color(0xFFFF8A3D), Color(0xFF7A2E1E))),
                RoundedCornerShape(12.dp)
            )
            .border(
                if (highlight != null) 5.dp else 3.dp,
                highlight ?: Color(0xFFFFE08A),
                RoundedCornerShape(12.dp)
            )
            .drawWithContent {
                drawContent()
                drawRoundRect(
                    color = feedback.flashColor.copy(alpha = feedback.flash.value),
                    cornerRadius = CornerRadius(12.dp.toPx())
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // player name is here (component on slides say we need input field)
        TextField(
            value = heroName,
            onValueChange = onHeroNameChange,
            label = { Text("Player Name") },
            singleLine = true,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(6.dp)
        )
        Text(
            "🧙‍♂️",
            fontSize = 56.sp,
            modifier = Modifier.padding(
                top = 35.dp,
                bottom = 18.dp
            )
        )

        // HP plaque
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 4.dp)
                .width(88.dp)
                .height(28.dp)
                .background(
                    Brush.verticalGradient(listOf(WoodLight, WoodDark)),
                    RoundedCornerShape(6.dp)
                )
                .border(2.dp, Gold, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "$shownHp/$maxHp",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(Modifier.width(4.dp))
                Text("❤", color = HeartRed, fontSize = 14.sp)
            }
        }

        // "-4" / "+3" rising from the HP plaque
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 30.dp)
        ) {
            feedback.popups.forEach { popup ->
                key(popup.id) {
                    FloatingHpNumber(popup = popup, onFinished = { feedback.remove(popup) })
                }
            }
        }
    }
}

// how long the HP number takes to count to a new value
private const val HP_COUNT_MILLIS = 450
