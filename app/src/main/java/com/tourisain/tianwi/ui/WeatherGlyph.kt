package com.tourisain.tianwi.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tourisain.tianwi.data.WeatherCodes
import com.tourisain.tianwi.data.WeatherKind
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Thin, drawn weather marks. Geometry lives in a 24 x 24 space, but the stroke
 * width stays in dp, so the same mark can be a 22 dp glyph or a 200 dp engraving.
 */
@Composable
fun WeatherGlyph(
    code: Int,
    isDay: Boolean,
    modifier: Modifier = Modifier,
    glyphSize: Dp = 24.dp,
    color: Color = Ink,
    strokeWidth: Dp = 1.15.dp,
    alpha: Float = 1f
) {
    Canvas(modifier.size(glyphSize)) {
        drawWeather(
            kind = WeatherCodes.kind(code),
            isDay = isDay,
            s = size.minDimension,
            color = color.copy(alpha = color.alpha * alpha),
            stroke = strokeWidth.toPx(),
            motion = StillMotion
        )
    }
}

@Composable
fun WeatherGlyph(
    kind: WeatherKind,
    isDay: Boolean,
    modifier: Modifier = Modifier,
    glyphSize: Dp = 24.dp,
    color: Color = Ink,
    strokeWidth: Dp = 1.15.dp,
    alpha: Float = 1f
) {
    Canvas(modifier.size(glyphSize)) {
        drawWeather(
            kind = kind,
            isDay = isDay,
            s = size.minDimension,
            color = color.copy(alpha = color.alpha * alpha),
            stroke = strokeWidth.toPx(),
            motion = StillMotion
        )
    }
}

/**
 * The large weather engraving beside the temperature. It is the only moving
 * illustration in the interface: the sun turns, clouds drift, rain and snow
 * fall, stars breathe, and a storm bolt flickers. Motion is slow and small,
 * so the page still reads as a still life.
 */
@Composable
fun AnimatedWeatherGlyph(
    code: Int,
    isDay: Boolean,
    modifier: Modifier = Modifier,
    glyphSize: Dp = 200.dp,
    color: Color = Ink,
    strokeWidth: Dp = 1.1.dp,
    alpha: Float = 0.16f
) {
    val motion = rememberWeatherMotion()
    Canvas(modifier.size(glyphSize)) {
        val s = size.minDimension
        val tint = color.copy(alpha = color.alpha * alpha)
        val center = Offset(s / 2f, s / 2f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(tint.copy(alpha = 0.055f), Color.Transparent),
                center = center,
                radius = s * 0.52f
            ),
            radius = s * 0.52f,
            center = center
        )
        drawWeather(
            kind = WeatherCodes.kind(code),
            isDay = isDay,
            s = s,
            color = tint,
            stroke = strokeWidth.toPx(),
            motion = motion
        )
    }
}

private data class WeatherMotion(
    val rayRotation: Float = 0f,
    val cloudX: Float = 0f,
    val cloudY: Float = 0f,
    val precip: Float = 0f,
    val twinkle: Float = 1f,
    val breath: Float = 1f,
    val flash: Float = 0f
)

private val StillMotion = WeatherMotion()

@Composable
private fun rememberWeatherMotion(): WeatherMotion {
    val transition = rememberInfiniteTransition(label = "weatherMotion")

    val rayRotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(80_000, easing = LinearEasing)
        ),
        label = "rayRotation"
    )
    val cloudX by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(9_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cloudX"
    )
    val cloudY by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(7_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cloudY"
    )
    val precip by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2_600, easing = LinearEasing)
        ),
        label = "precip"
    )
    val twinkle by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2_600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "twinkle"
    )
    val breath by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(5_200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )
    val flash by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 7_600
                0f at 0
                0f at 6_900
                1f at 7_050
                0.12f at 7_120
                0.7f at 7_190
                0f at 7_300
                0f at 7_600
            }
        ),
        label = "flash"
    )

    return WeatherMotion(
        rayRotation = rayRotation,
        cloudX = cloudX,
        cloudY = cloudY,
        precip = precip,
        twinkle = twinkle,
        breath = breath,
        flash = flash
    )
}

private fun DrawScope.drawWeather(
    kind: WeatherKind,
    isDay: Boolean,
    s: Float,
    color: Color,
    stroke: Float,
    motion: WeatherMotion
) {
    val driftX = motion.cloudX * 0.018f
    val driftY = motion.cloudY * 0.008f

    when (kind) {
        WeatherKind.CLEAR -> if (isDay) {
            drawSun(
                s = s,
                cx = 0.5f,
                cy = 0.5f,
                radius = 0.17f,
                color = color,
                stroke = stroke,
                rotation = motion.rayRotation,
                breath = motion.breath
            )
        } else {
            drawMoon(
                s = s,
                color = color,
                stroke = stroke,
                twinkle = motion.twinkle,
                breath = motion.breath,
                dy = motion.cloudY * 0.004f
            )
        }

        WeatherKind.PARTLY -> if (isDay) {
            drawSun(
                s = s,
                cx = 0.31f,
                cy = 0.30f,
                radius = 0.105f,
                color = color,
                stroke = stroke,
                rays = listOf(180f, 225f, 270f, 315f, 0f),
                rotation = 0f,
                breath = motion.breath
            )
            drawCloud(
                s = s,
                scale = 0.79f,
                dx = 0.17f,
                dy = 0.16f,
                color = color,
                stroke = stroke,
                driftX = driftX,
                driftY = driftY
            )
        } else {
            drawMoon(
                s = s,
                color = color,
                stroke = stroke,
                scale = 0.62f,
                dx = -0.14f,
                dy = -0.16f + motion.cloudY * 0.004f,
                twinkle = motion.twinkle,
                breath = motion.breath
            )
            drawCloud(
                s = s,
                scale = 0.79f,
                dx = 0.17f,
                dy = 0.16f,
                color = color,
                stroke = stroke,
                driftX = driftX,
                driftY = driftY
            )
        }

        WeatherKind.CLOUDY -> {
            drawCloud(
                s = s,
                scale = 0.78f,
                dx = 0.12f,
                dy = -0.06f,
                color = color.copy(alpha = color.alpha * 0.42f),
                stroke = stroke,
                driftX = -driftX,
                driftY = -driftY
            )
            drawCloud(
                s = s,
                scale = 0.90f,
                dx = 0.01f,
                dy = 0.10f,
                color = color,
                stroke = stroke,
                driftX = driftX,
                driftY = driftY
            )
        }

        WeatherKind.FOG -> drawFog(
            s = s,
            color = color,
            stroke = stroke,
            driftX = motion.cloudX * 0.025f,
            shimmer = motion.twinkle
        )

        WeatherKind.DRIZZLE -> {
            drawCloud(
                s = s,
                scale = 0.90f,
                dx = 0.01f,
                dy = -0.06f,
                color = color,
                stroke = stroke,
                driftX = driftX,
                driftY = driftY
            )
            drawDrizzle(s, color, stroke, motion.precip)
        }

        WeatherKind.RAIN -> {
            drawCloud(
                s = s,
                scale = 0.90f,
                dx = 0.01f,
                dy = -0.06f,
                color = color,
                stroke = stroke,
                driftX = driftX,
                driftY = driftY
            )
            drawRain(s, color, stroke, motion.precip)
        }

        WeatherKind.SNOW -> {
            drawCloud(
                s = s,
                scale = 0.90f,
                dx = 0.01f,
                dy = -0.09f,
                color = color,
                stroke = stroke,
                driftX = driftX,
                driftY = driftY
            )
            drawSnow(s, color, stroke, motion.precip)
        }

        WeatherKind.STORM -> {
            drawCloud(
                s = s,
                scale = 0.90f,
                dx = 0.01f,
                dy = -0.08f,
                color = color,
                stroke = stroke,
                driftX = driftX,
                driftY = driftY
            )
            val bolt = Path().apply {
                moveTo(s * 0.55f, s * 0.72f)
                lineTo(s * 0.42f, s * 0.88f)
                lineTo(s * 0.51f, s * 0.88f)
                lineTo(s * 0.45f, s * 0.99f)
                lineTo(s * 0.61f, s * 0.82f)
                lineTo(s * 0.52f, s * 0.82f)
                close()
            }
            if (motion.flash > 0.02f) {
                drawPath(
                    path = bolt,
                    color = color.copy(alpha = color.alpha * 0.22f * motion.flash),
                    style = Stroke(width = stroke * 4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
            drawPath(
                path = bolt,
                color = color.copy(alpha = color.alpha * (0.6f + 0.4f * motion.flash)),
                style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

private fun DrawScope.drawSun(
    s: Float,
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color,
    stroke: Float,
    rays: List<Float> = listOf(0f, 45f, 90f, 135f, 180f, 225f, 270f, 315f),
    rotation: Float = 0f,
    breath: Float = 1f
) {
    drawCircle(
        color = color,
        radius = radius * s * breath,
        center = Offset(cx * s, cy * s),
        style = Stroke(width = stroke)
    )
    val inner = radius + 0.09f
    val outer = radius + 0.19f
    rays.forEach { degrees ->
        val radians = Math.toRadians((degrees + rotation).toDouble())
        val dx = cos(radians).toFloat()
        val dy = sin(radians).toFloat()
        drawLine(
            color = color,
            start = Offset((cx + dx * inner) * s, (cy + dy * inner) * s),
            end = Offset((cx + dx * outer) * s, (cy + dy * outer) * s),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawMoon(
    s: Float,
    color: Color,
    stroke: Float,
    scale: Float = 1f,
    dx: Float = 0f,
    dy: Float = 0f,
    twinkle: Float = 1f,
    breath: Float = 1f
) {
    val outerCenterX = (0.56f * scale + dx)
    val outerCenterY = (0.47f * scale + dy)
    val radius = 0.235f * scale * breath
    val outer = Path().apply {
        addOval(Rect(Offset(outerCenterX * s, outerCenterY * s), radius * s))
    }
    val inner = Path().apply {
        addOval(
            Rect(
                Offset((outerCenterX - 0.13f * scale) * s, (outerCenterY - 0.02f * scale) * s),
                radius * s
            )
        )
    }
    val crescent = Path().apply {
        op(outer, inner, androidx.compose.ui.graphics.PathOperation.Difference)
    }
    drawPath(
        path = crescent,
        color = color,
        style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    if (scale > 0.8f) {
        val starColor = color.copy(alpha = color.alpha * (0.35f + 0.65f * twinkle))
        drawSparkle(s, 0.80f, 0.20f, 0.035f, starColor, stroke)
        drawSparkle(s, 0.87f, 0.38f, 0.022f, starColor, stroke)
    }
}

private fun DrawScope.drawSparkle(
    s: Float,
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color,
    stroke: Float
) {
    drawLine(
        color,
        Offset((cx - radius) * s, cy * s),
        Offset((cx + radius) * s, cy * s),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
    drawLine(
        color,
        Offset(cx * s, (cy - radius) * s),
        Offset(cx * s, (cy + radius) * s),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawSnowflake(
    s: Float,
    cx: Float,
    cy: Float,
    radius: Float,
    color: Color,
    stroke: Float
) {
    for (i in 0 until 3) {
        val angle = Math.toRadians((i * 60).toDouble())
        val dx = cos(angle).toFloat() * radius
        val dy = sin(angle).toFloat() * radius
        drawLine(
            color,
            Offset((cx - dx) * s, (cy - dy) * s),
            Offset((cx + dx) * s, (cy + dy) * s),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawCloud(
    s: Float,
    scale: Float,
    dx: Float,
    dy: Float,
    color: Color,
    stroke: Float,
    driftX: Float = 0f,
    driftY: Float = 0f
) {
    fun x(v: Float) = (v * scale + dx + driftX) * s
    fun y(v: Float) = (v * scale + dy + driftY) * s
    val cloud = Path().apply {
        moveTo(x(0.20f), y(0.70f))
        cubicTo(x(0.06f), y(0.70f), x(0.04f), y(0.53f), x(0.16f), y(0.49f))
        cubicTo(x(0.15f), y(0.31f), x(0.35f), y(0.25f), x(0.43f), y(0.38f))
        cubicTo(x(0.50f), y(0.19f), x(0.75f), y(0.23f), x(0.76f), y(0.44f))
        cubicTo(x(0.92f), y(0.46f), x(0.94f), y(0.67f), x(0.80f), y(0.70f))
        close()
    }
    drawPath(
        path = cloud,
        color = color,
        style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawFog(
    s: Float,
    color: Color,
    stroke: Float,
    driftX: Float = 0f,
    shimmer: Float = 1f
) {
    val lines = listOf(
        Triple(0.22f, 0.78f, 0.40f),
        Triple(0.30f, 0.86f, 0.54f),
        Triple(0.18f, 0.72f, 0.68f),
        Triple(0.32f, 0.80f, 0.82f)
    )
    lines.forEachIndexed { index, (startX, endX, y) ->
        val shift = driftX * (0.6f + index * 0.2f)
        val alpha = color.alpha * (0.72f + 0.28f * shimmer)
        drawLine(
            color.copy(alpha = alpha),
            Offset((startX + shift) * s, y * s),
            Offset((endX + shift) * s, y * s),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawDrizzle(
    s: Float,
    color: Color,
    stroke: Float,
    phase: Float
) {
    val drops = listOf(0.34f, 0.56f)
    drops.forEachIndexed { index, x ->
        val cycle = (phase + index * 0.5f) % 1f
        val top = 0.73f + cycle * 0.10f
        val bottom = top + 0.065f
        val fade = 1f - ((cycle - 0.78f) / 0.22f).coerceIn(0f, 1f)
        drawLine(
            color.copy(alpha = color.alpha * fade),
            Offset((x - 0.02f) * s, top * s),
            Offset((x - 0.035f) * s, bottom * s),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawRain(
    s: Float,
    color: Color,
    stroke: Float,
    phase: Float
) {
    val drops = listOf(0.30f, 0.50f, 0.70f)
    drops.forEachIndexed { index, x ->
        val cycle = (phase + index / 3f) % 1f
        val top = 0.70f + cycle * 0.13f
        val bottom = top + 0.11f
        val fade = 1f - ((cycle - 0.78f) / 0.22f).coerceIn(0f, 1f)
        drawLine(
            color.copy(alpha = color.alpha * fade),
            Offset((x - 0.02f) * s, top * s),
            Offset((x - 0.04f) * s, bottom * s),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawSnow(
    s: Float,
    color: Color,
    stroke: Float,
    phase: Float
) {
    val bases = listOf(0.31f, 0.50f, 0.69f)
    bases.forEachIndexed { index, base ->
        val cycle = (phase + index / 3f) % 1f
        val y = 0.74f + cycle * 0.18f
        val sway = sin(cycle * 2f * PI + index * 1.7f).toFloat() * 0.018f
        val fade = 1f - ((cycle - 0.80f) / 0.20f).coerceIn(0f, 1f)
        drawSnowflake(
            s = s,
            cx = base + sway,
            cy = y,
            radius = 0.032f,
            color = color.copy(alpha = color.alpha * fade),
            stroke = stroke
        )
    }
}