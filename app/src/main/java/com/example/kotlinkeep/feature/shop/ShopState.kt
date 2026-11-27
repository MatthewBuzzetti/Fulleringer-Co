package com.example.kotlinkeep.feature.shop

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.kotlinkeep.core.model.ShopItem
import com.example.kotlinkeep.data.FakeShopRelics
import com.example.kotlinkeep.data.FirestoreRepository
import com.example.kotlinkeep.data.ShopStorage
import com.example.kotlinkeep.data.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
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
 * Holds one signed-in account's gold and owned relics, and the shop purchase rule.
 *
 * The values start from the account's record in Firestore (falling back to what was saved on
 * this device) and every change is written back to both the database and the local save, so the
 * wallet and the bought relics follow the account rather than just this device.
 *
 * A change made while the database cannot be reached is marked as pending on the device and
 * pushed again until it gets through, so the next database read never throws it away. Once the
 * write lands the database is the source of truth again.
 *
 * Relics in the database may be stored by id or by display name, so owned entries are turned
 * into shop item ids when this state is created.
 *
 * @param user The signed-in account that owns this wallet.
 * @param storage Local store for this account's wallet and relics; null keeps it in memory.
 * @param items The relics sold in the shop.
 * @param repository Firestore repository for the users collection; null keeps changes local.
 * @param scope Scope the database writes run on (the composition scope in the app).
 */
class ShopState(
    private val user: User,
    private val storage: ShopStorage? = null,
    val items: List<ShopItem> = FakeShopRelics.items,
    private val repository: FirestoreRepository? = null,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
    /**
     * True when [user] was successfully read from Firestore, which makes the database values the
     * source of truth. When the read failed (offline), the wallet saved on this device is used
     * as the fallback instead.
     */
    private val loadedFromDatabase: Boolean = false
) {
    /** True while this device holds wallet changes the database has not accepted yet. */
    private var hasPendingSync = storage?.loadPendingSync() ?: false

    private var syncJob: Job? = null

    var gold by mutableStateOf(
        when {
            // An unsynced wallet is newer than the database copy, so it is kept and pushed.
            hasPendingSync -> storage?.loadGold() ?: user.gold
            loadedFromDatabase -> user.gold
            else -> storage?.loadGold() ?: user.gold
        }
    )
        private set

    var ownedItemIds by mutableStateOf(
        when {
            // Unsynced purchases are kept, together with whatever the database already has.
            hasPendingSync -> storage?.loadOwnedItemIds().orEmpty() + toItemIds(user.relics)
            loadedFromDatabase -> toItemIds(user.relics)
            else -> storage?.loadOwnedItemIds() ?: toItemIds(user.relics)
        }
    )
        private set

    init {
        // The account mirrors whatever was loaded, so the rest of the app sees the same values.
        user.gold = gold
        user.relics = ownedItemIds.toList()

        // The device save caches the database values, so an offline launch has something to use.
        storage?.saveGold(gold)
        storage?.saveOwnedItemIds(ownedItemIds)

        // Changes that never reached the database are pushed again instead of being dropped.
        if (hasPendingSync) {
            startDatabaseSync()
        }
    }

    /** Relics already bought, ready to be offered in the adventure relic selection. */
    val ownedRelics: List<ShopItem>
        get() = items.filter(::isOwned)

    /** True when this account already bought [item]. */
    fun isOwned(item: ShopItem): Boolean = item.id in ownedItemIds

    /** True when this account holds at least the price of [item]. */
    fun canAfford(item: ShopItem): Boolean = gold >= item.price

    /**
     * Adds gold the player earned in a run (see GameManager.endGame) to this account, and saves
     * it on the device and in the database like a purchase does.
     */
    fun earnGold(amount: Int) {
        if (amount <= 0) return

        gold += amount
        user.gold = gold
        storage?.saveGold(gold)
        saveToDatabase()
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

        // Keep the account, the device save and the database in sync with the purchase.
        user.gold = gold
        user.relics = ownedItemIds.toList()
        storage?.saveGold(gold)
        storage?.saveOwnedItemIds(ownedItemIds)
        saveToDatabase()

        return PurchaseResult.PURCHASED
    }

    /**
     * Marks the wallet as changed on this device and starts writing it to Firestore.
     *
     * The pending mark is saved before the write starts, so a change outlives an unreachable
     * database (or the app closing) and is pushed again instead of being overwritten by the next
     * database read.
     */
    private fun saveToDatabase() {
        if (repository == null || user.username.isBlank()) return

        hasPendingSync = true
        storage?.savePendingSync(true)
        startDatabaseSync()
    }

    /**
     * Pushes pending changes to Firestore, retrying until the write gets through. The pending
     * mark is cleared only after a successful write, so the database is not treated as the
     * source of truth while changes are still waiting.
     */
    private fun startDatabaseSync() {
        val repository = repository ?: return
        if (syncJob?.isActive == true) return

        syncJob = scope.launch {
            while (hasPendingSync) {
                if (pushWallet(repository)) {
                    hasPendingSync = false
                    storage?.savePendingSync(false)
                } else {
                    delay(RETRY_DELAY_MS)
                }
            }
        }
    }

    /**
     * Writes the current gold and owned relics to the signed-in user's document in Firestore.
     *
     * The document is created when it does not exist yet (for example an account made outside
     * the app), so a purchase is never silently dropped.
     *
     * @return true once the database holds this wallet.
     */
    private suspend fun pushWallet(repository: FirestoreRepository): Boolean {
        val savedUser = user.copy(gold = gold, relics = relicNames())
        val updated = repository.updateUserGold(savedUser.username, savedUser.gold) &&
            repository.updateUserRelics(savedUser.username, savedUser.relics)
        return updated || repository.saveUser(savedUser)
    }

    /**
     * The owned relics in the format the user documents use: display names, in shop order.
     * Entries that do not belong to the shop catalogue are kept unchanged.
     */
    private fun relicNames(): List<String> =
        ownedItemIds.map { id -> items.firstOrNull { it.id == id }?.name ?: id }

    /** Turns stored owned relics (ids or display names) into shop item ids. */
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

    private companion object {
        /** How long to wait before pushing pending changes again after a failed write. */
        const val RETRY_DELAY_MS = 10_000L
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
