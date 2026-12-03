package com.example.kotlinkeep.feature.shop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kotlinkeep.core.ui.ArcanePurpleLight
import com.example.kotlinkeep.core.ui.DarkSurface
import com.example.kotlinkeep.core.ui.EnchantedGold
import com.example.kotlinkeep.core.ui.PriceOrange
import com.example.kotlinkeep.core.ui.TextMuted
import com.example.kotlinkeep.core.ui.TextWhite

/**
 * Header combining the gradient shop title, the player's gold balance and a search input.
 *
 * @param searchQuery Current search text query.
 * @param onSearchChange Callback triggered when search text changes.
 * @param gold Gold the player currently owns, shown in the balance badge.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalTextApi::class)
@Composable
fun ShopHeader(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    gold: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "✨SHOP✨",
                style = TextStyle(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            ArcanePurpleLight,
                            EnchantedGold,
                            PriceOrange
                        )
                    ),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Serif,
                    letterSpacing = 2.sp,
                    shadow = Shadow(
                        color = ArcanePurpleLight.copy(alpha = 0.6f),
                        offset = Offset(2f, 3f),
                        blurRadius = 8f
                    )
                )
            )
            GoldBadge(gold = gold)
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search...", color = TextMuted) },
            singleLine = true,
            colors = TextFieldDefaults.textFieldColors(
                textColor = TextWhite,
                containerColor = DarkSurface,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        )
    }
}

/**
 * Small badge showing how much gold the player has left.
 *
 * @param gold Current wallet balance.
 */
@Composable
private fun GoldBadge(gold: Int) {
    Row(
        modifier = Modifier
            .background(DarkSurface, RoundedCornerShape(14.dp))
            .border(2.dp, EnchantedGold, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "🪙", fontSize = 14.sp)
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "$gold Gold",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = EnchantedGold
        )
    }
}
