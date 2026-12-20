package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.GameSettings
import com.example.core.GraphicsQuality
import com.example.core.LanguageOption
import com.example.core.LocalizedLabels
import com.example.ui.components.ArcadeBevelButton
import com.example.ui.components.ArcadeButtonStyle
import com.example.ui.theme.ArcadeGreen
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.LaserRed
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonBlueBright
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonNavyDeep
import com.example.ui.theme.NeonNavyMid
import com.example.ui.theme.NeonNavyPanel
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    settings: GameSettings,
    labels: LocalizedLabels,
    onUpdateSettings: ((GameSettings) -> GameSettings) -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit
) {
    var showResetConfirm by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A2054), NeonNavyDeep, Color(0xFF030819))
                )
            )
            .testTag("settings_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(NeonBlue)
                        .border(1.5.dp, NeonCyan, RoundedCornerShape(12.dp))
                        .testTag("settings_back_icon")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = labels.back, tint = TextPrimary)
                }
                Text(
                    text = labels.settings,
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 26.sp,
                    letterSpacing = 1.5.sp,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).padding(end = 48.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SettingSliderRow(
                    icon = Icons.Default.MusicNote,
                    label = labels.music,
                    value = settings.musicVolume,
                    onValueChange = { v -> onUpdateSettings { it.copy(musicVolume = v) } },
                    testTag = "music_slider"
                )
                SettingSliderRow(
                    icon = Icons.AutoMirrored.Filled.VolumeUp,
                    label = labels.sound,
                    value = settings.sfxVolume,
                    onValueChange = { v -> onUpdateSettings { it.copy(sfxVolume = v) } },
                    testTag = "sound_slider"
                )
                SettingSliderRow(
                    icon = Icons.Default.Speed,
                    label = labels.sensitivity,
                    value = settings.controlSensitivity,
                    onValueChange = { v -> onUpdateSettings { it.copy(controlSensitivity = v.coerceAtLeast(0.2f)) } },
                    testTag = "sensitivity_slider"
                )

                // Vibration Switch
                SettingRowShell(icon = Icons.Default.Vibration, label = labels.vibration) {
                    Switch(
                        checked = settings.vibrationEnabled,
                        onCheckedChange = { checked -> onUpdateSettings { it.copy(vibrationEnabled = checked) } },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = ArcadeGreen,
                            uncheckedThumbColor = Color.LightGray,
                            uncheckedTrackColor = NeonNavyDeep
                        ),
                        modifier = Modifier.testTag("vibration_switch")
                    )
                }

                // Graphics Quality Selector
                SettingRowShell(icon = Icons.Default.Tune, label = labels.quality) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GraphicsQuality.entries.forEach { q ->
                            val selected = settings.graphicsQuality == q
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) NeonBlueBright else NeonNavyDeep)
                                    .border(1.dp, if (selected) NeonCyan else TextSecondary.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                    .clickable { onUpdateSettings { it.copy(graphicsQuality = q) } }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = q.label,
                                    fontFamily = ChakraPetchFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }

                // Language Picker
                SettingRowShell(icon = Icons.Default.Language, label = labels.language) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val langs = LanguageOption.entries
                        val curIdx = langs.indexOf(settings.language).coerceAtLeast(0)
                        IconButton(
                            onClick = {
                                val next = langs[(curIdx - 1 + langs.size) % langs.size]
                                onUpdateSettings { it.copy(language = next) }
                            }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous language", tint = NeonCyan)
                        }
                        Text(
                            text = settings.language.displayName,
                            fontFamily = ChakraPetchFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = TextPrimary,
                            modifier = Modifier.width(86.dp),
                            textAlign = TextAlign.Center
                        )
                        IconButton(
                            onClick = {
                                val next = langs[(curIdx + 1) % langs.size]
                                onUpdateSettings { it.copy(language = next) }
                            }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next language", tint = NeonCyan)
                        }
                    }
                }

                // Privacy / Ad Personalization
                SettingRowShell(icon = Icons.Default.PrivacyTip, label = labels.privacyOptions) {
                    Switch(
                        checked = settings.adsPersonalized,
                        onCheckedChange = { checked -> onUpdateSettings { it.copy(adsPersonalized = checked) } },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = NeonBlueBright,
                            uncheckedTrackColor = NeonNavyDeep
                        ),
                        modifier = Modifier.testTag("ads_privacy_switch")
                    )
                }

                Spacer(Modifier.height(4.dp))
                ArcadeBevelButton(
                    text = labels.resetProgress,
                    icon = Icons.Default.DeleteForever,
                    style = ArcadeButtonStyle.NAVY,
                    height = 48.dp,
                    fontSize = 13.sp,
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "reset_progress_btn"
                )
            }

            // Bottom glowing BACK button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 360.dp)
                    .padding(horizontal = 24.dp, vertical = 14.dp)
            ) {
                ArcadeBevelButton(
                    text = labels.back,
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    style = ArcadeButtonStyle.BLUE,
                    fontSize = 18.sp,
                    height = 54.dp,
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "settings_back_btn"
                )
            }
        }

        if (showResetConfirm) {
            AlertDialog(
                onDismissRequest = { showResetConfirm = false },
                containerColor = NeonNavyPanel,
                title = { Text("Reset All Progress?", color = LaserRed, fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold) },
                text = { Text("This clears coins, gems, unlocked cubes, upgrades, level stars, and high scores. Settings stay intact.", color = TextSecondary) },
                confirmButton = {
                    TextButton(onClick = {
                        showResetConfirm = false
                        onResetProgress()
                    }) {
                        Text("RESET", color = LaserRed, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showResetConfirm = false }) {
                        Text("CANCEL", color = NeonCyan)
                    }
                }
            )
        }
    }
}

@Composable
private fun SettingRowShell(
    icon: ImageVector,
    label: String,
    control: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(NeonNavyPanel.copy(alpha = 0.9f))
            .border(1.2.dp, NeonCyan.copy(alpha = 0.4f), shape)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                text = label,
                fontFamily = ChakraPetchFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = TextPrimary
            )
        }
        control()
    }
}

@Composable
private fun SettingSliderRow(
    icon: ImageVector,
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(NeonNavyPanel.copy(alpha = 0.9f))
            .border(1.2.dp, NeonCyan.copy(alpha = 0.4f), shape)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            fontFamily = ChakraPetchFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = TextPrimary,
            modifier = Modifier.width(86.dp)
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = NeonCyan,
                inactiveTrackColor = NeonNavyMid
            ),
            modifier = Modifier.weight(1f).testTag(testTag)
        )
        Text(
            text = "${(value * 100).toInt()}%",
            fontFamily = ChakraPetchFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = TextSecondary,
            modifier = Modifier.width(38.dp),
            textAlign = TextAlign.End
        )
    }
}
