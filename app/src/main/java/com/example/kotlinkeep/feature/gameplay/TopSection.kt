package com.example.kotlinkeep.feature.gameplay

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.emptyactivity.feature.gameplay.models.GameManager

/**
 * Top area of the screen: a fixed-height Box that holds the deck pile and the mulligan button.
 *
 * @param deckCount cards left in the deck, shown under the pile
 * @param canMulligan whether the mulligan button is enabled
 * @param onMulligan called when the mulligan button is pressed
 */
@Composable
internal fun TopSection(
    deckCount: Int,
    canMulligan: Boolean = false,
    onMulligan: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
    ) {
        // Deck is called here (might put relic locks on it)
        Column(
            modifier = Modifier.align(Alignment.TopCenter).offset(y = 100.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))
            DeckPile()
            Spacer(Modifier.height(12.dp))
            Text(
                "$deckCount cards left",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(30.dp))
        }

        // Mulligan: send the row under the deck and draw a new one, for some health
        Button(
            onClick = onMulligan,
            enabled = canMulligan,
            // the default disabled colours almost vanish on the dark background
            colors = ButtonDefaults.buttonColors(
                disabledContainerColor = Color(0xFF2E3440),
                disabledContentColor = Color(0xFF8A919C)
            ),
            modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 8.dp)
        ) {
            Text("Mulligan  -${GameManager.MULLIGAN_HP_COST} ❤", fontWeight = FontWeight.Bold)
        }
    }
}
