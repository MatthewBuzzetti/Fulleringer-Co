package com.example.emptyactivity.logic

import com.example.emptyactivity.model.CardKind
import com.example.emptyactivity.model.DungeonCardUi
import com.example.emptyactivity.model.SlotId

/**
 * Decides whether card may be dropped on a slot.
 * (left or right), and only if that slot is empty (monsters can only be placed on hero cards.
 */
internal fun canDrop(card: DungeonCardUi, slot: SlotId, slotOccupied: Boolean): Boolean =
    when (card.kind) {
        CardKind.MONSTER -> slot == SlotId.HERO
        else -> (slot == SlotId.LEFT || slot == SlotId.RIGHT) && !slotOccupied
    }
