package com.example.game.render

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.game.engine.CollapsePhase
import com.example.game.engine.CollectibleKind
import com.example.game.engine.EnemyKind
import com.example.game.engine.EnemyRuntime
import com.example.game.engine.GameEngine
import com.example.game.engine.HazardKind
import com.example.game.engine.PlatformKind
import com.example.game.engine.PlatformRuntime
import com.example.game.engine.StageTheme
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun GameCanvas(
    engine: GameEngine,
    frameTick: Long,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        // Touch frameTick so Compose redraws on every simulation frame
        val tickRead = frameTick
        if (tickRead < 0L) return@Canvas

        val virtualH = 240f
        val scale = size.height / virtualH
        val virtualW = size.width / scale

        val shakeX = if (engine.shakeTimer > 0f) {
            sin(engine.elapsedTime * 80.0).toFloat() * engine.shakeMagnitude
        } else 0f
        val shakeY = if (engine.shakeTimer > 0f) {
            sin(engine.elapsedTime * 65.0 + 1.1).toFloat() * engine.shakeMagnitude * 0.6f
        } else 0f

        withTransform({
            scale(scale, scale, pivot = Offset.Zero)
        }) {
            drawBackground(engine, virtualW, virtualH)

            withTransform({
                translate(left = -engine.cameraX + shakeX, top = -engine.cameraY + shakeY)
            }) {
                drawGravityZones(engine)
                drawHazards(engine)
                drawPlatforms(engine)
                drawArenaGate(engine)
                drawCollectibles(engine)
                drawEnemies(engine)
                drawPlayer(engine)
                drawProjectiles(engine)
                drawParticles(engine)
            }
        }
    }
}

private fun DrawScope.drawBackground(engine: GameEngine, viewW: Float, viewH: Float) {
    val (topCol, midCol, botCol, silhouetteCol, accentCol) = when (engine.stage.theme) {
        StageTheme.TWILIGHT_CASTLE -> listOf(
            Color(0xFF140E2B), Color(0xFF361D4F), Color(0xFF8C3B5E), Color(0xFF1F1638), Color(0xFFFFB266)
        )
        StageTheme.ENCHANTED_FOREST -> listOf(
            Color(0xFF06101F), Color(0xFF0C2236), Color(0xFF133A3F), Color(0xFF091B24), Color(0xFF47E68A)
        )
        StageTheme.VOLCANIC_CAVERN -> listOf(
            Color(0xFF1A080C), Color(0xFF3A1015), Color(0xFF701D14), Color(0xFF240B0E), Color(0xFFFF6D24)
        )
        StageTheme.CELESTIAL_OBSERVATORY -> listOf(
            Color(0xFF070E28), Color(0xFF132557), Color(0xFF214A82), Color(0xFF183166), Color(0xFF2EF2FF)
        )
        StageTheme.FINAL_CITADEL -> listOf(
            Color(0xFF0C0518), Color(0xFF240C3B), Color(0xFF4F1347), Color(0xFF150826), Color(0xFFC74DFF)
        )
    }

    drawRect(
        brush = Brush.verticalGradient(listOf(topCol, midCol, botCol)),
        size = Size(viewW, viewH)
    )

    // Moon / Celestial Sun / Eclipse disc
    val celestialX = viewW * 0.78f - (engine.cameraX * 0.04f)
    val celestialY = 44f
    when (engine.stage.theme) {
        StageTheme.FINAL_CITADEL -> {
            drawCircle(Color(0xFFFF2E55).copy(alpha = 0.25f), radius = 34f, center = Offset(celestialX, celestialY))
            drawCircle(Color(0xFFFF8866), radius = 20f, center = Offset(celestialX, celestialY))
            drawCircle(Color(0xFF0C0518), radius = 16f, center = Offset(celestialX + 2f, celestialY - 1f))
        }
        StageTheme.VOLCANIC_CAVERN -> {
            // Cavern ceiling stalactites
            for (i in 0..14) {
                val sx = ((i * 44f - engine.cameraX * 0.15f) % (viewW + 44f) + (viewW + 44f)) % (viewW + 44f) - 22f
                val h = 20f + (i % 3) * 14f
                drawRect(silhouetteCol, Offset(sx, 0f), Size(18f, h))
            }
        }
        else -> {
            drawCircle(accentCol.copy(alpha = 0.18f), radius = 28f, center = Offset(celestialX, celestialY))
            drawCircle(accentCol.copy(alpha = 0.85f), radius = 15f, center = Offset(celestialX, celestialY))
        }
    }

    // Crisp pixel stars / embers
    for (i in 0..28) {
        val px = ((i * 73f - engine.cameraX * 0.08f) % viewW + viewW) % viewW
        val py = ((i * 37f) % 125f) + 8f
        val twinkle = (sin((engine.elapsedTime * 3f + i).toDouble()).toFloat() + 1f) * 0.5f
        val starCol = if (engine.stage.theme == StageTheme.VOLCANIC_CAVERN) {
            Color(0xFFFF8833).copy(alpha = 0.4f + twinkle * 0.5f)
        } else {
            Color.White.copy(alpha = 0.3f + twinkle * 0.6f)
        }
        drawRect(starCol, Offset(px, py), Size(2f, 2f))
    }

    // Parallax mid-ground spires / trees / pillars
    val step = 64f
    val count = (viewW / step).toInt() + 3
    val parallaxOffset = (engine.cameraX * 0.25f) % step
    for (i in -1..count) {
        val bx = i * step - parallaxOffset
        val bh = 55f + ((i * 19) % 42).let { abs(it) }
        drawRect(silhouetteCol, Offset(bx, viewH - bh), Size(38f, bh))
        if (engine.stage.theme == StageTheme.TWILIGHT_CASTLE || engine.stage.theme == StageTheme.FINAL_CITADEL) {
            // Battlement notches
            drawRect(silhouetteCol, Offset(bx + 4f, viewH - bh - 8f), Size(10f, 8f))
            drawRect(silhouetteCol, Offset(bx + 24f, viewH - bh - 8f), Size(10f, 8f))
        }
    }
}

private fun DrawScope.drawGravityZones(engine: GameEngine) {
    for (gz in engine.stage.gravityZones) {
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0x002EF2FF), Color(0x332EF2FF), Color(0x552EF2FF))
            ),
            topLeft = Offset(gz.x, gz.y),
            size = Size(gz.width, gz.height)
        )
        // Rising starlight streaks
        for (i in 0..5) {
            val sx = gz.x + 10f + (i * (gz.width - 20f) / 5f)
            val sy = gz.y + gz.height - (((engine.elapsedTime * 95f + i * 28f) % gz.height))
            drawRect(Color(0xCC7AF9FF), Offset(sx, sy), Size(2f, 10f))
        }
    }
}

private fun DrawScope.drawPlatforms(engine: GameEngine) {
    val (topCol, bodyCol, borderCol) = when (engine.stage.theme) {
        StageTheme.TWILIGHT_CASTLE -> Triple(Color(0xFF7B6EA8), Color(0xFF3E3563), Color(0xFF1F1936))
        StageTheme.ENCHANTED_FOREST -> Triple(Color(0xFF3CB878), Color(0xFF3D2B24), Color(0xFF1E1410))
        StageTheme.VOLCANIC_CAVERN -> Triple(Color(0xFF6B5358), Color(0xFF2D1E22), Color(0xFFFF6D24))
        StageTheme.CELESTIAL_OBSERVATORY -> Triple(Color(0xFF8BE8FF), Color(0xFF3A5C99), Color(0xFFFFD147))
        StageTheme.FINAL_CITADEL -> Triple(Color(0xFFB57CFF), Color(0xFF2E1E4A), Color(0xFF140C24))
    }

    for (p in engine.platforms) {
        if (p.def.kind == PlatformKind.COLLAPSING && p.collapsePhase == CollapsePhase.FALLEN) {
            // Faint ghost outline before respawning
            drawRect(
                color = Color.White.copy(alpha = 0.16f),
                topLeft = Offset(p.def.x, p.def.y),
                size = Size(p.def.width, p.def.height),
                style = Stroke(width = 1f)
            )
            continue
        }

        val shakeDx = if (p.def.kind == PlatformKind.COLLAPSING && p.collapsePhase == CollapsePhase.SHAKING) {
            sin(engine.elapsedTime * 70.0).toFloat() * 2.2f
        } else 0f

        val px = p.x + shakeDx
        val py = p.y
        val w = p.def.width
        val h = p.def.height

        when (p.def.kind) {
            PlatformKind.UPDRAFT_PAD -> {
                drawRect(Color(0xFF172D4F), Offset(px, py), Size(w, h))
                drawRect(Color(0xFF2EF2FF), Offset(px, py), Size(w, 4f))
                drawRect(Color(0xFFFFD147), Offset(px + 6f, py + 5f), Size(w - 12f, 3f))
            }
            PlatformKind.COLLAPSING -> {
                val crackCol = if (p.collapsePhase == CollapsePhase.SHAKING) Color(0xFFFF6D24) else Color(0xFF1C1414)
                drawRect(Color(0xFF524045), Offset(px, py), Size(w, h))
                drawRect(Color(0xFF9C7A74), Offset(px, py), Size(w, 3f))
                // Cracks
                drawLine(crackCol, Offset(px + w * 0.3f, py), Offset(px + w * 0.38f, py + h), strokeWidth = 1.5f)
                drawLine(crackCol, Offset(px + w * 0.7f, py), Offset(px + w * 0.62f, py + h), strokeWidth = 1.5f)
            }
            PlatformKind.MOVING -> {
                drawRect(bodyCol, Offset(px, py), Size(w, h))
                drawRect(Color(0xFFFFD147), Offset(px, py), Size(w, 3f))
                drawRect(Color(0xFF2EF2FF), Offset(px + 4f, py + 5f), Size(w - 8f, 2f))
            }
            else -> {
                drawRect(bodyCol, Offset(px, py), Size(w, h))
                drawRect(topCol, Offset(px, py), Size(w, 4f))
                drawRect(borderCol, Offset(px, py), Size(w, h), style = Stroke(width = 1f))
                // Pixel brick lines
                var bx = px + 16f
                while (bx < px + w - 4f) {
                    drawLine(borderCol.copy(alpha = 0.45f), Offset(bx, py + 4f), Offset(bx, py + h), strokeWidth = 1f)
                    bx += 16f
                }
            }
        }
    }
}

private fun DrawScope.drawHazards(engine: GameEngine) {
    for (h in engine.stage.hazards) {
        when (h.kind) {
            HazardKind.LAVA_POOL -> {
                drawRect(Color(0xFFB8251E), Offset(h.x, h.y), Size(h.width, h.height))
                drawRect(Color(0xFFFF8822), Offset(h.x, h.y), Size(h.width, 4f))
                val glowOffset = (sin(engine.elapsedTime * 5.0).toFloat() + 1f) * 0.5f
                drawRect(
                    Color(0xFFFFD147).copy(alpha = 0.4f + glowOffset * 0.4f),
                    Offset(h.x + 6f, h.y + 1f),
                    Size(h.width - 12f, 2f)
                )
            }
            HazardKind.SPIKES, HazardKind.VOID_THORNS -> {
                val spikeCol = if (h.kind == HazardKind.VOID_THORNS) Color(0xFFC74DFF) else Color(0xFFC2CCDE)
                val tipCol = if (h.kind == HazardKind.VOID_THORNS) Color(0xFF2EF2FF) else Color(0xFFFF4A5A)
                val count = (h.width / 8f).toInt().coerceAtLeast(1)
                val spikeW = h.width / count
                for (i in 0 until count) {
                    val sx = h.x + i * spikeW
                    val path = Path().apply {
                        moveTo(sx, h.y + h.height)
                        lineTo(sx + spikeW * 0.5f, h.y)
                        lineTo(sx + spikeW, h.y + h.height)
                        close()
                    }
                    drawPath(path, spikeCol)
                    drawRect(tipCol, Offset(sx + spikeW * 0.5f - 1f, h.y), Size(2f, 2f))
                }
            }
        }
    }
}

private fun DrawScope.drawArenaGate(engine: GameEngine) {
    if (engine.bossArenaLocked) {
        drawRect(
            Color(0xAAFF2E55),
            Offset(engine.stage.arenaStartX - 3f, 0f),
            Size(3f, engine.stage.worldHeight)
        )
    } else {
        drawRect(
            Color(0x44FFD147),
            Offset(engine.stage.arenaStartX, 110f),
            Size(2f, 94f)
        )
    }
}

private fun DrawScope.drawCollectibles(engine: GameEngine) {
    for (c in engine.collectibles) {
        if (c.collected) continue
        val bobY = sin(c.bobPhase.toDouble()).toFloat() * 2.5f
        val bmp = when (c.kind) {
            CollectibleKind.SPIRIT_SHARD -> PixelSprites.spriteShard
            CollectibleKind.HEART_ORB -> PixelSprites.spriteHeart
            CollectibleKind.POWER_SPIRIT_WAVE -> PixelSprites.spritePowerWave
            CollectibleKind.POWER_DOUBLE_JUMP -> PixelSprites.spritePowerFeather
            CollectibleKind.POWER_AEGIS_SHIELD -> PixelSprites.spritePowerShield
            CollectibleKind.POWER_SWIFT_BOOTS -> PixelSprites.spritePowerBoots
        }
        val glow = when (c.kind) {
            CollectibleKind.SPIRIT_SHARD -> Color(0x332EF2FF)
            CollectibleKind.HEART_ORB -> Color(0x33FF4A5A)
            else -> Color(0x44FFD147)
        }
        drawCircle(glow, radius = 9f, center = Offset(c.x + 6f, c.y + bobY + 6f))
        drawImage(
            image = bmp,
            dstOffset = IntOffset(c.x.roundToInt(), (c.y + bobY).roundToInt()),
            dstSize = IntSize(12, 12),
            filterQuality = FilterQuality.None
        )
    }
}

private fun DrawScope.drawEnemies(engine: GameEngine) {
    for (e in engine.enemies) {
        if (!e.alive) continue
        val bmp = when (e.kind) {
            EnemyKind.SHADOW_MONSTER ->
                if ((e.aiTimer * 6f).toInt() % 2 == 0) PixelSprites.shadowMonster1 else PixelSprites.shadowMonster2
            EnemyKind.ARMORED_KNIGHT ->
                if ((e.aiTimer * 5f).toInt() % 2 == 0) PixelSprites.knight1 else PixelSprites.knight2
            EnemyKind.BOSS_DUSK_WARDEN -> PixelSprites.bossDuskWarden
            EnemyKind.BOSS_THORNPLATE_KNIGHT -> PixelSprites.bossThornKnight
            EnemyKind.BOSS_PYRE -> PixelSprites.bossPyre
            EnemyKind.BOSS_ASH -> PixelSprites.bossAsh
            EnemyKind.BOSS_ASTRAL_ARCHON -> PixelSprites.bossAstralArchon
            EnemyKind.BOSS_MALAKOR ->
                if (e.bossPhase == 1) PixelSprites.bossMalakorPhase1 else PixelSprites.bossMalakorPhase2
        }

        val cx = e.x + e.width * 0.5f
        val cy = e.y + e.height * 0.5f
        val alpha = if (e.hitFlashTimer > 0f) 0.45f else 1f

        withTransform({
            if (!e.facingRight) {
                scale(-1f, 1f, pivot = Offset(cx, cy))
            }
        }) {
            drawImage(
                image = bmp,
                dstOffset = IntOffset(e.x.roundToInt(), e.y.roundToInt()),
                dstSize = IntSize(e.width.roundToInt(), e.height.roundToInt()),
                alpha = alpha,
                filterQuality = FilterQuality.None
            )
        }

        // Mini HP bar above wounded non-boss enemies
        if (!e.isBoss && e.hp < e.maxHp) {
            val ratio = e.hp.toFloat() / e.maxHp.toFloat()
            drawRect(Color(0xFF140E22), Offset(e.x, e.y - 5f), Size(e.width, 3f))
            drawRect(Color(0xFFFF4A5A), Offset(e.x, e.y - 5f), Size(e.width * ratio, 3f))
        }
        // Shield sparkle on guarded Armored Knight
        if (e.kind == EnemyKind.ARMORED_KNIGHT && e.stateFlag == 3) {
            val shieldX = if (e.facingRight) e.x + e.width - 1f else e.x - 2f
            drawRect(Color(0xAAFFD147), Offset(shieldX, e.y + 4f), Size(3f, 12f))
        }
    }
}

private fun DrawScope.drawPlayer(engine: GameEngine) {
    val p = engine.player
    // Blink during invulnerability
    if (p.invulnTimer > 0f && ((p.invulnTimer * 18f).toInt() % 2 == 0)) return

    val bmp = when {
        p.attackTimer > 0f -> PixelSprites.heroSlash
        !p.grounded -> PixelSprites.heroJump
        abs(p.vx) > 15f ->
            if ((p.animTimer * 10f).toInt() % 2 == 0) PixelSprites.heroRun1 else PixelSprites.heroRun2
        else -> PixelSprites.heroIdle1
    }

    val drawW = 20
    val drawH = 22
    val drawX = p.x - 2f
    val drawY = p.y
    val cx = p.x + p.width * 0.5f
    val cy = p.y + p.height * 0.5f

    // Cheat invincibility golden aura
    if (p.cheatInvincible) {
        val pulse = 15.5f + sin((engine.elapsedTime * 10f).toDouble()).toFloat() * 2f
        drawCircle(
            color = Color(0x44FFD147),
            radius = pulse,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = Color(0xCCFFD147),
            radius = pulse,
            center = Offset(cx, cy),
            style = Stroke(width = 1.6f)
        )
    }

    // Aegis shield aura
    if (p.hasAegisShield) {
        drawCircle(
            color = Color(0x5547E68A),
            radius = 15f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.5f)
        )
    }

    withTransform({
        if (!p.facingRight) {
            scale(-1f, 1f, pivot = Offset(cx, cy))
        }
    }) {
        drawImage(
            image = bmp,
            dstOffset = IntOffset(drawX.roundToInt(), drawY.roundToInt()),
            dstSize = IntSize(drawW, drawH),
            filterQuality = FilterQuality.None
        )
    }

    // Glowing Sword of the Spirit crescent slash arc
    if (p.attackTimer > 0f) {
        val progress = 1f - (p.attackTimer / 0.22f)
        val arcReach = if (p.hasSpiritWave) 30f else 24f
        val arcCenter = Offset(if (p.facingRight) p.x + p.width - 2f else p.x + 2f, p.y + 11f)
        val startAngle = if (p.facingRight) -65f else 115f
        val sweep = if (p.facingRight) 130f else 130f

        drawArc(
            color = Color(0xCC2EF2FF).copy(alpha = (1f - progress * 0.5f)),
            startAngle = startAngle,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = Offset(arcCenter.x - arcReach * 0.65f, arcCenter.y - arcReach * 0.6f),
            size = Size(arcReach * 1.3f, arcReach * 1.2f),
            style = Stroke(width = 3.5f)
        )
        drawArc(
            color = Color.White.copy(alpha = (1f - progress * 0.7f)),
            startAngle = startAngle + 15f,
            sweepAngle = sweep - 30f,
            useCenter = false,
            topLeft = Offset(arcCenter.x - arcReach * 0.55f, arcCenter.y - arcReach * 0.5f),
            size = Size(arcReach * 1.1f, arcReach * 1.0f),
            style = Stroke(width = 1.5f)
        )
    }
}

private fun DrawScope.drawProjectiles(engine: GameEngine) {
    for (pr in engine.projectiles) {
        val col = Color(pr.colorArgb)
        drawCircle(col.copy(alpha = 0.35f), radius = pr.radius * 1.6f, center = Offset(pr.x, pr.y))
        if (pr.fromPlayer) {
            // Crescent spirit wave
            drawRect(col, Offset(pr.x - 3f, pr.y - 6f), Size(6f, 12f))
            drawRect(Color.White, Offset(pr.x - 1f, pr.y - 4f), Size(3f, 8f))
        } else {
            drawCircle(col, radius = pr.radius, center = Offset(pr.x, pr.y))
            drawCircle(Color.White, radius = pr.radius * 0.45f, center = Offset(pr.x, pr.y))
        }
    }
}

private fun DrawScope.drawParticles(engine: GameEngine) {
    for (pt in engine.particles) {
        val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
        drawRect(
            color = Color(pt.colorArgb).copy(alpha = alpha),
            topLeft = Offset(pt.x, pt.y),
            size = Size(pt.size, pt.size)
        )
    }
}
