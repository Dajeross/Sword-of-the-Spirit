package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.GameProgressRepository
import com.example.data.LocalProgressStore
import com.example.data.UiState
import com.example.data.authStateFlow
import com.example.data.signOut
import com.example.ui.AuthScreen
import com.example.ui.CampaignViewModel
import com.example.ui.GameScreen
import com.example.ui.StageSelectScreen
import com.example.ui.theme.SpiritBladeTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            SpiritBladeTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val isPlaceholderConfig = remember(context) {
        LocalProgressStore.isPlaceholderFirebaseConfig(context)
    }
    var offlineSession by remember { mutableStateOf(false) }
    var invincibilityCheatActive by remember { mutableStateOf(false) }

    if (user == null && !(isPlaceholderConfig && offlineSession)) {
        AuthScreen(
            onAuthSuccess = { /* authStateFlow emits updated FirebaseUser */ },
            onPlayOffline = { offlineSession = true }
        )
    } else if (user == null) {
        // Offline CI-placeholder build mode: uses SharedPreferences only, never touches Firestore
        val localStore = remember(context) { LocalProgressStore(context) }
        val localSnapshot by localStore.state.collectAsStateWithLifecycle()
        var activeStage by remember { mutableStateOf<Int?>(null) }
        var localBanner by remember { mutableStateOf<String?>(null) }

        val stageNum = activeStage
        if (stageNum == null) {
            StageSelectScreen(
                campaignState = UiState.Success(localSnapshot),
                saveBanner = localBanner,
                invincibilityCheatActive = invincibilityCheatActive,
                onDisableInvincibility = { invincibilityCheatActive = false },
                onSelectStage = { selected ->
                    localBanner = null
                    activeStage = selected
                },
                onSignOut = {
                    offlineSession = false
                }
            )
        } else {
            GameScreen(
                stageNumber = stageNum,
                invincibilityCheatActive = invincibilityCheatActive,
                onInvincibilityChange = { invincibilityCheatActive = it },
                onStageCleared = { num, score, timeSec, shards, slain ->
                    localStore.recordStageClear(
                        stageNumber = num,
                        score = score,
                        timeSeconds = timeSec,
                        shardsCollected = shards,
                        enemiesSlain = slain,
                        bossDefeated = true
                    )
                    localBanner = "Saved locally on device!"
                },
                onNextStage = { nextNum ->
                    activeStage = nextNum.coerceIn(1, 5)
                },
                onExitToMap = {
                    activeStage = null
                }
            )
        }
    } else {
        val uid = user.uid
        key(uid) {
            val campaignViewModel: CampaignViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val db = FirebaseFirestore.getInstance(
                            app.getString(R.string.firestore_database_id)
                        )
                        CampaignViewModel(
                            repository = GameProgressRepository(db),
                            currentUserId = uid,
                            initialDisplayName = user.displayName
                        )
                    }
                }
            )

            val campaignState by campaignViewModel.campaignState.collectAsStateWithLifecycle()
            val saveBanner by campaignViewModel.saveBanner.collectAsStateWithLifecycle()
            var activeStage by remember { mutableStateOf<Int?>(null) }

            val stageNum = activeStage
            if (stageNum == null) {
                StageSelectScreen(
                    campaignState = campaignState,
                    saveBanner = saveBanner,
                    invincibilityCheatActive = invincibilityCheatActive,
                    onDisableInvincibility = { invincibilityCheatActive = false },
                    onSelectStage = { selected ->
                        campaignViewModel.clearSaveBanner()
                        activeStage = selected
                    },
                    onSignOut = {
                        signOut(credentialManager = credentialManager, scope = scope)
                    }
                )
            } else {
                GameScreen(
                    stageNumber = stageNum,
                    invincibilityCheatActive = invincibilityCheatActive,
                    onInvincibilityChange = { invincibilityCheatActive = it },
                    onStageCleared = { num, score, timeSec, shards, slain ->
                        campaignViewModel.recordStageClear(
                            stageNumber = num,
                            score = score,
                            timeSeconds = timeSec,
                            shardsCollected = shards,
                            enemiesSlain = slain,
                            bossDefeated = true
                        )
                    },
                    onNextStage = { nextNum ->
                        activeStage = nextNum.coerceIn(1, 5)
                    },
                    onExitToMap = {
                        activeStage = null
                    }
                )
            }
        }
    }
}
