package com.tourisain.tianwi.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.tourisain.tianwi.data.WeatherCodes
import com.tourisain.tianwi.data.WeatherKind
import kotlin.math.cos
import kotlin.math.sin

/** Renders the app's thin-line weather marks into bitmaps for RemoteViews. */
object WidgetArt {

    fun weather(
        context: Context,
        code: Int,
        isDay: Boolean,
        sizePx: Int,
        alpha: Int = 235
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(alpha, 17, 17, 17)
            style = Paint.Style.STROKE
            strokeWidth = maxOf(
                1.1f * context.resources.displayMetrics.density,
                sizePx * 0.018f
            )
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        draw(canvas, WeatherCodes.kind(code), isDay, sizePx.toFloat(), paint)
        bitmap.density = context.resources.displayMetrics.densityDpi
        return bitmap
    }

    private fun draw(
        canvas: Canvas,
        kind: WeatherKind,
        isDay: Boolean,
        s: Float,
        paint: Paint
    ) {
        when (kind) {
            WeatherKind.CLEAR -> if (isDay) {
                sun(canvas, s, 0.5f, 0.5f, 0.17f, paint, FULL_RAYS)
            } else {
                moon(canvas, s, paint)
            }

            WeatherKind.PARTLY -> {
                if (isDay) {
                    sun(canvas, s, 0.31f, 0.30f, 0.105f, paint, PARTLY_RAYS)
                } else {
                    moon(canvas, s, paint, scale = 0.62f, dx = -0.14f, dy = -0.16f)
                }
                cloud(canvas, s, 0.79f, 0.17f, 0.16f, paint)
            }

            WeatherKind.CLOUDY -> cloud(canvas, s, 0.92f, 0.04f, 0.05f, paint)

            WeatherKind.FOG -> {
                val lines = arrayOf(
                    floatArrayOf(0.22f, 0.78f, 0.40f),
                    floatArrayOf(0.30f, 0.86f, 0.54f),
                    floatArrayOf(0.18f, 0.72f, 0.68f),
                    floatArrayOf(0.32f, 0.80f, 0.82f)
                )
                lines.forEach { line ->
                    canvas.drawLine(
                        line[0] * s, line[2] * s, line[1] * s, line[2] * s, paint
                    )
                }
            }

            WeatherKind.DRIZZLE -> {
                cloud(canvas, s, 0.90f, 0.01f, -0.06f, paint)
                canvas.drawLine(0.34f * s, 0.80f * s, 0.31f * s, 0.88f * s, paint)
                canvas.drawLine(0.56f * s, 0.80f * s, 0.53f * s, 0.88f * s, paint)
            }

            WeatherKind.RAIN -> {
                cloud(canvas, s, 0.90f, 0.01f, -0.06f, paint)
                canvas.drawLine(0.30f * s, 0.78f * s, 0.25f * s, 0.94f * s, paint)
                canvas.drawLine(0.50f * s, 0.78f * s, 0.45f * s, 0.94f * s, paint)
                canvas.drawLine(0.70f * s, 0.78f * s, 0.65f * s, 0.94f * s, paint)
            }

            WeatherKind.SNOW -> {
                cloud(canvas, s, 0.90f, 0.01f, -0.09f, paint)
                snowflake(canvas, s, 0.31f, 0.86f, 0.038f, paint)
                snowflake(canvas, s, 0.50f, 0.89f, 0.038f, paint)
                snowflake(canvas, s, 0.69f, 0.86f, 0.038f, paint)
            }

            WeatherKind.STORM -> {
                cloud(canvas, s, 0.90f, 0.01f, -0.08f, paint)
                val bolt = Path().apply {
                    moveTo(0.55f * s, 0.72f * s)
                    lineTo(0.42f * s, 0.88f * s)
                    lineTo(0.51f * s, 0.88f * s)
                    lineTo(0.45f * s, 0.99f * s)
                    lineTo(0.61f * s, 0.82f * s)
                    lineTo(0.52f * s, 0.82f * s)
                    close()
                }
                canvas.drawPath(bolt, paint)
            }
        }
    }

    private fun sun(
        canvas: Canvas,
        s: Float,
        cx: Float,
        cy: Float,
        radius: Float,
        paint: Paint,
        rays: IntArray
    ) {
        canvas.drawCircle(cx * s, cy * s, radius * s, paint)
        val inner = radius + 0.09f
        val outer = radius + 0.19f
        rays.forEach { degree ->
            val radians = Math.toRadians(degree.toDouble())
            val dx = cos(radians).toFloat()
            val dy = sin(radians).toFloat()
            canvas.drawLine(
                (cx + dx * inner) * s, (cy + dy * inner) * s,
                (cx + dx * outer) * s, (cy + dy * outer) * s,
                paint
            )
        }
    }

    private fun moon(
        canvas: Canvas,
        s: Float,
        paint: Paint,
        scale: Float = 1f,
        dx: Float = 0f,
        dy: Float = 0f
    ) {
        val cx = (0.56f * scale + dx) * s
        val cy = (0.47f * scale + dy) * s
        val radius = 0.235f * scale * s
        val outer = Path().apply {
            addOval(RectF(cx - radius, cy - radius, cx + radius, cy + radius), Path.Direction.CW)
        }
        val inner = Path().apply {
            addOval(
                RectF(
                    cx - radius - 0.13f * scale * s,
                    cy - radius - 0.02f * scale * s,
                    cx + radius - 0.13f * scale * s,
                    cy + radius - 0.02f * scale * s
                ),
                Path.Direction.CW
            )
        }
        val crescent = Path().apply {
            op(outer, inner, Path.Op.DIFFERENCE)
        }
        canvas.drawPath(crescent, paint)
        if (scale > 0.8f) {
            sparkle(canvas, s, 0.80f, 0.20f, 0.035f, paint)
            sparkle(canvas, s, 0.87f, 0.38f, 0.022f, paint)
        }
    }

    private fun sparkle(
        canvas: Canvas,
        s: Float,
        cx: Float,
        cy: Float,
        radius: Float,
        paint: Paint
    ) {
        canvas.drawLine((cx - radius) * s, cy * s, (cx + radius) * s, cy * s, paint)
        canvas.drawLine(cx * s, (cy - radius) * s, cx * s, (cy + radius) * s, paint)
    }

    private fun snowflake(
        canvas: Canvas,
        s: Float,
        cx: Float,
        cy: Float,
        radius: Float,
        paint: Paint
    ) {
        for (i in 0 until 3) {
            val angle = Math.toRadians((i * 60).toDouble())
            val dx = cos(angle).toFloat() * radius
            val dy = sin(angle).toFloat() * radius
            canvas.drawLine(
                (cx - dx) * s, (cy - dy) * s,
                (cx + dx) * s, (cy + dy) * s,
                paint
            )
        }
    }

    private fun cloud(
        canvas: Canvas,
        s: Float,
        scale: Float,
        dx: Float,
        dy: Float,
        paint: Paint
    ) {
        fun x(value: Float) = (value * scale + dx) * s
        fun y(value: Float) = (value * scale + dy) * s
        val path = Path().apply {
            moveTo(x(0.20f), y(0.70f))
            cubicTo(x(0.06f), y(0.70f), x(0.04f), y(0.53f), x(0.16f), y(0.49f))
            cubicTo(x(0.15f), y(0.31f), x(0.35f), y(0.25f), x(0.43f), y(0.38f))
            cubicTo(x(0.50f), y(0.19f), x(0.75f), y(0.23f), x(0.76f), y(0.44f))
            cubicTo(x(0.92f), y(0.46f), x(0.94f), y(0.67f), x(0.80f), y(0.70f))
            close()
        }
        canvas.drawPath(path, paint)
    }

    private val FULL_RAYS = intArrayOf(0, 45, 90, 135, 180, 225, 270, 315)
    private val PARTLY_RAYS = intArrayOf(180, 225, 270, 315, 0)
}
