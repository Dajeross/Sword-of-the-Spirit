package com.example.game.engine

import com.example.game.render.RetroAudio
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign
import kotlin.math.sin

class GameEngine(
    val stage: StageConfig,
    private val audio: RetroAudio? = null,
    initialCheatInvincible: Boolean = false
) {
    val player = PlayerRuntime(
        x = stage.spawnX,
        y = stage.spawnY,
        cheatInvincible = initialCheatInvincible
    )
    val platforms = stage.platforms.map { PlatformRuntime(it) }
    val collectibles = stage.collectibles.map { it.copy() }
    val enemies = stage.enemies.mapIndexed { idx, s -> createEnemy(idx + 1, s) }.toMutableList()
    val projectiles = mutableListOf<ProjectileRuntime>()
    val particles = mutableListOf<ParticleRuntime>()

    var cameraX: Float = 0f
        private set
    var cameraY: Float = 0f
        private set
    var shakeTimer: Float = 0f
        private set
    var shakeMagnitude: Float = 0f
        private set

    var score: Int = 0
        private set
    var shardsCollected: Int = 0
        private set
    val totalShards: Int = stage.collectibles.count { it.kind == CollectibleKind.SPIRIT_SHARD }
    var enemiesSlain: Int = 0
        private set
    var elapsedTime: Float = 0f
        private set
    var outcome: GameOutcome = GameOutcome.PLAYING
        private set

    var bossArenaLocked: Boolean = false
        private set
    private var bannerText: String? = "${stage.name.uppercase()}"
    private var bannerTimer: Float = 2.6f

    private var lastSafeX: Float = stage.spawnX
    private var lastSafeY: Float = stage.spawnY
    private var nextEntityId: Int = 1000
    private var hitIdsThisSwing = HashSet<Int>()

    private fun createEnemy(id: Int, spawn: EnemySpawn): EnemyRuntime {
        return when (spawn.kind) {
            EnemyKind.SHADOW_MONSTER -> EnemyRuntime(
                id = id, kind = spawn.kind, x = spawn.x, y = spawn.y,
                width = 16f, height = 14f, patrolMinX = spawn.patrolMinX, patrolMaxX = spawn.patrolMaxX,
                hp = 2, maxHp = 2, isBoss = false, attackCooldown = 2.2f
            )
            EnemyKind.ARMORED_KNIGHT -> EnemyRuntime(
                id = id, kind = spawn.kind, x = spawn.x, y = spawn.y,
                width = 18f, height = 22f, patrolMinX = spawn.patrolMinX, patrolMaxX = spawn.patrolMaxX,
                hp = 4, maxHp = 4, isBoss = false, attackCooldown = 2.0f
            )
            EnemyKind.BOSS_DUSK_WARDEN -> EnemyRuntime(
                id = id, kind = spawn.kind, x = spawn.x, y = spawn.y,
                width = 28f, height = 28f, patrolMinX = spawn.patrolMinX, patrolMaxX = spawn.patrolMaxX,
                hp = 16, maxHp = 16, isBoss = true, attackCooldown = 1.6f
            )
            EnemyKind.BOSS_THORNPLATE_KNIGHT -> EnemyRuntime(
                id = id, kind = spawn.kind, x = spawn.x, y = spawn.y,
                width = 30f, height = 30f, patrolMinX = spawn.patrolMinX, patrolMaxX = spawn.patrolMaxX,
                hp = 22, maxHp = 22, isBoss = true, attackCooldown = 1.5f
            )
            EnemyKind.BOSS_PYRE -> EnemyRuntime(
                id = id, kind = spawn.kind, x = spawn.x, y = spawn.y,
                width = 26f, height = 26f, patrolMinX = spawn.patrolMinX, patrolMaxX = spawn.patrolMaxX,
                hp = 16, maxHp = 16, isBoss = true, attackCooldown = 1.5f
            )
            EnemyKind.BOSS_ASH -> EnemyRuntime(
                id = id, kind = spawn.kind, x = spawn.x, y = spawn.y,
                width = 26f, height = 26f, patrolMinX = spawn.patrolMinX, patrolMaxX = spawn.patrolMaxX,
                hp = 16, maxHp = 16, isBoss = true, attackCooldown = 1.8f
            )
            EnemyKind.BOSS_ASTRAL_ARCHON -> EnemyRuntime(
                id = id, kind = spawn.kind, x = spawn.x, y = spawn.y,
                width = 30f, height = 30f, patrolMinX = spawn.patrolMinX, patrolMaxX = spawn.patrolMaxX,
                hp = 26, maxHp = 26, isBoss = true, attackCooldown = 1.4f
            )
            EnemyKind.BOSS_MALAKOR -> EnemyRuntime(
                id = id, kind = spawn.kind, x = spawn.x, y = spawn.y,
                width = 34f, height = 34f, patrolMinX = spawn.patrolMinX, patrolMaxX = spawn.patrolMaxX,
                hp = 42, maxHp = 42, isBoss = true, attackCooldown = 1.3f
            )
        }
    }

    fun update(dt: Float, input: GameInput) {
        if (outcome != GameOutcome.PLAYING) {
            updateParticles(dt)
            return
        }
        val step = dt.coerceAtMost(0.033f)
        elapsedTime += step
        if (bannerTimer > 0f) {
            bannerTimer -= step
            if (bannerTimer <= 0f) bannerText = null
        }
        if (shakeTimer > 0f) shakeTimer -= step

        updatePlatforms(step)
        updatePlayer(step, input)
        updateCollectibles(step)
        updateEnemies(step)
        updateProjectiles(step)
        updateParticles(step)
        updateCamera(step)

        // Check Boss Arena trigger
        if (!bossArenaLocked && player.x >= stage.arenaStartX + 18f) {
            bossArenaLocked = true
            bannerText = stage.bossTitle.uppercase()
            bannerTimer = 2.6f
            audio?.playPowerUp()
        }

        // Victory check: all bosses in stage defeated
        val bosses = enemies.filter { it.isBoss }
        if (bosses.isNotEmpty() && bosses.none { it.alive }) {
            outcome = GameOutcome.VICTORY
            score += 500 + (player.hp * 100)
            bannerText = "BOSS VANQUISHED!"
            bannerTimer = 4f
            audio?.playVictory()
        }
    }

    fun activateInvincibilityCheat() {
        player.cheatInvincible = true
        player.hp = player.maxHp
        bannerText = "INVINCIBLE MODE!"
        bannerTimer = 2.6f
        audio?.playPowerUp()
        spawnBurst(player.x + player.width * 0.5f, player.y + player.height * 0.5f, 0xFFFFD147, 20)
    }

    fun deactivateInvincibilityCheat() {
        player.cheatInvincible = false
        bannerText = "INVINCIBLE OFF"
        bannerTimer = 1.6f
    }

    private fun updatePlatforms(dt: Float) {
        for (p in platforms) {
            val prevX = p.x
            val prevY = p.y
            when (p.def.kind) {
                PlatformKind.MOVING -> {
                    p.timer += dt * p.def.moveSpeed
                    val factor = (sin(p.timer.toDouble()).toFloat() + 1f) * 0.5f
                    p.x = p.def.x + p.def.moveRangeX * factor
                    p.y = p.def.y + p.def.moveRangeY * factor
                }
                PlatformKind.COLLAPSING -> {
                    when (p.collapsePhase) {
                        CollapsePhase.INTACT -> Unit
                        CollapsePhase.SHAKING -> {
                            p.collapseTimer -= dt
                            if (p.collapseTimer <= 0f) {
                                p.collapsePhase = CollapsePhase.FALLEN
                                p.collapseTimer = 2.3f
                                spawnBurst(p.x + p.def.width * 0.5f, p.y + 4f, 0xFFB0A8D4, 8)
                            }
                        }
                        CollapsePhase.FALLEN -> {
                            p.collapseTimer -= dt
                            if (p.collapseTimer <= 0f) {
                                p.collapsePhase = CollapsePhase.INTACT
                                p.x = p.def.x
                                p.y = p.def.y
                            }
                        }
                    }
                }
                else -> Unit
            }
            p.dx = p.x - prevX
            p.dy = p.y - prevY
        }
    }

    private fun updatePlayer(dt: Float, input: GameInput) {
        player.animTimer += dt
        if (player.invulnTimer > 0f) player.invulnTimer -= dt
        if (player.attackCooldown > 0f) player.attackCooldown -= dt
        if (player.dashCooldown > 0f) player.dashCooldown -= dt

        // Determine gravity scale from stage + overlapping gravity zones
        var gScale = stage.baseGravityScale
        var updraftAccel = 0f
        val pCx = player.x + player.width * 0.5f
        val pCy = player.y + player.height * 0.5f
        for (gz in stage.gravityZones) {
            if (pCx in gz.x..(gz.x + gz.width) && pCy in gz.y..(gz.y + gz.height)) {
                gScale = gz.gravityScale
                updraftAccel = gz.upwardForce
            }
        }
        player.gravityScale = gScale

        // Timers for smooth jumping
        if (player.grounded) {
            player.coyoteTimer = 0.11f
            player.extraJumpsRemaining = if (player.hasDoubleJump) 1 else 0
        } else if (player.coyoteTimer > 0f) {
            player.coyoteTimer -= dt
        }

        if (input.jumpJustPressed) {
            player.jumpBufferTimer = 0.12f
        } else if (player.jumpBufferTimer > 0f) {
            player.jumpBufferTimer -= dt
        }

        // Dash input
        if (input.dashJustPressed && player.dashCooldown <= 0f && player.dashTimer <= 0f) {
            player.dashTimer = 0.14f
            player.dashCooldown = if (player.hasSwiftBoots) 0.55f else 0.90f
            player.invulnTimer = max(player.invulnTimer, 0.16f)
            player.vy = 0f
            audio?.playDash()
            spawnBurst(pCx, pCy, 0xFF2EF2FF, 8)
        }

        val moveSpeed = if (player.hasSwiftBoots) 182f else 148f
        if (player.dashTimer > 0f) {
            player.dashTimer -= dt
            val dir = if (player.facingRight) 1f else -1f
            player.vx = dir * 320f
            player.vy = 0f
            if ((player.animTimer * 40).toInt() % 2 == 0) {
                particles.add(
                    ParticleRuntime(
                        x = player.x + 6f, y = player.y + 8f,
                        vx = -dir * 20f, vy = 0f, size = 4f,
                        colorArgb = 0xFF2EF2FF, life = 0.16f, maxLife = 0.16f,
                        gravityAffected = false
                    )
                )
            }
        } else {
            val targetVx = when {
                input.moveLeft && !input.moveRight -> {
                    player.facingRight = false
                    -moveSpeed
                }
                input.moveRight && !input.moveLeft -> {
                    player.facingRight = true
                    moveSpeed
                }
                else -> 0f
            }
            val accel = if (player.grounded) 1800f else 1250f
            player.vx = moveToward(player.vx, targetVx, accel * dt)

            // Jump execution (coyote or double jump)
            if (player.jumpBufferTimer > 0f) {
                if (player.coyoteTimer > 0f) {
                    player.vy = -335f
                    player.grounded = false
                    player.coyoteTimer = 0f
                    player.jumpBufferTimer = 0f
                    audio?.playJump()
                    spawnBurst(pCx, player.y + player.height, 0xFFD0D8FF, 5)
                } else if (player.extraJumpsRemaining > 0) {
                    player.vy = -310f
                    player.extraJumpsRemaining--
                    player.jumpBufferTimer = 0f
                    audio?.playJump()
                    spawnBurst(pCx, player.y + player.height, 0xFF8CEBFF, 8)
                }
            }

            // Variable jump height when jump button released early
            if (!input.jumpHeld && player.vy < -110f) {
                player.vy += 1200f * dt
            }

            // Gravity + celestial updraft
            val gravity = 820f * gScale
            player.vy = (player.vy + (gravity + updraftAccel) * dt).coerceIn(-360f, 430f)
        }

        // Sword of the Spirit Attack
        if (input.attackJustPressed && player.attackCooldown <= 0f) {
            player.attackTimer = 0.22f
            player.attackCooldown = 0.28f
            player.attackCombo = (player.attackCombo + 1) % 2
            hitIdsThisSwing.clear()
            audio?.playSlash()

            if (player.hasSpiritWave) {
                val dir = if (player.facingRight) 1f else -1f
                projectiles.add(
                    ProjectileRuntime(
                        id = nextEntityId++,
                        x = if (player.facingRight) player.x + player.width + 4f else player.x - 4f,
                        y = player.y + 10f,
                        vx = dir * 270f,
                        vy = 0f,
                        radius = 6f,
                        fromPlayer = true,
                        colorArgb = 0xFF2EF2FF,
                        damage = 1,
                        life = 0.85f
                    )
                )
                audio?.playSpiritWave()
            }
        }

        if (player.attackTimer > 0f) {
            player.attackTimer -= dt
            performSwordHitChecks()
        }

        // Horizontal move & solid collision
        player.x += player.vx * dt
        val minBoundX = if (bossArenaLocked) stage.arenaStartX else 0f
        player.x = player.x.coerceIn(minBoundX, stage.worldWidth - player.width)
        resolveHorizontalCollisions()

        // Vertical move & platform collision
        val wasGrounded = player.grounded
        player.grounded = false
        val prevBottom = player.y + player.height
        player.y += player.vy * dt
        resolveVerticalCollisions(prevBottom)

        // Track safe ground for pit respawn
        if (player.grounded && !wasGrounded) {
            spawnBurst(pCx, player.y + player.height, 0xFF9EA6C7, 4)
        }
        if (player.grounded) {
            val standingOnSolid = platforms.any {
                it.def.kind == PlatformKind.SOLID &&
                    player.x + player.width > it.x + 2f &&
                    player.x < it.x + it.def.width - 2f &&
                    abs((player.y + player.height) - it.y) < 3f
            }
            if (standingOnSolid) {
                lastSafeX = player.x
                lastSafeY = player.y
            }
        }

        // Hazard collisions
        if (!player.cheatInvincible && player.invulnTimer <= 0f) {
            for (h in stage.hazards) {
                if (rectsOverlap(
                        player.x + 2f, player.y + 3f, player.width - 4f, player.height - 4f,
                        h.x + 2f, h.y + 3f, h.width - 4f, h.height - 3f
                    )
                ) {
                    damagePlayer(1, bounceUp = true)
                    break
                }
            }
        }

        // Pit fall recovery
        if (player.y > stage.worldHeight + 28f) {
            damagePlayer(1, bounceUp = false)
            if (outcome == GameOutcome.PLAYING) {
                player.x = if (bossArenaLocked) max(lastSafeX, stage.arenaStartX + 24f) else lastSafeX
                player.y = min(lastSafeY, stage.worldHeight - 60f)
                player.vx = 0f
                player.vy = 0f
            }
        }
    }

    private fun resolveHorizontalCollisions() {
        for (p in platforms) {
            if (p.def.kind != PlatformKind.SOLID) continue
            if (rectsOverlap(player.x, player.y + 2f, player.width, player.height - 4f, p.x, p.y, p.def.width, p.def.height)) {
                if (player.vx > 0f) {
                    player.x = p.x - player.width
                    player.vx = 0f
                } else if (player.vx < 0f) {
                    player.x = p.x + p.def.width
                    player.vx = 0f
                }
            }
        }
    }

    private fun resolveVerticalCollisions(prevBottom: Float) {
        for (p in platforms) {
            if (p.def.kind == PlatformKind.COLLAPSING && p.collapsePhase == CollapsePhase.FALLEN) continue
            val horizOverlap = player.x + player.width > p.x + 1f && player.x < p.x + p.def.width - 1f
            if (!horizOverlap) continue

            if (p.def.kind == PlatformKind.SOLID) {
                if (rectsOverlap(player.x, player.y, player.width, player.height, p.x, p.y, p.def.width, p.def.height)) {
                    if (player.vy >= 0f && prevBottom <= p.y + 10f) {
                        player.y = p.y - player.height
                        player.vy = 0f
                        player.grounded = true
                    } else if (player.vy < 0f && player.y >= p.y + p.def.height - 10f) {
                        player.y = p.y + p.def.height
                        player.vy = 0f
                    }
                }
            } else {
                // One-way / Moving / Collapsing / Updraft landing from above
                if (player.vy >= 0f && prevBottom <= p.y + 8f && player.y + player.height >= p.y) {
                    player.y = p.y - player.height
                    player.vy = 0f
                    player.grounded = true
                    if (p.def.kind == PlatformKind.MOVING) {
                        player.x += p.dx
                    } else if (p.def.kind == PlatformKind.COLLAPSING && p.collapsePhase == CollapsePhase.INTACT) {
                        p.collapsePhase = CollapsePhase.SHAKING
                        p.collapseTimer = 0.55f
                    } else if (p.def.kind == PlatformKind.UPDRAFT_PAD) {
                        player.vy = -370f
                        player.grounded = false
                        audio?.playJump()
                        spawnBurst(player.x + player.width * 0.5f, p.y, 0xFF2EF2FF, 10)
                    }
                }
            }
        }
    }

    private fun performSwordHitChecks() {
        val reach = if (player.hasSpiritWave) 32f else 26f
        val slashX = if (player.facingRight) player.x + player.width - 2f else player.x - reach + 2f
        val slashY = player.y - 2f
        val slashH = player.height + 4f

        for (e in enemies) {
            if (!e.alive || hitIdsThisSwing.contains(e.id)) continue
            if (rectsOverlap(slashX, slashY, reach, slashH, e.x, e.y, e.width, e.height)) {
                hitIdsThisSwing.add(e.id)
                val attackFromRight = (player.x + player.width * 0.5f) > (e.x + e.width * 0.5f)
                val blockedByShield = e.kind == EnemyKind.ARMORED_KNIGHT &&
                    e.stateFlag == 3 &&
                    ((e.facingRight && attackFromRight) || (!e.facingRight && !attackFromRight))

                if (blockedByShield) {
                    e.vx = if (attackFromRight) -80f else 80f
                    e.stateFlag = 0
                    spawnBurst(e.x + e.width * 0.5f, e.y + e.height * 0.5f, 0xFFFFD147, 7)
                    audio?.playHitEnemy()
                } else {
                    damageEnemy(e, damage = 1, knockDir = if (player.facingRight) 1f else -1f)
                }
            }
        }
    }

    private fun damageEnemy(e: EnemyRuntime, damage: Int, knockDir: Float) {
        e.hp -= damage
        e.hitFlashTimer = 0.14f
        if (!e.isBoss) {
            e.vx = knockDir * 110f
            e.vy = -80f
        }
        shakeTimer = 0.08f
        shakeMagnitude = 2.5f
        audio?.playHitEnemy()
        spawnBurst(e.x + e.width * 0.5f, e.y + e.height * 0.5f, 0xFF2EF2FF, 9)

        if (e.hp <= 0) {
            e.alive = false
            enemiesSlain++
            score += if (e.isBoss) 600 else 120
            spawnBurst(e.x + e.width * 0.5f, e.y + e.height * 0.5f, 0xFFFFD147, if (e.isBoss) 28 else 14)
        }
    }

    private fun damagePlayer(amount: Int, bounceUp: Boolean) {
        if (player.cheatInvincible || player.invulnTimer > 0f || outcome != GameOutcome.PLAYING) return
        if (player.hasAegisShield) {
            player.hasAegisShield = false
            player.invulnTimer = 1.1f
            if (bounceUp) player.vy = -220f
            shakeTimer = 0.12f
            shakeMagnitude = 3f
            spawnBurst(player.x + 8f, player.y + 10f, 0xFF47E68A, 14)
            audio?.playPowerUp()
            return
        }
        player.hp = (player.hp - amount).coerceAtLeast(0)
        player.invulnTimer = 1.15f
        if (bounceUp) player.vy = -240f
        shakeTimer = 0.16f
        shakeMagnitude = 4f
        audio?.playHurt()
        spawnBurst(player.x + 8f, player.y + 10f, 0xFFFF4A5A, 12)

        if (player.hp <= 0) {
            outcome = GameOutcome.DEFEAT
            bannerText = "SPIRIT SHATTERED"
            bannerTimer = 4f
        }
    }

    private fun updateCollectibles(dt: Float) {
        for (c in collectibles) {
            if (c.collected) continue
            c.bobPhase += dt * 3.5f
            if (rectsOverlap(player.x, player.y, player.width, player.height, c.x, c.y, 12f, 12f)) {
                c.collected = true
                when (c.kind) {
                    CollectibleKind.SPIRIT_SHARD -> {
                        shardsCollected++
                        score += 50
                        audio?.playShard()
                        spawnBurst(c.x + 6f, c.y + 6f, 0xFF2EF2FF, 8)
                    }
                    CollectibleKind.HEART_ORB -> {
                        player.hp = (player.hp + 1).coerceAtMost(player.maxHp)
                        score += 75
                        audio?.playPowerUp()
                        spawnBurst(c.x + 6f, c.y + 6f, 0xFFFF4A5A, 10)
                    }
                    CollectibleKind.POWER_SPIRIT_WAVE -> {
                        player.hasSpiritWave = true
                        score += 150
                        bannerText = "SPIRIT WAVE UNLOCKED!"
                        bannerTimer = 2.0f
                        audio?.playPowerUp()
                        spawnBurst(c.x + 6f, c.y + 6f, 0xFFFFD147, 14)
                    }
                    CollectibleKind.POWER_DOUBLE_JUMP -> {
                        player.hasDoubleJump = true
                        player.extraJumpsRemaining = 1
                        score += 150
                        bannerText = "SERAPH DOUBLE JUMP!"
                        bannerTimer = 2.0f
                        audio?.playPowerUp()
                        spawnBurst(c.x + 6f, c.y + 6f, 0xFF8CEBFF, 14)
                    }
                    CollectibleKind.POWER_AEGIS_SHIELD -> {
                        player.hasAegisShield = true
                        score += 150
                        bannerText = "AEGIS SHIELD ACTIVE!"
                        bannerTimer = 2.0f
                        audio?.playPowerUp()
                        spawnBurst(c.x + 6f, c.y + 6f, 0xFF47E68A, 14)
                    }
                    CollectibleKind.POWER_SWIFT_BOOTS -> {
                        player.hasSwiftBoots = true
                        score += 150
                        bannerText = "SWIFT GREAVES!"
                        bannerTimer = 2.0f
                        audio?.playPowerUp()
                        spawnBurst(c.x + 6f, c.y + 6f, 0xFF9B6BFF, 14)
                    }
                }
            }
        }
    }

    private fun updateEnemies(dt: Float) {
        val px = player.x + player.width * 0.5f
        val py = player.y + player.height * 0.5f

        val snapshotList = enemies.toList()
        for (e in snapshotList) {
            if (!e.alive) continue
            if (e.hitFlashTimer > 0f) e.hitFlashTimer -= dt
            e.aiTimer += dt
            e.attackCooldown -= dt

            val ex = e.x + e.width * 0.5f
            val ey = e.y + e.height * 0.5f
            val distToPlayer = abs(px - ex)

            if (!e.isBoss) {
                updateStandardEnemy(e, dt, px, py, ex, ey, distToPlayer)
            } else if (bossArenaLocked) {
                updateBossAi(e, dt, px, py, ex, ey)
            }

            // Contact damage with player
            if (player.invulnTimer <= 0f && rectsOverlap(
                    player.x + 2f, player.y + 2f, player.width - 4f, player.height - 4f,
                    e.x + 2f, e.y + 2f, e.width - 4f, e.height - 4f
                )
            ) {
                damagePlayer(1, bounceUp = true)
            }
        }
    }

    private fun updateStandardEnemy(
        e: EnemyRuntime,
        dt: Float,
        px: Float,
        py: Float,
        ex: Float,
        ey: Float,
        distToPlayer: Float
    ) {
        when (e.kind) {
            EnemyKind.SHADOW_MONSTER -> {
                val speed = 42f
                if (abs(e.vx) < 15f) e.vx = if (e.facingRight) speed else -speed
                e.x += e.vx * dt
                if (e.x <= e.patrolMinX) {
                    e.x = e.patrolMinX
                    e.vx = speed
                    e.facingRight = true
                } else if (e.x >= e.patrolMaxX) {
                    e.x = e.patrolMaxX
                    e.vx = -speed
                    e.facingRight = false
                } else {
                    e.facingRight = e.vx > 0f
                }
                e.y = e.homeY + sin((e.aiTimer * 4.5f).toDouble()).toFloat() * 4f

                if (distToPlayer < 165f && e.attackCooldown <= 0f) {
                    e.attackCooldown = 2.6f
                    val dir = if (px > ex) 1f else -1f
                    e.facingRight = dir > 0f
                    projectiles.add(
                        ProjectileRuntime(
                            id = nextEntityId++,
                            x = ex, y = ey,
                            vx = dir * 135f, vy = (py - ey).coerceIn(-45f, 45f),
                            radius = 4f, fromPlayer = false, colorArgb = 0xFFFF3864
                        )
                    )
                }
            }
            EnemyKind.ARMORED_KNIGHT -> {
                val patrollingSpeed = 34f
                if (distToPlayer < 120f && abs(py - ey) < 40f) {
                    e.facingRight = px > ex
                    if (e.attackCooldown <= 0f) {
                        e.stateFlag = 2 // Charge
                        e.vx = (if (e.facingRight) 1f else -1f) * 95f
                        e.attackCooldown = 2.2f
                    } else if (e.stateFlag != 2) {
                        e.stateFlag = 3 // Shield guard while approaching slowly
                        e.vx = (if (e.facingRight) 1f else -1f) * 24f
                    }
                } else {
                    e.stateFlag = 0
                    if (abs(e.vx) < 15f) e.vx = if (e.facingRight) patrollingSpeed else -patrollingSpeed
                }
                e.x += e.vx * dt
                if (e.x <= e.patrolMinX) {
                    e.x = e.patrolMinX
                    e.vx = patrollingSpeed
                    e.facingRight = true
                    e.stateFlag = 0
                } else if (e.x >= e.patrolMaxX) {
                    e.x = e.patrolMaxX
                    e.vx = -patrollingSpeed
                    e.facingRight = false
                    e.stateFlag = 0
                }
            }
            else -> Unit
        }
    }

    private fun updateBossAi(
        e: EnemyRuntime,
        dt: Float,
        px: Float,
        py: Float,
        ex: Float,
        ey: Float
    ) {
        e.facingRight = px > ex
        when (e.kind) {
            EnemyKind.BOSS_DUSK_WARDEN -> {
                // Gliding spectral figure-8 + shadow fan bursts
                val center = (e.patrolMinX + e.patrolMaxX) * 0.5f
                val span = (e.patrolMaxX - e.patrolMinX) * 0.42f
                val targetX = center + sin((e.aiTimer * 1.4f).toDouble()).toFloat() * span
                val targetY = e.homeY - 26f + cos((e.aiTimer * 2.4f).toDouble()).toFloat() * 24f
                e.x += (targetX - e.x) * min(1f, dt * 2.8f)
                e.y += (targetY - e.y) * min(1f, dt * 2.8f)

                if (e.attackCooldown <= 0f) {
                    e.attackCooldown = 1.65f
                    val dx = px - ex
                    val dy = py - ey
                    val len = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtLeast(1f)
                    for (spread in -1..1) {
                        val angle = kotlin.math.atan2(dy.toDouble(), dx.toDouble()) + spread * 0.24
                        projectiles.add(
                            ProjectileRuntime(
                                id = nextEntityId++, x = ex, y = ey,
                                vx = (cos(angle) * 145.0).toFloat(),
                                vy = (sin(angle) * 145.0).toFloat(),
                                radius = 5f, fromPlayer = false, colorArgb = 0xFFFF3888
                            )
                        )
                    }
                    if (len < 120f) e.y += 14f
                }
            }

            EnemyKind.BOSS_THORNPLATE_KNIGHT -> {
                // Heavy armored mini-boss: shield advances + rapid charges + ground shockwaves
                if (e.stateFlag == 2) {
                    e.x += e.vx * dt
                    if (e.x <= e.patrolMinX || e.x >= e.patrolMaxX) {
                        e.x = e.x.coerceIn(e.patrolMinX, e.patrolMaxX)
                        e.stateFlag = 0
                        e.vx = 0f
                        shakeTimer = 0.1f
                        shakeMagnitude = 3f
                        // Shockwave bolts left and right
                        for (dir in listOf(-1f, 1f)) {
                            projectiles.add(
                                ProjectileRuntime(
                                    id = nextEntityId++, x = ex, y = e.y + e.height - 6f,
                                    vx = dir * 165f, vy = 0f,
                                    radius = 5f, fromPlayer = false, colorArgb = 0xFF47E68A
                                )
                            )
                        }
                    }
                } else {
                    val dir = if (px > ex) 1f else -1f
                    e.x = (e.x + dir * 42f * dt).coerceIn(e.patrolMinX, e.patrolMaxX)
                    if (e.attackCooldown <= 0f) {
                        e.attackCooldown = 1.7f
                        e.stateFlag = 2
                        e.vx = dir * 195f
                    }
                }
            }

            EnemyKind.BOSS_PYRE -> {
                // Magma Twin: hops & throws arcing magma fireballs
                val dir = if (px > ex) 1f else -1f
                e.x = (e.x + dir * 48f * dt).coerceIn(e.patrolMinX, e.patrolMaxX)
                e.y = e.homeY - abs(sin((e.aiTimer * 2.2f).toDouble()).toFloat()) * 32f
                if (e.attackCooldown <= 0f) {
                    e.attackCooldown = 1.6f
                    projectiles.add(
                        ProjectileRuntime(
                            id = nextEntityId++, x = ex, y = ey - 4f,
                            vx = dir * 135f, vy = -120f,
                            radius = 5f, fromPlayer = false, colorArgb = 0xFFFF6D24
                        )
                    )
                    projectiles.add(
                        ProjectileRuntime(
                            id = nextEntityId++, x = ex, y = ey - 4f,
                            vx = dir * 95f, vy = -65f,
                            radius = 5f, fromPlayer = false, colorArgb = 0xFFFFD147
                        )
                    )
                }
            }

            EnemyKind.BOSS_ASH -> {
                // Obsidian Twin: dashes & fires twin obsidian shards
                val dir = if (px > ex) 1f else -1f
                if (e.stateFlag == 2) {
                    e.x += e.vx * dt
                    if (e.x <= e.patrolMinX || e.x >= e.patrolMaxX || e.aiTimer % 1.0f > 0.6f) {
                        e.x = e.x.coerceIn(e.patrolMinX, e.patrolMaxX)
                        e.stateFlag = 0
                    }
                } else {
                    e.x = (e.x - dir * 24f * dt).coerceIn(e.patrolMinX, e.patrolMaxX)
                    if (e.attackCooldown <= 0f) {
                        e.attackCooldown = 2.0f
                        e.stateFlag = 2
                        e.vx = dir * 180f
                        projectiles.add(
                            ProjectileRuntime(
                                id = nextEntityId++, x = ex, y = ey,
                                vx = dir * 155f, vy = 0f,
                                radius = 5f, fromPlayer = false, colorArgb = 0xFFC74DFF
                            )
                        )
                    }
                }
            }

            EnemyKind.BOSS_ASTRAL_ARCHON -> {
                // Cosmic Boss: hovers in wide figure-8, launches rotating star spirals
                val center = (e.patrolMinX + e.patrolMaxX) * 0.5f
                val span = (e.patrolMaxX - e.patrolMinX) * 0.42f
                val targetX = center + cos((e.aiTimer * 1.15f).toDouble()).toFloat() * span
                val targetY = e.homeY - 46f + sin((e.aiTimer * 2.1f).toDouble()).toFloat() * 26f
                e.x += (targetX - e.x) * min(1f, dt * 3f)
                e.y += (targetY - e.y) * min(1f, dt * 3f)

                if (e.attackCooldown <= 0f) {
                    e.attackCooldown = 1.45f
                    val baseAngle = e.aiTimer * 1.7f
                    val orbCount = 5
                    for (i in 0 until orbCount) {
                        val ang = baseAngle + (2.0 * PI * i / orbCount)
                        projectiles.add(
                            ProjectileRuntime(
                                id = nextEntityId++, x = ex, y = ey,
                                vx = (cos(ang) * 125.0).toFloat(),
                                vy = (sin(ang) * 125.0).toFloat(),
                                radius = 5f, fromPlayer = false, colorArgb = 0xFF2EF2FF
                            )
                        )
                    }
                }
            }

            EnemyKind.BOSS_MALAKOR -> {
                // Multi-phase Final Boss
                val hpRatio = e.hp.toFloat() / e.maxHp.toFloat()
                val newPhase = when {
                    hpRatio <= 0.30f -> 3
                    hpRatio <= 0.65f -> 2
                    else -> 1
                }
                if (newPhase != e.bossPhase) {
                    e.bossPhase = newPhase
                    bannerText = if (newPhase == 2) {
                        "PHASE II: ECLIPSE AWAKENED!"
                    } else {
                        "FINAL PHASE: SPIRIT OVERDRIVE!"
                    }
                    bannerTimer = 2.6f
                    shakeTimer = 0.25f
                    shakeMagnitude = 5f
                    spawnBurst(ex, ey, 0xFFAE7AFF, 22)
                    audio?.playPowerUp()
                    // Summon 1 shadow wisp on phase transition
                    if (enemies.count { it.alive && !it.isBoss } < 2) {
                        enemies.add(
                            createEnemy(
                                nextEntityId++,
                                EnemySpawn(
                                    x = (e.patrolMinX + e.patrolMaxX) * 0.5f,
                                    y = e.homeY - 36f,
                                    kind = EnemyKind.SHADOW_MONSTER,
                                    patrolMinX = e.patrolMinX + 12f,
                                    patrolMaxX = e.patrolMaxX - 24f
                                )
                            )
                        )
                    }
                }

                when (e.bossPhase) {
                    1 -> {
                        val dir = if (px > ex) 1f else -1f
                        e.x = (e.x + dir * 65f * dt).coerceIn(e.patrolMinX, e.patrolMaxX)
                        e.y = e.homeY
                        if (e.attackCooldown <= 0f) {
                            e.attackCooldown = 1.35f
                            for (vyOff in listOf(-25f, 0f, 25f)) {
                                projectiles.add(
                                    ProjectileRuntime(
                                        id = nextEntityId++, x = ex, y = ey,
                                        vx = dir * 160f, vy = vyOff,
                                        radius = 5f, fromPlayer = false, colorArgb = 0xFFFF3864
                                    )
                                )
                            }
                        }
                    }
                    2 -> {
                        // Winged flight + diagonal eclipse barrage
                        val center = (e.patrolMinX + e.patrolMaxX) * 0.5f
                        val span = (e.patrolMaxX - e.patrolMinX) * 0.42f
                        val targetX = center + sin((e.aiTimer * 1.6f).toDouble()).toFloat() * span
                        val targetY = e.homeY - 48f + cos((e.aiTimer * 2.5f).toDouble()).toFloat() * 20f
                        e.x += (targetX - e.x) * min(1f, dt * 3.5f)
                        e.y += (targetY - e.y) * min(1f, dt * 3.5f)
                        if (e.attackCooldown <= 0f) {
                            e.attackCooldown = 1.15f
                            val dx = px - ex
                            val dy = py - ey
                            for (spread in -1..1) {
                                val ang = kotlin.math.atan2(dy.toDouble(), dx.toDouble()) + spread * 0.28
                                projectiles.add(
                                    ProjectileRuntime(
                                        id = nextEntityId++, x = ex, y = ey,
                                        vx = (cos(ang) * 165.0).toFloat(),
                                        vy = (sin(ang) * 165.0).toFloat(),
                                        radius = 5f, fromPlayer = false, colorArgb = 0xFFC74DFF
                                    )
                                )
                            }
                        }
                    }
                    else -> {
                        // Phase 3 Overdrive: fast aerial sweeps + 6-way star burst
                        val center = (e.patrolMinX + e.patrolMaxX) * 0.5f
                        val span = (e.patrolMaxX - e.patrolMinX) * 0.44f
                        val targetX = center + cos((e.aiTimer * 2.2f).toDouble()).toFloat() * span
                        val targetY = e.homeY - 38f + sin((e.aiTimer * 3.2f).toDouble()).toFloat() * 28f
                        e.x += (targetX - e.x) * min(1f, dt * 4.2f)
                        e.y += (targetY - e.y) * min(1f, dt * 4.2f)
                        if (e.attackCooldown <= 0f) {
                            e.attackCooldown = 1.05f
                            val base = e.aiTimer * 2.4f
                            for (i in 0 until 6) {
                                val ang = base + (2.0 * PI * i / 6.0)
                                projectiles.add(
                                    ProjectileRuntime(
                                        id = nextEntityId++, x = ex, y = ey,
                                        vx = (cos(ang) * 145.0).toFloat(),
                                        vy = (sin(ang) * 145.0).toFloat(),
                                        radius = 5f, fromPlayer = false, colorArgb = 0xFFFFD147
                                    )
                                )
                            }
                        }
                    }
                }
            }
            else -> Unit
        }
    }

    private fun updateProjectiles(dt: Float) {
        val it = projectiles.iterator()
        while (it.hasNext()) {
            val pr = it.next()
            pr.life -= dt
            pr.x += pr.vx * dt
            pr.y += pr.vy * dt
            // Slight gravity for arcing magma orbs
            if (!pr.fromPlayer && pr.colorArgb == 0xFFFF6D24L) {
                // Keep magma arcing cleanly
                pr.life -= dt * 0.1f
            }

            if (pr.life <= 0f || pr.x < -40f || pr.x > stage.worldWidth + 40f || pr.y > stage.worldHeight + 40f) {
                it.remove()
                continue
            }

            if (pr.fromPlayer) {
                var hit = false
                for (e in enemies) {
                    if (!e.alive) continue
                    if (rectsOverlap(
                            pr.x - pr.radius, pr.y - pr.radius, pr.radius * 2f, pr.radius * 2f,
                            e.x, e.y, e.width, e.height
                        )
                    ) {
                        damageEnemy(e, pr.damage, sign(pr.vx))
                        hit = true
                        break
                    }
                }
                if (hit) it.remove()
            } else {
                if (player.invulnTimer <= 0f && rectsOverlap(
                        pr.x - pr.radius, pr.y - pr.radius, pr.radius * 2f, pr.radius * 2f,
                        player.x + 2f, player.y + 2f, player.width - 4f, player.height - 4f
                    )
                ) {
                    damagePlayer(pr.damage, bounceUp = true)
                    it.remove()
                }
            }
        }
    }

    private fun updateParticles(dt: Float) {
        val it = particles.iterator()
        while (it.hasNext()) {
            val pt = it.next()
            pt.life -= dt
            if (pt.life <= 0f) {
                it.remove()
                continue
            }
            pt.x += pt.vx * dt
            pt.y += pt.vy * dt
            if (pt.gravityAffected) {
                pt.vy += 260f * dt
            }
        }
    }

    private fun updateCamera(dt: Float) {
        val viewW = 426f
        val viewH = 240f
        val targetX = if (bossArenaLocked) {
            stage.arenaStartX
        } else {
            (player.x + player.width * 0.5f - viewW * 0.38f).coerceIn(0f, max(0f, stage.worldWidth - viewW))
        }
        val targetY = (player.y + player.height * 0.5f - viewH * 0.58f).coerceIn(0f, max(0f, stage.worldHeight - viewH))
        cameraX += (targetX - cameraX) * min(1f, dt * 8f)
        cameraY += (targetY - cameraY) * min(1f, dt * 6f)
    }

    private fun spawnBurst(x: Float, y: Float, colorArgb: Long, count: Int) {
        for (i in 0 until count) {
            val angle = (i.toFloat() / count) * (2f * PI.toFloat()) + (i % 3) * 0.25f
            val speed = 40f + (i % 4) * 28f
            particles.add(
                ParticleRuntime(
                    x = x, y = y,
                    vx = cos(angle.toDouble()).toFloat() * speed,
                    vy = sin(angle.toDouble()).toFloat() * speed - 35f,
                    size = if (i % 2 == 0) 3f else 2f,
                    colorArgb = colorArgb,
                    life = 0.28f + (i % 3) * 0.08f,
                    maxLife = 0.45f
                )
            )
        }
    }

    fun snapshotHud(): HudSnapshot {
        val activeBosses = enemies.filter { it.isBoss && it.alive }
        val bossTotalHp = activeBosses.sumOf { it.hp.coerceAtLeast(0) }
        val bossTotalMaxHp = enemies.filter { it.isBoss }.sumOf { it.maxHp }.coerceAtLeast(1)
        val topPhase = activeBosses.maxOfOrNull { it.bossPhase } ?: 1
        val dashMax = if (player.hasSwiftBoots) 0.55f else 0.90f
        val dashReady = (1f - (player.dashCooldown / dashMax)).coerceIn(0f, 1f)

        return HudSnapshot(
            stageNumber = stage.number,
            stageName = stage.name,
            hp = player.hp,
            maxHp = player.maxHp,
            score = score,
            shardsCollected = shardsCollected,
            totalShards = totalShards,
            enemiesSlain = enemiesSlain,
            elapsedSeconds = elapsedTime.toInt(),
            hasSpiritWave = player.hasSpiritWave,
            hasDoubleJump = player.hasDoubleJump,
            hasAegisShield = player.hasAegisShield,
            hasSwiftBoots = player.hasSwiftBoots,
            isCheatInvincible = player.cheatInvincible,
            dashReadyRatio = dashReady,
            bossActive = bossArenaLocked && activeBosses.isNotEmpty(),
            bossName = stage.bossTitle,
            bossHp = bossTotalHp,
            bossMaxHp = bossTotalMaxHp,
            bossPhase = topPhase,
            bannerText = bannerText,
            outcome = outcome
        )
    }

    private fun moveToward(current: Float, target: Float, maxDelta: Float): Float {
        return when {
            abs(target - current) <= maxDelta -> target
            target > current -> current + maxDelta
            else -> current - maxDelta
        }
    }

    private fun rectsOverlap(
        ax: Float, ay: Float, aw: Float, ah: Float,
        bx: Float, by: Float, bw: Float, bh: Float
    ): Boolean {
        return ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by
    }
}
