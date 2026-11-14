package com.example.kotlinkeep.data

import androidx.compose.runtime.mutableStateListOf

// Used to test the login page.

/**
 * Represents a user
 *
 * @property username the username of the user.
 * @property password the password of the user.
 * @property displayName the display name of the user.
 * @property imageUrl the URL of the user's profile image.
 * @property gold the gold this account has left to spend in the shop.
 * @property relicOwnership whether the user owns each relic, in the same order as the relic list.
 * @property relics ids of the shop relics this account has bought.
 */
data class User(
    val username: String = "",
    val password: String = "",
    val displayName: String = "",
    val imageUrl: String = "",
    var gold: Int = DEFAULT_GOLD,
    val relicOwnership: List<Boolean> = listOf(false),
    var relics: List<String> = emptyList()
) {
    companion object {
        /** Gold every new dummy account starts with. */
        const val DEFAULT_GOLD = 500
    }
}

/**
 * A mock database of users.
 * Only used for testing in Assignment 2
 */
object FakeUserDatabase {
    private val users = mutableStateListOf(
        User("Alice", "password123", "Alice Smith", "https://i.pravatar.cc/150?u=alice", gold = 100, relicOwnership = listOf(false)),
        User("bob", "secret456", "Bob Jones", "https://i.pravatar.cc/150?u=bob", gold = 50, relicOwnership = listOf(false)),
        User("admin", "admin123", "System Administrator", "https://i.pravatar.cc/150?u=admin", gold = 500, relicOwnership = listOf(false))
    )

    fun getAllUsers(): List<User> = users.toList()

    fun findByUsername(username: String): User? =
        users.find { it.username.equals(username.trim(), ignoreCase = true) }

    /** Removes the user with the given username (case-insensitive). */
    fun removeUser(username: String) {
        users.removeAll { it.username.equals(username.trim(), ignoreCase = true) }
    }

    /**
     * Adds a new user if the username is not already taken.
     *
     * @return true if the user was added, false if the username already exists.
     */
    fun addUser(
        username: String,
        password: String,
        displayName: String,
        imageUrl: String = ""
    ): Boolean {
        val cleanUsername = username.trim()
        if (users.any { it.username.equals(cleanUsername, ignoreCase = true) }) return false
        users.add(User(cleanUsername, password, displayName.trim(), imageUrl.trim()))
        return true
    }

    /**
     * Authenticates a user against stored credentials.
     * Returns the matching User object if valid, or null if invalid.
     *
     * @param usernameInput the username provided by the user.
     * @param passwordInput the password provided by the user.
     * @return the matching [User] in the mock database.
     */
    fun authenticate(usernameInput: String, passwordInput: String): User? {
        return users.find { user ->
            user.username.equals(usernameInput.trim(), ignoreCase = true) &&
                user.password == passwordInput
        }
    }
}
