package com.example.kotlinkeep.feature.shop

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.kotlinkeep.core.model.ShopItem
import com.example.kotlinkeep.data.LocalUserRepository
import com.example.kotlinkeep.data.ShopStorage
import com.example.kotlinkeep.data.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Result of trying to buy a relic in the shop.
 */
enum class PurchaseResult {
    PURCHASED,
    ALREADY_OWNED,
    NOT_ENOUGH_GOLD
}

/**
 * Where the shop's wallet comes from.
 */
sealed interface AccountSource {
    val user: User
    data class Local(override val user: User) : AccountSource
    data class Offline(override val user: User) : AccountSource
}

/**
 * Holds one signed-in account's gold and owned relics, and the shop purchase rule.
 */
class ShopState(
    private val account: AccountSource,
    private val storage: ShopStorage? = null,
    val items: List<ShopItem> = ShopCatalog.items,
    private val repository: LocalUserRepository? = null,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
) {
    private val user: User = account.user

    private var hasPendingSync = storage?.loadPendingSync() ?: false
    private var syncJob: Job? = null

    private val startingWallet: Wallet = resolveStartingWallet()

    var gold by mutableStateOf(startingWallet.gold)
        private set

    var ownedItemIds by mutableStateOf(startingWallet.relics)
        private set

    init {
        user.gold = gold
        user.relics = ownedItemIds.toList()

        storage?.saveGold(gold)
        storage?.saveOwnedItemIds(ownedItemIds)
    }

    val ownedRelics: List<ShopItem>
        get() = items.filter(::isOwned)

    fun isOwned(item: ShopItem): Boolean = item.id in ownedItemIds

    fun canAfford(item: ShopItem): Boolean = gold >= item.price

    fun earnGold(amount: Int) {
        if (amount <= 0) return

        gold += amount
        user.gold = gold
        storage?.saveGold(gold)
        saveToLocal()
    }

    fun buy(item: ShopItem): PurchaseResult {
        if (isOwned(item)) return PurchaseResult.ALREADY_OWNED
        if (!canAfford(item)) return PurchaseResult.NOT_ENOUGH_GOLD

        gold -= item.price
        ownedItemIds = ownedItemIds + item.id

        user.gold = gold
        user.relics = ownedItemIds.toList()
        storage?.saveGold(gold)
        storage?.saveOwnedItemIds(ownedItemIds)
        saveToLocal()

        return PurchaseResult.PURCHASED
    }

    fun applyLocalAccount(localAccount: User) {
        val localItemIds = toItemIds(localAccount.relics)
        gold = localAccount.gold
        ownedItemIds = localItemIds

        user.gold = gold
        user.relics = ownedItemIds.toList()
        storage?.saveGold(gold)
        storage?.saveOwnedItemIds(ownedItemIds)
    }

    private fun resolveStartingWallet(): Wallet {
        val source = account
        val savedGold = storage?.loadGold()
        val savedItemIds = storage?.loadOwnedItemIds()
        val localItemIds = toItemIds(source.user.relics)

        return when {
            source is AccountSource.Local -> Wallet(source.user.gold, localItemIds)
            else -> Wallet(savedGold ?: source.user.gold, savedItemIds ?: localItemIds)
        }
    }

    private fun saveToLocal() {
        val repo = repository ?: return
        if (user.username.isBlank()) return
        repo.updateUserWallet(user.username, gold, relicNames())
    }

    private fun relicNames(): List<String> =
        ownedItemIds.map { id -> items.firstOrNull { it.id == id }?.name ?: id }

    private fun toItemIds(entries: List<String>): Set<String> =
        entries.mapNotNull { entry ->
            val clean = entry.trim()
            if (clean.isEmpty()) {
                null
            } else {
                items.firstOrNull {
                    it.id.equals(clean, ignoreCase = true) || it.name.equals(clean, ignoreCase = true)
                }?.id ?: clean
            }
        }.toSet()

    private data class Wallet(val gold: Int, val relics: Set<String>)
}

val LocalShopState = compositionLocalOf<ShopState?> { null }
