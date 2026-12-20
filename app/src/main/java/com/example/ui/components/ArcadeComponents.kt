package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CubeSkin
import com.example.ui.theme.ArcadeGold
import com.example.ui.theme.ArcadeGreen
import com.example.ui.theme.ArcadeGreenDark
import com.example.ui.theme.ArcadeGreenLight
import com.example.ui.theme.ArcadeOrange
import com.example.ui.theme.ArcadeOrangeDark
import com.example.ui.theme.ArcadeOrangeLight
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonBlueBright
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonNavyDeep
import com.example.ui.theme.NeonNavyPanel
import com.example.ui.theme.TextPrimary
import kotlin.math.cos
import kotlin.math.sin

enum class ArcadeButtonStyle {
    ORANGE,
    GREEN,
    BLUE,
    NAVY
}

@Composable
fun ArcadeBevelButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ArcadeButtonStyle = ArcadeButtonStyle.BLUE,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    fontSize: TextUnit = 16.sp,
    height: Dp = 52.dp,
    cornerRadius: Dp = 14.dp,
    testTag: String? = null
) {
    val (topColor, botColor, borderColor) = when (style) {
        ArcadeButtonStyle.ORANGE -> Triple(ArcadeOrangeLight, ArcadeOrangeDark, Color(0xFFFFE57F))
        ArcadeButtonStyle.GREEN -> Triple(ArcadeGreenLight, ArcadeGreenDark, Color(0xFFA2FF8E))
        ArcadeButtonStyle.BLUE -> Triple(NeonBlueBright, Color(0xFF0A47A6), NeonCyan)
        ArcadeButtonStyle.NAVY -> Triple(Color(0xFF1A346B), Color(0xFF0B193D), NeonBlueBright)
    }
    val shape = RoundedCornerShape(cornerRadius)
    val baseMod = if (testTag != null) modifier.testTag(testTag) else modifier

    Box(
        modifier = baseMod
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .height(height)
            .shadow(
                elevation = if (enabled) 10.dp else 0.dp,
                shape = shape,
                ambientColor = borderColor.copy(alpha = 0.6f),
                spotColor = borderColor.copy(alpha = 0.7f)
            )
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = if (enabled) listOf(topColor, botColor)
                    else listOf(Color(0xFF33415C), Color(0xFF1C2638))
                )
            )
            .border(
                width = 2.dp,
                color = if (enabled) borderColor else Color(0xFF4B5B78),
                shape = shape
            )
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = Color.White),
                onClick = onClick
            )
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Subtle glossy top highlight strip
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(height * 0.36f)
                .clip(RoundedCornerShape(topStart = cornerRadius, topEnd = cornerRadius))
                .background(Color.White.copy(alpha = if (enabled) 0.18f else 0.05f))
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) TextPrimary else Color.LightGray,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                fontFamily = ChakraPetchFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = fontSize,
                letterSpacing = 0.9.sp,
                color = if (enabled) TextPrimary else Color(0xFF9AA8C2),
                maxLines = 1,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelLarge.copy(
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.55f),
                        offset = Offset(0f, 2f),
                        blurRadius = 4f
                    )
                )
            )
        }
    }
}

@Composable
fun CurrencyPill(
    value: Int,
    isGems: Boolean,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = if (isGems) "gems_pill" else "coins_pill"
) {
    val shape = RoundedCornerShape(24.dp)
    val accent = if (isGems) NeonCyan else ArcadeGold
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(NeonNavyDeep.copy(alpha = 0.85f))
            .border(1.5.dp, accent.copy(alpha = 0.8f), shape)
            .clickable(onClick = onAddClick)
            .padding(start = 8.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (isGems) Icons.Default.Diamond else Icons.Default.MonetizationOn,
            contentDescription = if (isGems) "Gems" else "Coins",
            tint = accent,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = formatNumber(value),
            fontFamily = ChakraPetchFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = TextPrimary,
            maxLines = 1
        )
        Spacer(modifier = Modifier.width(5.dp))
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(accent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add",
                tint = NeonNavyDeep,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
fun NeonPanelCard(
    modifier: Modifier = Modifier,
    borderColor: Color = NeonCyan,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .shadow(14.dp, shape, ambientColor = borderColor.copy(alpha = 0.45f), spotColor = borderColor.copy(alpha = 0.6f))
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        NeonNavyPanel.copy(alpha = 0.94f),
                        Color(0xFF06102B).copy(alpha = 0.96f)
                    )
                )
            )
            .border(2.dp, borderColor, shape)
            .padding(contentPadding)
    ) {
        content()
    }
}

@Composable
fun CubeRacerLogo(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "CUBE",
            fontFamily = ChakraPetchFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (compact) 34.sp else 46.sp,
            letterSpacing = 3.sp,
            lineHeight = if (compact) 34.sp else 44.sp,
            color = NeonCyan,
            style = MaterialTheme.typography.displayLarge.copy(
                shadow = Shadow(
                    color = NeonBlue,
                    offset = Offset(0f, 5f),
                    blurRadius = 18f
                )
            )
        )
        Text(
            text = "RACER",
            fontFamily = ChakraPetchFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (compact) 38.sp else 52.sp,
            letterSpacing = 3.5.sp,
            lineHeight = if (compact) 36.sp else 48.sp,
            color = ArcadeGold,
            style = MaterialTheme.typography.displayLarge.copy(
                shadow = Shadow(
                    color = ArcadeOrangeDark,
                    offset = Offset(0f, 6f),
                    blurRadius = 18f
                )
            )
        )
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, NeonNavyDeep.copy(alpha = 0.85f), Color.Transparent)
                    )
                )
                .border(1.dp, ArcadeOrange.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                .padding(horizontal = 16.dp, vertical = 3.dp)
        ) {
            Text(
                text = "RUN TO ESCAPE",
                fontFamily = ChakraPetchFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 11.sp else 13.sp,
                letterSpacing = 3.sp,
                color = TextPrimary
            )
        }
    }
}

/**
 * Interactive 3D animated Cube Mascot on a glowing neon pedestal (used in Garage / Shop).
 */
@Composable
fun CubeMascotPreview(
    skin: CubeSkin,
    modifier: Modifier = Modifier,
    celebrating: Boolean = false
) {
    val infinite = rememberInfiniteTransition(label = "cube_preview")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )
    val hue by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(3500, easing = LinearEasing), RepeatMode.Restart),
        label = "hue"
    )

    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.48f
        val bob = sin(phase) * size.height * 0.045f
        val tilt = sin(phase * 0.5f) * 5f
        val cubeSize = minOf(size.width, size.height) * 0.44f

        val bodyColor = if (skin.isRainbow) Color.hsv(hue, 0.85f, 1f) else skin.bodyColor
        val glowColor = if (skin.isRainbow) Color.hsv((hue + 60f) % 360f, 0.9f, 1f) else skin.glowColor

        // Glowing Orange & Blue Pedestal Rings
        val pedY = size.height * 0.80f
        drawOval(
            brush = Brush.radialGradient(
                listOf(ArcadeOrange.copy(alpha = 0.55f), Color.Transparent),
                center = Offset(cx, pedY),
                radius = cubeSize * 1.1f
            ),
            topLeft = Offset(cx - cubeSize * 1.05f, pedY - cubeSize * 0.25f),
            size = Size(cubeSize * 2.1f, cubeSize * 0.5f)
        )
        drawOval(
            color = NeonCyan,
            topLeft = Offset(cx - cubeSize * 0.72f, pedY - cubeSize * 0.14f),
            size = Size(cubeSize * 1.44f, cubeSize * 0.28f),
            style = Stroke(width = 4f)
        )
        drawOval(
            color = ArcadeOrangeLight,
            topLeft = Offset(cx - cubeSize * 0.92f, pedY - cubeSize * 0.19f),
            size = Size(cubeSize * 1.84f, cubeSize * 0.38f),
            style = Stroke(width = 3f)
        )

        // Hero background glow
        drawCircle(
            brush = Brush.radialGradient(
                listOf(glowColor.copy(alpha = 0.42f), Color.Transparent),
                center = Offset(cx, cy + bob),
                radius = cubeSize * 1.15f
            ),
            radius = cubeSize * 1.15f,
            center = Offset(cx, cy + bob)
        )

        rotate(degrees = tilt, pivot = Offset(cx, cy + bob)) {
            val left = cx - cubeSize * 0.5f
            val top = cy - cubeSize * 0.5f + bob
            val armSwing = if (celebrating) -cubeSize * 0.22f else sin(phase * 1.5f) * cubeSize * 0.08f

            // Legs
            drawRoundRect(skin.sideColor, Offset(left + cubeSize * 0.18f, top + cubeSize * 0.88f), Size(cubeSize * 0.22f, cubeSize * 0.24f), CornerRadius(10f, 10f))
            drawRoundRect(skin.sideColor, Offset(left + cubeSize * 0.60f, top + cubeSize * 0.88f), Size(cubeSize * 0.22f, cubeSize * 0.24f), CornerRadius(10f, 10f))

            // Arms
            drawRoundRect(bodyColor, Offset(left - cubeSize * 0.18f, top + cubeSize * 0.32f + armSwing), Size(cubeSize * 0.19f, cubeSize * 0.36f), CornerRadius(10f, 10f))
            drawRoundRect(bodyColor, Offset(left + cubeSize * 0.99f, top + cubeSize * 0.32f - armSwing), Size(cubeSize * 0.19f, cubeSize * 0.36f), CornerRadius(10f, 10f))

            // Top 3D bevel face
            val depth = cubeSize * 0.17f
            val topFace = Path().apply {
                moveTo(left + cubeSize * 0.08f, top)
                lineTo(left + cubeSize * 0.92f, top)
                lineTo(left + cubeSize * 0.82f, top - depth)
                lineTo(left + cubeSize * 0.18f, top - depth)
                close()
            }
            drawPath(topFace, skin.topColor)
            drawPath(topFace, glowColor.copy(alpha = 0.85f), style = Stroke(width = 3f))

            // Main Rounded Cube Body
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(skin.topColor, bodyColor, skin.sideColor)),
                topLeft = Offset(left, top),
                size = Size(cubeSize, cubeSize),
                cornerRadius = CornerRadius(cubeSize * 0.18f, cubeSize * 0.18f)
            )
            drawRoundRect(
                color = glowColor,
                topLeft = Offset(left, top),
                size = Size(cubeSize, cubeSize),
                cornerRadius = CornerRadius(cubeSize * 0.18f, cubeSize * 0.18f),
                style = Stroke(width = 5f)
            )

            // Glossy Face Visor Screen
            val vw = cubeSize * 0.72f
            val vh = cubeSize * 0.56f
            val vx = cx - vw * 0.5f
            val vy = top + cubeSize * 0.22f
            drawRoundRect(
                color = Color(0xFF06112B).copy(alpha = 0.82f),
                topLeft = Offset(vx, vy),
                size = Size(vw, vh),
                cornerRadius = CornerRadius(vh * 0.24f, vh * 0.24f)
            )

            // Expressive Glowing Eyes
            val eyeW = vw * 0.25f
            val eyeH = vh * (if (cos(phase * 0.7f) > 0.96f) 0.08f else 0.34f)
            val eyeY = vy + vh * 0.30f - eyeH * 0.2f
            drawRoundRect(skin.eyeColor, Offset(vx + vw * 0.15f, eyeY), Size(eyeW, eyeH), CornerRadius(eyeW * 0.4f, eyeW * 0.4f))
            drawRoundRect(skin.eyeColor, Offset(vx + vw * 0.60f, eyeY), Size(eyeW, eyeH), CornerRadius(eyeW * 0.4f, eyeW * 0.4f))

            // Determined brow slash / happy smile
            if (celebrating) {
                drawArc(
                    color = skin.eyeColor,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(cx - vw * 0.18f, vy + vh * 0.48f),
                    size = Size(vw * 0.36f, vh * 0.28f),
                    style = Stroke(width = 5f, cap = StrokeCap.Round)
                )
            } else {
                drawLine(Color(0xFF06112B), Offset(vx + vw * 0.12f, eyeY - 2f), Offset(vx + vw * 0.42f, eyeY + 8f), 7f, StrokeCap.Round)
                drawLine(Color(0xFF06112B), Offset(vx + vw * 0.88f, eyeY - 2f), Offset(vx + vw * 0.58f, eyeY + 8f), 7f, StrokeCap.Round)
            }
        }
    }
}

fun formatNumber(value: Int): String = String.format("%,d", value)
