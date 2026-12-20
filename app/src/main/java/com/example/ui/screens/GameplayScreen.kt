package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.ALL_CUBE_SKINS
import com.example.core.GameHudSnapshot
import com.example.core.GameMode
import com.example.core.LocalizedLabels
import com.example.core.PlayerSaveData
import com.example.game.GameEngine
import com.example.game.GameRenderer.renderFrame
import com.example.ui.components.formatNumber
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.ArcadeGreen
import com.example.ui.theme.ArcadeOrange
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.LaserRed
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonNavyDeep
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.abs

@Composable
fun GameplayScreen(
    engine: GameEngine,
    save: PlayerSaveData,
    hud: GameHudSnapshot,
    labels: LocalizedLabels,
    isPaused: Boolean,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onSettings: () -> Unit,
    onMainMenu: () -> Unit,
    onFrameHudSync: () -> Unit
) {
    val activeSkin = remember(save.selectedSkinId) {
        ALL_CUBE_SKINS.find { it.id == save.selectedSkinId } ?: ALL_CUBE_SKINS.first()
    }

    var frameTick by remember { mutableLongStateOf(0L) }
    val swipeThreshold = remember(save.settings.controlSensitivity) {
        (95f - save.settings.controlSensitivity * 55f).coerceIn(32f, 92f)
    }

    // 60 FPS hardware-synchronized game loop
    LaunchedEffect(isPaused, engine.isRunning) {
        var lastNanos = 0L
        var hudAccum = 0f
        while (engine.isRunning && !isPaused) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.045f)
                    engine.step(dt)
                    hudAccum += dt
                    if (hudAccum >= 0.06f) {
                        hudAccum = 0f
                        onFrameHudSync()
                    }
                }
                lastNanos = now
                frameTick = now
            }
        }
    }

    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    var gestureFired by remember { mutableLongStateOf(0L) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NeonNavyDeep)
            .pointerInput(swipeThreshold, isPaused) {
                if (isPaused) return@pointerInput
                detectDragGestures(
                    onDragStart = {
                        dragX = 0f
                        dragY = 0f
                        gestureFired = 0L
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        if (gestureFired != 0L) return@detectDragGestures
                        dragX += dragAmount.x
                        dragY += dragAmount.y
                        if (abs(dragX) > swipeThreshold || abs(dragY) > swipeThreshold) {
                            gestureFired = 1L
                            if (abs(dragX) > abs(dragY)) {
                                if (dragX > 0f) engine.moveRight() else engine.moveLeft()
                            } else {
                                if (dragY < 0f) engine.jump() else engine.slide()
                            }
                        }
                    }
                )
            }
            .testTag("gameplay_screen")
    ) {
        // Live 3D perspective-projected neon runner canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Read frameTick so Canvas invalidates strictly each vsync frame
            if (frameTick >= 0L) {
                renderFrame(engine = engine, skin = activeSkin)
            }
        }

        // Top HUD Overlay
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Left: Lives + Run Coins + Active World
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(NeonNavyDeep.copy(alpha = 0.65f))
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (i in 1..hud.maxLives) {
                            Icon(
                                imageVector = if (i <= hud.lives) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Life",
                                tint = if (i <= hud.lives) LaserRed else Color.Gray,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(NeonNavyDeep.copy(alpha = 0.68f))
                            .border(1.dp, ArcadeGold.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = ArcadeGold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${hud.coins}",
                            fontFamily = ChakraPetchFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = ArcadeGold
                        )
                    }
                }

                // Right: Score / Distance / Pause Button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(NeonNavyDeep.copy(alpha = 0.65f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${labels.score}: ${formatNumber(hud.score)}",
                            fontFamily = ChakraPetchFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = if (hud.mode == GameMode.LEVEL) {
                                "${hud.distanceMeters} / ${hud.targetDistance} m"
                            } else {
                                "${labels.distance}: ${hud.distanceMeters} m"
                            },
                            fontFamily = ChakraPetchFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = NeonCyan
                        )
                    }
                    IconButton(
                        onClick = onPause,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(NeonNavyDeep.copy(alpha = 0.80f))
                            .border(2.dp, NeonCyan, CircleShape)
                            .testTag("pause_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Pause,
                            contentDescription = "Pause game",
                            tint = TextPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Level or Challenge Progress Bar
            if (hud.mode != GameMode.ENDLESS && hud.challengeLabel.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .align(Alignment.CenterHorizontally)
                ) {
                    LinearProgressIndicator(
                        progress = { hud.challengeProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = ArcadeGreen,
                        trackColor = NeonNavyDeep.copy(alpha = 0.7f)
                    )
                    Text(
                        text = hud.challengeLabel,
                        fontSize = 10.sp,
                        color = TextSecondary,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }

            // Active Power-Up Timers
            if (hud.activePowerUps.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.align(Alignment.Start)
                ) {
                    hud.activePowerUps.forEach { (type, rem) ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(type.color.copy(alpha = 0.25f))
                                .border(1.5.dp, type.color, RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "${type.label} ${"%.1f".format(rem)}s",
                                fontFamily = ChakraPetchFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Dynamic World / Power-up Banner
        hud.statusBanner?.let { banner ->
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 132.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(NeonNavyDeep.copy(alpha = 0.85f))
                    .border(1.5.dp, ArcadeOrange, RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = banner,
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    letterSpacing = 1.4.sp,
                    color = ArcadeGold
                )
            }
        }

        // Minimal Bottom Speed & Swipe Hint (fades out once player has run > 30m)
        if (hud.distanceMeters < 35) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 26.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(NeonNavyDeep.copy(alpha = 0.72f))
                    .border(1.dp, NeonCyan.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "SWIPE  ← → LANES   ↑ JUMP   ↓ SLIDE",
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 0.9.sp,
                    color = NeonCyan
                )
            }
        } else {
            // Subtle speed & combo telemetry pill
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 14.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(NeonNavyDeep.copy(alpha = 0.52f))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("${hud.speedKmh} KM/H", fontFamily = ChakraPetchFamily, fontSize = 11.sp, color = NeonCyan)
                if (hud.comboMultiplier > 1.05f) {
                    Text("${"%.1f".format(hud.comboMultiplier)}X", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = ArcadeGold)
                }
            }
        }

        // Screen 5: Pause Overlay
        if (isPaused) {
            PauseOverlay(
                labels = labels,
                onResume = onResume,
                onRestart = onRestart,
                onSettings = onSettings,
                onMainMenu = onMainMenu
            )
        }
    }
}
