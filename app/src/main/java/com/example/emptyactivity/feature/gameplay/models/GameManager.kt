package com.example.emptyactivity.feature.gameplay.models

import com.example.emptyactivity.feature.gameplay.models.cards.Monster
import com.example.emptyactivity.feature.gameplay.models.cards.Shield
import com.example.emptyactivity.feature.gameplay.models.cards.Weapon
import com.example.emptyactivity.feature.gameplay.models.relics.RelicManager
import com.example.emptyactivity.feature.gameplay.models.relics.RelicTrigger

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
        relicManager.trigger(RelicTrigger.ON_ROOM_FILLED, context)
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

    fun takeDamageFromEnemy(amount: Int) {
        if (amount <= 0 || context.gameState.isGameOver) return
        context.player.takeDamage(amount)
        // TODO: SHOULD WE HAVE THIS BEFORE OR AFTER? IDFK
        relicManager.trigger(RelicTrigger.ON_DAMAGE_TAKEN, context)
        checkGameOver()
    }

    // TODO DEAL DAMAGE TO ENEMY, TRIGGER , IF KILLS ENEMY, TRIGGER RELIC

    // removes a card from the room and equips it in the player's hand.
    fun equipCard(roomIndex: Int, handSlot: HandSlot) {
        val card = context.room.cards[roomIndex] ?: return

        // we don't let monsters into the hand
        if (card is Monster) return

        // kotlin switch statement
        when (handSlot) {
            HandSlot.LEFT -> {
                // if hand is not empty, return
                if (context.player.leftHand != null) return
                // equip card
                context.player.leftHand = card
            }

            HandSlot.RIGHT -> {
                // if hand is not empty, return
                if (context.player.rightHand != null) return
                // equip card
                context.player.rightHand = card
            }
        }

        context.room.removeCard(roomIndex)
        relicManager.trigger(RelicTrigger.ON_CARD_EQUIPPED, context)
    }

    // Stores a card in the player's backpack.
    fun storeCard(roomIndex: Int) {
        val card = context.room.cards[roomIndex] ?: return

        if (card is Monster) return
        if (context.player.backpack != null) return

        context.player.backpack = card
        context.room.removeCard(roomIndex)
        relicManager.trigger(RelicTrigger.ON_CARD_STORED, context)
    }

    // Applies damage to the player.
    fun takeDamage(amount: Int) {
        if (amount <= 0 || context.gameState.isGameOver) return

        context.player.takeDamage(amount)

        relicManager.trigger(RelicTrigger.ON_DAMAGE_TAKEN, context)

        checkGameOver()
    }

    fun moveBackpackToHand(handSlot: HandSlot) {
        val card = context.player.backpack ?: return

        if (card !is Weapon && card !is Shield) return

        when (handSlot) {
            HandSlot.LEFT -> {
                if (context.player.leftHand != null) return
                context.player.leftHand = card
            }

            HandSlot.RIGHT -> {
                if (context.player.rightHand != null) return
                context.player.rightHand = card
            }
        }

        context.player.backpack = null
        relicManager.trigger(RelicTrigger.ON_CARD_EQUIPPED, context)
    }

    // Heals the player.
    fun heal(amount: Int) {
        if (amount <= 0 || context.gameState.isGameOver) return

        context.player.heal(amount)

        relicManager.trigger(RelicTrigger.ON_HEALING_GIVEN, context)
    }
}
