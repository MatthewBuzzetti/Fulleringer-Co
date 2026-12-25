package com.example.emptyactivity.feature.gameplay.models

// Damage queued by a relic during another damage event, applied once that event unwinds.
data class DamageRequest(
    val roomIndex: Int,
    val amount: Int
)

// Holds extra data related to the game, such as enemies killed, potions used, etc.
class GameState {
    var enemiesKilled: Int = 0
    var potionsUsed: Int = 0
    var damageDone: Int = 0
    var damageTaken: Int = 0
    var healthHealed: Int = 0
    var cardsPlayed: Int = 0

    var currentAttackDamage = 0

    var currentMonsterHealth = 0
    val cardAges = mutableMapOf<String, Int>()

    var isGameOver: Boolean = false

    // true when the run ended because the player got through the whole deck
    var isVictory: Boolean = false

    // gold this run paid out, set when the game ends (see GameManager.endGame)
    var goldEarned: Int = 0

    // true after a mulligan until the next room is cleared (it can't be used twice in a row)
    var usedMulliganThisRoom: Boolean = false

    // true once the player has played a card from the current row or attacked one of its
    // monsters: they've entered the room, so they can't mulligan it any more
    var enteredRoom: Boolean = false
    var mulligansUsed: Int = 0

    var currentDamagedMonsterId: String? = null
    val pendingDamageRequests = mutableListOf<DamageRequest>()
    var damageDepth: Int = 0
    var echoStoneTriggeredThisChain: Boolean = false

    var currentOverkillDamage = 0

    fun resetDamageEvent() {
        currentDamagedMonsterId = null
        currentOverkillDamage = 0
    }
}
