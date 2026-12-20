package com.example.ui.screens

import android.app.Activity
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.ui.theme.LaserRed
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonNavyDeep
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun GameOverScreen(
    summary: ActiveRunSummary,
    bestScore: Int,
    labels: LocalizedLabels,
    adsManager: AdsManager,
    onRetry: () -> Unit,
    onHome: () -> Unit,
    onRevive: () -> Unit,
    onDoubleCoins: () -> Unit,
    onToast: (String) -> Unit
) {
    val activity = LocalContext.current as? Activity

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NeonNavyDeep)
            .testTag("game_over_screen")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_game_over_cube),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to NeonNavyDeep.copy(alpha = 0.86f),
                        0.45f to Color.Black.copy(alpha = 0.42f),
                        1f to NeonNavyDeep.copy(alpha = 0.94f)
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
            // Top Title + Stats
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = labels.gameOver,
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 44.sp,
                    letterSpacing = 2.sp,
                    color = LaserRed,
                    style = TextStyle(
                        shadow = Shadow(Color.Black, Offset(0f, 6f), 14f)
                    )
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(labels.score, fontSize = 12.sp, color = TextSecondary, fontFamily = ChakraPetchFamily)
                        Text(formatNumber(summary.score), fontFamily = ChakraPetchFamily, fontWeight = FontWeight.ExtraBold, fontSize = 30.sp, color = TextPrimary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(labels.coinsEarned, fontSize = 12.sp, color = TextSecondary, fontFamily = ChakraPetchFamily)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = ArcadeGold, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = formatNumber(summary.coinsCollected + summary.bonusCoins),
                                fontFamily = ChakraPetchFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 30.sp,
                                color = ArcadeGold
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(NeonNavyDeep.copy(alpha = 0.80f))
                        .border(1.5.dp, ArcadeGold, RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = ArcadeGold, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${labels.bestScore}: ${formatNumber(bestScore)}",
                        fontFamily = ChakraPetchFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = if (summary.isNewBest) ArcadeGold else TextPrimary
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "${summary.distanceMeters} m",
                        fontFamily = ChakraPetchFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = NeonCyan
                    )
                }
            }

            // Bottom Actions (Rewarded Revive + 2x Coins + Retry + Home)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!summary.revivedOnce) {
                    ArcadeBevelButton(
                        text = "REVIVE (WATCH AD)",
                        icon = Icons.Default.Favorite,
                        style = ArcadeButtonStyle.GREEN,
                        height = 50.dp,
                        fontSize = 15.sp,
                        onClick = {
                            adsManager.showRewardedAd(
                                activity = activity,
                                onRewardEarned = onRevive,
                                onUnavailable = { onToast("Ad loading — try Retry or wait a moment.") }
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "gameover_revive_btn"
                    )
                }
                if (!summary.rewardDoubled && (summary.coinsCollected + summary.bonusCoins) > 0) {
                    ArcadeBevelButton(
                        text = "2X COINS (WATCH AD)",
                        icon = Icons.Default.OndemandVideo,
                        style = ArcadeButtonStyle.ORANGE,
                        height = 48.dp,
                        fontSize = 14.sp,
                        onClick = {
                            adsManager.showRewardedAd(
                                activity = activity,
                                onRewardEarned = onDoubleCoins,
                                onUnavailable = { onToast("Ad unavailable offline.") }
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "gameover_double_coins_btn"
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ArcadeBevelButton(
                        text = labels.retry,
                        icon = Icons.Default.Refresh,
                        style = ArcadeButtonStyle.BLUE,
                        height = 54.dp,
                        fontSize = 17.sp,
                        onClick = {
                            adsManager.onNaturalBreak(activity, onRetry)
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "gameover_retry_btn"
                    )
                    ArcadeBevelButton(
                        text = labels.home,
                        icon = Icons.Default.Home,
                        style = ArcadeButtonStyle.ORANGE,
                        height = 54.dp,
                        fontSize = 17.sp,
                        onClick = {
                            adsManager.onNaturalBreak(activity, onHome)
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "gameover_home_btn"
                    )
                }
            }
        }
    }
}
