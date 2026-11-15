package com.example.emptyactivity.feature.gameplay.models.cards

// Weapon card class inheriting from Card.
// The value is the weapon's strength: it deals that much damage to a monster in the room and
// loses value as it's used.
class Weapon(
    id: String,
    name: String,
    description: String,
    value: Int
) : Card(id, name, description, value) {

    // Returns a new weapon with its value lowered by amount, or null if it's used up.
    // A new object is returned (instead of changing this one) so the UI sees the change.
    fun weakenedBy(amount: Int): Weapon? {
        val remaining = value - amount
        return if (remaining > 0) Weapon(id, name, description, remaining) else null
    }
}
