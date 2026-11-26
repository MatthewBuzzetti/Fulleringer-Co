package com.example.emptyactivity.feature.gameplay.models.relics

import com.example.emptyactivity.feature.gameplay.models.cards.Monster

// Stores all relics available in the game.
object RelicRegistry {

    val allRelics = listOf(

        Relic(
            id = "snackrifice",
            name = "Snackrifice",
            description = "Heal 2 health whenever you clear a room.",
            trigger = RelicTrigger.ON_ROOM_CLEARED,
            effect = { context ->
                context.player.heal(2)
            }
        ),

        Relic(
            id = "time_hath_come",
            name = "Time Hath Come",
            description = "Cards that remain in the room for more than 3 room refills are destroyed.",
            trigger = RelicTrigger.ON_ROOM_FILLED,
            effect = { context ->

                val currentCards = context.room.cards.filterNotNull()
                val currentIds = currentCards.map { it.id }.toSet()

                // Stop tracking cards that have left the room.
                context.gameState.cardAges.keys.retainAll(currentIds)

                for (index in context.room.cards.indices) {
                    val card = context.room.cards[index] ?: continue

                    val ages = context.gameState.cardAges

                    if (ages.containsKey(card.id)) {
                        // Card was already here during the previous room refill.
                        ages[card.id] = ages[card.id]!! + 1
                    } else {
                        // Newly added card.
                        ages[card.id] = 0
                    }

                    // Destroy cards older than 3 room refills.
                    if (ages[card.id]!! > 3) {
                        context.room.removeCard(index)
                        ages.remove(card.id)
                    }
                }
            }
        ),

        Relic(
            id = "helpful_robot",
            name = "Helpful Robot",
            description = "If an attack would leave an enemy with 1 health, deal 1 extra damage.",
            trigger = RelicTrigger.ON_ATTACK,
            effect = { context ->

                val damage = context.gameState.currentAttackDamage
                val health = context.gameState.currentMonsterHealth

                if (health - damage == 1) {
                    context.gameState.currentAttackDamage += 1
                }
            }
        ),

        Relic(
            id = "lucky_pebble",
            name = "Lucky Pebble",
            description = "If you would die, return to 1 health. Breaks after use.",
            maxUses = 1,
            trigger = RelicTrigger.ON_DAMAGE_TAKEN,
            effect = { context ->
                if (context.player.health <= 0) {
                    context.player.health = 1
                }
            }
        ),

        Relic(
            id = "ricochet",
            name = "Echo Stone",
            description = "After damaging an enemy, deal 1 damage to another random enemy.",
            trigger = RelicTrigger.ON_ENEMY_DAMAGED,
            effect = { context ->
                context.room.damageRandomEnemy(
                    exclude = context.damagedEnemy,
                    damage = 1
                )
            }
        ),

        Relic(
            id = "overkill",
            name = "Excess Hammer",
            description = "Excess damage carries over to another random enemy.",
            trigger = RelicTrigger.ON_ENEMY_DEFEATED,
            effect = { context ->
                context.room.damageRandomEnemy(
                    exclude = context.damagedEnemy,
                    damage = context.remainingDamage
                )
            }
        ),

        Relic(
            id = "heart_battery",
            name = "Heart Battery",
            description = "You can overheal by up to 3 health.",
            trigger = RelicTrigger.ON_GAME_START,
            effect = { context ->
                context.player.maxOverheal = 3
            }
        ),

        Relic(
            id = "acid_flask",
            name = "Acid Flask",
            description = "Drinking a potion deals 1 damage to a random enemy.",
            trigger = RelicTrigger.ON_POTION_USED,
            effect = { context ->

                // Find a random monster in the room.
                val enemies = context.room.cards.withIndex()
                    .filter { it.value is Monster }

                val target = enemies.randomOrNull() ?: return@Relic

                val monster = target.value as Monster
                val weakenedMonster = monster.weakenedBy(1)

                if (weakenedMonster == null) {
                    context.room.removeCard(target.index)
                    context.gameState.pendingEnemyDefeats++
                } else {
                    context.room.replaceCard(target.index, weakenedMonster)
                }
            }
        ),

        Relic(
            id = "dark_ones_blessing",
            name = "Blood Chalice",
            description = "Restore 1 HP whenever you defeat an enemy.",
            trigger = RelicTrigger.ON_ENEMY_DEFEATED,
            effect = { context ->
                context.player.heal(1)
            }
        )

    )
}
