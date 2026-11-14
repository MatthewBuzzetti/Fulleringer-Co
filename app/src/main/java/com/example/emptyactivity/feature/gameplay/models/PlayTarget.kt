package com.example.emptyactivity.feature.gameplay.models

// Where a card from the room can be played: onto the hero, into one of the two hand slots,
// or into the backpack to keep it for later.
enum class PlayTarget {
    HERO,
    LEFT_HAND,
    RIGHT_HAND,
    BACKPACK;

    // The matching hand slot, or null for the hero and the backpack.
    fun toHandSlot(): HandSlot? = when (this) {
        HERO, BACKPACK -> null
        LEFT_HAND -> HandSlot.LEFT
        RIGHT_HAND -> HandSlot.RIGHT
    }
}
