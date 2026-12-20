package com.example.ui.screens

import android.app.Activity
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ads.AdBannerFooter
import com.example.ads.AdsManager
import com.example.core.ALL_CUBE_SKINS
import com.example.core.DAILY_MISSIONS
import com.example.core.LocalizedLabels
import com.example.core.PlayerSaveData
import com.example.ui.components.ArcadeBevelButton
import com.example.ui.components.ArcadeButtonStyle
import com.example.ui.components.CubeMascotPreview
import com.example.ui.components.CubeRacerLogo
import com.example.ui.components.CurrencyPill
import com.example.ui.components.NeonPanelCard
import com.example.ui.components.formatNumber
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.ArcadeGreen
import com.example.ui.theme.ArcadeOrange
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.LaserRed
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonNavyDeep
import com.example.ui.theme.NeonNavyMid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MainMenuScreen(
    save: PlayerSaveData,
    labels: LocalizedLabels,
    adsManager: AdsManager,
    dailyAvailable: Boolean,
    showDailyDialog: Boolean,
    showMissionsDialog: Boolean,
    onPlayClick: () -> Unit,
    onLevelsClick: () -> Unit,
    onShopClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onDailyClick: () -> Unit,
    onMissionsClick: () -> Unit,
    onDismissDaily: () -> Unit,
    onClaimDaily: (Int) -> Unit,
    onDismissMissions: () -> Unit,
    onClaimMission: (String) -> Unit,
    onToast: (String) -> Unit
) {
    val activeSkin = ALL_CUBE_SKINS.find { it.id == save.selectedSkinId } ?: ALL_CUBE_SKINS.first()
    val activity = LocalContext.current as? Activity

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NeonNavyDeep)
            .testTag("main_menu_screen")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_menu_city_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to NeonNavyDeep.copy(alpha = 0.65f),
                        0.42f to Color.Transparent,
                        0.72f to NeonNavyDeep.copy(alpha = 0.40f),
                        1f to NeonNavyDeep.copy(alpha = 0.90f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top HUD Bar: Coins, Gems, Settings Gear
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                CurrencyPill(
                    value = save.coins,
                    isGems = false,
                    onAddClick = onShopClick
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CurrencyPill(
                        value = save.gems,
                        isGems = true,
                        onAddClick = onShopClick
                    )
                    IconButton(
                        onClick = onSettingsClick,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(NeonNavyDeep.copy(alpha = 0.85f))
                            .border(1.5.dp, NeonCyan.copy(alpha = 0.8f), CircleShape)
                            .testTag("menu_settings_icon")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = labels.settings,
                            tint = NeonCyan,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Secondary Quick Row: Best Score + Daily Reward + Missions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
                    .padding(horizontal = 14.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Best score badge
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(NeonNavyDeep.copy(alpha = 0.78f))
                        .border(1.dp, ArcadeGold.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = ArcadeGold, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "${labels.bestScore}: ${formatNumber(save.bestScore)}",
                        fontFamily = ChakraPetchFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = ArcadeGold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickBadgeButton(
                        icon = Icons.Default.CardGiftcard,
                        tint = ArcadeOrange,
                        showDot = dailyAvailable,
                        contentDescription = labels.dailyReward,
                        onClick = onDailyClick,
                        testTag = "daily_reward_button"
                    )
                    val missionReady = DAILY_MISSIONS.any { m ->
                        (save.missionProgress[m.id] ?: 0) >= m.target && m.id !in save.missionClaimed
                    }
                    QuickBadgeButton(
                        icon = Icons.Default.Assignment,
                        tint = NeonCyan,
                        showDot = missionReady,
                        contentDescription = labels.missions,
                        onClick = onMissionsClick,
                        testTag = "missions_button"
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            CubeRacerLogo(compact = true)

            // Live 3D animated Cube Mascot hero in center
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CubeMascotPreview(
                    skin = activeSkin,
                    modifier = Modifier
                        .size(210.dp)
                        .testTag("menu_cube_preview"),
                    celebrating = false
                )
            }

            // Primary PLAY Button + Bottom Row (LEVELS, SHOP, SETTINGS)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ArcadeBevelButton(
                    text = labels.play,
                    icon = Icons.Default.PlayArrow,
                    style = ArcadeButtonStyle.ORANGE,
                    fontSize = 26.sp,
                    height = 64.dp,
                    cornerRadius = 18.dp,
                    onClick = onPlayClick,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "play_button"
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ArcadeBevelButton(
                        text = labels.levels,
                        icon = Icons.Default.EmojiEvents,
                        style = ArcadeButtonStyle.BLUE,
                        fontSize = 13.sp,
                        height = 50.dp,
                        onClick = onLevelsClick,
                        modifier = Modifier.weight(1f),
                        testTag = "levels_button"
                    )
                    ArcadeBevelButton(
                        text = labels.shop,
                        icon = Icons.Default.ShoppingCart,
                        style = ArcadeButtonStyle.ORANGE,
                        fontSize = 13.sp,
                        height = 50.dp,
                        onClick = onShopClick,
                        modifier = Modifier.weight(1f),
                        testTag = "shop_button"
                    )
                    ArcadeBevelButton(
                        text = labels.settings,
                        icon = Icons.Default.Settings,
                        style = ArcadeButtonStyle.BLUE,
                        fontSize = 12.sp,
                        height = 50.dp,
                        onClick = onSettingsClick,
                        modifier = Modifier.weight(1f),
                        testTag = "settings_button"
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            AdBannerFooter(adsManager = adsManager)
        }

        // Daily Reward Modal
        if (showDailyDialog) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f))
                    .clickable(onClick = onDismissDaily),
                contentAlignment = Alignment.Center
            ) {
                NeonPanelCard(
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .widthIn(max = 380.dp)
                        .clickable(enabled = false) {},
                    borderColor = ArcadeOrange
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(labels.dailyReward, style = MaterialTheme.typography.headlineMedium, color = ArcadeGold)
                            IconButton(onClick = onDismissDaily) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = TextPrimary)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        val nextDay = (save.claimedDailyDay % 7) + 1
                        val coins = 100 + nextDay * 60
                        val gems = if (nextDay == 7) 12 else nextDay
                        Text("DAY $nextDay STREAK", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = NeonCyan)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text("+$coins Coins", color = ArcadeGold, style = MaterialTheme.typography.titleLarge)
                            Text("+$gems Gems", color = NeonCyan, style = MaterialTheme.typography.titleLarge)
                        }
                        Spacer(Modifier.height(16.dp))
                        ArcadeBevelButton(
                            text = if (dailyAvailable) "CLAIM REWARD" else "CLAIMED TODAY",
                            style = ArcadeButtonStyle.GREEN,
                            enabled = dailyAvailable,
                            onClick = { onClaimDaily(1) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "claim_daily_btn"
                        )
                        if (dailyAvailable) {
                            Spacer(Modifier.height(8.dp))
                            ArcadeBevelButton(
                                text = "WATCH AD FOR 2X",
                                icon = Icons.Default.OndemandVideo,
                                style = ArcadeButtonStyle.ORANGE,
                                onClick = {
                                    adsManager.showRewardedAd(
                                        activity = activity,
                                        onRewardEarned = { onClaimDaily(2) },
                                        onUnavailable = { onToast("Ad loading — try again in a moment.") }
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "claim_daily_2x_btn"
                            )
                        }
                    }
                }
            }
        }

        // Daily Missions Modal
        if (showMissionsDialog) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f))
                    .clickable(onClick = onDismissMissions),
                contentAlignment = Alignment.Center
            ) {
                NeonPanelCard(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .widthIn(max = 420.dp)
                        .clickable(enabled = false) {},
                    borderColor = NeonCyan,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(labels.missions, style = MaterialTheme.typography.headlineMedium, color = NeonCyan)
                            IconButton(onClick = onDismissMissions) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = TextPrimary)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        LazyColumn(
                            modifier = Modifier.height(310.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(DAILY_MISSIONS) { m ->
                                val prog = (save.missionProgress[m.id] ?: 0).coerceAtMost(m.target)
                                val claimed = m.id in save.missionClaimed
                                val ready = prog >= m.target && !claimed
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(NeonNavyMid.copy(alpha = 0.75f))
                                        .border(1.dp, if (ready) ArcadeGreen else NeonCyan.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                        .padding(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(m.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                            Text("${m.coinReward} coins • ${m.gemReward} gems", style = MaterialTheme.typography.labelSmall, color = ArcadeGold)
                                        }
                                        if (claimed) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = "Claimed", tint = ArcadeGreen)
                                        } else if (ready) {
                                            ArcadeBevelButton(
                                                text = "CLAIM",
                                                style = ArcadeButtonStyle.GREEN,
                                                fontSize = 12.sp,
                                                height = 48.dp,
                                                onClick = { onClaimMission(m.id) }
                                            )
                                        } else {
                                            Text("$prog/${m.target}", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    LinearProgressIndicator(
                                        progress = { prog.toFloat() / m.target.coerceAtLeast(1) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = if (ready || claimed) ArcadeGreen else NeonCyan,
                                        trackColor = NeonNavyDeep
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickBadgeButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    showDot: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(CircleShape)
            .background(NeonNavyDeep.copy(alpha = 0.85f))
            .border(1.5.dp, tint.copy(alpha = 0.85f), CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(22.dp))
        if (showDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(LaserRed)
                    .border(1.dp, Color.White, CircleShape)
            )
        }
    }
}
