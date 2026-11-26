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
        ),
        Relic(
            id = "time_hath_come",
            name = "Time Hath Come",
            description = "Destroy any card that remains in a room for more than 2 rooms.",
            trigger = RelicTrigger.ON_ROOM_CLEARED,
            effect = { context ->}
        ),
        Relic(
            id = "helpful_robot",
            name = "Helpful Robot",
            description = "If an attack would leave an enemy at 1 health, deal 1 extra damage.",
            trigger = RelicTrigger.ON_ATTACK,
            effect = { context ->}
        ),
        Relic(
            id = "revive_stone",
            name = "Revive Stone",
            description = "If you were to die, return back at 1 HP and destroy this relic.",
            trigger = RelicTrigger.ON_DAMAGE_TAKEN,
            effect = { context ->},
            maxUses = 1
        ),


    )
}
