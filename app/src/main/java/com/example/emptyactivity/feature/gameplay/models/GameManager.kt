package com.example.emptyactivity.feature.gameplay.models

import com.example.emptyactivity.feature.gameplay.models.relics.*

// Handles game logic and coordinates changes to the game state.

// IMPORTANT NOTE TO FELLOW CLASSMATES, WE WILL ONLY TRIGGER RELICS HERE, DON'T BE DOING IT IN OTHER FILES
class GameManager(
    val context: GameContext,
    val relicManager: RelicManager
) {
    var selectedCardIndex: Int? = null
        private set

    // -------------------------
    // GAME LIFECYCLE
    // -------------------------

    // Starts the game and sets up the initial state.
    fun startGame() {
        drawRoomCards()
        relicManager.trigger(RelicTrigger.ON_GAME_START, context)
    }

    // Ends the game.
    fun endGame() {
        context.gameState.isGameOver = true
        selectedCardIndex = null
    }

    // Checks whether the game should end.
    fun checkGameOver() {
        if (context.player.health <= 0) {
            endGame()
        }
    }

    // -------------------------
    // ROOM MANAGEMENT
    // -------------------------

    // Fills the room with cards until it's full.
    fun drawRoomCards() {
        while (!context.room.isFull()) {
            val card = context.deck.drawCard() ?: break
            context.room.addCard(card)
        }
    }

    // Removes all remaining cards from the room.
    fun clearRoom() {
        for (index in context.room.cards.indices) {
            context.room.removeCard(index)
        }

        selectedCardIndex = null
    }

    // -------------------------
    // CARD SELECTION
    // -------------------------

    // TODO MAKE THIS WORK WITH UI

    // Selects a card in the room.
    fun selectCard(index: Int) {
        if (index !in context.room.cards.indices) return
        if (context.room.cards[index] == null) return

        selectedCardIndex = index
    }

    // Clears the current selection.
    fun deselectCard() {
        selectedCardIndex = null
    }

    // -------------------------
    // PLAYER MANAGEMENT
    // -------------------------

    // TODO: ADD TO SLOT FUNCTIONALITY / RELIC TRIGGER

    // Applies damage to the player.
    fun takeDamage(amount: Int) {
        if (amount <= 0 || context.gameState.isGameOver) return

        context.player.takeDamage(amount)

        relicManager.trigger(RelicTrigger.ON_DAMAGE_TAKEN, context)

        checkGameOver()
    }

    // Heals the player.
    fun heal(amount: Int) {
        if (amount <= 0 || context.gameState.isGameOver) return

        context.player.heal(amount)

        relicManager.trigger(RelicTrigger.ON_HEALING_GIVEN, context)
    }
}