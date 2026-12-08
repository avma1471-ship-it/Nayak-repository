package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import com.example.engine.SimulationResult
import com.example.model.VesselType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LabVesselCanvas(
    vesselType: VesselType,
    simulation: SimulationResult,
    isBurnerOn: Boolean,
    burnerIntensity: Float,
    isIceBathOn: Boolean,
    isStirring: Boolean,
    isElectrolysisOn: Boolean,
    isFlameTestLoopActive: Boolean,
    phStripResultPh: Double?,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "lab_anim")
    val animPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    val flicker by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 280, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flicker"
    )

    val fillRatioRaw = if (simulation.totalLiquidMl <= 0.1 && simulation.totalSolidGrams <= 0.05) {
        0f
    } else {
        val effectiveVol = simulation.totalLiquidMl + simulation.totalSolidGrams * 2.5
        (effectiveVol / vesselType.capacityMl).toFloat().coerceIn(0.12f, 0.88f)
    }

    val animatedFill by animateFloatAsState(
        targetValue = fillRatioRaw,
        animationSpec = tween(durationMillis = 500),
        label = "fill"
    )
    val animatedSolutionColor by animateColorAsState(
        targetValue = if (simulation.solutionColor == Color.Transparent) {
            Color(0xFF80DEEA)
        } else {
            simulation.solutionColor
        },
        animationSpec = tween(durationMillis = 550),
        label = "solColor"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas
        val centerX = w * 0.5f

        val benchTopY = h * 0.84f
        val glassBottomY = if (isBurnerOn) h * 0.72f else h * 0.80f
        val glassTopY = h * 0.18f
        val glassHeight = glassBottomY - glassTopY

        // 1. Bench Surface Shadow / Glow
        drawLine(
            color = if (isDarkTheme) Color(0xFF284257) else Color(0xFFB0C4D4),
            start = Offset(w * 0.08f, benchTopY),
            end = Offset(w * 0.92f, benchTopY),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )

        // 2. Ice Bath Basin
        if (isIceBathOn) {
            val bathW = w * 0.56f
            val bathRectLeft = centerX - bathW / 2f
            val bathTop = glassBottomY - glassHeight * 0.34f
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0x88B2EBF2), Color(0xAA4DD0E1))
                ),
                topLeft = Offset(bathRectLeft, bathTop),
                size = Size(bathW, benchTopY - bathTop),
                cornerRadius = CornerRadius(18f, 18f)
            )
            drawRoundRect(
                color = Color(0xFF80DEEA),
                topLeft = Offset(bathRectLeft, bathTop),
                size = Size(bathW, benchTopY - bathTop),
                cornerRadius = CornerRadius(18f, 18f),
                style = Stroke(width = 2.5f)
            )
            // Ice cubes floating in bath
            for (i in 0..4) {
                val cubeX = bathRectLeft + 24f + i * (bathW - 48f) / 4f
                val cubeY = bathTop + 10f + (i % 2) * 14f
                drawRoundRect(
                    color = Color(0xCCE0F7FA),
                    topLeft = Offset(cubeX - 11f, cubeY),
                    size = Size(22f, 16f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
        }

        // 3. Bunsen Burner & Flame
        if (isBurnerOn) {
            drawBunsenBurner(
                centerX = centerX,
                benchTopY = benchTopY,
                glassBottomY = glassBottomY,
                burnerIntensity = burnerIntensity,
                flicker = flicker,
                flameOverrideColor = if (isFlameTestLoopActive) simulation.flameTestColor else null
            )
            // Tripod ring support lines
            drawLine(
                color = Color(0xFF607D8B),
                start = Offset(centerX - w * 0.22f, glassBottomY + 2f),
                end = Offset(centerX + w * 0.22f, glassBottomY + 2f),
                strokeWidth = 4f
            )
        }

        // 4. Build Vessel Path
        val vesselPath = buildVesselPath(vesselType, centerX, glassTopY, glassBottomY, w)
        val isPorcelain = vesselType == VesselType.CRUCIBLE_50 || vesselType == VesselType.EVAPORATING_DISH_100

        // 5. Draw Vapor / Steam Plumes above mouth
        if (simulation.vaporColor != null && animatedFill > 0.05f) {
            for (i in 0..5) {
                val p = (animPhase + i * 0.16f) % 1f
                val vx = centerX + sin(p * 2 * PI + i).toFloat() * 18f
                val vy = glassTopY - 8f - p * 46f
                val radius = 10f + p * 18f
                drawCircle(
                    color = simulation.vaporColor.copy(alpha = (1f - p) * 0.48f),
                    radius = radius,
                    center = Offset(vx, vy)
                )
            }
        }

        // 6. Clipped Liquid, Precipitates, Bubbles, Stir Bar, Electrodes
        clipPath(vesselPath) {
            if (isPorcelain) {
                drawRect(
                    color = Color(0xFFE6ECEF),
                    topLeft = Offset(0f, glassTopY),
                    size = Size(w, glassHeight)
                )
            }

            if (animatedFill > 0.01f) {
                val liquidTopY = glassBottomY - glassHeight * animatedFill
                val liquidPath = Path().apply {
                    moveTo(0f, glassBottomY + 20f)
                    lineTo(0f, liquidTopY)
                    val steps = 24
                    val stepW = w / steps
                    for (s in 0..steps) {
                        val x = s * stepW
                        val waveAmp = if (isStirring) 6.5f else if (simulation.gasBubbleRate > 0.4f) 3.5f else 1.5f
                        val waveOffset = sin((s.toFloat() / steps) * 4f * PI + animPhase * 2f * PI).toFloat() * waveAmp
                        val vortexDip = if (isStirring) {
                            val distFromCenter = kotlin.math.abs(x - centerX) / (w * 0.25f)
                            (1f - distFromCenter.coerceIn(0f, 1f)) * 12f
                        } else 0f
                        lineTo(x, liquidTopY + waveOffset + vortexDip)
                    }
                    lineTo(w, glassBottomY + 20f)
                    close()
                }

                drawPath(
                    path = liquidPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            animatedSolutionColor.copy(alpha = simulation.solutionOpacity),
                            animatedSolutionColor.copy(alpha = (simulation.solutionOpacity + 0.18f).coerceAtMost(0.95f))
                        ),
                        startY = liquidTopY,
                        endY = glassBottomY
                    )
                )

                // Meniscus rim highlight
                drawLine(
                    color = Color.White.copy(alpha = 0.42f),
                    start = Offset(0f, liquidTopY),
                    end = Offset(w, liquidTopY),
                    strokeWidth = 2.5f
                )

                // Precipitate / solid particles at bottom
                if (simulation.precipitateColor != null && simulation.precipitateAmount > 0f) {
                    val bedHeight = (glassHeight * 0.12f * simulation.precipitateAmount).coerceAtLeast(10f)
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                simulation.precipitateColor.copy(alpha = 0.55f),
                                simulation.precipitateColor.copy(alpha = 0.95f)
                            ),
                            startY = glassBottomY - bedHeight,
                            endY = glassBottomY
                        ),
                        topLeft = Offset(0f, glassBottomY - bedHeight),
                        size = Size(w, bedHeight + 6f)
                    )
                    // Floating settling precipitate crystals
                    for (i in 0..16) {
                        val px = centerX + sin(i * 1.9f + animPhase * 2f * PI).toFloat() * (w * 0.18f)
                        val pyOffset = ((animPhase + i * 0.13f) % 1f) * (glassBottomY - liquidTopY)
                        val py = liquidTopY + pyOffset
                        drawCircle(
                            color = simulation.precipitateColor.copy(alpha = 0.85f),
                            radius = 2.5f + (i % 3) * 1.1f,
                            center = Offset(px, py)
                        )
                    }
                }

                // Gas effervescence bubbles
                if (simulation.gasBubbleRate > 0.05f) {
                    val bubbleCount = (18 * simulation.gasBubbleRate).toInt().coerceAtLeast(4)
                    for (i in 0 until bubbleCount) {
                        val p = (animPhase + i * (1f / bubbleCount)) % 1f
                        val bx = centerX + sin(i * 2.7f) * (w * 0.14f) + cos(p * 6f + i) * 5f
                        val by = glassBottomY - 8f - p * (glassBottomY - liquidTopY)
                        drawCircle(
                            color = Color.White.copy(alpha = (1f - p * 0.4f) * 0.72f),
                            radius = 2.5f + (i % 4) * 1.4f,
                            center = Offset(bx, by)
                        )
                    }
                }

                // Magnetic Stir Bar spinning at bottom
                if (isStirring) {
                    val barHalf = 14f * kotlin.math.abs(cos(animPhase * 4f * PI)).toFloat().coerceAtLeast(0.25f)
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(centerX - barHalf, glassBottomY - 12f),
                        size = Size(barHalf * 2f, 7f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }

                // Exothermic Sparks / Flash
                if (simulation.sparkColor != null) {
                    for (i in 0..6) {
                        val sp = (animPhase * 1.5f + i * 0.17f) % 1f
                        val sx = centerX + cos(i * 1.3f + sp * 4f) * (w * 0.13f) * sp
                        val sy = liquidTopY - sp * 28f
                        drawCircle(
                            color = simulation.sparkColor.copy(alpha = (1f - sp)),
                            radius = 4.5f * (1f - sp * 0.5f),
                            center = Offset(sx, sy)
                        )
                    }
                }
            }
        }

        // 7. Electrolysis Electrodes
        if (isElectrolysisOn) {
            val leftEx = centerX - w * 0.06f
            val rightEx = centerX + w * 0.06f
            val rodBottom = glassBottomY - glassHeight * 0.16f
            val rodTop = glassTopY - 22f
            drawLine(Color(0xFF455A64), Offset(leftEx, rodTop), Offset(leftEx, rodBottom), strokeWidth = 6f, cap = StrokeCap.Round)
            drawLine(Color(0xFF37474F), Offset(rightEx, rodTop), Offset(rightEx, rodBottom), strokeWidth = 6f, cap = StrokeCap.Round)
            // Red (+) and Black (-) terminal caps
            drawCircle(Color(0xFF212121), radius = 6f, center = Offset(leftEx, rodTop))
            drawCircle(Color(0xFFFF5252), radius = 6f, center = Offset(rightEx, rodTop))
        }

        // 8. Dipped pH Indicator Strip
        if (phStripResultPh != null) {
            val stripColor = phToStripColor(phStripResultPh)
            val stripX = centerX + w * 0.09f
            drawRoundRect(
                color = Color(0xFFFFF8E1),
                topLeft = Offset(stripX, glassTopY - 16f),
                size = Size(12f, glassHeight * 0.45f),
                cornerRadius = CornerRadius(3f, 3f)
            )
            drawRoundRect(
                color = stripColor,
                topLeft = Offset(stripX, glassTopY + glassHeight * 0.14f),
                size = Size(12f, glassHeight * 0.15f),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }

        // 9. Flame Test Nichrome Wire Loop
        if (isFlameTestLoopActive && isBurnerOn) {
            val loopY = glassBottomY + (benchTopY - glassBottomY) * 0.48f
            drawLine(
                color = Color(0xFFB0BEC5),
                start = Offset(centerX + w * 0.25f, loopY + 8f),
                end = Offset(centerX + 8f, loopY),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = Color(0xFFCFD8DC),
                radius = 7f,
                center = Offset(centerX, loopY),
                style = Stroke(width = 2.5f)
            )
        }

        // 10. Glass Vessel Outline, Specular Highlight & Graduations
        val strokeColor = when {
            isPorcelain -> Color(0xFF90A4AE)
            isDarkTheme -> Color(0xCC90CAF9)
            else -> Color(0xFF3B6E8C)
        }
        drawPath(
            path = vesselPath,
            color = strokeColor,
            style = Stroke(width = 4.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        if (!isPorcelain) {
            // Graduation tick marks
            val tickX = centerX - w * 0.05f
            for (t in 1..4) {
                val ty = glassBottomY - (glassHeight * 0.18f * t)
                drawLine(
                    color = strokeColor.copy(alpha = 0.55f),
                    start = Offset(tickX - 10f, ty),
                    end = Offset(tickX + 10f, ty),
                    strokeWidth = 2f,
                    cap = StrokeCap.Round
                )
            }
            // Glass vertical sheen
            drawLine(
                color = Color.White.copy(alpha = if (isDarkTheme) 0.24f else 0.50f),
                start = Offset(centerX - w * 0.12f, glassTopY + glassHeight * 0.22f),
                end = Offset(centerX - w * 0.12f, glassBottomY - glassHeight * 0.12f),
                strokeWidth = 5f,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.cornerPathEffect(8f)
            )
        }
    }
}

private fun DrawScope.drawBunsenBurner(
    centerX: Float,
    benchTopY: Float,
    glassBottomY: Float,
    burnerIntensity: Float,
    flicker: Float,
    flameOverrideColor: Color?
) {
    val gap = benchTopY - glassBottomY
    val nozzleTop = benchTopY - gap * 0.34f
    // Base + barrel
    drawRoundRect(
        color = Color(0xFF455A64),
        topLeft = Offset(centerX - 28f, benchTopY - 10f),
        size = Size(56f, 10f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRect(
        color = Color(0xFF78909C),
        topLeft = Offset(centerX - 8f, nozzleTop),
        size = Size(16f, benchTopY - 10f - nozzleTop)
    )

    val flameH = (gap * 0.68f * (0.55f + 0.45f * burnerIntensity) * flicker).coerceAtMost(gap * 0.95f)
    val outerColor = flameOverrideColor ?: Color(0xFF2979FF)
    val innerColor = flameOverrideColor?.copy(alpha = 0.9f) ?: Color(0xFF80D8FF)

    val outerFlame = Path().apply {
        moveTo(centerX - 14f, nozzleTop)
        quadraticTo(centerX - 18f, nozzleTop - flameH * 0.55f, centerX, nozzleTop - flameH)
        quadraticTo(centerX + 18f, nozzleTop - flameH * 0.55f, centerX + 14f, nozzleTop)
        close()
    }
    drawPath(
        path = outerFlame,
        brush = Brush.verticalGradient(
            colors = listOf(outerColor.copy(alpha = 0.95f), outerColor.copy(alpha = 0.5f)),
            startY = nozzleTop - flameH,
            endY = nozzleTop
        )
    )

    val innerCone = Path().apply {
        val ih = flameH * 0.52f
        moveTo(centerX - 7f, nozzleTop)
        quadraticTo(centerX - 8f, nozzleTop - ih * 0.55f, centerX, nozzleTop - ih)
        quadraticTo(centerX + 8f, nozzleTop - ih * 0.55f, centerX + 7f, nozzleTop)
        close()
    }
    drawPath(
        path = innerCone,
        color = innerColor
    )
}

private fun buildVesselPath(
    type: VesselType,
    cx: Float,
    topY: Float,
    bottomY: Float,
    canvasW: Float
): Path {
    val h = bottomY - topY
    return Path().apply {
        when (type) {
            VesselType.BEAKER_250 -> {
                val halfW = canvasW * 0.21f
                moveTo(cx - halfW - 10f, topY)
                lineTo(cx - halfW, topY + 14f)
                lineTo(cx - halfW, bottomY - 18f)
                quadraticTo(cx - halfW, bottomY, cx - halfW + 18f, bottomY)
                lineTo(cx + halfW - 18f, bottomY)
                quadraticTo(cx + halfW, bottomY, cx + halfW, bottomY - 18f)
                lineTo(cx + halfW, topY + 14f)
                lineTo(cx + halfW + 10f, topY)
            }
            VesselType.ERLENMEYER_250 -> {
                val neckW = canvasW * 0.08f
                val baseW = canvasW * 0.24f
                val shoulderY = topY + h * 0.28f
                moveTo(cx - neckW - 8f, topY)
                lineTo(cx - neckW, topY + 12f)
                lineTo(cx - neckW, shoulderY)
                lineTo(cx - baseW, bottomY - 16f)
                quadraticTo(cx - baseW - 2f, bottomY, cx - baseW + 18f, bottomY)
                lineTo(cx + baseW - 18f, bottomY)
                quadraticTo(cx + baseW + 2f, bottomY, cx + baseW, bottomY - 16f)
                lineTo(cx + neckW, shoulderY)
                lineTo(cx + neckW, topY + 12f)
                lineTo(cx + neckW + 8f, topY)
            }
            VesselType.TEST_TUBE_50 -> {
                val halfW = canvasW * 0.085f
                moveTo(cx - halfW - 8f, topY)
                lineTo(cx - halfW, topY + 10f)
                lineTo(cx - halfW, bottomY - halfW)
                quadraticTo(cx - halfW, bottomY, cx, bottomY)
                quadraticTo(cx + halfW, bottomY, cx + halfW, bottomY - halfW)
                lineTo(cx + halfW, topY + 10f)
                lineTo(cx + halfW + 8f, topY)
            }
            VesselType.ROUND_BOTTOM_500 -> {
                val neckW = canvasW * 0.075f
                val bulbR = canvasW * 0.23f
                val neckEndY = topY + h * 0.28f
                moveTo(cx - neckW - 7f, topY)
                lineTo(cx - neckW, topY + 10f)
                lineTo(cx - neckW, neckEndY)
                cubicTo(cx - bulbR * 1.15f, neckEndY + h * 0.14f, cx - bulbR * 1.15f, bottomY, cx, bottomY)
                cubicTo(cx + bulbR * 1.15f, bottomY, cx + bulbR * 1.15f, neckEndY + h * 0.14f, cx + neckW, neckEndY)
                lineTo(cx + neckW, topY + 10f)
                lineTo(cx + neckW + 7f, topY)
            }
            VesselType.GRADUATED_CYLINDER_100 -> {
                val halfW = canvasW * 0.105f
                moveTo(cx - halfW - 8f, topY)
                lineTo(cx - halfW, topY + 10f)
                lineTo(cx - halfW, bottomY - 10f)
                lineTo(cx - halfW - 18f, bottomY)
                lineTo(cx + halfW + 18f, bottomY)
                lineTo(cx + halfW, bottomY - 10f)
                lineTo(cx + halfW, topY + 10f)
                lineTo(cx + halfW + 8f, topY)
            }
            VesselType.CRUCIBLE_50 -> {
                val topW = canvasW * 0.18f
                val botW = canvasW * 0.11f
                val startY = topY + h * 0.34f
                moveTo(cx - topW, startY)
                lineTo(cx - botW, bottomY - 8f)
                quadraticTo(cx - botW, bottomY, cx - botW + 10f, bottomY)
                lineTo(cx + botW - 10f, bottomY)
                quadraticTo(cx + botW, bottomY, cx + botW, bottomY - 8f)
                lineTo(cx + topW, startY)
                close()
            }
            VesselType.EVAPORATING_DISH_100 -> {
                val halfW = canvasW * 0.27f
                val startY = topY + h * 0.50f
                moveTo(cx - halfW, startY)
                quadraticTo(cx - halfW * 0.85f, bottomY, cx, bottomY)
                quadraticTo(cx + halfW * 0.85f, bottomY, cx + halfW, startY)
                close()
            }
            VesselType.VOLUMETRIC_FLASK_250 -> {
                val neckW = canvasW * 0.055f
                val baseW = canvasW * 0.22f
                val neckEndY = topY + h * 0.42f
                moveTo(cx - neckW - 6f, topY)
                lineTo(cx - neckW, topY + 8f)
                lineTo(cx - neckW, neckEndY)
                cubicTo(cx - baseW * 1.1f, neckEndY + h * 0.12f, cx - baseW, bottomY - 12f, cx - baseW + 24f, bottomY)
                lineTo(cx + baseW - 24f, bottomY)
                cubicTo(cx + baseW, bottomY - 12f, cx + baseW * 1.1f, neckEndY + h * 0.12f, cx + neckW, neckEndY)
                lineTo(cx + neckW, topY + 8f)
                lineTo(cx + neckW + 6f, topY)
            }
        }
    }
}

fun phToStripColor(ph: Double): Color {
    return when {
        ph < 2.0 -> Color(0xFFFF1744)
        ph < 4.0 -> Color(0xFFFF6D00)
        ph < 5.5 -> Color(0xFFFFB300)
        ph < 6.8 -> Color(0xFFCDDC39)
        ph < 7.6 -> Color(0xFF00C853)
        ph < 9.0 -> Color(0xFF00B0FF)
        ph < 11.0 -> Color(0xFF2962FF)
        else -> Color(0xFF7B1FA2)
    }
}
