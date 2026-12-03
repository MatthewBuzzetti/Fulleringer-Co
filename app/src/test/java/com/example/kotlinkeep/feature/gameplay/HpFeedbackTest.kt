package com.example.kotlinkeep.feature.gameplay

import com.example.kotlinkeep.core.ui.HeartRed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HpFeedbackTest {

    @Test
    fun damageAddsARedNumberWithAMinusSign() {
        val state = HpFeedbackState(initialHp = 20)

        assertEquals(-4, state.onHpChanged(16))

        val popup = state.popups.single()
        assertEquals("-4", popup.text)
        assertEquals(HeartRed, popup.color)
        assertEquals(HeartRed, state.flashColor)
    }

    @Test
    fun healingAddsAGreenNumberWithAPlusSign() {
        val state = HpFeedbackState(initialHp = 10)

        assertEquals(3, state.onHpChanged(13))

        val popup = state.popups.single()
        assertEquals("+3", popup.text)
        assertEquals(HealGreen, popup.color)
    }

    @Test
    fun theSameHealthAddsNothing() {
        val state = HpFeedbackState(initialHp = 20)

        assertEquals(0, state.onHpChanged(20))

        assertTrue(state.popups.isEmpty())
    }

    @Test
    fun eachChangeIsMeasuredFromThePreviousOne() {
        val state = HpFeedbackState(initialHp = 20)

        state.onHpChanged(15)
        state.onHpChanged(18)

        assertEquals(listOf("-5", "+3"), state.popups.map { it.text })
        // every number gets its own id so they can float at the same time
        assertEquals(2, state.popups.map { it.id }.toSet().size)
    }

    @Test
    fun aFinishedNumberIsRemoved() {
        val state = HpFeedbackState(initialHp = 20)
        state.onHpChanged(17)

        state.remove(state.popups.single())

        assertTrue(state.popups.isEmpty())
    }
}
