package com.example.kotlinkeep.feature.gameplay

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import com.example.emptyactivity.feature.gameplay.models.cards.Card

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
}

data class DragState(val card: Card, val source: DragSource, val topLeft: Offset, val size: IntSize)
