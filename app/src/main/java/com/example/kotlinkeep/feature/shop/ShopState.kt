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
 * Where the shop's wallet comes from.
 *
 * The shop is given either the account read from Firestore or the fact that the read failed, so
 * the database-first rule follows from constructing a [ShopState] instead of from a separate
 * flag that a call site could forget.
 */
sealed interface AccountSource {
    /** The account identity, plus the account's wallet when the database was read. */
    val user: User

    /** The account record read from Firestore, whose wallet is the source of truth. */
    data class Database(override val user: User) : AccountSource

    /** Firestore could not be read; [user] only supplies the account identity. */
    data class Offline(override val user: User) : AccountSource
}

/**
 * Holds one signed-in account's gold and owned relics, and the shop purchase rule.
 *
 * The wallet opens from the database when the account was read from Firestore, and from the
 * device save when it was not. A change made while the database cannot be reached is marked as
 * pending on the device and pushed again until it gets through, so the next database read never
 * throws it away; once the write lands the database is the source of truth again.
 *
 * The account can be re-applied while the screen is open (see [applyDatabaseAccount]), so a
 * session that started offline switches to the database values when the connection returns.
 *
 * Relics in the database may be stored by id or by display name, so owned entries are turned
 * into shop item ids when this state is created.
 *
 * @param account The account read from Firestore, or the offline fallback.
 * @param storage Local store for this account's wallet and relics; null keeps it in memory.
 * @param items The relics sold in the shop.
 * @param repository Firestore repository for the users collection; null keeps changes local.
 * @param scope Scope the database writes run on (the composition scope in the app).
 */
class ShopState(
    private val account: AccountSource,
    private val storage: ShopStorage? = null,
    val items: List<ShopItem> = FakeShopRelics.items,
    private val repository: FirestoreRepository? = null,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
) {
    private val user: User = account.user

    /** True while this device holds wallet changes the database has not accepted yet. */
    private var hasPendingSync = storage?.loadPendingSync() ?: false

    private var syncJob: Job? = null

    /** The wallet this shop opens with; resolved once, before any purchase. */
    private val startingWallet: Wallet = resolveStartingWallet()

    var gold by mutableStateOf(startingWallet.gold)
        private set

    var ownedItemIds by mutableStateOf(startingWallet.relics)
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
     * Takes the wallet from an account that was just read from Firestore, so a session that
     * started offline switches to the database values once the connection returns.
     *
     * While this device still has unsynced changes they are kept and pushed instead of being
     * overwritten by the older database copy; a relic the database already knows about is never
     * dropped either way.
     */
    fun applyDatabaseAccount(databaseAccount: User) {
        val databaseItemIds = toItemIds(databaseAccount.relics)

        if (hasPendingSync) {
            ownedItemIds = ownedItemIds + databaseItemIds
        } else {
            gold = databaseAccount.gold
            ownedItemIds = databaseItemIds
        }

        user.gold = gold
        user.relics = ownedItemIds.toList()
        storage?.saveGold(gold)
        storage?.saveOwnedItemIds(ownedItemIds)
    }

    /**
     * Works out the wallet to open the shop with.
     *
     * The pending mark is part of this one decision rather than a second rule: an unsynced
     * wallet is kept and pushed again, an account read from Firestore otherwise wins over the
     * device save, and the device save is used only when the read failed.
     */
    private fun resolveStartingWallet(): Wallet {
        val source = account
        val savedGold = storage?.loadGold()
        val savedItemIds = storage?.loadOwnedItemIds()
        val databaseItemIds = toItemIds(source.user.relics)

        return when {
            // Unsynced purchases are kept, together with whatever the database already has.
            hasPendingSync -> Wallet(
                gold = savedGold ?: source.user.gold,
                relics = savedItemIds.orEmpty() + databaseItemIds
            )
            source is AccountSource.Database -> Wallet(source.user.gold, databaseItemIds)
            else -> Wallet(savedGold ?: source.user.gold, savedItemIds ?: databaseItemIds)
        }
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
     * Only the wallet fields are written (as a merge), so the write creates a missing account
     * document without replacing it, and a failed sync can never strip account data this app
     * does not model.
     *
     * @return true once the database holds this wallet.
     */
    private suspend fun pushWallet(repository: FirestoreRepository): Boolean =
        repository.updateUserWallet(user.username, gold, relicNames())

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

    /** A resolved starting wallet. */
    private data class Wallet(val gold: Int, val relics: Set<String>)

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
