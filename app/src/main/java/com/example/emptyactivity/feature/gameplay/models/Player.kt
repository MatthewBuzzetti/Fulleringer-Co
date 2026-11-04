package com.example.emptyactivity.feature.gameplay.models
import com.example.emptyactivity.feature.gameplay.models.cards.Card

// data class to manage player stats and slots
data class Player(
    var health: Int,
    val maxHealth: Int,
    var leftHand: Card? = null,
    var rightHand: Card? = null,
    var backpack: Card? = null
)