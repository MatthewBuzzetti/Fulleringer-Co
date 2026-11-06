package com.example.emptyactivity.feature.gameplay.models.cards

// Abstract class Card is meant as a base for the four card types.
abstract class Card(
    val id: String,
    val name: String,
    val description: String,
    val value: Int
)
