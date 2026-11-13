package com.example.kotlinkeep.feature.gameplay

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.emptyactivity.feature.gameplay.models.GameFactory
import com.example.emptyactivity.feature.gameplay.models.GameManager
import com.example.emptyactivity.feature.gameplay.models.PlayTarget
import com.example.emptyactivity.feature.gameplay.models.cards.Card
import com.example.kotlinkeep.core.model.SlotId

/**
 * A read-only snapshot of the run that the gameplay screen draws from.
 *
 * @property room the four room cells; null means that cell is empty
 * @property leftHand card held in the left hand slot, or null
 * @property rightHand card held in the right hand slot, or null
 * @property deckCount cards left to draw
 */
data class GameUiState(
    val hp: Int,
    val maxHp: Int,
    val room: List<Card?>,
    val leftHand: Card?,
    val rightHand: Card?,
    val deckCount: Int,
    val enemiesKilled: Int,
    val isGameOver: Boolean,
    val isVictory: Boolean
)

/** Copies the current game data into a [GameUiState]. */
fun GameManager.toUiState(): GameUiState {
    val player = context.player
    return GameUiState(
        hp = player.health,
        maxHp = player.maxHealth,
        room = context.room.cards.toList(),
        leftHand = player.leftHand,
        rightHand = player.rightHand,
        deckCount = context.deck.size,
        enemiesKilled = context.gameState.enemiesKilled,
        isGameOver = context.gameState.isGameOver,
        isVictory = context.gameState.isVictory
    )
}

/** Maps a UI drop slot to where the card is played in the game. */
fun SlotId.toPlayTarget(): PlayTarget = when (this) {
    SlotId.LEFT -> PlayTarget.LEFT_HAND
    SlotId.HERO -> PlayTarget.HERO
    SlotId.RIGHT -> PlayTarget.RIGHT_HAND
}

/**
 * Holds the [GameManager] for one run and exposes its state as Compose state, so the screen
 * redraws after every move. All game rules live in GameManager; this class only forwards
 * the UI's actions and publishes a fresh [GameUiState] afterwards.
 *
 * @param newGame creates (and does not start) a game; swapped out in tests
 */
class GameplayViewModel(
    private val newGame: () -> GameManager = { GameFactory.createGame() }
) : ViewModel() {

    private var game: GameManager = startNewGame()

    var uiState by mutableStateOf(game.toUiState())
        private set

    /** True if the room card at [roomIndex] may be dropped on [slot]. */
    fun canPlay(roomIndex: Int, slot: SlotId): Boolean = game.canPlay(roomIndex, slot.toPlayTarget())

    /** Plays the room card at [roomIndex] on [slot]. Returns false if the drop was refused. */
    fun playCard(roomIndex: Int, slot: SlotId): Boolean {
        val played = game.playCard(roomIndex, slot.toPlayTarget())
        if (played) uiState = game.toUiState()
        return played
    }

    /** Throws away the current run and starts a new one. */
    fun restart() {
        game = startNewGame()
        uiState = game.toUiState()
    }

    private fun startNewGame(): GameManager = newGame().also { it.startGame() }
}
