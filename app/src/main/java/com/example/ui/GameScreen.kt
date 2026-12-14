package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.example.R
import com.example.game.engine.CheatButton
import com.example.game.engine.CheatCodeDetector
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
import kotlin.math.abs

private val ConsoleShellTop = Color(0xFF2D3040)
private val ConsoleShellBottom = Color(0xFF1A1D29)
private val ConsoleBezel = Color(0xFF10131C)
private val DPadCharcoal = Color(0xFF171922)
private val DPadBorder = Color(0xFF3E435A)
private val BerryRed = Color(0xFFB81D5B)
private val BerryRedGlow = Color(0xFFE6397D)
private val PillRubber = Color(0xFF3B4054)

@Composable
fun GameScreen(
    stageNumber: Int,
    invincibilityCheatActive: Boolean = false,
    onInvincibilityChange: (Boolean) -> Unit = {},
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
    val engine = remember(stageNumber, runKey) {
        GameEngine(stage, audio, initialCheatInvincible = invincibilityCheatActive)
    }
    val cheatDetector = remember(stageNumber, runKey) { CheatCodeDetector() }

    var paused by remember(stageNumber, runKey) { mutableStateOf(false) }
    var muted by remember { mutableStateOf(false) }
    var reportedClear by remember(stageNumber, runKey) { mutableStateOf(false) }

    // Multi-touch Game Boy control states
    var leftHeld by remember { mutableStateOf(false) }
    var rightHeld by remember { mutableStateOf(false) }
    var dpadUpHeld by remember { mutableStateOf(false) }
    var dpadDownHeld by remember { mutableStateOf(false) }
    var buttonAJumpHeld by remember { mutableStateOf(false) }
    var jumpEdge by remember { mutableStateOf(false) }
    var attackEdge by remember { mutableStateOf(false) }
    var dashEdge by remember { mutableStateOf(false) }

    var frameTick by remember { mutableLongStateOf(0L) }
    var hud by remember(stageNumber, runKey) { mutableStateOf(engine.snapshotHud()) }

    fun handleCheatInput(button: CheatButton) {
        if (!paused && hud.outcome == GameOutcome.PLAYING && cheatDetector.record(button)) {
            engine.activateInvincibilityCheat()
            onInvincibilityChange(true)
            hud = engine.snapshotHud()
        }
    }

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
                        jumpHeld = buttonAJumpHeld || dpadUpHeld,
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ConsoleShellTop, ConsoleShellBottom)))
    ) {
        // Portrait Game Boy Handheld Layout: strict Upper Half (Screen) / Lower Half (Controls)
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .align(Alignment.Center)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // UPPER HALF (50%): Game Boy Screen Lens Bezel + LCD + Recessed HUD
            Surface(
                modifier = Modifier
                    .weight(0.5f)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = 16.dp,
                    bottomEnd = 38.dp
                ),
                color = ConsoleBezel,
                border = BorderStroke(2.dp, Color(0xFF3F455D))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top Bezel Header: Battery LED + Stage Timer
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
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
                                text = "BATTERY",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedLavender
                            )
                        }
                        Text(
                            text = "R${hud.stageNumber} • ${hud.elapsedSeconds}s",
                            style = MaterialTheme.typography.labelSmall,
                            color = SpiritCyan
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Gameplay LCD Viewport fitted cleanly inside remaining upper-half space
                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        val lcdWidth = min(maxWidth, maxHeight * (16f / 9f))
                        Box(
                            modifier = Modifier
                                .width(lcdWidth)
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(6.dp))
                                .border(2.dp, TwilightBorder, RoundedCornerShape(6.dp))
                                .background(VoidBlack)
                        ) {
                            GameCanvas(
                                engine = engine,
                                frameTick = frameTick,
                                modifier = Modifier.fillMaxSize()
                            )

                            // Mid-screen Stage / Boss Intro Banner inside LCD
                            if (hud.bannerText != null && hud.outcome == GameOutcome.PLAYING && !paused) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 10.dp),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    Surface(
                                        color = ObsidianSurface.copy(alpha = 0.86f),
                                        border = BorderStroke(1.5.dp, SacredGold),
                                        shape = RoundedCornerShape(5.dp)
                                    ) {
                                        Text(
                                            text = hud.bannerText!!,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = SacredGold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Dedicated Recessed Status Strip beneath LCD (zero gameplay occlusion)
                    RecessedStatusStrip(hud = hud)

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "SPIRIT BOY  •  SWORD OF THE SPIRIT",
                        style = MaterialTheme.typography.labelSmall,
                        color = SpiritCyan.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Console Hinge Seam
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(Color(0xFF0E1018))
            )

            // LOWER HALF (50%): Authentic Game Boy Control Deck
            BoxWithConstraints(
                modifier = Modifier
                    .weight(0.5f)
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp)
            ) {
                val compact = maxHeight < 290.dp
                val dpadSize = if (compact) 138.dp else 156.dp
                val armSize = if (compact) 46.dp else 52.dp
                val actionBtnSize = if (compact) 52.dp else 58.dp
                val btnGap = if (compact) 8.dp else 10.dp

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceEvenly,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Main Thumb Controls: Left Cross D-Pad | Right Consistent B / A / Dash Cluster
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // LEFT: Sculpted Classic Cross (+) D-Pad
                        GameBoyDPad(
                            padSize = dpadSize,
                            armSize = armSize,
                            leftHeld = leftHeld,
                            rightHeld = rightHeld,
                            upHeld = dpadUpHeld,
                            downHeld = dpadDownHeld,
                            onDirectionChange = { left, right, up, down ->
                                if (up && !dpadUpHeld) {
                                    jumpEdge = true
                                }
                                leftHeld = left
                                rightHeld = right
                                dpadUpHeld = up
                                dpadDownHeld = down
                            },
                            onDirectionPress = { dir ->
                                handleCheatInput(dir)
                            }
                        )

                        // RIGHT: Uniform Round Game Boy Buttons (X=Dash, B=Slash, A=Jump)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(btnGap)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    GameBoyRoundButton(
                                        letter = "X",
                                        contentDesc = stringResource(R.string.btn_dash),
                                        baseColor = if (hud.dashReadyRatio >= 0.99f) RoyalViolet else ConsoleBezel,
                                        borderColor = if (hud.dashReadyRatio >= 0.99f) SpiritCyan else MutedLavender.copy(alpha = 0.5f),
                                        activeColor = SpiritCyan,
                                        size = actionBtnSize,
                                        testTag = "control_dash",
                                        onPress = { dashEdge = true },
                                        onRelease = {}
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "DASH",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BoneWhite.copy(alpha = 0.85f)
                                    )
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    GameBoyRoundButton(
                                        letter = "B",
                                        contentDesc = stringResource(R.string.btn_slash),
                                        baseColor = BerryRed,
                                        borderColor = BerryRedGlow,
                                        activeColor = SacredGold,
                                        size = actionBtnSize,
                                        testTag = "control_slash",
                                        onPress = {
                                            attackEdge = true
                                            handleCheatInput(CheatButton.B)
                                        },
                                        onRelease = {}
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "SLASH",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BoneWhite.copy(alpha = 0.85f)
                                    )
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                GameBoyRoundButton(
                                    letter = "A",
                                    contentDesc = stringResource(R.string.btn_jump),
                                    baseColor = BerryRed,
                                    borderColor = BerryRedGlow,
                                    activeColor = SpiritCyan,
                                    size = actionBtnSize,
                                    testTag = "control_jump",
                                    onPress = {
                                        buttonAJumpHeld = true
                                        jumpEdge = true
                                        handleCheatInput(CheatButton.A)
                                    },
                                    onRelease = {
                                        buttonAJumpHeld = false
                                    }
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "JUMP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BoneWhite.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    // BOTTOM DECK: Consistent SELECT (Sound) & START (Pause) Pills + Speaker Grille
                    Box(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GameBoySystemPill(
                                label = "SELECT",
                                subLabel = if (muted) "MUTED" else "SOUND",
                                icon = if (muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                accent = if (muted) MutedLavender else SpiritCyan,
                                contentDesc = stringResource(R.string.btn_sound),
                                testTag = "mute_button",
                                onClick = {
                                    muted = !muted
                                    audio.muted = muted
                                }
                            )

                            GameBoySystemPill(
                                label = "START",
                                subLabel = "PAUSE",
                                icon = Icons.Filled.Pause,
                                accent = SacredGold,
                                contentDesc = stringResource(R.string.btn_pause),
                                testTag = "pause_button",
                                onClick = { paused = true }
                            )
                        }

                        // Classic Game Boy diagonal speaker slots on bottom right
                        Canvas(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(width = 60.dp, height = 22.dp)
                                .rotate(-26f)
                        ) {
                            for (i in 0..4) {
                                val x = 8f + i * 11f
                                drawLine(
                                    color = Color(0xFF0A0C12),
                                    start = Offset(x, 2f),
                                    end = Offset(x, size.height - 2f),
                                    strokeWidth = 4.5f,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }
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
                onDisableInvincibility = {
                    engine.deactivateInvincibilityCheat()
                    onInvincibilityChange(false)
                    hud = engine.snapshotHud()
                },
                onExitToMap = onExitToMap
            )
        }
    }
}

@Composable
private fun RecessedStatusStrip(hud: HudSnapshot) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = ObsidianSurface.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, TwilightBorder),
        shape = RoundedCornerShape(6.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    for (i in 1..hud.maxHp) {
                        Icon(
                            imageVector = if (i <= hud.hp) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = null,
                            tint = if (i <= hud.hp) CrimsonEmber else MutedLavender.copy(alpha = 0.45f),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Diamond,
                        contentDescription = null,
                        tint = SpiritCyan,
                        modifier = Modifier.size(13.dp)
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
            }

            if (hud.isCheatInvincible || hud.hasSpiritWave || hud.hasDoubleJump || hud.hasAegisShield || hud.hasSwiftBoots) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    if (hud.isCheatInvincible) PowerTag("INVINCIBLE", SacredGold)
                    if (hud.hasSpiritWave) PowerTag("WAVE", SacredGold)
                    if (hud.hasDoubleJump) PowerTag("2X JUMP", SpiritCyan)
                    if (hud.hasAegisShield) PowerTag("AEGIS", EmeraldVitality)
                    if (hud.hasSwiftBoots) PowerTag("SWIFT", RoyalViolet)
                }
            }

            if (hud.bossActive) {
                Spacer(modifier = Modifier.height(5.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val phaseLabel = if (hud.stageNumber == 5 && hud.bossPhase > 1) " P${hud.bossPhase}" else ""
                    Text(
                        text = "${hud.bossName.uppercase()}$phaseLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrimsonEmber,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val ratio = (hud.bossHp.toFloat() / hud.bossMaxHp.toFloat()).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .background(VoidBlack)
                            .border(1.dp, CrimsonEmber.copy(alpha = 0.7f))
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
private fun GameBoyDPad(
    padSize: Dp,
    armSize: Dp,
    leftHeld: Boolean,
    rightHeld: Boolean,
    upHeld: Boolean,
    downHeld: Boolean,
    onDirectionChange: (left: Boolean, right: Boolean, up: Boolean, down: Boolean) -> Unit,
    onDirectionPress: (CheatButton) -> Unit
) {
    val leftDesc = stringResource(R.string.btn_left)
    val rightDesc = stringResource(R.string.btn_right)
    val jumpDesc = stringResource(R.string.btn_jump)
    val outerCrossLen = padSize - 6.dp
    val innerCrossLen = padSize - 10.dp
    val innerArm = armSize - 4.dp

    Box(
        modifier = Modifier
            .size(padSize)
            .clip(CircleShape)
            .background(ConsoleBezel.copy(alpha = 0.45f))
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    fun computeDir(pos: Offset): CheatButton? {
                        val nx = pos.x / size.width.toFloat()
                        val ny = pos.y / size.height.toFloat()
                        val dx = nx - 0.5f
                        val dy = ny - 0.5f
                        if (abs(dx) < 0.09f && abs(dy) < 0.09f) return null
                        return if (abs(dy) > abs(dx)) {
                            if (dy < 0f) CheatButton.UP else CheatButton.DOWN
                        } else {
                            if (dx < 0f) CheatButton.LEFT else CheatButton.RIGHT
                        }
                    }

                    fun applyDir(dir: CheatButton?) {
                        onDirectionChange(
                            dir == CheatButton.LEFT,
                            dir == CheatButton.RIGHT,
                            dir == CheatButton.UP,
                            dir == CheatButton.DOWN
                        )
                    }

                    var lastDir = computeDir(down.position)
                    applyDir(lastDir)
                    if (lastDir != null) onDirectionPress(lastDir)

                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val active = event.changes.firstOrNull { it.pressed } ?: break
                            val dir = computeDir(active.position)
                            applyDir(dir)
                            if (dir != null && dir != lastDir) {
                                onDirectionPress(dir)
                            }
                            lastDir = dir
                        }
                    } finally {
                        onDirectionChange(false, false, false, false)
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Vertical bar of the + cross
        Box(
            modifier = Modifier
                .width(armSize)
                .height(outerCrossLen)
                .clip(RoundedCornerShape(8.dp))
                .background(DPadCharcoal)
                .border(2.dp, DPadBorder, RoundedCornerShape(8.dp))
        )
        // Horizontal bar of the + cross
        Box(
            modifier = Modifier
                .width(outerCrossLen)
                .height(armSize)
                .clip(RoundedCornerShape(8.dp))
                .background(DPadCharcoal)
                .border(2.dp, DPadBorder, RoundedCornerShape(8.dp))
        )
        // Inner seamless cross fill
        Box(
            modifier = Modifier
                .width(innerArm)
                .height(innerCrossLen)
                .background(DPadCharcoal)
        )
        Box(
            modifier = Modifier
                .width(innerCrossLen)
                .height(innerArm)
                .background(DPadCharcoal)
        )

        // Left Arm indicator + testTag
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(armSize)
                .clip(RoundedCornerShape(8.dp))
                .background(if (leftHeld) SpiritCyan.copy(alpha = 0.25f) else Color.Transparent)
                .semantics { contentDescription = leftDesc }
                .testTag("control_left"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = if (leftHeld) SpiritCyan else MutedLavender,
                modifier = Modifier.size(28.dp)
            )
        }

        // Right Arm indicator + testTag
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(armSize)
                .clip(RoundedCornerShape(8.dp))
                .background(if (rightHeld) SpiritCyan.copy(alpha = 0.25f) else Color.Transparent)
                .semantics { contentDescription = rightDesc }
                .testTag("control_right"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = if (rightHeld) SpiritCyan else MutedLavender,
                modifier = Modifier.size(28.dp)
            )
        }

        // Up Arm indicator (secondary jump)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(armSize)
                .clip(RoundedCornerShape(8.dp))
                .background(if (upHeld) SpiritCyan.copy(alpha = 0.25f) else Color.Transparent)
                .semantics { contentDescription = jumpDesc }
                .testTag("control_up"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.KeyboardArrowUp,
                contentDescription = null,
                tint = if (upHeld) SpiritCyan else MutedLavender.copy(alpha = 0.7f),
                modifier = Modifier.size(26.dp)
            )
        }

        // Down Arm indicator
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .size(armSize)
                .clip(RoundedCornerShape(8.dp))
                .background(if (downHeld) SpiritCyan.copy(alpha = 0.25f) else Color.Transparent)
                .testTag("control_down"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = if (downHeld) SpiritCyan else MutedLavender.copy(alpha = 0.65f),
                modifier = Modifier.size(26.dp)
            )
        }

        // Center Game Boy Thumb Dimple
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(ConsoleBezel)
                .border(1.dp, DPadBorder.copy(alpha = 0.6f), CircleShape)
        )
    }
}

@Composable
private fun GameBoyRoundButton(
    letter: String,
    contentDesc: String,
    baseColor: Color,
    borderColor: Color,
    activeColor: Color,
    size: Dp,
    testTag: String,
    onPress: () -> Unit,
    onRelease: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(if (pressed) activeColor else baseColor)
            .border(
                width = 2.5.dp,
                color = if (pressed) BoneWhite else borderColor,
                shape = CircleShape
            )
            .semantics {
                contentDescription = contentDesc
                role = Role.Button
            }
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
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter,
            style = MaterialTheme.typography.titleMedium,
            color = if (pressed) VoidBlack else BoneWhite
        )
    }
}

@Composable
private fun GameBoySystemPill(
    label: String,
    subLabel: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    contentDesc: String,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .size(width = 92.dp, height = 52.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = contentDesc
                role = Role.Button
            }
            .testTag(testTag),
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .width(62.dp)
                .height(22.dp)
                .rotate(-16f)
                .clip(RoundedCornerShape(11.dp))
                .background(PillRubber)
                .border(1.5.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier
                    .size(14.dp)
                    .rotate(16f)
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = "$label • $subLabel",
            style = MaterialTheme.typography.labelSmall,
            color = MutedLavender,
            maxLines = 1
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
    onDisableInvincibility: () -> Unit,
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
            .background(VoidBlack.copy(alpha = 0.82f))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.widthIn(min = 280.dp, max = 360.dp),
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

                if (hud.isCheatInvincible) {
                    OutlinedButton(
                        onClick = onDisableInvincibility,
                        border = BorderStroke(1.5.dp, SacredGold.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("disable_cheat_button")
                    ) {
                        Text("DISABLE INVINCIBLE CHEAT", style = MaterialTheme.typography.labelSmall, color = SacredGold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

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
