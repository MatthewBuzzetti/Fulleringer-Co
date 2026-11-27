package com.example.kotlinkeep.feature.shop

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kotlinkeep.core.model.ShopItem
import com.example.kotlinkeep.core.ui.EnchantedGold
import com.example.kotlinkeep.core.ui.HeartRed
import com.example.kotlinkeep.core.ui.PriceOrange

/**
 * Displays a shop relic as a product card.
 *
 * The card shows the relic image, its gold price, and whether the player already owns it
 * or cannot afford it yet.
 *
 * @param item The [ShopItem] containing the product image and price.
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
    val statusText = when {
        owned -> "Owned"
        canAfford -> "Available now"
        else -> "Not enough gold"
    }
    val statusColor = when {
        owned -> EnchantedGold
        canAfford -> Color.Gray
        else -> HeartRed
    }

    Card(
        onClick = { onClick?.invoke() },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = item.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4A148C)
            )

            if (item.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.description,
                    fontSize = 11.sp,
                    color = Color.Gray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF4F4F4)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(item.imageRes),
                    contentDescription = item.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(if (owned || canAfford) 1f else 0.45f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "${item.price} Gold",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = PriceOrange
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = statusText,
                fontSize = 12.sp,
                fontWeight = if (owned) FontWeight.Bold else FontWeight.Normal,
                color = statusColor
            )
        }
    }
}
