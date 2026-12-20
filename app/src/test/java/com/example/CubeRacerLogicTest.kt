package com.example

import com.example.core.GameMode
import com.example.core.PlayerSaveData
import com.example.core.PowerUpType
import com.example.core.SaveManager
import com.example.core.UpgradeType
import com.example.game.GameEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CubeRacerLogicTest {

    @Test
    fun laneSwitchingStaysWithinThreeLanes() {
        val engine = GameEngine()
        engine.startRun(GameMode.ENDLESS, 1, PlayerSaveData())
        assertEquals(0, engine.targetLane)

        engine.moveLeft()
        assertEquals(-1, engine.targetLane)
        engine.moveLeft()
        assertEquals(-1, engine.targetLane)

        engine.moveRight()
        engine.moveRight()
        assertEquals(1, engine.targetLane)
        engine.moveRight()
        assertEquals(1, engine.targetLane)
    }

    @Test
    fun jumpAndSlideUpdatePlayerPhysics() {
        val engine = GameEngine()
        engine.startRun(GameMode.ENDLESS, 1, PlayerSaveData())

        engine.jump()
        repeat(6) { engine.step(0.016f) }
        assertTrue(engine.playerY > 0.2f)
        assertEquals(1, engine.jumpsThisRun)

        engine.slide()
        assertTrue(engine.isSliding)
    }

    @Test
    fun saveSerializationRoundTripsAndClampsNegativeValues() {
        val original = PlayerSaveData(
            coins = 2400,
            gems = 55,
            selectedSkinId = "fire_red",
            unlockedSkinIds = setOf("neon_blue", "fire_red"),
            upgradeLevels = mapOf(UpgradeType.MAGNET.id to 3),
            highestUnlockedLevel = 4,
            levelStars = mapOf(1 to 3, 2 to 2, 3 to 3),
            bestScore = 12345
        )
        val json = SaveManager.serialize(original)
        val restored = SaveManager.deserialize(json)

        assertEquals(2400, restored.coins)
        assertEquals(55, restored.gems)
        assertEquals("fire_red", restored.selectedSkinId)
        assertTrue("fire_red" in restored.unlockedSkinIds)
        assertEquals(3, restored.getUpgradeLevel(UpgradeType.MAGNET))
        assertEquals(4, restored.highestUnlockedLevel)
        assertEquals(3, restored.levelStars[1])
        assertEquals(12345, restored.bestScore)

        // Ensure negative corrupted coins clamp safely to 0
        json.put("coins", -999)
        val clamped = SaveManager.deserialize(json)
        assertEquals(0, clamped.coins)
    }

    @Test
    fun upgradesExtendPowerUpDurationAndScoreMultiplier() {
        val base = PlayerSaveData()
        val upgraded = PlayerSaveData(
            upgradeLevels = mapOf(
                UpgradeType.MAGNET.id to 4,
                UpgradeType.STARTING_BONUS.id to 2
            )
        )
        assertTrue(
            upgraded.getPowerUpDuration(PowerUpType.MAGNET) >
                base.getPowerUpDuration(PowerUpType.MAGNET)
        )
        assertTrue(upgraded.getScoreMultiplier() > base.getScoreMultiplier())
    }

    @Test
    fun pauseHaltsSimulationAdvancement() {
        val engine = GameEngine()
        engine.startRun(GameMode.ENDLESS, 1, PlayerSaveData())
        engine.step(0.03f)
        val distBefore = engine.distance
        engine.pause()
        assertTrue(engine.isPaused)
        engine.step(0.03f)
        assertEquals(distBefore, engine.distance, 0.0001f)
        engine.resume()
        assertFalse(engine.isPaused)
        engine.step(0.03f)
        assertTrue(engine.distance > distBefore)
    }
}
