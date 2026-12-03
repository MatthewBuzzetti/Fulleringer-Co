package com.example.kotlinkeep.feature.gameplay

import com.example.emptyactivity.feature.gameplay.models.GameFactory
import com.example.emptyactivity.feature.gameplay.models.cards.Potion
import com.example.emptyactivity.feature.gameplay.models.relics.Relic
import com.example.emptyactivity.feature.gameplay.models.relics.RelicTrigger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RelicFlashTest {

    @Test
    fun activatedRelicsAreFoundInTheirSlots() {
        val slots = activatedSlots(listOf("lucky_pebble", null, "flame_sword"), listOf("flame_sword"))

        assertEquals(setOf(2), slots)
    }

    @Test
    fun slotIdsAreMatchedIgnoringCase() {
        assertEquals(setOf(0), activatedSlots(listOf("Flame_Sword"), listOf("flame_sword")))
    }

    @Test
    fun noActivatedRelicsLightsNothing() {
        assertTrue(activatedSlots(listOf("flame_sword", null, null), emptyList()).isEmpty())
    }

    @Test
    fun aRelicThatActsWhenTheRunStartsFlashesStraightAway() {
        val battery = Relic(
            id = "battery",
            name = "Battery",
            description = "",
            trigger = RelicTrigger.ON_GAME_START,
            effect = { it.player.maxOverheal = 3 }
        )
        val cards = List(4) { Potion("p$it", "Potion", "", 2) }

        val viewModel = GameplayViewModel(
            relicIds = listOf(null, "battery", null),
            newGame = { GameFactory.createGame(relics = listOf(battery), deckCards = cards, shuffle = false) }
        )

        assertEquals(setOf(1), viewModel.relicFlash.slots)
    }

    @Test
    fun aRunWithQuietRelicsStartsWithNoFlash() {
        val viewModel = GameplayViewModel(
            relicIds = emptyList(),
            newGame = { GameFactory.createGame(deckCards = List(4) { Potion("p$it", "Potion", "", 2) }, shuffle = false) }
        )

        assertTrue(viewModel.relicFlash.slots.isEmpty())
    }
}
