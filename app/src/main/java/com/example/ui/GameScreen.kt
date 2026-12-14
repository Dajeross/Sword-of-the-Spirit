package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.DoubleArrow
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.engine.GameEngine
import com.example.game.engine.GameInput
import com.example.game.engine.GameOutcome
import com.example.game.engine.HudSnapshot
import com.example.game.levels.StageDefinitions
import com.example.game.render.GameCanvas
import com.example.game.render.RetroAudio
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CrimsonEmber
import com.example.ui.theme.EmeraldVitality
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SacredGold
import com.example.ui.theme.SpiritCyan
import com.example.ui.theme.TwilightBorder
import com.example.ui.theme.VoidBlack

@Composable
fun GameScreen(
    stageNumber: Int,
    onStageCleared: (stageNumber: Int, score: Int, timeSeconds: Int, shards: Int, slain: Int) -> Unit,
    onNextStage: (Int) -> Unit,
    onExitToMap: () -> Unit
) {
    val audio = remember { RetroAudio() }
    DisposableEffect(Unit) {
        onDispose { audio.release() }
    }

    var runKey by remember(stageNumber) { mutableLongStateOf(0L) }
    val stage = remember(stageNumber) { StageDefinitions.getStage(stageNumber) }
    val engine = remember(stageNumber, runKey) { GameEngine(stage, audio) }

    var paused by remember(stageNumber, runKey) { mutableStateOf(false) }
    var muted by remember { mutableStateOf(false) }
    var reportedClear by remember(stageNumber, runKey) { mutableStateOf(false) }

    // Multi-touch input states
    var leftHeld by remember { mutableStateOf(false) }
    var rightHeld by remember { mutableStateOf(false) }
    var jumpHeld by remember { mutableStateOf(false) }
    var jumpEdge by remember { mutableStateOf(false) }
    var attackEdge by remember { mutableStateOf(false) }
    var dashEdge by remember { mutableStateOf(false) }

    var frameTick by remember { mutableLongStateOf(0L) }
    var hud by remember(stageNumber, runKey) { mutableStateOf(engine.snapshotHud()) }

    BackHandler {
        if (hud.outcome == GameOutcome.PLAYING) {
            paused = !paused
        } else {
            onExitToMap()
        }
    }

    LaunchedEffect(stageNumber, runKey, paused) {
        var lastNs = 0L
        while (true) {
            withFrameNanos { nowNs ->
                if (lastNs != 0L && !paused) {
                    val dt = ((nowNs - lastNs) / 1_000_000_000.0).toFloat().coerceIn(0f, 0.05f)
                    val input = GameInput(
                        moveLeft = leftHeld,
                        moveRight = rightHeld,
                        jumpHeld = jumpHeld,
                        jumpJustPressed = jumpEdge,
                        attackJustPressed = attackEdge,
                        dashJustPressed = dashEdge
                    )
                    jumpEdge = false
                    attackEdge = false
                    dashEdge = false

                    engine.update(dt, input)
                    hud = engine.snapshotHud()

                    if (hud.outcome == GameOutcome.VICTORY && !reportedClear) {
                        reportedClear = true
                        onStageCleared(
                            stage.number,
                            hud.score,
                            hud.elapsedSeconds,
                            hud.shardsCollected,
                            hud.enemiesSlain
                        )
                    }
                    frameTick++
                }
                lastNs = nowNs
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(VoidBlack)) {
        GameCanvas(
            engine = engine,
            frameTick = frameTick,
            modifier = Modifier.fillMaxSize()
        )

        // Top HUD + Touch Controls Overlay inside safeDrawing insets
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // TOP HUD
            TopHudBar(
                hud = hud,
                muted = muted,
                onToggleMute = {
                    muted = !muted
                    audio.muted = muted
                },
                onPause = { paused = true }
            )

            // Mid-screen Boss / Power-Up Banner
            if (hud.bannerText != null && hud.outcome == GameOutcome.PLAYING && !paused) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = ObsidianSurface.copy(alpha = 0.86f),
                        border = BorderStroke(2.dp, SacredGold),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = hud.bannerText!!,
                            style = MaterialTheme.typography.headlineSmall,
                            color = SacredGold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(1.dp))
            }

            // BOTTOM MULTI-TOUCH ARCADE CONTROLS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                // Left Thumb: Horizontal Movement D-Pad
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TouchHoldButton(
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        label = stringResource(R.string.btn_left),
                        accent = SpiritCyan,
                        active = leftHeld,
                        testTag = "control_left",
                        onHoldChange = { leftHeld = it }
                    )
                    TouchHoldButton(
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        label = stringResource(R.string.btn_right),
                        accent = SpiritCyan,
                        active = rightHeld,
                        testTag = "control_right",
                        onHoldChange = { rightHeld = it }
                    )
                }

                // Right Thumb: Dash, Sword Slash, Jump
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    TouchActionButton(
                        icon = Icons.Filled.DoubleArrow,
                        text = "DASH",
                        contentDesc = stringResource(R.string.btn_dash),
                        accent = if (hud.dashReadyRatio >= 0.99f) RoyalViolet else MutedLavender,
                        sizeDp = 58,
                        testTag = "control_dash",
                        onPress = { dashEdge = true },
                        onRelease = {}
                    )
                    TouchActionButton(
                        icon = Icons.Filled.Bolt,
                        text = "SLASH",
                        contentDesc = stringResource(R.string.btn_slash),
                        accent = SacredGold,
                        sizeDp = 68,
                        testTag = "control_slash",
                        onPress = { attackEdge = true },
                        onRelease = {}
                    )
                    TouchActionButton(
                        icon = Icons.Filled.KeyboardArrowUp,
                        text = "JUMP",
                        contentDesc = stringResource(R.string.btn_jump),
                        accent = SpiritCyan,
                        sizeDp = 68,
                        testTag = "control_jump",
                        onPress = {
                            jumpHeld = true
                            jumpEdge = true
                        },
                        onRelease = {
                            jumpHeld = false
                        }
                    )
                }
            }
        }

        // Pause / Victory / Defeat Overlay
        if (paused || hud.outcome != GameOutcome.PLAYING) {
            OverlayMenu(
                outcome = hud.outcome,
                hud = hud,
                hasNextStage = stage.number < 5,
                onResume = { paused = false },
                onRetry = {
                    paused = false
                    runKey++
                },
                onNextStage = { onNextStage(stage.number + 1) },
                onExitToMap = onExitToMap
            )
        }
    }
}

@Composable
private fun TopHudBar(
    hud: HudSnapshot,
    muted: Boolean,
    onToggleMute: () -> Unit,
    onPause: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        // Left: Hearts, Shards, Power-up badges
        Surface(
            color = ObsidianSurface.copy(alpha = 0.78f),
            border = BorderStroke(1.5.dp, TwilightBorder),
            shape = RoundedCornerShape(6.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    for (i in 1..hud.maxHp) {
                        Icon(
                            imageVector = if (i <= hud.hp) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = null,
                            tint = if (i <= hud.hp) CrimsonEmber else MutedLavender.copy(alpha = 0.5f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Icon(
                        imageVector = Icons.Filled.Diamond,
                        contentDescription = null,
                        tint = SpiritCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${hud.shardsCollected}/${hud.totalShards}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SpiritCyan
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "PTS ${hud.score}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SacredGold
                    )
                }
                if (hud.hasSpiritWave || hud.hasDoubleJump || hud.hasAegisShield || hud.hasSwiftBoots) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (hud.hasSpiritWave) PowerTag("WAVE", SacredGold)
                        if (hud.hasDoubleJump) PowerTag("2X JUMP", SpiritCyan)
                        if (hud.hasAegisShield) PowerTag("AEGIS", EmeraldVitality)
                        if (hud.hasSwiftBoots) PowerTag("SWIFT", RoyalViolet)
                    }
                }
            }
        }

        // Center: Boss HP Bar (when active)
        if (hud.bossActive) {
            Surface(
                color = ObsidianSurface.copy(alpha = 0.85f),
                border = BorderStroke(1.5.dp, CrimsonEmber),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.widthIn(min = 180.dp, max = 270.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val phaseLabel = if (hud.stageNumber == 5 && hud.bossPhase > 1) " (P${hud.bossPhase})" else ""
                    Text(
                        text = "${hud.bossName.uppercase()}$phaseLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrimsonEmber
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val ratio = (hud.bossHp.toFloat() / hud.bossMaxHp.toFloat()).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .background(VoidBlack)
                            .border(1.dp, TwilightBorder)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(ratio)
                                .height(8.dp)
                                .background(CrimsonEmber)
                        )
                    }
                }
            }
        }

        // Right: Stage badge + Mute + Pause
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color = ObsidianSurface.copy(alpha = 0.78f),
                border = BorderStroke(1.5.dp, TwilightBorder),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = "R${hud.stageNumber} • ${hud.elapsedSeconds}s",
                    style = MaterialTheme.typography.labelSmall,
                    color = BoneWhite,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            IconButton(
                onClick = onToggleMute,
                modifier = Modifier
                    .size(48.dp)
                    .background(ObsidianSurface.copy(alpha = 0.78f), CircleShape)
                    .border(1.5.dp, TwilightBorder, CircleShape)
                    .testTag("mute_button")
            ) {
                Icon(
                    imageVector = if (muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = stringResource(R.string.btn_sound),
                    tint = if (muted) MutedLavender else SpiritCyan
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            IconButton(
                onClick = onPause,
                modifier = Modifier
                    .size(48.dp)
                    .background(ObsidianSurface.copy(alpha = 0.78f), CircleShape)
                    .border(1.5.dp, TwilightBorder, CircleShape)
                    .testTag("pause_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Pause,
                    contentDescription = stringResource(R.string.btn_pause),
                    tint = BoneWhite
                )
            }
        }
    }
}

@Composable
private fun PowerTag(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(color.copy(alpha = 0.16f), RoundedCornerShape(4.dp))
            .border(1.dp, color.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
            .padding(horizontal = 5.dp, vertical = 2.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.AutoAwesome,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(10.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}

@Composable
private fun TouchHoldButton(
    icon: ImageVector,
    label: String,
    accent: Color,
    active: Boolean,
    testTag: String,
    onHoldChange: (Boolean) -> Unit
) {
    Box(
        modifier = Modifier
            .size(66.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (active) accent.copy(alpha = 0.35f) else ObsidianSurface.copy(alpha = 0.65f)
            )
            .border(
                width = 2.dp,
                color = if (active) accent else accent.copy(alpha = 0.55f),
                shape = RoundedCornerShape(14.dp)
            )
            .semantics { contentDescription = label }
            .testTag(testTag)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onHoldChange(true)
                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.changes.none { it.pressed }) break
                        }
                    } finally {
                        onHoldChange(false)
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) BoneWhite else accent,
            modifier = Modifier.size(34.dp)
        )
    }
}

@Composable
private fun TouchActionButton(
    icon: ImageVector,
    text: String,
    contentDesc: String,
    accent: Color,
    sizeDp: Int,
    testTag: String,
    onPress: () -> Unit,
    onRelease: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(
                if (pressed) accent.copy(alpha = 0.42f) else ObsidianSurface.copy(alpha = 0.68f)
            )
            .border(
                width = 2.dp,
                color = if (pressed) BoneWhite else accent,
                shape = CircleShape
            )
            .semantics { contentDescription = contentDesc }
            .testTag(testTag)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onPress()
                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.changes.none { it.pressed }) break
                        }
                    } finally {
                        pressed = false
                        onRelease()
                    }
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (pressed) BoneWhite else accent,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (pressed) BoneWhite else accent
        )
    }
}

@Composable
private fun OverlayMenu(
    outcome: GameOutcome,
    hud: HudSnapshot,
    hasNextStage: Boolean,
    onResume: () -> Unit,
    onRetry: () -> Unit,
    onNextStage: () -> Unit,
    onExitToMap: () -> Unit
) {
    val title = when (outcome) {
        GameOutcome.VICTORY -> stringResource(R.string.stage_clear)
        GameOutcome.DEFEAT -> stringResource(R.string.you_fell)
        GameOutcome.PLAYING -> stringResource(R.string.paused)
    }
    val titleColor = when (outcome) {
        GameOutcome.VICTORY -> EmeraldVitality
        GameOutcome.DEFEAT -> CrimsonEmber
        GameOutcome.PLAYING -> SpiritCyan
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack.copy(alpha = 0.78f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.widthIn(min = 320.dp, max = 420.dp),
            shape = RoundedCornerShape(10.dp),
            color = ObsidianSurface,
            border = BorderStroke(2.dp, titleColor)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    tint = titleColor,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = titleColor,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${hud.stageName}  •  Score ${hud.score}  •  Shards ${hud.shardsCollected}/${hud.totalShards}  •  ${hud.elapsedSeconds}s",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BoneWhite,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))

                if (outcome == GameOutcome.PLAYING) {
                    Button(
                        onClick = onResume,
                        colors = ButtonDefaults.buttonColors(containerColor = SpiritCyan, contentColor = VoidBlack),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("resume_button")
                    ) {
                        Text(stringResource(R.string.resume), style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (outcome == GameOutcome.VICTORY && hasNextStage) {
                    Button(
                        onClick = onNextStage,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldVitality, contentColor = VoidBlack),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("next_stage_button")
                    ) {
                        Text(stringResource(R.string.next_stage), style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(containerColor = SacredGold, contentColor = VoidBlack),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("retry_button")
                ) {
                    Text(stringResource(R.string.retry), style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onExitToMap,
                    border = BorderStroke(1.5.dp, TwilightBorder),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("back_to_map_button")
                ) {
                    Text(stringResource(R.string.back_to_map), style = MaterialTheme.typography.labelLarge, color = BoneWhite)
                }
            }
        }
    }
}
