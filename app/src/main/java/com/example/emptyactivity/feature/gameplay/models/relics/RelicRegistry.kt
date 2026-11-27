package com.example.emptyactivity.feature.gameplay.models.relics

// Stores all relics available in the game.
object RelicRegistry {

    val allRelics = listOf(
        // test relic
        Relic(
            id = "healing_relic",
            name = "Healing Relic",
            description = "Heals 2 health when a room is cleared.",
            trigger = RelicTrigger.ON_ROOM_CLEARED,
            effect = { context ->
                context.player.heal(5)
            }
        )

    )

    // Returns the relic with this id, or null if it has no gameplay effect yet.
    // The ids are the same ones the shop and the adventure screen use (e.g. "lucky_coin"),
    // so adding a Relic here with a shop relic's id makes that relic work in game.
    fun find(id: String): Relic? = allRelics.firstOrNull { it.id == id }

    // The gameplay relics for the ids picked on the adventure screen (empty slots and ids
    // without an effect yet are skipped).
    fun findAll(ids: List<String?>): List<Relic> = ids.filterNotNull().mapNotNull(::find)
}
