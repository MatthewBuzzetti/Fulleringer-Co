package com.example.emptyactivity.feature.gameplay.models.cards

// Shield card class inheriting from Card.
// The value is the shield's durability: it absorbs that much monster damage before breaking.
class Shield(
    id: String,
    name: String,
    description: String,
    value: Int
) : Card(id, name, description, value) {

    // Returns a new shield with its durability lowered by amount, or null if the shield breaks.
    // A new object is returned (instead of changing this one) so the UI sees the change.
    fun weakenedBy(amount: Int): Shield? {
        val remaining = value - amount
        return if (remaining > 0) Shield(id, name, description, remaining) else null
    }
}
