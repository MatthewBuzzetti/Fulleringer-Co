package com.example.emptyactivity.feature.gameplay.models.relics
import com.example.emptyactivity.feature.gameplay.models.GameContext

class RelicManager {
    // Maps are Kotlin's way of storing key-value pairs (Dictionaries),
    // we use the dict to store a trigger and then the relics associated with
    // that trigger, meaning we will only be checking for those relics when
    // we trigger them.
    // TODO CHANGE THIS TO DICT USING TRIGGER INTO LIST OF RELICS INSTEAD OF SINGULAR EFFECT
    private val activeRelics = mutableMapOf<RelicTrigger, (GameContext) -> Unit>()

    fun addRelic(relic: Relic) {
        activeRelics[relic.trigger] = relic.effect
    }

    // call all relics associated with the trigger by passing in the trigger and the gameContext.
    fun trigger(
        trigger: RelicTrigger,
        context: GameContext
    ){
        // triggers the lambda safely
        activeRelics[trigger]?.invoke(context)
    }
}