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
    // TODO: I'M GONNA BE SO FOR REAL I GOT NOT CLUE HOW ANY OF THIS SHIT WORKS BUT ITS ISLAMS PROBLEM NOW
    val items = listOf(
        ShopItem(
            id = "snackrifice",
            name = "Snackrifice",
            price = 150,
            imageRes = R.drawable.relic_healing_potion
        ),
        ShopItem(
            id = "time_hath_come",
            name = "Time Hath Come",
            price = 200,
            imageRes = R.drawable.relic_crystal_orb
        ),
        ShopItem(
            id = "helpful_robot",
            name = "Helpful Robot",
            price = 600,
            imageRes = R.drawable.relic_helpful_robot
        ),
        ShopItem(
            id = "lucky_pebble",
            name = "Lucky Pebble",
            price = 100,
            imageRes = R.drawable.relic_lucky_coin
        ),
        ShopItem(
            id = "echo_stone",
            name = "Echo Stone",
            price = 350,
            imageRes = R.drawable.relic_crystal_orb
        ),
        ShopItem(
            id = "excess_hammer",
            name = "Excess Hammer",
            price = 400,
            imageRes = R.drawable.relic_shield_of_valor
        ),
        ShopItem(
            id = "heart_battery",
            name = "Heart Battery",
            price = 300,
            imageRes = R.drawable.relic_healing_potion
        ),
        ShopItem(
            id = "acid_flask",
            name = "Acid Flask",
            price = 250,
            imageRes = R.drawable.relic_healing_potion
        ),
        ShopItem(
            id = "blood_chalice",
            name = "Blood Chalice",
            price = 500,
            imageRes = R.drawable.relic_golden_chalice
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
        ),
        ShopItem(
            id = "lucky_coin",
            name = "Lucky Coin",
            price = 100,
            imageRes = R.drawable.relic_lucky_coin
        ),
        ShopItem(
            id = "smoke_bomb",
            name = "Smoke Bomb",
            price = 75,
            imageRes = R.drawable.relic_smoke_bomb
        ),
        ShopItem(
            id = "crystal_orb",
            name = "Crystal Orb",
            price = 50,
            imageRes = R.drawable.relic_crystal_orb
        ),
        ShopItem(
            id = "thorned_whip",
            name = "Thorned Whip",
            price = 50,
            imageRes = R.drawable.relic_thorned_whip
        ),
        ShopItem(
            id = "golden_chalice",
            name = "Golden Chalice",
            price = 500,
            imageRes = R.drawable.relic_golden_chalice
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
