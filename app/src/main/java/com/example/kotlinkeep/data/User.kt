package com.example.kotlinkeep.data

/**
 * Cumulative lifetime statistics for a user account.
 */
data class UserStats(
    val runsPlayed: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val enemiesKilled: Int = 0,
    val potionsUsed: Int = 0,
    val damageDone: Int = 0,
    val damageTaken: Int = 0,
    val healthHealed: Int = 0,
    val mulligansUsed: Int = 0
)

/**
 * Represents a user account stored in Firestore.
 *
 * @property username the unique username (or email-based identifier) of the user.
 * @property password the stored password (if using legacy/mock auth, empty for Firebase Auth).
 * @property displayName the user's preferred display name.
 * @property imageUrl the URL or URI of the user's profile image.
 * @property gold the gold balance this account has to spend in the shop.
 * @property relics list of relic IDs owned by this account.
 * @property stats cumulative game statistics.
 */
data class User(
    val username: String = "",
    val password: String = "",
    val displayName: String = "",
    val imageUrl: String = "",
    var gold: Int = DEFAULT_GOLD,
    var relics: List<String> = emptyList(),
    val stats: UserStats = UserStats()
) {
    companion object {
        /** Gold every new account starts with. */
        const val DEFAULT_GOLD = 500
    }
}
