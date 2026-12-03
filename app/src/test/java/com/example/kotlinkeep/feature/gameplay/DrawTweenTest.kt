package com.example.kotlinkeep.feature.gameplay

import com.example.emptyactivity.feature.gameplay.models.cards.Card
import com.example.emptyactivity.feature.gameplay.models.cards.Monster
import com.example.emptyactivity.feature.gameplay.models.cards.Potion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DrawTweenTest {

    private fun monster(id: String, value: Int = 4) = Monster(id, "Goblin", "", value)
    private fun potion(id: String) = Potion(id, "Tonic", "", 2)

    @Test
    fun theFirstDealIsAllNew() {
        val room: List<Card?> = listOf(monster("a"), monster("b"), potion("c"), potion("d"))

        assertEquals(listOf(0, 1, 2, 3), newlyDrawn(emptyList(), room))
    }

    @Test
    fun aRefillOnlyCountsTheCardsThatWereNotThere() {
        val leftover = monster("a")
        val before: List<Card?> = listOf(leftover, null, null, null)
        val after: List<Card?> = listOf(leftover, monster("e"), potion("f"), potion("g"))

        assertEquals(listOf(1, 2, 3), newlyDrawn(before, after))
    }

    @Test
    fun aWeakenedMonsterIsNotANewCard() {
        val before: List<Card?> = listOf(monster("a", value = 6), null, potion("c"), null)
        val after: List<Card?> = listOf(monster("a", value = 2), null, potion("c"), null)

        assertTrue(newlyDrawn(before, after).isEmpty())
    }

    @Test
    fun cardsLeavingTheRowAreNotNew() {
        val before: List<Card?> = listOf(monster("a"), monster("b"), potion("c"), potion("d"))
        val after: List<Card?> = listOf(monster("a"), null, potion("c"), null)

        assertTrue(newlyDrawn(before, after).isEmpty())
    }

    @Test
    fun drawnCardsLeaveTheDeckOneAfterAnother() {
        val flights = DrawFlights()

        val inAir = flights.sync(listOf(monster("a"), null, potion("c"), monster("d")))

        assertEquals(listOf(0, 2, 3), inAir.map { it.index })
        // each card waits a bit longer than the one before it
        val delays = inAir.map { it.delayMillis }
        assertEquals(delays.sorted(), delays)
        assertEquals(3, delays.toSet().size)
    }

    @Test
    fun theSameRoomStartsNoNewFlights() {
        val flights = DrawFlights()
        val room: List<Card?> = listOf(monster("a"), null, null, null)

        flights.sync(room)
        val again = flights.sync(room)

        assertEquals(1, again.size)
    }

    @Test
    fun aLandedCardIsNoLongerInTheAir() {
        val flights = DrawFlights()
        val room: List<Card?> = listOf(monster("a"), potion("b"), null, null)
        val first = flights.sync(room).first()

        flights.land(first)

        assertEquals(listOf(1), flights.sync(room).map { it.index })
    }
}
