package com.example.emptyactivity.feature.gameplay.models.cards

// Monster card class inheriting from Card.
class Monster(
    id: String,
    name: String,
    description: String,
    value: Int
) : Card(id, name, description, value)
