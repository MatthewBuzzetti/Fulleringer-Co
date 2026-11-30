package com.example.kotlinkeep.feature.tutorial

import com.example.kotlinkeep.core.model.SlotId

/**
 * Sequential steps in the guided popup tutorial.
 */
enum class InteractiveTutorialStep {
    WELCOME,
    EQUIP_WEAPON,
    WEAPON_EXPLANATION,
    ATTACK_WITH_WEAPON,
    EQUIP_SHIELD,
    SHIELD_EXPLANATION,
    USE_BACKPACK,
    BACKPACK_EXPLANATION,
    DEFEND_WITH_SHIELD,
    DRINK_POTION,
    POTION_BOTTLE_EXPLANATION,
    COMPLETED
}

/**
 * Detailed UI guidance information for a tutorial step.
 *
 * @property step the step enum value
 * @property title title displayed on the popup tooltip card
 * @property description explanatory text explaining the mechanic
 * @property actionPrompt action hint instructing the player what to do
 * @property highlightSlot optional slot to visually highlight (e.g., hand slot or hero slot)
 * @property highlightRoomIndex optional dungeon room cell index to visually highlight
 */
data class TutorialStepInfo(
    val step: InteractiveTutorialStep,
    val title: String,
    val description: String,
    val actionPrompt: String,
    val highlightSlot: SlotId? = null,
    val highlightRoomIndex: Int? = null
)

/** Returns the display configuration for the given tutorial step. */
fun getTutorialStepInfo(step: InteractiveTutorialStep): TutorialStepInfo = when (step) {
    InteractiveTutorialStep.WELCOME -> TutorialStepInfo(
        step = step,
        title = "Welcome to Kotlin's Keep!",
        description = "Survive the dungeon by clearing cards room by room. Each room presents 4 cards. You must interact with 3 of them to unlock the next room.",
        actionPrompt = "Tap 'Got It' to begin learning the mechanics!",
        highlightRoomIndex = null
    )
    InteractiveTutorialStep.EQUIP_WEAPON -> TutorialStepInfo(
        step = step,
        title = "Equipping a Weapon",
        description = "Weapons reduce damage taken when fighting monsters. Drag a weapon card into your Left or Right Hand slot to equip it.",
        actionPrompt = "Drag the Dagger into your Left or Right Hand slot!",
        highlightSlot = SlotId.LEFT,
        highlightRoomIndex = 0
    )
    InteractiveTutorialStep.WEAPON_EXPLANATION -> TutorialStepInfo(
        step = step,
        title = "Weapon Attacks & Durability",
        description = "Weapons are single-use items. No matter how much damage they deal to a monster, they unleash their full attack power once and then break!",
        actionPrompt = "Tap 'Next' to continue!",
        highlightSlot = SlotId.LEFT
    )
    InteractiveTutorialStep.ATTACK_WITH_WEAPON -> TutorialStepInfo(
        step = step,
        title = "Attacking with a Weapon",
        description = "Drag your equipped weapon onto a monster in the room to attack and slay it!",
        actionPrompt = "Drag the Dagger onto the Goblin card!",
        highlightSlot = SlotId.LEFT,
        highlightRoomIndex = 1
    )
    InteractiveTutorialStep.EQUIP_SHIELD -> TutorialStepInfo(
        step = step,
        title = "Equipping a Shield",
        description = "Shields absorb damage from incoming monster attacks. Equip your Buckler shield into your empty hand slot.",
        actionPrompt = "Drag the Buckler shield into your hand slot!",
        highlightSlot = SlotId.RIGHT,
        highlightRoomIndex = 2
    )
    InteractiveTutorialStep.SHIELD_EXPLANATION -> TutorialStepInfo(
        step = step,
        title = "Shield Defense",
        description = "Your Buckler shield defends against up to 2 damage. If a monster's attack is higher than your shield, you take the difference in damage!",
        actionPrompt = "Tap 'Next' to continue!",
        highlightSlot = null
    )
    InteractiveTutorialStep.USE_BACKPACK -> TutorialStepInfo(
        step = step,
        title = "Storing in Backpack",
        description = "The Backpack holds one card safely for future use. Drag the Tonic potion into your Backpack slot to store it.",
        actionPrompt = "Drag the Tonic potion into your Backpack slot!",
        highlightSlot = SlotId.BACKPACK,
        highlightRoomIndex = 3
    )
    InteractiveTutorialStep.BACKPACK_EXPLANATION -> TutorialStepInfo(
        step = step,
        title = "Backpack Storage",
        description = "Your potion is safely stored in the backpack! You can retrieve it into an empty hand whenever you need it.",
        actionPrompt = "Tap 'Next' to face the next monster!",
        highlightSlot = SlotId.BACKPACK
    )
    InteractiveTutorialStep.DEFEND_WITH_SHIELD -> TutorialStepInfo(
        step = step,
        title = "Defending Against a Monster",
        description = "A Bat attacks with 3 power! Since your shield defense is 2, you take 1 damage. Drop the Bat onto your Shield slot to defend.",
        actionPrompt = "Drag the Bat onto your Shield slot!",
        highlightSlot = SlotId.RIGHT,
        highlightRoomIndex = 0
    )
    InteractiveTutorialStep.DRINK_POTION -> TutorialStepInfo(
        step = step,
        title = "Drinking Your Potion",
        description = "You took 1 damage! Drag the Tonic potion from your Backpack into an empty hand slot to drink it and restore health.",
        actionPrompt = "Drag the Potion from your Backpack into an empty hand slot!",
        highlightSlot = SlotId.BACKPACK,
        highlightRoomIndex = null
    )
    InteractiveTutorialStep.POTION_BOTTLE_EXPLANATION -> TutorialStepInfo(
        step = step,
        title = "Empty Potion Bottles",
        description = "Empty potion bottles stay in your hand after use and block that hand slot until you interact with 3 cards in the room and the dungeon deals a fresh row!",
        actionPrompt = "Tap 'Next' to finish!",
        highlightSlot = SlotId.RIGHT
    )
    InteractiveTutorialStep.COMPLETED -> TutorialStepInfo(
        step = step,
        title = "Tutorial Complete!",
        description = "You've mastered weapons, shields, backpack storage, and potions! Explore relics, slay monsters, and clear the deck to win.",
        actionPrompt = "Tap 'Start Adventure!' to begin your journey!",
        highlightSlot = null
    )
}
