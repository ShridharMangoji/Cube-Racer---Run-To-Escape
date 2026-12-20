package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.AdsManager
import com.example.ads.NativeAdvancedAdCard
import com.example.core.ALL_LEVELS
import com.example.core.ALL_WORLD_THEMES
import com.example.core.LocalizedLabels
import com.example.core.PlayerSaveData
import com.example.ui.components.ArcadeBevelButton
import com.example.ui.components.ArcadeButtonStyle
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.ArcadeGreen
import com.example.ui.theme.ArcadeOrange
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonBlueBright
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonNavyDeep
import com.example.ui.theme.NeonNavyMid
import com.example.ui.theme.NeonNavyPanel
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LevelSelectScreen(
    save: PlayerSaveData,
    labels: LocalizedLabels,
    adsManager: AdsManager,
    onBack: () -> Unit,
    onSelectLevel: (Int) -> Unit,
    onStartChallenge: (Int) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) } // 0 = Levels, 1 = Challenges

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A1F52), NeonNavyDeep, Color(0xFF040A1E))
                )
            )
            .testTag("level_select_screen")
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
                        .testTag("level_select_back")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = labels.back, tint = TextPrimary)
                }
                Text(
                    text = labels.levelSelect,
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    letterSpacing = 1.5.sp,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f).padding(end = 48.dp)
                )
            }

            // Mode Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ArcadeBevelButton(
                    text = "LEVELS (1-12)",
                    style = if (tab == 0) ArcadeButtonStyle.BLUE else ArcadeButtonStyle.NAVY,
                    fontSize = 13.sp,
                    height = 48.dp,
                    onClick = { tab = 0 },
                    modifier = Modifier.weight(1f),
                    testTag = "tab_levels"
                )
                ArcadeBevelButton(
                    text = "CHALLENGES",
                    style = if (tab == 1) ArcadeButtonStyle.ORANGE else ArcadeButtonStyle.NAVY,
                    fontSize = 13.sp,
                    height = 48.dp,
                    onClick = { tab = 1 },
                    modifier = Modifier.weight(1f),
                    testTag = "tab_challenges"
                )
            }

            if (tab == 0) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                ) {
                    items(ALL_LEVELS) { level ->
                        val unlocked = level.number <= save.highestUnlockedLevel
                        val isCurrent = level.number == save.highestUnlockedLevel
                        val stars = save.levelStars[level.number] ?: 0
                        val world = ALL_WORLD_THEMES[level.worldIndex]
                        val borderColor = when {
                            isCurrent -> ArcadeGreen
                            unlocked -> NeonCyan.copy(alpha = 0.78f)
                            else -> Color(0xFF2E4063)
                        }
                        val shape = RoundedCornerShape(16.dp)
                        Column(
                            modifier = Modifier
                                .clip(shape)
                                .background(
                                    Brush.verticalGradient(
                                        if (unlocked) listOf(NeonNavyMid, NeonNavyPanel)
                                        else listOf(Color(0xFF0E182E), Color(0xFF080F20))
                                    )
                                )
                                .border(if (isCurrent) 2.5.dp else 1.5.dp, borderColor, shape)
                                .clickable(enabled = unlocked) { onSelectLevel(level.number) }
                                .padding(vertical = 12.dp, horizontal = 6.dp)
                                .testTag("level_card_${level.number}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "${level.number}",
                                fontFamily = ChakraPetchFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 26.sp,
                                color = if (unlocked) TextPrimary else TextMuted
                            )
                            Spacer(Modifier.height(4.dp))
                            if (unlocked) {
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    for (s in 1..3) {
                                        Icon(
                                            imageVector = if (s <= stars) Icons.Default.Star else Icons.Outlined.StarOutline,
                                            contentDescription = null,
                                            tint = if (s <= stars) ArcadeGold else TextMuted,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${level.targetDistance}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = world.laneLine
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = ArcadeGold, modifier = Modifier.size(11.dp))
                                    Spacer(Modifier.width(2.dp))
                                    Text("${level.coinReward}", fontSize = 10.sp, color = TextSecondary)
                                }
                            } else {
                                Icon(Icons.Default.Lock, contentDescription = "Locked", tint = TextMuted, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.height(4.dp))
                                Text("LOCKED", fontSize = 10.sp, color = TextMuted)
                            }
                        }
                    }

                    item(span = { GridItemSpan(3) }) {
                        NativeAdvancedAdCard(
                            adsManager = adsManager,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            } else {
                val challenges = listOf(
                    Triple(0, "Coin Rush", "Collect 80 coins in a single run • Reward: 220 coins & 6 gems"),
                    Triple(1, "Hyper Escape", "Escape 750 meters through Digital Highway • Reward: 220 coins & 6 gems"),
                    Triple(2, "Flawless Run", "Survive 45 seconds without taking a single hit • Reward: 220 coins & 6 gems")
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    challenges.forEach { (idx, title, desc) ->
                        val shape = RoundedCornerShape(16.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(NeonNavyPanel)
                                .border(1.5.dp, ArcadeOrange.copy(alpha = 0.7f), shape)
                                .clickable { onStartChallenge(idx) }
                                .padding(16.dp)
                                .testTag("challenge_card_$idx"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ArcadeOrange.copy(alpha = 0.18f))
                                    .border(1.5.dp, ArcadeOrange, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Bolt, contentDescription = null, tint = ArcadeGold, modifier = Modifier.size(28.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                Text(desc, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    NativeAdvancedAdCard(adsManager = adsManager)
                }
            }
        }
    }
}
