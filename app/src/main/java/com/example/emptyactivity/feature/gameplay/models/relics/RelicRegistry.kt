package com.example.emptyactivity.feature.gameplay.models.relics

import com.example.kotlinkeep.R

// Stores all relics available in the game.
object RelicRegistry {

    val allRelics = listOf(
        // test relic
        Relic(
            id = "healing_relic",
            name = "Healing Relic",
            description = "Heals 5 health when a room is cleared.",
            imageRes = R.drawable.relic_healing_potion,
            trigger = RelicTrigger.ON_ROOM_CLEARED,
            effect = { context ->
                context.player.heal(5)
            }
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
