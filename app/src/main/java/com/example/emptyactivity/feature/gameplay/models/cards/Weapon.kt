package com.example.emptyactivity.feature.gameplay.models.cards

// Weapon card class inheriting from Card.
class Weapon(
    id: String,
    name: String,
    description: String,
    value: Int
) : Card(id, name, description, value)
