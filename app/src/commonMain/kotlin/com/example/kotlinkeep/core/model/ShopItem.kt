package com.example.kotlinkeep.core.model

import com.example.kotlinkeep.generated.resources.Res
import com.example.kotlinkeep.generated.resources.relic_unknown
import org.jetbrains.compose.resources.DrawableResource
import kotlin.random.Random

/**
 * Core data class representing an individual item in the shop catalog.
 *
 * @property id Unique identifier for the item (defaults to a random id).
 * Saved shop relics use stable ids instead, because relic ownership is stored under them.
 * @property name The display title/name of the item.
 * @property price The cost of the item in gold.
 * @property description What the relic does, shown in the shop (empty when there is none).
 * @property imageRes Drawable resource with the item's artwork, bundled in the app so the
 * shop works without a network connection.
 */
data class ShopItem(
    val id: String = Random.nextBytes(16).joinToString("") { byte ->
        val value = byte.toInt() and 0xff
        HEX[value ushr 4].toString() + HEX[value and 0x0f]
    },
    val name: String = "",
    val price: Int = 0,
    val imageRes: DrawableResource = Res.drawable.relic_unknown,
    val description: String = ""
)

private const val HEX = "0123456789abcdef"
