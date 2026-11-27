package com.example.kotlinkeep.feature.shop

import com.example.kotlinkeep.data.User
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShopStatePurchaseTest {

    private fun shop(gold: Int = 300, relics: List<String> = emptyList()) =
        ShopState(account = AccountSource.Offline(User(username = "tester", gold = gold, relics = relics)))

    private fun ShopState.relic(id: String) = items.first { it.id == id }

    @Test
    fun buyingARelicDeductsItsPriceAndAddsItToTheWallet() {
        val shop = shop(gold = 300)
        val potion = shop.relic("healing_potion")

        val result = shop.buy(potion)

        assertEquals(PurchaseResult.PURCHASED, result)
        assertEquals(300 - potion.price, shop.gold)
        assertTrue(shop.isOwned(potion))
    }

    @Test
    fun aRelicCannotBeBoughtTwice() {
        val shop = shop(gold = 300)
        val potion = shop.relic("healing_potion")
        shop.buy(potion)

        val result = shop.buy(potion)

        assertEquals(PurchaseResult.ALREADY_OWNED, result)
        assertEquals(300 - potion.price, shop.gold)
    }

    @Test
    fun aRelicThatCostsMoreThanTheWalletIsRefused() {
        val shop = shop(gold = 10)
        val potion = shop.relic("healing_potion")

        val result = shop.buy(potion)

        assertEquals(PurchaseResult.NOT_ENOUGH_GOLD, result)
        assertEquals(10, shop.gold)
        assertFalse(shop.isOwned(potion))
    }

    @Test
    fun aRelicStoredByDisplayNameCountsAsOwned() {
        val shop = shop(relics = listOf("Lucky Coin"))

        assertEquals(listOf("lucky_coin"), shop.ownedRelics.map { it.id })
        assertTrue(shop.isOwned(shop.relic("lucky_coin")))
    }
}
