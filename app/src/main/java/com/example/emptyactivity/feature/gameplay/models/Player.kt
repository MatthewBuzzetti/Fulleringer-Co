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
    var backpack: Card? = null
) {
    // function to take damage by amount passed
    fun takeDamage(amount: Int) {
        health -= amount
        if (health < 0) health = 0
    }

    // function to heal player by amount passed
    fun heal(amount: Int) {
        health += amount
        if (health > maxHealth) health = maxHealth
    }
}
