package com.example.emptyactivity.feature.gameplay.models.cards

// Potion card class inheriting from Card.
// Pretty sure that we add the instant use part of potions should be handled in game logic.
class Potion(
    id: String,
    name: String,
    description: String,
    value: Int
) : Card(id, name, description, value) {
    // A drunk potion stays in its hand slot at 0 until the room is cleared.
    val isSpent: Boolean get() = value <= 0

    // Returns the drunk version of this potion (value 0). A new object is returned (instead of
    // changing this one) so the UI sees the change.
    fun consumed(): Potion = Potion(id, name, description, 0)
}
