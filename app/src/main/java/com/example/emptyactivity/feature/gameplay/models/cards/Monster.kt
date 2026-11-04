package com.example.emptyactivity.feature.gameplay.models.cards

// Monster card class inheriting from Card.
class Monster(
    id: String,
    name: String,
    description: String,
    val health: Int,
    val damage: Int
) : Card(id, name, description)