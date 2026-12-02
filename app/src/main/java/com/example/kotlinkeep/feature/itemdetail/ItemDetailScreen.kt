package com.example.kotlinkeep.feature.itemdetail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kotlinkeep.core.model.ShopItem
import com.example.kotlinkeep.core.ui.DarkBackground
import com.example.kotlinkeep.feature.shop.PurchaseResult

/**
 * Displays the details of a single relic and lets the player buy it with gold.
 *
 * @param item The relic being previewed.
 * @param gold Gold the player currently owns.
 * @param owned True when the player already bought this relic.
 * @param onBuyClick Attempts the purchase, returning why it succeeded or was refused.
 * @param onBackClick Navigation callback that returns to the shop grid.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailScreen(
    item: ShopItem,
    gold: Int,
    owned: Boolean,
    onBuyClick: () -> PurchaseResult,
    onBackClick: () -> Unit
) {
    var feedback by remember(item.id) { mutableStateOf<PurchaseResult?>(null) }

    Scaffold(
        topBar = { ItemDetailHeader(onBackClick = onBackClick) },
        containerColor = DarkBackground.copy(alpha = 0.85f)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            ItemDetailCard(
                name = item.name,
                description = item.description,
                price = item.price,
                imageRes = item.imageRes,
                gold = gold,
                owned = owned,
                feedback = feedback,
                onBuyClick = { feedback = onBuyClick() }
            )
        }
    }
}
