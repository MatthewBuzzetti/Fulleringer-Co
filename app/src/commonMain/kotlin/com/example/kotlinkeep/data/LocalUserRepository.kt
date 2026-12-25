package com.example.kotlinkeep.data

import com.example.kotlinkeep.feature.gameplay.RunStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

/**
 * Local in-memory repository for user accounts, authentication, wallet data, and run statistics.
 *
 * Replaces cloud-based Firebase Auth & Firestore with local state, enabling offline use, demo setups,
 * and simplified cross-platform porting.
 */
class LocalUserRepository {

    // Initial pre-seeded demo accounts
    private val defaultUsers = mapOf(
        "admin" to User(
            username = "admin",
            password = "password",
            displayName = "Admin (Demo)",
            imageUrl = "",
            gold = 9999,
            relics = listOf("relic_1", "relic_2"),
            stats = UserStats(runsPlayed = 10, wins = 8, losses = 2, enemiesKilled = 45, damageDone = 1200)
        ),
        "demo" to User(
            username = "demo",
            password = "password",
            displayName = "Demo Player",
            imageUrl = "",
            gold = 500,
            relics = emptyList(),
            stats = UserStats()
        )
    )

    private val _usersState = MutableStateFlow<Map<String, User>>(defaultUsers)
    val usersState: Flow<Map<String, User>> = _usersState.asStateFlow()

    private val _currentUserState = MutableStateFlow<User?>(null)
    val currentUserState: Flow<User?> = _currentUserState.asStateFlow()

    val currentUser: User?
        get() = _currentUserState.value

    /** Returns a real-time [Flow] emitting the current user on auth state changes. */
    fun observeAuthState(): Flow<User?> = currentUserState

    /** Signs in an existing local user by username/email and password. */
    fun signIn(usernameOrEmail: String, password: String): Result<User> {
        val key = usernameOrEmail.trim().lowercase().substringBefore("@")
        val users = _usersState.value

        // Allow any account or create on-the-fly for demo convenience
        val user = users[key] ?: User(
            username = key,
            password = password,
            displayName = key.replaceFirstChar { it.uppercase() }
        ).also { newUser ->
            _usersState.value = users + (key to newUser)
        }

        _currentUserState.value = user
        return Result.success(user)
    }

    /** Creates a new local user account. */
    fun signUp(usernameOrEmail: String, password: String, displayName: String): Result<User> {
        val key = usernameOrEmail.trim().lowercase().substringBefore("@")
        val users = _usersState.value

        val newUser = User(
            username = key,
            password = password,
            displayName = displayName.ifBlank { key.replaceFirstChar { it.uppercase() } },
            gold = User.DEFAULT_GOLD
        )

        _usersState.value = users + (key to newUser)
        _currentUserState.value = newUser
        return Result.success(newUser)
    }

    /** Signs out the currently active local user. */
    fun signOut() {
        _currentUserState.value = null
    }

    // ============================================================================
    // USER DATA OPERATIONS
    // ============================================================================

    fun findByUsername(username: String): User? {
        val key = username.trim().lowercase()
        return _usersState.value[key]
    }

    fun findUserResult(username: String): Result<User?> {
        return Result.success(findByUsername(username))
    }

    fun observeUser(username: String): Flow<User?> {
        val key = username.trim().lowercase()
        return _usersState.map { users -> users[key] }
    }

    fun getAllUsers(): List<User> {
        return _usersState.value.values.toList()
    }

    fun observeAllUsers(): Flow<List<User>> {
        return _usersState.map { users -> users.values.toList() }
    }

    fun saveUser(user: User): Boolean {
        val key = user.username.trim().lowercase()
        if (key.isEmpty()) return false
        _usersState.value = _usersState.value + (key to user)
        if (_currentUserState.value?.username?.lowercase() == key) {
            _currentUserState.value = user
        }
        return true
    }

    fun updateDisplayName(username: String, displayName: String): Boolean {
        val user = findByUsername(username) ?: return false
        val updated = user.copy(displayName = displayName.trim())
        return saveUser(updated)
    }

    fun updateImageUrl(username: String, imageUrl: String): Boolean {
        val user = findByUsername(username) ?: return false
        val updated = user.copy(imageUrl = imageUrl.trim())
        return saveUser(updated)
    }

    fun updateUserPassword(username: String, newPassword: String): Boolean {
        val user = findByUsername(username) ?: return false
        val updated = user.copy(password = newPassword)
        return saveUser(updated)
    }

    fun updateUserGold(username: String, gold: Int): Boolean {
        val user = findByUsername(username) ?: return false
        val updated = user.copy(gold = gold)
        return saveUser(updated)
    }

    fun updateUserRelics(username: String, relics: List<String>): Boolean {
        val user = findByUsername(username) ?: return false
        val updated = user.copy(relics = relics)
        return saveUser(updated)
    }

    fun updateUserWallet(username: String, gold: Int, relics: List<String>): Boolean {
        val user = findByUsername(username) ?: return false
        val updated = user.copy(gold = gold, relics = relics)
        return saveUser(updated)
    }

    fun recordRunStats(username: String, stats: RunStats): Boolean {
        val user = findByUsername(username) ?: User(username = username)
        val oldStats = user.stats
        val newStats = UserStats(
            runsPlayed = oldStats.runsPlayed + 1,
            wins = oldStats.wins + (if (stats.isVictory) 1 else 0),
            losses = oldStats.losses + (if (stats.isVictory) 0 else 1),
            enemiesKilled = oldStats.enemiesKilled + stats.enemiesKilled,
            potionsUsed = oldStats.potionsUsed + stats.potionsUsed,
            damageDone = oldStats.damageDone + stats.damageDone,
            damageTaken = oldStats.damageTaken + stats.damageTaken,
            healthHealed = oldStats.healthHealed + stats.healthHealed,
            mulligansUsed = oldStats.mulligansUsed + stats.mulligansUsed
        )
        return saveUser(user.copy(stats = newStats))
    }

    fun purchaseRelicForUser(username: String, relicNameOrId: String, costInGold: Int): Boolean {
        val user = findByUsername(username) ?: return false
        if (user.gold < costInGold) return false

        val updatedGold = user.gold - costInGold
        val updatedRelics = if (user.relics.contains(relicNameOrId)) {
            user.relics
        } else {
            user.relics + relicNameOrId
        }

        return saveUser(user.copy(gold = updatedGold, relics = updatedRelics))
    }

    fun deleteUser(username: String): Boolean {
        val key = username.trim().lowercase()
        if (key.isEmpty()) return false
        val currentMap = _usersState.value
        if (!currentMap.containsKey(key)) return false
        _usersState.value = currentMap - key
        if (_currentUserState.value?.username?.lowercase() == key) {
            _currentUserState.value = null
        }
        return true
    }

    fun getRelics(): List<Map<String, Any>> {
        // Dummy relic data for demo local store
        return emptyList()
    }
}
