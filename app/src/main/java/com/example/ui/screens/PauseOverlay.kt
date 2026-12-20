package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.LocalizedLabels
import com.example.ui.components.ArcadeBevelButton
import com.example.ui.components.ArcadeButtonStyle
import com.example.ui.components.NeonPanelCard
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary

@Composable
fun PauseOverlay(
    labels: LocalizedLabels,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onSettings: () -> Unit,
    onMainMenu: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .testTag("pause_overlay"),
        contentAlignment = Alignment.Center
    ) {
        NeonPanelCard(
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .widthIn(max = 360.dp),
            borderColor = NeonCyan
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = labels.paused,
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp,
                    letterSpacing = 2.sp,
                    color = TextPrimary
                )
                Spacer(Modifier.height(2.dp))
                ArcadeBevelButton(
                    text = labels.resume,
                    icon = Icons.Default.PlayArrow,
                    style = ArcadeButtonStyle.GREEN,
                    height = 52.dp,
                    onClick = onResume,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "pause_resume_btn"
                )
                ArcadeBevelButton(
                    text = labels.restart,
                    icon = Icons.Default.Refresh,
                    style = ArcadeButtonStyle.BLUE,
                    height = 50.dp,
                    onClick = onRestart,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "pause_restart_btn"
                )
                ArcadeBevelButton(
                    text = labels.settings,
                    icon = Icons.Default.Settings,
                    style = ArcadeButtonStyle.BLUE,
                    height = 50.dp,
                    onClick = onSettings,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "pause_settings_btn"
                )
                ArcadeBevelButton(
                    text = labels.mainMenu,
                    icon = Icons.Default.Home,
                    style = ArcadeButtonStyle.BLUE,
                    height = 50.dp,
                    onClick = onMainMenu,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "pause_home_btn"
                )
            }
        }
    }
}
