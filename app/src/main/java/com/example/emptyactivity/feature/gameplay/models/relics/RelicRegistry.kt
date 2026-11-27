package com.example.emptyactivity.feature.gameplay.models.relics

import com.example.kotlinkeep.R

// Stores all relics available in the game.
//
// There is one relic per RelicTrigger, so every trigger can be seen working in a run: equip the
// relic and watch the hero's health. Most effects heal, which is visible once the hero is hurt;
// the two start-of-run relics cost 1 health instead, so they show up immediately (a heal at full
// health would be capped and invisible).
object RelicRegistry {

    // Gold every relic in this test set costs, cheap enough to buy the whole set quickly.
    private const val TEST_PRICE = 25

    val allRelics = listOf(
        // ON_GAME_START
        Relic(
            id = "blood_chalice",
            name = "Blood Chalice",
            description = "Costs 1 health when the run starts.",
            imageRes = R.drawable.relic_golden_chalice,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_GAME_START,
            effect = { context -> context.player.takeDamage(1) }
        ),

        // ON_TURN_START
        Relic(
            id = "rangers_bow",
            name = "Ranger's Bow",
            description = "Heals 1 health at the start of each turn.",
            imageRes = R.drawable.relic_rangers_bow,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_TURN_START,
            effect = { context -> context.player.heal(1) }
        ),

        // ON_TURN_END
        Relic(
            id = "helpful_robot",
            name = "Helpful Robot",
            description = "Heals 1 health at the end of each turn.",
            imageRes = R.drawable.relic_helpful_robot,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_TURN_END,
            effect = { context -> context.player.heal(1) }
        ),

        // ON_CARD_PLAYED
        Relic(
            id = "flame_sword",
            name = "Flame Sword",
            description = "Heals 1 health whenever you play a card.",
            imageRes = R.drawable.relic_flame_sword,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_CARD_PLAYED,
            effect = { context -> context.player.heal(1) }
        ),

        // ON_DUNGEON_ENTER
        Relic(
            id = "crystal_orb",
            name = "Crystal Orb",
            description = "Costs 1 health when you enter the dungeon.",
            imageRes = R.drawable.relic_crystal_orb,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_DUNGEON_ENTER,
            effect = { context -> context.player.takeDamage(1) }
        ),

        // ON_ENEMY_DEFEATED
        Relic(
            id = "thorned_whip",
            name = "Thorned Whip",
            description = "Heals 2 health whenever a monster is defeated.",
            imageRes = R.drawable.relic_thorned_whip,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_ENEMY_DEFEATED,
            effect = { context -> context.player.heal(2) }
        ),

        // ON_DAMAGE_TAKEN
        Relic(
            id = "amulet_of_protection",
            name = "Amulet of Protection",
            description = "Heals 1 health after you take damage.",
            imageRes = R.drawable.relic_amulet_of_protection,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_DAMAGE_TAKEN,
            effect = { context -> context.player.heal(1) }
        ),

        // ON_HEALING_GIVEN
        Relic(
            id = "lucky_coin",
            name = "Lucky Coin",
            description = "Heals 1 extra health whenever you are healed.",
            imageRes = R.drawable.relic_lucky_coin,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_HEALING_GIVEN,
            effect = { context -> context.player.heal(1) }
        ),

        // ON_ROOM_CLEARED
        Relic(
            id = "healing_relic",
            name = "Healing Relic",
            description = "Heals 5 health when a room is cleared.",
            imageRes = R.drawable.relic_healing_potion,
            trigger = RelicTrigger.ON_ROOM_CLEARED,
            effect = { context ->
                context.player.heal(5)
            }
        ),

        // ON_CARD_EQUIPPED
        Relic(
            id = "shield_of_valor",
            name = "Shield of Valor",
            description = "Heals 1 health whenever you equip a weapon or shield.",
            imageRes = R.drawable.relic_shield_of_valor,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_CARD_EQUIPPED,
            effect = { context -> context.player.heal(1) }
        ),

        // ON_CARD_STORED
        Relic(
            id = "smoke_bomb",
            name = "Smoke Bomb",
            description = "Heals 1 health whenever you store a card.",
            imageRes = R.drawable.relic_smoke_bomb,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_CARD_STORED,
            effect = { context -> context.player.heal(1) }
        ),

        // ON_ROOM_FILLED
        Relic(
            id = "sealed_chest",
            name = "Sealed Chest",
            description = "Heals 1 health whenever a new room is drawn.",
            imageRes = R.drawable.relic_unknown,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_ROOM_FILLED,
            effect = { context -> context.player.heal(1) }
        )
    )

    // Returns the relic with this id, or null if it has no gameplay effect yet.
    // The ids are the same ones the shop and the adventure screen use (e.g. "healing_relic"),
    // so every relic registered here is sellable, ownable and usable in a run.
    fun find(id: String): Relic? = allRelics.firstOrNull { it.id == id }

    // The gameplay relics for the ids picked on the adventure screen (empty slots and ids
    // without an effect yet are skipped).
    fun findAll(ids: List<String?>): List<Relic> = ids.filterNotNull().mapNotNull(::find)
}
