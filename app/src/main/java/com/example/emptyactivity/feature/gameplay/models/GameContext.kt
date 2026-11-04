package com.example.emptyactivity.feature.gameplay.models

// Holds the current state of the game, only used for data, no logic.
data class GameContext(
    val player: Player,
    val room: Room,
    val gameState: GameState,
    val deck: Deck
)