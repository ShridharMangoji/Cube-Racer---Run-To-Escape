package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ads.AdsManager
import com.example.core.ActiveRunSummary
import com.example.core.LocalizedLabels
import com.example.ui.components.ArcadeBevelButton
import com.example.ui.components.ArcadeButtonStyle
import com.example.ui.components.formatNumber
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonNavyDeep
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LevelCompleteScreen(
    summary: ActiveRunSummary,
    labels: LocalizedLabels,
    adsManager: AdsManager,
    onNextLevel: () -> Unit,
    onHome: () -> Unit,
    onDoubleCoins: () -> Unit,
    onToast: (String) -> Unit
) {
    val activity = LocalContext.current as? Activity
    var animateIn by remember { mutableStateOf(false) }
    val starScale by animateFloatAsState(
        targetValue = if (animateIn) 1f else 0.25f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "star_scale"
    )
    LaunchedEffect(Unit) { animateIn = true }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NeonNavyDeep)
            .testTag("level_complete_screen")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_victory_cube),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to NeonNavyDeep.copy(alpha = 0.80f),
                        0.48f to Color.Transparent,
                        1f to NeonNavyDeep.copy(alpha = 0.92f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = labels.levelComplete,
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 36.sp,
                    letterSpacing = 1.6.sp,
                    color = ArcadeGold,
                    style = TextStyle(shadow = Shadow(Color.Black, Offset(0f, 5f), 14f))
                )
                Spacer(Modifier.height(10.dp))
                // 3 animated glowing gold stars
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.scale(starScale)
                ) {
                    for (s in 1..3) {
                        val earned = s <= summary.starsEarned.coerceAtLeast(1)
                        Icon(
                            imageVector = if (earned) Icons.Default.Star else Icons.Outlined.StarOutline,
                            contentDescription = "Star $s",
                            tint = if (earned) ArcadeGold else TextMuted,
                            modifier = Modifier.size(if (s == 2) 60.dp else 48.dp)
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(NeonNavyDeep.copy(alpha = 0.80f))
                        .border(1.5.dp, NeonCyan.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                        .padding(horizontal = 22.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(26.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(labels.score, fontSize = 11.sp, color = TextSecondary, fontFamily = ChakraPetchFamily)
                        Text(formatNumber(summary.score), fontFamily = ChakraPetchFamily, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, color = TextPrimary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(labels.coinsEarned, fontSize = 11.sp, color = TextSecondary, fontFamily = ChakraPetchFamily)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = ArcadeGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "${summary.coinsCollected + summary.bonusCoins}",
                                fontFamily = ChakraPetchFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 24.sp,
                                color = ArcadeGold
                            )
                        }
                    }
                    if (summary.bonusGems > 0) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("GEMS", fontSize = 11.sp, color = TextSecondary, fontFamily = ChakraPetchFamily)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Diamond, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(3.dp))
                                Text("+${summary.bonusGems}", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = NeonCyan)
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!summary.rewardDoubled) {
                    ArcadeBevelButton(
                        text = "2X REWARDS (WATCH AD)",
                        icon = Icons.Default.OndemandVideo,
                        style = ArcadeButtonStyle.ORANGE,
                        height = 48.dp,
                        fontSize = 14.sp,
                        onClick = {
                            adsManager.showRewardedInterstitial(
                                activity = activity,
                                onRewardEarned = onDoubleCoins,
                                onUnavailable = { onToast("Ad unavailable offline.") }
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "victory_double_btn"
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ArcadeBevelButton(
                        text = labels.nextLevel,
                        icon = Icons.Default.PlayArrow,
                        style = ArcadeButtonStyle.GREEN,
                        height = 54.dp,
                        fontSize = 16.sp,
                        onClick = {
                            adsManager.onNaturalBreak(activity, onNextLevel)
                        },
                        modifier = Modifier.weight(1.2f),
                        testTag = "victory_next_level_btn"
                    )
                    ArcadeBevelButton(
                        text = labels.home,
                        icon = Icons.Default.Home,
                        style = ArcadeButtonStyle.BLUE,
                        height = 54.dp,
                        fontSize = 16.sp,
                        onClick = {
                            adsManager.onNaturalBreak(activity, onHome)
                        },
                        modifier = Modifier.weight(0.9f),
                        testTag = "victory_home_btn"
                    )
                }
            }
        }
    }
}
