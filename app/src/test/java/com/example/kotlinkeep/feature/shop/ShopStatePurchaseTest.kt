package com.example.kotlinkeep.feature.shop

import com.example.emptyactivity.feature.gameplay.models.relics.RelicRegistry
import com.example.kotlinkeep.data.User
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShopStatePurchaseTest {

    /** A relic the shop sells, used for the purchase rules below. */
    private val healingRelicId = "healing_relic"

    private fun shop(gold: Int = 300, relics: List<String> = emptyList()) =
        ShopState(account = AccountSource.Offline(User(username = "tester", gold = gold, relics = relics)))

    private fun ShopState.relic(id: String) = items.first { it.id == id }

    @Test
    fun theShopSellsEveryRelicFromTheGameplayRegistry() {
        val shop = shop()

        assertEquals(RelicRegistry.allRelics.map { it.id }, shop.items.map { it.id })
        assertEquals(RelicRegistry.allRelics.map { it.price }, shop.items.map { it.price })
    }

    @Test
    fun buyingARelicDeductsItsPriceAndAddsItToTheWallet() {
        val shop = shop(gold = 300)
        val relic = shop.relic(healingRelicId)

        val result = shop.buy(relic)

        assertEquals(PurchaseResult.PURCHASED, result)
        assertEquals(300 - relic.price, shop.gold)
        assertTrue(shop.isOwned(relic))
    }

    @Test
    fun aRelicCannotBeBoughtTwice() {
        val shop = shop(gold = 300)
        val relic = shop.relic(healingRelicId)
        shop.buy(relic)

        val result = shop.buy(relic)

        assertEquals(PurchaseResult.ALREADY_OWNED, result)
        assertEquals(300 - relic.price, shop.gold)
    }

    @Test
    fun aRelicThatCostsMoreThanTheWalletIsRefused() {
        val shop = shop(gold = 10)
        val relic = shop.relic(healingRelicId)

        val result = shop.buy(relic)

        assertEquals(PurchaseResult.NOT_ENOUGH_GOLD, result)
        assertEquals(10, shop.gold)
        assertFalse(shop.isOwned(relic))
    }

    @Test
    fun aRelicStoredByDisplayNameCountsAsOwned() {
        val shop = shop(relics = listOf("Healing Relic"))

        assertEquals(listOf(healingRelicId), shop.ownedRelics.map { it.id })
        assertTrue(shop.isOwned(shop.relic(healingRelicId)))
    }
}
