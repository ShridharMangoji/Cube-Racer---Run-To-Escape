package com.example.core

import androidx.compose.ui.graphics.Color

enum class Screen {
    SPLASH,
    MAIN_MENU,
    LEVEL_SELECT,
    GAMEPLAY,
    GARAGE,
    SETTINGS,
    GAME_OVER,
    LEVEL_COMPLETE
}

enum class GameMode {
    ENDLESS,
    LEVEL,
    CHALLENGE
}

enum class GraphicsQuality(val label: String, val particleScale: Float, val buildingDensity: Int) {
    LOW("Low", 0.45f, 8),
    MEDIUM("Medium", 0.75f, 12),
    HIGH("High", 1.0f, 16)
}

enum class LanguageOption(val code: String, val displayName: String) {
    EN("en", "English"),
    ES("es", "Español"),
    FR("fr", "Français"),
    DE("de", "Deutsch"),
    PT("pt", "Português"),
    HI("hi", "हिन्दी"),
    JA("ja", "日本語")
}

enum class ObstacleType(val requiresJump: Boolean, val requiresSlide: Boolean, val isFullHeight: Boolean) {
    ROADBLOCK(requiresJump = true, requiresSlide = false, isFullHeight = false),
    EXPLOSIVE_CRATE(requiresJump = true, requiresSlide = false, isFullHeight = false),
    OVERHEAD_BARRIER(requiresJump = false, requiresSlide = true, isFullHeight = false),
    LASER_GATE(requiresJump = false, requiresSlide = true, isFullHeight = false),
    MOVING_BARRIER(requiresJump = true, requiresSlide = false, isFullHeight = true),
    ROTATING_BLADE(requiresJump = true, requiresSlide = false, isFullHeight = false),
    ENERGY_WALL(requiresJump = false, requiresSlide = false, isFullHeight = true),
    ELECTRIC_BARRIER(requiresJump = true, requiresSlide = false, isFullHeight = false),
    ROAD_GAP(requiresJump = true, requiresSlide = false, isFullHeight = false)
}

enum class PowerUpType(val label: String, val baseDurationSec: Float, val color: Color) {
    MAGNET("MAGNET", 8f, Color(0xFFFF4D6D)),
    SHIELD("SHIELD", 10f, Color(0xFF00E5FF)),
    SPEED_BOOST("TURBO", 6f, Color(0xFFFFB703)),
    DOUBLE_COINS("2X COINS", 10f, Color(0xFFFFD53D)),
    SUPER_JUMP("SUPER JUMP", 9f, Color(0xFF5AFF4A)),
    INVINCIBILITY("STAR POWER", 7f, Color(0xFFC77DFF))
}

enum class UpgradeType(
    val id: String,
    val title: String,
    val subtitle: String,
    val maxLevel: Int,
    val baseCost: Int,
    val stepCost: Int,
    val bonusPerLevel: Float
) {
    MAGNET("magnet", "Coin Magnet", "+1.5s duration", 5, 250, 200, 1.5f),
    SHIELD("shield", "Energy Shield", "+1.5s duration", 5, 300, 250, 1.5f),
    SPEED_BOOST("speed", "Speed Boost", "+1.0s duration", 5, 250, 200, 1.0f),
    DOUBLE_COINS("double_coins", "Double Coins", "+2.0s duration", 5, 350, 250, 2.0f),
    SUPER_JUMP("super_jump", "Super Jump", "+1.5s duration", 5, 250, 200, 1.5f),
    STARTING_BONUS("start_bonus", "Start Bonus", "+15% score mult", 5, 400, 300, 0.15f)
}

data class CubeSkin(
    val id: String,
    val name: String,
    val tagline: String,
    val bodyColor: Color,
    val topColor: Color,
    val sideColor: Color,
    val glowColor: Color,
    val eyeColor: Color,
    val coinPrice: Int,
    val gemPrice: Int = 0,
    val isRainbow: Boolean = false
)

val ALL_CUBE_SKINS = listOf(
    CubeSkin("neon_blue", "Neon Blue", "Classic Cyber Runner", Color(0xFF147BFF), Color(0xFF4FB8FF), Color(0xFF0A43A6), Color(0xFF00E5FF), Color(0xFF7AFBFF), 0),
    CubeSkin("fire_red", "Fire Red", "Inferno Striker", Color(0xFFE62B3A), Color(0xFFFF6B57), Color(0xFF8C0D20), Color(0xFFFF5924), Color(0xFFFFE566), 1000),
    CubeSkin("golden", "Golden Cube", "Royal Coin Hunter", Color(0xFFF5A700), Color(0xFFFFE15A), Color(0xFFAD6200), Color(0xFFFFD53D), Color(0xFFFFFFFF), 1000),
    CubeSkin("purple_galaxy", "Purple Galaxy", "Cosmic Sprinter", Color(0xFF7A28EB), Color(0xFFBD78FF), Color(0xFF3E108C), Color(0xFFD55BFF), Color(0xFF87F5FF), 1500),
    CubeSkin("toxic_green", "Toxic Green", "Bio Hazard Rush", Color(0xFF1FBE2C), Color(0xFF7AFF47), Color(0xFF0E6919), Color(0xFF5AFF2E), Color(0xFFE8FF52), 1500),
    CubeSkin("ice_crystal", "Ice Crystal", "Zero Degree Glide", Color(0xFF3AB8F5), Color(0xFFB5F4FF), Color(0xFF1A6FA8), Color(0xFF9DF6FF), Color(0xFFFFFFFF), 2200),
    CubeSkin("rainbow", "Rainbow Cube", "Prism Overdrive", Color(0xFFFF4D94), Color(0xFF52E5FF), Color(0xFF8E44FF), Color(0xFFFFE600), Color(0xFFFFFFFF), 3200, isRainbow = true),
    CubeSkin("shadow", "Shadow Cube", "Midnight Phantom", Color(0xFF1C2338), Color(0xFF3F4E78), Color(0xFF0B0F1C), Color(0xFF00D1FF), Color(0xFFFF2E55), 0, gemPrice = 45),
    CubeSkin("legendary_cyber", "Cyber Legend", "Apex Prototype", Color(0xFF08D9D6), Color(0xFFFF2E63), Color(0xFF252A34), Color(0xFFFFB703), Color(0xFFFFFF99), 0, gemPrice = 80, isRainbow = true)
)

data class WorldTheme(
    val id: String,
    val name: String,
    val skyTop: Color,
    val skyHorizon: Color,
    val roadBase: Color,
    val roadStripe: Color,
    val laneLine: Color,
    val edgeGlow: Color,
    val buildingColor: Color,
    val buildingWindowA: Color,
    val buildingWindowB: Color
)

val ALL_WORLD_THEMES = listOf(
    WorldTheme("cyber_city", "Neon Cyber City", Color(0xFF050E2C), Color(0xFF18367A), Color(0xFF0E1A36), Color(0xFF19305C), Color(0xFF29B8FF), Color(0xFFFF8800), Color(0xFF0A173B), Color(0xFF00E5FF), Color(0xFFFF9500)),
    WorldTheme("digital_highway", "Digital Highway", Color(0xFF051833), Color(0xFF0E5378), Color(0xFF0B2138), Color(0xFF133657), Color(0xFF00FFC8), Color(0xFF00D4FF), Color(0xFF081F36), Color(0xFF00FFC8), Color(0xFF42A5FF)),
    WorldTheme("cyber_tunnel", "Underground Tunnel", Color(0xFF0B071C), Color(0xFF331466), Color(0xFF130F26), Color(0xFF221A40), Color(0xFFBF40FF), Color(0xFF00E5FF), Color(0xFF181130), Color(0xFFCC66FF), Color(0xFF00E5FF)),
    WorldTheme("robot_factory", "Robot Factory", Color(0xFF171310), Color(0xFF5C3A16), Color(0xFF1C1C20), Color(0xFF2C2C33), Color(0xFFFFB703), Color(0xFFFF5E00), Color(0xFF221E1A), Color(0xFFFFA500), Color(0xFF33D1FF)),
    WorldTheme("space_station", "Space Station", Color(0xFF030512), Color(0xFF16224F), Color(0xFF12182E), Color(0xFF222D52), Color(0xFF8EC5FF), Color(0xFF4FFFD9), Color(0xFF0F152B), Color(0xFF70B8FF), Color(0xFFFFFFFF)),
    WorldTheme("lava_world", "Lava Energy World", Color(0xFF1A0505), Color(0xFF6E1A0C), Color(0xFF241111), Color(0xFF3B1A14), Color(0xFFFF6D00), Color(0xFFFF2200), Color(0xFF240B09), Color(0xFFFF9100), Color(0xFFFF2E4C)),
    WorldTheme("frozen_neon", "Frozen Neon World", Color(0xFF041A2E), Color(0xFF237DA6), Color(0xFF0F2D45), Color(0xFF1D4A6E), Color(0xFFB3F8FF), Color(0xFF00E5FF), Color(0xFF113552), Color(0xFFC4FAFF), Color(0xFF42A8FF)),
    WorldTheme("cyber_dimension", "Cyber Dimension", Color(0xFF120324), Color(0xFF6B0F5C), Color(0xFF1B0930), Color(0xFF321354), Color(0xFFFF47B2), Color(0xFF00F0FF), Color(0xFF1E0B38), Color(0xFF00F0FF), Color(0xFFFF47B2))
)

data class LevelConfig(
    val number: Int,
    val title: String,
    val worldIndex: Int,
    val targetDistance: Int,
    val baseSpeed: Float,
    val maxSpeed: Float,
    val obstacleDensity: Float,
    val coinReward: Int,
    val gemReward: Int,
    val twoStarScore: Int,
    val threeStarScore: Int,
    val challengeLabel: String
)

val ALL_LEVELS = (1..12).map { num ->
    val wIdx = (num - 1) % ALL_WORLD_THEMES.size
    val dist = 350 + (num - 1) * 140
    val baseSpd = 21f + (num - 1) * 1.45f
    val maxSpd = baseSpd + 11f
    val density = (0.45f + (num - 1) * 0.045f).coerceAtMost(0.95f)
    LevelConfig(
        number = num,
        title = ALL_WORLD_THEMES[wIdx].name,
        worldIndex = wIdx,
        targetDistance = dist,
        baseSpeed = baseSpd,
        maxSpeed = maxSpd,
        obstacleDensity = density,
        coinReward = 120 + num * 45,
        gemReward = if (num % 2 == 0) 5 + num else 3,
        twoStarScore = dist * 7 + num * 300,
        threeStarScore = dist * 11 + num * 600,
        challengeLabel = "Reach ${dist}m"
    )
}

data class DailyMission(
    val id: String,
    val title: String,
    val target: Int,
    val coinReward: Int,
    val gemReward: Int,
    val type: MissionType
)

enum class MissionType {
    DISTANCE,
    COINS,
    POWER_UPS,
    JUMPS,
    RUNS
}

val DAILY_MISSIONS = listOf(
    DailyMission("m_dist", "Run 1,000 meters", 1000, 250, 5, MissionType.DISTANCE),
    DailyMission("m_coins", "Collect 120 coins", 120, 200, 4, MissionType.COINS),
    DailyMission("m_power", "Grab 4 power-ups", 4, 180, 3, MissionType.POWER_UPS),
    DailyMission("m_jumps", "Perform 25 jumps", 25, 150, 2, MissionType.JUMPS),
    DailyMission("m_runs", "Complete 3 runs", 3, 220, 5, MissionType.RUNS)
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val coinReward: Int,
    val gemReward: Int
)

val ALL_ACHIEVEMENTS = listOf(
    Achievement("first_run", "First Escape", "Complete your first run", 150, 5),
    Achievement("coin_1000", "Coin Collector", "Accumulate 1,000 total coins", 300, 8),
    Achievement("dist_5000", "Neon Marathon", "Run 5,000 total meters", 400, 10),
    Achievement("skin_3", "Cube Squad", "Unlock 3 different cubes", 350, 10),
    Achievement("level_5", "Cyber Survivor", "Complete Level 5", 500, 15),
    Achievement("score_10000", "High Roller", "Score 10,000 in a single run", 500, 15)
)

data class GameSettings(
    val musicVolume: Float = 0.65f,
    val sfxVolume: Float = 0.85f,
    val vibrationEnabled: Boolean = true,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    val controlSensitivity: Float = 0.65f,
    val language: LanguageOption = LanguageOption.EN,
    val adsPersonalized: Boolean = true
)

data class PlayerSaveData(
    val schemaVersion: Int = 1,
    val coins: Int = 1250,
    val gems: Int = 25,
    val selectedSkinId: String = "neon_blue",
    val unlockedSkinIds: Set<String> = setOf("neon_blue"),
    val upgradeLevels: Map<String, Int> = emptyMap(),
    val highestUnlockedLevel: Int = 1,
    val levelStars: Map<Int, Int> = emptyMap(),
    val bestScore: Int = 0,
    val totalDistance: Long = 0L,
    val totalCoinsEarned: Long = 0L,
    val totalRuns: Int = 0,
    val totalPowerUps: Int = 0,
    val totalJumps: Int = 0,
    val claimedDailyDay: Int = 0,
    val lastDailyClaimEpochDay: Long = -1L,
    val missionProgress: Map<String, Int> = emptyMap(),
    val missionClaimed: Set<String> = emptySet(),
    val lastMissionEpochDay: Long = -1L,
    val unlockedAchievements: Set<String> = emptySet(),
    val settings: GameSettings = GameSettings()
) {
    fun getUpgradeLevel(type: UpgradeType): Int =
        (upgradeLevels[type.id] ?: 0).coerceIn(0, type.maxLevel)

    fun getUpgradeCost(type: UpgradeType): Int {
        val lvl = getUpgradeLevel(type)
        return type.baseCost + lvl * type.stepCost
    }

    fun getPowerUpDuration(type: PowerUpType): Float {
        val upgrade = when (type) {
            PowerUpType.MAGNET -> UpgradeType.MAGNET
            PowerUpType.SHIELD -> UpgradeType.SHIELD
            PowerUpType.SPEED_BOOST -> UpgradeType.SPEED_BOOST
            PowerUpType.DOUBLE_COINS -> UpgradeType.DOUBLE_COINS
            PowerUpType.SUPER_JUMP -> UpgradeType.SUPER_JUMP
            PowerUpType.INVINCIBILITY -> UpgradeType.SHIELD
        }
        return type.baseDurationSec + getUpgradeLevel(upgrade) * upgrade.bonusPerLevel
    }

    fun getScoreMultiplier(): Float =
        1f + getUpgradeLevel(UpgradeType.STARTING_BONUS) * UpgradeType.STARTING_BONUS.bonusPerLevel
}

data class ActiveRunSummary(
    val mode: GameMode = GameMode.ENDLESS,
    val levelNumber: Int = 1,
    val score: Int = 0,
    val distanceMeters: Int = 0,
    val coinsCollected: Int = 0,
    val bonusCoins: Int = 0,
    val bonusGems: Int = 0,
    val starsEarned: Int = 0,
    val isNewBest: Boolean = false,
    val revivedOnce: Boolean = false,
    val rewardDoubled: Boolean = false,
    val challengeCompleted: Boolean = false
)

data class GameHudSnapshot(
    val score: Int = 0,
    val distanceMeters: Int = 0,
    val targetDistance: Int = 0,
    val coins: Int = 0,
    val lives: Int = 3,
    val maxLives: Int = 3,
    val bestScore: Int = 0,
    val speedKmh: Int = 0,
    val comboMultiplier: Float = 1f,
    val worldName: String = "Neon Cyber City",
    val activePowerUps: Map<PowerUpType, Float> = emptyMap(),
    val isPaused: Boolean = false,
    val mode: GameMode = GameMode.ENDLESS,
    val levelNumber: Int = 1,
    val challengeLabel: String = "",
    val challengeProgress: Float = 0f,
    val statusBanner: String? = null
)
