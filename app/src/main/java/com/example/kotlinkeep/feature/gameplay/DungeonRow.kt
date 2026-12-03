package com.example.kotlinkeep.feature.gameplay

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.emptyactivity.feature.gameplay.models.cards.Card
import com.example.kotlinkeep.core.ui.StoneDark
import com.example.kotlinkeep.core.ui.StoneLight

/**
 * Row of four board cards. Each cell is a fixed-size box, so the row keeps its
 * shape when a card is removed. Each card is a [DraggableCard] that reports its own screen
 * rectangle ( the actual drag state is hoisted to through the callbacks.)
 *
 * @param cards the room; null cells render as empty space
 * @param draggedIndex index of the card being dragged (its original is hidden), or null
 * @param onDragStart called with the card's index, the card, its top-left corner and size in pixels
 * @param onDrag called with the finger movement (pixels) since the last event
 * @param onDragEnd called when the finger lifts or if its is cancelled
 * @param highlights outline colour for each cell a held weapon is hovering over
 * @param onCellBounds receives (index, rectangle in screen pixels) whenever a cell is laid out,
 * so a weapon dragged from a hand can be dropped on a room card
 * @param hiddenIndices cells whose card is still flying in from the deck (drawn invisible)
 */
@Composable
internal fun DungeonRow(
    cards: List<Card?>,
    draggedIndex: Int?,
    onDragStart: (Int, Card, Offset, IntSize) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    highlights: Map<Int, Color> = emptyMap(),
    onCellBounds: (Int, Rect) -> Unit = { _, _ -> },
    hiddenIndices: Set<Int> = emptySet()
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(StoneLight, StoneDark)),
                RoundedCornerShape(18.dp)
            )
            .border(3.dp, Color(0xFF3D4856), RoundedCornerShape(18.dp))
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        cards.forEachIndexed { index, card ->
            val highlight = highlights[index]
            Box(
                Modifier
                    .weight(1f)
                    .aspectRatio(0.72f)
                    .onGloballyPositioned { onCellBounds(index, it.boundsInRoot()) }
                    .then(
                        if (highlight != null) {
                            Modifier.border(4.dp, highlight, RoundedCornerShape(10.dp))
                        } else {
                            Modifier
                        }
                    )
            ) {
                if (card != null) {
                    DraggableCard(
                        card = card,
                        // hidden while it's dragged, or still flying in from the deck
                        isDragged = draggedIndex == index || index in hiddenIndices,
                        onDragStart = { topLeft, size -> onDragStart(index, card, topLeft, size) },
                        onDrag = onDrag,
                        onDragEnd = onDragEnd
                    )
                }
            }
        }
    }
}
