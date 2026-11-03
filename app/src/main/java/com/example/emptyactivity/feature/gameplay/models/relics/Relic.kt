package com.example.emptyactivity.feature.gameplay.models.relics

data class Relic(
    val id: String,
    val name: String,
    val description: String,
    val maxUses: Int,
    val trigger: RelicTrigger,
    // ADD LATER
    // val effect: (GameContext) -> Unit
)