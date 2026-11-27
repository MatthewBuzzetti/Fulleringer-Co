package com.example.emptyactivity.feature.gameplay.models.relics

import com.example.emptyactivity.feature.gameplay.models.GameContext

class RelicManager {

    private val activeRelics = mutableMapOf<RelicTrigger, MutableList<Relic>>()
    private val remainingUses = mutableMapOf<String, Int>()

    fun addRelic(relic: Relic) {
        // Don't add relics with no available uses.
        if (relic.maxUses != null && relic.maxUses <= 0) return

        activeRelics.getOrPut(relic.trigger) { mutableListOf() }.add(relic)

        if (relic.maxUses != null) {
            remainingUses[relic.id] = relic.maxUses
        }
    }

    fun trigger(trigger: RelicTrigger, context: GameContext) {
        // Use a copy so removing relics doesn't interfere with iteration.
        val relics = activeRelics[trigger]?.toList() ?: return

        for (relic in relics) {
            // Skip relics that have already been removed.
            if (relic !in (activeRelics[trigger] ?: continue)) continue

            relic.effect.invoke(context)

            // Unlimited-use relics don't need tracking.
            if (relic.maxUses == null) continue

            val usesLeft = (remainingUses[relic.id] ?: relic.maxUses) - 1
            remainingUses[relic.id] = usesLeft

            if (usesLeft <= 0) {
                activeRelics[trigger]?.remove(relic)
                remainingUses.remove(relic.id)
            }
        }
    }
}
