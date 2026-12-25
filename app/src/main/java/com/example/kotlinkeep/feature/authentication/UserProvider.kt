package com.example.kotlinkeep.feature.authentication

import android.content.Context
import androidx.compose.runtime.compositionLocalOf
import com.example.kotlinkeep.data.LocalUserRepository
import com.example.kotlinkeep.data.User

/**
 * Provides shared local user data access through [LocalUserProvider].
 */
class UserProvider {
    val localUserRepository: LocalUserRepository = LocalUserRepository()

    val currentUserEmail: String?
        get() = localUserRepository.currentUser?.username

    /**
     * Authenticates a user locally.
     */
    suspend fun authenticate(email: String, password: String): Result<User> {
        return localUserRepository.signIn(email, password)
    }

    /**
     * Registers a new account locally.
     */
    suspend fun addUser(
        email: String,
        password: String,
        displayName: String,
        imageUrl: String = ""
    ): Result<User> {
        val result = localUserRepository.signUp(email, password, displayName)
        if (result.isSuccess && imageUrl.isNotBlank()) {
            val user = result.getOrNull()!!
            localUserRepository.updateImageUrl(user.username, imageUrl)
        }
        return result
    }

    /**
     * Demo quick sign-in helper.
     */
    suspend fun signInWithDemoAccount(): Result<User> {
        return localUserRepository.signIn("demo", "password")
    }

    /**
     * Updates the user's display name locally.
     */
    suspend fun updateDisplayName(username: String, newDisplayName: String): Result<Unit> {
        val trimmed = newDisplayName.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Display name cannot be empty"))
        }
        val success = localUserRepository.updateDisplayName(username, trimmed)
        return if (success) Result.success(Unit) else Result.failure(Exception("Failed to update display name"))
    }

    /**
     * Updates the user's password locally.
     */
    suspend fun updatePassword(username: String, newPassword: String): Result<Unit> {
        val trimmed = newPassword.trim()
        if (trimmed.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters"))
        }
        val success = localUserRepository.updateUserPassword(username, trimmed)
        return if (success) Result.success(Unit) else Result.failure(Exception("Failed to update password"))
    }

    /**
     * Updates the user's profile picture URL locally.
     */
    suspend fun updateProfilePicture(username: String, imageUrl: String): Result<Unit> {
        val success = localUserRepository.updateImageUrl(username, imageUrl)
        return if (success) Result.success(Unit) else Result.failure(Exception("Failed to update profile picture"))
    }

    /**
     * Signs out the local user.
     */
    fun signOut() {
        localUserRepository.signOut()
    }
}

/** Access the [UserProvider] supplied by `CompositionLocalProvider` in `AppLayout`. */
val LocalUserProvider = compositionLocalOf<UserProvider> {
    error("No UserProvider provided")
}
