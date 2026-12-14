package com.example

import com.example.game.engine.CheatButton
import com.example.game.engine.CheatCodeDetector
import com.example.game.engine.CollapsePhase
import com.example.game.engine.EnemyKind
import com.example.game.engine.GameEngine
import com.example.game.engine.GameInput
import com.example.game.engine.GameOutcome
import com.example.game.engine.PlatformKind
import com.example.game.levels.StageDefinitions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineTest {

    @Test
    fun allFiveStagesHaveUniqueThemesAndBosses() {
        val stages = StageDefinitions.allStages
        assertEquals(5, stages.size)
        stages.forEachIndexed { idx, stage ->
            assertEquals(idx + 1, stage.number)
            assertTrue("Stage ${stage.number} must have boss spawns", stage.enemies.any {
                it.kind != EnemyKind.SHADOW_MONSTER && it.kind != EnemyKind.ARMORED_KNIGHT
            })
        }
        // Stage 3 must have dual bosses (Pyre & Ash)
        val stage3Bosses = StageDefinitions.getStage(3).enemies.filter {
            it.kind == EnemyKind.BOSS_PYRE || it.kind == EnemyKind.BOSS_ASH
        }
        assertEquals(2, stage3Bosses.size)
    }

    @Test
    fun heroSmoothJumpAndSwordCombatDefeatShadowMonster() {
        val engine = GameEngine(StageDefinitions.getStage(1))
        // Settle player onto starting floor
        repeat(20) {
            engine.update(1f / 60f, GameInput())
        }
        assertTrue(engine.player.grounded)
        val startY = engine.player.y

        // Jump upward
        engine.update(1f / 60f, GameInput(jumpJustPressed = true, jumpHeld = true))
        repeat(8) {
            engine.update(1f / 60f, GameInput(jumpHeld = true))
        }
        assertTrue("Hero should rise smoothly on jump", engine.player.y < startY - 15f)

        // Place hero right next to first shadow monster and slash twice
        val shadow = engine.enemies.first { it.kind == EnemyKind.SHADOW_MONSTER }
        engine.player.x = shadow.x - 16f
        engine.player.y = shadow.y - 4f
        engine.player.facingRight = true

        engine.update(1f / 60f, GameInput(attackJustPressed = true))
        repeat(22) { engine.update(1f / 60f, GameInput()) }
        engine.player.x = shadow.x - 16f
        engine.player.y = shadow.y - 4f
        engine.update(1f / 60f, GameInput(attackJustPressed = true))
        repeat(4) { engine.update(1f / 60f, GameInput()) }

        assertFalse("Shadow monster should be defeated after 2 Spirit Sword slashes", shadow.alive)
        assertTrue(engine.enemiesSlain >= 1)
    }

    @Test
    fun stage3CollapsingFloorsShakeAndFallAfterStepping() {
        val engine = GameEngine(StageDefinitions.getStage(3))
        val collapsing = engine.platforms.first { it.def.kind == PlatformKind.COLLAPSING }
        engine.player.x = collapsing.x + 12f
        engine.player.y = collapsing.y - engine.player.height - 1f
        engine.player.vy = 20f

        // Step on collapsing platform
        repeat(5) { engine.update(1f / 60f, GameInput()) }
        assertEquals(CollapsePhase.SHAKING, collapsing.collapsePhase)

        // Wait ~0.6s for it to collapse
        repeat(40) { engine.update(1f / 60f, GameInput()) }
        assertEquals(CollapsePhase.FALLEN, collapsing.collapsePhase)
    }

    @Test
    fun stage4GravityZonesReduceGravityAndLiftPlayer() {
        val engine = GameEngine(StageDefinitions.getStage(4))
        val gz = engine.stage.gravityZones.first()
        engine.player.x = gz.x + gz.width * 0.5f
        engine.player.y = gz.y + gz.height * 0.5f
        engine.player.vy = 0f

        repeat(15) { engine.update(1f / 60f, GameInput()) }
        assertTrue("Updraft gravity zone should lift player upward", engine.player.vy < 0f)
    }

    @Test
    fun stage5MalakorTransitionsThroughThreePhasesToVictory() {
        val engine = GameEngine(StageDefinitions.getStage(5))
        // Enter boss arena
        engine.player.x = engine.stage.arenaStartX + 30f
        engine.player.y = 180f
        engine.update(1f / 60f, GameInput())
        assertTrue(engine.bossArenaLocked)

        val malakor = engine.enemies.first { it.kind == EnemyKind.BOSS_MALAKOR }
        assertEquals(1, malakor.bossPhase)

        // Trigger Phase 2
        malakor.hp = (malakor.maxHp * 0.5f).toInt()
        engine.update(1f / 60f, GameInput())
        assertEquals(2, malakor.bossPhase)

        // Trigger Phase 3
        malakor.hp = (malakor.maxHp * 0.2f).toInt()
        engine.update(1f / 60f, GameInput())
        assertEquals(3, malakor.bossPhase)

        // Defeat Malakor -> Victory
        malakor.hp = 0
        malakor.alive = false
        engine.update(1f / 60f, GameInput())
        assertEquals(GameOutcome.VICTORY, engine.outcome)
    }

    @Test
    fun konamiCodeDetectsSequenceWithLeadingNoiseAndGrantsFullInvincibility() {
        val detector = CheatCodeDetector()
        // Extra UP and noise before the actual Konami code
        assertFalse(detector.record(CheatButton.LEFT))
        assertFalse(detector.record(CheatButton.UP))
        val seq = listOf(
            CheatButton.UP, CheatButton.UP,
            CheatButton.DOWN, CheatButton.DOWN,
            CheatButton.LEFT, CheatButton.RIGHT,
            CheatButton.LEFT, CheatButton.RIGHT,
            CheatButton.B
        )
        for (btn in seq) {
            assertFalse(detector.record(btn))
        }
        assertTrue("Final A should trigger Konami cheat", detector.record(CheatButton.A))

        val engine = GameEngine(StageDefinitions.getStage(1))
        engine.player.hp = 2
        engine.activateInvincibilityCheat()
        assertTrue(engine.player.cheatInvincible)
        assertEquals(engine.player.maxHp, engine.player.hp)

        // Touch spikes and shadow monster -> hero takes zero damage
        val spike = engine.stage.hazards.first()
        engine.player.x = spike.x + 4f
        engine.player.y = spike.y - engine.player.height + 4f
        engine.update(1f / 60f, GameInput())
        assertEquals(engine.player.maxHp, engine.player.hp)

        val shadow = engine.enemies.first { it.kind == EnemyKind.SHADOW_MONSTER }
        engine.player.x = shadow.x
        engine.player.y = shadow.y
        engine.update(1f / 60f, GameInput())
        assertEquals(engine.player.maxHp, engine.player.hp)
        assertEquals(GameOutcome.PLAYING, engine.outcome)

        // Verify cheat state persists into all 5 stages
        for (stageNum in 1..5) {
            val stageEngine = GameEngine(StageDefinitions.getStage(stageNum), initialCheatInvincible = true)
            assertTrue(stageEngine.player.cheatInvincible)
            assertTrue(stageEngine.snapshotHud().isCheatInvincible)
        }
    }
}
