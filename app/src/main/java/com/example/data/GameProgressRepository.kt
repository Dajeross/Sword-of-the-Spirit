package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.max
import kotlin.math.min

class GameProgressRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        check(uid == expectedUserId) { "Signed-in user changed; refusing cross-user write." }
        return uid
    }

    fun observeProfile(userId: String): Flow<PlayerProfile?> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            PlayerProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeStages(userId: String): Flow<List<StageRecord>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId/stages"
        emitAll(
            db.collection("users").document(userId).collection("stages")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StageRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfileInitialized(userId: String, rawDisplayName: String?): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = (rawDisplayName?.trim().takeIf { !it.isNullOrEmpty() } ?: "Cloaked Hero")
                    .take(40)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "highestUnlockedStage" to 1L,
                    "totalScore" to 0L,
                    "totalEnemiesSlain" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordStageClear(
        userId: String,
        stageNumber: Int,
        score: Int,
        timeSeconds: Int,
        shardsCollected: Int,
        enemiesSlain: Int,
        bossDefeated: Boolean
    ): Result<Unit> {
        val clampedStage = stageNumber.coerceIn(1, 5)
        val stageId = "stage_$clampedStage"
        var activePath = "users/$userId/stages/$stageId"
        return try {
            val uid = requireUserId(userId)
            val safeScore = score.coerceIn(0, 10_000_000).toLong()
            val safeTime = timeSeconds.coerceIn(0, 86_400).toLong()
            val safeShards = shardsCollected.coerceIn(0, 100).toLong()
            val safeSlain = enemiesSlain.coerceIn(0, 10_000).toLong()

            val userRef = db.collection("users").document(uid)
            val stageRef = userRef.collection("stages").document(stageId)
            activePath = stageRef.path

            val stageSnap = stageRef.get().await()
            if (!stageSnap.exists()) {
                val createPayload = mapOf(
                    "stageNumber" to clampedStage.toLong(),
                    "completed" to true,
                    "bestScore" to safeScore,
                    "bestTimeSeconds" to safeTime,
                    "shardsCollected" to safeShards,
                    "bossDefeated" to bossDefeated,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                stageRef.set(createPayload).await()
            } else {
                val prevBestScore = stageSnap.getLong("bestScore") ?: 0L
                val prevBestTime = stageSnap.getLong("bestTimeSeconds") ?: Long.MAX_VALUE
                val prevShards = stageSnap.getLong("shardsCollected") ?: 0L
                val prevBoss = stageSnap.getBoolean("bossDefeated") ?: false

                val updatePayload = mapOf(
                    "completed" to true,
                    "bestScore" to max(prevBestScore, safeScore),
                    "bestTimeSeconds" to if (prevBestTime <= 0L) safeTime else min(prevBestTime, safeTime),
                    "shardsCollected" to max(prevShards, safeShards),
                    "bossDefeated" to (prevBoss || bossDefeated),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                stageRef.update(updatePayload).await()
            }

            activePath = userRef.path
            val userSnap = userRef.get().await()
            val nextUnlock = (clampedStage + 1).coerceAtMost(5).toLong()
            if (!userSnap.exists()) {
                val profilePayload = mapOf(
                    "userId" to uid,
                    "displayName" to "Cloaked Hero",
                    "highestUnlockedStage" to nextUnlock,
                    "totalScore" to safeScore,
                    "totalEnemiesSlain" to safeSlain,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.set(profilePayload).await()
            } else {
                val prevHighest = userSnap.getLong("highestUnlockedStage") ?: 1L
                val prevTotalScore = userSnap.getLong("totalScore") ?: 0L
                val prevTotalSlain = userSnap.getLong("totalEnemiesSlain") ?: 0L

                val profileUpdate = mapOf(
                    "highestUnlockedStage" to max(prevHighest, nextUnlock).coerceIn(1L, 5L),
                    "totalScore" to (prevTotalScore + safeScore).coerceAtMost(100_000_000L),
                    "totalEnemiesSlain" to (prevTotalSlain + safeSlain).coerceAtMost(1_000_000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.update(profileUpdate).await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, activePath)
            Result.failure(e)
        }
    }
}
