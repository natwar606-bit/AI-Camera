package com.imagecapture.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * A non-interactive rule-of-thirds (3x3) composition grid drawn over the camera preview.
 *
 * The overlay is purely decorative and does not consume touch input, so shutter and
 * control gestures continue to reach the underlying preview.
 *
 * @param color Line color for the grid. Defaults to a translucent white.
 */
@Composable
fun RuleOfThirdsGrid(
    modifier: Modifier = Modifier,
    color: Color = Color.White.copy(alpha = 0.4f),
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val strokeWidth = 1.dp.toPx()
        val thirdWidth = size.width / 3f
        val thirdHeight = size.height / 3f

        for (i in 1..2) {
            val x = thirdWidth * i
            drawLine(
                color = color,
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = strokeWidth,
            )
        }
        for (i in 1..2) {
            val y = thirdHeight * i
            drawLine(
                color = color,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = strokeWidth,
            )
        }
    }
}
