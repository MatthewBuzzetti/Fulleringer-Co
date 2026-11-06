package com.example.kotlinkeep.data

import com.example.kotlinkeep.core.model.ShopItem

/**
 * Sample database/list of shop relics and items.
 *
 * Prices are dummy values used to simulate the shop until relics come from a real source.
 * Ids are stable strings because bought relics are saved locally under them.
 */
object FakeShopRelics {
    val items = listOf(
        ShopItem(
            id = "helpful_robot",
            name = "Helpful Robot",
            price = 600,
            imageUrl = "https://picsum.photos/300/200?random=1"
        ),
        ShopItem(
            id = "amulet_of_protection",
            name = "Amulet of Protection",
            price = 150,
            imageUrl = "https://picsum.photos/300/200?random=2"
        ),
        ShopItem(
            id = "healing_potion",
            name = "Healing Potion",
            price = 50,
            imageUrl = "https://picsum.photos/300/200?random=3"
        ),
        ShopItem(
            id = "flame_sword",
            name = "Flame Sword",
            price = 300,
            imageUrl = "https://picsum.photos/300/200?random=4"
        ),
        ShopItem(
            id = "shield_of_valor",
            name = "Shield of Valor",
            price = 200,
            imageUrl = "https://picsum.photos/300/200?random=5"
        ),
        ShopItem(
            id = "rangers_bow",
            name = "Ranger's Bow",
            price = 450,
            imageUrl = "https://picsum.photos/300/200?random=6"
        )
    )
}
