package com.example.kotlinkeep.feature.gameplay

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
import com.example.kotlinkeep.feature.tutorial.InteractiveTutorialStep
import org.jetbrains.compose.resources.DrawableResource

/**
 * Summary of statistics recorded at the end of a single run.
 */
data class RunStats(
    val isVictory: Boolean = false,
    val enemiesKilled: Int = 0,
    val potionsUsed: Int = 0,
    val damageDone: Int = 0,
    val damageTaken: Int = 0,
    val healthHealed: Int = 0,
    val mulligansUsed: Int = 0,
    val goldEarned: Int = 0
)

/**
 * A read-only snapshot of the run that the gameplay screen draws from.
 *
 * @property room the four room cells; null means that cell is empty
 * @property leftHand card held in the left hand slot, or null
 * @property rightHand card held in the right hand slot, or null
 * @property backpack card stored in the backpack, or null
 * @property deckCount cards left to draw
 * @property canMulligan whether the mulligan button is enabled right now
 * @property mulliganCost health the next mulligan costs (it goes up with every one used)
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
    val mulliganCost: Int = GameManager.MULLIGAN_BASE_COST,
    val goldEarned: Int = 0,
    val runStats: RunStats = RunStats()
)

/** Copies the current game data into a [GameUiState]. */
fun GameManager.toUiState(): GameUiState {
    val player = context.player
    val gs = context.gameState
    val stats = RunStats(
        isVictory = gs.isVictory,
        enemiesKilled = gs.enemiesKilled,
        potionsUsed = gs.potionsUsed,
        damageDone = gs.damageDone,
        damageTaken = gs.damageTaken,
        healthHealed = gs.healthHealed,
        mulligansUsed = gs.mulligansUsed,
        goldEarned = gs.goldEarned
    )
    return GameUiState(
        hp = player.health,
        maxHp = player.maxHealth,
        room = context.room.cards.toList(),
        leftHand = player.leftHand,
        rightHand = player.rightHand,
        backpack = player.backpack,
        deckCount = context.deck.size,
        enemiesKilled = gs.enemiesKilled,
        isGameOver = gs.isGameOver,
        isVictory = gs.isVictory,
        canMulligan = canMulligan(),
        mulliganCost = mulliganCost(),
        goldEarned = gs.goldEarned,
        runStats = stats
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
    val imageRes: DrawableResource,
    val description: String? = null
)

/**
 * The 3 relic slots for the relic ids picked on the adventure screen (null = empty slot).
 * Name, artwork and description all come from the gameplay relic in [RelicRegistry], so an id
 * without a registered relic (an old save, for example) shows as an empty slot.
 */
fun relicSlotsFor(relicIds: List<String?>): List<RelicSlotUi?> =
    List(RELIC_SLOTS) { index ->
        val relic = relicIds.getOrNull(index)?.let(RelicRegistry::find) ?: return@List null
        RelicSlotUi(relic.name, relic.imageRes, relic.description)
    }

/** How many relics the player can take into a run. */
const val RELIC_SLOTS = 3

/**
 * Relic slots to light up after a move, because their relic just did something.
 *
 * @property id a new number for every flash, so the same slot can flash twice in a row
 * @property slots the slot indices (0..2) whose relic activated
 */
data class RelicFlash(val id: Int = 0, val slots: Set<Int> = emptySet())

/** The slots (by index) holding one of the [activatedIds] relics. */
fun activatedSlots(relicIds: List<String?>, activatedIds: Collection<String>): Set<Int> =
    relicIds.indices.filter { index ->
        val id = relicIds[index] ?: return@filter false
        activatedIds.any { it.equals(id, ignoreCase = true) }
    }.toSet()

/**
 * Holds the [GameManager] for one run and exposes its state as Compose state, so the screen
 * redraws after every move. All game rules live in GameManager; this class only forwards
 * the UI's actions and publishes a fresh [GameUiState] afterwards.
 *
 * @param relicIds the relics picked on the adventure screen, one per slot (null = empty slot)
 * @param isTutorialMode whether this run is a guided tutorial run
 * @param newGame creates (and does not start) a game; swapped out in tests
 */
class GameplayViewModel(
    relicIds: List<String?> = emptyList(),
    val isTutorialMode: Boolean = false,
    private val newGame: () -> GameManager = {
        if (isTutorialMode) {
            GameFactory.createTutorialGame(relics = RelicRegistry.findAll(relicIds))
        } else {
            GameFactory.createGame(relics = RelicRegistry.findAll(relicIds))
        }
    }
) : ViewModel() {

    /** The 3 relic slots shown above the dungeon row (they don't change during a run). */
    val relicSlots: List<RelicSlotUi?> = relicSlotsFor(relicIds)

    private val game: GameManager = newGame().also { it.startGame() }

    var uiState by mutableStateOf(game.toUiState())
        private set

    private val pickedRelicIds = relicIds

    /** The relic slots to light up because their relic did something on the last move. */
    var relicFlash by mutableStateOf(RelicFlash())
        private set

    init {
        // relics that act as the run starts (such as Heart Battery) light up straight away
        flashActivatedRelics()
    }

    /** Publishes the game after a move: the new state, and any relics that just did something. */
    private fun refresh() {
        uiState = game.toUiState()
        flashActivatedRelics()
    }

    private fun flashActivatedRelics() {
        val slots = activatedSlots(pickedRelicIds, game.relicManager.takeActivated())
        if (slots.isNotEmpty()) relicFlash = RelicFlash(relicFlash.id + 1, slots)
    }

    /** Active step during guided tutorial mode, or null if tutorial is disabled/skipped. */
    var tutorialStep by mutableStateOf<InteractiveTutorialStep?>(
        if (isTutorialMode) InteractiveTutorialStep.WELCOME else null
    )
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
        if (done) {
            refresh()
            if (isTutorialMode) {
                updateTutorialStepOnAction(source, target)
            }
        }
        return done
    }

    /** Advances tutorial step for manual 'Got It' steps. */
    fun advanceTutorialStep() {
        val current = tutorialStep ?: return
        tutorialStep = when (current) {
            InteractiveTutorialStep.WELCOME ->
                InteractiveTutorialStep.EQUIP_WEAPON
            InteractiveTutorialStep.WEAPON_EXPLANATION ->
                InteractiveTutorialStep.ATTACK_WITH_WEAPON
            InteractiveTutorialStep.SHIELD_EXPLANATION ->
                InteractiveTutorialStep.USE_BACKPACK
            InteractiveTutorialStep.BACKPACK_EXPLANATION ->
                InteractiveTutorialStep.DEFEND_WITH_SHIELD
            InteractiveTutorialStep.POTION_BOTTLE_EXPLANATION ->
                InteractiveTutorialStep.COMPLETED
            InteractiveTutorialStep.COMPLETED -> null
            else -> current
        }
    }

    /** Exits tutorial mode overlay. */
    fun skipTutorial() {
        tutorialStep = null
    }

    private fun updateTutorialStepOnAction(source: DragSource, target: DropTarget) {
        when (tutorialStep) {
            InteractiveTutorialStep.EQUIP_WEAPON -> {
                if (source is DragSource.Room && target is DropTarget.Slot &&
                    (target.id == SlotId.LEFT || target.id == SlotId.RIGHT)
                ) {
                    tutorialStep = InteractiveTutorialStep.WEAPON_EXPLANATION
                }
            }
            InteractiveTutorialStep.ATTACK_WITH_WEAPON -> {
                if (source is DragSource.Hand && target is DropTarget.RoomCell) {
                    tutorialStep = InteractiveTutorialStep.EQUIP_SHIELD
                }
            }
            InteractiveTutorialStep.EQUIP_SHIELD -> {
                if (source is DragSource.Room && target is DropTarget.Slot &&
                    (target.id == SlotId.LEFT || target.id == SlotId.RIGHT)
                ) {
                    tutorialStep = InteractiveTutorialStep.SHIELD_EXPLANATION
                }
            }
            InteractiveTutorialStep.USE_BACKPACK -> {
                if (source is DragSource.Room && target is DropTarget.Slot && target.id == SlotId.BACKPACK) {
                    tutorialStep = InteractiveTutorialStep.BACKPACK_EXPLANATION
                }
            }
            InteractiveTutorialStep.DEFEND_WITH_SHIELD -> {
                if (source is DragSource.Room && target is DropTarget.Slot) {
                    val shieldSlot = when {
                        game.context.player.leftHand is com.example.emptyactivity.feature.gameplay.models.cards.Shield -> SlotId.LEFT
                        game.context.player.rightHand is com.example.emptyactivity.feature.gameplay.models.cards.Shield -> SlotId.RIGHT
                        else -> null
                    }
                    if (target.id == shieldSlot || shieldSlot == null || target.id == SlotId.LEFT || target.id == SlotId.RIGHT) {
                        tutorialStep = InteractiveTutorialStep.DRINK_POTION
                    }
                }
            }
            InteractiveTutorialStep.DRINK_POTION -> {
                if (source is DragSource.Backpack && target is DropTarget.Slot &&
                    target.id.toHandSlot() != null
                ) {
                    tutorialStep = InteractiveTutorialStep.POTION_BOTTLE_EXPLANATION
                }
            }
            else -> {}
        }
    }

    /** Mulligans the room (the game decides if it's allowed). */
    fun mulligan() {
        if (game.mulligan()) refresh()
    }

    private var goldCollected = false
    private var statsCollected = false

    /**
     * The gold this run earned, handed out only once (so it isn't paid twice if the screen is
     * recreated, e.g. on rotation). Returns 0 while the run isn't over or once it was collected.
     */
    fun collectGold(): Int {
        if (!uiState.isGameOver || goldCollected) return 0
        goldCollected = true
        return uiState.goldEarned
    }

    /**
     * Collects the detailed run statistics once upon game over.
     */
    fun collectRunStats(): RunStats? {
        if (!uiState.isGameOver || statsCollected) return null
        statsCollected = true
        return uiState.runStats
    }
}
