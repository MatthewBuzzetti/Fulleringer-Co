package com.example.kotlinkeep.feature.gameplay

import com.example.emptyactivity.feature.gameplay.models.relics.RelicRegistry
import com.example.emptyactivity.feature.gameplay.models.relics.RelicTrigger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RelicSlotsTest {

    private val healingRelic = RelicRegistry.find("flame_sword")!!

    @Test
    fun alwaysThreeSlotsKeepingTheAdventureScreenOrder() {
        val slots = relicSlotsFor(listOf("flame_sword", null))

        assertEquals(RELIC_SLOTS, slots.size)
        assertEquals(healingRelic.name, slots[0]?.name)
        assertNull(slots[1])
        assertNull(slots[2])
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
    fun relicSlotsUseTheRelicArtworkAndDescription() {
        val slots = relicSlotsFor(listOf("flame_sword"))

        assertEquals(healingRelic.imageRes, slots[0]?.imageRes)
        assertEquals(healingRelic.description, slots[0]?.description)
    }

    @Test
    fun onlyRegisteredRelicsHaveAGameplayEffect() {
        assertEquals(
            listOf("flame_sword"),
            RelicRegistry.findAll(listOf(null, "flame_sword", "not_a_relic")).map { it.id }
        )
    }

    @Test
    fun everyTriggerHasARelicToTestIt() {
        val triggersWithARelic = RelicRegistry.allRelics.map { it.trigger }.toSet()

        org.junit.Assert.assertTrue(RelicTrigger.entries.containsAll(triggersWithARelic))
    }
}
