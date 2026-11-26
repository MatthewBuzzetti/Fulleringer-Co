package com.example.kotlinkeep.feature.gameplay

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.emptyactivity.feature.gameplay.models.HandSlot
import com.example.emptyactivity.feature.gameplay.models.cards.Card
import com.example.emptyactivity.feature.gameplay.models.cards.Weapon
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
 * @param draggedHand the hand whose weapon's floating copy is being dragged, or null
 * @param onHandDragStart called with the hand, its weapon, its top-left corner and size in pixels
 * @param onDrag called with the finger movement while the backpack card or a weapon is dragged
 * @param onDragEnd called when the backpack card or a weapon is released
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
    draggedHand: HandSlot?,
    onHandDragStart: (HandSlot, Card, Offset, IntSize) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    highlights: Map<SlotId, Color>,
    onSlotBounds: (SlotId, Rect) -> Unit,
    modifier: Modifier = Modifier
) {
    // The cards are sized from BOTH the width and the height that's left, so on short phones the
    // hands, hero and backpack shrink to fit instead of overlapping (they used to be sized from
    // the width only).
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        // hero card height if the three cards fill the width (hands 1 : hero HERO_SCALE : hands 1)
        val heroWidthFromWidth = (maxWidth - SLOT_GAP * 2) * (HERO_SCALE / (2 + HERO_SCALE))
        val heroHeightFromWidth = heroWidthFromWidth / CARD_RATIO
        // hero row + gap + backpack must also fit in the height that's left
        val heroHeight = if (constraints.hasBoundedHeight) {
            val heroHeightFromHeight = (maxHeight - BACKPACK_GAP) / (1f + BACKPACK_SCALE / HERO_SCALE)
            minOf(heroHeightFromWidth, heroHeightFromHeight)
        } else {
            heroHeightFromWidth
        }
        val handHeight = heroHeight / HERO_SCALE
        val backpackHeight = handHeight * BACKPACK_SCALE

        HeroArea(
            heroHeight = heroHeight,
            handHeight = handHeight,
            backpackHeight = backpackHeight,
            hp = hp,
            maxHp = maxHp,
            heroName = heroName,
            onHeroNameChange = onHeroNameChange,
            leftHand = leftHand,
            rightHand = rightHand,
            backpack = backpack,
            isBackpackDragged = isBackpackDragged,
            onBackpackDragStart = onBackpackDragStart,
            draggedHand = draggedHand,
            onHandDragStart = onHandDragStart,
            onDrag = onDrag,
            onDragEnd = onDragEnd,
            highlights = highlights,
            onSlotBounds = onSlotBounds
        )
    }
}

private val SLOT_GAP = 10.dp // space between the hands and the hero
private val BACKPACK_GAP = 12.dp // space above the backpack
private const val CARD_RATIO = 0.72f // width / height of every card and slot
private const val HERO_SCALE = 1.1f // the hero card is this much bigger than a hand slot
private const val BACKPACK_SCALE = 0.9f // the backpack slot is this much smaller than a hand slot

/** The hero area laid out with card heights already worked out by [HeroSection]. */
@Composable
private fun HeroArea(
    heroHeight: Dp,
    handHeight: Dp,
    backpackHeight: Dp,
    hp: Int,
    maxHp: Int,
    heroName: String,
    onHeroNameChange: (String) -> Unit,
    leftHand: Card?,
    rightHand: Card?,
    backpack: Card?,
    isBackpackDragged: Boolean,
    onBackpackDragStart: (Card, Offset, IntSize) -> Unit,
    draggedHand: HandSlot?,
    onHandDragStart: (HandSlot, Card, Offset, IntSize) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    highlights: Map<SlotId, Color>,
    onSlotBounds: (SlotId, Rect) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(SLOT_GAP, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // AI: onGloballyPositioned comes BEFORE rotate so we record the unrotated rectangle
            HandSlotView(
                card = leftHand,
                isDragged = draggedHand == HandSlot.LEFT,
                onDragStart = { card, topLeft, size -> onHandDragStart(HandSlot.LEFT, card, topLeft, size) },
                onDrag = onDrag,
                onDragEnd = onDragEnd,
                highlight = highlights[SlotId.LEFT],
                modifier = Modifier
                    .size(width = handHeight * CARD_RATIO, height = handHeight)
                    .onGloballyPositioned { onSlotBounds(SlotId.LEFT, it.boundsInRoot()) } // Ai
            )
            HeroCard(
                hp = hp,
                maxHp = maxHp,
                heroName = heroName,
                onHeroNameChange = onHeroNameChange,
                highlight = highlights[SlotId.HERO],
                modifier = Modifier
                    .size(width = heroHeight * CARD_RATIO, height = heroHeight)
                    .onGloballyPositioned { onSlotBounds(SlotId.HERO, it.boundsInRoot()) } // ai
            )
            HandSlotView(
                card = rightHand,
                isDragged = draggedHand == HandSlot.RIGHT,
                onDragStart = { card, topLeft, size -> onHandDragStart(HandSlot.RIGHT, card, topLeft, size) },
                onDrag = onDrag,
                onDragEnd = onDragEnd,
                highlight = highlights[SlotId.RIGHT],
                modifier = Modifier
                    .size(width = handHeight * CARD_RATIO, height = handHeight)
                    .onGloballyPositioned { onSlotBounds(SlotId.RIGHT, it.boundsInRoot()) } // ai
            )
        }

        // Backpack slot under the hero
        Box(
            modifier = Modifier
                .padding(top = BACKPACK_GAP)
                .size(width = backpackHeight * CARD_RATIO, height = backpackHeight)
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

/**
 * One hand slot. A held weapon can be picked up and dragged onto a monster in the room to attack
 * it; anything else in the hand (a shield, an empty potion bottle) just sits there.
 *
 * @param card the card held in this hand, or null if it's empty
 * @param isDragged true while this hand's weapon is being dragged (the original is hidden)
 * @param onDragStart called with the weapon, its top-left corner and size in pixels
 * @param highlight outline colour while a card hovers over this slot, or null
 */
@Composable
private fun HandSlotView(
    card: Card?,
    isDragged: Boolean,
    onDragStart: (Card, Offset, IntSize) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    highlight: Color?,
    modifier: Modifier = Modifier
) {
    if (card !is Weapon) {
        EmptySlot(emoji = "🧤", content = card, highlight = highlight, modifier = modifier)
        return
    }

    Box(modifier = modifier.aspectRatio(0.72f)) {
        EmptySlot(emoji = "🧤", highlight = highlight, modifier = Modifier.fillMaxSize())
        DraggableCard(
            card = card,
            isDragged = isDragged,
            onDragStart = { topLeft, size -> onDragStart(card, topLeft, size) },
            onDrag = onDrag,
            onDragEnd = onDragEnd
        )
    }
}
