package com.example.kotlinkeep.feature.itemdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kotlinkeep.core.ui.EnchantedGold
import com.example.kotlinkeep.core.ui.GameScreenTitle
import com.example.kotlinkeep.core.ui.TextWhite

/**
 * Header for the item detail page: a boxed back button next to the gradient page title.
 *
 * @param onBackClick Callback that returns to the shop grid.
 */
@Composable
fun ItemDetailHeader(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .background(com.example.kotlinkeep.core.ui.DarkSurface, RoundedCornerShape(12.dp))
                .border(2.dp, EnchantedGold, RoundedCornerShape(12.dp))
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextWhite)
        }

        Spacer(modifier = Modifier.width(12.dp))

        GameScreenTitle(
            text = "ARTIFACT DETAILS",
            fontSize = 18.sp,
            modifier = Modifier.weight(1f)
        )
    }
}
