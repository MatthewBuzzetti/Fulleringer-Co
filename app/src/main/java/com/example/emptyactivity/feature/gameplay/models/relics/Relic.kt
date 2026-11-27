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

    // cost of the relic in the shop, in gold.
    val price: Int = DEFAULT_PRICE,

    // the trigger that will activate effect.
    val trigger: RelicTrigger,

    // lambda effect that takes in a GameContext and returns nothing
    val effect: (GameContext) -> Unit
) {
    companion object {
        /** Gold a relic costs in the shop when it does not set its own price. */
        const val DEFAULT_PRICE = 100
    }
}
