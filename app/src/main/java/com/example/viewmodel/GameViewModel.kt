package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.core.ALL_ACHIEVEMENTS
import com.example.core.ALL_CUBE_SKINS
import com.example.core.ALL_LEVELS
import com.example.core.ActiveRunSummary
import com.example.core.AudioManager
import com.example.core.DAILY_MISSIONS
import com.example.core.GameHudSnapshot
import com.example.core.GameMode
import com.example.core.GameSettings
import com.example.core.MissionType
import com.example.core.PlayerSaveData
import com.example.core.SaveManager
import com.example.core.Screen
import com.example.core.UpgradeType
import com.example.game.GameEngine
import com.example.game.GameEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.TimeUnit

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val saveManager = SaveManager(application)
    val audioManager = AudioManager(application)

    private val _saveData = MutableStateFlow(saveManager.load())
    val saveData: StateFlow<PlayerSaveData> = _saveData.asStateFlow()

    private val _currentScreen = MutableStateFlow(Screen.SPLASH)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _previousScreenForSettings = MutableStateFlow(Screen.MAIN_MENU)

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _showDailyDialog = MutableStateFlow(false)
    val showDailyDialog: StateFlow<Boolean> = _showDailyDialog.asStateFlow()

    private val _showMissionsDialog = MutableStateFlow(false)
    val showMissionsDialog: StateFlow<Boolean> = _showMissionsDialog.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _hudState = MutableStateFlow(GameHudSnapshot())
    val hudState: StateFlow<GameHudSnapshot> = _hudState.asStateFlow()

    private val _lastSummary = MutableStateFlow(ActiveRunSummary())
    val lastSummary: StateFlow<ActiveRunSummary> = _lastSummary.asStateFlow()

    private val _selectedLevel = MutableStateFlow(1)
    val selectedLevel: StateFlow<Int> = _selectedLevel.asStateFlow()

    val gameEngine = GameEngine { event ->
        when (event) {
            GameEvent.COIN -> audioManager.playCoin()
            GameEvent.JUMP -> audioManager.playJump()
            GameEvent.SLIDE -> audioManager.playSlide()
            GameEvent.LAND -> audioManager.playLand()
            GameEvent.LANE_SWITCH -> audioManager.playLaneSwitch()
            GameEvent.POWER_UP -> audioManager.playPowerUp()
            GameEvent.COLLISION -> audioManager.playCollision()
            GameEvent.NEAR_MISS -> audioManager.playCoin()
            GameEvent.GAME_OVER -> {
                audioManager.playGameOver()
                audioManager.setMusicMode(AudioManager.MusicMode.NONE)
                commitRunResults(completed = false)
            }
            GameEvent.LEVEL_COMPLETE -> {
                audioManager.playVictory()
                audioManager.setMusicMode(AudioManager.MusicMode.NONE)
                commitRunResults(completed = true)
            }
        }
    }

    init {
        audioManager.applySettings(_saveData.value.settings)
        refreshDailyMissionsIfNeeded()
    }

    private fun todayEpochDay(): Long = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())

    private fun updateSave(transform: (PlayerSaveData) -> PlayerSaveData) {
        val next = transform(_saveData.value)
        _saveData.value = next
        saveManager.save(next)
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun onSplashFinished() {
        if (_currentScreen.value == Screen.SPLASH) {
            _currentScreen.value = Screen.MAIN_MENU
            audioManager.setMusicMode(AudioManager.MusicMode.MENU)
        }
    }

    fun navigateTo(screen: Screen) {
        audioManager.playClick()
        if (screen == Screen.SETTINGS) {
            _previousScreenForSettings.value = _currentScreen.value
        }
        _currentScreen.value = screen
        if (screen == Screen.MAIN_MENU || screen == Screen.LEVEL_SELECT || screen == Screen.GARAGE || screen == Screen.SETTINGS) {
            audioManager.setMusicMode(AudioManager.MusicMode.MENU)
        }
    }

    fun navigateBack() {
        audioManager.playClick()
        when (_currentScreen.value) {
            Screen.SETTINGS -> {
                val target = _previousScreenForSettings.value
                _currentScreen.value = if (target == Screen.GAMEPLAY) Screen.GAMEPLAY else Screen.MAIN_MENU
            }
            Screen.LEVEL_SELECT, Screen.GARAGE, Screen.GAME_OVER, Screen.LEVEL_COMPLETE -> {
                _currentScreen.value = Screen.MAIN_MENU
                audioManager.setMusicMode(AudioManager.MusicMode.MENU)
            }
            Screen.GAMEPLAY -> {
                if (!_isPaused.value) pauseGame() else resumeGame()
            }
            else -> Unit
        }
    }

    fun startEndlessRun() {
        audioManager.playClick()
        startGameInternal(GameMode.ENDLESS, 1, 0)
    }

    fun startLevelRun(levelNumber: Int) {
        val clamped = levelNumber.coerceIn(1, ALL_LEVELS.size)
        if (clamped > _saveData.value.highestUnlockedLevel) {
            showToast("Complete Level ${clamped - 1} to unlock!")
            return
        }
        audioManager.playClick()
        _selectedLevel.value = clamped
        startGameInternal(GameMode.LEVEL, clamped, 0)
    }

    fun startChallengeRun(challengeIndex: Int) {
        audioManager.playClick()
        startGameInternal(GameMode.CHALLENGE, 1, challengeIndex)
    }

    private fun startGameInternal(mode: GameMode, levelNumber: Int, challengeIndex: Int) {
        _isPaused.value = false
        gameEngine.startRun(mode, levelNumber, _saveData.value, challengeIndex)
        _hudState.value = gameEngine.snapshot()
        _currentScreen.value = Screen.GAMEPLAY
        audioManager.setMusicMode(
            if (mode == GameMode.CHALLENGE || levelNumber >= 6) AudioManager.MusicMode.INTENSE
            else AudioManager.MusicMode.GAMEPLAY
        )
    }

    fun restartCurrentRun() {
        audioManager.playClick()
        startGameInternal(gameEngine.mode, gameEngine.levelConfig.number, gameEngine.challengeType)
    }

    fun startNextLevel() {
        val next = (_lastSummary.value.levelNumber + 1).coerceAtMost(ALL_LEVELS.size)
        startLevelRun(next)
    }

    fun pauseGame() {
        if (_currentScreen.value != Screen.GAMEPLAY || gameEngine.isFinished) return
        gameEngine.pause()
        _isPaused.value = true
        _hudState.value = gameEngine.snapshot()
        audioManager.playClick()
    }

    fun resumeGame() {
        if (_currentScreen.value != Screen.GAMEPLAY) return
        gameEngine.resume()
        _isPaused.value = false
        _hudState.value = gameEngine.snapshot()
        audioManager.playClick()
    }

    fun syncHudFrame() {
        _hudState.value = gameEngine.snapshot()
    }

    fun reviveWithAd() {
        gameEngine.revive()
        _isPaused.value = false
        _currentScreen.value = Screen.GAMEPLAY
        _hudState.value = gameEngine.snapshot()
        audioManager.setMusicMode(AudioManager.MusicMode.GAMEPLAY)
        showToast("Second chance! Run to escape!")
    }

    fun doubleLastRunCoins() {
        val summary = _lastSummary.value
        if (summary.rewardDoubled) return
        val extraCoins = summary.coinsCollected + summary.bonusCoins
        if (extraCoins <= 0) return
        updateSave { s ->
            s.copy(
                coins = s.coins + extraCoins,
                totalCoinsEarned = s.totalCoinsEarned + extraCoins
            )
        }
        _lastSummary.value = summary.copy(rewardDoubled = true)
        audioManager.playPowerUp()
        showToast("+$extraCoins Bonus Coins Added!")
    }

    private fun commitRunResults(completed: Boolean) {
        val summary = gameEngine.lastRunSummary ?: return
        _lastSummary.value = summary

        val earnedCoins = summary.coinsCollected + summary.bonusCoins
        val earnedGems = summary.bonusGems

        updateSave { s ->
            val newBest = maxOf(s.bestScore, summary.score)
            val newUnlockedLevel = if (completed && summary.mode == GameMode.LEVEL) {
                maxOf(s.highestUnlockedLevel, (summary.levelNumber + 1).coerceAtMost(ALL_LEVELS.size))
            } else {
                s.highestUnlockedLevel
            }
            val newStars = s.levelStars.toMutableMap()
            if (completed && summary.mode == GameMode.LEVEL) {
                val prev = newStars[summary.levelNumber] ?: 0
                newStars[summary.levelNumber] = maxOf(prev, summary.starsEarned)
            }

            // Advance daily mission progress
            val mProg = s.missionProgress.toMutableMap()
            DAILY_MISSIONS.forEach { m ->
                val add = when (m.type) {
                    MissionType.DISTANCE -> summary.distanceMeters
                    MissionType.COINS -> summary.coinsCollected
                    MissionType.POWER_UPS -> gameEngine.powerUpsThisRun
                    MissionType.JUMPS -> gameEngine.jumpsThisRun
                    MissionType.RUNS -> 1
                }
                mProg[m.id] = ((mProg[m.id] ?: 0) + add).coerceAtMost(m.target)
            }

            val updated = s.copy(
                coins = (s.coins + earnedCoins).coerceAtLeast(0),
                gems = (s.gems + earnedGems).coerceAtLeast(0),
                bestScore = newBest,
                highestUnlockedLevel = newUnlockedLevel,
                levelStars = newStars,
                totalDistance = s.totalDistance + summary.distanceMeters,
                totalCoinsEarned = s.totalCoinsEarned + earnedCoins,
                totalRuns = s.totalRuns + 1,
                totalPowerUps = s.totalPowerUps + gameEngine.powerUpsThisRun,
                totalJumps = s.totalJumps + gameEngine.jumpsThisRun,
                missionProgress = mProg
            )
            evaluateAchievements(updated)
        }

        _currentScreen.value = if (completed) Screen.LEVEL_COMPLETE else Screen.GAME_OVER
    }

    private fun evaluateAchievements(data: PlayerSaveData): PlayerSaveData {
        var next = data
        val unlocked = data.unlockedAchievements.toMutableSet()
        ALL_ACHIEVEMENTS.forEach { ach ->
            if (ach.id in unlocked) return@forEach
            val met = when (ach.id) {
                "first_run" -> data.totalRuns >= 1
                "coin_1000" -> data.totalCoinsEarned >= 1000
                "dist_5000" -> data.totalDistance >= 5000
                "skin_3" -> data.unlockedSkinIds.size >= 3
                "level_5" -> data.highestUnlockedLevel >= 6 || (data.levelStars[5] ?: 0) > 0
                "score_10000" -> data.bestScore >= 10000
                else -> false
            }
            if (met) {
                unlocked.add(ach.id)
                next = next.copy(
                    coins = next.coins + ach.coinReward,
                    gems = next.gems + ach.gemReward,
                    unlockedAchievements = unlocked
                )
            }
        }
        return next
    }

    // Garage / Shop Actions
    fun selectOrBuySkin(skinId: String) {
        val skin = ALL_CUBE_SKINS.find { it.id == skinId } ?: return
        val s = _saveData.value
        if (skinId in s.unlockedSkinIds) {
            updateSave { it.copy(selectedSkinId = skinId) }
            audioManager.playClick()
            showToast("${skin.name} equipped!")
            return
        }
        if (skin.gemPrice > 0) {
            if (s.gems < skin.gemPrice) {
                showToast("Need ${skin.gemPrice - s.gems} more Gems!")
                return
            }
            updateSave {
                evaluateAchievements(
                    it.copy(
                        gems = it.gems - skin.gemPrice,
                        unlockedSkinIds = it.unlockedSkinIds + skinId,
                        selectedSkinId = skinId
                    )
                )
            }
            audioManager.playPowerUp()
            showToast("${skin.name} unlocked!")
        } else {
            if (s.coins < skin.coinPrice) {
                showToast("Need ${skin.coinPrice - s.coins} more Coins!")
                return
            }
            updateSave {
                evaluateAchievements(
                    it.copy(
                        coins = it.coins - skin.coinPrice,
                        unlockedSkinIds = it.unlockedSkinIds + skinId,
                        selectedSkinId = skinId
                    )
                )
            }
            audioManager.playPowerUp()
            showToast("${skin.name} unlocked!")
        }
    }

    fun upgradePowerUp(type: UpgradeType) {
        val s = _saveData.value
        val curLevel = s.getUpgradeLevel(type)
        if (curLevel >= type.maxLevel) {
            showToast("${type.title} is MAX level!")
            return
        }
        val cost = s.getUpgradeCost(type)
        if (s.coins < cost) {
            showToast("Need ${cost - s.coins} more Coins!")
            return
        }
        updateSave { cur ->
            val map = cur.upgradeLevels.toMutableMap()
            map[type.id] = curLevel + 1
            cur.copy(
                coins = cur.coins - cost,
                upgradeLevels = map
            )
        }
        audioManager.playPowerUp()
        showToast("${type.title} upgraded to Lv.${curLevel + 1}!")
    }

    fun grantAdBonusCoins(amount: Int = 150) {
        updateSave {
            it.copy(
                coins = it.coins + amount,
                totalCoinsEarned = it.totalCoinsEarned + amount
            )
        }
        audioManager.playPowerUp()
        showToast("+$amount Free Coins earned!")
    }

    // Daily Rewards & Missions
    fun openDailyDialog(show: Boolean) {
        audioManager.playClick()
        _showDailyDialog.value = show
    }

    fun openMissionsDialog(show: Boolean) {
        audioManager.playClick()
        _showMissionsDialog.value = show
    }

    fun isDailyRewardAvailable(): Boolean =
        _saveData.value.lastDailyClaimEpochDay < todayEpochDay()

    fun claimDailyReward(multiplier: Int = 1) {
        val s = _saveData.value
        val today = todayEpochDay()
        if (s.lastDailyClaimEpochDay >= today) {
            showToast("Already claimed today!")
            return
        }
        val day = (s.claimedDailyDay % 7) + 1
        val coinReward = (100 + day * 60) * multiplier
        val gemReward = (if (day == 7) 12 else day) * multiplier
        updateSave {
            it.copy(
                coins = it.coins + coinReward,
                gems = it.gems + gemReward,
                claimedDailyDay = day,
                lastDailyClaimEpochDay = today,
                totalCoinsEarned = it.totalCoinsEarned + coinReward
            )
        }
        audioManager.playVictory()
        _showDailyDialog.value = false
        showToast("Day $day Reward: +$coinReward Coins, +$gemReward Gems!")
    }

    private fun refreshDailyMissionsIfNeeded() {
        val today = todayEpochDay()
        if (_saveData.value.lastMissionEpochDay < today) {
            updateSave {
                it.copy(
                    missionProgress = emptyMap(),
                    missionClaimed = emptySet(),
                    lastMissionEpochDay = today
                )
            }
        }
    }

    fun claimMissionReward(missionId: String) {
        val mission = DAILY_MISSIONS.find { it.id == missionId } ?: return
        val s = _saveData.value
        val prog = s.missionProgress[missionId] ?: 0
        if (missionId in s.missionClaimed || prog < mission.target) return
        updateSave {
            it.copy(
                coins = it.coins + mission.coinReward,
                gems = it.gems + mission.gemReward,
                missionClaimed = it.missionClaimed + missionId,
                totalCoinsEarned = it.totalCoinsEarned + mission.coinReward
            )
        }
        audioManager.playVictory()
        showToast("+${mission.coinReward} Coins, +${mission.gemReward} Gems!")
    }

    // Settings
    fun updateSettings(transform: (GameSettings) -> GameSettings) {
        val updatedSettings = transform(_saveData.value.settings)
        updateSave { it.copy(settings = updatedSettings) }
        audioManager.applySettings(updatedSettings)
        gameEngine.graphicsQuality = updatedSettings.graphicsQuality
    }

    fun resetProgress() {
        val fresh = saveManager.reset()
        _saveData.value = fresh
        _selectedLevel.value = 1
        audioManager.playClick()
        showToast("Progress reset cleanly.")
    }

    override fun onCleared() {
        super.onCleared()
        audioManager.release()
    }
}
