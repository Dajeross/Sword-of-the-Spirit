package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CampaignSnapshot
import com.example.data.StageRecord
import com.example.data.UiState
import com.example.game.engine.StageConfig
import com.example.game.engine.StageTheme
import com.example.game.levels.StageDefinitions
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CrimsonEmber
import com.example.ui.theme.EmeraldVitality
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SacredGold
import com.example.ui.theme.SpiritCyan
import com.example.ui.theme.TwilightBorder
import com.example.ui.theme.TwilightCard
import com.example.ui.theme.VoidBlack

private val ShellTop = Color(0xFF2B2E3D)
private val ShellBottom = Color(0xFF1A1D28)
private val BezelSlate = Color(0xFF10131C)

@Composable
fun StageSelectScreen(
    campaignState: UiState<CampaignSnapshot>,
    saveBanner: String?,
    invincibilityCheatActive: Boolean = false,
    onDisableInvincibility: () -> Unit = {},
    onSelectStage: (Int) -> Unit,
    onSignOut: () -> Unit
) {
    var freeExplore by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ShellTop, ShellBottom)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize(),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = 16.dp,
                bottomEnd = 36.dp
            ),
            color = BezelSlate,
            border = BorderStroke(2.dp, Color(0xFF3E435A))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                // Game Boy Bezel Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(CrimsonEmber)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.game_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = SpiritCyan
                        )
                    }

                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = stringResource(R.string.sign_out),
                            tint = MutedLavender
                        )
                    }
                }

                // Player Status + Mode Toggle Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        when (campaignState) {
                            is UiState.Success -> {
                                val prof = campaignState.data.profile
                                Text(
                                    text = prof.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BoneWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "SCORE ${prof.totalScore} • SLAIN ${prof.totalEnemiesSlain}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SacredGold
                                )
                            }
                            is UiState.Loading -> {
                                Text(
                                    text = "Syncing Realm Chronicles...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedLavender
                                )
                            }
                            is UiState.Error -> {
                                Text(
                                    text = campaignState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CrimsonEmber,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    FilterChip(
                        selected = freeExplore,
                        onClick = { freeExplore = !freeExplore },
                        label = {
                            Text(
                                text = if (freeExplore) stringResource(R.string.unlock_all_stages) else stringResource(R.string.campaign_mode),
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Explore,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalViolet,
                            selectedLabelColor = BoneWhite,
                            selectedLeadingIconColor = SacredGold,
                            containerColor = ObsidianSurface,
                            labelColor = MutedLavender
                        ),
                        modifier = Modifier.testTag("free_explore_toggle")
                    )
                }

                if (invincibilityCheatActive) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = SacredGold.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, SacredGold.copy(alpha = 0.75f)),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onDisableInvincibility)
                            .testTag("invincible_cheat_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = null,
                                    tint = SacredGold,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "INVINCIBLE CHEAT ACTIVE (ALL LEVELS)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SacredGold
                                )
                            }
                            Text(
                                text = "TAP OFF",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedLavender
                            )
                        }
                    }
                }

                if (saveBanner != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = saveBanner,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldVitality
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Inner Cartridge Screen List
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(VoidBlack)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_title_backdrop_1797259678671),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        alpha = 0.28f
                    )

                    when (campaignState) {
                        is UiState.Loading -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = SpiritCyan)
                            }
                        }
                        is UiState.Error, is UiState.Success -> {
                            val snapshot = (campaignState as? UiState.Success)?.data
                            val highestUnlocked = (snapshot?.profile?.highestUnlockedStage ?: 1L).toInt()
                            val records = snapshot?.stageRecords ?: emptyMap()

                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(10.dp)
                            ) {
                                items(StageDefinitions.allStages, key = { it.number }) { stage ->
                                    val isUnlocked = freeExplore || stage.number <= highestUnlocked
                                    StageCard(
                                        stage = stage,
                                        record = records[stage.number],
                                        unlocked = isUnlocked,
                                        onPlay = { onSelectStage(stage.number) }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "SPIRIT BOY  •  CARTRIDGE SELECT",
                    style = MaterialTheme.typography.labelSmall,
                    color = SpiritCyan.copy(alpha = 0.72f),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
private fun StageCard(
    stage: StageConfig,
    record: StageRecord?,
    unlocked: Boolean,
    onPlay: () -> Unit
) {
    val accent = when (stage.theme) {
        StageTheme.TWILIGHT_CASTLE -> RoyalViolet
        StageTheme.ENCHANTED_FOREST -> EmeraldVitality
        StageTheme.VOLCANIC_CAVERN -> Color(0xFFFF6D24)
        StageTheme.CELESTIAL_OBSERVATORY -> SpiritCyan
        StageTheme.FINAL_CITADEL -> CrimsonEmber
    }
    val icon = when (stage.theme) {
        StageTheme.TWILIGHT_CASTLE -> Icons.Filled.Castle
        StageTheme.ENCHANTED_FOREST -> Icons.Filled.Forest
        StageTheme.VOLCANIC_CAVERN -> Icons.Filled.LocalFireDepartment
        StageTheme.CELESTIAL_OBSERVATORY -> Icons.Filled.Star
        StageTheme.FINAL_CITADEL -> Icons.Filled.Shield
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stage_card_${stage.number}")
            .clickable(enabled = unlocked, onClick = onPlay),
        shape = RoundedCornerShape(8.dp),
        color = if (unlocked) TwilightCard.copy(alpha = 0.94f) else ObsidianSurface.copy(alpha = 0.78f),
        border = BorderStroke(2.dp, if (unlocked) accent else TwilightBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (unlocked) accent else MutedLavender,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "REALM ${stage.number}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (unlocked) accent else MutedLavender
                    )
                }
                if (record?.completed == true) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Cleared",
                        tint = EmeraldVitality,
                        modifier = Modifier.size(18.dp)
                    )
                } else if (!unlocked) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Locked",
                        tint = MutedLavender,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stage.name.uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = if (unlocked) BoneWhite else MutedLavender,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = stage.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedLavender,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = SacredGold,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stage.mechanicsSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = BoneWhite.copy(alpha = 0.9f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "BOSS: ${stage.bossTitle}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CrimsonEmber,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (record != null && record.completed) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "BEST ${record.bestScore}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SacredGold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Filled.Diamond,
                            contentDescription = null,
                            tint = SpiritCyan,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${record.shardsCollected} • ${record.bestTimeSeconds}s",
                            style = MaterialTheme.typography.labelSmall,
                            color = SpiritCyan
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onPlay,
                enabled = unlocked,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = VoidBlack,
                    disabledContainerColor = TwilightBorder.copy(alpha = 0.5f),
                    disabledContentColor = MutedLavender
                ),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("play_stage_${stage.number}")
            ) {
                if (unlocked) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.play_stage),
                        style = MaterialTheme.typography.labelLarge
                    )
                } else {
                    Text(
                        text = stringResource(R.string.locked_stage),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}
