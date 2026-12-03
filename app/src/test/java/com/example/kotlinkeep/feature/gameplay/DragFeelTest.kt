package com.example.kotlinkeep.feature.gameplay

import com.example.emptyactivity.feature.gameplay.models.HandSlot
import com.example.kotlinkeep.core.model.SlotId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DragFeelTest {

    @Test
    fun theCardLeansTheWayItIsMoved() {
        assertTrue(dragTilt(10f) > 0f)
        assertTrue(dragTilt(-10f) < 0f)
        assertEquals(0f, dragTilt(0f), 0f)
    }

    @Test
    fun aFastFlickNeverLeansTooFar() {
        assertEquals(dragTilt(500f), dragTilt(10_000f), 0f)
        assertEquals(-dragTilt(500f), dragTilt(-500f), 0f)
    }

    @Test
    fun aRoomCardPulsesTheSlotsThatAcceptIt() {
        // say only the hands and the backpack take this card
        val accepted = setOf(SlotId.LEFT, SlotId.RIGHT, SlotId.BACKPACK)

        val options = validTargets(DragSource.Room(0), { _, target ->
            target is DropTarget.Slot && target.id in accepted
        })

        assertEquals(accepted.map { DropTarget.Slot(it) }.toSet(), options.toSet())
    }

    @Test
    fun aHeldWeaponPulsesTheMonstersItCanHit() {
        val options = validTargets(DragSource.Hand(HandSlot.LEFT), { _, target ->
            target is DropTarget.RoomCell && target.index in setOf(1, 3)
        })

        assertEquals(listOf(DropTarget.RoomCell(1), DropTarget.RoomCell(3)), options)
    }

    @Test
    fun aCardWithNowhereToGoPulsesNothing() {
        assertTrue(validTargets(DragSource.Backpack, { _, _ -> false }).isEmpty())
    }
}
