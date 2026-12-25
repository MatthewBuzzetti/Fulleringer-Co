package com.example.emptyactivity.feature.gameplay.models.relics

import com.example.emptyactivity.feature.gameplay.models.DamageRequest
import com.example.emptyactivity.feature.gameplay.models.GameContext
import com.example.emptyactivity.feature.gameplay.models.cards.Monster
import com.example.kotlinkeep.generated.resources.Res
import com.example.kotlinkeep.generated.resources.relic_acid_flask
import com.example.kotlinkeep.generated.resources.relic_alchemists_satchel
import com.example.kotlinkeep.generated.resources.relic_amulet_of_protection
import com.example.kotlinkeep.generated.resources.relic_blood_chalice
import com.example.kotlinkeep.generated.resources.relic_crystal_orb
import com.example.kotlinkeep.generated.resources.relic_echo_stone
import com.example.kotlinkeep.generated.resources.relic_excess_hammer
import com.example.kotlinkeep.generated.resources.relic_flame_sword
import com.example.kotlinkeep.generated.resources.relic_ghost_lantern
import com.example.kotlinkeep.generated.resources.relic_golden_chalice
import com.example.kotlinkeep.generated.resources.relic_healing_potion
import com.example.kotlinkeep.generated.resources.relic_heart_battery
import com.example.kotlinkeep.generated.resources.relic_helpful_robot
import com.example.kotlinkeep.generated.resources.relic_hunters_mark
import com.example.kotlinkeep.generated.resources.relic_lucky_coin
import com.example.kotlinkeep.generated.resources.relic_lucky_pebble
import com.example.kotlinkeep.generated.resources.relic_rangers_bow
import com.example.kotlinkeep.generated.resources.relic_recyclers_charm
import com.example.kotlinkeep.generated.resources.relic_scavengers_pouch
import com.example.kotlinkeep.generated.resources.relic_sharpened_whetstone
import com.example.kotlinkeep.generated.resources.relic_shield_of_valor
import com.example.kotlinkeep.generated.resources.relic_smoke_bomb
import com.example.kotlinkeep.generated.resources.relic_snackrifice
import com.example.kotlinkeep.generated.resources.relic_thorned_whip
import com.example.kotlinkeep.generated.resources.relic_time_hath_come
import com.example.kotlinkeep.generated.resources.relic_unknown
import com.example.kotlinkeep.generated.resources.relic_vampire_fangs
import org.jetbrains.compose.resources.DrawableResource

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
            id = "flame_sword",
            name = "Flame Sword",
            description = "Heal 1 health every 3 cards played.",
            imageRes = Res.drawable.relic_flame_sword,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_CARD_PLAYED,
            effect = { context ->
                context.gameState.cardsPlayed++
                if (context.gameState.cardsPlayed % 3 == 0) {
                    context.player.heal(1)
                }
            }
        ),
        Relic(
            id = "shield_of_valor",
            name = "Shield of Valor",
            description = "Heals 1 health whenever you equip a weapon or shield.",
            imageRes = Res.drawable.relic_shield_of_valor,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_CARD_EQUIPPED,
            effect = { context -> context.player.heal(1) }
        ),
        Relic(
            id = "snackrifice",
            name = "Snackrifice",
            description = "Heal 2 health whenever you clear a room.",
            imageRes = Res.drawable.relic_snackrifice,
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
            imageRes = Res.drawable.relic_time_hath_come,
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
            imageRes = Res.drawable.relic_lucky_pebble,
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
            imageRes = Res.drawable.relic_echo_stone,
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
            imageRes = Res.drawable.relic_excess_hammer,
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
            imageRes = Res.drawable.relic_heart_battery,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_GAME_START,
            effect = { context ->
                context.player.maxOverheal = 3
            }
        ),
        Relic(
            id = "acid_flask",
            name = "Acid Flask",
            description = "Drinking a potion deals 2 damage to a random enemy.",
            imageRes = Res.drawable.relic_acid_flask,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_POTION_USED,
            effect = { context ->
                val enemies = context.room.cards.withIndex()
                    .filter { it.value is Monster }

                val target = enemies.randomOrNull() ?: return@Relic

                context.gameState.pendingDamageRequests.add(
                    DamageRequest(target.index, 2)
                )
            }
        ),
        Relic(
            id = "hunters_mark",
            name = "Hunter's Mark",
            description = "If an attack would leave an enemy with 1 health, deal 1 extra damage.",
            imageRes = Res.drawable.relic_hunters_mark,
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
            description = "Heals 3 health whenever you defeat a monster.",
            imageRes = Res.drawable.relic_blood_chalice,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_ENEMY_DEFEATED,
            effect = { context -> context.player.heal(3) }
        ),

        // ==========================================
        // NEW BALANCING & UTILITY RELICS
        // ==========================================
        Relic(
            id = "alchemists_satchel",
            name = "Alchemist's Satchel",
            description = "Heal 2 extra health whenever you use a potion.",
            imageRes = Res.drawable.relic_alchemists_satchel,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_POTION_USED,
            effect = { context -> context.player.heal(2) }
        ),
        Relic(
            id = "sharpened_whetstone",
            name = "Sharpened Whetstone",
            description = "Your attacks deal +1 damage to monsters.",
            imageRes = Res.drawable.relic_sharpened_whetstone,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_ATTACK,
            effect = { context -> context.gameState.currentAttackDamage += 1 }
        ),
        Relic(
            id = "scavengers_pouch",
            name = "Scavenger's Pouch",
            description = "Heal 2 health whenever you store a card in your backpack.",
            imageRes = Res.drawable.relic_scavengers_pouch,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_CARD_STORED,
            effect = { context -> context.player.heal(2) }
        ),
        Relic(
            id = "vampire_fangs",
            name = "Vampiric Fangs",
            description = "Whenever you heal health, deal 1 damage to a random enemy.",
            imageRes = Res.drawable.relic_vampire_fangs,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_HEALING_GIVEN,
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
            id = "ghost_lantern",
            name = "Ghost Lantern",
            description = "Heal 5 health when a room is filled and the deck is empty.",
            imageRes = Res.drawable.relic_ghost_lantern,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_ROOM_FILLED,
            effect = { context ->
                if (context.deck.isEmpty()) {
                    context.player.heal(5)
                }
            }
        ),
        Relic(
            id = "recyclers_charm",
            name = "Recycler's Charm",
            description = "Heal 1 health whenever you equip a weapon or shield.",
            imageRes = Res.drawable.relic_recyclers_charm,
            price = TEST_PRICE,
            trigger = RelicTrigger.ON_CARD_EQUIPPED,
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
    private fun resolveRelicImage(imageName: String?): DrawableResource {
        val name = imageName?.lowercase()?.trim()?.removePrefix("relic_") ?: ""
        return relicImagesById[name] ?: legacyRelicImages[name] ?: Res.drawable.relic_unknown
    }

    // The artwork of every registered relic, by id, so a relic's picture is defined only where
    // the relic itself is defined.
    private val relicImagesById: Map<String, DrawableResource> =
        defaultRelics.associate { relic -> relic.id to relic.imageRes }

    // Artwork names older database relics use that are not a relic id, kept so those relics keep
    // their picture instead of falling back to the generic chest.
    private val legacyRelicImages: Map<String, DrawableResource> = mapOf(
        "golden_chalice" to Res.drawable.relic_golden_chalice,
        "sacrificial_chalice" to Res.drawable.relic_golden_chalice,
        "rangers_bow" to Res.drawable.relic_rangers_bow,
        "helpful_robot" to Res.drawable.relic_helpful_robot,
        "crystal_orb" to Res.drawable.relic_crystal_orb,
        "thorned_whip" to Res.drawable.relic_thorned_whip,
        "amulet_of_protection" to Res.drawable.relic_amulet_of_protection,
        "lucky_coin" to Res.drawable.relic_lucky_coin,
        "healing_potion" to Res.drawable.relic_healing_potion,
        "healing_relic" to Res.drawable.relic_healing_potion,
        "smoke_bomb" to Res.drawable.relic_smoke_bomb,
        "vampiric_fangs" to Res.drawable.relic_vampire_fangs
    )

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
