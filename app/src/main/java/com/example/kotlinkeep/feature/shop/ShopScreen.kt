package com.example.kotlinkeep.feature.shop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kotlinkeep.core.ui.DarkBackground
import com.example.kotlinkeep.feature.itemdetail.ItemDetailScreen

/**
 * Displays the shop catalog with search filtering, the player's gold, and relic purchases.
 *
 * The wallet and ownership live in [ShopState] (backed by local storage) so the balance and
 * bought relics survive both tab changes and app restarts.
 *
 * @param shop Shop state holding the gold and the relics the player owns.
 */
@Composable
fun ShopScreen(
    shop: ShopState
) {
    var selectedItemId by remember { mutableStateOf<String?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val activeItem = shop.items.firstOrNull { it.id == selectedItemId }
    if (activeItem != null) {
        ItemDetailScreen(
            item = activeItem,
            gold = shop.gold,
            owned = shop.isOwned(activeItem),
            onBuyClick = { shop.buy(activeItem) },
            onBackClick = { selectedItemId = null }
        )
    } else {
        val filteredItems = shop.items.filter {
            it.name.contains(searchQuery, ignoreCase = true)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground.copy(alpha = 0.85f))
                .padding(16.dp)
        ) {
            ShopHeader(
                searchQuery = searchQuery,
                onSearchChange = { searchQuery = it },
                gold = shop.gold
            )

            ShopGrid(
                items = filteredItems,
                ownedIds = shop.ownedItemIds,
                gold = shop.gold,
                onItemClick = { item -> selectedItemId = item.id },
                modifier = Modifier.weight(1f)
            )
        }
    }
}
