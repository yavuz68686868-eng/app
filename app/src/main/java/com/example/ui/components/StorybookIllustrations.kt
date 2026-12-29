package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BeeStripe
import com.example.ui.theme.BeeWingBlue
import com.example.ui.theme.BeeYellow
import com.example.ui.theme.ButterflyBlue
import com.example.ui.theme.ButterflyOrange
import com.example.ui.theme.ButterflyPink
import com.example.ui.theme.CheckGreen
import com.example.ui.theme.CheekPink
import com.example.ui.theme.CloudBlue
import com.example.ui.theme.CornerCoral
import com.example.ui.theme.HeaderSkyBlue
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnimatedBeeMascot(
    excited: Boolean,
    modifier: Modifier = Modifier.size(84.dp),
) {
    val transition = rememberInfiniteTransition(label = "bee_anim")
    val bobOffset by transition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (excited) 550 else 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bee_bob",
    )
    val wingFlap by transition.animateFloat(
        initialValue = -10f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (excited) 180 else 320, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "wing_flap",
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cy = h * 0.56f + bobOffset.dp.toPx()
        val cx = w * 0.5f

        // Left & right translucent wings
        rotate(degrees = -22f + wingFlap, pivot = Offset(cx - w * 0.04f, cy - h * 0.14f)) {
            drawOval(
                color = BeeWingBlue.copy(alpha = 0.88f),
                topLeft = Offset(cx - w * 0.16f, cy - h * 0.42f),
                size = Size(w * 0.24f, h * 0.30f),
            )
            drawOval(
                color = Color.White.copy(alpha = 0.7f),
                topLeft = Offset(cx - w * 0.16f, cy - h * 0.42f),
                size = Size(w * 0.24f, h * 0.30f),
                style = Stroke(width = 1.6.dp.toPx()),
            )
        }
        rotate(degrees = 18f - wingFlap, pivot = Offset(cx + w * 0.06f, cy - h * 0.12f)) {
            drawOval(
                color = BeeWingBlue.copy(alpha = 0.82f),
                topLeft = Offset(cx + w * 0.01f, cy - h * 0.36f),
                size = Size(w * 0.22f, h * 0.26f),
            )
            drawOval(
                color = Color.White.copy(alpha = 0.7f),
                topLeft = Offset(cx + w * 0.01f, cy - h * 0.36f),
                size = Size(w * 0.22f, h * 0.26f),
                style = Stroke(width = 1.5.dp.toPx()),
            )
        }

        // Little stinger on right-bottom
        val stinger = Path().apply {
            moveTo(cx + w * 0.30f, cy + h * 0.03f)
            lineTo(cx + w * 0.42f, cy + h * 0.07f)
            lineTo(cx + w * 0.29f, cy + h * 0.13f)
            close()
        }
        drawPath(stinger, color = BeeStripe)

        // Chubby oval bee body
        val bodyLeft = cx - w * 0.32f
        val bodyTop = cy - h * 0.18f
        val bodyW = w * 0.64f
        val bodyH = h * 0.42f
        rotate(degrees = -10f, pivot = Offset(cx, cy)) {
            drawOval(
                color = BeeYellow,
                topLeft = Offset(bodyLeft, bodyTop),
                size = Size(bodyW, bodyH),
            )
            // Stripes
            drawRoundRect(
                color = BeeStripe,
                topLeft = Offset(cx - w * 0.02f, bodyTop + h * 0.02f),
                size = Size(w * 0.09f, bodyH - h * 0.04f),
                cornerRadius = CornerRadius(12f, 12f),
            )
            drawRoundRect(
                color = BeeStripe,
                topLeft = Offset(cx + w * 0.13f, bodyTop + h * 0.05f),
                size = Size(w * 0.08f, bodyH - h * 0.10f),
                cornerRadius = CornerRadius(12f, 12f),
            )
            // Outline
            drawOval(
                color = BeeStripe,
                topLeft = Offset(bodyLeft, bodyTop),
                size = Size(bodyW, bodyH),
                style = Stroke(width = 2.dp.toPx()),
            )

            // Cute antennae
            drawPath(
                path = Path().apply {
                    moveTo(cx - w * 0.18f, bodyTop + h * 0.02f)
                    quadraticTo(cx - w * 0.26f, bodyTop - h * 0.14f, cx - w * 0.32f, bodyTop - h * 0.10f)
                },
                color = BeeStripe,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
            )
            drawCircle(color = BeeStripe, radius = 3.2.dp.toPx(), center = Offset(cx - w * 0.33f, bodyTop - h * 0.10f))

            drawPath(
                path = Path().apply {
                    moveTo(cx - w * 0.10f, bodyTop)
                    quadraticTo(cx - w * 0.12f, bodyTop - h * 0.17f, cx - w * 0.18f, bodyTop - h * 0.14f)
                },
                color = BeeStripe,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
            )
            drawCircle(color = BeeStripe, radius = 3.2.dp.toPx(), center = Offset(cx - w * 0.19f, bodyTop - h * 0.14f))

            // Eyes
            drawCircle(color = BeeStripe, radius = 3.4.dp.toPx(), center = Offset(cx - w * 0.20f, cy - h * 0.02f))
            drawCircle(color = Color.White, radius = 1.2.dp.toPx(), center = Offset(cx - w * 0.21f, cy - h * 0.03f))

            drawCircle(color = BeeStripe, radius = 3.4.dp.toPx(), center = Offset(cx - w * 0.09f, cy - h * 0.01f))
            drawCircle(color = Color.White, radius = 1.2.dp.toPx(), center = Offset(cx - w * 0.10f, cy - h * 0.02f))

            // Rosy cheek
            drawOval(
                color = CheekPink.copy(alpha = 0.72f),
                topLeft = Offset(cx - w * 0.25f, cy + h * 0.03f),
                size = Size(w * 0.08f, h * 0.055f),
            )

            // Happy smile
            drawArc(
                color = BeeStripe,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.19f, cy + h * 0.02f),
                size = Size(w * 0.12f, h * 0.09f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
            )
        }
    }
}

@Composable
fun ButterflyBadge(
    primaryColor: Color = ButterflyPink,
    accentColor: Color = BeeYellow,
    modifier: Modifier = Modifier.size(46.dp),
) {
    Canvas(modifier = modifier) {
        drawButterfly(
            center = Offset(size.width * 0.5f, size.height * 0.52f),
            scale = size.minDimension * 0.42f,
            wingColor = primaryColor,
            dotColor = accentColor,
            tiltDegrees = -14f,
        )
    }
}

fun DrawScope.drawButterfly(
    center: Offset,
    scale: Float,
    wingColor: Color,
    dotColor: Color,
    tiltDegrees: Float = 0f,
) {
    rotate(degrees = tiltDegrees, pivot = center) {
        // Upper wings
        drawOval(
            color = wingColor,
            topLeft = Offset(center.x - scale * 1.05f, center.y - scale * 0.92f),
            size = Size(scale * 0.98f, scale * 0.85f),
        )
        drawOval(
            color = wingColor,
            topLeft = Offset(center.x + scale * 0.07f, center.y - scale * 0.92f),
            size = Size(scale * 0.98f, scale * 0.85f),
        )
        // Lower wings
        drawOval(
            color = wingColor.copy(alpha = 0.85f),
            topLeft = Offset(center.x - scale * 0.82f, center.y - scale * 0.08f),
            size = Size(scale * 0.72f, scale * 0.70f),
        )
        drawOval(
            color = wingColor.copy(alpha = 0.85f),
            topLeft = Offset(center.x + scale * 0.10f, center.y - scale * 0.08f),
            size = Size(scale * 0.72f, scale * 0.70f),
        )
        // Wing dots
        drawCircle(color = dotColor, radius = scale * 0.19f, center = Offset(center.x - scale * 0.55f, center.y - scale * 0.50f))
        drawCircle(color = dotColor, radius = scale * 0.19f, center = Offset(center.x + scale * 0.55f, center.y - scale * 0.50f))
        drawCircle(color = Color.White.copy(alpha = 0.8f), radius = scale * 0.10f, center = Offset(center.x - scale * 0.45f, center.y + scale * 0.25f))
        drawCircle(color = Color.White.copy(alpha = 0.8f), radius = scale * 0.10f, center = Offset(center.x + scale * 0.45f, center.y + scale * 0.25f))
        // Body
        drawRoundRect(
            color = BeeStripe.copy(alpha = 0.85f),
            topLeft = Offset(center.x - scale * 0.12f, center.y - scale * 0.55f),
            size = Size(scale * 0.24f, scale * 1.15f),
            cornerRadius = CornerRadius(scale * 0.14f, scale * 0.14f),
        )
        // Antennae
        drawLine(
            color = BeeStripe.copy(alpha = 0.8f),
            start = Offset(center.x - scale * 0.04f, center.y - scale * 0.52f),
            end = Offset(center.x - scale * 0.26f, center.y - scale * 0.88f),
            strokeWidth = (scale * 0.08f).coerceAtLeast(1.5f),
            cap = StrokeCap.Round,
        )
        drawLine(
            color = BeeStripe.copy(alpha = 0.8f),
            start = Offset(center.x + scale * 0.04f, center.y - scale * 0.52f),
            end = Offset(center.x + scale * 0.26f, center.y - scale * 0.88f),
            strokeWidth = (scale * 0.08f).coerceAtLeast(1.5f),
            cap = StrokeCap.Round,
        )
    }
}

fun DrawScope.drawSoftCloud(center: Offset, scale: Float, color: Color = CloudBlue) {
    drawCircle(color = color, radius = scale * 0.48f, center = Offset(center.x - scale * 0.46f, center.y + scale * 0.08f))
    drawCircle(color = color, radius = scale * 0.62f, center = Offset(center.x, center.y - scale * 0.08f))
    drawCircle(color = color, radius = scale * 0.44f, center = Offset(center.x + scale * 0.50f, center.y + scale * 0.12f))
    drawRoundRect(
        color = color,
        topLeft = Offset(center.x - scale * 0.72f, center.y + scale * 0.02f),
        size = Size(scale * 1.44f, scale * 0.54f),
        cornerRadius = CornerRadius(scale * 0.26f, scale * 0.26f),
    )
}

fun DrawScope.drawStarShape(center: Offset, outerRadius: Float, color: Color, rotationDeg: Float = 0f) {
    val innerRadius = outerRadius * 0.46f
    val path = Path()
    for (i in 0 until 10) {
        val angle = (i * 36.0 - 90.0 + rotationDeg) * PI / 180.0
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color)
}

fun DrawScope.drawConfettiCluster(origin: Offset, scale: Float, showExtra: Boolean) {
    drawStarShape(Offset(origin.x - scale * 0.55f, origin.y - scale * 0.35f), scale * 0.20f, BeeYellow, 14f)
    drawStarShape(Offset(origin.x - scale * 0.25f, origin.y + scale * 0.42f), scale * 0.14f, ButterflyBlue, -18f)
    drawCircle(color = CornerCoral, radius = scale * 0.08f, center = Offset(origin.x - scale * 0.72f, origin.y + scale * 0.08f))
    drawCircle(color = CheckGreen, radius = scale * 0.07f, center = Offset(origin.x - scale * 0.15f, origin.y - scale * 0.52f))
    drawCircle(color = ButterflyOrange, radius = scale * 0.06f, center = Offset(origin.x - scale * 0.52f, origin.y + scale * 0.32f))
    if (showExtra) {
        drawStarShape(Offset(origin.x + scale * 0.15f, origin.y - scale * 0.38f), scale * 0.17f, BeeYellow, 8f)
        drawCircle(color = CornerCoral, radius = scale * 0.07f, center = Offset(origin.x - scale * 0.88f, origin.y - scale * 0.18f))
        drawCircle(color = HeaderSkyBlue, radius = scale * 0.08f, center = Offset(origin.x - scale * 0.35f, origin.y - scale * 0.08f))
        drawRoundRect(
            color = CornerCoral,
            topLeft = Offset(origin.x - scale * 0.65f, origin.y - scale * 0.62f),
            size = Size(scale * 0.18f, scale * 0.06f),
            cornerRadius = CornerRadius(4f, 4f),
        )
        drawRoundRect(
            color = CheckGreen,
            topLeft = Offset(origin.x - scale * 0.82f, origin.y + scale * 0.28f),
            size = Size(scale * 0.16f, scale * 0.06f),
            cornerRadius = CornerRadius(4f, 4f),
        )
    }
}
