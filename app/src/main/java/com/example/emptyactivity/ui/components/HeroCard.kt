package com.example.emptyactivity.ui.components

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.emptyactivity.ui.theme.Gold
import com.example.emptyactivity.ui.theme.GlowOrange
import com.example.emptyactivity.ui.theme.HeartRed
import com.example.emptyactivity.ui.theme.WoodDark
import com.example.emptyactivity.ui.theme.WoodLight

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
    highlight: Color? = null,         // AI: outline colour while a monster hovers over the hero
) {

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
            ),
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
                    "$hp/$maxHp",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(Modifier.width(4.dp))
                Text("❤", color = HeartRed, fontSize = 14.sp)
            }
        }

    }
}
