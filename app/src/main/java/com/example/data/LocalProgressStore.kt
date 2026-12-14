package com.example.data

import android.content.Context
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.max
import kotlin.math.min

/**
 * Local SharedPreferences progress store used only when the app is built
 * in CI without Firebase configuration (placeholder google-services.json).
 */
class LocalProgressStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "spirit_blade_local_progress",
        Context.MODE_PRIVATE
    )

    private val _state = MutableStateFlow(loadSnapshot())
    val state: StateFlow<CampaignSnapshot> = _state.asStateFlow()

    private fun loadSnapshot(): CampaignSnapshot {
        val highest = prefs.getLong("highest_unlocked", 1L).coerceIn(1L, 5L)
        val totalScore = prefs.getLong("total_score", 0L)
        val totalSlain = prefs.getLong("total_slain", 0L)

        val records = (1..5).mapNotNull { stageNum ->
            val completed = prefs.getBoolean("stage_${stageNum}_completed", false)
            if (!completed) return@mapNotNull null
            stageNum to StageRecord(
                id = "stage_$stageNum",
                stageNumber = stageNum.toLong(),
                completed = true,
                bestScore = prefs.getLong("stage_${stageNum}_score", 0L),
                bestTimeSeconds = prefs.getLong("stage_${stageNum}_time", 0L),
                shardsCollected = prefs.getLong("stage_${stageNum}_shards", 0L),
                bossDefeated = prefs.getBoolean("stage_${stageNum}_boss", false)
            )
        }.toMap()

        return CampaignSnapshot(
            profile = PlayerProfile(
                id = "local_warrior",
                userId = "local_warrior",
                displayName = "Offline Warrior",
                highestUnlockedStage = highest,
                totalScore = totalScore,
                totalEnemiesSlain = totalSlain
            ),
            stageRecords = records
        )
    }

    fun recordStageClear(
        stageNumber: Int,
        score: Int,
        timeSeconds: Int,
        shardsCollected: Int,
        enemiesSlain: Int,
        bossDefeated: Boolean
    ) {
        val stage = stageNumber.coerceIn(1, 5)
        val prevScore = prefs.getLong("stage_${stage}_score", 0L)
        val prevTime = prefs.getLong("stage_${stage}_time", Long.MAX_VALUE)
        val prevShards = prefs.getLong("stage_${stage}_shards", 0L)
        val prevBoss = prefs.getBoolean("stage_${stage}_boss", false)
        val prevHighest = prefs.getLong("highest_unlocked", 1L)
        val prevTotalScore = prefs.getLong("total_score", 0L)
        val prevTotalSlain = prefs.getLong("total_slain", 0L)

        prefs.edit()
            .putBoolean("stage_${stage}_completed", true)
            .putLong("stage_${stage}_score", max(prevScore, score.toLong()))
            .putLong(
                "stage_${stage}_time",
                if (prevTime <= 0L) timeSeconds.toLong() else min(prevTime, timeSeconds.toLong())
            )
            .putLong("stage_${stage}_shards", max(prevShards, shardsCollected.toLong()))
            .putBoolean("stage_${stage}_boss", prevBoss || bossDefeated)
            .putLong("highest_unlocked", max(prevHighest, (stage + 1).coerceAtMost(5).toLong()))
            .putLong("total_score", prevTotalScore + score.toLong())
            .putLong("total_slain", prevTotalSlain + enemiesSlain.toLong())
            .apply()

        _state.value = loadSnapshot()
    }

    companion object {
        fun isPlaceholderFirebaseConfig(context: Context): Boolean {
            return try {
                val clientId = context.getString(R.string.default_web_client_id)
                val dbId = context.getString(R.string.firestore_database_id)
                clientId.startsWith("000000000000-ciplaceholder") || dbId == "ci-placeholder-db"
            } catch (_: Exception) {
                true
            }
        }
    }
}
