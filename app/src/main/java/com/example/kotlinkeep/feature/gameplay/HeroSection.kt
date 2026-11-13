package com.example.kotlinkeep.feature.gameplay

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.emptyactivity.feature.gameplay.models.cards.Card
import com.example.kotlinkeep.core.model.SlotId

/**
 * The hero area: a Row of left slot, hero card and right slot, with the backpack slot centred
 * underneath. Each slot reports its screen rectangle through onSlotBounds the MainGameScreen
 * can work out where a card was put.
 *
 * @param heroName current text of the name field (its hoisted)
 * @param onHeroNameChange called as the user types
 * @param leftHand card held in the left slot, or null
 * @param rightHand card held in the right slot, or null
 * @param backpack card stored in the backpack, or null; it can be dragged out into a hand
 * @param isBackpackDragged true while the backpack card's floating copy is being dragged
 * @param onBackpackDragStart called with the backpack card, its top-left corner and size in pixels
 * @param onDrag called with the finger movement while the backpack card is dragged
 * @param onDragEnd called when the backpack card is released
 * @param highlights outline colour for each slot a dragged card is hovering over
 * @param onSlotBounds receives (slot, rectangle in screen pixels) whenever a slot is laid out
 */

@Composable
internal fun HeroSection(
    hp: Int,
    maxHp: Int,
    heroName: String,
    onHeroNameChange: (String) -> Unit,
    leftHand: Card?,
    rightHand: Card?,
    backpack: Card?,
    isBackpackDragged: Boolean,
    onBackpackDragStart: (Card, Offset, IntSize) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    highlights: Map<SlotId, Color>,
    onSlotBounds: (SlotId, Rect) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // AI: onGloballyPositioned comes BEFORE rotate so we record the unrotated rectangle
            EmptySlot(
                emoji = "🧤",
                content = leftHand,
                highlight = highlights[SlotId.LEFT],
                modifier = Modifier
                    .weight(1f)
                    .onGloballyPositioned { onSlotBounds(SlotId.LEFT, it.boundsInRoot()) } // Ai

            )
            HeroCard(
                hp = hp,
                maxHp = maxHp,
                heroName = heroName,
                onHeroNameChange = onHeroNameChange,
                highlight = highlights[SlotId.HERO],
                modifier = Modifier
                    .weight(1.1f)
                    .onGloballyPositioned { onSlotBounds(SlotId.HERO, it.boundsInRoot()) } // ai
            )
            EmptySlot(
                emoji = "🧤",
                content = rightHand,
                highlight = highlights[SlotId.RIGHT],
                modifier = Modifier
                    .weight(1f)
                    .onGloballyPositioned { onSlotBounds(SlotId.RIGHT, it.boundsInRoot()) } // ai

            )
        }

        // Backpack slot under the hero. weight(fill = false) + aspectRatio lets it shrink to the
        // space that's left on smaller screens instead of being cut off.
        Box(
            modifier = Modifier
                .padding(top = 12.dp)
                .weight(1f, fill = false)
                .fillMaxWidth(0.28f)
                .aspectRatio(0.72f)
                .onGloballyPositioned { onSlotBounds(SlotId.BACKPACK, it.boundsInRoot()) }
        ) {
            EmptySlot(
                emoji = "🎒",
                highlight = highlights[SlotId.BACKPACK],
                modifier = Modifier.fillMaxSize()
            )
            if (backpack != null) {
                // inset a little so the slot's outline stays visible around the card
                DraggableCard(
                    card = backpack,
                    isDragged = isBackpackDragged,
                    onDragStart = { topLeft, size -> onBackpackDragStart(backpack, topLeft, size) },
                    onDrag = onDrag,
                    onDragEnd = onDragEnd,
                    modifier = Modifier.padding(4.dp)
                )
            }
        }
    }
}
