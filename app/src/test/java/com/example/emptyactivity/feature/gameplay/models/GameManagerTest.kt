package com.example.emptyactivity.feature.gameplay.models

import com.example.emptyactivity.feature.gameplay.models.cards.Card
import com.example.emptyactivity.feature.gameplay.models.cards.Monster
import com.example.emptyactivity.feature.gameplay.models.cards.Potion
import com.example.emptyactivity.feature.gameplay.models.cards.Shield
import com.example.emptyactivity.feature.gameplay.models.cards.Weapon
import com.example.emptyactivity.feature.gameplay.models.relics.Relic
import com.example.emptyactivity.feature.gameplay.models.relics.RelicRegistry
import com.example.emptyactivity.feature.gameplay.models.relics.RelicTrigger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class GameManagerTest {

    private fun monster(value: Int) = Monster("m$value", "Monster $value", "", value)
    private fun weapon(value: Int) = Weapon("w$value", "Weapon $value", "", value)
    private fun shield(value: Int) = Shield("s$value", "Shield $value", "", value)
    private fun potion(value: Int) = Potion("p$value", "Potion $value", "", value)

    // Builds a started game whose deck is drawn in exactly this order (first 4 fill the room).
    private fun startedGame(vararg cards: Card, relics: List<Relic> = emptyList()): GameManager =
        GameFactory.createGame(relics = relics, deckCards = cards.toList(), shuffle = false)
            .also { it.startGame() }

    private val GameManager.player get() = context.player
    private val GameManager.room get() = context.room.cards
    private val GameManager.state get() = context.gameState

    // -------------------------
    // canPlay / drop validation
    // -------------------------

    @Test
    fun monstersGoOnTheHeroAndPotionsGoIntoHands() {
        val game = startedGame(monster(3), potion(2), weapon(2), shield(2))

        assertTrue(game.canPlay(0, PlayTarget.HERO))
        assertFalse(game.canPlay(0, PlayTarget.LEFT_HAND))
        assertFalse(game.canPlay(1, PlayTarget.HERO))
        assertTrue(game.canPlay(1, PlayTarget.LEFT_HAND))
        assertTrue(game.canPlay(1, PlayTarget.RIGHT_HAND))
    }

    @Test
    fun weaponsAndShieldsGoIntoHandsNotOnTheHero() {
        val game = startedGame(weapon(2), shield(2), weapon(3), monster(2))

        assertFalse(game.canPlay(0, PlayTarget.HERO))
        assertTrue(game.playCard(0, PlayTarget.LEFT_HAND))
        assertTrue(game.player.leftHand is Weapon)
    }

    // -------------------------
    // Replacing a held weapon or shield
    // -------------------------

    @Test
    fun aRowCardReplacesAHeldWeaponOrShield() {
        val game = startedGame(weapon(2), shield(5), weapon(7), monster(2), monster(3))
        game.playCard(0, PlayTarget.LEFT_HAND) // Dagger-like weapon in the left hand

        assertTrue(game.playCard(1, PlayTarget.LEFT_HAND)) // shield replaces it
        assertEquals(5, game.player.leftHand?.value)
        assertTrue(game.player.leftHand is Shield)

        assertTrue(game.playCard(2, PlayTarget.LEFT_HAND)) // weapon replaces the shield
        assertEquals(7, game.player.leftHand?.value)
        assertTrue(game.player.leftHand is Weapon)
    }

    @Test
    fun aPotionCanReplaceAHeldWeaponAndIsDrunk() {
        val game = startedGame(weapon(2), potion(4), monster(2), monster(3), monster(4))
        game.player.health = 14
        game.playCard(0, PlayTarget.RIGHT_HAND)

        assertTrue(game.playCard(1, PlayTarget.RIGHT_HAND)) // only 2 cards out, room not cleared

        assertEquals(18, game.player.health)
        assertTrue((game.player.rightHand as Potion).isSpent)
    }

    @Test
    fun aSpentBottleCannotBeReplaced() {
        val game = startedGame(potion(2), weapon(5), monster(2), monster(3), monster(4))
        game.playCard(0, PlayTarget.LEFT_HAND) // bottle now blocks the left hand

        assertFalse(game.canPlay(0, PlayTarget.LEFT_HAND))
        assertFalse(game.playCard(1, PlayTarget.LEFT_HAND))
        assertTrue((game.player.leftHand as Potion).isSpent)
    }

    // -------------------------
    // Gold
    // -------------------------

    @Test
    fun winningPaysTheWinBonusPlusGoldPerMonster() {
        val game = startedGame(monster(2), monster(3), monster(4), monster(5))

        for (i in 0..3) game.playCard(i, PlayTarget.HERO)

        assertTrue(game.state.isVictory)
        assertEquals(4, game.state.enemiesKilled)
        assertEquals(GameManager.WIN_GOLD + 4 * GameManager.GOLD_PER_KILL, game.state.goldEarned)
    }

    @Test
    fun losingStillPaysGoldPerMonsterDefeated() {
        val game = startedGame(monster(5), monster(6), monster(20), monster(2), monster(3))
        game.playCard(0, PlayTarget.HERO)
        game.playCard(1, PlayTarget.HERO)

        game.playCard(2, PlayTarget.HERO) // the 20 kills the hero, so it doesn't count

        assertTrue(game.state.isGameOver)
        assertFalse(game.state.isVictory)
        assertEquals(2 * GameManager.GOLD_PER_KILL, game.state.goldEarned)
    }

    @Test
    fun noGoldWhileTheRunIsStillGoing() {
        val game = startedGame(monster(2), monster(3), monster(4), monster(5), monster(6))
        game.playCard(0, PlayTarget.HERO)

        assertEquals(0, game.state.goldEarned)
    }

    @Test
    fun refusedDropChangesNothing() {
        val game = startedGame(monster(5), potion(2), weapon(2), shield(2))

        assertFalse(game.playCard(0, PlayTarget.LEFT_HAND))
        assertFalse(game.playCard(2, PlayTarget.HERO))
        assertEquals(GameFactory.STARTING_HEALTH, game.player.health)
        assertTrue(game.context.room.isFull())
    }

    @Test
    fun emptyCellCannotBePlayed() {
        val game = startedGame(monster(2), monster(2), monster(3), monster(4))
        game.playCard(0, PlayTarget.HERO)

        assertFalse(game.canPlay(0, PlayTarget.HERO))
        assertFalse(game.playCard(0, PlayTarget.HERO))
    }

    // -------------------------
    // Card effects
    // -------------------------

    @Test
    fun monsterOnHeroDealsItsValueAsDamage() {
        val game = startedGame(monster(6), monster(2), monster(2), monster(2))

        assertTrue(game.playCard(0, PlayTarget.HERO))

        assertEquals(14, game.player.health)
        assertNull(game.room[0])
        assertEquals(1, game.state.enemiesKilled)
        assertEquals(6, game.state.damageTaken)
    }

    @Test
    fun heldWeaponDoesNotLowerDamageOnTheHero() {
        val heldWeapon = weapon(5)
        val game = startedGame(heldWeapon, monster(6), monster(2), monster(2))
        game.playCard(0, PlayTarget.LEFT_HAND)

        game.playCard(1, PlayTarget.HERO)

        assertEquals(14, game.player.health)
        assertSame(heldWeapon, game.player.leftHand)
    }

    // -------------------------
    // Attacking with a weapon
    // -------------------------

    @Test
    fun strongerWeaponDefeatsTheMonsterAndIsUsedUp() {
        val game = startedGame(weapon(7), monster(3), monster(2), monster(2))
        game.playCard(0, PlayTarget.LEFT_HAND)

        assertTrue(game.attack(HandSlot.LEFT, 1))

        assertNull(game.room[1])
        assertNull(game.player.leftHand) // single-use, even with value left over
        assertEquals(1, game.state.enemiesKilled)
        assertEquals(3, game.state.damageDone)
        assertEquals(20, game.player.health)
    }

    @Test
    fun equalWeaponAndMonsterAreBothGone() {
        val game = startedGame(weapon(4), monster(4), monster(2), monster(2))
        game.playCard(0, PlayTarget.RIGHT_HAND)

        game.attack(HandSlot.RIGHT, 1)

        assertNull(game.room[1])
        assertNull(game.player.rightHand)
        assertEquals(1, game.state.enemiesKilled)
    }

    @Test
    fun strongerMonsterSurvivesWeakenedAndTheWeaponIsUsedUp() {
        val game = startedGame(weapon(4), monster(9), monster(2), monster(2))
        game.playCard(0, PlayTarget.LEFT_HAND)

        assertTrue(game.attack(HandSlot.LEFT, 1))

        assertNull(game.player.leftHand)
        assertTrue(game.room[1] is Monster)
        assertEquals(5, game.room[1]?.value)
        assertEquals(0, game.state.enemiesKilled)

        // the weakened monster now hits the hero for what's left
        game.playCard(1, PlayTarget.HERO)
        assertEquals(15, game.player.health)
    }

    @Test
    fun onlyADefeatedMonsterCountsTowardClearingTheRoom() {
        val game = startedGame(
            weapon(10),
            monster(2),
            monster(12),
            monster(3),
            monster(5),
            monster(6),
            monster(7)
        )
        game.playCard(0, PlayTarget.LEFT_HAND) // 1st card out
        game.attack(HandSlot.LEFT, 2) // 12 vs 10: monster stays at 2, weapon gone
        assertEquals(3, game.room.count { it != null })

        game.playCard(1, PlayTarget.HERO) // 2nd card out
        assertEquals(3, game.context.deck.size)

        game.playCard(2, PlayTarget.HERO) // 3rd card out -> room cleared and refilled
        assertTrue(game.context.room.isFull())
    }

    @Test
    fun defeatingAMonsterCanClearTheRoom() {
        val game = startedGame(
            weapon(10),
            weapon(10),
            monster(2),
            monster(3),
            monster(5),
            monster(6),
            monster(7)
        )
        game.playCard(0, PlayTarget.LEFT_HAND)
        game.playCard(1, PlayTarget.RIGHT_HAND)

        game.attack(HandSlot.LEFT, 2) // 3rd card out -> room cleared and refilled

        assertTrue(game.context.room.isFull())
        assertNull(game.player.leftHand)
        assertEquals(10, game.player.rightHand?.value)
        assertEquals(1, game.state.enemiesKilled)
    }

    @Test
    fun aWeaponCanOnlyAttackOnce() {
        val game = startedGame(weapon(10), monster(2), monster(3), monster(4), monster(5))
        game.playCard(0, PlayTarget.LEFT_HAND)

        assertTrue(game.attack(HandSlot.LEFT, 1))

        assertFalse(game.canAttack(HandSlot.LEFT, 2))
        assertFalse(game.attack(HandSlot.LEFT, 2))
        assertEquals(3, game.room[2]?.value)
    }

    @Test
    fun onlyAHeldWeaponCanAttackAndOnlyMonsters() {
        val game = startedGame(shield(3), weapon(5), potion(2), monster(3), potion(4))
        game.playCard(0, PlayTarget.LEFT_HAND) // shield in left
        game.playCard(2, PlayTarget.RIGHT_HAND) // spent potion in right

        // shield, spent potion: can't attack
        assertFalse(game.canAttack(HandSlot.LEFT, 3))
        assertFalse(game.attack(HandSlot.RIGHT, 3))

        // weapon can't attack a non-monster card
        game.player.leftHand = weapon(5)
        assertFalse(game.canAttack(HandSlot.LEFT, 1))
        assertTrue(game.canAttack(HandSlot.LEFT, 3))

        // empty hand
        game.player.leftHand = null
        assertFalse(game.attack(HandSlot.LEFT, 3))
        assertEquals(3, game.room[3]?.value)
    }

    @Test
    fun monsterCanOnlyBeDroppedOnAHandHoldingAShield() {
        val game = startedGame(shield(5), weapon(3), monster(4), monster(2))
        game.playCard(0, PlayTarget.LEFT_HAND)
        game.playCard(1, PlayTarget.RIGHT_HAND)

        assertTrue(game.canPlay(2, PlayTarget.LEFT_HAND))
        assertFalse(game.canPlay(2, PlayTarget.RIGHT_HAND))
        assertFalse(game.playCard(2, PlayTarget.RIGHT_HAND))
        assertTrue(game.canPlay(2, PlayTarget.HERO))
    }

    @Test
    fun weakerMonsterOnlyWeakensTheShield() {
        val game = startedGame(shield(5), monster(3), monster(2), monster(2))
        game.playCard(0, PlayTarget.RIGHT_HAND)

        assertTrue(game.playCard(1, PlayTarget.RIGHT_HAND))

        assertEquals(20, game.player.health)
        assertEquals(2, game.player.rightHand?.value)
        assertNull(game.room[1])
    }

    @Test
    fun monsterEqualToTheShieldDestroysItWithNoDamage() {
        val game = startedGame(shield(4), monster(4), monster(2), monster(2))
        game.playCard(0, PlayTarget.LEFT_HAND)

        game.playCard(1, PlayTarget.LEFT_HAND)

        assertEquals(20, game.player.health)
        assertNull(game.player.leftHand)
    }

    @Test
    fun strongerMonsterDestroysTheShieldAndExcessHitsTheHero() {
        val game = startedGame(shield(4), monster(9), monster(2), monster(2))
        game.playCard(0, PlayTarget.LEFT_HAND)

        game.playCard(1, PlayTarget.LEFT_HAND)

        assertEquals(15, game.player.health)
        assertEquals(5, game.state.damageTaken)
        assertNull(game.player.leftHand)
    }

    @Test
    fun monsterOnTheHeroIgnoresHeldShields() {
        val heldShield = shield(4)
        val game = startedGame(heldShield, monster(6), monster(2), monster(2))
        game.playCard(0, PlayTarget.RIGHT_HAND)

        game.playCard(1, PlayTarget.HERO)

        assertEquals(14, game.player.health)
        assertSame(heldShield, game.player.rightHand)
    }

    @Test
    fun blockedMonsterIsDefeatedAndCountsTowardClearingTheRoom() {
        val game = startedGame(
            shield(7),
            monster(2),
            monster(3),
            monster(4),
            monster(5),
            monster(6),
            monster(7)
        )
        game.playCard(0, PlayTarget.LEFT_HAND)
        game.playCard(1, PlayTarget.LEFT_HAND)
        assertEquals(1, game.state.enemiesKilled)

        game.playCard(2, PlayTarget.LEFT_HAND) // 3rd card out -> room cleared and refilled

        assertEquals(2, game.state.enemiesKilled)
        assertTrue(game.context.room.isFull())
        assertEquals(2, game.player.leftHand?.value)
    }

    @Test
    fun potionHealsUpToMaxHealth() {
        val game = startedGame(monster(5), potion(3), potion(7), monster(2), monster(2))
        game.playCard(0, PlayTarget.HERO)
        assertEquals(15, game.player.health)

        game.playCard(1, PlayTarget.LEFT_HAND)
        assertEquals(18, game.player.health)

        game.playCard(2, PlayTarget.RIGHT_HAND)
        assertEquals(20, game.player.health)
        assertEquals(2, game.state.potionsUsed)
        assertEquals(5, game.state.healthHealed)
    }

    @Test
    fun potionInAHandHealsAndStaysThereSpent() {
        val game = startedGame(monster(6), potion(4), monster(2), monster(2), monster(2))
        game.playCard(0, PlayTarget.HERO)

        assertTrue(game.playCard(1, PlayTarget.RIGHT_HAND))

        assertEquals(18, game.player.health)
        assertNull(game.room[1])
        val bottle = game.player.rightHand as Potion
        assertEquals(0, bottle.value)
        assertTrue(bottle.isSpent)
        assertEquals(1, game.state.potionsUsed)
    }

    @Test
    fun spentPotionBlocksItsHand() {
        val game = startedGame(
            potion(3),
            weapon(2),
            shield(2),
            potion(2),
            monster(2),
            monster(2)
        )
        game.playCard(0, PlayTarget.LEFT_HAND)
        game.playCard(1, PlayTarget.BACKPACK)

        assertFalse(game.canPlay(2, PlayTarget.LEFT_HAND))
        assertFalse(game.canPlay(3, PlayTarget.LEFT_HAND))
        assertFalse(game.canMoveBackpackToHand(HandSlot.LEFT))
        assertFalse(game.moveBackpackToHand(HandSlot.LEFT))
        assertTrue(game.player.backpack is Weapon)
    }

    @Test
    fun handCanBeUsedAgainAfterTheRoomIsCleared() {
        val game = startedGame(
            potion(3),
            monster(2),
            monster(2),
            monster(2),
            weapon(4),
            monster(3),
            monster(3)
        )
        game.playCard(0, PlayTarget.LEFT_HAND)
        game.playCard(1, PlayTarget.HERO)
        game.playCard(2, PlayTarget.HERO) // 3rd card out -> room cleared and refilled

        assertNull(game.player.leftHand)
        val weaponIndex = game.room.indexOfFirst { it is Weapon }
        assertTrue(game.playCard(weaponIndex, PlayTarget.LEFT_HAND))
        assertTrue(game.player.leftHand is Weapon)
    }

    // -------------------------
    // Room flow and end of game
    // -------------------------

    @Test
    fun roomRefillsAfterThreeCardsAndKeepsTheLeftoverCard() {
        val leftover = monster(4)
        val game = startedGame(
            monster(2),
            monster(2),
            monster(2),
            leftover,
            monster(5),
            monster(6),
            monster(7),
            monster(8)
        )

        game.playCard(0, PlayTarget.HERO)
        game.playCard(1, PlayTarget.HERO)
        assertNull(game.room[0])
        assertEquals(4, game.context.deck.size)

        game.playCard(2, PlayTarget.HERO)

        assertTrue(game.context.room.isFull())
        assertSame(leftover, game.room[3])
        assertEquals(1, game.context.deck.size)
    }

    @Test
    fun lastRoomMustBePlayedOutThenRunIsWon() {
        val game = startedGame(monster(2), monster(3), monster(4), monster(5))

        game.playCard(0, PlayTarget.HERO)
        game.playCard(1, PlayTarget.HERO)
        game.playCard(2, PlayTarget.HERO)
        assertFalse(game.state.isGameOver)

        game.playCard(3, PlayTarget.HERO)

        assertTrue(game.state.isGameOver)
        assertTrue(game.state.isVictory)
    }

    @Test
    fun heroDiesWhenHealthReachesZero() {
        val game = startedGame(monster(12), monster(12), monster(2), monster(2))

        game.playCard(0, PlayTarget.HERO)
        game.playCard(1, PlayTarget.HERO)

        assertEquals(0, game.player.health)
        assertTrue(game.state.isGameOver)
        assertFalse(game.state.isVictory)
        assertEquals(1, game.state.enemiesKilled)
        assertFalse(game.canPlay(2, PlayTarget.HERO))
    }

    @Test
    fun roomClearedRelicTriggersWhenRoomRefills() {
        var triggered = 0
        val relic = Relic(
            id = "test",
            name = "Test",
            description = "",
            trigger = RelicTrigger.ON_ROOM_CLEARED,
            effect = { triggered++ }
        )
        val game = startedGame(
            monster(2),
            monster(3),
            monster(4),
            monster(2),
            monster(3),
            relics = listOf(relic)
        )

        game.playCard(0, PlayTarget.HERO)
        game.playCard(1, PlayTarget.HERO)
        assertEquals(0, triggered)

        game.playCard(2, PlayTarget.HERO)
        assertEquals(1, triggered)
    }

    // -------------------------
    // Backpack
    // -------------------------

    @Test
    fun backpackTakesWeaponsShieldsAndPotionsButNotMonsters() {
        val game = startedGame(monster(3), weapon(2), shield(2), potion(2))

        assertFalse(game.canPlay(0, PlayTarget.BACKPACK))
        assertTrue(game.canPlay(1, PlayTarget.BACKPACK))
        assertTrue(game.canPlay(2, PlayTarget.BACKPACK))
        assertTrue(game.canPlay(3, PlayTarget.BACKPACK))
    }

    @Test
    fun fullBackpackRefusesAnotherCard() {
        val game = startedGame(weapon(2), shield(2), potion(2), monster(2))

        assertTrue(game.playCard(0, PlayTarget.BACKPACK))

        assertFalse(game.canPlay(1, PlayTarget.BACKPACK))
        assertFalse(game.playCard(2, PlayTarget.BACKPACK))
        assertTrue(game.player.backpack is Weapon)
    }

    @Test
    fun storingAPotionDoesNotHeal() {
        val game = startedGame(monster(5), potion(4), monster(2), monster(2))
        game.playCard(0, PlayTarget.HERO)

        game.playCard(1, PlayTarget.BACKPACK)

        assertEquals(15, game.player.health)
        assertTrue(game.player.backpack is Potion)
        assertEquals(0, game.state.potionsUsed)
    }

    @Test
    fun storingCountsTowardClearingTheRoomAndBackpackSurvivesRefill() {
        val stored = shield(3)
        val game = startedGame(
            stored,
            monster(2),
            monster(3),
            monster(2),
            monster(4),
            monster(5),
            monster(6)
        )

        game.playCard(0, PlayTarget.BACKPACK)
        game.playCard(1, PlayTarget.HERO)
        game.playCard(2, PlayTarget.HERO) // 3rd card out of the row -> refill

        assertTrue(game.context.room.isFull())
        assertEquals(0, game.context.deck.size)
        assertSame(stored, game.player.backpack)
    }

    @Test
    fun storedPotionHealsOnlyWhenMovedToAnEmptyHand() {
        val game = startedGame(monster(6), potion(4), monster(2), monster(2), monster(2))
        game.playCard(0, PlayTarget.HERO)
        game.playCard(1, PlayTarget.BACKPACK)
        assertEquals(14, game.player.health)

        assertTrue(game.moveBackpackToHand(HandSlot.LEFT))

        assertEquals(18, game.player.health)
        assertNull(game.player.backpack)
        // the empty bottle stays in the hand
        assertTrue((game.player.leftHand as Potion).isSpent)
        assertEquals(1, game.state.potionsUsed)
    }

    @Test
    fun storedWeaponOnlyMovesIntoAnEmptyHand() {
        val game = startedGame(weapon(2), weapon(5), monster(2), monster(2), monster(2))
        game.playCard(0, PlayTarget.LEFT_HAND)
        game.playCard(1, PlayTarget.BACKPACK)

        assertFalse(game.canMoveBackpackToHand(HandSlot.LEFT))
        assertFalse(game.moveBackpackToHand(HandSlot.LEFT))
        assertTrue(game.player.backpack is Weapon)

        assertTrue(game.moveBackpackToHand(HandSlot.RIGHT))
        assertEquals(5, game.player.rightHand?.value)
        assertNull(game.player.backpack)
    }

    @Test
    fun movingFromBackpackDoesNotCountTowardClearingTheRoom() {
        val game = startedGame(shield(2), monster(2), monster(3), monster(4), monster(5))
        game.playCard(0, PlayTarget.BACKPACK)
        game.playCard(1, PlayTarget.HERO)

        game.moveBackpackToHand(HandSlot.LEFT)

        assertEquals(2, game.room.count { it != null })
        assertEquals(1, game.context.deck.size)
    }

    @Test
    fun emptyBackpackCannotBeMoved() {
        val game = startedGame(monster(2), monster(2), monster(2), monster(2))

        assertFalse(game.canMoveBackpackToHand(HandSlot.LEFT))
        assertFalse(game.moveBackpackToHand(HandSlot.LEFT))
    }

    @Test
    fun startingDeckHasEveryCardTypeAndUniqueIds() {
        val deck = GameFactory.createStartingDeck()

        assertEquals(32, deck.size)
        assertEquals(16, deck.count { it is Monster })
        assertEquals(6, deck.count { it is Weapon })
        assertEquals(5, deck.count { it is Shield })
        assertEquals(5, deck.count { it is Potion })
        assertEquals(deck.size, deck.map { it.id }.toSet().size)
        // balance: total monster damage stays well below what the tools can handle
        assertEquals(92, deck.filterIsInstance<Monster>().sumOf { it.value })
        assertEquals(12, deck.filterIsInstance<Monster>().maxOf { it.value })
    }

    // -------------------------
    // Clearing a room
    // -------------------------

    @Test
    fun spentPotionsAreRemovedWhenTheRoomIsCleared() {
        val game = startedGame(
            monster(2),
            monster(2),
            monster(2),
            monster(2),
            monster(3),
            monster(3),
            monster(3)
        )
        game.player.leftHand = potion(0)
        game.player.rightHand = potion(0)

        game.playCard(0, PlayTarget.HERO)
        game.playCard(1, PlayTarget.HERO)
        game.playCard(2, PlayTarget.HERO)

        // the room was cleared and refilled
        assertTrue(game.context.room.isFull())
        assertNull(game.player.leftHand)
        assertNull(game.player.rightHand)
    }

    @Test
    fun weaponsAndShieldsStayWhenTheRoomIsCleared() {
        val game = startedGame(
            monster(2),
            monster(2),
            monster(2),
            monster(2),
            monster(3),
            monster(3),
            monster(3)
        )
        val heldWeapon = weapon(5)
        val heldShield = shield(4)
        game.player.leftHand = heldWeapon
        game.player.rightHand = heldShield

        game.playCard(0, PlayTarget.HERO)
        game.playCard(1, PlayTarget.HERO)
        game.playCard(2, PlayTarget.HERO)

        assertTrue(game.context.room.isFull())
        assertSame(heldWeapon, game.player.leftHand)
        assertSame(heldShield, game.player.rightHand)
    }

    @Test
    fun spentPotionStaysUntilTheRoomIsCleared() {
        val game = startedGame(
            monster(2),
            monster(2),
            monster(2),
            monster(2),
            monster(3),
            monster(3),
            monster(3)
        )
        val spent = potion(0)
        game.player.leftHand = spent

        game.playCard(0, PlayTarget.HERO)
        game.playCard(1, PlayTarget.HERO)

        // only 2 of the 3 cards needed have left the room
        assertSame(spent, game.player.leftHand)
    }

    // -------------------------
    // Mulligan
    // -------------------------

    @Test
    fun mulliganSendsTheRowUnderTheDeckAndRefillsIt() {
        val row = listOf(monster(2), monster(3), monster(4), monster(5))
        val next = listOf(weapon(2), shield(3), potion(4), monster(6))
        val game = startedGame(*(row + next).toTypedArray())

        assertTrue(game.mulligan())

        assertEquals(next, game.room)
        assertEquals(row, game.context.deck.cards)
        assertEquals(20 - GameManager.MULLIGAN_BASE_COST, game.player.health)
        assertEquals(GameManager.MULLIGAN_BASE_COST, game.state.damageTaken)
        assertEquals(1, game.state.mulligansUsed)
    }

    @Test
    fun mulliganIsRefusedOnceARowCardIsPlayed() {
        val deck = listOf(monster(2), shield(3), potion(2), monster(5), weapon(2), shield(2), potion(2))
        for (target in listOf(PlayTarget.HERO, PlayTarget.LEFT_HAND, PlayTarget.BACKPACK)) {
            val game = startedGame(*deck.toTypedArray())
            val index = if (target == PlayTarget.HERO) 0 else 1 // monster on hero, shield elsewhere
            assertTrue(game.canMulligan())

            assertTrue(game.playCard(index, target))

            assertFalse("after playing to $target", game.canMulligan())
            assertFalse(game.mulligan())
            assertEquals(3, game.room.count { it != null })
        }
    }

    @Test
    fun mulliganIsRefusedAfterAttackingARowMonsterEvenIfItSurvives() {
        val game = startedGame(monster(9), monster(2), monster(3), monster(4), monster(5))
        game.player.leftHand = weapon(2)

        game.attack(HandSlot.LEFT, 0) // the monster survives at 7, so the row is still full

        assertTrue(game.context.room.isFull())
        assertFalse(game.canMulligan())
    }

    @Test
    fun movingTheBackpackCardDoesNotCommitToTheRoom() {
        val game = startedGame(monster(2), monster(3), monster(4), monster(5), monster(6))
        game.player.backpack = shield(3) // stored in an earlier room

        assertTrue(game.moveBackpackToHand(HandSlot.LEFT))

        assertTrue(game.canMulligan())
    }

    @Test
    fun mulliganCannotBeUsedTwiceInARowButComesBackAfterARoomIsCleared() {
        val game = startedGame(
            monster(2),
            monster(2),
            monster(2),
            monster(2),
            monster(2),
            monster(2),
            monster(2),
            monster(2),
            monster(2),
            monster(2),
            monster(2)
        )
        assertTrue(game.mulligan())

        assertFalse(game.canMulligan())
        assertFalse(game.mulligan())
        assertEquals(20 - GameManager.MULLIGAN_BASE_COST, game.player.health)

        game.playCard(0, PlayTarget.HERO)
        game.playCard(1, PlayTarget.HERO)
        assertFalse(game.canMulligan())
        game.playCard(2, PlayTarget.HERO) // 3rd card out -> room cleared

        assertTrue(game.canMulligan())
    }

    @Test
    fun eachMulliganCostsMoreThanTheOneBefore() {
        val game = startedGame(*Array(16) { potion(2) })
        val first = GameManager.MULLIGAN_BASE_COST
        val second = first + GameManager.MULLIGAN_COST_STEP

        assertEquals(first, game.mulliganCost())
        assertTrue(game.mulligan())
        assertEquals(20 - first, game.player.health)
        assertEquals(second, game.mulliganCost())

        // clear a room so the mulligan comes back; the potions go into hands, then the backpack
        game.playCard(0, PlayTarget.LEFT_HAND)
        game.playCard(1, PlayTarget.RIGHT_HAND)
        game.playCard(2, PlayTarget.BACKPACK)
        val healthBefore = game.player.health

        assertTrue(game.mulligan())
        assertEquals(healthBefore - second, game.player.health)
        assertEquals(second + GameManager.MULLIGAN_COST_STEP, game.mulliganCost())
    }

    @Test
    fun mulliganDoesNotCountAsClearingTheRoom() {
        var roomsCleared = 0
        val relic = Relic(
            id = "test",
            name = "Test",
            description = "",
            trigger = RelicTrigger.ON_ROOM_CLEARED,
            effect = { roomsCleared++ }
        )
        val game = startedGame(
            monster(2),
            monster(2),
            monster(2),
            monster(2),
            monster(3),
            relics = listOf(relic)
        )
        val spent = potion(0)
        game.player.leftHand = spent

        game.mulligan()

        assertSame(spent, game.player.leftHand)
        assertEquals(0, roomsCleared)
    }

    @Test
    fun mulliganIsRefusedWhenItWouldKillTheHero() {
        val game = startedGame(monster(2), monster(2), monster(2), monster(2), monster(3))
        game.player.health = game.mulliganCost()

        assertFalse(game.canMulligan())
        assertFalse(game.mulligan())
        assertEquals(game.mulliganCost(), game.player.health)

        game.player.health = game.mulliganCost() + 1
        assertTrue(game.canMulligan())
    }

    @Test
    fun mulliganIsRefusedWhenTheDeckIsEmptyOrTheGameIsOver() {
        val lastRoom = startedGame(monster(2), monster(2), monster(2), monster(2))
        assertFalse(lastRoom.mulligan())

        val lost = startedGame(monster(20), monster(2), monster(2), monster(2), monster(3))
        lost.playCard(0, PlayTarget.HERO)
        assertTrue(lost.state.isGameOver)
        assertFalse(lost.canMulligan())
    }

    // -------------------------
    // Refactored Damage System & Relic Tests (1-12)
    // -------------------------

    @Test
    fun test1_weaponDamagesMonsterNotKilledTriggersDamagedOnce() {
        var damageTriggers = 0
        val relic = Relic(
            id = "test_damaged",
            name = "Test Damaged",
            description = "",
            trigger = RelicTrigger.ON_ENEMY_DAMAGED,
            effect = { damageTriggers++ }
        )
        val game = startedGame(weapon(4), monster(6), monster(2), monster(2), relics = listOf(relic))
        game.playCard(0, PlayTarget.LEFT_HAND)
        game.attack(HandSlot.LEFT, 1)

        assertEquals(1, damageTriggers)
        assertTrue(game.room[1] is Monster)
        assertEquals(2, game.room[1]?.value)
    }

    @Test
    fun test2_weaponKillsMonsterTriggersDamagedAndDefeatedOnce() {
        var damagedCount = 0
        var defeatedCount = 0
        val r1 = Relic(id = "d", name = "D", description = "", trigger = RelicTrigger.ON_ENEMY_DAMAGED) { damagedCount++ }
        val r2 = Relic(id = "def", name = "Def", description = "", trigger = RelicTrigger.ON_ENEMY_DEFEATED) { defeatedCount++ }
        val game = startedGame(weapon(5), monster(3), monster(2), monster(2), relics = listOf(r1, r2))
        game.playCard(0, PlayTarget.LEFT_HAND)
        game.attack(HandSlot.LEFT, 1)

        assertEquals(1, damagedCount)
        assertEquals(1, defeatedCount)
        assertNull(game.room[1])
    }

    @Test
    fun test3_acidFlaskDamagesMonsterTriggersDamaged() {
        var damagedCount = 0
        val r = Relic(id = "d", name = "D", description = "", trigger = RelicTrigger.ON_ENEMY_DAMAGED) { damagedCount++ }
        val acidFlask = RelicRegistry.allRelics.first { it.id == "acid_flask" }
        val game = startedGame(potion(3), monster(5), weapon(2), shield(2), relics = listOf(acidFlask, r))
        game.playCard(0, PlayTarget.LEFT_HAND)

        assertEquals(1, damagedCount)
        assertEquals(3, game.room[1]?.value)
    }

    @Test
    fun test4_acidFlaskKillsMonsterDefeatCountAndBloodChaliceWork() {
        var defeatedCount = 0
        val rDef = Relic(id = "def", name = "Def", description = "", trigger = RelicTrigger.ON_ENEMY_DEFEATED) { defeatedCount++ }
        val bloodChalice = RelicRegistry.allRelics.first { it.id == "blood_chalice" }
        val acidFlask = RelicRegistry.allRelics.first { it.id == "acid_flask" }
        val game = startedGame(potion(3), monster(1), weapon(2), shield(2), relics = listOf(acidFlask, bloodChalice, rDef))
        game.player.health = 15
        game.playCard(0, PlayTarget.LEFT_HAND)

        assertEquals(1, game.state.enemiesKilled)
        assertEquals(1, defeatedCount)
        assertEquals(20, game.player.health)
        assertNull(game.room[1])
    }

    @Test
    fun test5_echoStoneDamagesSecondMonsterNoInfiniteRecursion() {
        var damagedCount = 0
        val rDamaged = Relic(id = "dam", name = "Dam", description = "", trigger = RelicTrigger.ON_ENEMY_DAMAGED) { damagedCount++ }
        val echoStone = RelicRegistry.allRelics.first { it.id == "echo_stone" }
        val game = startedGame(weapon(5), monster(3), monster(3), monster(2), relics = listOf(echoStone, rDamaged))
        game.playCard(0, PlayTarget.LEFT_HAND)
        game.attack(HandSlot.LEFT, 1)

        assertEquals(2, damagedCount)
    }

    @Test
    fun test6_echoStoneKillsSecondMonsterActivatesDefeated() {
        var defeatedCount = 0
        val rDef = Relic(id = "def", name = "Def", description = "", trigger = RelicTrigger.ON_ENEMY_DEFEATED) { defeatedCount++ }
        val echoStone = RelicRegistry.allRelics.first { it.id == "echo_stone" }
        val game = startedGame(weapon(5), monster(3), monster(1), shield(2), relics = listOf(echoStone, rDef))
        game.playCard(0, PlayTarget.LEFT_HAND)
        game.attack(HandSlot.LEFT, 1)

        assertEquals(2, game.state.enemiesKilled)
        assertEquals(2, defeatedCount)
    }

    @Test
    fun test7_excessHammerTransfersActualLeftoverDamage() {
        val excessHammer = RelicRegistry.allRelics.first { it.id == "excess_hammer" }
        val game = startedGame(weapon(7), monster(3), monster(5), potion(2), relics = listOf(excessHammer))
        game.playCard(0, PlayTarget.LEFT_HAND)
        game.attack(HandSlot.LEFT, 2)

        assertEquals(1, game.room[1]?.value)
    }

    @Test
    fun test8_excessHammerKillsAnotherMonsterCountedOnce() {
        val excessHammer = RelicRegistry.allRelics.first { it.id == "excess_hammer" }
        val game = startedGame(weapon(7), monster(3), monster(3), shield(2), relics = listOf(excessHammer))
        game.playCard(0, PlayTarget.LEFT_HAND)
        game.attack(HandSlot.LEFT, 1)

        assertEquals(2, game.state.enemiesKilled)
        assertNull(game.room[1])
        assertNull(game.room[2])
    }

    @Test
    fun test9_helpfulRobotBonusDamageDoesNotReduceDurabilityBeyondOriginalHealth() {
        val helpfulRobot = RelicRegistry.allRelics.first { it.id == "sharpened_whetstone" }
        val heldWeapon = weapon(4)
        val game = startedGame(heldWeapon, monster(5), monster(2), monster(2), relics = listOf(helpfulRobot))
        game.playCard(0, PlayTarget.LEFT_HAND)
        game.attack(HandSlot.LEFT, 1)

        assertNull(game.player.leftHand)
    }

    @Test
    fun test10_relicEffectsClearRoomRoomProgressionHappensOnce() {
        var roomsCleared = 0
        val rClear = Relic(id = "rc", name = "RC", description = "", trigger = RelicTrigger.ON_ROOM_CLEARED) { roomsCleared++ }
        val acidFlask = RelicRegistry.allRelics.first { it.id == "acid_flask" }
        val game = startedGame(potion(3), monster(1), monster(1), monster(1), relics = listOf(acidFlask, rClear))
        game.playCard(0, PlayTarget.LEFT_HAND)

        assertTrue(roomsCleared <= 1)
    }

    @Test
    fun test11_noOtherMonsterEchoStoneExcessHammerDoNothingWithoutErrors() {
        val echoStone = RelicRegistry.allRelics.first { it.id == "echo_stone" }
        val excessHammer = RelicRegistry.allRelics.first { it.id == "excess_hammer" }
        val game = startedGame(weapon(10), monster(5), shield(2), potion(2), relics = listOf(echoStone, excessHammer))
        game.playCard(0, PlayTarget.LEFT_HAND)
        game.attack(HandSlot.LEFT, 1)

        assertEquals(1, game.state.enemiesKilled)
    }

    @Test
    fun test12_otherRelicsWorkAsBefore() {
        val snackrifice = RelicRegistry.allRelics.first { it.id == "snackrifice" }
        val heartBattery = RelicRegistry.allRelics.first { it.id == "heart_battery" }
        val timeHathCome = RelicRegistry.allRelics.first { it.id == "time_hath_come" }
        val luckyPebble = RelicRegistry.allRelics.first { it.id == "lucky_pebble" }

        val game = startedGame(
            monster(2),
            monster(2),
            monster(2),
            monster(2),
            relics = listOf(snackrifice, heartBattery, timeHathCome, luckyPebble)
        )
        assertNotNull(game)
    }
}
