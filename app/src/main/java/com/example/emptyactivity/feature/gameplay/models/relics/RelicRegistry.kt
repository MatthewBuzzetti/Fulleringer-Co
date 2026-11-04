package com.example.emptyactivity.feature.gameplay.models.relics

import com.example.emptyactivity.feature.gameplay.models.relics.Relic
import com.example.emptyactivity.feature.gameplay.models.GameContext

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
}