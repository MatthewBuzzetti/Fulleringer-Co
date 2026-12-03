package com.example.emptyactivity.feature.gameplay.models.relics

import com.example.emptyactivity.feature.gameplay.models.GameContext
import com.example.emptyactivity.feature.gameplay.models.GameFactory
import com.example.emptyactivity.feature.gameplay.models.GameManager
import com.example.emptyactivity.feature.gameplay.models.PlayTarget
import com.example.emptyactivity.feature.gameplay.models.cards.Card
import com.example.emptyactivity.feature.gameplay.models.cards.Monster
import com.example.emptyactivity.feature.gameplay.models.cards.Potion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RelicActivationTest {

    private var nextId = 0
    private fun monster(value: Int) = Monster("m${nextId++}", "Monster", "", value)
    private fun potion(value: Int) = Potion("p${nextId++}", "Potion", "", value)

    private fun relic(id: String, trigger: RelicTrigger, effect: (GameContext) -> Unit) =
        Relic(id = id, name = id, description = "", trigger = trigger, effect = effect)

    private fun startedGame(relics: List<Relic>, vararg cards: Card): GameManager =
        GameFactory.createGame(relics = relics, deckCards = cards.toList(), shuffle = false)
            .also { it.startGame() }

    @Test
    fun aRelicThatHealsIsReportedAsActivated() {
        val healer = relic("healer", RelicTrigger.ON_CARD_PLAYED) { it.player.heal(2) }
        val game = startedGame(listOf(healer), monster(5), potion(2), potion(3), potion(4), monster(2))

        game.playCard(0, PlayTarget.HERO) // takes 5 damage, then the relic heals 2

        assertEquals(listOf("healer"), game.relicManager.takeActivated())
    }

    @Test
    fun aRelicThatChangesNothingIsNotReported() {
        // healing at full health changes nothing the player can see
        val healer = relic("healer", RelicTrigger.ON_ROOM_FILLED) { it.player.heal(2) }
        val game = startedGame(listOf(healer), potion(2), potion(3), potion(4), potion(5))

        assertTrue(game.relicManager.takeActivated().isEmpty())
    }

    @Test
    fun aRelicThatOnlyCountsIsNotReported() {
        val counter = relic("counter", RelicTrigger.ON_CARD_PLAYED) { it.gameState.cardsPlayed++ }
        val game = startedGame(listOf(counter), potion(2), potion(3), potion(4), potion(5), monster(2))

        game.playCard(0, PlayTarget.LEFT_HAND)

        assertTrue(game.relicManager.takeActivated().isEmpty())
    }

    @Test
    fun activatedRelicsAreOnlyReportedOnce() {
        val shrinker = relic("shrinker", RelicTrigger.ON_GAME_START) { it.player.maxOverheal = 3 }
        val game = startedGame(listOf(shrinker), potion(2), potion(3), potion(4), potion(5))

        assertEquals(listOf("shrinker"), game.relicManager.takeActivated())
        assertTrue(game.relicManager.takeActivated().isEmpty())
    }
}
