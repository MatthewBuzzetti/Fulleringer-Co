package com.example.emptyactivity.feature.gameplay.models
import com.example.emptyactivity.feature.gameplay.models.cards.Card

enum class HandSlot {
    LEFT,
    RIGHT
}
// data class to manage player stats and slots

data class Player(
    var health: Int,
    val maxHealth: Int,
    var leftHand: Card? = null,
    var rightHand: Card? = null,
    var backpack: Card? = null,
    var maxOverheal: Int = 0
) {
    // function to take damage by amount passed
    fun takeDamage(amount: Int) {
        health -= amount
        if (health < 0) health = 0
    }

    // function to heal player by amount passed
    fun heal(amount: Int) {
        health += amount
        if (health > maxHealth + maxOverheal) {
            health = maxHealth + maxOverheal
        }
    }

    // returns the card held in the given hand slot, or null if it's empty
    fun cardIn(handSlot: HandSlot): Card? = when (handSlot) {
        HandSlot.LEFT -> leftHand
        HandSlot.RIGHT -> rightHand
    }

    // puts a card (or null to empty it) into the given hand slot
    fun setCardIn(handSlot: HandSlot, card: Card?) {
        when (handSlot) {
            HandSlot.LEFT -> leftHand = card
            HandSlot.RIGHT -> rightHand = card
        }
    }
}
