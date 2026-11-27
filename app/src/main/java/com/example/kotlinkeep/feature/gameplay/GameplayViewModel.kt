package com.example.kotlinkeep.feature.gameplay

import androidx.annotation.DrawableRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.emptyactivity.feature.gameplay.models.GameFactory
import com.example.emptyactivity.feature.gameplay.models.GameManager
import com.example.emptyactivity.feature.gameplay.models.HandSlot
import com.example.emptyactivity.feature.gameplay.models.PlayTarget
import com.example.emptyactivity.feature.gameplay.models.cards.Card
import com.example.emptyactivity.feature.gameplay.models.relics.RelicRegistry
import com.example.kotlinkeep.core.model.SlotId
import com.example.kotlinkeep.data.FakeShopRelics

/**
 * A read-only snapshot of the run that the gameplay screen draws from.
 *
 * @property room the four room cells; null means that cell is empty
 * @property leftHand card held in the left hand slot, or null
 * @property rightHand card held in the right hand slot, or null
 * @property backpack card stored in the backpack, or null
 * @property deckCount cards left to draw
 * @property canMulligan whether the mulligan button is enabled right now
 */
data class GameUiState(
    val hp: Int,
    val maxHp: Int,
    val room: List<Card?>,
    val leftHand: Card?,
    val rightHand: Card?,
    val backpack: Card?,
    val deckCount: Int,
    val enemiesKilled: Int,
    val isGameOver: Boolean,
    val isVictory: Boolean,
    val canMulligan: Boolean = false,
    val goldEarned: Int = 0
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
        backpack = player.backpack,
        deckCount = context.deck.size,
        enemiesKilled = context.gameState.enemiesKilled,
        isGameOver = context.gameState.isGameOver,
        isVictory = context.gameState.isVictory,
        canMulligan = canMulligan(),
        goldEarned = context.gameState.goldEarned
    )
}

/** Maps a UI drop slot to where the card is played in the game. */
fun SlotId.toPlayTarget(): PlayTarget = when (this) {
    SlotId.LEFT -> PlayTarget.LEFT_HAND
    SlotId.HERO -> PlayTarget.HERO
    SlotId.RIGHT -> PlayTarget.RIGHT_HAND
    SlotId.BACKPACK -> PlayTarget.BACKPACK
}

/** The hand slot this UI slot stands for, or null if it isn't a hand. */
fun SlotId.toHandSlot(): HandSlot? = when (this) {
    SlotId.LEFT -> HandSlot.LEFT
    SlotId.RIGHT -> HandSlot.RIGHT
    SlotId.HERO, SlotId.BACKPACK -> null
}

/**
 * What a relic slot above the dungeon row shows.
 *
 * @property description what the relic does, or null while it has no gameplay effect yet
 */
data class RelicSlotUi(
    val name: String,
    @DrawableRes val imageRes: Int,
    val description: String? = null
)

/**
 * The 3 relic slots for the relic ids picked on the adventure screen (null = empty slot).
 * Artwork and name come from the shop catalogue; the description comes from the gameplay
 * relic with the same id, when there is one.
 */
fun relicSlotsFor(relicIds: List<String?>): List<RelicSlotUi?> =
    List(RELIC_SLOTS) { index ->
        val id = relicIds.getOrNull(index) ?: return@List null
        val item = FakeShopRelics.items.firstOrNull { it.id == id }
        val relic = RelicRegistry.find(id)
        when {
            item != null -> RelicSlotUi(item.name, item.imageRes, relic?.description)
            relic != null -> RelicSlotUi(relic.name, FakeShopRelics.artForId(id), relic.description)
            else -> null
        }
    }

/** How many relics the player can take into a run. */
const val RELIC_SLOTS = 3

/**
 * Holds the [GameManager] for one run and exposes its state as Compose state, so the screen
 * redraws after every move. All game rules live in GameManager; this class only forwards
 * the UI's actions and publishes a fresh [GameUiState] afterwards.
 *
 * @param relicIds the relics picked on the adventure screen, one per slot (null = empty slot)
 * @param newGame creates (and does not start) a game; swapped out in tests
 */
class GameplayViewModel(
    relicIds: List<String?> = emptyList(),
    private val newGame: () -> GameManager = {
        GameFactory.createGame(relics = RelicRegistry.findAll(relicIds))
    }
) : ViewModel() {

    /** The 3 relic slots shown above the dungeon row (they don't change during a run). */
    val relicSlots: List<RelicSlotUi?> = relicSlotsFor(relicIds)

    private val game: GameManager = newGame().also { it.startGame() }

    var uiState by mutableStateOf(game.toUiState())
        private set

    /** True if the card picked up from [source] may be dropped on [target]. */
    fun canDrop(source: DragSource, target: DropTarget): Boolean = when (source) {
        is DragSource.Room ->
            target is DropTarget.Slot &&
                game.canPlay(source.index, target.id.toPlayTarget())
        DragSource.Backpack -> (target as? DropTarget.Slot)?.id?.toHandSlot()
            ?.let { game.canMoveBackpackToHand(it) } ?: false
        is DragSource.Hand ->
            target is DropTarget.RoomCell &&
                game.canAttack(source.slot, target.index)
    }

    /** Drops the card picked up from [source] on [target]. Returns false if the drop was refused. */
    fun drop(source: DragSource, target: DropTarget): Boolean {
        val done = when (source) {
            is DragSource.Room ->
                target is DropTarget.Slot &&
                    game.playCard(source.index, target.id.toPlayTarget())
            DragSource.Backpack -> (target as? DropTarget.Slot)?.id?.toHandSlot()
                ?.let { game.moveBackpackToHand(it) } ?: false
            is DragSource.Hand ->
                target is DropTarget.RoomCell &&
                    game.attack(source.slot, target.index)
        }
        if (done) uiState = game.toUiState()
        return done
    }

    /** Mulligans the room (the game decides if it's allowed). */
    fun mulligan() {
        if (game.mulligan()) uiState = game.toUiState()
    }

    private var goldCollected = false

    /**
     * The gold this run earned, handed out only once (so it isn't paid twice if the screen is
     * recreated, e.g. on rotation). Returns 0 while the run isn't over or once it was collected.
     */
    fun collectGold(): Int {
        if (!uiState.isGameOver || goldCollected) return 0
        goldCollected = true
        return uiState.goldEarned
    }
}
