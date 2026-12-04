package com.example.emptyactivity.feature.gameplay.models.relics

import com.example.kotlinkeep.R
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Locks the relic artwork mapping: every built-in relic owns a distinct picture, and relics loaded
 * from the database resolve to that same art instead of falling back to the generic chest.
 */
class RelicArtMappingTest {

    @Before
    fun resetDatabaseRelics() {
        RelicRegistry.updateFromMaps(emptyList())
    }

    @After
    fun clearDatabaseRelics() {
        RelicRegistry.updateFromMaps(emptyList())
    }

    @Test
    fun everyDefaultRelicHasItsOwnArtwork() {
        val imageResources = RelicRegistry.defaultRelics.map { it.imageRes }

        assertEquals(RelicRegistry.defaultRelics.size, imageResources.distinct().size)
        assertTrue(imageResources.none { it == R.drawable.relic_unknown })
    }

    @Test
    fun databaseRelicWithADefaultIdUsesThatRelicsArtwork() {
        RelicRegistry.updateFromMaps(listOf(mapOf("id" to "blood_chalice")))

        val relic = RelicRegistry.find("blood_chalice")

        assertEquals(R.drawable.relic_blood_chalice, relic?.imageRes)
    }

    @Test
    fun databaseRelicWithALegacyArtworkNameKeepsThatArtwork() {
        RelicRegistry.updateFromMaps(
            listOf(mapOf("id" to "legacy_chalice", "imageName" to "relic_golden_chalice"))
        )

        val relic = RelicRegistry.find("legacy_chalice")

        assertEquals(R.drawable.relic_golden_chalice, relic?.imageRes)
    }

    @Test
    fun databaseRelicWithAnUnknownArtworkNameFallsBackToTheChest() {
        RelicRegistry.updateFromMaps(
            listOf(mapOf("id" to "mystery_relic", "imageName" to "does_not_exist"))
        )

        val relic = RelicRegistry.find("mystery_relic")

        assertEquals(R.drawable.relic_unknown, relic?.imageRes)
    }
}
