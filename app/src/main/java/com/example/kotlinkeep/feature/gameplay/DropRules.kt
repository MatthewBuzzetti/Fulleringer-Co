package com.example.kotlinkeep.feature.gameplay

import com.example.kotlinkeep.core.model.CardKind
import com.example.kotlinkeep.core.model.DungeonCardUi
import com.example.kotlinkeep.core.model.SlotId

/**
 * Decides whether card may be dropped on a slot.
 * (left or right), and only if that slot is empty (monsters can only be placed on hero cards.
 */
internal fun canDrop(card: DungeonCardUi, slot: SlotId, slotOccupied: Boolean): Boolean =
    when (card.kind) {
        CardKind.MONSTER -> slot == SlotId.HERO
        else -> (slot == SlotId.LEFT || slot == SlotId.RIGHT) && !slotOccupied
    }
