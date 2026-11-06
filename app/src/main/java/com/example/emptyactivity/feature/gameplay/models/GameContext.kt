package com.example.emptyactivity.feature.gameplay.models

// Holds the current state of the game, only used for data, no logic.
data class GameContext(
    val player: Player, // holds health and slots
    val room: Room, // four available cards
    val deck: Deck, // holds cards in deck
    val gameState: GameState // holds extra data related to the game, such as enemies killed, potions used, etc.
)
