package com.example.kotlinkeep.feature.gameplay

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntSize
import com.example.emptyactivity.feature.gameplay.models.cards.Card
import kotlin.math.roundToInt

/**
 * A card that can be picked up and dragged (used by the dungeon row and the backpack).
 * It reports its own screen rectangle when the drag starts; the actual drag state is hoisted
 * to the caller through the callbacks.
 *
 * @param isDragged true while this card's floating copy is being dragged (the original is hidden)
 * @param onDragStart called with the card's top-left corner and size in pixels
 * @param onDrag called with the finger movement (pixels) since the last event
 * @param onDragEnd called when the finger lifts or if its is cancelled
 */
@Composable
internal fun DraggableCard(
    card: Card,
    isDragged: Boolean,
    onDragStart: (Offset, IntSize) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Large portion of Ai found within this part
    // This card's rectangle in screen coordinates, kept up to date by onGloballyPositioned
    var bounds by remember { mutableStateOf(Rect.Zero) }

    // pointerInput below only restarts when its card changes, so read the newest callbacks
    // through these instead of capturing the ones from the first composition
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDrag by rememberUpdatedState(onDrag)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)

    DungeonCard(
        card = card,
        modifier = modifier
            .fillMaxSize()
            .alpha(if (isDragged) 0f else 1f) // hide original while its copy floats
            .onGloballyPositioned { bounds = it.boundsInRoot() }
            .pointerInput(card) {
                detectDragGestures(
                    onDragStart = {
                        currentOnDragStart(
                            bounds.topLeft,
                            IntSize(bounds.width.roundToInt(), bounds.height.roundToInt())
                        )
                    },
                    onDrag = { change, amount ->
                        change.consume()
                        currentOnDrag(amount)
                    },
                    onDragEnd = { currentOnDragEnd() },
                    onDragCancel = { currentOnDragEnd() }
                )
            }
    )
}
