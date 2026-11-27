package com.example.emptyactivity.feature.gameplay.models.relics

import com.example.emptyactivity.feature.gameplay.models.DamageRequest
import com.example.emptyactivity.feature.gameplay.models.GameContext
import com.example.emptyactivity.feature.gameplay.models.cards.Monster
import com.example.kotlinkeep.R

// The relic catalogue: every relic the shop sells and a run can equip.
//
// Every RelicTrigger has at least one relic, so each trigger can be seen working in a run. Most
// effects move the hero's health, which is visible in the HP bar; the start-of-run relics cost
// health instead of healing, so they show even at full health.
object RelicRegistry {

    // Gold most of the test relics cost, cheap enough to buy the set quickly.
    private const val TEST_PRICE = 25

    val defaultRelics = listOf(
        Relic(
            id = "sacrificial_chalice",
            name = "Sacrificial Chalice",
            description = "Costs 1 health when the run starts.",
            imageRes = R.drawable.relic_golden_chalice,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_GAME_START,
            effect = { context -> context.player.takeDamage(1) }
        ),
        Relic(
            id = "rangers_bow",
            name = "Ranger's Bow",
            description = "Heals 1 health at the start of each turn.",
            imageRes = R.drawable.relic_rangers_bow,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_TURN_START,
            effect = { context -> context.player.heal(1) }
        ),
        Relic(
            id = "helpful_robot",
            name = "Helpful Robot",
            description = "Heals 1 health at the end of each turn.",
            imageRes = R.drawable.relic_helpful_robot,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_TURN_END,
            effect = { context -> context.player.heal(1) }
        ),
        Relic(
            id = "flame_sword",
            name = "Flame Sword",
            description = "Heals 1 health whenever you play a card.",
            imageRes = R.drawable.relic_flame_sword,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_CARD_PLAYED,
            effect = { context -> context.player.heal(1) }
        ),
        Relic(
            id = "crystal_orb",
            name = "Crystal Orb",
            description = "Costs 1 health when you enter the dungeon.",
            imageRes = R.drawable.relic_crystal_orb,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_DUNGEON_ENTER,
            effect = { context -> context.player.takeDamage(1) }
        ),
        Relic(
            id = "thorned_whip",
            name = "Thorned Whip",
            description = "Heals 2 health whenever a monster is defeated.",
            imageRes = R.drawable.relic_thorned_whip,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_ENEMY_DEFEATED,
            effect = { context -> context.player.heal(2) }
        ),
        Relic(
            id = "amulet_of_protection",
            name = "Amulet of Protection",
            description = "Heals 1 health after you take damage.",
            imageRes = R.drawable.relic_amulet_of_protection,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_DAMAGE_TAKEN,
            effect = { context -> context.player.heal(1) }
        ),
        Relic(
            id = "lucky_coin",
            name = "Lucky Coin",
            description = "Heals 1 extra health whenever you are healed.",
            imageRes = R.drawable.relic_lucky_coin,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_HEALING_GIVEN,
            effect = { context -> context.player.heal(1) }
        ),
        Relic(
            id = "healing_relic",
            name = "Healing Relic",
            description = "Heals 5 health when a room is cleared.",
            imageRes = R.drawable.relic_healing_potion,
            trigger = RelicTrigger.ON_ROOM_CLEARED,
            effect = { context ->
                context.player.heal(5)
            }
        ),
        Relic(
            id = "shield_of_valor",
            name = "Shield of Valor",
            description = "Heals 1 health whenever you equip a weapon or shield.",
            imageRes = R.drawable.relic_shield_of_valor,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_CARD_EQUIPPED,
            effect = { context -> context.player.heal(1) }
        ),
        Relic(
            id = "smoke_bomb",
            name = "Smoke Bomb",
            description = "Heals 1 health whenever you store a card.",
            imageRes = R.drawable.relic_smoke_bomb,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_CARD_STORED,
            effect = { context -> context.player.heal(1) }
        ),
        Relic(
            id = "sealed_chest",
            name = "Sealed Chest",
            description = "Heals 1 health whenever a new room is drawn.",
            imageRes = R.drawable.relic_unknown,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_ROOM_FILLED,
            effect = { context -> context.player.heal(1) }
        ),
        Relic(
            id = "snackrifice",
            name = "Snackrifice",
            description = "Heal 2 health whenever you clear a room.",
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_ROOM_CLEARED,
            effect = { context ->
                context.player.heal(2)
            }
        ),
        Relic(
            id = "time_hath_come",
            name = "Time Hath Come",
            description = "Cards that remain in the room for more than 3 room refills are destroyed.",
            price = TEST_PRICE,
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
            id = "lucky_pebble",
            name = "Lucky Pebble",
            description = "If you would die, return to 1 health. Breaks after use.",
            maxUses = 1,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_DAMAGE_TAKEN,
            effect = { context ->
                if (context.player.health <= 0) {
                    context.player.health = 1
                }
            }
        ),
        Relic(
            id = "echo_stone",
            name = "Echo Stone",
            description = "After damaging a monster, deal 1 damage to another random monster.",
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_ENEMY_DAMAGED,
            effect = { context ->
                if (context.gameState.echoStoneTriggeredThisChain) return@Relic

                val damagedId = context.gameState.currentDamagedMonsterId

                val targets = context.room.cards.withIndex()
                    .filter { entry ->
                        val card = entry.value
                        card is Monster && card.id != damagedId
                    }

                val target = targets.randomOrNull() ?: return@Relic

                context.gameState.echoStoneTriggeredThisChain = true
                context.gameState.pendingDamageRequests.add(
                    DamageRequest(target.index, 1)
                )
            }
        ),
        Relic(
            id = "excess_hammer",
            name = "Excess Hammer",
            description = "Excess damage from defeating a monster is dealt to another random monster.",
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_ENEMY_DEFEATED,
            effect = { context ->
                val damage = context.gameState.currentOverkillDamage
                context.gameState.currentOverkillDamage = 0

                if (damage > 0) {
                    val targets = context.room.cards.withIndex()
                        .filter { it.value is Monster }

                    val target = targets.randomOrNull() ?: return@Relic

                    context.gameState.pendingDamageRequests.add(
                        DamageRequest(target.index, damage)
                    )
                }
            }
        ),
        Relic(
            id = "heart_battery",
            name = "Heart Battery",
            description = "You can overheal by up to 3 health.",
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_GAME_START,
            effect = { context ->
                context.player.maxOverheal = 3
            }
        ),
        Relic(
            id = "acid_flask",
            name = "Acid Flask",
            description = "Drinking a potion deals 1 damage to a random enemy.",
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_POTION_USED,
            effect = { context ->
                val enemies = context.room.cards.withIndex()
                    .filter { it.value is Monster }

                val target = enemies.randomOrNull() ?: return@Relic

                context.gameState.pendingDamageRequests.add(
                    DamageRequest(target.index, 1)
                )
            }
        ),
        Relic(
            id = "hunters_mark",
            name = "Hunter's Mark",
            description = "If an attack would leave an enemy with 1 health, deal 1 extra damage.",
            imageRes = R.drawable.relic_flame_sword,
            price = TEST_PRICE,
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
            id = "blood_chalice",
            name = "Blood Chalice",
            description = "Heals 1 health whenever you defeat a monster.",
            imageRes = R.drawable.relic_golden_chalice,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_ENEMY_DEFEATED,
            effect = { context -> context.player.heal(1) }
        )
    )

    private var customRelics = listOf<Relic>()

    val allRelics: List<Relic>
        get() {
            val map = defaultRelics.associateBy { it.id }.toMutableMap()
            for (r in customRelics) {
                map[r.id] = r
            }
            return map.values.toList()
        }

    fun updateFromMaps(maps: List<Map<String, Any>>) {
        customRelics = maps.map(::parseRelic)
    }

    private fun parseRelic(map: Map<String, Any>): Relic {
        val id = (map["id"] as? String)?.trim().takeIf { !it.isNullOrEmpty() } ?: "unknown_relic"
        val name = (map["name"] as? String) ?: id
        val description = (map["description"] as? String) ?: ""
        val price = (map["price"] as? Number)?.toInt() ?: TEST_PRICE
        val triggerStr = (map["trigger"] as? String) ?: "ON_TURN_START"
        val imageName = (map["imageName"] as? String) ?: (map["imageRes"] as? String) ?: id

        val existing = defaultRelics.firstOrNull { it.id.equals(id, ignoreCase = true) }
        val trigger = parseRelicTrigger(triggerStr)
        val imageRes = resolveRelicImage(imageName)
        val effect = existing?.effect ?: createDefaultEffect(description)

        return Relic(
            id = id,
            name = name,
            description = description,
            imageRes = imageRes,
            price = price,
            trigger = trigger,
            effect = effect
        )
    }

    private fun parseRelicTrigger(triggerStr: String?): RelicTrigger {
        return try {
            RelicTrigger.valueOf(triggerStr?.uppercase()?.trim() ?: "ON_TURN_START")
        } catch (e: Exception) {
            RelicTrigger.ON_TURN_START
        }
    }

    // Artwork name as stored in the database ("relic_flame_sword") or a relic id
    // ("flame_sword"), mapped to the drawable bundled with the app.
    private fun resolveRelicImage(imageName: String?): Int {
        val name = imageName?.lowercase()?.trim()?.removePrefix("relic_")
        return when (name) {
            "golden_chalice", "blood_chalice", "sacrificial_chalice" -> R.drawable.relic_golden_chalice
            "rangers_bow" -> R.drawable.relic_rangers_bow
            "helpful_robot" -> R.drawable.relic_helpful_robot
            "flame_sword" -> R.drawable.relic_flame_sword
            "crystal_orb" -> R.drawable.relic_crystal_orb
            "thorned_whip" -> R.drawable.relic_thorned_whip
            "amulet_of_protection" -> R.drawable.relic_amulet_of_protection
            "lucky_coin" -> R.drawable.relic_lucky_coin
            "healing_potion", "healing_relic" -> R.drawable.relic_healing_potion
            "shield_of_valor" -> R.drawable.relic_shield_of_valor
            "smoke_bomb" -> R.drawable.relic_smoke_bomb
            "lucky_pebble" -> R.drawable.relic_lucky_pebble
            else -> R.drawable.relic_unknown
        }
    }

    // What a relic added in the database does when it has no code behind it: the first number in
    // its description is how much health it costs or heals.
    private fun createDefaultEffect(description: String): (GameContext) -> Unit {
        val amount = Regex("(\\d+)").find(description)?.value?.toInt() ?: 1
        val isDamage = description.contains("cost", ignoreCase = true) ||
            description.contains("damage", ignoreCase = true) ||
            description.contains("lose", ignoreCase = true)
        return { context ->
            if (isDamage) {
                context.player.takeDamage(amount)
            } else {
                context.player.heal(amount)
            }
        }
    }

    // Returns the relic with this id, or null if it has no gameplay effect yet.
    // The ids are the same ones the shop and the adventure screen use (e.g. "healing_relic"),
    // so every relic registered here is sellable, ownable and usable in a run.
    fun find(id: String): Relic? = allRelics.firstOrNull { it.id.equals(id, ignoreCase = true) }

    // The gameplay relics for the ids picked on the adventure screen (empty slots and ids
    // without an effect yet are skipped).
    fun findAll(ids: List<String?>): List<Relic> = ids.filterNotNull().mapNotNull(::find)
}
