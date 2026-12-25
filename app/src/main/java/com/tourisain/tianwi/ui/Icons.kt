package com.tourisain.tianwi.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun SlidersIcon(
    modifier: Modifier = Modifier,
    color: Color = Ink,
    size: Dp = 17.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = 1.2.dp.toPx()
        val knobR = 2.2.dp.toPx()
        val gap = knobR + 1.2.dp.toPx()
        val rows = listOf(0.34f to 0.64f, 0.68f to 0.38f)
        rows.forEach { (yf, xf) ->
            val y = h * yf
            val x = w * xf
            drawLine(color, Offset(0f, y), Offset((x - gap).coerceAtLeast(0f), y), sw, StrokeCap.Round)
            drawLine(color, Offset((x + gap).coerceAtMost(w), y), Offset(w, y), sw, StrokeCap.Round)
            drawCircle(color, knobR, Offset(x, y), style = Stroke(sw))
        }
    }
}

@Composable
fun CloseIcon(
    modifier: Modifier = Modifier,
    color: Color = Ink,
    size: Dp = 13.dp,
    strokeWidth: Dp = 1.2.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val s = 1.2.dp.toPx()
        val sw = strokeWidth.toPx()
        drawLine(color, Offset(s, s), Offset(w - s, h - s), sw, StrokeCap.Round)
        drawLine(color, Offset(w - s, s), Offset(s, h - s), sw, StrokeCap.Round)
    }
}

@Composable
fun CheckIcon(
    modifier: Modifier = Modifier,
    color: Color = Ink,
    size: Dp = 12.dp,
    strokeWidth: Dp = 1.25.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.16f, h * 0.52f)
            lineTo(w * 0.41f, h * 0.76f)
            lineTo(w * 0.85f, h * 0.24f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}