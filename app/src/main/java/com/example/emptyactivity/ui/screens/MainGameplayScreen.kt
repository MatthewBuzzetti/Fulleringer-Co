package com.example.emptyactivity.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.emptyactivity.data.DungeonCardRow
import com.example.emptyactivity.logic.canDrop
import com.example.emptyactivity.model.DragState
import com.example.emptyactivity.model.DungeonCardUi
import com.example.emptyactivity.model.SlotId
import com.example.emptyactivity.ui.components.DungeonCard
import com.example.emptyactivity.ui.components.DungeonRow
import com.example.emptyactivity.ui.components.HeroSection
import com.example.emptyactivity.ui.components.TopSection
import kotlin.math.roundToInt

// I made it so that the gameplay screen composable calls 3 sections, hero section, and chest with coins on bottom
/**
 * The whole game screen. It owns every piece of mutable state (state hoisting) and passes
 * plain values and callbacks down, so the child composables stay stateless
 * Layout is a Column of three sections (deck, dungeon row, hero area) inside a Box, with a
 * floating drag overlay drawn on top of it.
 *
 * @param hp heros current health shown on the HP plaque
 * @param maxHp heros maximum health shown on the HP plaque
 * @param dungeonRow the cards used to fill the board initially
 */
@Composable
fun MainGameplayScreen(
    hp: Int = 13,
    maxHp: Int = 13,
    dungeonRow: List<DungeonCardUi> = DungeonCardRow, //the card row list we save up top is stored here

) {
    // The four board cells; its nullable because null means that card was dropped and the cell is now empty.
    val board = remember { mutableStateListOf<DungeonCardUi?>().apply { addAll(dungeonRow) } } //Ai assisted
    val slotContents = remember { mutableStateMapOf<SlotId, DungeonCardUi>() }
    val log = remember { mutableStateListOf<String>() }

    var drag by remember { mutableStateOf<DragState?>(null) }     // card currently being dragged
    var hoverSlot by remember { mutableStateOf<SlotId?>(null) }   // slot the card is hovering over
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }    // where this screen starts on the display
    val slotBounds = remember { mutableMapOf<SlotId, Rect>() } //
    var heroName by rememberSaveable { mutableStateOf("") }



    /**
     * Returns the slot whose rectangle contains the centre of the dragged card, or null if the
     * card is not over any slot. The center (not the corner) is used so the drop target matches
     * what the player sees visually.
     */
    fun slotAt(d: DragState): SlotId? {
        val center = d.topLeft + Offset(d.size.width / 2f, d.size.height / 2f)
        return slotBounds.entries.firstOrNull { it.value.contains(center) }?.key
    }


    /**
     * function that is called when the finger lifts or the gesture is cancelled. Resolves the drop target and
     * either rejects the drop or applies it (fills the empty slot).
     */
    fun endDrag() {
        val d = drag

        if (d != null) {
            val target = slotAt(d)

            if (target != null && canDrop(d.card, target, slotContents.containsKey(target))) {
                board[d.fromIndex] = null

                if (target != SlotId.HERO) {
                    slotContents[target] = d.card
                }
            }
        }

        drag = null
        hoverSlot = null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { rootOrigin = it.positionInRoot() } //Ai
            .background(
                Color(0xFF0B1F3A)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TopSection()
            Spacer(Modifier.height(20.dp))
            DungeonRow(
                cards = board,
                draggedIndex = drag?.fromIndex,
                onDragStart = { i, card, topLeft, size -> drag = DragState(card, i, topLeft, size) },
                onDrag = { amount ->
                    // Move the floating copy by the finger's movement, then update the hover slot
                    drag = drag?.let { it.copy(topLeft = it.topLeft + amount) }
                    hoverSlot = drag?.let { slotAt(it) }
                },
                onDragEnd = { endDrag() }
            )
            Spacer(Modifier.height(20.dp)) //researched to use "Spacers" since I did not know
            HeroSection(
                hp = hp,
                maxHp = maxHp,
                heroName = heroName,
                onHeroNameChange = { heroName = it },
                slotContents = slotContents,
                onSlotBounds = { id, rect -> slotBounds[id] = rect },
                modifier = Modifier.weight(1f)
            )
        }


        // AI: floating copy of the dragged card. Its the last child of the root Box, so it
        // draws above everything else
        val density = LocalDensity.current
        drag?.let { d ->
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
                    .scale(1.08f)
            ) {
                DungeonCard(d.card, Modifier.fillMaxSize())
            }
        }
    }
}

/** This is the preview for android studio (Where this screens main composable is called)*/
@Preview(showBackground = true)
@Composable
private fun MainGameplayScreenPreview() {
    MainGameplayScreen()
}
