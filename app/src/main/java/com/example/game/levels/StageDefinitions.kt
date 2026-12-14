package com.example.game.levels

import com.example.game.engine.CollectibleKind
import com.example.game.engine.CollectibleRuntime
import com.example.game.engine.EnemyKind
import com.example.game.engine.EnemySpawn
import com.example.game.engine.GravityZoneDef
import com.example.game.engine.HazardDef
import com.example.game.engine.HazardKind
import com.example.game.engine.PlatformDef
import com.example.game.engine.PlatformKind
import com.example.game.engine.StageConfig
import com.example.game.engine.StageTheme

object StageDefinitions {

    val allStages: List<StageConfig> by lazy {
        listOf(stage1(), stage2(), stage3(), stage4(), stage5())
    }

    fun getStage(stageNumber: Int): StageConfig =
        allStages.firstOrNull { it.number == stageNumber } ?: allStages.first()

    // LEVEL 1: Ruined Castle at Twilight — Floating platforms, Shadow Monsters, Dusk Warden Boss
    private fun stage1(): StageConfig {
        val groundY = 204f
        val platforms = listOf(
            PlatformDef(1, 0f, groundY, 280f, 36f, PlatformKind.SOLID),
            PlatformDef(2, 160f, 160f, 76f, 12f, PlatformKind.ONE_WAY),
            PlatformDef(3, 270f, 130f, 84f, 12f, PlatformKind.ONE_WAY),
            PlatformDef(4, 340f, groundY, 210f, 36f, PlatformKind.SOLID),
            PlatformDef(5, 410f, 152f, 92f, 12f, PlatformKind.ONE_WAY),
            PlatformDef(6, 560f, 122f, 88f, 12f, PlatformKind.ONE_WAY),
            PlatformDef(7, 630f, groundY, 240f, 36f, PlatformKind.SOLID),
            PlatformDef(8, 710f, 158f, 80f, 12f, PlatformKind.ONE_WAY),
            PlatformDef(9, 890f, 174f, 96f, 14f, PlatformKind.SOLID),
            PlatformDef(10, 1020f, 140f, 88f, 12f, PlatformKind.ONE_WAY),
            PlatformDef(11, 1130f, groundY, 260f, 36f, PlatformKind.SOLID),
            PlatformDef(12, 1210f, 154f, 90f, 12f, PlatformKind.ONE_WAY),
            PlatformDef(13, 1420f, 170f, 90f, 14f, PlatformKind.SOLID),
            // Boss Arena (arenaStartX = 1540f, width = 426f)
            PlatformDef(14, 1540f, groundY, 440f, 36f, PlatformKind.SOLID),
            PlatformDef(15, 1600f, 152f, 84f, 12f, PlatformKind.ONE_WAY),
            PlatformDef(16, 1810f, 152f, 84f, 12f, PlatformKind.ONE_WAY)
        )
        val collectibles = listOf(
            CollectibleRuntime(1, 190f, 142f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(2, 305f, 112f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(3, 445f, 134f, CollectibleKind.POWER_SPIRIT_WAVE),
            CollectibleRuntime(4, 595f, 104f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(5, 745f, 140f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(6, 930f, 156f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(7, 1060f, 122f, CollectibleKind.HEART_ORB),
            CollectibleRuntime(8, 1245f, 136f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(9, 1455f, 152f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(10, 1635f, 134f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(11, 1845f, 134f, CollectibleKind.HEART_ORB)
        )
        val enemies = listOf(
            EnemySpawn(380f, groundY - 22f, EnemyKind.SHADOW_MONSTER, 345f, 520f),
            EnemySpawn(670f, groundY - 22f, EnemyKind.SHADOW_MONSTER, 635f, 845f),
            EnemySpawn(1040f, 120f, EnemyKind.SHADOW_MONSTER, 1020f, 1090f),
            EnemySpawn(1220f, groundY - 22f, EnemyKind.SHADOW_MONSTER, 1140f, 1365f),
            EnemySpawn(1820f, groundY - 46f, EnemyKind.BOSS_DUSK_WARDEN, 1565f, 1925f)
        )
        return StageConfig(
            number = 1,
            name = "Ruined Castle",
            subtitle = "Twilight Ramparts",
            bossTitle = "Dusk Warden",
            mechanicsSummary = "Floating Stones & Shadow Wisps",
            theme = StageTheme.TWILIGHT_CASTLE,
            worldWidth = 1980f,
            worldHeight = 240f,
            arenaStartX = 1540f,
            spawnX = 28f,
            spawnY = 172f,
            platforms = platforms,
            hazards = listOf(
                HazardDef(830f, groundY - 8f, 32f, 8f, HazardKind.SPIKES)
            ),
            collectibles = collectibles,
            enemies = enemies
        )
    }

    // LEVEL 2: Enchanted Forest at Midnight — Moving platforms, Spikes, Armored Knights, Mini-Boss
    private fun stage2(): StageConfig {
        val groundY = 204f
        val platforms = listOf(
            PlatformDef(1, 0f, groundY, 260f, 36f, PlatformKind.SOLID),
            PlatformDef(2, 160f, 160f, 76f, 12f, PlatformKind.ONE_WAY),
            // Moving horizontal bridge
            PlatformDef(3, 285f, 172f, 74f, 12f, PlatformKind.MOVING, moveRangeX = 110f, moveSpeed = 1.4f),
            PlatformDef(4, 480f, groundY, 260f, 36f, PlatformKind.SOLID),
            PlatformDef(5, 560f, 152f, 80f, 12f, PlatformKind.ONE_WAY),
            // Moving vertical canopy lift
            PlatformDef(6, 765f, 125f, 70f, 12f, PlatformKind.MOVING, moveRangeY = 68f, moveSpeed = 1.5f),
            PlatformDef(7, 870f, 146f, 140f, 14f, PlatformKind.SOLID),
            PlatformDef(8, 1045f, 174f, 70f, 12f, PlatformKind.MOVING, moveRangeX = 95f, moveSpeed = 1.7f),
            PlatformDef(9, 1225f, groundY, 280f, 36f, PlatformKind.SOLID),
            PlatformDef(10, 1315f, 152f, 88f, 12f, PlatformKind.ONE_WAY),
            PlatformDef(11, 1525f, 164f, 68f, 12f, PlatformKind.MOVING, moveRangeY = -42f, moveSpeed = 1.6f),
            // Mini-boss Arena
            PlatformDef(12, 1630f, groundY, 440f, 36f, PlatformKind.SOLID),
            PlatformDef(13, 1710f, 150f, 82f, 12f, PlatformKind.ONE_WAY),
            PlatformDef(14, 1900f, 150f, 82f, 12f, PlatformKind.ONE_WAY)
        )
        val hazards = listOf(
            HazardDef(515f, groundY - 8f, 34f, 8f, HazardKind.SPIKES),
            HazardDef(690f, groundY - 8f, 36f, 8f, HazardKind.SPIKES),
            HazardDef(930f, 138f, 28f, 8f, HazardKind.SPIKES),
            HazardDef(1270f, groundY - 8f, 32f, 8f, HazardKind.SPIKES),
            HazardDef(1445f, groundY - 8f, 32f, 8f, HazardKind.SPIKES)
        )
        val collectibles = listOf(
            CollectibleRuntime(1, 190f, 142f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(2, 340f, 148f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(3, 595f, 134f, CollectibleKind.POWER_DOUBLE_JUMP),
            CollectibleRuntime(4, 795f, 105f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(5, 900f, 126f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(6, 1095f, 152f, CollectibleKind.HEART_ORB),
            CollectibleRuntime(7, 1350f, 132f, CollectibleKind.POWER_AEGIS_SHIELD),
            CollectibleRuntime(8, 1550f, 118f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(9, 1742f, 132f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(10, 1932f, 132f, CollectibleKind.HEART_ORB)
        )
        val enemies = listOf(
            EnemySpawn(565f, groundY - 22f, EnemyKind.ARMORED_KNIGHT, 555f, 675f),
            EnemySpawn(970f, 124f, EnemyKind.SHADOW_MONSTER, 960f, 1000f),
            EnemySpawn(1335f, groundY - 22f, EnemyKind.ARMORED_KNIGHT, 1310f, 1430f),
            EnemySpawn(1890f, groundY - 30f, EnemyKind.BOSS_THORNPLATE_KNIGHT, 1650f, 2020f)
        )
        return StageConfig(
            number = 2,
            name = "Enchanted Forest",
            subtitle = "Midnight Canopy",
            bossTitle = "Thornplate Sentinel",
            mechanicsSummary = "Moving Platforms, Spikes & Knights",
            theme = StageTheme.ENCHANTED_FOREST,
            worldWidth = 2070f,
            worldHeight = 240f,
            arenaStartX = 1630f,
            spawnX = 28f,
            spawnY = 172f,
            platforms = platforms,
            hazards = hazards,
            collectibles = collectibles,
            enemies = enemies
        )
    }

    // LEVEL 3: Volcanic Cavern — Collapsing floors, Lava hazards, Dual Bosses (Pyre & Ash)
    private fun stage3(): StageConfig {
        val groundY = 204f
        val platforms = listOf(
            PlatformDef(1, 0f, groundY, 220f, 36f, PlatformKind.SOLID),
            PlatformDef(2, 245f, 186f, 64f, 12f, PlatformKind.COLLAPSING),
            PlatformDef(3, 335f, 166f, 64f, 12f, PlatformKind.COLLAPSING),
            PlatformDef(4, 425f, 148f, 64f, 12f, PlatformKind.COLLAPSING),
            PlatformDef(5, 515f, groundY, 230f, 36f, PlatformKind.SOLID),
            PlatformDef(6, 595f, 152f, 84f, 12f, PlatformKind.ONE_WAY),
            PlatformDef(7, 770f, 178f, 68f, 12f, PlatformKind.COLLAPSING),
            PlatformDef(8, 865f, 154f, 70f, 12f, PlatformKind.MOVING, moveRangeX = 65f, moveSpeed = 1.6f),
            PlatformDef(9, 1020f, 170f, 64f, 12f, PlatformKind.COLLAPSING),
            PlatformDef(10, 1110f, groundY, 240f, 36f, PlatformKind.SOLID),
            PlatformDef(11, 1185f, 148f, 92f, 12f, PlatformKind.ONE_WAY),
            PlatformDef(12, 1375f, 182f, 62f, 12f, PlatformKind.COLLAPSING),
            PlatformDef(13, 1465f, 160f, 62f, 12f, PlatformKind.COLLAPSING),
            PlatformDef(14, 1555f, 178f, 70f, 12f, PlatformKind.SOLID),
            // Dual Boss Arena
            PlatformDef(15, 1660f, groundY, 440f, 36f, PlatformKind.SOLID),
            PlatformDef(16, 1720f, 150f, 78f, 12f, PlatformKind.COLLAPSING),
            PlatformDef(17, 1950f, 150f, 78f, 12f, PlatformKind.COLLAPSING),
            PlatformDef(18, 1835f, 126f, 82f, 12f, PlatformKind.ONE_WAY)
        )
        val hazards = listOf(
            HazardDef(220f, 226f, 295f, 14f, HazardKind.LAVA_POOL),
            HazardDef(745f, 226f, 365f, 14f, HazardKind.LAVA_POOL),
            HazardDef(1350f, 226f, 310f, 14f, HazardKind.LAVA_POOL),
            HazardDef(560f, groundY - 8f, 28f, 8f, HazardKind.SPIKES),
            HazardDef(1285f, groundY - 8f, 28f, 8f, HazardKind.SPIKES)
        )
        val collectibles = listOf(
            CollectibleRuntime(1, 270f, 166f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(2, 360f, 146f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(3, 630f, 132f, CollectibleKind.POWER_SPIRIT_WAVE),
            CollectibleRuntime(4, 795f, 156f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(5, 920f, 132f, CollectibleKind.POWER_SWIFT_BOOTS),
            CollectibleRuntime(6, 1220f, 128f, CollectibleKind.HEART_ORB),
            CollectibleRuntime(7, 1400f, 162f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(8, 1490f, 140f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(9, 1585f, 158f, CollectibleKind.POWER_AEGIS_SHIELD),
            CollectibleRuntime(10, 1870f, 106f, CollectibleKind.HEART_ORB)
        )
        val enemies = listOf(
            EnemySpawn(610f, groundY - 22f, EnemyKind.ARMORED_KNIGHT, 595f, 725f),
            EnemySpawn(1140f, groundY - 22f, EnemyKind.SHADOW_MONSTER, 1120f, 1265f),
            EnemySpawn(1205f, 126f, EnemyKind.SHADOW_MONSTER, 1185f, 1265f),
            // Dual Bosses!
            EnemySpawn(1890f, groundY - 26f, EnemyKind.BOSS_PYRE, 1680f, 2050f),
            EnemySpawn(1980f, groundY - 26f, EnemyKind.BOSS_ASH, 1680f, 2050f)
        )
        return StageConfig(
            number = 3,
            name = "Volcanic Cavern",
            subtitle = "Obsidian Caldera",
            bossTitle = "Pyre & Ash",
            mechanicsSummary = "Collapsing Floors & Dual Bosses",
            theme = StageTheme.VOLCANIC_CAVERN,
            worldWidth = 2100f,
            worldHeight = 240f,
            arenaStartX = 1660f,
            spawnX = 28f,
            spawnY = 172f,
            platforms = platforms,
            hazards = hazards,
            collectibles = collectibles,
            enemies = enemies
        )
    }

    // LEVEL 4: Celestial Observatory — Low-gravity sky + Starlight Updraft Zones + Cosmic Boss
    private fun stage4(): StageConfig {
        val groundY = 204f
        val platforms = listOf(
            PlatformDef(1, 0f, groundY, 230f, 36f, PlatformKind.SOLID),
            PlatformDef(2, 265f, 186f, 64f, 12f, PlatformKind.UPDRAFT_PAD),
            PlatformDef(3, 365f, 108f, 110f, 14f, PlatformKind.SOLID),
            PlatformDef(4, 515f, 138f, 76f, 12f, PlatformKind.MOVING, moveRangeY = -56f, moveSpeed = 1.4f),
            PlatformDef(5, 635f, 98f, 115f, 14f, PlatformKind.SOLID),
            PlatformDef(6, 785f, 168f, 84f, 12f, PlatformKind.ONE_WAY),
            PlatformDef(7, 905f, 192f, 68f, 12f, PlatformKind.UPDRAFT_PAD),
            PlatformDef(8, 1015f, 116f, 145f, 14f, PlatformKind.SOLID),
            PlatformDef(9, 1200f, 144f, 80f, 12f, PlatformKind.MOVING, moveRangeX = 95f, moveSpeed = 1.5f),
            PlatformDef(10, 1410f, 174f, 130f, 14f, PlatformKind.SOLID),
            PlatformDef(11, 1565f, 136f, 72f, 12f, PlatformKind.ONE_WAY),
            // Cosmic Boss Arena
            PlatformDef(12, 1670f, groundY, 440f, 36f, PlatformKind.SOLID),
            PlatformDef(13, 1725f, 150f, 76f, 12f, PlatformKind.ONE_WAY),
            PlatformDef(14, 1855f, 188f, 66f, 12f, PlatformKind.UPDRAFT_PAD),
            PlatformDef(15, 1965f, 150f, 76f, 12f, PlatformKind.ONE_WAY)
        )
        val gravityZones = listOf(
            // Starlight updraft columns that defy gravity!
            GravityZoneDef(255f, 30f, 90f, 175f, gravityScale = 0.42f, upwardForce = -460f),
            GravityZoneDef(895f, 30f, 95f, 175f, gravityScale = 0.42f, upwardForce = -460f),
            GravityZoneDef(1845f, 40f, 86f, 155f, gravityScale = 0.48f, upwardForce = -475f)
        )
        val collectibles = listOf(
            CollectibleRuntime(1, 290f, 112f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(2, 415f, 88f, CollectibleKind.POWER_DOUBLE_JUMP),
            CollectibleRuntime(3, 545f, 82f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(4, 685f, 78f, CollectibleKind.POWER_SPIRIT_WAVE),
            CollectibleRuntime(5, 815f, 148f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(6, 935f, 98f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(7, 1085f, 96f, CollectibleKind.HEART_ORB),
            CollectibleRuntime(8, 1255f, 122f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(9, 1465f, 154f, CollectibleKind.POWER_AEGIS_SHIELD),
            CollectibleRuntime(10, 1755f, 130f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(11, 1995f, 130f, CollectibleKind.HEART_ORB)
        )
        val enemies = listOf(
            EnemySpawn(400f, 88f, EnemyKind.SHADOW_MONSTER, 370f, 460f),
            EnemySpawn(670f, 76f, EnemyKind.ARMORED_KNIGHT, 640f, 730f),
            EnemySpawn(1055f, 94f, EnemyKind.ARMORED_KNIGHT, 1020f, 1140f),
            EnemySpawn(1450f, 152f, EnemyKind.SHADOW_MONSTER, 1415f, 1520f),
            EnemySpawn(1920f, groundY - 40f, EnemyKind.BOSS_ASTRAL_ARCHON, 1690f, 2060f)
        )
        return StageConfig(
            number = 4,
            name = "Celestial Spire",
            subtitle = "Observatory in the Clouds",
            bossTitle = "Astral Archon",
            mechanicsSummary = "Low Gravity & Starlight Updrafts",
            theme = StageTheme.CELESTIAL_OBSERVATORY,
            worldWidth = 2110f,
            worldHeight = 240f,
            arenaStartX = 1670f,
            spawnX = 28f,
            spawnY = 172f,
            baseGravityScale = 0.62f,
            platforms = platforms,
            hazards = listOf(
                HazardDef(1055f, 108f, 28f, 8f, HazardKind.VOID_THORNS),
                HazardDef(1495f, 166f, 28f, 8f, HazardKind.VOID_THORNS)
            ),
            gravityZones = gravityZones,
            collectibles = collectibles,
            enemies = enemies
        )
    }

    // LEVEL 5: The Final Citadel — All mechanics combined + Multi-Phase Final Boss (Malakor)
    private fun stage5(): StageConfig {
        val groundY = 204f
        val platforms = listOf(
            PlatformDef(1, 0f, groundY, 210f, 36f, PlatformKind.SOLID),
            PlatformDef(2, 235f, 180f, 64f, 12f, PlatformKind.COLLAPSING),
            PlatformDef(3, 330f, 160f, 72f, 12f, PlatformKind.MOVING, moveRangeX = 80f, moveSpeed = 1.7f),
            PlatformDef(4, 495f, groundY, 220f, 36f, PlatformKind.SOLID),
            PlatformDef(5, 580f, 150f, 80f, 12f, PlatformKind.ONE_WAY),
            PlatformDef(6, 745f, 188f, 64f, 12f, PlatformKind.UPDRAFT_PAD),
            PlatformDef(7, 855f, 114f, 130f, 14f, PlatformKind.SOLID),
            PlatformDef(8, 1015f, 136f, 62f, 12f, PlatformKind.COLLAPSING),
            PlatformDef(9, 1105f, 158f, 62f, 12f, PlatformKind.COLLAPSING),
            PlatformDef(10, 1195f, groundY, 260f, 36f, PlatformKind.SOLID),
            PlatformDef(11, 1275f, 148f, 92f, 12f, PlatformKind.ONE_WAY),
            PlatformDef(12, 1485f, 172f, 72f, 12f, PlatformKind.MOVING, moveRangeY = -48f, moveSpeed = 1.8f),
            PlatformDef(13, 1590f, 142f, 84f, 14f, PlatformKind.SOLID),
            // Final Citadel Throne Arena
            PlatformDef(14, 1710f, groundY, 440f, 36f, PlatformKind.SOLID),
            PlatformDef(15, 1765f, 152f, 72f, 12f, PlatformKind.COLLAPSING),
            PlatformDef(16, 1895f, 188f, 66f, 12f, PlatformKind.UPDRAFT_PAD),
            PlatformDef(17, 2020f, 152f, 72f, 12f, PlatformKind.COLLAPSING),
            PlatformDef(18, 1888f, 114f, 84f, 12f, PlatformKind.ONE_WAY)
        )
        val hazards = listOf(
            HazardDef(210f, 226f, 285f, 14f, HazardKind.LAVA_POOL),
            HazardDef(550f, groundY - 8f, 32f, 8f, HazardKind.SPIKES),
            HazardDef(905f, 106f, 28f, 8f, HazardKind.VOID_THORNS),
            HazardDef(1250f, groundY - 8f, 30f, 8f, HazardKind.SPIKES),
            HazardDef(1405f, groundY - 8f, 30f, 8f, HazardKind.SPIKES)
        )
        val gravityZones = listOf(
            GravityZoneDef(735f, 30f, 90f, 170f, gravityScale = 0.45f, upwardForce = -485f),
            GravityZoneDef(1885f, 35f, 86f, 160f, gravityScale = 0.55f, upwardForce = -520f)
        )
        val collectibles = listOf(
            CollectibleRuntime(1, 260f, 160f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(2, 375f, 138f, CollectibleKind.POWER_DOUBLE_JUMP),
            CollectibleRuntime(3, 610f, 130f, CollectibleKind.POWER_SPIRIT_WAVE),
            CollectibleRuntime(4, 770f, 102f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(5, 935f, 94f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(6, 1040f, 116f, CollectibleKind.HEART_ORB),
            CollectibleRuntime(7, 1310f, 128f, CollectibleKind.POWER_SWIFT_BOOTS),
            CollectibleRuntime(8, 1620f, 122f, CollectibleKind.POWER_AEGIS_SHIELD),
            CollectibleRuntime(9, 1795f, 132f, CollectibleKind.SPIRIT_SHARD),
            CollectibleRuntime(10, 1922f, 94f, CollectibleKind.HEART_ORB),
            CollectibleRuntime(11, 2050f, 132f, CollectibleKind.SPIRIT_SHARD)
        )
        val enemies = listOf(
            EnemySpawn(605f, groundY - 22f, EnemyKind.ARMORED_KNIGHT, 590f, 695f),
            EnemySpawn(870f, 92f, EnemyKind.SHADOW_MONSTER, 860f, 965f),
            EnemySpawn(1295f, groundY - 22f, EnemyKind.ARMORED_KNIGHT, 1285f, 1390f),
            EnemySpawn(1605f, 120f, EnemyKind.SHADOW_MONSTER, 1592f, 1656f),
            // Multi-Phase Final Boss!
            EnemySpawn(1980f, groundY - 34f, EnemyKind.BOSS_MALAKOR, 1730f, 2100f)
        )
        return StageConfig(
            number = 5,
            name = "Final Citadel",
            subtitle = "Sanctum of Eclipse",
            bossTitle = "Malakor, Lord of Eclipse",
            mechanicsSummary = "All Hazards & Multi-Phase Final Boss",
            theme = StageTheme.FINAL_CITADEL,
            worldWidth = 2150f,
            worldHeight = 240f,
            arenaStartX = 1710f,
            spawnX = 28f,
            spawnY = 172f,
            platforms = platforms,
            hazards = hazards,
            gravityZones = gravityZones,
            collectibles = collectibles,
            enemies = enemies
        )
    }
}
