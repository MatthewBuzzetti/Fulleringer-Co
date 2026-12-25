package com.example.emptyactivity.feature.gameplay.models.relics

// relic trigger enum class, will dictate when a relic is triggered in game.
enum class RelicTrigger {
    ON_GAME_START,
    ON_TURN_START,
    ON_TURN_END,
    ON_CARD_PLAYED,
    ON_DUNGEON_ENTER,
    ON_ENEMY_DEFEATED,
    ON_DAMAGE_TAKEN,
    ON_HEALING_GIVEN,
    ON_ROOM_CLEARED,
    ON_CARD_EQUIPPED,
    ON_CARD_STORED,
    ON_ROOM_FILLED,
    ON_ATTACK,
    ON_POTION_USED,
    ON_ENEMY_DAMAGED
}
