package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.WritingStyle
import com.example.ui.theme.DancingScriptFontFamily
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.extendedColors
import kotlin.math.abs
import kotlin.math.hypot

data class InkStroke(
    val points: List<Offset>,
)

data class TracingMetrics(
    val horizontalCoverage: Float = 0f,
    val lineAdherence: Float = 1f,
    val verticalVariance: Float = 0f,
    val complexityFactor: Float = 0f,
    val canvasWidthPx: Float = 1f,
    val canvasHeightPx: Float = 1f,
)

@Composable
fun ModelLineStrip(
    word: String,
    showSyllables: Boolean,
    syllableText: String,
    writingStyle: WritingStyle,
    modifier: Modifier = Modifier,
) {
    val lineGuide = MaterialTheme.extendedColors.lineGuide
    val lineSubtle = MaterialTheme.extendedColors.lineGuideSubtle
    val displayText = if (showSyllables) syllableText else word
    val fontFamily = if (writingStyle == WritingStyle.CURSIVE) DancingScriptFontFamily else FredokaFontFamily
    val fontSize = when {
        writingStyle == WritingStyle.PRINT && displayText.length >= 16 -> 26.sp
        writingStyle == WritingStyle.PRINT && displayText.length >= 12 -> 32.sp
        writingStyle == WritingStyle.PRINT -> 36.sp
        displayText.length >= 16 -> 32.sp
        displayText.length >= 12 -> 42.sp
        else -> 46.sp
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(94.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest),
    ) {
        RuledLinesCanvas(
            lineColor = lineGuide,
            subtleLineColor = lineSubtle,
            modifier = Modifier.fillMaxSize(),
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = displayText,
                    fontFamily = fontFamily,
                    fontSize = fontSize,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Column(
                modifier = Modifier.width(68.dp),
                horizontalAlignment = Alignment.End,
            ) {
                LineLabel(stringResource(R.string.tracing_line_grund))
                LineLabel(stringResource(R.string.tracing_line_mittel))
                LineLabel(stringResource(R.string.tracing_line_ober))
                LineLabel(stringResource(R.string.tracing_line_unter))
            }
        }
    }
}

@Composable
private fun LineLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 9.5.sp,
            lineHeight = 12.sp,
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.End,
        maxLines = 1,
    )
}

@Composable
fun InteractiveTracingPad(
    word: String,
    writingStyle: WritingStyle,
    strokes: List<InkStroke>,
    onStrokesChanged: (List<InkStroke>, TracingMetrics) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lineGuide = MaterialTheme.extendedColors.lineGuide
    val lineSubtle = MaterialTheme.extendedColors.lineGuideSubtle
    val inkColor = MaterialTheme.extendedColors.tracingInk
    val glowColors = MaterialTheme.extendedColors.glowColors

    val currentStrokesState by rememberUpdatedState(strokes)
    val currentCallbackState by rememberUpdatedState(onStrokesChanged)
    var activePoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var canvasWidthPx by remember { mutableStateOf(1f) }
    var canvasHeightPx by remember { mutableStateOf(1f) }

    val fontFamily = if (writingStyle == WritingStyle.CURSIVE) DancingScriptFontFamily else FredokaFontFamily
    val fontSize = when {
        writingStyle == WritingStyle.PRINT && word.length >= 13 -> 36.sp
        writingStyle == WritingStyle.PRINT && word.length >= 10 -> 40.sp
        writingStyle == WritingStyle.PRINT -> 44.sp
        word.length >= 13 -> 46.sp
        word.length >= 10 -> 50.sp
        else -> 54.sp
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(118.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .clipToBounds()
            .testTag("tracing_canvas")
            .onSizeChanged { measured ->
                canvasWidthPx = measured.width.toFloat().coerceAtLeast(1f)
                canvasHeightPx = measured.height.toFloat().coerceAtLeast(1f)
            }
            .pointerInput(word, writingStyle) {
                canvasWidthPx = size.width.toFloat().coerceAtLeast(1f)
                canvasHeightPx = size.height.toFloat().coerceAtLeast(1f)
                detectDragGestures(
                    onDragStart = { startOffset ->
                        activePoints = listOf(startOffset)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val pos = change.position
                        val last = activePoints.lastOrNull()
                        if (last == null || abs(pos.x - last.x) > 1.5f || abs(pos.y - last.y) > 1.5f) {
                            activePoints = activePoints + pos
                        }
                    },
                    onDragEnd = {
                        if (activePoints.size >= 2) {
                            val updated = currentStrokesState + InkStroke(activePoints)
                            val metrics = evaluateTracingMetrics(updated, canvasWidthPx, canvasHeightPx)
                            currentCallbackState(updated, metrics)
                        }
                        activePoints = emptyList()
                    },
                    onDragCancel = {
                        activePoints = emptyList()
                    },
                )
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        RuledLinesCanvas(
            lineColor = lineGuide,
            subtleLineColor = lineSubtle,
            modifier = Modifier.fillMaxSize(),
        )

        Text(
            text = word,
            fontFamily = fontFamily,
            fontSize = fontSize,
            color = inkColor.copy(alpha = 0.24f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 20.dp),
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val allStrokes = if (activePoints.size >= 2) {
                strokes + InkStroke(activePoints)
            } else {
                strokes
            }

            allStrokes.forEachIndexed { index, stroke ->
                val path = buildSmoothPath(stroke.points)
                val highlightColor = glowColors[index % glowColors.size]

                drawPath(
                    path = path,
                    color = highlightColor.copy(alpha = 0.40f),
                    style = Stroke(
                        width = 15.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )

                drawPath(
                    path = path,
                    color = inkColor,
                    style = Stroke(
                        width = 3.4.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }
        }
    }
}

@Composable
private fun RuledLinesCanvas(
    lineColor: Color,
    subtleLineColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val h = size.height
        val w = size.width
        val topLine = h * 0.14f
        val midLine = h * 0.38f
        val baseLine = h * 0.72f
        val bottomLine = h * 0.90f

        drawLine(color = subtleLineColor, start = Offset(0f, topLine), end = Offset(w, topLine), strokeWidth = 1.dp.toPx())
        drawLine(
            color = lineColor.copy(alpha = 0.65f),
            start = Offset(0f, midLine),
            end = Offset(w, midLine),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
        )
        drawLine(color = lineColor, start = Offset(0f, baseLine), end = Offset(w, baseLine), strokeWidth = 1.6.dp.toPx())
        drawLine(color = subtleLineColor, start = Offset(0f, bottomLine), end = Offset(w, bottomLine), strokeWidth = 1.dp.toPx())
    }
}

private fun buildSmoothPath(points: List<Offset>): Path {
    val path = Path()
    if (points.isEmpty()) return path
    path.moveTo(points.first().x, points.first().y)
    for (i in 1 until points.size) {
        val prev = points[i - 1]
        val curr = points[i]
        val midX = (prev.x + curr.x) / 2f
        val midY = (prev.y + curr.y) / 2f
        path.quadraticTo(prev.x, prev.y, midX, midY)
    }
    path.lineTo(points.last().x, points.last().y)
    return path
}

/**
 * Evaluates drawn strokes for:
 * 1) horizontalCoverage across the word band
 * 2) lineAdherence inside the ruled writing area (Grundlinie..Ober-/Unterlänge)
 * 3) verticalVariance so flat straight slashes don't falsely pass
 * 4) complexityFactor from total ink path length vs width
 */
private fun evaluateTracingMetrics(
    strokes: List<InkStroke>,
    widthPx: Float,
    heightPx: Float,
): TracingMetrics {
    val allPoints = strokes.flatMap { it.points }
    if (allPoints.isEmpty()) return TracingMetrics()

    val buckets = BooleanArray(20)
    val startX = widthPx * 0.06f
    val spanX = (widthPx * 0.78f).coerceAtLeast(1f)
    val topBound = heightPx * 0.06f
    val bottomBound = heightPx * 0.96f

    var inBoundsCount = 0
    var minY = Float.MAX_VALUE
    var maxY = Float.MIN_VALUE
    var minX = Float.MAX_VALUE
    var maxX = Float.MIN_VALUE
    var pathLength = 0f

    for (stroke in strokes) {
        stroke.points.forEachIndexed { i, pt ->
            val normalizedX = ((pt.x - startX) / spanX).coerceIn(0f, 0.999f)
            val bucketIdx = (normalizedX * buckets.size).toInt().coerceIn(0, buckets.lastIndex)
            buckets[bucketIdx] = true

            if (pt.y in topBound..bottomBound) inBoundsCount++
            if (pt.y < minY) minY = pt.y
            if (pt.y > maxY) maxY = pt.y
            if (pt.x < minX) minX = pt.x
            if (pt.x > maxX) maxX = pt.x

            if (i > 0) {
                val prev = stroke.points[i - 1]
                pathLength += hypot((pt.x - prev.x).toDouble(), (pt.y - prev.y).toDouble()).toFloat()
            }
        }
    }

    val horizontalCoverage = (buckets.count { it }.toFloat() / 13f).coerceIn(0f, 1f)
    val lineAdherence = (inBoundsCount.toFloat() / allPoints.size.toFloat()).coerceIn(0f, 1f)
    val verticalVariance = ((maxY - minY) / heightPx).coerceIn(0f, 1f)
    val horizontalSpan = (maxX - minX).coerceAtLeast(1f)
    val complexityFactor = ((pathLength / horizontalSpan) / 2.2f).coerceIn(0f, 1f)

    return TracingMetrics(
        horizontalCoverage = horizontalCoverage,
        lineAdherence = lineAdherence,
        verticalVariance = verticalVariance,
        complexityFactor = complexityFactor,
        canvasWidthPx = widthPx,
        canvasHeightPx = heightPx,
    )
}
