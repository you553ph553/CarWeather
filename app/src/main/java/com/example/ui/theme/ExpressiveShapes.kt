package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Material You 2027 / M3 Expressive organic shape system:
 * scalloped cookie/sunburst badges, connected bento corner clustering, and super-elliptical pills.
 */
object ExpressiveShapes {
    val CardOuter = RoundedCornerShape(32.dp)
    val CardStandard = RoundedCornerShape(28.dp)

    // Connected / Grouped bento corner tokens (signature M3 Expressive cluster rhythm)
    val ClusterTop = RoundedCornerShape(
        topStart = 30.dp, topEnd = 30.dp, bottomStart = 12.dp, bottomEnd = 12.dp
    )
    val ClusterBottom = RoundedCornerShape(
        topStart = 12.dp, topEnd = 12.dp, bottomStart = 30.dp, bottomEnd = 30.dp
    )
    val ClusterTopStart = RoundedCornerShape(
        topStart = 30.dp, topEnd = 14.dp, bottomStart = 14.dp, bottomEnd = 12.dp
    )
    val ClusterTopEnd = RoundedCornerShape(
        topStart = 14.dp, topEnd = 30.dp, bottomStart = 12.dp, bottomEnd = 14.dp
    )
    val ClusterBottomStart = RoundedCornerShape(
        topStart = 14.dp, topEnd = 12.dp, bottomStart = 30.dp, bottomEnd = 14.dp
    )
    val ClusterBottomEnd = RoundedCornerShape(
        topStart = 12.dp, topEnd = 14.dp, bottomStart = 14.dp, bottomEnd = 30.dp
    )
    val ClusterLeft = RoundedCornerShape(
        topStart = 28.dp, bottomStart = 28.dp, topEnd = 10.dp, bottomEnd = 10.dp
    )
    val ClusterRight = RoundedCornerShape(
        topStart = 10.dp, bottomStart = 10.dp, topEnd = 28.dp, bottomEnd = 28.dp
    )
    val Pill = RoundedCornerShape(50)
}

/**
 * Smooth scalloped "Cookie / Sunburst" polygon characteristic of Google Material 3 Expressive.
 */
class ScallopedCookieShape(
    private val lobes: Int = 10,
    private val innerRadiusRatio: Float = 0.86f
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = buildScallopedPath(
            cx = size.width / 2f,
            cy = size.height / 2f,
            radius = minOf(size.width, size.height) / 2f,
            lobes = lobes,
            innerRatio = innerRadiusRatio
        )
        return Outline.Generic(path)
    }
}

fun buildScallopedPath(
    cx: Float,
    cy: Float,
    radius: Float,
    lobes: Int = 12,
    innerRatio: Float = 0.84f,
    rotationRad: Float = 0f
): Path {
    val path = Path()
    val steps = 120
    val mean = (1f + innerRatio) / 2f
    val amp = (1f - innerRatio) / 2f
    for (i in 0..steps) {
        val angle = (i.toFloat() / steps) * (2f * PI.toFloat()) + rotationRad
        val r = radius * (mean + amp * cos(lobes * angle))
        val x = cx + r * cos(angle)
        val y = cy + r * sin(angle)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
