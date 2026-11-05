package com.example.emptyactivity.feature.gameplay.models
import com.example.emptyactivity.feature.gameplay.models.cards.Card

// Room class that holds the cards in the room. With functions to add and remove cards, also checks if the room is full or empty or if it is cleared.
class Room {

    // TODO MAKE THIS A CONST IN A CONFIG
    val CARDS_TO_CLEAR = 3
    val MAX_CARDS = 4

    val cards = MutableList<Card?>(4) { null }

    // adds card to closest available slot, does nothing if there's no spot to add
    fun addCard(card: Card) {
        val emptyIndex = cards.indexOfFirst { it == null }

        if (emptyIndex != -1) {
            cards[emptyIndex] = card
        }
    }

    // removes card and returns it if the index is valid, otherwise returns null.
    fun removeCard(index: Int): Card? {
        if (index !in cards.indices) return null

        val card = cards[index]
        cards[index] = null

        return card
    }

    // checks if the room is full
    fun isFull(): Boolean {
        return cards.none { it == null }
    }

    // checks if the room is empty
    fun isEmpty(): Boolean {
        return cards.all { it == null }
    }

    // checks if the room is cleared, meaning new cards must be drawn until full
    fun isCleared(): Boolean = cards.size == CARDS_TO_CLEAR
}
