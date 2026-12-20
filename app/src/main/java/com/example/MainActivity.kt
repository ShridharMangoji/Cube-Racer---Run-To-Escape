package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ads.AdsManager
import com.example.core.GameStrings
import com.example.core.Screen
import com.example.ui.screens.GameOverScreen
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.GarageShopScreen
import com.example.ui.screens.LevelCompleteScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonNavyDeep
import com.example.ui.theme.TextPrimary
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()
    private lateinit var adsManager: AdsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        adsManager = AdsManager(applicationContext)
        adsManager.initialize(personalized = viewModel.saveData.value.settings.adsPersonalized)

        setContent {
            MyApplicationTheme {
                CubeRacerApp(
                    viewModel = viewModel,
                    adsManager = adsManager,
                    onAppReadyForOpenAd = {
                        adsManager.showAppOpenIfReady(this)
                    }
                )
            }
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.audioManager.onPause()
        if (viewModel.currentScreen.value == Screen.GAMEPLAY && !viewModel.isPaused.value) {
            viewModel.pauseGame()
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.audioManager.onResume()
    }
}

@Composable
private fun CubeRacerApp(
    viewModel: GameViewModel,
    adsManager: AdsManager,
    onAppReadyForOpenAd: () -> Unit
) {
    val save by viewModel.saveData.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val isPaused by viewModel.isPaused.collectAsStateWithLifecycle()
    val hudState by viewModel.hudState.collectAsStateWithLifecycle()
    val summary by viewModel.lastSummary.collectAsStateWithLifecycle()
    val showDaily by viewModel.showDailyDialog.collectAsStateWithLifecycle()
    val showMissions by viewModel.showMissionsDialog.collectAsStateWithLifecycle()
    val toastMsg by viewModel.toastMessage.collectAsStateWithLifecycle()

    val labels = remember(save.settings.language) { GameStrings.get(save.settings.language) }

    LaunchedEffect(save.settings.adsPersonalized) {
        adsManager.updateConsent(save.settings.adsPersonalized)
    }

    LaunchedEffect(toastMsg) {
        if (toastMsg != null) {
            delay(2200)
            viewModel.clearToast()
        }
    }

    BackHandler(enabled = currentScreen != Screen.MAIN_MENU && currentScreen != Screen.SPLASH) {
        viewModel.navigateBack()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (currentScreen) {
            Screen.SPLASH -> SplashScreen(
                onFinished = {
                    viewModel.onSplashFinished()
                    onAppReadyForOpenAd()
                }
            )

            Screen.MAIN_MENU -> MainMenuScreen(
                save = save,
                labels = labels,
                adsManager = adsManager,
                dailyAvailable = viewModel.isDailyRewardAvailable(),
                showDailyDialog = showDaily,
                showMissionsDialog = showMissions,
                onPlayClick = { viewModel.startEndlessRun() },
                onLevelsClick = { viewModel.navigateTo(Screen.LEVEL_SELECT) },
                onShopClick = { viewModel.navigateTo(Screen.GARAGE) },
                onSettingsClick = { viewModel.navigateTo(Screen.SETTINGS) },
                onDailyClick = { viewModel.openDailyDialog(true) },
                onMissionsClick = { viewModel.openMissionsDialog(true) },
                onDismissDaily = { viewModel.openDailyDialog(false) },
                onClaimDaily = { mult -> viewModel.claimDailyReward(mult) },
                onDismissMissions = { viewModel.openMissionsDialog(false) },
                onClaimMission = { id -> viewModel.claimMissionReward(id) },
                onToast = { viewModel.showToast(it) }
            )

            Screen.LEVEL_SELECT -> LevelSelectScreen(
                save = save,
                labels = labels,
                adsManager = adsManager,
                onBack = { viewModel.navigateTo(Screen.MAIN_MENU) },
                onSelectLevel = { level -> viewModel.startLevelRun(level) },
                onStartChallenge = { idx -> viewModel.startChallengeRun(idx) }
            )

            Screen.GAMEPLAY -> GameplayScreen(
                engine = viewModel.gameEngine,
                save = save,
                hud = hudState,
                labels = labels,
                isPaused = isPaused,
                onPause = { viewModel.pauseGame() },
                onResume = { viewModel.resumeGame() },
                onRestart = { viewModel.restartCurrentRun() },
                onSettings = { viewModel.navigateTo(Screen.SETTINGS) },
                onMainMenu = { viewModel.navigateTo(Screen.MAIN_MENU) },
                onFrameHudSync = { viewModel.syncHudFrame() }
            )

            Screen.GARAGE -> GarageShopScreen(
                save = save,
                labels = labels,
                adsManager = adsManager,
                onClose = { viewModel.navigateTo(Screen.MAIN_MENU) },
                onSelectOrBuySkin = { id -> viewModel.selectOrBuySkin(id) },
                onUpgrade = { type -> viewModel.upgradePowerUp(type) },
                onFreeCoinsEarned = { viewModel.grantAdBonusCoins(150) },
                onToast = { viewModel.showToast(it) }
            )

            Screen.SETTINGS -> SettingsScreen(
                settings = save.settings,
                labels = labels,
                onUpdateSettings = { transform -> viewModel.updateSettings(transform) },
                onResetProgress = { viewModel.resetProgress() },
                onBack = { viewModel.navigateBack() }
            )

            Screen.GAME_OVER -> GameOverScreen(
                summary = summary,
                bestScore = save.bestScore,
                labels = labels,
                adsManager = adsManager,
                onRetry = { viewModel.restartCurrentRun() },
                onHome = { viewModel.navigateTo(Screen.MAIN_MENU) },
                onRevive = { viewModel.reviveWithAd() },
                onDoubleCoins = { viewModel.doubleLastRunCoins() },
                onToast = { viewModel.showToast(it) }
            )

            Screen.LEVEL_COMPLETE -> LevelCompleteScreen(
                summary = summary,
                labels = labels,
                adsManager = adsManager,
                onNextLevel = { viewModel.startNextLevel() },
                onHome = { viewModel.navigateTo(Screen.MAIN_MENU) },
                onDoubleCoins = { viewModel.doubleLastRunCoins() },
                onToast = { viewModel.showToast(it) }
            )
        }

        // Animated arcade feedback toast
        AnimatedVisibility(
            visible = toastMsg != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 86.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(NeonNavyDeep.copy(alpha = 0.94f))
                    .border(1.5.dp, NeonCyan, RoundedCornerShape(16.dp))
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = toastMsg ?: "",
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = TextPrimary
                )
            }
        }
    }
}
