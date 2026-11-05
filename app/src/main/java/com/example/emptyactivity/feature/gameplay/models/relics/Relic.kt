package com.example.emptyactivity.feature.gameplay.models.relics
import com.example.emptyactivity.feature.gameplay.models.GameContext
data class Relic(

    // internal name for the relic.
    val id: String,

    // name of the relic given to the player.
    val name: String,

    // description of the relic given to the player.
    val description: String,

    // the amount of uses the relic has, certain relics may reset this value (kunai sts).
    val maxUses: Int? = null,

    // the trigger that will activate effect.
    val trigger: RelicTrigger,

    // lambda effect that takes in a GameContext and returns nothing
    val effect: (GameContext) -> Unit
)
