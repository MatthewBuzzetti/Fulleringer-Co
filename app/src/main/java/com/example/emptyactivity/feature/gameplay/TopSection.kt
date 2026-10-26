package com.example.emptyactivity.feature.gameplay

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Top area of the screen: a fixed-height Box that holds the deck pile. */
@Composable
internal fun TopSection(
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
            Spacer(Modifier.height(60.dp))

        }




    }
}
