package com.example.kotlinkeep.data

import android.util.Log
import com.example.emptyactivity.feature.gameplay.models.relics.Relic
import com.example.kotlinkeep.feature.gameplay.RunStats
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

        val statsMap = get("stats") as? Map<*, *>
        val statsVal = UserStats(
            runsPlayed = (statsMap?.get("runsPlayed") as? Long)?.toInt() ?: 0,
            wins = (statsMap?.get("wins") as? Long)?.toInt() ?: 0,
            losses = (statsMap?.get("losses") as? Long)?.toInt() ?: 0,
            enemiesKilled = (statsMap?.get("enemiesKilled") as? Long)?.toInt() ?: 0,
            potionsUsed = (statsMap?.get("potionsUsed") as? Long)?.toInt() ?: 0,
            damageDone = (statsMap?.get("damageDone") as? Long)?.toInt() ?: 0,
            damageTaken = (statsMap?.get("damageTaken") as? Long)?.toInt() ?: 0,
            healthHealed = (statsMap?.get("healthHealed") as? Long)?.toInt() ?: 0,
            mulligansUsed = (statsMap?.get("mulligansUsed") as? Long)?.toInt() ?: 0
        )

        return User(
            username = usernameVal,
            password = passwordVal,
            displayName = displayNameVal,
            imageUrl = imageUrlVal,
            gold = goldVal,
            relics = relicsVal,
            stats = statsVal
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
     * Updates the display name for a specific user.
     */
    suspend fun updateDisplayName(username: String, displayName: String): Boolean {
        return try {
            val docId = username.trim().lowercase()
            if (docId.isEmpty()) return false
            usersCollection.document(docId).update("displayName", displayName.trim()).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Updates the profile picture URL/URI for a specific user.
     */
    suspend fun updateImageUrl(username: String, imageUrl: String): Boolean {
        return try {
            val docId = username.trim().lowercase()
            if (docId.isEmpty()) return false
            usersCollection.document(docId).update("imageUrl", imageUrl.trim()).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Updates the password field for a specific user.
     */
    suspend fun updateUserPassword(username: String, newPassword: String): Boolean {
        return try {
            val docId = username.trim().lowercase()
            if (docId.isEmpty()) return false
            usersCollection.document(docId).update("password", newPassword).await()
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
     * Atomically records and accumulates detailed run statistics to a user's Cloud Firestore document.
     */
    suspend fun recordRunStats(username: String, stats: RunStats): Boolean {
        return try {
            val docId = username.trim().lowercase()
            if (docId.isEmpty()) return false
            val updates = mapOf(
                "stats.runsPlayed" to FieldValue.increment(1),
                "stats.wins" to FieldValue.increment(if (stats.isVictory) 1L else 0L),
                "stats.losses" to FieldValue.increment(if (stats.isVictory) 0L else 1L),
                "stats.enemiesKilled" to FieldValue.increment(stats.enemiesKilled.toLong()),
                "stats.potionsUsed" to FieldValue.increment(stats.potionsUsed.toLong()),
                "stats.damageDone" to FieldValue.increment(stats.damageDone.toLong()),
                "stats.damageTaken" to FieldValue.increment(stats.damageTaken.toLong()),
                "stats.healthHealed" to FieldValue.increment(stats.healthHealed.toLong()),
                "stats.mulligansUsed" to FieldValue.increment(stats.mulligansUsed.toLong())
            )
            usersCollection.document(docId).update(updates).await()
            true
        } catch (e: Exception) {
            try {
                val docId = username.trim().lowercase()
                if (docId.isEmpty()) return false
                val initialStats = mapOf(
                    "stats" to mapOf(
                        "runsPlayed" to 1,
                        "wins" to (if (stats.isVictory) 1 else 0),
                        "losses" to (if (stats.isVictory) 0 else 1),
                        "enemiesKilled" to stats.enemiesKilled,
                        "potionsUsed" to stats.potionsUsed,
                        "damageDone" to stats.damageDone,
                        "damageTaken" to stats.damageTaken,
                        "healthHealed" to stats.healthHealed,
                        "mulligansUsed" to stats.mulligansUsed
                    )
                )
                usersCollection.document(docId).set(initialStats, SetOptions.merge()).await()
                true
            } catch (ex: Exception) {
                false
            }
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
     * Seeds initial default users if the users collection is empty.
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

    private val relicsCollection: CollectionReference = db.collection("relics")

    /**
     * Fetches all relics from the "relics" collection in Firestore.
     */
    suspend fun getRelics(): List<Map<String, Any>> {
        return try {
            val snapshot = relicsCollection.get().await()
            snapshot.documents.mapNotNull { it.data }
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Returns a real-time [Flow] emitting updates whenever the "relics" collection changes.
     */
    fun observeRelics(): Flow<List<Map<String, Any>>> = callbackFlow {
        val listener = relicsCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc ->
                val map = doc.data?.toMutableMap() ?: mutableMapOf()
                if (!map.containsKey("id") || (map["id"] as? String).isNullOrEmpty()) {
                    map["id"] = doc.id
                }
                map
            } ?: emptyList()
            trySend(list)
        }
        awaitClose { listener.remove() }
    }

    /**
     * Seeds initial relics if missing, without overwriting existing documents.
     */
    suspend fun seedRelicsIfNeeded(defaultRelics: List<Relic>): Boolean {
        return try {
            for (relic in defaultRelics) {
                val docRef = relicsCollection.document(relic.id)
                val doc = docRef.get().await()
                if (!doc.exists()) {
                    val data = mapOf(
                        "id" to relic.id,
                        "name" to relic.name,
                        "description" to relic.description,
                        "price" to relic.price,
                        "trigger" to relic.trigger.name,
                        "imageName" to relic.id
                    )
                    docRef.set(data).await()
                }
            }
            true
        } catch (e: Exception) {
            Log.e("FirestoreRepository", "Error seeding relics: ${e.message}", e)
            false
        }
    }
}
