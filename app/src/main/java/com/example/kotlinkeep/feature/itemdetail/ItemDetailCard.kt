package com.example.kotlinkeep.feature.itemdetail

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kotlinkeep.core.ui.DarkBackground
import com.example.kotlinkeep.core.ui.DarkSurface
import com.example.kotlinkeep.core.ui.EnchantedGold
import com.example.kotlinkeep.core.ui.HeartRed
import com.example.kotlinkeep.core.ui.PriceOrange
import com.example.kotlinkeep.core.ui.SketchBorderDark
import com.example.kotlinkeep.core.ui.TextMuted
import com.example.kotlinkeep.core.ui.TextWhite
import com.example.kotlinkeep.feature.shop.PurchaseResult

/**
 * Stateless card composable rendering full details, the player's gold and the purchase action.
 *
 * @param name Display title of the item.
 * @param description What the item does, shown under the name (empty hides the line).
 * @param price Gold cost of the item.
 * @param imageRes Drawable resource with the item's artwork.
 * @param gold Gold the player currently owns.
 * @param owned True when the player already bought this relic.
 * @param feedback Result of the latest purchase attempt, or null before any attempt.
 * @param onBuyClick Callback triggered when the buy button is pressed.
 */
@Composable
fun ItemDetailCard(
    name: String,
    description: String,
    price: Int,
    @DrawableRes imageRes: Int,
    gold: Int,
    owned: Boolean,
    feedback: PurchaseResult?,
    onBuyClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, SketchBorderDark, RoundedCornerShape(24.dp))
            .background(DarkSurface, RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, SketchBorderDark, RoundedCornerShape(16.dp))
                    .background(DarkBackground),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(imageRes),
                    contentDescription = name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                if (owned) {
                    Text(
                        text = "OWNED",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkBackground,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .background(EnchantedGold, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = name,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = TextWhite
            )

            if (description.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = description,
                    fontSize = 14.sp,
                    color = TextWhite.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DarkBackground, RoundedCornerShape(14.dp))
                        .border(1.dp, SketchBorderDark, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "$price Gold",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PriceOrange
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "🪙", fontSize = 14.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Your gold: $gold",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = EnchantedGold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onBuyClick,
                enabled = !owned,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EnchantedGold,
                    contentColor = DarkBackground,
                    disabledContainerColor = SketchBorderDark,
                    disabledContentColor = TextMuted
                )
            ) {
                Text(
                    text = if (owned) "Already owned" else "Buy for $price Gold",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (!owned && gold < price) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "You need ${price - gold} more gold.",
                    fontSize = 14.sp,
                    color = HeartRed
                )
            }

            val currentFeedback = feedback
            if (currentFeedback != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = when (currentFeedback) {
                        PurchaseResult.PURCHASED -> "Purchased! -$price Gold"
                        PurchaseResult.ALREADY_OWNED -> "You already own $name."
                        PurchaseResult.NOT_ENOUGH_GOLD -> "Not enough gold."
                    },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = when (currentFeedback) {
                        PurchaseResult.PURCHASED -> EnchantedGold
                        PurchaseResult.ALREADY_OWNED -> TextMuted
                        PurchaseResult.NOT_ENOUGH_GOLD -> HeartRed
                    }
                )
            }
        }
    }
}
