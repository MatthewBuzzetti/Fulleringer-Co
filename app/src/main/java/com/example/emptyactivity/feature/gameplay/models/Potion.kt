package com.example.emptyactivity.feature.gameplay.models

// Potion card class inheriting from Card.
class Potion(
    id: String,
    name: String,
    description: String,
    val healing: Int
) : Card(id, name, description)