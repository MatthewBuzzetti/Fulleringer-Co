package com.example.kotlinkeep.feature.authentication

import androidx.compose.runtime.compositionLocalOf
import com.example.kotlinkeep.data.FakeUserDatabase
import com.example.kotlinkeep.data.FirestoreRepository
import com.example.kotlinkeep.data.User

/**
 * Provides the shared list of users and Firestore access through [LocalUserProvider].
 */
class UserProvider {
    /**
     * Firestore access for the shared database.
     *
     * It is created lazily so the app can start without `google-services.json`: Firebase is only
     * initialised once something actually talks to the cloud database.
     */
    val firestoreRepository: FirestoreRepository by lazy { FirestoreRepository() }

    val users: List<User> get() = FakeUserDatabase.getAllUsers()

    fun authenticate(username: String, password: String): User? =
        FakeUserDatabase.authenticate(username, password)

    fun findByUsername(username: String): User? = FakeUserDatabase.findByUsername(username)

    fun addUser(
        username: String,
        password: String,
        displayName: String,
        imageUrl: String = ""
    ): Boolean = FakeUserDatabase.addUser(username, password, displayName, imageUrl)

    fun removeUser(username: String) = FakeUserDatabase.removeUser(username)
}

/** Access the [UserProvider] supplied by `CompositionLocalProvider` in `AppLayout`. */
val LocalUserProvider = compositionLocalOf<UserProvider> {
    error("No UserProvider provided")
}
