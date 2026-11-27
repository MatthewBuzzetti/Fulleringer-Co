package com.example.kotlinkeep.data

import com.example.kotlinkeep.core.model.ShopItem
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Repository for reading and writing User data and Relics to Cloud Firestore.
 * Flexible mapper methods are provided to seamlessly parse existing and new database documents.
 */
class FirestoreRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val usersCollection: CollectionReference = db.collection("users")
    private val relicsCollection: CollectionReference = db.collection("relics")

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

        // Parse relicOwnership list
        val rawOwnership = get("relicOwnership") as? List<*>
        val relicOwnershipVal = rawOwnership?.mapNotNull { it as? Boolean } ?: listOf(false)

        return User(
            username = usernameVal,
            password = passwordVal,
            displayName = displayNameVal,
            imageUrl = imageUrlVal,
            gold = goldVal,
            relicOwnership = relicOwnershipVal,
            relics = relicsVal
        )
    }

    /** Converts a Firestore document snapshot into a [ShopItem] object safely. */
    private fun DocumentSnapshot.toShopItemSafe(): ShopItem {
        val itemId = getString("id") ?: id
        val itemName = getString("name") ?: ""

        // Price can be stored as Integer, Long, or a String like "150 Gold" in Firestore
        val rawPrice = get("price")
        val priceVal = when (rawPrice) {
            is Number -> rawPrice.toInt()
            is String -> rawPrice.filter(Char::isDigit).toIntOrNull() ?: 0
            else -> 0
        }

        // Artwork is bundled with the app, so it is resolved from the relic id.
        return ShopItem(
            id = itemId,
            name = itemName,
            price = priceVal,
            imageRes = FakeShopRelics.artForId(itemId)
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
    suspend fun updateUserRelics(
        username: String,
        relics: List<String>,
        relicOwnership: List<Boolean>? = null
    ): Boolean {
        return try {
            val docId = username.trim().lowercase()
            if (docId.isEmpty()) return false
            val updates = mutableMapOf<String, Any>("relics" to relics)
            if (relicOwnership != null) {
                updates["relicOwnership"] = relicOwnership
            }
            usersCollection.document(docId).update(updates).await()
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
     * @return true if the wallet was saved.
     */
    suspend fun updateUserWallet(username: String, gold: Int, relics: List<String>): Boolean {
        return try {
            val docId = username.trim().lowercase()
            if (docId.isEmpty()) return false
            usersCollection.document(docId)
                .set(mapOf("gold" to gold, "relics" to relics), SetOptions.merge())
                .await()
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

    // ============================================================================
    // RELIC DATABASE OPERATIONS (Add, get, observe relics)
    // ============================================================================

    /**
     * Adds a new relic (or shop item) to the relics database.
     */
    suspend fun addRelic(relic: ShopItem): Boolean {
        return try {
            val docId = if (relic.id.isNotBlank()) relic.id else relicsCollection.document().id
            val relicWithId = relic.copy(id = docId)
            relicsCollection.document(docId).set(relicWithId).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Fetches all relics from the database.
     */
    suspend fun getAllRelics(): List<ShopItem> {
        return try {
            val snapshot = relicsCollection.get().await()
            snapshot.documents.map { it.toShopItemSafe() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Real-time [Flow] observing the list of relics in the database.
     */
    fun observeRelics(): Flow<List<ShopItem>> = callbackFlow {
        val listener = relicsCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val relicList = snapshot?.documents?.map { it.toShopItemSafe() } ?: emptyList()
            trySend(relicList)
        }
        awaitClose { listener.remove() }
    }

    /**
     * Deletes a relic by ID from the relics database.
     */
    suspend fun deleteRelic(relicId: String): Boolean {
        return try {
            relicsCollection.document(relicId).delete().await()
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Seeds initial default relics if the relics collection is empty.
     */
    suspend fun seedInitialRelics(items: List<ShopItem>): Boolean {
        return try {
            val existing = getAllRelics()
            if (existing.isEmpty()) {
                for (item in items) {
                    addRelic(item)
                }
            }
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
