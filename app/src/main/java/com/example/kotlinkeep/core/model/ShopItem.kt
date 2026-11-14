package com.example.kotlinkeep.core.model
import java.util.UUID
/**
 * Core data class representing an individual item in the shop catalog.
 *
 * @property id Unique identifier for the item (defaults to a randomly generated UUID).
 * @property name The display title/name of the item.
 * @property price The formatted price string (e.g., "$25.00").
 * @property imageUrl The web URL or resource string pointing to the item's image.
 */
data class ShopItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val price: String = "",
    val imageUrl: String = ""
)
