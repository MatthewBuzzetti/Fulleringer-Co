package com.example.emptyactivity.feature.gameplay.models

import com.example.emptyactivity.feature.gameplay.models.cards.Monster
import com.example.emptyactivity.feature.gameplay.models.cards.Potion
import com.example.emptyactivity.feature.gameplay.models.cards.Shield
import com.example.emptyactivity.feature.gameplay.models.cards.Weapon
import com.example.emptyactivity.feature.gameplay.models.relics.RelicManager
import com.example.emptyactivity.feature.gameplay.models.relics.RelicTrigger

// Handles game logic and coordinates changes to the game state.

// IMPORTANT NOTE TO FELLOW CLASSMATES, WE WILL ONLY TRIGGER RELICS HERE, DON'T BE DOING IT IN OTHER FILES
class GameManager(
    val context: GameContext,
    val relicManager: RelicManager
) {
    companion object {
        // health the hero pays for a mulligan: MULLIGAN_BASE_COST for the first one in a run,
        // then MULLIGAN_COST_STEP more for each one after it (2, 3, 4, ...). Change them here.
        const val MULLIGAN_BASE_COST = 2
        const val MULLIGAN_COST_STEP = 1

        // gold paid out when a run ends: every defeated monster is worth GOLD_PER_KILL, and
        // clearing the whole dungeon adds WIN_GOLD on top
        const val GOLD_PER_KILL = 5
        const val WIN_GOLD = 100
    }

    var selectedCardIndex: Int? = null
        private set

    // -------------------------
    // GAME LIFECYCLE
    // -------------------------

    // Starts the game and sets up the initial state.
    // ON_DUNGEON_ENTER fires once as the run opens, then ON_GAME_START, then the first room is
    // drawn (which starts the first turn).
    fun startGame() {
        relicManager.trigger(RelicTrigger.ON_DUNGEON_ENTER, context)
        relicManager.trigger(RelicTrigger.ON_GAME_START, context)
        drawRoomCards()
    }

    // Ends the game. victory is true when the player got through the whole deck.
    // Works out the gold the run earned (the app adds it to the player's wallet).
    fun endGame(victory: Boolean = false) {
        val state = context.gameState
        if (state.isGameOver) return
        state.isGameOver = true
        state.isVictory = victory
        state.goldEarned = state.enemiesKilled * GOLD_PER_KILL + if (victory) WIN_GOLD else 0
        selectedCardIndex = null
    }

    // Checks whether the game should end.
    fun checkGameOver() {
        if (context.player.health <= 0) {
            endGame()
        }
    }

    // -------------------------
    // ROOM MANAGEMENT
    // -------------------------

    // Fills the room with cards until it's full (or the deck runs out).
    fun drawRoomCards() {
        var drewCard = false
        while (!context.room.isFull()) {
            val card = context.deck.drawCard() ?: break
            context.room.addCard(card)
            drewCard = true
        }
        if (drewCard) {
            relicManager.trigger(RelicTrigger.ON_ROOM_FILLED, context)
            // a full row is one turn: the hero plays it out and advanceRoom ends the turn
            relicManager.trigger(RelicTrigger.ON_TURN_START, context)
        }
    }

    // Checks whether the player may mulligan the room right now. Like a mulligan in Magic, it has
    // to happen before committing: only on a freshly drawn full row, before any of its cards are
    // played or attacked. Also not twice in a row, not when the HP cost would kill the hero, and
    // not when the deck is empty (the same cards would just come back).
    fun canMulligan(): Boolean {
        val state = context.gameState
        if (state.isGameOver || state.usedMulliganThisRoom || state.enteredRoom) return false
        if (!context.room.isFull() || context.deck.isEmpty()) return false

        return context.player.health > mulliganCost()
    }

    // Health the next mulligan costs. It goes up by MULLIGAN_COST_STEP every time one is used
    // this run, so skipping rooms over and over gets more and more expensive.
    fun mulliganCost(): Int =
        MULLIGAN_BASE_COST + MULLIGAN_COST_STEP * context.gameState.mulligansUsed

    // Mulligan: the hero pays mulliganCost() health, the cards left in the room go under the deck
    // (in order) and the room is filled again from the top. This skips the room rather than
    // clearing it, so spent potions stay in the hands and ON_ROOM_CLEARED doesn't fire.
    // Returns false (and changes nothing) if the mulligan is not allowed.
    fun mulligan(): Boolean {
        if (!canMulligan()) return false

        takeDamage(mulliganCost())

        // the row is thrown away, so its turn ends here and the refill starts the next one
        relicManager.trigger(RelicTrigger.ON_TURN_END, context)

        val leftovers = context.room.cards.filterNotNull()
        clearRoom()
        context.deck.addToBottom(leftovers)
        drawRoomCards()

        context.gameState.usedMulliganThisRoom = true
        context.gameState.mulligansUsed++
        return true
    }

    // Removes all remaining cards from the room.
    fun clearRoom() {
        for (index in context.room.cards.indices) {
            context.room.removeCard(index)
        }

        selectedCardIndex = null
    }

    // -------------------------
    // PLAYING CARDS (used by the drag and drop UI)
    // -------------------------

    // Checks whether the card at roomIndex may be played on target, without changing anything.
    // Monsters go on the hero, or on a hand slot holding a shield to block them.
    // Weapons, shields and potions go into a hand slot that's empty or holds a weapon/shield
    // (the old card is replaced and discarded).
    // Anything except a monster can be stored in the backpack while it's empty.
    fun canPlay(roomIndex: Int, target: PlayTarget): Boolean {
        if (context.gameState.isGameOver) return false
        val card = context.room.cards.getOrNull(roomIndex) ?: return false

        if (target == PlayTarget.BACKPACK) {
            return card !is Monster && context.player.backpack == null
        }

        return when (card) {
            is Monster -> {
                val handSlot = target.toHandSlot() ?: return target == PlayTarget.HERO
                context.player.cardIn(handSlot) is Shield
            }
            is Weapon, is Shield, is Potion -> {
                val handSlot = target.toHandSlot() ?: return false
                canTakeIntoHand(handSlot)
            }
        }
    }

    // A row card can go into a hand that's empty, or that holds a weapon or shield (which gets
    // replaced and thrown away). A spent potion bottle still blocks its hand until the room clears.
    private fun canTakeIntoHand(handSlot: HandSlot): Boolean {
        val held = context.player.cardIn(handSlot)
        return held == null || held is Weapon || held is Shield
    }

    // Plays the card at roomIndex on target. Returns false (and changes nothing) if the move is not allowed.
    fun playCard(roomIndex: Int, target: PlayTarget): Boolean {
        if (!canPlay(roomIndex, target)) return false
        val card = context.room.cards[roomIndex] ?: return false
        context.gameState.enteredRoom = true // no mulligan once a card of the row is played

        // storing counts as moving a card out of the room, so it goes through here too
        if (target == PlayTarget.BACKPACK) {
            storeCard(roomIndex)
        } else {
            when (card) {
                is Monster -> {
                    val handSlot = target.toHandSlot()
                    if (handSlot == null) {
                        fightMonster(roomIndex, card)
                    } else {
                        blockWithShield(roomIndex, card, handSlot)
                    }
                }
                is Potion -> {
                    val handSlot = target.toHandSlot() ?: return false
                    context.player.setCardIn(handSlot, null) // replaces a held weapon/shield
                    context.room.removeCard(roomIndex)
                    drinkPotion(card, handSlot)
                }
                is Weapon, is Shield -> {
                    val handSlot = target.toHandSlot() ?: return false
                    context.player.setCardIn(handSlot, null) // replaces a held weapon/shield
                    equipCard(roomIndex, handSlot)
                }
            }
        }

        relicManager.trigger(RelicTrigger.ON_CARD_PLAYED, context)
        processPendingDamageRequests()
        advanceRoom()
        return true
    }

    // A monster dropped on the hero hits for its full value. To lower that, attack it with a
    // weapon first or drop it on a shield instead.
    private fun fightMonster(roomIndex: Int, monster: Monster) {
        context.room.removeCard(roomIndex)

        takeDamage(monster.value)
        defeatMonster()
    }

    // A monster dropped on a shield: the shield absorbs what it can (losing that much value, and
    // disappearing at 0) and any excess damage goes through to the hero.
    private fun blockWithShield(roomIndex: Int, monster: Monster, handSlot: HandSlot) {
        context.room.removeCard(roomIndex)

        takeDamage(absorbWithShield(handSlot, monster.value))
        defeatMonster()
    }

    // Counts the monster that just left the room as defeated, unless it killed the hero.
    private fun defeatMonster() {
        if (context.gameState.isGameOver) return

        context.gameState.enemiesKilled++
        relicManager.trigger(RelicTrigger.ON_ENEMY_DEFEATED, context)
        processPendingDamageRequests()
    }

    // -------------------------
    // ATTACKING WITH A WEAPON (dragging a held weapon onto a monster in the room)
    // -------------------------

    // Checks whether the weapon in handSlot may attack the monster at roomIndex.
    fun canAttack(handSlot: HandSlot, roomIndex: Int): Boolean {
        if (context.gameState.isGameOver) return false

        return context.player.cardIn(handSlot) is Weapon &&
            context.room.cards.getOrNull(roomIndex) is Monster
    }

    fun damageMonster(roomIndex: Int, amount: Int): Boolean {
        if (amount <= 0 || context.gameState.isGameOver) return false
        val monster = context.room.cards.getOrNull(roomIndex) as? Monster ?: return false

        context.gameState.damageDepth++
        try {
            val originalHealth = monster.value
            context.gameState.currentDamagedMonsterId = monster.id

            val actualDamage = minOf(amount, originalHealth)
            context.gameState.damageDone += actualDamage

            val survivor = monster.weakenedBy(amount)
            val isDefeated = survivor == null

            if (survivor != null) {
                context.room.replaceCard(roomIndex, survivor)
            } else {
                context.room.removeCard(roomIndex)
            }

            relicManager.trigger(RelicTrigger.ON_ENEMY_DAMAGED, context)
            processPendingDamageRequests()

            if (isDefeated) {
                defeatMonster()
            }

            return true
        } finally {
            context.gameState.damageDepth--
            if (context.gameState.damageDepth == 0) {
                context.gameState.resetDamageEvent()
                context.gameState.echoStoneTriggeredThisChain = false
            }
        }
    }

    private fun processPendingDamageRequests() {
        while (context.gameState.pendingDamageRequests.isNotEmpty()) {
            val request = context.gameState.pendingDamageRequests.removeAt(0)
            damageMonster(request.roomIndex, request.amount)
        }
    }

    // The weapon in handSlot hits the monster at roomIndex once, then it's gone (weapons are
    // single-use). The hit goes through damageMonster, so relics that react to attacks or to
    // defeated monsters still run. A defeated monster counts toward clearing the room.
    // Returns false (and changes nothing) if the attack is not allowed.
    fun attack(handSlot: HandSlot, roomIndex: Int): Boolean {
        if (!canAttack(handSlot, roomIndex)) return false

        val weapon = context.player.cardIn(handSlot) as? Weapon ?: return false
        val monster = context.room.cards[roomIndex] as? Monster ?: return false
        context.gameState.enteredRoom = true // attacking the row also commits to the room

        context.gameState.currentAttackDamage = weapon.value
        context.gameState.currentMonsterHealth = monster.value

        // Relics listening to ON_ATTACK can change the damage before it lands.
        relicManager.trigger(RelicTrigger.ON_ATTACK, context)

        val attackDamage = context.gameState.currentAttackDamage
        val originalMonsterHealth = monster.value

        // Weapons are single-use: the weapon is gone after the attack.
        context.player.setCardIn(handSlot, null)

        context.gameState.currentOverkillDamage =
            (attackDamage - originalMonsterHealth).coerceAtLeast(0)

        damageMonster(roomIndex, attackDamage)

        context.gameState.currentAttackDamage = 0
        context.gameState.currentMonsterHealth = 0
        context.gameState.currentOverkillDamage = 0

        processPendingDamageRequests()
        advanceRoom()

        return true
    }

    // If a shield is in handSlot it absorbs as much damage as it can and loses that much durability
    // (it breaks at 0). Returns the damage that got through.
    private fun absorbWithShield(handSlot: HandSlot, damage: Int): Int {
        if (damage <= 0) return 0
        val shield = context.player.cardIn(handSlot) as? Shield ?: return damage

        val absorbed = minOf(shield.value, damage)
        context.player.setCardIn(handSlot, shield.weakenedBy(absorbed))
        return damage - absorbed
    }

    // A potion put in a hand is drunk right away to heal the hero. The empty bottle (value 0)
    // stays in that hand, blocking it, until the room is cleared.
    private fun drinkPotion(potion: Potion, handSlot: HandSlot) {
        context.player.setCardIn(handSlot, potion.consumed())
        context.gameState.potionsUsed++

        heal(potion.value)

        relicManager.trigger(RelicTrigger.ON_POTION_USED, context)
        processPendingDamageRequests()
    }

    // After a card is played: clear the room once enough cards were played (spent potions are
    // removed from the hands and the room refills), or win when the deck and the room are both empty.
    private fun advanceRoom() {
        if (context.gameState.isGameOver) return

        val room = context.room
        val deckEmpty = context.deck.isEmpty()
        // when the deck is empty there's nothing to refill with, so the last room must be played out
        val roomDone = room.isEmpty() || (room.isCleared() && !deckEmpty)
        if (!roomDone) return

        clearSpentPotions()
        // a room was cleared: the next row is fresh, so the mulligan is back
        context.gameState.usedMulliganThisRoom = false
        context.gameState.enteredRoom = false
        relicManager.trigger(RelicTrigger.ON_ROOM_CLEARED, context)
        relicManager.trigger(RelicTrigger.ON_TURN_END, context)

        if (deckEmpty && room.isEmpty()) {
            endGame(victory = true)
        } else {
            drawRoomCards()
        }
    }

    // Empties every hand slot holding a spent potion. Weapons and shields stay, since they're
    // already removed as soon as they reach 0.
    private fun clearSpentPotions() {
        for (handSlot in HandSlot.entries) {
            val potion = context.player.cardIn(handSlot) as? Potion ?: continue
            if (potion.isSpent) {
                context.player.setCardIn(handSlot, null)
            }
        }
    }

    // -------------------------
    // CARD SELECTION
    // -------------------------

    // Selects a card in the room.
    fun selectCard(index: Int) {
        if (index !in context.room.cards.indices) return
        if (context.room.cards[index] == null) return

        selectedCardIndex = index
    }

    // Clears the current selection.
    fun deselectCard() {
        selectedCardIndex = null
    }

    // -------------------------
    // PLAYER MANAGEMENT
    // -------------------------

    fun takeDamageFromEnemy(amount: Int) {
        takeDamage(amount)
    }

    // removes a card from the room and equips it in the player's hand.
    fun equipCard(roomIndex: Int, handSlot: HandSlot) {
        val card = context.room.cards.getOrNull(roomIndex) ?: return

        // only weapons and shields can be held
        if (card !is Weapon && card !is Shield) return

        // if hand is not empty, return
        if (context.player.cardIn(handSlot) != null) return

        // equip card
        context.player.setCardIn(handSlot, card)

        context.room.removeCard(roomIndex)
        relicManager.trigger(RelicTrigger.ON_CARD_EQUIPPED, context)
        processPendingDamageRequests()
    }

    // Stores a card in the player's backpack.
    fun storeCard(roomIndex: Int) {
        val card = context.room.cards.getOrNull(roomIndex) ?: return

        if (card is Monster) return
        if (context.player.backpack != null) return

        context.player.backpack = card
        context.room.removeCard(roomIndex)
        relicManager.trigger(RelicTrigger.ON_CARD_STORED, context)
        processPendingDamageRequests()
    }

    // Applies damage to the player.
    fun takeDamage(amount: Int) {
        if (amount <= 0 || context.gameState.isGameOver) return

        val healthBefore = context.player.health
        context.player.takeDamage(amount)
        context.gameState.damageTaken += healthBefore - context.player.health

        relicManager.trigger(RelicTrigger.ON_DAMAGE_TAKEN, context)
        processPendingDamageRequests()

        checkGameOver()
    }

    // Checks whether the backpack card can be moved into handSlot (the hand must be empty).
    fun canMoveBackpackToHand(handSlot: HandSlot): Boolean {
        if (context.gameState.isGameOver) return false
        val card = context.player.backpack ?: return false

        return card !is Monster && context.player.cardIn(handSlot) == null
    }

    // Takes the backpack card out into an empty hand. Weapons and shields get equipped; a potion
    // is drunk right away (it only heals now, not when it was stored) and its empty bottle stays
    // in that hand until the room is cleared.
    // This doesn't count toward clearing the room since the card isn't coming from the room.
    // Returns false (and changes nothing) if the move is not allowed.
    fun moveBackpackToHand(handSlot: HandSlot): Boolean {
        if (!canMoveBackpackToHand(handSlot)) return false
        val card = context.player.backpack ?: return false

        context.player.backpack = null

        when (card) {
            is Potion -> drinkPotion(card, handSlot)
            is Weapon, is Shield -> {
                context.player.setCardIn(handSlot, card)
                relicManager.trigger(RelicTrigger.ON_CARD_EQUIPPED, context)
                processPendingDamageRequests()
            }
            is Monster -> return false // never stored, canMoveBackpackToHand refuses it
        }
        return true
    }

    // Heals the player.
    fun heal(amount: Int) {
        if (amount <= 0 || context.gameState.isGameOver) return

        val healthBefore = context.player.health
        context.player.heal(amount)
        context.gameState.healthHealed += context.player.health - healthBefore

        relicManager.trigger(RelicTrigger.ON_HEALING_GIVEN, context)
        processPendingDamageRequests()
    }
}
