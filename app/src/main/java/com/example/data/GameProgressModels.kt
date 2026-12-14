package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class PlayerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Cloaked Hero",
    val highestUnlockedStage: Long = 1L,
    val totalScore: Long = 0L,
    val totalEnemiesSlain: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StageRecord(
    @DocumentId val id: String = "",
    val stageNumber: Long = 1L,
    val completed: Boolean = false,
    val bestScore: Long = 0L,
    val bestTimeSeconds: Long = 0L,
    val shardsCollected: Long = 0L,
    val bossDefeated: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class CampaignSnapshot(
    val profile: PlayerProfile,
    val stageRecords: Map<Int, StageRecord>
)
