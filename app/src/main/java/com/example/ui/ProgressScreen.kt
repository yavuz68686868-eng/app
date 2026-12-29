package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.LearningActivity
import com.example.data.Vocabulary
import com.example.data.WritingStyle
import com.example.ui.theme.DancingScriptFontFamily
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.DashFlame
import com.example.ui.theme.DashGreen
import com.example.ui.theme.DashOrange
import com.example.ui.theme.DashPurple
import com.example.ui.theme.DashTeal
import com.example.ui.theme.MasteryCardBg
import com.example.ui.theme.MasteryCardBorder
import com.example.ui.theme.StreakCardBg
import com.example.ui.theme.StreakCardBorder
import com.example.ui.theme.SummaryCardBg
import com.example.ui.theme.SummaryCardBorder
import com.example.ui.theme.SyllableLavenderBg
import com.example.ui.theme.SyllableLavenderFg
import com.example.ui.theme.SyllableMintBg
import com.example.ui.theme.SyllableMintFg
import com.example.ui.theme.SyllableSkyBg
import com.example.ui.theme.SyllableSkyFg
import com.example.ui.theme.extendedColors

@Composable
fun ProgressScreen(
    uiState: VocabularyUiState,
    onPracticeWord: (Int) -> Unit,
    onRestartTraining: () -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBackHome() }

    val avatarPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_profile_avatar)
    } else {
        null
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Top compact profile + Dashboard heading (matches reference screenshot)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = CircleShape,
                        border = BorderStroke(2.dp, DashTeal.copy(alpha = 0.5f)),
                    ) {
                        AsyncImage(
                            model = R.drawable.img_profile_avatar,
                            contentDescription = stringResource(R.string.profile_avatar_desc, uiState.profile.name),
                            placeholder = avatarPreview,
                            error = avatarPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape),
                        )
                    }
                    Text(
                        text = uiState.profile.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val logoPreview = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_brand_logo)
                    } else {
                        null
                    }
                    AsyncImage(
                        model = R.drawable.img_brand_logo,
                        contentDescription = stringResource(R.string.app_name),
                        placeholder = logoPreview,
                        error = logoPreview,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .height(52.dp)
                            .clip(RoundedCornerShape(12.dp)),
                    )
                    Text(
                        text = stringResource(R.string.dashboard_title),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                    )
                }

                Spacer(modifier = Modifier.width(44.dp))
            }

            // Card 1: Tägliche Lern-Serie (Streak + Today's progress)
            StreakSeriesCard(
                streakDays = uiState.streakDays,
                masteredToday = uiState.masteredCount,
                totalToday = uiState.words.size,
            )

            // Card 2: Wortschatz-Meisterung (4-color CEFR bar chart)
            VocabularyMasteryCard(uiState = uiState)

            // Card 3: Lern-Zusammenfassung (3 donut rings + Letzte Aktivitäten)
            LearningSummaryCard(
                totalScore = uiState.totalScore,
                maxScore = uiState.maxPossibleScore,
                masteredWords = uiState.masteredCount,
                totalWords = uiState.words.size,
                averageAccuracy = uiState.averageAccuracy,
                recentActivities = uiState.recentActivities,
                words = uiState.words,
                onSelectWord = onPracticeWord,
            )

            // Interactive word list so kids can jump straight back into tracing
            Text(
                text = stringResource(R.string.dashboard_words_heading),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                uiState.words.forEachIndexed { index, vocab ->
                    WordProgressCard(
                        vocabulary = vocab,
                        writingStyle = uiState.writingStyle,
                        index = index,
                        onClick = { onPracticeWord(index) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Button(
                onClick = onRestartTraining,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.extendedColors.success,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("progress_restart_button"),
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.progress_restart_button),
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun StreakSeriesCard(
    streakDays: Int,
    masteredToday: Int,
    totalToday: Int,
) {
    val targetFraction = if (totalToday == 0) 0f else masteredToday.toFloat() / totalToday.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "today_progress",
    )

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = StreakCardBg,
        border = BorderStroke(1.5.dp, StreakCardBorder),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_streak_card"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(R.string.dashboard_streak_card_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Left: Flame + Streak number
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(0.95f),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = null,
                                tint = DashFlame,
                                modifier = Modifier.size(44.dp),
                            )
                        }
                        Text(
                            text = streakDays.toString(),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    Text(
                        text = stringResource(R.string.dashboard_streak_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = DashTeal,
                    )
                }

                // Right: Calendar Heute + Progress bar
                Column(
                    modifier = Modifier.weight(1.35f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = DashOrange,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = stringResource(R.string.dashboard_today_label),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        if (masteredToday > 0) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = DashGreen,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { animatedProgress.coerceIn(0.04f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape),
                        color = DashTeal,
                        trackColor = MaterialTheme.extendedColors.cardBorder.copy(alpha = 0.6f),
                        strokeCap = StrokeCap.Round,
                    )

                    Text(
                        text = stringResource(R.string.dashboard_lessons_today, masteredToday, totalToday),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun VocabularyMasteryCard(
    uiState: VocabularyUiState,
) {
    data class LevelBar(
        val code: String,
        val subtitle: String,
        val mastered: Int,
        val total: Int,
        val color: Color,
    )

    val bars = listOf(
        LevelBar(
            code = stringResource(R.string.dashboard_level_a1),
            subtitle = stringResource(R.string.dashboard_level_a1_sub),
            mastered = uiState.masteredCountForLevel("A1"),
            total = uiState.totalCountForLevel("A1"),
            color = DashTeal,
        ),
        LevelBar(
            code = stringResource(R.string.dashboard_level_a2),
            subtitle = stringResource(R.string.dashboard_level_a2_sub),
            mastered = uiState.masteredCountForLevel("A2"),
            total = uiState.totalCountForLevel("A2"),
            color = DashGreen,
        ),
        LevelBar(
            code = stringResource(R.string.dashboard_level_b1),
            subtitle = stringResource(R.string.dashboard_level_b1_sub),
            mastered = uiState.masteredCountForLevel("B1"),
            total = uiState.totalCountForLevel("B1"),
            color = DashPurple,
        ),
        LevelBar(
            code = stringResource(R.string.dashboard_level_b2),
            subtitle = stringResource(R.string.dashboard_level_b2_sub),
            mastered = uiState.masteredCountForLevel("B2+"),
            total = uiState.totalCountForLevel("B2+"),
            color = DashOrange,
        ),
    )

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MasteryCardBg,
        border = BorderStroke(1.5.dp, MasteryCardBorder),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_mastery_card"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.dashboard_mastery_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                )

                // Cute 4-color mini chart icon matching screenshot
                Canvas(modifier = Modifier.size(28.dp, 22.dp)) {
                    val colors = listOf(DashOrange, DashPurple, DashGreen, DashTeal)
                    val heights = listOf(0.45f, 0.72f, 0.58f, 1f)
                    val barW = size.width / 6.2f
                    val gap = barW * 0.55f
                    colors.forEachIndexed { idx, col ->
                        val h = size.height * heights[idx]
                        drawRoundRect(
                            color = col,
                            topLeft = Offset(idx * (barW + gap), size.height - h),
                            size = Size(barW, h),
                            cornerRadius = CornerRadius(4f, 4f),
                        )
                    }
                }
            }

            // 4-column animated vertical bar chart
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                bars.forEach { bar ->
                    val ratio = when {
                        bar.total == 0 -> 0.14f
                        bar.mastered == 0 -> 0.22f
                        else -> (bar.mastered.toFloat() / bar.total.toFloat()).coerceIn(0.35f, 1f)
                    }
                    val animatedHeight by animateFloatAsState(
                        targetValue = ratio,
                        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
                        label = "bar_${bar.code}",
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                    ) {
                        Text(
                            text = stringResource(R.string.dashboard_word_count_short, bar.mastered, bar.total),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(86.dp),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                // Faint track column
                                drawRoundRect(
                                    color = bar.color.copy(alpha = 0.14f),
                                    topLeft = Offset(size.width * 0.12f, 0f),
                                    size = Size(size.width * 0.76f, size.height),
                                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                                )
                                // Filled live mastery bar
                                val filledH = (size.height * animatedHeight).coerceAtLeast(14.dp.toPx())
                                drawRoundRect(
                                    color = if (bar.mastered > 0) bar.color else bar.color.copy(alpha = 0.45f),
                                    topLeft = Offset(size.width * 0.12f, size.height - filledH),
                                    size = Size(size.width * 0.76f, filledH),
                                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = bar.code,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = bar.subtitle,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LearningSummaryCard(
    totalScore: Int,
    maxScore: Int,
    masteredWords: Int,
    totalWords: Int,
    averageAccuracy: Int,
    recentActivities: List<LearningActivity>,
    words: List<Vocabulary>,
    onSelectWord: (Int) -> Unit,
) {
    val scoreRatio = if (maxScore == 0) 0f else totalScore.toFloat() / maxScore.toFloat()
    val wordRatio = if (totalWords == 0) 0f else masteredWords.toFloat() / totalWords.toFloat()
    val accuracyRatio = averageAccuracy.toFloat() / 100f

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = SummaryCardBg,
        border = BorderStroke(1.5.dp, SummaryCardBorder),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_summary_card"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.dashboard_summary_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
            )

            // 3 Donut Ring Gauges matching screenshot
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Top,
            ) {
                DonutGauge(
                    mainValue = totalScore.toString(),
                    subValue = "/ $maxScore",
                    caption = stringResource(R.string.dashboard_ring_score),
                    progress = scoreRatio,
                    color = DashTeal,
                    modifier = Modifier.weight(1f),
                )
                DonutGauge(
                    mainValue = masteredWords.toString(),
                    subValue = "/ $totalWords",
                    caption = stringResource(R.string.dashboard_ring_words),
                    progress = wordRatio,
                    color = DashOrange,
                    modifier = Modifier.weight(1f),
                )
                DonutGauge(
                    mainValue = "$averageAccuracy%",
                    subValue = "/ 100",
                    caption = stringResource(R.string.dashboard_ring_accuracy),
                    progress = accuracyRatio,
                    color = DashPurple,
                    modifier = Modifier.weight(1f),
                )
            }

            HorizontalDivider(color = MaterialTheme.extendedColors.cardBorder.copy(alpha = 0.7f))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.dashboard_recent_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )

                if (recentActivities.isEmpty()) {
                    Text(
                        text = stringResource(R.string.dashboard_recent_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    recentActivities.forEach { activity ->
                        val wordIndex = words.indexOfFirst { it.word == activity.word }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = wordIndex >= 0) {
                                    if (wordIndex >= 0) onSelectWord(wordIndex)
                                }
                                .padding(vertical = 4.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = MaterialTheme.extendedColors.star,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = stringResource(
                                    R.string.dashboard_recent_item,
                                    activity.timestampLabel,
                                    activity.word,
                                    activity.points,
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DonutGauge(
    mainValue: String,
    subValue: String,
    caption: String,
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (progress.coerceIn(0f, 1f)) * 360f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "donut_$caption",
    )
    val trackColor = MaterialTheme.extendedColors.cardBorder.copy(alpha = 0.55f)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier.size(84.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 8.dp.toPx()
                val inset = strokeWidth / 2f
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
                if (animatedSweep > 1f) {
                    drawArc(
                        color = color,
                        startAngle = -90f,
                        sweepAngle = animatedSweep,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = mainValue,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = subValue,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Text(
            text = caption,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun WordProgressCard(
    vocabulary: Vocabulary,
    writingStyle: WritingStyle,
    index: Int,
    onClick: () -> Unit,
) {
    val (cardBg, accentFg) = when (vocabulary.cefrLevel) {
        "A1" -> SyllableSkyBg.copy(alpha = 0.55f) to SyllableSkyFg
        "A2" -> SyllableMintBg.copy(alpha = 0.55f) to SyllableMintFg
        else -> SyllableLavenderBg.copy(alpha = 0.65f) to SyllableLavenderFg
    }
    val wordFont = if (writingStyle == WritingStyle.CURSIVE) DancingScriptFontFamily else FredokaFontFamily
    val wordSize = if (writingStyle == WritingStyle.CURSIVE) 26.sp else 20.sp

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        border = BorderStroke(1.5.dp, accentFg.copy(alpha = 0.2f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("progress_word_card_$index"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = if (vocabulary.mastered) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        contentDescription = null,
                        tint = if (vocabulary.mastered) {
                            MaterialTheme.extendedColors.star
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(24.dp),
                    )
                    Column {
                        Text(
                            text = vocabulary.word,
                            fontFamily = wordFont,
                            fontSize = wordSize,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "${vocabulary.cefrLevel} · ${vocabulary.syllables}",
                            style = MaterialTheme.typography.bodySmall,
                            color = DashTeal,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (vocabulary.mastered) {
                        MaterialTheme.extendedColors.successContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = if (vocabulary.mastered) {
                                MaterialTheme.extendedColors.onSuccessContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = stringResource(
                                if (vocabulary.mastered) R.string.progress_status_done else R.string.progress_status_open
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (vocabulary.mastered) {
                                MaterialTheme.extendedColors.onSuccessContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.progress_score_label, vocabulary.earnedScore, vocabulary.bestAccuracy),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
