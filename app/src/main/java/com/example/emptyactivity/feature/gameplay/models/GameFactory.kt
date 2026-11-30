package com.example.emptyactivity.feature.gameplay.models

import com.example.emptyactivity.feature.gameplay.models.cards.Card
import com.example.emptyactivity.feature.gameplay.models.cards.Monster
import com.example.emptyactivity.feature.gameplay.models.cards.Potion
import com.example.emptyactivity.feature.gameplay.models.cards.Shield
import com.example.emptyactivity.feature.gameplay.models.cards.Weapon
import com.example.emptyactivity.feature.gameplay.models.relics.Relic
import com.example.emptyactivity.feature.gameplay.models.relics.RelicManager

// Class to initialize game components.
// Creates and initializes a new game.
object GameFactory {

    const val STARTING_HEALTH = 20

    // relics: the relics the player brought (from the Adventure screen later on).
    // deckCards / shuffle: let tests build a game with a known deck order.
    fun createGame(
        relics: List<Relic> = emptyList(),
        deckCards: List<Card> = createStartingDeck(),
        shuffle: Boolean = true
    ): GameManager {
        // Create the player.
        val player = Player(
            health = STARTING_HEALTH,
            maxHealth = STARTING_HEALTH
        )

        // Create the starting deck.
        val deck = Deck(
            cards = deckCards.toMutableList()
        )
        if (shuffle) deck.shuffle()

        // Create an empty room.
        val room = Room()

        // Create the initial game state.
        val gameState = GameState()

        // Connect all game objects through GameContext.
        val context = GameContext(
            player = player,
            room = room,
            deck = deck,
            gameState = gameState
        )

        // Create the relic manager with the player's relics.
        val relicManager = RelicManager()
        relics.forEach { relicManager.addRelic(it) }

        // Create and return the game manager.
        return GameManager(
            context = context,
            relicManager = relicManager
        )
    }

    // 16 monsters, 6 weapons, 5 shields and 5 potions (32 cards).
    // Tuned spawn rates to prevent item clogging and hard stuck situations.
    fun createStartingDeck(): List<Card> {
        val monsters = listOf(
            "Rat" to 2,
            "Bat" to 3,
            "Goblin" to 4,
            "Skeleton" to 5,
            "Orc" to 6,
            "Wolf" to 7,
            "Troll" to 8
        )
        val bosses = listOf("Ogre" to 10, "Dragon" to 12)
        val weapons = listOf(
            "Dagger" to 2,
            "Club" to 3,
            "Axe" to 4,
            "Sword" to 5,
            "Mace" to 6,
            "Halberd" to 7
        )
        val shields = listOf("Buckler" to 2, "Targe" to 3, "Heater" to 4, "Kite" to 5, "Pavise" to 6)
        val potions = listOf("Tonic" to 2, "Draught" to 3, "Potion" to 4, "Elixir" to 5, "Brew" to 6)

        val deck = mutableListOf<Card>()
        for ((name, value) in monsters) {
            repeat(2) { copy ->
                deck.add(Monster(cardId("monster", name, copy), name, "Deals $value damage.", value))
            }
        }
        for ((name, value) in bosses) {
            deck.add(Monster(cardId("monster", name), name, "Deals $value damage.", value))
        }
        for ((name, value) in weapons) {
            deck.add(Weapon(cardId("weapon", name), name, "Hits a monster for $value, then breaks.", value))
        }
        for ((name, value) in shields) {
            deck.add(Shield(cardId("shield", name), name, "Absorbs up to $value damage.", value))
        }
        for ((name, value) in potions) {
            deck.add(Potion(cardId("potion", name), name, "Restores $value health.", value))
        }
        return deck
    }

    /**
     * Creates a seeded deck specifically ordered for the guided tutorial:
     * Cell 0: Dagger (Weapon)
     * Cell 1: Goblin (Monster)
     * Cell 2: Tonic (Potion)
     * Cell 3: Rat (Monster)
     * Followed by the rest of a standard starting deck.
     */
    fun createTutorialDeck(): List<Card> {
        val tutorialPreset = listOf(
            Weapon("tut_weapon_dagger", "Dagger", "Hits a monster for 4, then breaks.", 4),
            Monster("tut_monster_goblin", "Goblin", "Deals 3 damage.", 3),
            Shield("tut_shield_buckler", "Buckler", "Absorbs up to 2 damage.", 2),
            Potion("tut_potion_tonic", "Tonic", "Restores 4 health.", 4),
            Monster("tut_monster_bat", "Bat", "Deals 3 damage.", 3)
        )
        return tutorialPreset + createStartingDeck()
    }

    /** Creates a game seeded for the interactive tutorial. */
    fun createTutorialGame(relics: List<Relic> = emptyList()): GameManager =
        createGame(relics = relics, deckCards = createTutorialDeck(), shuffle = false)

    private fun cardId(type: String, name: String, copy: Int = 0): String =
        "${type}_${name.lowercase()}_$copy"
}
