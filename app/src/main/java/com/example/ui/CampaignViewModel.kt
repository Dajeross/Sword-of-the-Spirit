package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CampaignSnapshot
import com.example.data.GameProgressRepository
import com.example.data.PlayerProfile
import com.example.data.StageRecord
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CampaignViewModel(
    private val repository: GameProgressRepository,
    private val currentUserId: String,
    private val initialDisplayName: String?
) : ViewModel() {

    private val _saveBanner = MutableStateFlow<String?>(null)
    val saveBanner: StateFlow<String?> = _saveBanner.asStateFlow()

    val campaignState: StateFlow<UiState<CampaignSnapshot>> = combine(
        repository.observeProfile(currentUserId),
        repository.observeStages(currentUserId)
    ) { profile, stageList ->
        val effectiveProfile = profile ?: PlayerProfile(
            userId = currentUserId,
            displayName = initialDisplayName ?: "Cloaked Hero",
            highestUnlockedStage = 1L
        )
        val recordMap = stageList.associateBy { it.stageNumber.toInt() }
        UiState.Success(CampaignSnapshot(profile = effectiveProfile, stageRecords = recordMap)) as UiState<CampaignSnapshot>
    }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing campaign state", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load campaign progress"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    init {
        viewModelScope.launch {
            repository.ensureProfileInitialized(currentUserId, initialDisplayName)
        }
    }

    fun recordStageClear(
        stageNumber: Int,
        score: Int,
        timeSeconds: Int,
        shardsCollected: Int,
        enemiesSlain: Int,
        bossDefeated: Boolean
    ) {
        viewModelScope.launch {
            val result = repository.recordStageClear(
                userId = currentUserId,
                stageNumber = stageNumber,
                score = score,
                timeSeconds = timeSeconds,
                shardsCollected = shardsCollected,
                enemiesSlain = enemiesSlain,
                bossDefeated = bossDefeated
            )
            _saveBanner.value = if (result.isSuccess) {
                "Cloud progress synced!"
            } else {
                "Could not sync to cloud: ${result.exceptionOrNull()?.localizedMessage ?: "Offline"}"
            }
        }
    }

    fun clearSaveBanner() {
        _saveBanner.value = null
    }

    private companion object {
        const val TAG = "CampaignVM"
    }
}
