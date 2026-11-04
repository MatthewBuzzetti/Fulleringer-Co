package com.example.emptyactivity.feature.gameplay.models.relics
import com.example.emptyactivity.feature.gameplay.models.GameContext

import com.example.emptyactivity.feature.gameplay.models.relics.Relic

class RelicManager {
    // TODO: Implement a max amount of relics.
    // Stores relics grouped by their trigger. Using a Map (Dict) so we can access relics by trigger instead of looping through list of all relics.
    private val activeRelics = mutableMapOf<RelicTrigger, MutableList<Relic>>()

    // Adds a relic to the relic manager.
    fun addRelic(relic: Relic) {
        activeRelics.getOrPut(relic.trigger) {
            mutableListOf()
        }.add(relic)
    }

    // Calls every relic associated with the specified trigger.
    fun trigger(
        trigger: RelicTrigger,
        context: GameContext
    ) {

        activeRelics[trigger]?.forEach { relic ->
            relic.effect.invoke(context)
        }
    }
}