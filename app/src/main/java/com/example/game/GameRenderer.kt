package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.core.CubeSkin
import com.example.core.ObstacleType
import com.example.core.PowerUpType
import com.example.core.WorldTheme
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Hardware-accelerated perspective-3D renderer for Cube Racer - Run To Escape.
 * Projects true (x, y, z) coordinates with horizon vanishing point, depth sorting,
 * volumetric neon glow, animated skyline, hover vehicles, 3D obstacles, and expressive cube mascot.
 */
object GameRenderer {

    private const val CAMERA_Y = 2.65f
    private const val CAMERA_Z = -4.2f
    private const val LANE_WORLD_WIDTH = 1.95f
    private const val ROAD_HALF_WIDTH = 3.25f

    private data class Projected(val sx: Float, val sy: Float, val scale: Float)

    private fun project(
        wx: Float,
        wy: Float,
        wz: Float,
        w: Float,
        h: Float,
        horizonY: Float,
        fov: Float
    ): Projected? {
        val dz = wz - CAMERA_Z
        if (dz <= 0.6f) return null
        val scale = fov / dz
        val sx = w * 0.5f + wx * scale
        val sy = horizonY + (CAMERA_Y - wy) * scale
        return Projected(sx, sy, scale)
    }

    fun DrawScope.renderFrame(
        engine: GameEngine,
        skin: CubeSkin
    ) {
        val w = size.width
        val h = size.height
        val world = engine.currentWorld
        val horizonY = h * 0.34f
        val fov = w * 0.72f

        // Camera shake offset on collision
        val shake = engine.screenShake
        val shakeX = if (shake > 0f) sin(engine.elapsedTime * 75f) * shake * 18f else 0f
        val shakeY = if (shake > 0f) cos(engine.elapsedTime * 90f) * shake * 14f else 0f

        val cx = w * 0.5f + shakeX
        val hy = horizonY + shakeY

        // 1. Twilight Sky Gradient + Horizon Bloom
        drawRect(
            brush = Brush.verticalGradient(
                0f to world.skyTop,
                0.55f to world.skyHorizon,
                1f to world.skyTop
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    world.edgeGlow.copy(alpha = 0.45f),
                    world.laneLine.copy(alpha = 0.2f),
                    Color.Transparent
                ),
                center = Offset(cx, hy),
                radius = w * 0.75f
            ),
            radius = w * 0.75f,
            center = Offset(cx, hy)
        )

        // Subtle atmospheric stars
        for (i in 0 until 24) {
            val sx = ((i * 197.3f) % 1f) * w
            val sy = ((i * 73.1f) % 0.30f) * h
            val twinkle = 0.35f + 0.45f * sin(engine.elapsedTime * 2.5f + i)
            drawCircle(
                color = Color.White.copy(alpha = twinkle),
                radius = 1.6f + (i % 2) * 1.1f,
                center = Offset(sx, sy)
            )
        }

        // 2. Parallax Cyber Skyscrapers (depth sorted back-to-front)
        val sortedBuildings = engine.buildings.sortedByDescending { it.z }
        for (b in sortedBuildings) {
            if (b.z > 130f || b.z < 1f) continue
            drawBuilding(b, world, w, h, hy, fov, engine.elapsedTime)
        }

        // 3. Distant City Silhouette Band
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, world.skyHorizon.copy(alpha = 0.55f)),
                startY = hy - h * 0.08f,
                endY = hy + h * 0.02f
            ),
            topLeft = Offset(0f, hy - h * 0.08f),
            size = Size(w, h * 0.1f)
        )

        // 4. Three-Lane Futuristic Highway Deck
        drawRoad(world, engine.roadScroll, w, h, hy, fov, shakeX)

        // 5. Overhead Neon Arches
        val archSpacing = 28f
        val archOffset = engine.roadScroll % archSpacing
        for (k in 4 downTo 0) {
            val az = k * archSpacing + (archSpacing - archOffset)
            if (az in 1f..120f) {
                drawNeonArch(az, world, w, h, hy, fov)
            }
        }

        // 6. Side Background Hover Vehicles
        for (v in engine.bgVehicles) {
            if (v.z in 2f..120f) {
                drawBgVehicle(v, world, w, h, hy, fov)
            }
        }

        // 7. Depth-Sorted Gameplay Entities (Obstacles, Coins, PowerUps)
        val maxDrawZ = 115f
        val renderQueue = ArrayList<Pair<Float, () -> Unit>>(
            engine.obstacles.size + engine.coins.size + engine.powerUps.size
        )

        for (obs in engine.obstacles) {
            if (obs.z in -2.5f..maxDrawZ && !obs.hit) {
                renderQueue.add(obs.z to { drawObstacle(obs, world, w, h, hy, fov, engine.elapsedTime) })
            }
        }
        for (c in engine.coins) {
            if (!c.collected && c.z in -1.5f..maxDrawZ) {
                renderQueue.add(c.z to { drawCoin(c.x * LANE_WORLD_WIDTH, c.y, c.z, w, h, hy, fov, engine.elapsedTime) })
            }
        }
        for (pu in engine.powerUps) {
            if (!pu.collected && pu.z in -1.5f..maxDrawZ) {
                renderQueue.add(pu.z to { drawPowerUp(pu, w, h, hy, fov, engine.elapsedTime) })
            }
        }
        renderQueue.sortByDescending { it.first }
        for (item in renderQueue) {
            item.second()
        }

        // 8. Speed Lines during Turbo Boost or High Velocity
        val speedNorm = ((engine.speed - 22f) / 24f).coerceIn(0f, 1f)
        if (speedNorm > 0.2f || PowerUpType.SPEED_BOOST in engine.activePowerUps) {
            val alpha = (if (PowerUpType.SPEED_BOOST in engine.activePowerUps) 0.55f else speedNorm * 0.35f)
            val lineCount = if (PowerUpType.SPEED_BOOST in engine.activePowerUps) 18 else 10
            for (i in 0 until lineCount) {
                val angle = (i * 2f * PI.toFloat() / lineCount) + engine.elapsedTime * 0.3f
                val r1 = w * (0.28f + ((engine.elapsedTime * 2.4f + i * 0.19f) % 0.32f))
                val r2 = r1 + w * 0.18f
                drawLine(
                    color = (if (i % 2 == 0) world.laneLine else world.edgeGlow).copy(alpha = alpha),
                    start = Offset(cx + cos(angle) * r1, hy + sin(angle) * r1 * 0.7f),
                    end = Offset(cx + cos(angle) * r2, hy + sin(angle) * r2 * 0.7f),
                    strokeWidth = 2.5f,
                    cap = StrokeCap.Round
                )
            }
        }

        // 9. Player 3D Cube Mascot
        drawPlayerCube(
            engine = engine,
            skin = skin,
            w = w,
            h = h,
            horizonY = hy,
            fov = fov
        )

        // 10. 3D Particle Sparks
        for (p in engine.particles) {
            val proj = project(p.x * LANE_WORLD_WIDTH, p.y, p.z, w, h, hy, fov) ?: continue
            val t = (p.life / p.maxLife).coerceIn(0f, 1f)
            drawCircle(
                color = Color(p.colorArgb.toInt()).copy(alpha = t),
                radius = (p.size * proj.scale).coerceIn(2f, 22f),
                center = Offset(proj.sx, proj.sy)
            )
        }

        // 11. Damage Vignette Flash
        if (engine.damageFlash > 0f) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFFFF1744).copy(alpha = engine.damageFlash * 0.65f)
                    ),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = h * 0.68f
                )
            )
        }
    }

    private fun DrawScope.drawRoad(
        world: WorldTheme,
        scroll: Float,
        w: Float,
        h: Float,
        horizonY: Float,
        fov: Float,
        shakeX: Float
    ) {
        val farL = project(-ROAD_HALF_WIDTH, 0f, 118f, w, h, horizonY, fov) ?: return
        val farR = project(ROAD_HALF_WIDTH, 0f, 118f, w, h, horizonY, fov) ?: return
        val nearL = project(-ROAD_HALF_WIDTH, 0f, -2.5f, w, h, horizonY, fov) ?: return
        val nearR = project(ROAD_HALF_WIDTH, 0f, -2.5f, w, h, horizonY, fov) ?: return

        // Base glossy highway surface
        val roadPath = Path().apply {
            moveTo(farL.sx, farL.sy)
            lineTo(farR.sx, farR.sy)
            lineTo(nearR.sx, nearR.sy)
            lineTo(nearL.sx, nearL.sy)
            close()
        }
        drawPath(
            path = roadPath,
            brush = Brush.verticalGradient(
                0f to world.roadStripe,
                0.35f to world.roadBase,
                1f to world.skyTop
            )
        )

        // Subtle glowing lane surface bands
        val stripeSpacing = 6.5f
        val offset = scroll % stripeSpacing
        for (i in 0..18) {
            val z1 = i * stripeSpacing + (stripeSpacing - offset) - 2f
            val z2 = z1 + 2.6f
            if (z1 > 110f || z2 < -2f) continue
            val p1L = project(-LANE_WORLD_WIDTH * 0.5f, 0.01f, z1, w, h, horizonY, fov) ?: continue
            val p2L = project(-LANE_WORLD_WIDTH * 0.5f, 0.01f, z2, w, h, horizonY, fov) ?: continue
            val p1R = project(LANE_WORLD_WIDTH * 0.5f, 0.01f, z1, w, h, horizonY, fov) ?: continue
            val p2R = project(LANE_WORLD_WIDTH * 0.5f, 0.01f, z2, w, h, horizonY, fov) ?: continue
            val alpha = (1f - z1 / 110f).coerceIn(0.1f, 0.9f)
            val stroke = (p1L.scale * 0.085f).coerceIn(1.5f, 9f)
            drawLine(world.laneLine.copy(alpha = alpha), Offset(p1L.sx, p1L.sy), Offset(p2L.sx, p2L.sy), stroke, StrokeCap.Round)
            drawLine(world.laneLine.copy(alpha = alpha), Offset(p1R.sx, p1R.sy), Offset(p2R.sx, p2R.sy), stroke, StrokeCap.Round)

            // Center floor cross-grid lines for vivid motion sensation
            val cL = project(-ROAD_HALF_WIDTH + 0.15f, 0.005f, z1, w, h, horizonY, fov) ?: continue
            val cR = project(ROAD_HALF_WIDTH - 0.15f, 0.005f, z1, w, h, horizonY, fov) ?: continue
            drawLine(world.laneLine.copy(alpha = alpha * 0.18f), Offset(cL.sx, cL.sy), Offset(cR.sx, cR.sy), 1.4f)
        }

        // Blazing Orange/Neon Side Guard Rails (signature look!)
        drawLine(world.edgeGlow.copy(alpha = 0.42f), Offset(farL.sx, farL.sy), Offset(nearL.sx, nearL.sy), 22f, StrokeCap.Round)
        drawLine(world.edgeGlow.copy(alpha = 0.42f), Offset(farR.sx, farR.sy), Offset(nearR.sx, nearR.sy), 22f, StrokeCap.Round)
        drawLine(world.edgeGlow, Offset(farL.sx, farL.sy), Offset(nearL.sx, nearL.sy), 7.5f, StrokeCap.Round)
        drawLine(world.edgeGlow, Offset(farR.sx, farR.sy), Offset(nearR.sx, nearR.sy), 7.5f, StrokeCap.Round)
        drawLine(Color.White.copy(alpha = 0.85f), Offset(farL.sx, farL.sy), Offset(nearL.sx, nearL.sy), 2.2f, StrokeCap.Round)
        drawLine(Color.White.copy(alpha = 0.85f), Offset(farR.sx, farR.sy), Offset(nearR.sx, nearR.sy), 2.2f, StrokeCap.Round)

        // Subtle side deck aprons
        val leftApron = Path().apply {
            moveTo(0f, horizonY)
            lineTo(farL.sx, farL.sy)
            lineTo(nearL.sx, nearL.sy)
            lineTo(0f, h)
            close()
        }
        val rightApron = Path().apply {
            moveTo(w, horizonY)
            lineTo(farR.sx, farR.sy)
            lineTo(nearR.sx, nearR.sy)
            lineTo(w, h)
            close()
        }
        drawPath(leftApron, world.skyTop.copy(alpha = 0.88f))
        drawPath(rightApron, world.skyTop.copy(alpha = 0.88f))

        // Horizon glow line
        drawLine(
            color = world.edgeGlow.copy(alpha = 0.5f),
            start = Offset(shakeX * 0.2f, horizonY),
            end = Offset(w + shakeX * 0.2f, horizonY),
            strokeWidth = 3f
        )
    }

    private fun DrawScope.drawBuilding(
        b: SceneryBuilding,
        world: WorldTheme,
        w: Float,
        h: Float,
        horizonY: Float,
        fov: Float,
        time: Float
    ) {
        val wx = b.side * (ROAD_HALF_WIDTH + 2.5f + b.width * 0.5f + (b.seed % 3) * 0.9f)
        val base = project(wx, 0f, b.z, w, h, horizonY, fov) ?: return
        val top = project(wx, b.height, b.z, w, h, horizonY, fov) ?: return
        val bw = (b.width * base.scale).coerceAtLeast(4f)
        val bh = (base.sy - top.sy).coerceAtLeast(8f)
        val fog = (1f - b.z / 135f).coerceIn(0.12f, 1f)

        val bx = base.sx - bw * 0.5f
        val by = top.sy
        drawRect(
            color = world.buildingColor.copy(alpha = fog),
            topLeft = Offset(bx, by),
            size = Size(bw, bh)
        )
        // Neon roof/edge trim
        val accent = if (b.seed % 2 == 0) world.buildingWindowA else world.buildingWindowB
        val innerEdgeX = if (b.side < 0) bx + bw else bx
        drawLine(
            color = accent.copy(alpha = fog * 0.85f),
            start = Offset(innerEdgeX, by),
            end = Offset(innerEdgeX, by + bh),
            strokeWidth = (base.scale * 0.06f).coerceIn(1.2f, 4.5f)
        )
        // Window grid dots
        val cols = 3
        val rows = 6
        if (bw > 18f) {
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if ((b.seed + r * 5 + c * 3) % 3 == 0) continue
                    val winW = bw * 0.18f
                    val winH = (bh / (rows + 1)) * 0.42f
                    val winX = bx + bw * (0.14f + c * 0.28f)
                    val winY = by + bh * (0.08f + r * 0.145f)
                    val winColor = if ((r + c + b.seed) % 2 == 0) world.buildingWindowA else world.buildingWindowB
                    drawRect(
                        color = winColor.copy(alpha = fog * 0.65f),
                        topLeft = Offset(winX, winY),
                        size = Size(winW, winH)
                    )
                }
            }
        }
        // Floating holographic billboard
        if (b.hasBillboard && bw > 24f) {
            val pulse = 0.65f + 0.35f * sin(time * 3f + b.seed)
            val signY = by + bh * 0.32f
            drawRoundRect(
                color = accent.copy(alpha = fog * 0.3f * pulse),
                topLeft = Offset(bx - bw * 0.12f, signY),
                size = Size(bw * 1.24f, bh * 0.12f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = accent.copy(alpha = fog * 0.9f * pulse),
                topLeft = Offset(bx - bw * 0.12f, signY),
                size = Size(bw * 1.24f, bh * 0.12f),
                cornerRadius = CornerRadius(4f, 4f),
                style = Stroke(width = 1.6f)
            )
        }
    }

    private fun DrawScope.drawNeonArch(
        z: Float,
        world: WorldTheme,
        w: Float,
        h: Float,
        horizonY: Float,
        fov: Float
    ) {
        val bl = project(-ROAD_HALF_WIDTH - 0.55f, 0f, z, w, h, horizonY, fov) ?: return
        val tl = project(-ROAD_HALF_WIDTH - 0.55f, 5.1f, z, w, h, horizonY, fov) ?: return
        val tr = project(ROAD_HALF_WIDTH + 0.55f, 5.1f, z, w, h, horizonY, fov) ?: return
        val br = project(ROAD_HALF_WIDTH + 0.55f, 0f, z, w, h, horizonY, fov) ?: return
        val alpha = (1f - z / 120f).coerceIn(0.08f, 0.72f)
        val stroke = (bl.scale * 0.08f).coerceIn(1.2f, 5.5f)
        drawLine(world.laneLine.copy(alpha = alpha * 0.4f), Offset(bl.sx, bl.sy), Offset(tl.sx, tl.sy), stroke * 2.2f)
        drawLine(world.laneLine.copy(alpha = alpha * 0.4f), Offset(tl.sx, tl.sy), Offset(tr.sx, tr.sy), stroke * 2.2f)
        drawLine(world.laneLine.copy(alpha = alpha * 0.4f), Offset(tr.sx, tr.sy), Offset(br.sx, br.sy), stroke * 2.2f)
        drawLine(world.laneLine.copy(alpha = alpha), Offset(bl.sx, bl.sy), Offset(tl.sx, tl.sy), stroke)
        drawLine(world.laneLine.copy(alpha = alpha), Offset(tl.sx, tl.sy), Offset(tr.sx, tr.sy), stroke)
        drawLine(world.laneLine.copy(alpha = alpha), Offset(tr.sx, tr.sy), Offset(br.sx, br.sy), stroke)
    }

    private fun DrawScope.drawBgVehicle(
        v: BgVehicle,
        world: WorldTheme,
        w: Float,
        h: Float,
        horizonY: Float,
        fov: Float
    ) {
        val wx = v.side * (ROAD_HALF_WIDTH + 1.35f)
        val p = project(wx, 1.15f, v.z, w, h, horizonY, fov) ?: return
        val sizeW = (p.scale * 0.9f).coerceAtLeast(4f)
        val sizeH = (p.scale * 0.36f).coerceAtLeast(2f)
        val c = if (v.isCyan) world.laneLine else world.edgeGlow
        val fog = (1f - v.z / 125f).coerceIn(0.15f, 0.85f)
        drawRoundRect(
            color = c.copy(alpha = fog * 0.8f),
            topLeft = Offset(p.sx - sizeW * 0.5f, p.sy - sizeH * 0.5f),
            size = Size(sizeW, sizeH),
            cornerRadius = CornerRadius(sizeH * 0.4f, sizeH * 0.4f)
        )
        drawCircle(
            color = Color.White.copy(alpha = fog),
            radius = (sizeH * 0.45f).coerceAtLeast(1.5f),
            center = Offset(p.sx, p.sy)
        )
    }

    private fun DrawScope.drawObstacle(
        obs: ActiveObstacle,
        world: WorldTheme,
        w: Float,
        h: Float,
        horizonY: Float,
        fov: Float,
        time: Float
    ) {
        val wx = obs.x * LANE_WORLD_WIDTH
        val fog = (1f - obs.z / 118f).coerceIn(0.25f, 1f)
        val halfW = 0.74f

        when (obs.type) {
            ObstacleType.EXPLOSIVE_CRATE, ObstacleType.ROADBLOCK, ObstacleType.ENERGY_WALL, ObstacleType.MOVING_BARRIER -> {
                val height = if (obs.type.isFullHeight) 2.25f else 1.35f
                val frontBL = project(wx - halfW, 0f, obs.z, w, h, horizonY, fov) ?: return
                val frontTR = project(wx + halfW, height, obs.z, w, h, horizonY, fov) ?: return
                val backTL = project(wx - halfW, height, obs.z + 1.0f, w, h, horizonY, fov)
                val backTR = project(wx + halfW, height, obs.z + 1.0f, w, h, horizonY, fov)

                val fw = frontTR.sx - frontBL.sx
                val fh = frontBL.sy - frontTR.sy
                val left = frontBL.sx
                val top = frontTR.sy

                val (faceColor, rimColor, topColor) = when (obs.type) {
                    ObstacleType.EXPLOSIVE_CRATE -> Triple(Color(0xFF9C0F21), Color(0xFFFF3855), Color(0xFFD92638))
                    ObstacleType.ROADBLOCK -> Triple(Color(0xFF233B6B), Color(0xFFFFB703), Color(0xFF3E63A8))
                    ObstacleType.ENERGY_WALL -> Triple(Color(0xFF5D13A8), Color(0xFFE066FF), Color(0xFF9D36FF))
                    else -> Triple(Color(0xFFB34100), Color(0xFFFFB703), Color(0xFFFF7300))
                }

                // Ground glow shadow
                drawOval(
                    color = rimColor.copy(alpha = 0.35f * fog),
                    topLeft = Offset(left - fw * 0.12f, frontBL.sy - fh * 0.10f),
                    size = Size(fw * 1.24f, fh * 0.28f)
                )

                // Top 3D face
                if (backTL != null && backTR != null) {
                    val topPath = Path().apply {
                        moveTo(left, top)
                        lineTo(left + fw, top)
                        lineTo(backTR.sx, backTR.sy)
                        lineTo(backTL.sx, backTL.sy)
                        close()
                    }
                    drawPath(topPath, topColor.copy(alpha = fog))
                }

                // Front 3D crate face
                drawRoundRect(
                    color = faceColor.copy(alpha = fog),
                    topLeft = Offset(left, top),
                    size = Size(fw, fh),
                    cornerRadius = CornerRadius(fw * 0.1f, fw * 0.1f)
                )
                drawRoundRect(
                    color = rimColor.copy(alpha = fog),
                    topLeft = Offset(left, top),
                    size = Size(fw, fh),
                    cornerRadius = CornerRadius(fw * 0.1f, fw * 0.1f),
                    style = Stroke(width = (frontBL.scale * 0.08f).coerceIn(1.5f, 5.5f))
                )

                // Iconic glowing X emblem (matching reference screenshot!)
                val pad = fw * 0.24f
                val stroke = (fw * 0.09f).coerceIn(2f, 8f)
                val xColor = if (obs.type == ObstacleType.ROADBLOCK) Color(0xFFFFD53D) else Color(0xFFFF8F9B)
                drawLine(xColor.copy(alpha = fog), Offset(left + pad, top + pad), Offset(left + fw - pad, top + fh - pad), stroke, StrokeCap.Round)
                drawLine(xColor.copy(alpha = fog), Offset(left + fw - pad, top + pad), Offset(left + pad, top + fh - pad), stroke, StrokeCap.Round)
            }

            ObstacleType.OVERHEAD_BARRIER, ObstacleType.LASER_GATE -> {
                val bottomY = 1.05f
                val topY = 2.65f
                val pBL = project(wx - halfW * 1.15f, bottomY, obs.z, w, h, horizonY, fov) ?: return
                val pTR = project(wx + halfW * 1.15f, topY, obs.z, w, h, horizonY, fov) ?: return
                val gL = project(wx - halfW * 1.15f, 0f, obs.z, w, h, horizonY, fov) ?: return
                val gR = project(wx + halfW * 1.15f, 0f, obs.z, w, h, horizonY, fov) ?: return

                val isLaser = obs.type == ObstacleType.LASER_GATE
                val accent = if (isLaser) Color(0xFFFF2266) else Color(0xFFFF9500)
                val barW = pTR.sx - pBL.sx
                val barH = pBL.sy - pTR.sy
                val pillarW = (barW * 0.12f).coerceIn(3f, 14f)

                // Support pillars
                drawRect(Color(0xFF1F2E4D).copy(alpha = fog), Offset(gL.sx - pillarW * 0.5f, pTR.sy), Size(pillarW, gL.sy - pTR.sy))
                drawRect(Color(0xFF1F2E4D).copy(alpha = fog), Offset(gR.sx - pillarW * 0.5f, pTR.sy), Size(pillarW, gR.sy - pTR.sy))

                // Overhead bar (slide under!)
                if (isLaser) {
                    val pulse = 0.7f + 0.3f * sin(time * 18f)
                    drawRect(accent.copy(alpha = 0.32f * fog * pulse), Offset(pBL.sx, pTR.sy), Size(barW, barH))
                    drawLine(accent.copy(alpha = fog), Offset(pBL.sx, pBL.sy - barH * 0.3f), Offset(pTR.sx, pBL.sy - barH * 0.3f), (barH * 0.18f).coerceIn(3f, 12f))
                    drawLine(Color.White.copy(alpha = fog), Offset(pBL.sx, pBL.sy - barH * 0.3f), Offset(pTR.sx, pBL.sy - barH * 0.3f), (barH * 0.06f).coerceIn(1.5f, 4f))
                } else {
                    drawRoundRect(Color(0xFF1A2947).copy(alpha = fog), Offset(pBL.sx, pTR.sy), Size(barW, barH * 0.75f), CornerRadius(6f, 6f))
                    drawRoundRect(accent.copy(alpha = fog), Offset(pBL.sx, pTR.sy), Size(barW, barH * 0.75f), CornerRadius(6f, 6f), style = Stroke(3f))
                    // Down-chevron slide hint
                    val midX = (pBL.sx + pTR.sx) * 0.5f
                    val midY = pTR.sy + barH * 0.42f
                    val ch = barH * 0.18f
                    drawLine(Color.White.copy(alpha = fog), Offset(midX - ch, midY - ch * 0.5f), Offset(midX, midY + ch * 0.5f), 3f, StrokeCap.Round)
                    drawLine(Color.White.copy(alpha = fog), Offset(midX + ch, midY - ch * 0.5f), Offset(midX, midY + ch * 0.5f), 3f, StrokeCap.Round)
                }
            }

            ObstacleType.ROTATING_BLADE -> {
                val c = project(wx, 0.7f, obs.z, w, h, horizonY, fov) ?: return
                val rad = (halfW * c.scale * 0.92f).coerceAtLeast(6f)
                rotate(degrees = obs.spinAngle, pivot = Offset(c.sx, c.sy)) {
                    for (k in 0 until 6) {
                        val a = k * 60f * PI.toFloat() / 180f
                        drawLine(
                            Color(0xFFFF3860).copy(alpha = fog),
                            Offset(c.sx, c.sy),
                            Offset(c.sx + cos(a) * rad, c.sy + sin(a) * rad),
                            (rad * 0.25f).coerceIn(2f, 10f),
                            StrokeCap.Round
                        )
                    }
                    drawCircle(Color(0xFF283754).copy(alpha = fog), rad * 0.52f, Offset(c.sx, c.sy))
                    drawCircle(Color(0xFFFFD53D).copy(alpha = fog), rad * 0.28f, Offset(c.sx, c.sy))
                }
            }

            ObstacleType.ELECTRIC_BARRIER -> {
                val pL = project(wx - halfW, 0.55f, obs.z, w, h, horizonY, fov) ?: return
                val pR = project(wx + halfW, 0.55f, obs.z, w, h, horizonY, fov) ?: return
                val gL = project(wx - halfW, 0f, obs.z, w, h, horizonY, fov) ?: return
                val gR = project(wx + halfW, 0f, obs.z, w, h, horizonY, fov) ?: return
                val glow = world.laneLine.copy(alpha = fog)
                drawLine(glow, Offset(gL.sx, gL.sy), Offset(pL.sx, pL.sy - (gL.sy - pL.sy) * 0.5f), 5f)
                drawLine(glow, Offset(gR.sx, gR.sy), Offset(pR.sx, pR.sy - (gR.sy - pR.sy) * 0.5f), 5f)
                val arcPath = Path().apply {
                    moveTo(pL.sx, pL.sy)
                    val segs = 5
                    for (i in 1..segs) {
                        val t = i.toFloat() / segs
                        val jitter = if (i < segs) sin(time * 35f + i * 7f) * (gL.sy - pL.sy) * 0.35f else 0f
                        lineTo(pL.sx + (pR.sx - pL.sx) * t, pL.sy + jitter)
                    }
                }
                drawPath(arcPath, Color(0xFF00FFFF).copy(alpha = fog), style = Stroke(width = 6f, cap = StrokeCap.Round))
                drawPath(arcPath, Color.White.copy(alpha = fog), style = Stroke(width = 2f, cap = StrokeCap.Round))
            }

            ObstacleType.ROAD_GAP -> {
                val fl = project(wx - halfW, 0.01f, obs.z, w, h, horizonY, fov) ?: return
                val fr = project(wx + halfW, 0.01f, obs.z, w, h, horizonY, fov) ?: return
                val bl = project(wx - halfW, 0.01f, obs.z + 2.6f, w, h, horizonY, fov) ?: return
                val br = project(wx + halfW, 0.01f, obs.z + 2.6f, w, h, horizonY, fov) ?: return
                val gapPath = Path().apply {
                    moveTo(bl.sx, bl.sy)
                    lineTo(br.sx, br.sy)
                    lineTo(fr.sx, fr.sy)
                    lineTo(fl.sx, fl.sy)
                    close()
                }
                drawPath(gapPath, Color(0xFF02040A))
                drawPath(gapPath, Color(0xFFFF4D00).copy(alpha = fog * 0.9f), style = Stroke(width = 4f))
            }
        }
    }

    private fun DrawScope.drawCoin(
        wx: Float,
        wy: Float,
        wz: Float,
        w: Float,
        h: Float,
        horizonY: Float,
        fov: Float,
        time: Float
    ) {
        val bob = sin(time * 5.2f + wz * 0.5f) * 0.10f
        val p = project(wx, wy + bob, wz, w, h, horizonY, fov) ?: return
        val rad = (p.scale * 0.34f).coerceIn(3f, 34f)
        val spinW = (abs(cos(time * 4.5f + wz * 0.35f)) * 0.72f + 0.28f) * rad
        val fog = (1f - wz / 118f).coerceIn(0.3f, 1f)

        // Warm gold halo
        drawCircle(
            color = Color(0xFFFFD53D).copy(alpha = 0.28f * fog),
            radius = rad * 1.45f,
            center = Offset(p.sx, p.sy)
        )
        drawOval(
            color = Color(0xFFFFA800).copy(alpha = fog),
            topLeft = Offset(p.sx - spinW, p.sy - rad),
            size = Size(spinW * 2f, rad * 2f)
        )
        drawOval(
            color = Color(0xFFFFEC6E).copy(alpha = fog),
            topLeft = Offset(p.sx - spinW * 0.78f, p.sy - rad * 0.78f),
            size = Size(spinW * 1.56f, rad * 1.56f)
        )
        // Inner vertical glint
        drawLine(
            color = Color.White.copy(alpha = 0.85f * fog),
            start = Offset(p.sx - spinW * 0.15f, p.sy - rad * 0.45f),
            end = Offset(p.sx - spinW * 0.15f, p.sy + rad * 0.45f),
            strokeWidth = (spinW * 0.22f).coerceIn(1f, 3.5f),
            cap = StrokeCap.Round
        )
    }

    private fun DrawScope.drawPowerUp(
        pu: ActivePowerUp,
        w: Float,
        h: Float,
        horizonY: Float,
        fov: Float,
        time: Float
    ) {
        val bob = sin(time * 4.5f + pu.z * 0.4f) * 0.18f
        val p = project(pu.x * LANE_WORLD_WIDTH, pu.y + bob, pu.z, w, h, horizonY, fov) ?: return
        val rad = (p.scale * 0.48f).coerceIn(5f, 44f)
        val c = pu.type.color
        val pulse = 1f + 0.14f * sin(time * 8f)
        drawCircle(c.copy(alpha = 0.30f), rad * 1.65f * pulse, Offset(p.sx, p.sy))
        drawCircle(c, rad, Offset(p.sx, p.sy))
        drawCircle(Color.White.copy(alpha = 0.9f), rad * 0.92f, Offset(p.sx, p.sy), style = Stroke(width = 3f))
        // Distinctive center glyph per power-up type
        when (pu.type) {
            PowerUpType.SHIELD -> drawCircle(Color.White, rad * 0.42f, Offset(p.sx, p.sy), style = Stroke(width = 3f))
            PowerUpType.DOUBLE_COINS -> drawRect(Color.White, Offset(p.sx - rad * 0.28f, p.sy - rad * 0.28f), Size(rad * 0.56f, rad * 0.56f))
            PowerUpType.MAGNET -> drawArc(Color.White, 180f, 180f, false, Offset(p.sx - rad * 0.35f, p.sy - rad * 0.35f), Size(rad * 0.7f, rad * 0.7f), style = Stroke(3.5f))
            else -> drawCircle(Color.White, rad * 0.28f, Offset(p.sx, p.sy))
        }
    }

    private fun DrawScope.drawPlayerCube(
        engine: GameEngine,
        skin: CubeSkin,
        w: Float,
        h: Float,
        horizonY: Float,
        fov: Float
    ) {
        val wx = engine.playerX * LANE_WORLD_WIDTH
        val wy = engine.playerY
        val wz = 0f

        val base = project(wx, 0f, wz, w, h, horizonY, fov) ?: return
        val bodyCenter = project(wx, wy + if (engine.isSliding) 0.42f else 0.74f, wz, w, h, horizonY, fov) ?: return

        val baseSize = (bodyCenter.scale * 1.05f).coerceIn(38f, 128f)
        val cubeW = if (engine.isSliding) baseSize * 1.16f else baseSize
        val cubeH = if (engine.isSliding) baseSize * 0.64f else baseSize

        // Animated rainbow color cycle for Rainbow / Cyber Legend skins
        val activeBody = if (skin.isRainbow) {
            Color.hsv((engine.elapsedTime * 110f) % 360f, 0.85f, 1f)
        } else skin.bodyColor
        val activeGlow = if (skin.isRainbow) {
            Color.hsv(((engine.elapsedTime * 110f) + 60f) % 360f, 0.9f, 1f)
        } else skin.glowColor

        // Dynamic running trail ribbon under cube
        val trailAlpha = if (PowerUpType.SPEED_BOOST in engine.activePowerUps) 0.85f else 0.58f
        val trailPath = Path().apply {
            moveTo(base.sx - cubeW * 0.36f, base.sy)
            lineTo(base.sx + cubeW * 0.36f, base.sy)
            lineTo(base.sx + cubeW * 0.52f, h)
            lineTo(base.sx - cubeW * 0.52f, h)
            close()
        }
        drawPath(
            path = trailPath,
            brush = Brush.verticalGradient(
                0f to activeGlow.copy(alpha = trailAlpha),
                0.6f to activeBody.copy(alpha = trailAlpha * 0.35f),
                1f to Color.Transparent
            )
        )

        // Ground shadow ellipse shrinks as cube jumps higher
        val shadowScale = (1f - wy * 0.25f).coerceIn(0.32f, 1f)
        drawOval(
            color = Color.Black.copy(alpha = 0.5f * shadowScale),
            topLeft = Offset(base.sx - cubeW * 0.58f * shadowScale, base.sy - cubeH * 0.14f),
            size = Size(cubeW * 1.16f * shadowScale, cubeH * 0.28f)
        )

        // Flicker gently when invulnerable
        if (engine.invulnTimer > 0f && ((engine.elapsedTime * 18f).toInt() % 2 == 0)) {
            drawCircle(activeGlow.copy(alpha = 0.28f), cubeW * 0.9f, Offset(bodyCenter.sx, bodyCenter.sy))
        }

        rotate(degrees = engine.leanAngle, pivot = Offset(bodyCenter.sx, bodyCenter.sy)) {
            val stride = sin(engine.runPhase)
            val left = bodyCenter.sx - cubeW * 0.5f
            val top = bodyCenter.sy - cubeH * 0.5f

            // Running legs (behind cube)
            val legW = cubeW * 0.22f
            val legH = cubeH * 0.26f
            val legOffset = if (engine.playerY > 0.1f) cubeH * 0.12f else stride * cubeH * 0.14f
            drawRoundRect(skin.sideColor, Offset(left + cubeW * 0.18f, top + cubeH * 0.88f + legOffset), Size(legW, legH), CornerRadius(8f, 8f))
            drawRoundRect(skin.sideColor, Offset(left + cubeW * 0.60f, top + cubeH * 0.88f - legOffset), Size(legW, legH), CornerRadius(8f, 8f))

            // Side arms
            val armW = cubeW * 0.17f
            val armH = cubeH * 0.34f
            val armSwing = stride * cubeH * 0.12f
            drawRoundRect(activeBody, Offset(left - armW * 0.72f, top + cubeH * 0.32f - armSwing), Size(armW, armH), CornerRadius(8f, 8f))
            drawRoundRect(activeBody, Offset(left + cubeW - armW * 0.28f, top + cubeH * 0.32f + armSwing), Size(armW, armH), CornerRadius(8f, 8f))

            // Outer neon halo
            drawRoundRect(
                color = activeGlow.copy(alpha = 0.36f),
                topLeft = Offset(left - 10f, top - 10f),
                size = Size(cubeW + 20f, cubeH + 20f),
                cornerRadius = CornerRadius(cubeW * 0.24f, cubeW * 0.24f)
            )

            // 3D top bevel lip (gives crisp 3/4 cube perspective from rear camera!)
            val depth = cubeH * 0.20f
            val topFace = Path().apply {
                moveTo(left + cubeW * 0.08f, top)
                lineTo(left + cubeW * 0.92f, top)
                lineTo(left + cubeW * 0.82f, top - depth)
                lineTo(left + cubeW * 0.18f, top - depth)
                close()
            }
            drawPath(topFace, skin.topColor)
            drawPath(topFace, activeGlow.copy(alpha = 0.8f), style = Stroke(width = 2.5f))

            // Main rounded cube body
            drawRoundRect(
                brush = Brush.verticalGradient(
                    0f to skin.topColor.copy(alpha = 0.92f),
                    0.35f to activeBody,
                    1f to skin.sideColor
                ),
                topLeft = Offset(left, top),
                size = Size(cubeW, cubeH),
                cornerRadius = CornerRadius(cubeW * 0.18f, cubeW * 0.18f)
            )
            // Glowing neon bevel border
            drawRoundRect(
                color = activeGlow,
                topLeft = Offset(left, top),
                size = Size(cubeW, cubeH),
                cornerRadius = CornerRadius(cubeW * 0.18f, cubeW * 0.18f),
                style = Stroke(width = 4.2f)
            )

            // Rear thruster glow panel (fits rear chase camera while showing expressive silhouette!)
            val panelW = cubeW * 0.56f
            val panelH = cubeH * 0.34f
            val panelX = bodyCenter.sx - panelW * 0.5f
            val panelY = bodyCenter.sy - panelH * 0.45f
            drawRoundRect(
                color = Color(0xFF040D24).copy(alpha = 0.72f),
                topLeft = Offset(panelX, panelY),
                size = Size(panelW, panelH),
                cornerRadius = CornerRadius(panelH * 0.32f, panelH * 0.32f)
            )
            // Dual glowing thruster bars
            val barPulse = 0.75f + 0.25f * sin(engine.elapsedTime * 14f)
            drawRoundRect(
                color = skin.eyeColor.copy(alpha = barPulse),
                topLeft = Offset(panelX + panelW * 0.12f, panelY + panelH * 0.26f),
                size = Size(panelW * 0.30f, panelH * 0.48f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = skin.eyeColor.copy(alpha = barPulse),
                topLeft = Offset(panelX + panelW * 0.58f, panelY + panelH * 0.26f),
                size = Size(panelW * 0.30f, panelH * 0.48f),
                cornerRadius = CornerRadius(6f, 6f)
            )
        }

        // Active Power-Up Auras
        if (PowerUpType.SHIELD in engine.activePowerUps) {
            drawCircle(
                color = Color(0xFF00E5FF).copy(alpha = 0.22f),
                radius = baseSize * 0.85f,
                center = Offset(bodyCenter.sx, bodyCenter.sy)
            )
            drawCircle(
                color = Color(0xFF00E5FF).copy(alpha = 0.9f),
                radius = baseSize * 0.85f,
                center = Offset(bodyCenter.sx, bodyCenter.sy),
                style = Stroke(width = 4f)
            )
        }
        if (PowerUpType.MAGNET in engine.activePowerUps) {
            val r = baseSize * (0.72f + (engine.elapsedTime * 1.6f % 0.45f))
            drawCircle(
                color = Color(0xFFFF4D6D).copy(alpha = 0.65f),
                radius = r,
                center = Offset(bodyCenter.sx, bodyCenter.sy),
                style = Stroke(width = 3f)
            )
        }
        if (PowerUpType.INVINCIBILITY in engine.activePowerUps) {
            val rainbow = Color.hsv((engine.elapsedTime * 280f) % 360f, 0.9f, 1f)
            drawCircle(
                color = rainbow.copy(alpha = 0.78f),
                radius = baseSize * 0.92f,
                center = Offset(bodyCenter.sx, bodyCenter.sy),
                style = Stroke(width = 5f)
            )
        }
    }
}
