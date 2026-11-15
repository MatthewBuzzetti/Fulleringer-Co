package com.example.kotlinkeep.feature.gameplay

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import com.example.emptyactivity.feature.gameplay.models.HandSlot
import com.example.emptyactivity.feature.gameplay.models.cards.Card
import com.example.kotlinkeep.core.model.SlotId

// drag and drop (partially Ai-generated)
// how it pretty much works: each card reports its screen rectangle; while dragging, a COPY of the
// card is drawn in an overlay at the top of the root Box; on release I check which
// slot rectangle contains the copy's centre and ask the GameplayViewModel to play the card there
// (the GameManager decides if the move is allowed).
// In order to have this done I also needed to have the global Pixel Positioning of the
// element on screen (which explains the multiple calls for onGloballyPositioned()

/** Where the dragged card was picked up from. */
sealed interface DragSource {
    /** A card in the dungeon row, at [index]. */
    data class Room(val index: Int) : DragSource

    /** The card stored in the backpack. */
    data object Backpack : DragSource

    /** The weapon held in a hand slot (it can attack monsters in the room). */
    data class Hand(val slot: HandSlot) : DragSource
}

/** Where a dragged card can be dropped. */
sealed interface DropTarget {
    /** One of the slots around the hero (hands, hero, backpack). */
    data class Slot(val id: SlotId) : DropTarget

    /** A card in the dungeon row, at [index] (a held weapon attacks it). */
    data class RoomCell(val index: Int) : DropTarget
}

data class DragState(val card: Card, val source: DragSource, val topLeft: Offset, val size: IntSize)
