package com.example.kotlinkeep.core.model

import java.util.UUID

/**
 * Core data class representing an individual item in the shop catalog.
 *
 * @property id Unique identifier for the item (defaults to a randomly generated UUID).
 * Saved shop relics use stable ids instead, because relic ownership is stored under them.
 * @property name The display title/name of the item.
 * @property price The cost of the item in gold.
 * @property imageUrl The web URL or resource string pointing to the item's image.
 */
data class ShopItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val price: Int = 0,
    val imageUrl: String = ""
)
