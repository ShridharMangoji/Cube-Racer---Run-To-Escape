package com.example.game

import com.example.core.ALL_LEVELS
import com.example.core.ALL_WORLD_THEMES
import com.example.core.ActiveRunSummary
import com.example.core.GameHudSnapshot
import com.example.core.GameMode
import com.example.core.GraphicsQuality
import com.example.core.LevelConfig
import com.example.core.ObstacleType
import com.example.core.PlayerSaveData
import com.example.core.PowerUpType
import com.example.core.WorldTheme
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

data class ActiveObstacle(
    val id: Int,
    var type: ObstacleType,
    var lane: Int,
    var x: Float,
    var z: Float,
    var moveDir: Float = 1f,
    var moveSpeed: Float = 0f,
    var spinAngle: Float = 0f,
    var hit: Boolean = false,
    var nearMissed: Boolean = false
)

data class ActiveCoin(
    val id: Int,
    var x: Float,
    var y: Float,
    var z: Float,
    var collected: Boolean = false
)

data class ActivePowerUp(
    val id: Int,
    var type: PowerUpType,
    var lane: Int,
    var x: Float,
    var y: Float,
    var z: Float,
    var collected: Boolean = false
)

data class SceneryBuilding(
    var side: Int, // -1 left, +1 right
    var z: Float,
    var height: Float,
    var width: Float,
    var seed: Int,
    var hasBillboard: Boolean
)

data class BgVehicle(
    var side: Int,
    var z: Float,
    var speed: Float,
    var isCyan: Boolean
)

data class Particle3D(
    var x: Float,
    var y: Float,
    var z: Float,
    var vx: Float,
    var vy: Float,
    var vz: Float,
    var life: Float,
    var maxLife: Float,
    var size: Float,
    var colorArgb: Long
)

data class FloatingText(
    val text: String,
    var x: Float,
    var y: Float,
    var life: Float,
    val maxLife: Float,
    val colorArgb: Long
)

enum class GameEvent {
    COIN, JUMP, SLIDE, LAND, LANE_SWITCH, POWER_UP, COLLISION, NEAR_MISS, GAME_OVER, LEVEL_COMPLETE
}

class GameEngine(
    private val onEvent: (GameEvent) -> Unit = {}
) {
    private val rng = Random(System.currentTimeMillis())
    private var nextId = 1

    // Run configuration
    var mode: GameMode = GameMode.ENDLESS
        private set
    var levelConfig: LevelConfig = ALL_LEVELS.first()
        private set
    var graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH
    var currentWorld: WorldTheme = ALL_WORLD_THEMES.first()
        private set

    // Timing & state
    var isRunning: Boolean = false
        private set
    var isPaused: Boolean = false
        private set
    var isFinished: Boolean = false
        private set
    var elapsedTime: Float = 0f
        private set
    var hitStopTimer: Float = 0f
        private set
    var invulnTimer: Float = 0f
        private set
    var damageFlash: Float = 0f
        private set
    var screenShake: Float = 0f
        private set

    // Player physics
    var targetLane: Int = 0
        private set
    var playerX: Float = 0f // -1f .. +1f lane units
        private set
    var playerY: Float = 0f // height above ground
        private set
    var velocityY: Float = 0f
        private set
    var isSliding: Boolean = false
        private set
    var slideTimer: Float = 0f
        private set
    var leanAngle: Float = 0f
        private set
    var runPhase: Float = 0f
        private set
    var hurtAnimTimer: Float = 0f
        private set
    var happyAnimTimer: Float = 0f
        private set

    // Speed & progression
    var speed: Float = 22f
        private set
    var baseSpeed: Float = 22f
        private set
    var maxSpeed: Float = 44f
        private set
    var distance: Float = 0f
        private set
    var roadScroll: Float = 0f
        private set

    // Score, currency & lives
    var scoreFloat: Float = 0f
        private set
    var runCoins: Int = 0
        private set
    var lives: Int = 3
        private set
    var maxLives: Int = 3
        private set
    var comboMultiplier: Float = 1f
        private set
    var comboTimer: Float = 0f
        private set
    var jumpsThisRun: Int = 0
        private set
    var powerUpsThisRun: Int = 0
        private set
    var hitsThisRun: Int = 0
        private set
    var revivedOnce: Boolean = false
        private set

    // Challenge tracking
    var challengeTarget: Int = 0
        private set
    var challengeLabel: String = ""
        private set
    var challengeType: Int = 0 // 0=coins, 1=distance, 2=survive without hit
        private set

    // Power-ups & upgrade snapshot
    val activePowerUps = mutableMapOf<PowerUpType, Float>()
    private var saveSnapshot: PlayerSaveData = PlayerSaveData()
    var statusBanner: String? = null
        private set
    private var statusBannerTimer: Float = 0f

    // World entities (reused lists for smooth GC-friendly performance)
    val obstacles = mutableListOf<ActiveObstacle>()
    val coins = mutableListOf<ActiveCoin>()
    val powerUps = mutableListOf<ActivePowerUp>()
    val buildings = mutableListOf<SceneryBuilding>()
    val bgVehicles = mutableListOf<BgVehicle>()
    val particles = mutableListOf<Particle3D>()
    val floatingTexts = mutableListOf<FloatingText>()

    private var nextObstacleZ: Float = 42f
    private var nextPowerUpZ: Float = 68f
    private var bestScoreAtStart: Int = 0

    // Frame callback result
    var lastRunSummary: ActiveRunSummary? = null
        private set

    fun startRun(
        mode: GameMode,
        levelNumber: Int,
        save: PlayerSaveData,
        challengeIndex: Int = 0
    ) {
        this.mode = mode
        this.saveSnapshot = save
        this.graphicsQuality = save.settings.graphicsQuality
        this.bestScoreAtStart = save.bestScore
        this.levelConfig = ALL_LEVELS.getOrElse((levelNumber - 1).coerceIn(0, ALL_LEVELS.lastIndex)) { ALL_LEVELS.first() }
        this.currentWorld = when (mode) {
            GameMode.LEVEL -> ALL_WORLD_THEMES[levelConfig.worldIndex % ALL_WORLD_THEMES.size]
            GameMode.CHALLENGE -> ALL_WORLD_THEMES[(challengeIndex * 2) % ALL_WORLD_THEMES.size]
            GameMode.ENDLESS -> ALL_WORLD_THEMES.first()
        }

        isRunning = true
        isPaused = false
        isFinished = false
        elapsedTime = 0f
        hitStopTimer = 0f
        invulnTimer = 1.1f
        damageFlash = 0f
        screenShake = 0f

        targetLane = 0
        playerX = 0f
        playerY = 0f
        velocityY = 0f
        isSliding = false
        slideTimer = 0f
        leanAngle = 0f
        runPhase = 0f
        hurtAnimTimer = 0f
        happyAnimTimer = 0f

        baseSpeed = when (mode) {
            GameMode.LEVEL -> levelConfig.baseSpeed
            GameMode.CHALLENGE -> 23f
            GameMode.ENDLESS -> 21.5f
        }
        maxSpeed = when (mode) {
            GameMode.LEVEL -> levelConfig.maxSpeed
            GameMode.CHALLENGE -> 39f
            GameMode.ENDLESS -> 46f
        }
        speed = baseSpeed
        distance = 0f
        roadScroll = 0f
        scoreFloat = 0f
        runCoins = 0
        lives = 3
        maxLives = 3
        comboMultiplier = save.getScoreMultiplier()
        comboTimer = 0f
        jumpsThisRun = 0
        powerUpsThisRun = 0
        hitsThisRun = 0
        revivedOnce = false
        lastRunSummary = null
        statusBanner = null
        statusBannerTimer = 0f

        when (mode) {
            GameMode.CHALLENGE -> {
                challengeType = challengeIndex % 3
                when (challengeType) {
                    0 -> {
                        challengeTarget = 80
                        challengeLabel = "Collect 80 coins"
                    }
                    1 -> {
                        challengeTarget = 750
                        challengeLabel = "Escape 750m"
                    }
                    else -> {
                        challengeTarget = 45
                        challengeLabel = "Zero hits: 45s"
                    }
                }
            }
            GameMode.LEVEL -> {
                challengeTarget = levelConfig.targetDistance
                challengeLabel = levelConfig.challengeLabel
            }
            GameMode.ENDLESS -> {
                challengeTarget = 0
                challengeLabel = ""
            }
        }

        activePowerUps.clear()
        obstacles.clear()
        coins.clear()
        powerUps.clear()
        particles.clear()
        floatingTexts.clear()
        buildings.clear()
        bgVehicles.clear()

        // Seed skyline buildings seamlessly
        val count = graphicsQuality.buildingDensity
        for (i in 0 until count) {
            val z = (i.toFloat() / count) * 140f + 4f
            buildings.add(SceneryBuilding(-1, z, 6f + rng.nextFloat() * 14f, 1.4f + rng.nextFloat() * 1.4f, i * 17, i % 4 == 0))
            buildings.add(SceneryBuilding(1, z + 3f, 6f + rng.nextFloat() * 14f, 1.4f + rng.nextFloat() * 1.4f, i * 31, i % 3 == 0))
        }
        // Seed side background hover vehicles
        for (i in 0 until 6) {
            bgVehicles.add(
                BgVehicle(
                    side = if (i % 2 == 0) -1 else 1,
                    z = 12f + i * 22f,
                    speed = 10f + rng.nextFloat() * 18f,
                    isCyan = i % 3 != 0
                )
            )
        }

        nextObstacleZ = 38f
        nextPowerUpZ = 56f
        // Pre-populate opening coins for immediate visual excitement
        spawnCoinLine(lane = 0, startZ = 18f, count = 5, spacing = 3.2f, arc = false)
        while (nextObstacleZ < 125f) {
            spawnPattern()
        }
    }

    fun pause() {
        if (isRunning && !isFinished) {
            isPaused = true
        }
    }

    fun resume() {
        if (isRunning && !isFinished) {
            isPaused = false
        }
    }

    fun revive() {
        if (!isFinished) return
        revivedOnce = true
        isFinished = false
        isRunning = true
        isPaused = false
        lives = 1
        invulnTimer = 2.8f
        hurtAnimTimer = 0f
        damageFlash = 0f
        // Clear nearby obstacles for a fair restart
        obstacles.removeAll { it.z < 30f }
        spawnBanner("REVIVED!", 1.8f)
        onEvent(GameEvent.POWER_UP)
    }

    fun moveLeft() {
        if (!isRunning || isPaused || isFinished) return
        if (targetLane > -1) {
            targetLane--
            onEvent(GameEvent.LANE_SWITCH)
        }
    }

    fun moveRight() {
        if (!isRunning || isPaused || isFinished) return
        if (targetLane < 1) {
            targetLane++
            onEvent(GameEvent.LANE_SWITCH)
        }
    }

    fun setLaneDirect(lane: Int) {
        if (!isRunning || isPaused || isFinished) return
        val clamped = lane.coerceIn(-1, 1)
        if (clamped != targetLane) {
            targetLane = clamped
            onEvent(GameEvent.LANE_SWITCH)
        }
    }

    fun jump() {
        if (!isRunning || isPaused || isFinished) return
        if (playerY <= 0.08f) {
            val boost = if (PowerUpType.SUPER_JUMP in activePowerUps) 1.38f else 1f
            velocityY = 14.2f * boost
            isSliding = false
            slideTimer = 0f
            jumpsThisRun++
            spawnBurst(playerX, 0.1f, 0f, 10, 0xFF00E5FF)
            onEvent(GameEvent.JUMP)
        }
    }

    fun slide() {
        if (!isRunning || isPaused || isFinished) return
        if (playerY > 0.25f) {
            // Fast-drop slam
            velocityY = -28f
        }
        isSliding = true
        slideTimer = 0.68f
        spawnBurst(playerX, 0.05f, 0f, 7, 0xFFFF9000)
        onEvent(GameEvent.SLIDE)
    }

    fun step(rawDt: Float) {
        if (!isRunning || isPaused || isFinished) return
        val dt = rawDt.coerceIn(0f, 0.045f)

        if (hitStopTimer > 0f) {
            hitStopTimer -= dt
            screenShake = max(0f, screenShake - dt * 2.5f)
            return
        }

        elapsedTime += dt
        if (invulnTimer > 0f) invulnTimer = max(0f, invulnTimer - dt)
        if (damageFlash > 0f) damageFlash = max(0f, damageFlash - dt * 2.8f)
        if (screenShake > 0f) screenShake = max(0f, screenShake - dt * 3.2f)
        if (hurtAnimTimer > 0f) hurtAnimTimer = max(0f, hurtAnimTimer - dt)
        if (happyAnimTimer > 0f) happyAnimTimer = max(0f, happyAnimTimer - dt)
        if (statusBannerTimer > 0f) {
            statusBannerTimer -= dt
            if (statusBannerTimer <= 0f) statusBanner = null
        }

        // Update power-up timers
        val expired = mutableListOf<PowerUpType>()
        for ((type, remaining) in activePowerUps) {
            val next = remaining - dt
            if (next <= 0f) expired.add(type) else activePowerUps[type] = next
        }
        expired.forEach { activePowerUps.remove(it) }

        // Speed curve
        val turboMult = if (PowerUpType.SPEED_BOOST in activePowerUps) 1.38f else 1f
        val distFactor = (distance / 1400f).coerceIn(0f, 1f)
        val targetSpd = (baseSpeed + (maxSpeed - baseSpeed) * distFactor) * turboMult
        speed += (targetSpd - speed) * min(1f, dt * 3.5f)

        // Advance world
        val dz = speed * dt
        distance += dz
        roadScroll = (roadScroll + dz) % 1000f

        // Endless world transitions every 400m
        if (mode == GameMode.ENDLESS) {
            val worldIdx = ((distance / 400f).toInt()) % ALL_WORLD_THEMES.size
            val nextWorld = ALL_WORLD_THEMES[worldIdx]
            if (nextWorld.id != currentWorld.id) {
                currentWorld = nextWorld
                spawnBanner(nextWorld.name.uppercase(), 2.2f)
            }
        }

        // Score & combo
        if (comboTimer > 0f) {
            comboTimer -= dt
            if (comboTimer <= 0f) {
                comboMultiplier = saveSnapshot.getScoreMultiplier()
            }
        }
        val speedBonus = if (PowerUpType.SPEED_BOOST in activePowerUps) 1.6f else 1f
        scoreFloat += dz * 2.2f * comboMultiplier * speedBonus

        // Smooth lane movement
        val laneDiff = targetLane.toFloat() - playerX
        playerX += laneDiff * min(1f, dt * 14f)
        leanAngle += ((laneDiff * -18f) - leanAngle) * min(1f, dt * 12f)

        // Vertical jump physics
        val wasAir = playerY > 0.02f
        if (wasAir || velocityY > 0f) {
            velocityY -= 38f * dt
            playerY += velocityY * dt
            if (playerY <= 0f) {
                playerY = 0f
                velocityY = 0f
                if (wasAir) {
                    onEvent(GameEvent.LAND)
                    spawnBurst(playerX, 0.05f, 0f, 6, 0xFF5CEBFF)
                }
            }
        }

        // Slide timer
        if (isSliding) {
            slideTimer -= dt
            if (slideTimer <= 0f) isSliding = false
        }

        // Running stride cycle
        runPhase += dt * (speed * 0.48f)

        // Scroll & recycle buildings
        for (b in buildings) {
            b.z -= dz
            if (b.z < -8f) {
                b.z += 140f
                b.height = 6f + rng.nextFloat() * 14f
                b.width = 1.4f + rng.nextFloat() * 1.4f
                b.hasBillboard = rng.nextFloat() < 0.35f
            }
        }
        for (v in bgVehicles) {
            v.z -= (dz * 0.65f + v.speed * dt * 0.5f)
            if (v.z < -10f) {
                v.z = 128f + rng.nextFloat() * 20f
                v.isCyan = rng.nextBoolean()
            }
        }

        // Advance obstacles & detect collisions
        val invincible = PowerUpType.INVINCIBILITY in activePowerUps
        val hasShield = PowerUpType.SHIELD in activePowerUps
        val obsIter = obstacles.iterator()
        while (obsIter.hasNext()) {
            val obs = obsIter.next()
            obs.z -= dz
            if (obs.type == ObstacleType.MOVING_BARRIER) {
                obs.x += obs.moveDir * obs.moveSpeed * dt
                if (obs.x > 1.05f) {
                    obs.x = 1.05f
                    obs.moveDir = -1f
                } else if (obs.x < -1.05f) {
                    obs.x = -1.05f
                    obs.moveDir = 1f
                }
            } else if (obs.type == ObstacleType.ROTATING_BLADE) {
                obs.spinAngle += dt * 360f
            }

            if (!obs.hit && obs.z in -0.55f..1.15f) {
                val dx = abs(obs.x - playerX)
                if (dx < 0.56f) {
                    val avoidedByJump = obs.type.requiresJump && !obs.type.isFullHeight && playerY > 0.78f
                    val avoidedBySlide = obs.type.requiresSlide && isSliding && playerY < 0.45f
                    if (!avoidedByJump && !avoidedBySlide) {
                        obs.hit = true
                        if (invincible || PowerUpType.SPEED_BOOST in activePowerUps) {
                            spawnBurst(obs.x, 0.5f, obs.z, 18, 0xFFFFD53D)
                            scoreFloat += 150f
                            floatingTexts.add(FloatingText("SMASH +150", obs.x, 1.3f, 0.8f, 0.8f, 0xFFFFD53D))
                            onEvent(GameEvent.POWER_UP)
                        } else if (invulnTimer <= 0f) {
                            if (hasShield) {
                                activePowerUps.remove(PowerUpType.SHIELD)
                                invulnTimer = 1.4f
                                screenShake = 0.7f
                                spawnBurst(playerX, 0.7f, 0f, 22, 0xFF00E5FF)
                                floatingTexts.add(FloatingText("SHIELD!", playerX, 1.4f, 0.9f, 0.9f, 0xFF00E5FF))
                                onEvent(GameEvent.COLLISION)
                            } else {
                                handlePlayerHit()
                                if (isFinished) return
                            }
                        }
                    } else if (!obs.nearMissed && obs.z < 0.1f) {
                        obs.nearMissed = true
                        scoreFloat += 75f
                        comboMultiplier = (comboMultiplier + 0.1f).coerceAtMost(5f)
                        comboTimer = 4.5f
                        floatingTexts.add(FloatingText("+75 DODGE", playerX, 1.35f, 0.75f, 0.75f, 0xFF5CEBFF))
                        onEvent(GameEvent.NEAR_MISS)
                    }
                }
            }

            if (obs.z < -6f) obsIter.remove()
        }

        // Advance coins & magnet pull
        val magnetActive = PowerUpType.MAGNET in activePowerUps
        val coinMult = if (PowerUpType.DOUBLE_COINS in activePowerUps) 2 else 1
        val coinIter = coins.iterator()
        while (coinIter.hasNext()) {
            val c = coinIter.next()
            c.z -= dz
            if (!c.collected && magnetActive && c.z in -1.0f..14.0f) {
                val pull = min(1f, dt * 12f)
                c.x += (playerX - c.x) * pull
                c.y += ((playerY + 0.5f) - c.y) * pull
                c.z += (0f - c.z) * (pull * 0.55f)
            }
            if (!c.collected && abs(c.z) < 1.05f && abs(c.x - playerX) < 0.72f && abs(c.y - (playerY + 0.5f)) < 1.25f) {
                c.collected = true
                runCoins += coinMult
                scoreFloat += 25f * coinMult * comboMultiplier
                happyAnimTimer = 0.25f
                spawnBurst(c.x, c.y, c.z, 7, 0xFFFFD53D)
                if (coinMult > 1) {
                    floatingTexts.add(FloatingText("+2", c.x, c.y + 0.5f, 0.45f, 0.45f, 0xFFFFD53D))
                }
                onEvent(GameEvent.COIN)
            }
            if (c.collected || c.z < -5f) coinIter.remove()
        }

        // Advance power-ups
        val puIter = powerUps.iterator()
        while (puIter.hasNext()) {
            val pu = puIter.next()
            pu.z -= dz
            if (!pu.collected && abs(pu.z) < 1.1f && abs(pu.x - playerX) < 0.78f && abs(pu.y - (playerY + 0.5f)) < 1.4f) {
                pu.collected = true
                val dur = saveSnapshot.getPowerUpDuration(pu.type)
                activePowerUps[pu.type] = dur
                powerUpsThisRun++
                happyAnimTimer = 0.8f
                spawnBurst(pu.x, pu.y, pu.z, 18, 0xFF00E5FF)
                spawnBanner(pu.type.label, 1.5f)
                floatingTexts.add(FloatingText(pu.type.label, pu.x, 1.5f, 1.0f, 1.0f, 0xFF00E5FF))
                onEvent(GameEvent.POWER_UP)
            }
            if (pu.collected || pu.z < -5f) puIter.remove()
        }

        // Update particles
        val pIter = particles.iterator()
        while (pIter.hasNext()) {
            val p = pIter.next()
            p.life -= dt
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.z += p.vz * dt
            p.vy -= 8f * dt
            if (p.life <= 0f) pIter.remove()
        }

        // Update floating text
        val fIter = floatingTexts.iterator()
        while (fIter.hasNext()) {
            val ft = fIter.next()
            ft.life -= dt
            ft.y += dt * 1.4f
            if (ft.life <= 0f) fIter.remove()
        }

        // Spawn upcoming segments
        nextObstacleZ -= dz
        nextPowerUpZ -= dz
        while (nextObstacleZ < 118f) {
            spawnPattern()
        }
        if (nextPowerUpZ < 110f) {
            spawnRandomPowerUp(nextPowerUpZ)
            nextPowerUpZ += 34f + rng.nextFloat() * 20f
        }

        // Check Level / Challenge completion
        if (mode == GameMode.LEVEL && distance >= levelConfig.targetDistance) {
            finishRun(completed = true)
        } else if (mode == GameMode.CHALLENGE) {
            val done = when (challengeType) {
                0 -> runCoins >= challengeTarget
                1 -> distance >= challengeTarget
                else -> elapsedTime >= challengeTarget && hitsThisRun == 0
            }
            if (done) {
                finishRun(completed = true)
            }
        }
    }

    private fun handlePlayerHit() {
        lives--
        hitsThisRun++
        hurtAnimTimer = 0.65f
        damageFlash = 0.9f
        screenShake = 1.0f
        hitStopTimer = 0.08f
        invulnTimer = 1.65f
        comboMultiplier = saveSnapshot.getScoreMultiplier()
        spawnBurst(playerX, 0.6f, 0f, 26, 0xFFFF2E4C)
        onEvent(GameEvent.COLLISION)
        if (mode == GameMode.CHALLENGE && challengeType == 2) {
            lives = 0
        }
        if (lives <= 0) {
            finishRun(completed = false)
        }
    }

    private fun finishRun(completed: Boolean) {
        isFinished = true
        isRunning = false
        isPaused = false
        val finalScore = scoreFloat.toInt()
        val distInt = distance.toInt()
        val isNewBest = finalScore > bestScoreAtStart

        val stars = if (completed) {
            when {
                finalScore >= levelConfig.threeStarScore -> 3
                finalScore >= levelConfig.twoStarScore -> 2
                else -> 1
            }
        } else 0

        val bonusCoins = when {
            completed && mode == GameMode.LEVEL -> levelConfig.coinReward + stars * 40
            completed && mode == GameMode.CHALLENGE -> 220
            else -> 0
        }
        val bonusGems = when {
            completed && mode == GameMode.LEVEL -> levelConfig.gemReward
            completed && mode == GameMode.CHALLENGE -> 6
            else -> 0
        }

        lastRunSummary = ActiveRunSummary(
            mode = mode,
            levelNumber = levelConfig.number,
            score = finalScore,
            distanceMeters = distInt,
            coinsCollected = runCoins,
            bonusCoins = bonusCoins,
            bonusGems = bonusGems,
            starsEarned = stars,
            isNewBest = isNewBest,
            revivedOnce = revivedOnce,
            challengeCompleted = completed && mode == GameMode.CHALLENGE
        )

        onEvent(if (completed) GameEvent.LEVEL_COMPLETE else GameEvent.GAME_OVER)
    }

    private fun spawnPattern() {
        val density = if (mode == GameMode.LEVEL) levelConfig.obstacleDensity else (0.48f + (distance / 2200f)).coerceAtMost(0.95f)
        val z = nextObstacleZ
        val laneOptions = listOf(-1, 0, 1).shuffled(rng)
        val blockCount = if (rng.nextFloat() < density * 0.65f) 2 else 1

        val availablePool = when {
            distance < 120f -> listOf(ObstacleType.EXPLOSIVE_CRATE, ObstacleType.ROADBLOCK, ObstacleType.OVERHEAD_BARRIER)
            distance < 320f -> listOf(
                ObstacleType.EXPLOSIVE_CRATE,
                ObstacleType.ROADBLOCK,
                ObstacleType.OVERHEAD_BARRIER,
                ObstacleType.LASER_GATE,
                ObstacleType.ELECTRIC_BARRIER
            )
            else -> ObstacleType.entries
        }

        for (i in 0 until blockCount) {
            val lane = laneOptions[i]
            val type = availablePool[rng.nextInt(availablePool.size)]
            val obs = ActiveObstacle(
                id = nextId++,
                type = type,
                lane = lane,
                x = lane.toFloat(),
                z = z,
                moveDir = if (rng.nextBoolean()) 1f else -1f,
                moveSpeed = if (type == ObstacleType.MOVING_BARRIER) 0.9f + rng.nextFloat() * 0.7f else 0f
            )
            obstacles.add(obs)
        }

        // Always keep at least one open lane with inviting coins
        val freeLane = laneOptions.last()
        if (rng.nextFloat() < 0.78f) {
            spawnCoinLine(freeLane, z - 5f, count = 4 + rng.nextInt(3), spacing = 2.8f, arc = rng.nextBoolean())
        }

        val gap = (19f - density * 5.2f).coerceAtLeast(11.5f) + rng.nextFloat() * 6f
        nextObstacleZ += gap
    }

    private fun spawnCoinLine(lane: Int, startZ: Float, count: Int, spacing: Float, arc: Boolean) {
        for (i in 0 until count) {
            val t = if (count > 1) i.toFloat() / (count - 1) else 0f
            val y = if (arc) 0.55f + sin(t * Math.PI).toFloat() * 1.35f else 0.55f
            coins.add(ActiveCoin(nextId++, lane.toFloat(), y, startZ + i * spacing))
        }
    }

    private fun spawnRandomPowerUp(z: Float) {
        val types = PowerUpType.entries
        val type = types[rng.nextInt(types.size)]
        val lane = listOf(-1, 0, 1)[rng.nextInt(3)]
        powerUps.add(ActivePowerUp(nextId++, type, lane, lane.toFloat(), 0.9f, z))
    }

    private fun spawnBanner(text: String, duration: Float) {
        statusBanner = text
        statusBannerTimer = duration
    }

    private fun spawnBurst(x: Float, y: Float, z: Float, count: Int, colorArgb: Long) {
        val scaled = (count * graphicsQuality.particleScale).toInt().coerceAtLeast(2)
        repeat(scaled) {
            if (particles.size > 120) return@repeat
            val life = 0.25f + rng.nextFloat() * 0.35f
            particles.add(
                Particle3D(
                    x = x,
                    y = y,
                    z = z,
                    vx = (rng.nextFloat() - 0.5f) * 6.5f,
                    vy = 1.5f + rng.nextFloat() * 5.0f,
                    vz = (rng.nextFloat() - 0.5f) * 4f,
                    life = life,
                    maxLife = life,
                    size = 0.08f + rng.nextFloat() * 0.14f,
                    colorArgb = colorArgb
                )
            )
        }
    }

    fun snapshot(): GameHudSnapshot {
        val challProg = when (mode) {
            GameMode.LEVEL -> (distance / levelConfig.targetDistance.coerceAtLeast(1)).coerceIn(0f, 1f)
            GameMode.CHALLENGE -> when (challengeType) {
                0 -> (runCoins.toFloat() / challengeTarget.coerceAtLeast(1)).coerceIn(0f, 1f)
                1 -> (distance / challengeTarget.coerceAtLeast(1)).coerceIn(0f, 1f)
                else -> (elapsedTime / challengeTarget.coerceAtLeast(1)).coerceIn(0f, 1f)
            }
            GameMode.ENDLESS -> 0f
        }
        return GameHudSnapshot(
            score = scoreFloat.toInt(),
            distanceMeters = distance.toInt(),
            targetDistance = if (mode == GameMode.LEVEL) levelConfig.targetDistance else challengeTarget,
            coins = runCoins,
            lives = lives,
            maxLives = maxLives,
            bestScore = max(bestScoreAtStart, scoreFloat.toInt()),
            speedKmh = (speed * 4.2f).toInt(),
            comboMultiplier = comboMultiplier,
            worldName = currentWorld.name,
            activePowerUps = activePowerUps.toMap(),
            isPaused = isPaused,
            mode = mode,
            levelNumber = levelConfig.number,
            challengeLabel = challengeLabel,
            challengeProgress = challProg,
            statusBanner = statusBanner
        )
    }
}
