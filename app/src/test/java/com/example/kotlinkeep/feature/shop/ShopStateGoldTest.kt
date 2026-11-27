package com.example.kotlinkeep.feature.shop

import com.example.kotlinkeep.data.User
import org.junit.Assert.assertEquals
import org.junit.Test

class ShopStateGoldTest {

    @Test
    fun earnedGoldIsAddedToTheWalletAndTheAccount() {
        val user = User(username = "tester", gold = 40)
        val shop = ShopState(account = AccountSource.Offline(user))

        shop.earnGold(125)

        assertEquals(165, shop.gold)
        assertEquals(165, user.gold)
    }

    @Test
    fun earningNothingOrANegativeAmountChangesNothing() {
        val shop = ShopState(account = AccountSource.Offline(User(username = "tester", gold = 40)))

        shop.earnGold(0)
        shop.earnGold(-10)

        assertEquals(40, shop.gold)
    }
}
