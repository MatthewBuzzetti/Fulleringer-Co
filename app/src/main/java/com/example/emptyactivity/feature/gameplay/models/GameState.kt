package com.example.emptyactivity.feature.gameplay.models

// Holds extra data related to the game, such as enemies killed, potions used, etc.
class GameState {
    var enemiesKilled: Int = 0
    var potionsUsed: Int = 0
    var damageDone: Int = 0
    var damageTaken: Int = 0
    var healthHealed: Int = 0

    var currentAttackDamage = 0

    var currentMonsterHealth = 0

    var pendingEnemyDefeats = 0
    val cardAges = mutableMapOf<String, Int>()

    var isGameOver: Boolean = false

    // true when the run ended because the player got through the whole deck
    var isVictory: Boolean = false

    // true after a mulligan until the next room is cleared (it can't be used twice in a row)
    var usedMulliganThisRoom: Boolean = false
    var mulligansUsed: Int = 0

    var currentDamagedMonsterId: String? = null

    var currentOverkillDamage = 0

}
