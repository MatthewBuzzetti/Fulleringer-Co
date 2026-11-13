package com.example.emptyactivity.feature.gameplay.models

// Where a card from the room can be played: onto the hero, or into one of the two hand slots.
enum class PlayTarget {
    HERO,
    LEFT_HAND,
    RIGHT_HAND;

    // The matching hand slot, or null for the hero.
    fun toHandSlot(): HandSlot? = when (this) {
        HERO -> null
        LEFT_HAND -> HandSlot.LEFT
        RIGHT_HAND -> HandSlot.RIGHT
    }
}
