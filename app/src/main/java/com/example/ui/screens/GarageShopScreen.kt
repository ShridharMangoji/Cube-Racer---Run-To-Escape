package com.example.ui.screens

import android.app.Activity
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.OndemandVideo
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.AdsManager
import com.example.core.ALL_CUBE_SKINS
import com.example.core.LocalizedLabels
import com.example.core.PlayerSaveData
import com.example.core.UpgradeType
import com.example.ui.components.ArcadeBevelButton
import com.example.ui.components.ArcadeButtonStyle
import com.example.ui.components.CubeMascotPreview
import com.example.ui.components.CurrencyPill
import com.example.ui.components.formatNumber
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.ArcadeGreen
import com.example.ui.theme.ArcadeOrange
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonNavyDeep
import com.example.ui.theme.NeonNavyMid
import com.example.ui.theme.NeonNavyPanel
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun GarageShopScreen(
    save: PlayerSaveData,
    labels: LocalizedLabels,
    adsManager: AdsManager,
    onClose: () -> Unit,
    onSelectOrBuySkin: (String) -> Unit,
    onUpgrade: (UpgradeType) -> Unit,
    onFreeCoinsEarned: () -> Unit,
    onToast: (String) -> Unit
) {
    val initialIndex = remember(save.selectedSkinId) {
        ALL_CUBE_SKINS.indexOfFirst { it.id == save.selectedSkinId }.coerceAtLeast(0)
    }
    var focusedIndex by remember { mutableIntStateOf(initialIndex) }
    var showUpgrades by remember { mutableIntStateOf(0) } // 0 = Cubes, 1 = Upgrades
    val focusedSkin = ALL_CUBE_SKINS[focusedIndex]
    val isUnlocked = focusedSkin.id in save.unlockedSkinIds
    val isEquipped = focusedSkin.id == save.selectedSkinId
    val activity = LocalContext.current as? Activity

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A2057), NeonNavyDeep, Color(0xFF030818))
                )
            )
            .testTag("garage_shop_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar: Coins, Title, Close
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                CurrencyPill(value = save.coins, isGems = false, onAddClick = {})
                Text(
                    text = labels.garage,
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = ArcadeGold
                )
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(NeonBlue)
                        .border(1.5.dp, NeonCyan, RoundedCornerShape(12.dp))
                        .testTag("garage_close_btn")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextPrimary)
                }
            }

            // Secondary Gems + Free Coins Ad Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CurrencyPill(value = save.gems, isGems = true, onAddClick = {})
                ArcadeBevelButton(
                    text = "+150 COINS",
                    icon = Icons.Default.OndemandVideo,
                    style = ArcadeButtonStyle.GREEN,
                    fontSize = 12.sp,
                    height = 48.dp,
                    onClick = {
                        adsManager.showRewardedAd(
                            activity = activity,
                            onRewardEarned = onFreeCoinsEarned,
                            onUnavailable = { onToast("Ad loading — check connection & try again.") }
                        )
                    },
                    testTag = "shop_free_coins_ad_btn"
                )
            }

            // Tab Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ArcadeBevelButton(
                    text = "CUBES (9)",
                    style = if (showUpgrades == 0) ArcadeButtonStyle.BLUE else ArcadeButtonStyle.NAVY,
                    fontSize = 13.sp,
                    height = 48.dp,
                    onClick = { showUpgrades = 0 },
                    modifier = Modifier.weight(1f),
                    testTag = "garage_tab_cubes"
                )
                ArcadeBevelButton(
                    text = labels.upgrade,
                    icon = Icons.Default.ArrowUpward,
                    style = if (showUpgrades == 1) ArcadeButtonStyle.ORANGE else ArcadeButtonStyle.NAVY,
                    fontSize = 13.sp,
                    height = 48.dp,
                    onClick = { showUpgrades = 1 },
                    modifier = Modifier.weight(1f),
                    testTag = "garage_tab_upgrades"
                )
            }

            if (showUpgrades == 0) {
                // Interactive 3D Pedestal Stage
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = 520.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = focusedSkin.name.uppercase(),
                            fontFamily = ChakraPetchFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = focusedSkin.tagline,
                            style = MaterialTheme.typography.bodyMedium,
                            color = focusedSkin.glowColor
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = {
                                    focusedIndex = if (focusedIndex > 0) focusedIndex - 1 else ALL_CUBE_SKINS.lastIndex
                                },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(NeonNavyMid)
                                    .border(1.5.dp, NeonCyan, CircleShape)
                                    .testTag("garage_prev_cube")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous", tint = NeonCyan, modifier = Modifier.size(30.dp))
                            }
                            CubeMascotPreview(
                                skin = focusedSkin,
                                modifier = Modifier.size(220.dp),
                                celebrating = isEquipped
                            )
                            IconButton(
                                onClick = {
                                    focusedIndex = (focusedIndex + 1) % ALL_CUBE_SKINS.size
                                },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(NeonNavyMid)
                                    .border(1.5.dp, NeonCyan, CircleShape)
                                    .testTag("garage_next_cube")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next", tint = NeonCyan, modifier = Modifier.size(30.dp))
                            }
                        }
                    }
                }

                // Horizontal Skin Carousel Strip
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth().widthIn(max = 580.dp)
                ) {
                    itemsIndexed(ALL_CUBE_SKINS) { idx, skin ->
                        val unlocked = skin.id in save.unlockedSkinIds
                        val equipped = skin.id == save.selectedSkinId
                        val selectedFocus = idx == focusedIndex
                        val shape = RoundedCornerShape(14.dp)
                        Column(
                            modifier = Modifier
                                .width(84.dp)
                                .clip(shape)
                                .background(NeonNavyPanel)
                                .border(
                                    width = if (selectedFocus) 2.5.dp else 1.5.dp,
                                    color = if (equipped) ArcadeGreen else if (selectedFocus) NeonCyan else skin.glowColor.copy(alpha = 0.45f),
                                    shape = shape
                                )
                                .clickable { focusedIndex = idx }
                                .padding(8.dp)
                                .testTag("skin_card_${skin.id}"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Brush.verticalGradient(listOf(skin.topColor, skin.bodyColor)))
                                    .border(2.dp, skin.glowColor, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (equipped) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Equipped", tint = ArcadeGreen, modifier = Modifier.size(22.dp))
                                }
                            }
                            Spacer(Modifier.height(5.dp))
                            if (unlocked) {
                                Text(
                                    text = if (equipped) "ON" else "OWNED",
                                    fontFamily = ChakraPetchFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = if (equipped) ArcadeGreen else NeonCyan,
                                    textAlign = TextAlign.Center
                                )
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (skin.gemPrice > 0) Icons.Default.Diamond else Icons.Default.MonetizationOn,
                                        contentDescription = null,
                                        tint = if (skin.gemPrice > 0) NeonCyan else ArcadeGold,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(Modifier.width(2.dp))
                                    Text(
                                        text = "${if (skin.gemPrice > 0) skin.gemPrice else skin.coinPrice}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Action Row: SELECT/BUY + UPGRADE
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val btnLabel = when {
                        isEquipped -> labels.selected
                        isUnlocked -> labels.select
                        focusedSkin.gemPrice > 0 -> "${labels.buy} ${focusedSkin.gemPrice}💎"
                        else -> "${labels.buy} ${formatNumber(focusedSkin.coinPrice)}"
                    }
                    ArcadeBevelButton(
                        text = btnLabel,
                        style = when {
                            isEquipped -> ArcadeButtonStyle.GREEN
                            isUnlocked -> ArcadeButtonStyle.BLUE
                            else -> ArcadeButtonStyle.ORANGE
                        },
                        enabled = !isEquipped,
                        onClick = { onSelectOrBuySkin(focusedSkin.id) },
                        modifier = Modifier.weight(1f),
                        testTag = "garage_select_buy_btn"
                    )
                    ArcadeBevelButton(
                        text = labels.upgrade,
                        icon = Icons.Default.ArrowUpward,
                        style = ArcadeButtonStyle.ORANGE,
                        onClick = { showUpgrades = 1 },
                        modifier = Modifier.weight(0.75f),
                        testTag = "garage_open_upgrades_btn"
                    )
                }
            } else {
                // Upgrades List
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                ) {
                    itemsIndexed(UpgradeType.entries) { _, type ->
                        val curLvl = save.getUpgradeLevel(type)
                        val maxLvl = type.maxLevel
                        val isMax = curLvl >= maxLvl
                        val cost = save.getUpgradeCost(type)
                        val canAfford = save.coins >= cost
                        val shape = RoundedCornerShape(16.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(NeonNavyPanel)
                                .border(1.5.dp, if (isMax) ArcadeGreen else NeonCyan.copy(alpha = 0.65f), shape)
                                .padding(14.dp)
                                .testTag("upgrade_card_${type.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(type.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                Text(type.subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    for (i in 1..maxLvl) {
                                        Box(
                                            modifier = Modifier
                                                .width(24.dp)
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(if (i <= curLvl) ArcadeGold else NeonNavyDeep)
                                                .border(1.dp, NeonCyan.copy(alpha = 0.35f), RoundedCornerShape(4.dp))
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            ArcadeBevelButton(
                                text = if (isMax) "MAX" else formatNumber(cost),
                                style = if (isMax) ArcadeButtonStyle.GREEN else if (canAfford) ArcadeButtonStyle.ORANGE else ArcadeButtonStyle.NAVY,
                                enabled = !isMax,
                                fontSize = 13.sp,
                                height = 48.dp,
                                onClick = { onUpgrade(type) },
                                testTag = "upgrade_btn_${type.id}"
                            )
                        }
                    }
                }
            }
        }
    }
}
