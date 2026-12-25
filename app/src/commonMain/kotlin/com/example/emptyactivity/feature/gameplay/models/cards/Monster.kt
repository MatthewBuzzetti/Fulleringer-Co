package com.example.emptyactivity.feature.gameplay.models.cards

// Monster card class inheriting from Card.
class Monster(
    id: String,
    name: String,
    description: String,
    value: Int
) : Card(id, name, description, value) {

    // Returns a new monster with its value lowered by amount, or null if it's defeated.
    // A new object is returned (instead of changing this one) so the UI sees the change.
    fun weakenedBy(amount: Int): Monster? {
        val remaining = value - amount
        return if (remaining > 0) Monster(id, name, description, remaining) else null
    }
}
