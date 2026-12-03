package com.example.kotlinkeep.feature.gameplay

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.emptyactivity.feature.gameplay.models.GameFactory
import com.example.kotlinkeep.core.model.SlotId
import com.example.kotlinkeep.core.ui.DarkBackground
import com.example.kotlinkeep.core.ui.EnchantedGold
import com.example.kotlinkeep.core.ui.GamePanel
import com.example.kotlinkeep.core.ui.GamePrimaryButton
import com.example.kotlinkeep.core.ui.GameScreenTitle
import com.example.kotlinkeep.core.ui.GameTextPanel
import com.example.kotlinkeep.core.ui.GlowOrange
import com.example.kotlinkeep.core.ui.HeartRed
import com.example.kotlinkeep.feature.tutorial.InteractiveTutorialStep
import com.example.kotlinkeep.feature.tutorial.TutorialOverlay
import com.example.kotlinkeep.feature.tutorial.getTutorialStepInfo
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

// outline colours while a dragged card hovers over a slot
private val ValidDropColor = Color(0xFF66D96B)
private val InvalidDropColor = HeartRed

// screens at or below this height get the smallest top padding
private val SHORT_SCREEN_HEIGHT = 700.dp

// how long after the finger stops the dragged card stands back up
private const val LEAN_RESET_MILLIS = 90L

/**
 * The game screen. The run itself (health, room, hands, deck) lives in [GameplayViewModel];
 * this composable only reads its [GameUiState] and sends drops to it.
 *
 * @param relicIds the relics picked on the adventure screen, one per slot (null = empty slot)
 * @param onGoldEarned called once when the run ends, with the gold it earned
 * @param onRunOver called by the "Play again" button once the run is over (goes back to the
 * adventure screen so the player can pick relics for the next run)
 */
@Composable
fun MainGameplayScreen(
    relicIds: List<String?> = emptyList(),
    isTutorialMode: Boolean = false,
    onGoldEarned: (Int) -> Unit = {},
    onRunCompleted: (RunStats) -> Unit = {},
    onRunOver: () -> Unit = {},
    viewModel: GameplayViewModel = viewModel { GameplayViewModel(relicIds, isTutorialMode) }
) {
    // pay the run's gold out as soon as it ends (the ViewModel makes sure it only happens once)
    val isGameOver = viewModel.uiState.isGameOver
    LaunchedEffect(isGameOver) {
        val gold = viewModel.collectGold()
        if (gold > 0) onGoldEarned(gold)

        val stats = viewModel.collectRunStats()
        if (stats != null) onRunCompleted(stats)
    }

    MainGameplayContent(
        state = viewModel.uiState,
        canDrop = viewModel::canDrop,
        onDrop = { source, slot -> viewModel.drop(source, slot) },
        onRestart = onRunOver,
        onMulligan = viewModel::mulligan,
        relicSlots = viewModel.relicSlots,
        relicFlash = viewModel.relicFlash,
        tutorialStep = viewModel.tutorialStep,
        onNextTutorialStep = viewModel::advanceTutorialStep,
        onSkipTutorial = viewModel::skipTutorial
    )
}

// I made it so that the gameplay screen composable calls 3 sections, hero section, and chest with coins on bottom
/**
 * The whole game screen, without the ViewModel (so it can be previewed). It owns the drag and
 * drop state (state hoisting) and passes plain values and callbacks down, so the child
 * composables stay stateless.
 * Layout is a Column of three sections (deck, dungeon row, hero area) inside a Box, with a
 * floating drag overlay drawn on top of it.
 *
 * @param state the current run to draw
 * @param canDrop whether the card picked up from a source may be dropped on a target (used for highlights)
 * @param onDrop called when a card is dropped on a target; the game decides if it is allowed
 * @param onRestart called by the "Play again" button once the run is over
 * @param onMulligan called by the mulligan button; the game decides if it is allowed
 * @param relicSlots the relics taken into this run, shown above the dungeon row
 * @param relicFlash relic slots to light up because their relic just did something
 * @param tutorialStep current step in guided tutorial mode, or null if inactive
 * @param onNextTutorialStep called when player clicks 'Got It' on a tutorial step
 * @param onSkipTutorial called when player skips the tutorial
 */
@Composable
internal fun MainGameplayContent(
    state: GameUiState,
    canDrop: (DragSource, DropTarget) -> Boolean,
    onDrop: (DragSource, DropTarget) -> Unit,
    onRestart: () -> Unit,
    onMulligan: () -> Unit = {},
    relicSlots: List<RelicSlotUi?> = List(RELIC_SLOTS) { null },
    relicFlash: RelicFlash = RelicFlash(),
    tutorialStep: InteractiveTutorialStep? = null,
    onNextTutorialStep: () -> Unit = {},
    onSkipTutorial: () -> Unit = {}
) {
    var drag by remember { mutableStateOf<DragState?>(null) } // card currently being dragged
    var hoverTarget by remember { mutableStateOf<DropTarget?>(null) } // where the card is hovering
    var dragLean by remember { mutableFloatStateOf(0f) } // how far the dragged card leans, in degrees
    var rootOrigin by remember { mutableStateOf(Offset.Zero) } // where this screen starts on the display
    val slotBounds = remember { mutableMapOf<SlotId, Rect>() } // hero area slots
    val cellBounds = remember { mutableMapOf<Int, Rect>() } // dungeon row cells
    var deckBounds by remember { mutableStateOf<Rect?>(null) } // the deck pile, where drawn cards start
    // cards flying from the deck to the row (see DrawTween.kt); their cells stay empty until they land
    val drawFlights = remember { DrawFlights() }
    val flights = drawFlights.sync(state.room)
    val flyingIndices = flights.map { it.index }.toSet()
    var heroName by rememberSaveable { mutableStateOf("") }
    var showExitDialog by rememberSaveable { mutableStateOf(false) }

    // Intercept phone OS back buttons / gestures (such as Google Pixel 9 back swipe gesture)
    BackHandler(enabled = true) {
        showExitDialog = !showExitDialog
    }

    /**
     * Returns the target whose rectangle contains the centre of the dragged card, or null if the
     * card is not over any. The center (not the corner) is used so the drop target matches
     * what the player sees visually. A weapon from a hand can only be dropped on the dungeon row;
     * every other card can only be dropped on the hero area slots.
     */
    fun targetAt(d: DragState): DropTarget? {
        val center = d.topLeft + Offset(d.size.width / 2f, d.size.height / 2f)
        return if (d.source is DragSource.Hand) {
            cellBounds.entries.firstOrNull { it.value.contains(center) }?.key?.let { DropTarget.RoomCell(it) }
        } else {
            slotBounds.entries.firstOrNull { it.value.contains(center) }?.key?.let { DropTarget.Slot(it) }
        }
    }

    /**
     * function that is called when the finger lifts or the gesture is cancelled. Finds the slot
     * under the card and asks the game to play it there; if the move isn't allowed nothing
     * changes and the card stays in the room.
     */
    fun endDrag() {
        val d = drag

        if (d != null) {
            val target = targetAt(d)

            if (target != null) {
                onDrop(d.source, target)
            }
        }

        drag = null
        hoverTarget = null
    }

    /** Moves the floating copy by the finger's movement, then updates the hover target. */
    fun moveDrag(amount: Offset) {
        drag = drag?.let { it.copy(topLeft = it.topLeft + amount) }
        hoverTarget = drag?.let { targetAt(it) }
        dragLean = dragTilt(amount.x)
    }

    // the card stands back up when the finger stops moving
    LaunchedEffect(drag?.topLeft) {
        delay(LEAN_RESET_MILLIS)
        dragLean = 0f
    }

    // green outline if the hovered target accepts the dragged card, red if it doesn't
    val d = drag
    val target = hoverTarget
    // no outline when the backpack card is still over its own slot
    val overOwnSlot = d?.source == DragSource.Backpack && target == DropTarget.Slot(SlotId.BACKPACK)
    val hoverColor = if (d != null && target != null && !overOwnSlot) {
        if (canDrop(d.source, target)) ValidDropColor else InvalidDropColor
    } else {
        null
    }

    val stepInfo = tutorialStep?.let { getTutorialStepInfo(it) }
    val tutorialHighlightColor = GlowOrange

    val effectiveHighlightSlot = when (tutorialStep) {
        InteractiveTutorialStep.EQUIP_WEAPON,
        InteractiveTutorialStep.WEAPON_EXPLANATION,
        InteractiveTutorialStep.ATTACK_WITH_WEAPON -> {
            when {
                state.leftHand is com.example.emptyactivity.feature.gameplay.models.cards.Weapon -> SlotId.LEFT
                state.rightHand is com.example.emptyactivity.feature.gameplay.models.cards.Weapon -> SlotId.RIGHT
                else -> stepInfo?.highlightSlot
            }
        }
        InteractiveTutorialStep.EQUIP_SHIELD,
        InteractiveTutorialStep.SHIELD_EXPLANATION,
        InteractiveTutorialStep.DEFEND_WITH_SHIELD -> {
            when {
                state.leftHand is com.example.emptyactivity.feature.gameplay.models.cards.Shield -> SlotId.LEFT
                state.rightHand is com.example.emptyactivity.feature.gameplay.models.cards.Shield -> SlotId.RIGHT
                else -> stepInfo?.highlightSlot
            }
        }
        InteractiveTutorialStep.DRINK_POTION,
        InteractiveTutorialStep.POTION_BOTTLE_EXPLANATION -> {
            when {
                state.leftHand is com.example.emptyactivity.feature.gameplay.models.cards.Potion -> SlotId.LEFT
                state.rightHand is com.example.emptyactivity.feature.gameplay.models.cards.Potion -> SlotId.RIGHT
                else -> stepInfo?.highlightSlot
            }
        }
        else -> stepInfo?.highlightSlot
    }

    // while a card is held, every place it could go pulses green (see DragFeel.kt)
    val pulse = rememberPulse(active = d != null)
    val dropOptions = remember(d?.source) { d?.let { validTargets(it.source, canDrop) }.orEmpty() }
    val optionColor = ValidDropColor.copy(alpha = pulse)

    val slotHighlights = buildMap {
        dropOptions.filterIsInstance<DropTarget.Slot>().forEach { put(it.id, optionColor) }
        if (hoverColor != null && target is DropTarget.Slot) {
            put(target.id, hoverColor)
        } else if (effectiveHighlightSlot != null) {
            put(effectiveHighlightSlot, tutorialHighlightColor)
        }
    }
    val cellHighlights = buildMap {
        dropOptions.filterIsInstance<DropTarget.RoomCell>().forEach { put(it.index, optionColor) }
        if (hoverColor != null && target is DropTarget.RoomCell) {
            put(target.index, hoverColor)
        } else if (stepInfo?.highlightRoomIndex != null) {
            put(stepInfo.highlightRoomIndex, tutorialHighlightColor)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { rootOrigin = it.positionInRoot() } // Ai
            .background(DarkBackground.copy(alpha = 0.85f))
    ) {
        // Push the screen down from the status bar only when there's height to spare: the full
        // 64dp on tall phones, down to 12dp on short ones (like a Galaxy S9) so the hero area
        // keeps its size there.
        val topPadding = ((maxHeight - SHORT_SCREEN_HEIGHT) / 2).coerceIn(12.dp, 64.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TopSection(
                deckCount = state.deckCount,
                canMulligan = state.canMulligan && drag == null,
                mulliganCost = state.mulliganCost,
                onMulligan = onMulligan,
                onExitRun = { showExitDialog = true },
                topPadding = topPadding,
                onDeckBounds = { deckBounds = it }
            )
            Spacer(Modifier.height(16.dp))
            RelicBar(slots = relicSlots, flash = relicFlash)
            Spacer(Modifier.height(12.dp))
            DungeonRow(
                cards = state.room,
                draggedIndex = (drag?.source as? DragSource.Room)?.index,
                onDragStart = { i, card, topLeft, size ->
                    // a card still flying in from the deck can't be picked up yet
                    if (!state.isGameOver && i !in flyingIndices) {
                        drag = DragState(card, DragSource.Room(i), topLeft, size)
                    }
                },
                onDrag = ::moveDrag,
                onDragEnd = { endDrag() },
                highlights = cellHighlights,
                onCellBounds = { index, rect -> cellBounds[index] = rect },
                hiddenIndices = flyingIndices
            )
            Spacer(Modifier.height(20.dp)) // researched to use "Spacers" since I did not know
            HeroSection(
                hp = state.hp,
                maxHp = state.maxHp,
                heroName = heroName,
                onHeroNameChange = { heroName = it },
                leftHand = state.leftHand,
                rightHand = state.rightHand,
                backpack = state.backpack,
                isBackpackDragged = drag?.source == DragSource.Backpack,
                onBackpackDragStart = { card, topLeft, size ->
                    if (!state.isGameOver) {
                        drag = DragState(card, DragSource.Backpack, topLeft, size)
                    }
                },
                draggedHand = (drag?.source as? DragSource.Hand)?.slot,
                onHandDragStart = { hand, card, topLeft, size ->
                    if (!state.isGameOver) {
                        drag = DragState(card, DragSource.Hand(hand), topLeft, size)
                    }
                },
                onDrag = ::moveDrag,
                onDragEnd = { endDrag() },
                highlights = slotHighlights,
                onSlotBounds = { id, rect -> slotBounds[id] = rect },
                modifier = Modifier.weight(1f)
            )
        }

        // newly drawn cards flying from the deck pile to their cells
        flights.forEach { flight ->
            key(flight.id) {
                CardFlightView(
                    flight = flight,
                    deck = deckBounds,
                    cell = cellBounds[flight.index],
                    rootOrigin = rootOrigin,
                    onLanded = drawFlights::land
                )
            }
        }

        // AI: floating copy of the dragged card. Its the last child of the root Box, so it
        // draws above everything else
        val density = LocalDensity.current
        drag?.let { d ->
            // the card springs up off the board when picked up, and leans as it's moved
            val lift = rememberLift()
            val lean by animateFloatAsState(dragLean, spring(stiffness = Spring.StiffnessMediumLow), label = "lean")
            Box(
                modifier = Modifier
                    .zIndex(10f)
                    .offset {
                        IntOffset(
                            (d.topLeft.x - rootOrigin.x).roundToInt(),
                            (d.topLeft.y - rootOrigin.y).roundToInt()
                        )
                    }
                    .size(
                        with(density) { d.size.width.toDp() },
                        with(density) { d.size.height.toDp() }
                    )
                    // a weapon from a hand is bigger than a room card, so shrink its copy to keep the
                    // target card's outline visible around it (scale doesn't move its centre)
                    .graphicsLayer {
                        val held = if (d.source is DragSource.Hand) 0.7f else 1.08f
                        val scale = 1f + (held - 1f) * lift
                        scaleX = scale
                        scaleY = scale
                        rotationZ = lean
                        shadowElevation = 20.dp.toPx() * lift
                        shape = RoundedCornerShape(10.dp)
                    }
            ) {
                DungeonCard(d.card, Modifier.fillMaxSize())
            }
        }

        tutorialStep?.let { step ->
            TutorialOverlay(
                step = step,
                onNextStep = onNextTutorialStep,
                onSkipTutorial = onSkipTutorial
            )
        }

        if (state.isGameOver) {
            GameOverOverlay(
                isVictory = state.isVictory,
                enemiesKilled = state.enemiesKilled,
                goldEarned = state.goldEarned,
                onRestart = onRestart,
                modifier = Modifier.zIndex(20f)
            )
        }

        if (showExitDialog) {
            AlertDialog(
                onDismissRequest = { showExitDialog = false },
                title = {
                    Text(
                        text = "Exit Run?",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color.White
                    )
                },
                text = {
                    Text(
                        text = "Are you sure you want to exit? Any progress in this run will be lost.",
                        fontSize = 15.sp,
                        color = Color(0xFFD8DEE9)
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showExitDialog = false
                            onRestart()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HeartRed,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Exit Run", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showExitDialog = false }
                    ) {
                        Text("Cancel", color = Color.White)
                    }
                },
                containerColor = Color(0xFF1E2638),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.zIndex(30f)
            )
        }
    }
}

/** Shown on top of the board when the run ends, with a button to start a new run. */
@Composable
private fun GameOverOverlay(
    isVictory: Boolean,
    enemiesKilled: Int,
    goldEarned: Int,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground.copy(alpha = 0.85f)),
        contentAlignment = Alignment.Center
    ) {
        GamePanel(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            borderColor = EnchantedGold.copy(alpha = 0.6f)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                GameScreenTitle(
                    text = if (isVictory) "Dungeon cleared!" else "You have fallen",
                    fontSize = 22.sp
                )

                GameTextPanel(
                    text = "Monsters defeated: $enemiesKilled",
                    fontSize = 16.sp,
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                )

                GameTextPanel(
                    text = "+$goldEarned gold",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = EnchantedGold,
                    modifier = Modifier.fillMaxWidth()
                )

                GamePrimaryButton(
                    text = "Play again",
                    onClick = onRestart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                )
            }
        }
    }
}

/** This is the preview for android studio (Where this screens main composable is called)*/
@Preview(showBackground = true)
@Composable
private fun MainGameplayScreenPreview() {
    val game = GameFactory.createGame().also { it.startGame() }
    MainGameplayContent(
        state = game.toUiState(),
        canDrop = { _, _ -> true },
        onDrop = { _, _ -> },
        onRestart = {},
        relicSlots = relicSlotsFor(listOf("lucky_coin", null, "smoke_bomb"))
    )
}
