package com.example.kotlinkeep.feature.gameplay

import com.example.emptyactivity.feature.gameplay.models.relics.RelicRegistry
import com.example.kotlinkeep.data.FakeShopRelics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RelicSlotsTest {

    @Test
    fun alwaysThreeSlotsKeepingTheAdventureScreenOrder() {
        val slots = relicSlotsFor(listOf("lucky_coin", null, "smoke_bomb"))

        assertEquals(RELIC_SLOTS, slots.size)
        assertEquals("Lucky Coin", slots[0]?.name)
        assertNull(slots[1])
        assertEquals("Smoke Bomb", slots[2]?.name)
        assertEquals(FakeShopRelics.artForId("smoke_bomb"), slots[2]?.imageRes)
    }

    @Test
    fun noRelicsPickedGivesThreeEmptySlots() {
        val slots = relicSlotsFor(emptyList())

        assertEquals(listOf(null, null, null), slots)
    }

    @Test
    fun unknownIdsAreShownAsEmptySlots() {
        val slots = relicSlotsFor(listOf("not_a_relic"))

        assertNull(slots[0])
    }

    @Test
    fun shopRelicsWithoutAnEffectHaveNoDescription() {
        assertNull(relicSlotsFor(listOf("lucky_coin"))[0]?.description)
    }

    @Test
    fun relicsWithAGameplayEffectAreHookedUpAndDescribed() {
        val slots = relicSlotsFor(listOf("healing_relic"))

        assertEquals(RelicRegistry.find("healing_relic")?.description, slots[0]?.description)
        assertEquals(
            listOf("healing_relic"),
            RelicRegistry.findAll(listOf(null, "healing_relic", "lucky_coin")).map { it.id }
        )
    }
}
