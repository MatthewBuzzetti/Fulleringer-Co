package com.example.kotlinkeep.core.model

import androidx.annotation.DrawableRes
import java.util.UUID

/**
 * Core data class representing an individual item in the shop catalog.
 *
 * @property id Unique identifier for the item (defaults to a randomly generated UUID).
 * Saved shop relics use stable ids instead, because relic ownership is stored under them.
 * @property name The display title/name of the item.
 * @property price The cost of the item in gold.
 * @property description What the relic does, shown in the shop (empty when there is none).
 * @property imageRes Drawable resource with the item's artwork, bundled in the app so the
 * shop works without a network connection.
 */
data class ShopItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val price: Int = 0,
    @DrawableRes val imageRes: Int = 0,
    val description: String = ""
)
