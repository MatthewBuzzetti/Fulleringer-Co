package com.example.emptyactivity.feature.gameplay.models

import com.example.emptyactivity.feature.gameplay.models.cards.Card

class Deck(
    // list of cards in the deck.
    val cards: MutableList<Card> = mutableListOf()
) {

    // takes a card as a param, adds it into the deck.
    fun addCard(card: Card) {
        cards.add(card)
    }

    // removes a specific card from the deck, (don't think we will need this but just in case).
    fun removeCard(card: Card) {
        cards.remove(card)
    }

    // returns the first card in the deck, removing it from the deck
    fun drawCard(): Card? {
        if (cards.isEmpty()) return null

        return cards.removeAt(0)
    }

    // shuffles the deck in a random order.
    fun shuffle() {
        cards.shuffle()
    }

    // number of cards left in the deck.
    val size: Int
        get() = cards.size

    // checks if there are no cards left to draw.
    fun isEmpty(): Boolean = cards.isEmpty()
}
