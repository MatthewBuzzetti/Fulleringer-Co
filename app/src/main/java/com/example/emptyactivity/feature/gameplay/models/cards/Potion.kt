package com.example.emptyactivity.feature.gameplay.models.cards

// Potion card class inheriting from Card.
// Pretty sure that we add the instant use part of potions should be handled in game logic.
class Potion(
    id: String,
    name: String,
    description: String,
    val healing: Int
) : Card(id, name, description)