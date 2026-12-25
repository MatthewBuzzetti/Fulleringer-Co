package com.example.kotlinkeep.feature.shop

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kotlinkeep.core.model.ShopItem
import com.example.kotlinkeep.core.ui.DarkBackground
import com.example.kotlinkeep.core.ui.DarkSurface
import com.example.kotlinkeep.core.ui.EnchantedGold
import com.example.kotlinkeep.core.ui.HeartRed
import com.example.kotlinkeep.core.ui.PriceOrange
import com.example.kotlinkeep.core.ui.SketchBorderDark
import com.example.kotlinkeep.core.ui.TextMuted
import com.example.kotlinkeep.core.ui.TextWhite
import org.jetbrains.compose.resources.painterResource

/**
 * Displays a shop relic as a product card.
 *
 * The card shows the relic image, its gold price, what the relic does, and whether the player
 * already owns it or cannot afford it yet. The border warms up as the relic becomes buyable and
 * turns gold once it is owned.
 *
 * @param item The [ShopItem] containing the product image, price and description.
 * @param owned True when the player already bought this relic.
 * @param canAfford True when the player has at least [ShopItem.price] gold.
 * @param onClick Callback triggered when the card is tapped.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopCard(
    item: ShopItem,
    owned: Boolean = false,
    canAfford: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val borderColor = when {
        owned -> EnchantedGold.copy(alpha = 0.85f)
        canAfford -> EnchantedGold.copy(alpha = 0.25f)
        else -> SketchBorderDark
    }
    val statusText = when {
        owned -> "Owned"
        canAfford -> "Available"
        else -> "Need gold"
    }
    val statusColor = when {
        owned -> EnchantedGold
        canAfford -> TextMuted
        else -> HeartRed
    }

    Card(
        onClick = { onClick?.invoke() },
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(DarkBackground),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(item.imageRes),
                    contentDescription = item.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(if (owned || canAfford) 1f else 0.4f)
                )

                when {
                    owned -> CardBadge("OWNED", EnchantedGold, Modifier.align(Alignment.TopEnd))
                    !canAfford -> CardBadge("🔒", HeartRed, Modifier.align(Alignment.TopEnd))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = item.name,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (item.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = item.description,
                    fontSize = 11.sp,
                    color = TextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🪙", fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${item.price}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PriceOrange
                    )
                }
                Text(
                    text = statusText,
                    fontSize = 11.sp,
                    fontWeight = if (owned) FontWeight.Bold else FontWeight.Normal,
                    color = statusColor
                )
            }
        }
    }
}

/**
 * Small coloured pill drawn over the relic artwork (owned / locked marker).
 *
 * @param text Short marker text.
 * @param color Background colour of the pill.
 * @param modifier Position modifier from the caller (for example a Box alignment).
 */
@Composable
private fun CardBadge(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontSize = 9.sp,
        fontWeight = FontWeight.ExtraBold,
        color = DarkBackground,
        modifier = modifier
            .padding(6.dp)
            .background(color, RoundedCornerShape(8.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    )
}
