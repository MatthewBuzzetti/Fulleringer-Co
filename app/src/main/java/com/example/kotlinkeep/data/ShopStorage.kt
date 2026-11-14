package com.example.kotlinkeep.data

import android.content.Context

/**
 * Local persistence for one account's shop wallet and bought relics.
 *
 * There is no database yet, so purchases are written to SharedPreferences on the device.
 * Every value is keyed by username, so each dummy account keeps its own gold and relics.
 * These are the values the adventure relic selection can read later to know what the
 * signed-in player is allowed to take into a run.
 *
 * @param context Any context; the application context is used internally.
 * @param username The signed-in account these values belong to.
 */
class ShopStorage(context: Context, username: String) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val goldKey = keyFor(KEY_GOLD, username)
    private val ownedIdsKey = keyFor(KEY_OWNED_IDS, username)

    /** Reads the saved gold for this account, or null if nothing was saved yet. */
    fun loadGold(): Int? = if (prefs.contains(goldKey)) prefs.getInt(goldKey, 0) else null

    /** Saves the current gold balance for this account. */
    fun saveGold(gold: Int) {
        prefs.edit().putInt(goldKey, gold).apply()
    }

    /** Reads the ids of every relic this account owns, or null if nothing was saved yet. */
    fun loadOwnedItemIds(): Set<String>? =
        if (prefs.contains(ownedIdsKey)) prefs.getStringSet(ownedIdsKey, emptySet())?.toSet().orEmpty() else null

    /** Saves the ids of every relic this account owns. */
    fun saveOwnedItemIds(ownedItemIds: Set<String>) {
        prefs.edit().putStringSet(ownedIdsKey, ownedItemIds.toSet()).apply()
    }

    private companion object {
        const val PREFS_NAME = "shop_prefs"
        const val KEY_GOLD = "gold"
        const val KEY_OWNED_IDS = "owned_relic_ids"

        fun keyFor(field: String, username: String): String = "${field}_${username.trim().lowercase()}"
    }
}
