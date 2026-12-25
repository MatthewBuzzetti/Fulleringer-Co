package com.example.emptyactivity.feature.gameplay.models.relics

import com.example.emptyactivity.feature.gameplay.models.GameContext
import com.example.emptyactivity.feature.gameplay.models.cards.Card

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

            val before = VisibleState.of(context)
            relic.effect.invoke(context)
            // Remember the relics that actually did something, so the UI can light them up.
            if (VisibleState.of(context) != before) activated += relic.id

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

    /**
     * The ids of the relics whose effect changed the game since the last call (oldest first,
     * a relic listed once per activation), and forgets them.
     */
    fun takeActivated(): List<String> {
        val ids = activated.toList()
        activated.clear()
        return ids
    }

    // ids of relics that changed something since the last takeActivated()
    private val activated = mutableListOf<String>()

    /**
     * What a relic effect can change that the player would notice: health, how far the hero can
     * overheal, the cards in the room (a weakened or destroyed monster is a different card), and
     * the damage an attack or a queued relic hit is about to deal. Internal counters (such as
     * the cards-played count) are left out, so a relic that only counts doesn't light up.
     */
    private data class VisibleState(
        val health: Int,
        val maxOverheal: Int,
        val room: List<Card?>,
        val attackDamage: Int,
        val pendingDamage: Int
    ) {
        companion object {
            fun of(context: GameContext) = VisibleState(
                health = context.player.health,
                maxOverheal = context.player.maxOverheal,
                room = context.room.cards.toList(),
                attackDamage = context.gameState.currentAttackDamage,
                pendingDamage = context.gameState.pendingDamageRequests.size
            )
        }
    }
}
