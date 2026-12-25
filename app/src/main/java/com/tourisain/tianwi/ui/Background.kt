package com.tourisain.tianwi.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.res.imageResource
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.tourisain.tianwi.R

@Composable
private fun rememberGrainBrush(): ShaderBrush {
    val grain = ImageBitmap.imageResource(R.drawable.paper_grain)
    return remember(grain) {
        ShaderBrush(ImageShader(grain, TileMode.Repeated, TileMode.Repeated))
    }
}

/**
 * A single limestone surface: warm daylight from the upper left, a quiet pool of
 * shadow at the lower right, and a breath of paper grain. Everything in TianWi
 * sits directly on this surface; there are no cards.
 */
@Composable
fun LimestoneBackground(
    backdrop: LayerBackdrop,
    modifier: Modifier = Modifier
) {
    val grain = rememberGrainBrush()
    Box(
        modifier = modifier
            .fillMaxSize()
            .layerBackdrop(backdrop)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Limestone)
            drawRect(
                Brush.verticalGradient(
                    colors = listOf(
                        LimestoneLight,
                        Limestone,
                        LimestoneDeep
                    ),
                    startY = 0f,
                    endY = size.height
                )
            )

            // Morning light entering from the upper left.
            val lightCenter = Offset(size.width * 0.04f, size.height * 0.08f)
            val lightRadius = size.width * 1.12f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.78f),
                        Color.White.copy(alpha = 0.18f),
                        Color.White.copy(alpha = 0f)
                    ),
                    center = lightCenter,
                    radius = lightRadius
                ),
                radius = lightRadius,
                center = lightCenter
            )

            // Stone shadow pooling low on the right.
            val shadeCenter = Offset(size.width * 1.02f, size.height * 0.58f)
            val shadeRadius = size.width * 0.78f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF8B806C).copy(alpha = 0.15f),
                        Color(0xFF8B806C).copy(alpha = 0.05f),
                        Color(0xFF8B806C).copy(alpha = 0f)
                    ),
                    center = shadeCenter,
                    radius = shadeRadius
                ),
                radius = shadeRadius,
                center = shadeCenter
            )

            // Quiet warmth rising from the bottom edge.
            val bottomCenter = Offset(size.width * 0.15f, size.height * 1.02f)
            val bottomRadius = size.width * 0.9f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFD0C6B2).copy(alpha = 0.18f),
                        Color(0xFFD0C6B2).copy(alpha = 0f)
                    ),
                    center = bottomCenter,
                    radius = bottomRadius
                ),
                radius = bottomRadius,
                center = bottomCenter
            )

            drawRect(brush = grain, alpha = 0.24f)
        }
    }
}