package com.example.kotlinkeep.core.model

/**
 * Core data class representing an individual item in the shop catalog.
 *
 * @property id Stable identifier of the item. It is what gets saved locally when the relic
 * is bought, so it must not be random.
 * @property name The display title/name of the item.
 * @property price The cost of the item in gold.
 * @property imageUrl The web URL or resource string pointing to the item's image.
 */
data class ShopItem(
    val id: String,
    val name: String,
    val price: Int,
    val imageUrl: String
)
