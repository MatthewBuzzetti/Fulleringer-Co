package com.example.kotlinkeep.data

/**
 * Local persistence for one account's shop wallet and bought relics across platforms.
 *
 * Stores wallet state in memory per account.
 *
 * @param context Optional context for platform compatibility.
 * @param username The signed-in account these values belong to.
 */
class ShopStorage(context: Any? = null, private val username: String = "") {
    private companion object {
        val inMemoryGold = mutableMapOf<String, Int>()
        val inMemoryRelics = mutableMapOf<String, Set<String>>()
        val inMemorySync = mutableMapOf<String, Boolean>()
    }

    private val userKey: String = username.trim().lowercase()

    /** Reads the saved gold for this account, or null if nothing was saved yet. */
    fun loadGold(): Int? = inMemoryGold[userKey]

    /** Saves the current gold balance for this account. */
    fun saveGold(gold: Int) {
        inMemoryGold[userKey] = gold
    }

    /** Reads the ids of every relic this account owns, or null if nothing was saved yet. */
    fun loadOwnedItemIds(): Set<String>? = inMemoryRelics[userKey]

    /** Saves the ids of every relic this account owns. */
    fun saveOwnedItemIds(ownedItemIds: Set<String>) {
        inMemoryRelics[userKey] = ownedItemIds
    }

    /** True when the saved wallet has changes pending sync. */
    fun loadPendingSync(): Boolean = inMemorySync[userKey] ?: false

    /** Records whether this account's saved wallet has changes pending sync. */
    fun savePendingSync(pending: Boolean) {
        inMemorySync[userKey] = pending
    }
}
