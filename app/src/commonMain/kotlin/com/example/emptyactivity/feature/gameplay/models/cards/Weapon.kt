package com.example.emptyactivity.feature.gameplay.models.cards

// Weapon card class inheriting from Card.
// The value is the weapon's strength: it deals that much damage to a monster in the room.
// Weapons are single-use: after one attack the weapon is gone.
class Weapon(
    id: String,
    name: String,
    description: String,
    value: Int
) : Card(id, name, description, value)
