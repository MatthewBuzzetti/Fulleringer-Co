package com.example.emptyactivity.feature.gameplay.models.cards

// Sealed base class for the four card types (Monster, Weapon, Shield, Potion).
// Being sealed means a `when (card)` must handle every card type, so the compiler
// tells us if a new card type is added and some game rule forgets about it.
sealed class Card(
    val id: String,
    val name: String,
    val description: String,
    val value: Int
)
