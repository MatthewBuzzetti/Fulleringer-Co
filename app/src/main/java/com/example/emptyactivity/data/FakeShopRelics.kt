package com.example.emptyactivity.data

import com.example.emptyactivity.core.model.ShopItem

/**
 * Sample database/list of shop relics and items.
 */
object FakeShopRelics {
    val items = listOf(
        ShopItem(
            name = "Amulet of Protection",
            price = "150 Gold",
            imageUrl = "https://picsum.photos/300/200?random=1"
        ),
        ShopItem(
            name = "Healing Potion",
            price = "50 Gold",
            imageUrl = "https://picsum.photos/300/200?random=2"
        ),
        ShopItem(
            name = "Flame Sword",
            price = "300 Gold",
            imageUrl = "https://picsum.photos/300/200?random=3"
        ),
        ShopItem(
            name = "Shield of Valor",
            price = "200 Gold",
            imageUrl = "https://picsum.photos/300/200?random=4"
        )
    )
}
