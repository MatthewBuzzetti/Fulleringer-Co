package com.example.kotlinkeep.feature.gameplay

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.emptyactivity.feature.gameplay.models.cards.Card
import com.example.kotlinkeep.core.ui.StoneDark
import com.example.kotlinkeep.core.ui.StoneLight
import kotlin.math.roundToInt

/**
 * Row of four board cards. Each cell is a fixed-size box, so the row keeps its
 * shape when a card is removed. Each card detects drag gestures and reports its own screen
 * rectangle ( the actual drag state is hoisted to through the callbacks.)
 *
 * @param cards the room; null cells render as empty space
 * @param draggedIndex index of the card being dragged (its original is hidden), or null
 * @param onDragStart called with the card's index, the card, its top-left corner and size in pixels
 * @param onDrag called with the finger movement (pixels) since the last event
 * @param onDragEnd called when the finger lifts or if its is cancelled
 */
@Composable
internal fun DungeonRow(
    cards: List<Card?>,
    draggedIndex: Int?,
    onDragStart: (Int, Card, Offset, IntSize) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit
) {
    // pointerInput below only restarts when its card changes, so read the newest callbacks
    // through these instead of capturing the ones from the first composition
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDrag by rememberUpdatedState(onDrag)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)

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
            Box(
                Modifier
                    .weight(1f)
                    .aspectRatio(0.72f)
            ) {
                // Large portion of Ai found within this part
                if (card != null) {
                    // This card's rectangle in screen coordinates, kept up to date by onGloballyPositioned
                    var bounds by remember { mutableStateOf(Rect.Zero) }
                    DungeonCard(
                        card = card,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(if (draggedIndex == index) 0f else 1f) // hide original while its copy floats
                            .onGloballyPositioned { bounds = it.boundsInRoot() }
                            .pointerInput(card, index) {
                                detectDragGestures(
                                    onDragStart = {
                                        currentOnDragStart(
                                            index,
                                            card,
                                            bounds.topLeft,
                                            IntSize(
                                                bounds.width.roundToInt(),
                                                bounds.height.roundToInt()
                                            )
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
            }
        }
    }
}
