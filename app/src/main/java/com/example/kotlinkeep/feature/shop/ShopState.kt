package com.example.kotlinkeep.feature.shop

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.kotlinkeep.core.model.ShopItem
import com.example.kotlinkeep.data.FakeShopRelics
import com.example.kotlinkeep.data.ShopStorage
import com.example.kotlinkeep.data.User

/**
 * Result of trying to buy a relic in the shop.
 */
enum class PurchaseResult {
    PURCHASED,
    ALREADY_OWNED,
    NOT_ENOUGH_GOLD
}

/**
 * Holds one signed-in account's gold and owned relics, and the shop purchase rule.
 *
 * The values start from the account's record in the dummy user database and, when something
 * was saved on this device, from [ShopStorage]. A successful purchase updates the account,
 * the local save, and this state together, so the relic selection later sees the same data.
 *
 * @param user The signed-in dummy account that owns this wallet.
 * @param storage Local store for this account's wallet and relics; null keeps it in memory.
 * @param items The relics sold in the shop.
 */
class ShopState(
    private val user: User,
    private val storage: ShopStorage? = null,
    val items: List<ShopItem> = FakeShopRelics.items
) {
    var gold by mutableStateOf(storage?.loadGold() ?: user.gold)
        private set

    var ownedItemIds by mutableStateOf(storage?.loadOwnedItemIds() ?: user.relics.toSet())
        private set

    var selectedRelicIds by mutableStateOf<List<String?>>(listOf(null, null, null))
        private set

    init {
        // The dummy account mirrors whatever was saved on this device.
        user.gold = gold
        user.relics = ownedItemIds.toList()
    }

    /** Relics already bought, ready to be offered in the adventure relic selection. */
    val ownedRelics: List<ShopItem>
        get() = items.filter(::isOwned)

    /** True when this account already bought [item]. */
    fun isOwned(item: ShopItem): Boolean = item.id in ownedItemIds

    /** True when this account holds at least the price of [item]. */
    fun canAfford(item: ShopItem): Boolean = gold >= item.price

    fun setSelectedRelic(index: Int, relicId: String?) {
        val updated = selectedRelicIds.toMutableList()
        if (relicId != null) {
            val previousSlot = updated.indexOf(relicId)
            if (previousSlot >= 0) {
                updated[previousSlot] = null
            }
        }
        if (index in updated.indices) {
            updated[index] = relicId
            selectedRelicIds = updated
        }
    }

    /**
     * Attempts to buy [item] for the signed-in account.
     *
     * The relic is only handed over when it is not already owned and the account has enough
     * gold; otherwise the wallet is left untouched and the refusal is reported back.
     *
     * @return [PurchaseResult.PURCHASED] on success, or why the purchase was refused.
     */
    fun buy(item: ShopItem): PurchaseResult {
        if (isOwned(item)) return PurchaseResult.ALREADY_OWNED
        if (!canAfford(item)) return PurchaseResult.NOT_ENOUGH_GOLD

        gold -= item.price
        ownedItemIds = ownedItemIds + item.id

        // Keep the dummy account and the device save in sync with the purchase.
        user.gold = gold
        user.relics = ownedItemIds.toList()
        storage?.saveGold(gold)
        storage?.saveOwnedItemIds(ownedItemIds)

        return PurchaseResult.PURCHASED
    }
}

/**
 * The shop wallet of the signed-in player, supplied by `CompositionLocalProvider` in the app
 * navigation. Screens that need the player's relics (for example the adventure slots) read it
 * from here instead of having it passed through their call arguments.
 *
 * It is null when no account is signed in.
 */
val LocalShopState = compositionLocalOf<ShopState?> { null }
