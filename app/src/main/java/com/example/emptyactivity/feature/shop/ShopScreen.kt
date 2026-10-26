package com.example.emptyactivity.feature.shop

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
import com.example.emptyactivity.core.model.ShopItem
import com.example.emptyactivity.core.ui.DarkBackground
import com.example.emptyactivity.data.FakeShopRelics
import com.example.emptyactivity.feature.item_detail.ItemDetailScreen

/**
 * Displays the catalog list of all entered items with real-time search filtering.
 *
 * @param items List of shop items to display.
 */
@Composable
fun ShopScreen(
    items: List<ShopItem> = FakeShopRelics.items
) {
    var selectedItem by remember { mutableStateOf<ShopItem?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val activeItem = selectedItem
    if (activeItem != null) {
        ItemDetailScreen(
            name = activeItem.name,
            price = activeItem.price,
            imageUrl = activeItem.imageUrl,
            onBackClick = { selectedItem = null }
        )
    } else {
        val filteredItems = items.filter {
            it.name.contains(searchQuery, ignoreCase = true)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground)
                .padding(16.dp)
        ) {
            ShopHeader(
                searchQuery = searchQuery,
                onSearchChange = { searchQuery = it }
            )

            ShopGrid(
                items = filteredItems,
                onItemClick = { item -> selectedItem = item },
                modifier = Modifier.weight(1f)
            )
        }
    }
}
