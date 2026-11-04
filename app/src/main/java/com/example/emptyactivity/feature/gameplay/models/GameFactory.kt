package com.example.emptyactivity.feature.gameplay.models

import com.example.emptyactivity.feature.gameplay.models.*
import com.example.emptyactivity.feature.gameplay.models.cards.Card
import com.example.emptyactivity.feature.gameplay.models.relics.RelicManager

// Class to initialize game components.
// Creates and initializes a new game.
object GameFactory {

    fun createGame(): GameManager {

        // Create the player.
        val player = Player(
            health = 20,
            maxHealth = 20
        )

        // Create the starting deck.
        val deck = Deck(
            cards = createStartingDeck()
        )

        // Create an empty room.
        val room = Room()

        // Create the initial game state.
        val gameState = GameState()

        // Connect all game objects through GameContext.
        val context = GameContext(
            player = player,
            room = room,
            deck = deck,
            gameState = gameState
        )

        // Create the relic manager.
        val relicManager = RelicManager()

        // Create and return the game manager.
        return GameManager(
            context = context,
            relicManager = relicManager
        )
    }

    private fun createStartingDeck(): MutableList<Card> {
        return mutableListOf(
            // Add your starting cards here.
        )
    }
}