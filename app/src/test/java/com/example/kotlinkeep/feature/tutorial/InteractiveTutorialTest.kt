package com.example.kotlinkeep.feature.tutorial

import com.example.emptyactivity.feature.gameplay.models.GameFactory
import com.example.emptyactivity.feature.gameplay.models.HandSlot
import com.example.emptyactivity.feature.gameplay.models.cards.Monster
import com.example.emptyactivity.feature.gameplay.models.cards.Potion
import com.example.emptyactivity.feature.gameplay.models.cards.Shield
import com.example.emptyactivity.feature.gameplay.models.cards.Weapon
import com.example.kotlinkeep.core.model.SlotId
import com.example.kotlinkeep.feature.gameplay.DragSource
import com.example.kotlinkeep.feature.gameplay.DropTarget
import com.example.kotlinkeep.feature.gameplay.GameplayViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InteractiveTutorialTest {

    @Test
    fun testTutorialDeckOrder() {
        val deck = GameFactory.createTutorialDeck()
        assertTrue(deck.size >= 5)
        assertTrue(deck[0] is Weapon)
        assertEquals("Dagger", deck[0].name)
        assertTrue(deck[1] is Monster)
        assertEquals("Goblin", deck[1].name)
        assertTrue(deck[2] is Shield)
        assertEquals("Buckler", deck[2].name)
        assertTrue(deck[3] is Potion)
        assertEquals("Tonic", deck[3].name)
        assertTrue(deck[4] is Monster)
        assertEquals("Bat", deck[4].name)
    }

    @Test
    fun testTutorialStepTransitions() {
        val viewModel = GameplayViewModel(isTutorialMode = true)

        // 1. Starts at WELCOME
        assertEquals(InteractiveTutorialStep.WELCOME, viewModel.tutorialStep)

        // 2. Advance manually from WELCOME -> EQUIP_WEAPON
        viewModel.advanceTutorialStep()
        assertEquals(InteractiveTutorialStep.EQUIP_WEAPON, viewModel.tutorialStep)

        // 3. Equip weapon (Cell 0 Dagger to Left hand) -> WEAPON_EXPLANATION
        val equipWeapon = viewModel.drop(DragSource.Room(0), DropTarget.Slot(SlotId.LEFT))
        assertTrue(equipWeapon)
        assertEquals(InteractiveTutorialStep.WEAPON_EXPLANATION, viewModel.tutorialStep)

        // 4. Advance from WEAPON_EXPLANATION -> ATTACK_WITH_WEAPON
        viewModel.advanceTutorialStep()
        assertEquals(InteractiveTutorialStep.ATTACK_WITH_WEAPON, viewModel.tutorialStep)

        // 5. Attack monster with weapon (Hand Left to Room cell 1 Goblin) -> EQUIP_SHIELD
        val attackWeapon = viewModel.drop(
            DragSource.Hand(HandSlot.LEFT),
            DropTarget.RoomCell(1)
        )
        assertTrue(attackWeapon)
        assertEquals(InteractiveTutorialStep.EQUIP_SHIELD, viewModel.tutorialStep)

        // 6. Equip shield (Cell 2 Buckler to Right hand) -> SHIELD_EXPLANATION
        val equipShield = viewModel.drop(DragSource.Room(2), DropTarget.Slot(SlotId.RIGHT))
        assertTrue(equipShield)
        assertEquals(InteractiveTutorialStep.SHIELD_EXPLANATION, viewModel.tutorialStep)

        // 7. Advance from SHIELD_EXPLANATION -> USE_BACKPACK
        viewModel.advanceTutorialStep()
        assertEquals(InteractiveTutorialStep.USE_BACKPACK, viewModel.tutorialStep)

        // 8. Store Tonic in Backpack (Cell 3 to Backpack) -> BACKPACK_EXPLANATION
        val backpackDone = viewModel.drop(DragSource.Room(3), DropTarget.Slot(SlotId.BACKPACK))
        assertTrue(backpackDone)
        assertEquals(InteractiveTutorialStep.BACKPACK_EXPLANATION, viewModel.tutorialStep)

        // 9. Advance from BACKPACK_EXPLANATION -> DEFEND_WITH_SHIELD
        viewModel.advanceTutorialStep()
        assertEquals(InteractiveTutorialStep.DEFEND_WITH_SHIELD, viewModel.tutorialStep)

        // 10. Drop monster onto Shield (Room cell 0 of room 2 Bat to Right hand Slot) -> DRINK_POTION
        val defendDone = viewModel.drop(
            DragSource.Room(0),
            DropTarget.Slot(SlotId.RIGHT)
        )
        assertTrue(defendDone)
        assertEquals(InteractiveTutorialStep.DRINK_POTION, viewModel.tutorialStep)

        // 11. Move Potion from Backpack to Left hand -> POTION_BOTTLE_EXPLANATION
        val drinkDone = viewModel.drop(DragSource.Backpack, DropTarget.Slot(SlotId.LEFT))
        assertTrue(drinkDone)
        assertEquals(InteractiveTutorialStep.POTION_BOTTLE_EXPLANATION, viewModel.tutorialStep)

        // 12. Advance from POTION_BOTTLE_EXPLANATION -> COMPLETED
        viewModel.advanceTutorialStep()
        assertEquals(InteractiveTutorialStep.COMPLETED, viewModel.tutorialStep)

        // 13. Advance from COMPLETED finishes tutorial
        viewModel.advanceTutorialStep()
        assertNull(viewModel.tutorialStep)
    }

    @Test
    fun testSkipTutorial() {
        val viewModel = GameplayViewModel(isTutorialMode = true)
        assertNotNull(viewModel.tutorialStep)

        viewModel.skipTutorial()
        assertNull(viewModel.tutorialStep)
    }
}
