package com.example.kotlinkeep.data

import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Repository for reading and writing user documents to Cloud Firestore.
 *
 * Relics themselves are not stored here: the relic catalogue lives in `RelicRegistry`, and a
 * user document only holds the wallet (`gold` and the `relics` they own).
 */
class FirestoreRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val usersCollection: CollectionReference = db.collection("users")

    // ============================================================================
    // HELPER MAPPERS FOR EXISTING & NEW DOCUMENTS
    // ============================================================================

    /** Converts a Firestore document snapshot into a [User] object safely. */
    private fun DocumentSnapshot.toUserSafe(): User {
        val usernameVal = getString("username") ?: id
        val passwordVal = getString("password") ?: ""
        val displayNameVal = getString("displayName") ?: usernameVal
        val imageUrlVal = getString("imageUrl") ?: ""
        val goldVal = getLong("gold")?.toInt() ?: 0

        // Parse relics list (can be List<String>, List<Long>, or List<Any>)
        val rawRelics = get("relics") as? List<*>
        val relicsVal = rawRelics?.map { it.toString() } ?: emptyList()

        return User(
            username = usernameVal,
            password = passwordVal,
            displayName = displayNameVal,
            imageUrl = imageUrlVal,
            gold = goldVal,
            relics = relicsVal
        )
    }

    // ============================================================================
    // USER OPERATIONS (Update user details, gold, relics)
    // ============================================================================

    /**
     * Saves or updates a user document in Firestore.
     */
    suspend fun saveUser(user: User): Boolean {
        return try {
            val docId = user.username.trim().lowercase()
            if (docId.isEmpty()) return false
            usersCollection.document(docId).set(user).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Updates only the gold count for a specific user.
     */
    suspend fun updateUserGold(username: String, gold: Int): Boolean {
        return try {
            val docId = username.trim().lowercase()
            if (docId.isEmpty()) return false
            usersCollection.document(docId).update("gold", gold).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Updates the list of owned relics for a specific user.
     */
    suspend fun updateUserRelics(username: String, relics: List<String>): Boolean {
        return try {
            val docId = username.trim().lowercase()
            if (docId.isEmpty()) return false
            usersCollection.document(docId).update("relics", relics).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Writes a user's wallet (gold and owned relics) without touching any other document field.
     *
     * The write is a merge, so it also creates the account document when it does not exist yet,
     * and it never drops data the [User] model does not carry (for example fields written by
     * other clients of the same collection).
     *
     * The retired `relicOwnership` list (which drifted out of sync with `relics`) is deleted on
     * the way, so documents written by older builds end up consistent.
     *
     * @return true if the wallet was saved.
     */
    suspend fun updateUserWallet(username: String, gold: Int, relics: List<String>): Boolean {
        return try {
            val docId = username.trim().lowercase()
            if (docId.isEmpty()) return false
            val wallet = mapOf(
                "gold" to gold,
                "relics" to relics,
                "relicOwnership" to FieldValue.delete()
            )
            usersCollection.document(docId).set(wallet, SetOptions.merge()).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Purchases a relic for a user by deducting gold and adding the relic to their owned list.
     *
     * @param username The username of the purchaser.
     * @param relicNameOrId The name or ID of the purchased relic.
     * @param costInGold The cost of the relic in gold.
     * @return true if purchase succeeded and saved to Firestore, false if user not found or insufficient gold.
     */
    suspend fun purchaseRelicForUser(
        username: String,
        relicNameOrId: String,
        costInGold: Int
    ): Boolean {
        return try {
            val user = findByUsername(username) ?: return false
            if (user.gold < costInGold) return false

            val updatedGold = user.gold - costInGold
            val updatedRelics = if (user.relics.contains(relicNameOrId)) {
                user.relics
            } else {
                user.relics + relicNameOrId
            }

            val docId = username.trim().lowercase()
            usersCollection.document(docId).update(
                mapOf(
                    "gold" to updatedGold,
                    "relics" to updatedRelics
                )
            ).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Fetches a single user by username.
     */
    suspend fun findByUsername(username: String): User? = findUserResult(username).getOrNull()

    /**
     * Fetches a single user by username while keeping "no such user" apart from a failed read:
     * a successful result holding null means the document does not exist, while a failure means
     * the database could not be reached (for example the device is offline).
     */
    suspend fun findUserResult(username: String): Result<User?> {
        return try {
            val docId = username.trim().lowercase()
            if (docId.isEmpty()) return Result.success(null)
            val doc = usersCollection.document(docId).get().await()
            Result.success(if (doc.exists()) doc.toUserSafe() else null)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Returns a real-time [Flow] observing a single user's profile, gold, and relics.
     */
    fun observeUser(username: String): Flow<User?> = callbackFlow {
        val docId = username.trim().lowercase()
        if (docId.isEmpty()) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val listener = usersCollection.document(docId).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            // A cache-only snapshot is not the database answering, so wait for the server copy
            // instead of handing out values that may be older than what the app already has.
            if (snapshot != null && snapshot.metadata.isFromCache) return@addSnapshotListener
            trySend(snapshot?.takeIf { it.exists() }?.toUserSafe())
        }
        awaitClose { listener.remove() }
    }

    /**
     * Fetches all users asynchronously.
     */
    suspend fun getAllUsers(): List<User> {
        return try {
            val snapshot = usersCollection.get().await()
            snapshot.documents.map { it.toUserSafe() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Returns a real-time [Flow] emitting updates whenever the "users" collection changes.
     */
    fun observeAllUsers(): Flow<List<User>> = callbackFlow {
        val listener = usersCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val userList = snapshot?.documents?.map { it.toUserSafe() } ?: emptyList()
            trySend(userList)
        }
        awaitClose { listener.remove() }
    }

    /**
     * Deletes a user by username.
     */
    suspend fun deleteUser(username: String): Boolean {
        return try {
            val docId = username.trim().lowercase()
            if (docId.isEmpty()) return false
            usersCollection.document(docId).delete().await()
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Seeds initial default users from FakeUserDatabase if the users collection is empty.
     */
    suspend fun seedInitialUsers(users: List<User>): Boolean {
        return try {
            for (user in users) {
                saveUser(user)
            }
            true
        } catch (e: Exception) {
            false
        }
    }
}
