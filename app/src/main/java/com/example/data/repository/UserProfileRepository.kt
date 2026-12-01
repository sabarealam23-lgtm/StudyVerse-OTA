package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.model.PrivateUserProfile
import com.example.core.model.PublicUserDirectory
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

interface UserProfileRepository {
    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit>
    fun observePublicProfile(uid: String): Flow<PublicUserDirectory?>
    fun observePrivateProfile(uid: String): Flow<PrivateUserProfile?>
    suspend fun updateProfileAndPrivacy(
        uid: String,
        displayName: String,
        username: String,
        showOnlineStatus: Boolean,
        showLastSeen: Boolean,
        allowFriendRequests: Boolean,
        bio: String? = null,
        photoUrl: String? = null,
        coverPhotoUrl: String? = null,
        streakDays: Long? = null,
        xpPoints: Long? = null
    ): Result<Unit>
    suspend fun syncStudyPreferences(
        uid: String,
        dailyGoalMinutes: Int,
        activeFocusCategoryId: String?
    ): Result<Unit>
    suspend fun searchUsers(query: String, excludeUid: String): Result<List<PublicUserDirectory>>
    suspend fun getPublicProfilesByIds(uids: List<String>): Result<Map<String, PublicUserDirectory>>
    fun observePublicProfilesByIds(uids: List<String>): Flow<Map<String, PublicUserDirectory>>
    suspend fun updatePresence(uid: String, isOnline: Boolean): Result<Unit>
    suspend fun acknowledgeDeliverySync(uid: String): Result<Unit>
}

class FirestoreUserProfileRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) : UserProfileRepository {

    constructor(context: Context, auth: FirebaseAuth) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        auth = auth
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in before accessing Firestore.")
    }

    override suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val directoryRef = db.collection("user_directory").document(uid)
        val privateRef = db.collection("users").document(uid).collection("private").document("profile")

        return try {
            val existingDir = directoryRef.get().await()
            val displayName = (user.displayName ?: user.email?.substringBefore("@") ?: "Learner")
                .trim()
                .take(60)
                .ifEmpty { "Learner" }

            if (!existingDir.exists()) {
                val baseHandle = (user.email?.substringBefore("@") ?: displayName)
                    .lowercase()
                    .replace(Regex("[^a-z0-9_]"), "")
                    .take(18)
                    .ifEmpty { "learner" }
                val suffix = uid.take(6).lowercase()
                val username = "${baseHandle}_$suffix".take(30)

                val dirPayload = buildMap<String, Any> {
                    put("uid", uid)
                    put("username", username)
                    put("usernameLower", username.lowercase())
                    put("displayName", displayName)
                    user.photoUrl?.toString()?.takeIf { it.isNotBlank() }?.let {
                        put("photoUrl", it.take(500))
                    }
                    put("bio", "")
                    put("streakDays", 0L)
                    put("xpPoints", 50L)
                    put("showOnlineStatus", true)
                    put("showLastSeen", true)
                    put("isOnline", true)
                    put("lastSeenAt", FieldValue.serverTimestamp())
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                directoryRef.set(dirPayload).await()
            } else {
                val showOnline = existingDir.getBoolean("showOnlineStatus") ?: true
                val updatePayload = buildMap<String, Any> {
                    put("isOnline", showOnline)
                    put("lastSeenAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                directoryRef.update(updatePayload).await()
            }

            val existingPrivate = privateRef.get().await()
            if (!existingPrivate.exists()) {
                val privatePayload = mapOf(
                    "uid" to uid,
                    "email" to (user.email ?: "").take(254),
                    "emailVerified" to user.isEmailVerified,
                    "allowFriendRequests" to true,
                    "showOnlineStatus" to true,
                    "showLastSeen" to true,
                    "dailyGoalMinutes" to 45L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                privateRef.set(privatePayload).await()
            } else if (existingPrivate.getBoolean("emailVerified") != user.isEmailVerified) {
                privateRef.update(
                    mapOf(
                        "emailVerified" to user.isEmailVerified,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, directoryRef.path)
            Result.failure(e)
        }
    }

    override fun observePublicProfile(uid: String): Flow<PublicUserDirectory?> {
        val docRef = db.collection("user_directory").document(uid)
        return docRef.snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(
                        PublicUserDirectory::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                } else {
                    null
                }
            }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(fsErr ?: error, OperationType.GET, docRef.path)
                }
                throw error
            }
    }

    override fun observePrivateProfile(uid: String): Flow<PrivateUserProfile?> {
        val docRef = db.collection("users").document(uid).collection("private").document("profile")
        return docRef.snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(
                        PrivateUserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                } else {
                    null
                }
            }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == uid) {
                    handleFirestoreError(fsErr ?: error, OperationType.GET, docRef.path)
                }
                throw error
            }
    }

    override suspend fun updateProfileAndPrivacy(
        uid: String,
        displayName: String,
        username: String,
        showOnlineStatus: Boolean,
        showLastSeen: Boolean,
        allowFriendRequests: Boolean,
        bio: String?,
        photoUrl: String?,
        coverPhotoUrl: String?,
        streakDays: Long?,
        xpPoints: Long?
    ): Result<Unit> {
        val cleanName = displayName.trim().take(60)
        val cleanUsername = username.trim().replace(Regex("[^a-zA-Z0-9_]"), "").take(30)
        if (cleanName.isEmpty()) {
            return Result.failure(IllegalArgumentException("Display name cannot be empty."))
        }
        if (cleanUsername.length < 3) {
            return Result.failure(IllegalArgumentException("Username must be at least 3 alphanumeric/underscore characters."))
        }

        val callerUid = requireUserId()
        if (callerUid != uid) {
            return Result.failure(IllegalStateException("Cannot modify another user's profile."))
        }

        val dirRef = db.collection("user_directory").document(uid)
        val privRef = db.collection("users").document(uid).collection("private").document("profile")

        return try {
            val batch = db.batch()
            val dirUpdates = buildMap<String, Any> {
                put("displayName", cleanName)
                put("username", cleanUsername)
                put("usernameLower", cleanUsername.lowercase())
                put("showOnlineStatus", showOnlineStatus)
                put("showLastSeen", showLastSeen)
                put("isOnline", showOnlineStatus)
                if (bio != null) {
                    put("bio", bio.trim().take(150))
                }
                val cleanPhoto = photoUrl?.trim()?.take(500)
                if (!cleanPhoto.isNullOrBlank()) {
                    put("photoUrl", cleanPhoto)
                }
                val cleanCover = coverPhotoUrl?.trim()?.take(500)
                if (!cleanCover.isNullOrBlank()) {
                    put("coverPhotoUrl", cleanCover)
                }
                if (streakDays != null) {
                    put("streakDays", streakDays.coerceIn(0L, 10_000L))
                }
                if (xpPoints != null) {
                    put("xpPoints", xpPoints.coerceIn(0L, 1_000_000L))
                }
                put("updatedAt", FieldValue.serverTimestamp())
            }
            batch.update(dirRef, dirUpdates)
            batch.update(
                privRef,
                mapOf(
                    "showOnlineStatus" to showOnlineStatus,
                    "showLastSeen" to showLastSeen,
                    "allowFriendRequests" to allowFriendRequests,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, privRef.path)
            Result.failure(e)
        }
    }

    override suspend fun syncStudyPreferences(
        uid: String,
        dailyGoalMinutes: Int,
        activeFocusCategoryId: String?
    ): Result<Unit> {
        val callerUid = requireUserId()
        if (callerUid != uid) return Result.failure(IllegalStateException("Unauthorized user."))
        val privRef = db.collection("users").document(uid).collection("private").document("profile")
        return try {
            val updates = buildMap<String, Any> {
                put("dailyGoalMinutes", dailyGoalMinutes.coerceIn(15, 360).toLong())
                if (!activeFocusCategoryId.isNullOrBlank()) {
                    put("activeFocusCategoryId", activeFocusCategoryId.take(64))
                }
                put("updatedAt", FieldValue.serverTimestamp())
            }
            privRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, privRef.path)
            Result.failure(e)
        }
    }

    override suspend fun searchUsers(
        query: String,
        excludeUid: String
    ): Result<List<PublicUserDirectory>> {
        requireUserId()
        val path = "user_directory"
        return try {
            val normalized = query.trim().lowercase()
            val snapshot = db.collection(path)
                .limit(50)
                .get()
                .await()
            val users = snapshot.documents.mapNotNull { doc ->
                doc.toObject(
                    PublicUserDirectory::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }.filter { user ->
                user.uid != excludeUid && (
                    normalized.isEmpty() ||
                        user.usernameLower.contains(normalized) ||
                        user.displayName.lowercase().contains(normalized)
                    )
            }
            Result.success(users)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    override suspend fun getPublicProfilesByIds(
        uids: List<String>
    ): Result<Map<String, PublicUserDirectory>> {
        requireUserId()
        if (uids.isEmpty()) return Result.success(emptyMap())
        val distinct = uids.distinct()
        return try {
            val map = mutableMapOf<String, PublicUserDirectory>()
            for (uid in distinct) {
                val docRef = db.collection("user_directory").document(uid)
                val snap = docRef.get().await()
                if (snap.exists()) {
                    snap.toObject(
                        PublicUserDirectory::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.let { profile ->
                        map[uid] = profile
                    }
                }
            }
            Result.success(map)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "user_directory")
            Result.failure(e)
        }
    }

    override fun observePublicProfilesByIds(
        uids: List<String>
    ): Flow<Map<String, PublicUserDirectory>> {
        val distinct = uids.filter { it.isNotBlank() }.distinct()
        if (distinct.isEmpty()) return flowOf(emptyMap())
        val chunks = distinct.chunked(10)
        val chunkFlows = chunks.map { chunk ->
            db.collection("user_directory")
                .whereIn(FieldPath.documentId(), chunk)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        doc.toObject(
                            PublicUserDirectory::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )?.let { profile -> doc.id to profile }
                    }.toMap()
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    emit(emptyMap())
                }
        }
        return if (chunkFlows.size == 1) {
            chunkFlows.first()
        } else {
            combine(chunkFlows) { maps ->
                buildMap {
                    maps.forEach { putAll(it) }
                }
            }
        }
    }

    override suspend fun updatePresence(uid: String, isOnline: Boolean): Result<Unit> {
        val callerUid = auth.currentUser?.uid ?: return Result.success(Unit)
        if (callerUid != uid) return Result.success(Unit)
        val docRef = db.collection("user_directory").document(uid)
        return try {
            val snap = docRef.get().await()
            if (!snap.exists()) return Result.success(Unit)
            val showOnline = snap.getBoolean("showOnlineStatus") ?: true
            val showLastSeen = snap.getBoolean("showLastSeen") ?: true
            val updates = buildMap<String, Any> {
                put("isOnline", isOnline && showOnline)
                if (showLastSeen) {
                    put("lastSeenAt", FieldValue.serverTimestamp())
                }
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    override suspend fun acknowledgeDeliverySync(uid: String): Result<Unit> {
        val callerUid = auth.currentUser?.uid ?: return Result.success(Unit)
        if (callerUid != uid) return Result.success(Unit)
        val docRef = db.collection("user_directory").document(uid)
        return try {
            docRef.update(mapOf("updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
