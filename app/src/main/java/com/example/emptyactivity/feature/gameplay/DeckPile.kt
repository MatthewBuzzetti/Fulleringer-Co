package com.example.emptyactivity.feature.gameplay

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The face-down deck with tilted rounded card with emoji (its just a placeholder for artwork).
 *
 * @param imageRes optional drawable shown instead of the emoji
 */
@Composable
internal fun DeckPile(@DrawableRes imageRes: Int? = null) {
    Box(
        modifier = Modifier
            .width(150.dp)
            .height(100.dp)
            .rotate(-8f)
            .shadow(10.dp, RoundedCornerShape(12.dp))
            .background(
                Brush.linearGradient(listOf(Color(0xFF4F7C74), Color(0xFF2E4E4A))),
                RoundedCornerShape(12.dp),
            )
            .border(3.dp, Color(0xFFCFE3E0), RoundedCornerShape(12.dp))
            .padding(8.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (imageRes != null) {
            Image(painterResource(imageRes), null, contentScale = ContentScale.Fit)
        } else {
            Text("🔥", fontSize = 44.sp)
        }
    }
}
