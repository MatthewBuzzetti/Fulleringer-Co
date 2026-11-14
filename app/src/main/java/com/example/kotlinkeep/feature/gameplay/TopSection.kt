package com.example.kotlinkeep.feature.gameplay

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Top area of the screen: a fixed-height Box that holds the deck pile.
 *
 * @param deckCount cards left in the deck, shown under the pile
 */
@Composable
internal fun TopSection(deckCount: Int) {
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
    }
}
