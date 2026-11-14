package com.example.kotlinkeep.data

import androidx.annotation.DrawableRes
import com.example.kotlinkeep.R
import com.example.kotlinkeep.core.model.ShopItem

/**
 * Sample database/list of shop relics and items.
 *
 * Prices are dummy values used to simulate the shop until relics come from a real source.
 * Ids are stable strings because bought relics are saved locally under them.
 * Artwork is bundled in `res/drawable`, so the shop never depends on a network image host.
 */
object FakeShopRelics {
    val items = listOf(
        ShopItem(
            id = "helpful_robot",
            name = "Helpful Robot",
            price = 600,
            imageRes = R.drawable.relic_helpful_robot
        ),
        ShopItem(
            id = "amulet_of_protection",
            name = "Amulet of Protection",
            price = 150,
            imageRes = R.drawable.relic_amulet_of_protection
        ),
        ShopItem(
            id = "healing_potion",
            name = "Healing Potion",
            price = 50,
            imageRes = R.drawable.relic_healing_potion
        ),
        ShopItem(
            id = "flame_sword",
            name = "Flame Sword",
            price = 300,
            imageRes = R.drawable.relic_flame_sword
        ),
        ShopItem(
            id = "shield_of_valor",
            name = "Shield of Valor",
            price = 200,
            imageRes = R.drawable.relic_shield_of_valor
        ),
        ShopItem(
            id = "rangers_bow",
            name = "Ranger's Bow",
            price = 450,
            imageRes = R.drawable.relic_rangers_bow
        )
    )

    /**
     * Returns the bundled artwork for a relic id.
     *
     * Used when a relic comes from somewhere without local artwork, e.g. a database document.
     *
     * @param id The relic id or name to look up.
     * @return The matching drawable, or the generic relic chest when there is no match.
     */
    @DrawableRes
    fun artForId(id: String): Int =
        items.firstOrNull { it.id.equals(id, ignoreCase = true) }?.imageRes ?: R.drawable.relic_unknown
}
