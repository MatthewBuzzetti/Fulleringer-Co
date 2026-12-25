package com.example.kotlinkeep.feature.itemdetail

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kotlinkeep.core.ui.DarkBackground
import com.example.kotlinkeep.core.ui.DarkSurface
import com.example.kotlinkeep.core.ui.EnchantedGold
import com.example.kotlinkeep.core.ui.GamePrimaryButton
import com.example.kotlinkeep.core.ui.GameTextPanel
import com.example.kotlinkeep.core.ui.HeartRed
import com.example.kotlinkeep.core.ui.PriceOrange
import com.example.kotlinkeep.core.ui.SketchBorderDark
import com.example.kotlinkeep.core.ui.TextMuted
import com.example.kotlinkeep.core.ui.TextWhite
import com.example.kotlinkeep.feature.shop.PurchaseResult
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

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
    imageRes: DrawableResource,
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

            GameTextPanel(
                text = name,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            if (description.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                GameTextPanel(
                    text = description,
                    fontSize = 14.sp,
                    color = TextWhite.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                    cornerRadius = 14.dp,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = 14.dp,
                        vertical = 10.dp
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            GameTextPanel(
                text = "$price Gold",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PriceOrange,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "🪙", fontSize = 14.sp)
                Spacer(modifier = Modifier.width(6.dp))
                GameTextPanel(
                    text = "Your gold: $gold",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = EnchantedGold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            GamePrimaryButton(
                text = if (owned) "Already owned" else "Buy for $price Gold",
                onClick = onBuyClick,
                enabled = !owned,
                fontSize = 18.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            )

            if (!owned && gold < price) {
                Spacer(modifier = Modifier.height(8.dp))
                GameTextPanel(
                    text = "You need ${price - gold} more gold.",
                    fontSize = 14.sp,
                    color = HeartRed,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            val currentFeedback = feedback
            if (currentFeedback != null) {
                Spacer(modifier = Modifier.height(12.dp))
                GameTextPanel(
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
                    },
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
