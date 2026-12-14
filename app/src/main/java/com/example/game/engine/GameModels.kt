package com.example.game.engine

enum class StageTheme {
    TWILIGHT_CASTLE,
    ENCHANTED_FOREST,
    VOLCANIC_CAVERN,
    CELESTIAL_OBSERVATORY,
    FINAL_CITADEL
}

enum class PlatformKind {
    SOLID,
    ONE_WAY,
    MOVING,
    COLLAPSING,
    UPDRAFT_PAD
}

enum class HazardKind {
    SPIKES,
    LAVA_POOL,
    VOID_THORNS
}

enum class CollectibleKind {
    SPIRIT_SHARD,
    HEART_ORB,
    POWER_SPIRIT_WAVE,
    POWER_DOUBLE_JUMP,
    POWER_AEGIS_SHIELD,
    POWER_SWIFT_BOOTS
}

enum class EnemyKind {
    SHADOW_MONSTER,
    ARMORED_KNIGHT,
    BOSS_DUSK_WARDEN,
    BOSS_THORNPLATE_KNIGHT,
    BOSS_PYRE,
    BOSS_ASH,
    BOSS_ASTRAL_ARCHON,
    BOSS_MALAKOR
}

enum class CollapsePhase {
    INTACT,
    SHAKING,
    FALLEN
}

enum class GameOutcome {
    PLAYING,
    VICTORY,
    DEFEAT
}

data class PlatformDef(
    val id: Int,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val kind: PlatformKind = PlatformKind.SOLID,
    val moveRangeX: Float = 0f,
    val moveRangeY: Float = 0f,
    val moveSpeed: Float = 1.2f,
    val movePhase: Float = 0f
)

data class PlatformRuntime(
    val def: PlatformDef,
    var x: Float = def.x,
    var y: Float = def.y,
    var dx: Float = 0f,
    var dy: Float = 0f,
    var timer: Float = def.movePhase,
    var collapsePhase: CollapsePhase = CollapsePhase.INTACT,
    var collapseTimer: Float = 0f
)

data class HazardDef(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val kind: HazardKind
)

data class GravityZoneDef(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val gravityScale: Float,
    val upwardForce: Float = 0f
)

data class CollectibleRuntime(
    val id: Int,
    val x: Float,
    val y: Float,
    val kind: CollectibleKind,
    var collected: Boolean = false,
    var bobPhase: Float = (id * 0.7f)
)

data class EnemySpawn(
    val x: Float,
    val y: Float,
    val kind: EnemyKind,
    val patrolMinX: Float,
    val patrolMaxX: Float
)

data class EnemyRuntime(
    val id: Int,
    val kind: EnemyKind,
    var x: Float,
    var y: Float,
    val width: Float,
    val height: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var facingRight: Boolean = false,
    val patrolMinX: Float,
    val patrolMaxX: Float,
    var hp: Int,
    val maxHp: Int,
    var isBoss: Boolean = false,
    var bossPhase: Int = 1,
    var aiTimer: Float = 0f,
    var attackCooldown: Float = 1.4f,
    var stateFlag: Int = 0, // 0=patrol/idle, 1=windup, 2=charge/dash, 3=shield/hover
    var hitFlashTimer: Float = 0f,
    var alive: Boolean = true,
    var homeY: Float = y
)

data class ProjectileRuntime(
    val id: Int,
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val fromPlayer: Boolean,
    val colorArgb: Long,
    val damage: Int = 1,
    var life: Float = 2.5f
)

data class ParticleRuntime(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var size: Float,
    val colorArgb: Long,
    var life: Float,
    val maxLife: Float,
    val gravityAffected: Boolean = true
)

data class PlayerRuntime(
    var x: Float,
    var y: Float,
    val width: Float = 16f,
    val height: Float = 22f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var facingRight: Boolean = true,
    var grounded: Boolean = false,
    var coyoteTimer: Float = 0f,
    var jumpBufferTimer: Float = 0f,
    var extraJumpsRemaining: Int = 0,
    var attackTimer: Float = 0f,
    var attackCooldown: Float = 0f,
    var attackCombo: Int = 0,
    var dashTimer: Float = 0f,
    var dashCooldown: Float = 0f,
    var invulnTimer: Float = 0f,
    var hp: Int = 5,
    var maxHp: Int = 5,
    var hasSpiritWave: Boolean = false,
    var hasDoubleJump: Boolean = false,
    var hasAegisShield: Boolean = false,
    var hasSwiftBoots: Boolean = false,
    var cheatInvincible: Boolean = false,
    var gravityScale: Float = 1f,
    var animTimer: Float = 0f
)

data class StageConfig(
    val number: Int,
    val name: String,
    val subtitle: String,
    val bossTitle: String,
    val mechanicsSummary: String,
    val theme: StageTheme,
    val worldWidth: Float,
    val worldHeight: Float,
    val arenaStartX: Float,
    val spawnX: Float,
    val spawnY: Float,
    val baseGravityScale: Float = 1f,
    val platforms: List<PlatformDef>,
    val hazards: List<HazardDef>,
    val gravityZones: List<GravityZoneDef> = emptyList(),
    val collectibles: List<CollectibleRuntime>,
    val enemies: List<EnemySpawn>
)

data class GameInput(
    val moveLeft: Boolean = false,
    val moveRight: Boolean = false,
    val jumpHeld: Boolean = false,
    val jumpJustPressed: Boolean = false,
    val attackJustPressed: Boolean = false,
    val dashJustPressed: Boolean = false
)

data class HudSnapshot(
    val stageNumber: Int = 1,
    val stageName: String = "",
    val hp: Int = 5,
    val maxHp: Int = 5,
    val score: Int = 0,
    val shardsCollected: Int = 0,
    val totalShards: Int = 0,
    val enemiesSlain: Int = 0,
    val elapsedSeconds: Int = 0,
    val hasSpiritWave: Boolean = false,
    val hasDoubleJump: Boolean = false,
    val hasAegisShield: Boolean = false,
    val hasSwiftBoots: Boolean = false,
    val isCheatInvincible: Boolean = false,
    val dashReadyRatio: Float = 1f,
    val bossActive: Boolean = false,
    val bossName: String = "",
    val bossHp: Int = 0,
    val bossMaxHp: Int = 1,
    val bossPhase: Int = 1,
    val bannerText: String? = null,
    val outcome: GameOutcome = GameOutcome.PLAYING
)
