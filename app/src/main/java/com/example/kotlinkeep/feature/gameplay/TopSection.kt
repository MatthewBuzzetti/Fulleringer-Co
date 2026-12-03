package com.example.kotlinkeep.feature.gameplay

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.emptyactivity.feature.gameplay.models.GameManager
import com.example.kotlinkeep.core.ui.GameTextPanel
import com.example.kotlinkeep.core.ui.HeartRed

/**
 * Top area of the screen: the deck pile with its card count, the exit run button, and the mulligan button.
 *
 * @param deckCount cards left in the deck, shown under the pile
 * @param canMulligan whether the mulligan button is enabled
 * @param mulliganCost health the next mulligan costs, shown on the button
 * @param onMulligan called when the mulligan button is pressed
 * @param onExitRun called when the exit run button is pressed
 * @param topPadding space above the deck, which pushes the whole screen down from the status bar
 * @param onDeckBounds receives the deck pile's rectangle in screen pixels, where drawn cards fly from
 */
@Composable
internal fun TopSection(
    deckCount: Int,
    canMulligan: Boolean = false,
    mulliganCost: Int = GameManager.MULLIGAN_BASE_COST,
    onMulligan: () -> Unit = {},
    onExitRun: () -> Unit = {},
    topPadding: Dp = 12.dp,
    onDeckBounds: (Rect) -> Unit = {}
) {
    // Only as tall as its content. The exit button, deck, and mulligan button sit side by side.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = topPadding),
        verticalAlignment = Alignment.Bottom
    ) {
        // Exit Run button on the left
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.BottomStart
        ) {
            Button(
                onClick = onExitRun,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2E3440),
                    contentColor = Color.White
                ),
                modifier = Modifier.semantics { contentDescription = "Exit Run" }
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text("Exit", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        // Deck is called here
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DeckPile(modifier = Modifier.onGloballyPositioned { onDeckBounds(it.boundsInRoot()) })
            Spacer(Modifier.height(10.dp))
            GameTextPanel(
                text = "$deckCount cards left",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        // Mulligan: send the row under the deck and draw a new one, for some health.
        // Drawn as "cycle icon  -2  heart" instead of a word; the number goes up with each use.
        val cost = mulliganCost
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.BottomEnd
        ) {
            Button(
                onClick = onMulligan,
                enabled = canMulligan,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                // the default disabled colours almost vanish on the dark background
                colors = ButtonDefaults.buttonColors(
                    disabledContainerColor = Color(0xFF2E3440),
                    disabledContentColor = Color(0xFF8A919C)
                ),
                modifier = Modifier
                    // no visible words, so screen readers get the meaning from here
                    .semantics { contentDescription = "Mulligan, costs $cost health" }
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(6.dp))
                Text("-$cost", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Spacer(Modifier.width(4.dp))
                Icon(
                    Icons.Default.Favorite,
                    contentDescription = null,
                    tint = if (canMulligan) HeartRed else HeartRed.copy(alpha = 0.4f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
