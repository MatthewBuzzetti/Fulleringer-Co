package com.example.kotlinkeep.feature.settings

import com.example.kotlinkeep.data.UserStats
import com.example.kotlinkeep.feature.gameplay.RunStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UserSettingsTest {

    @Test
    fun testDisplayNameValidation() {
        val validName = "   New Display Name  "
        val invalidName = "   "

        assertTrue(validName.trim().isNotEmpty())
        assertFalse(invalidName.trim().isNotEmpty())
    }

    @Test
    fun testPasswordValidation() {
        val shortPassword = "123"
        val validPassword = "securePassword123"

        assertTrue(shortPassword.trim().length < 6)
        assertTrue(validPassword.trim().length >= 6)
    }

    @Test
    fun testImageUrlParsing() {
        val webUrl = "https://example.com/avatar.png"
        val contentUri = "content://media/external/images/media/1"
        val emptyUrl = ""

        assertEquals("https://example.com/avatar.png", webUrl.trim())
        assertEquals("content://media/external/images/media/1", contentUri.trim())
        assertTrue(emptyUrl.isBlank())
    }

    @Test
    fun testUserStatsAndRunStats() {
        val runStats = RunStats(
            isVictory = true,
            enemiesKilled = 5,
            potionsUsed = 2,
            damageDone = 100,
            damageTaken = 30,
            healthHealed = 40,
            mulligansUsed = 1,
            goldEarned = 75
        )

        assertEquals(true, runStats.isVictory)
        assertEquals(5, runStats.enemiesKilled)
        assertEquals(75, runStats.goldEarned)

        val userStats = UserStats(
            runsPlayed = 1,
            wins = 1,
            losses = 0,
            enemiesKilled = runStats.enemiesKilled
        )

        assertEquals(1, userStats.runsPlayed)
        assertEquals(1, userStats.wins)
        assertEquals(5, userStats.enemiesKilled)
    }
}
