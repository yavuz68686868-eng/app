package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LetterCheckResult
import com.example.data.LetterCheckStatus
import com.example.data.PracticeMode
import com.example.data.WritingStyle
import com.example.ui.components.AnimatedBeeMascot
import com.example.ui.components.ButterflyBadge
import com.example.ui.components.InkStroke
import com.example.ui.components.InteractiveTracingPad
import com.example.ui.components.TracingMetrics
import com.example.ui.components.drawButterfly
import com.example.ui.components.drawConfettiCluster
import com.example.ui.components.drawSoftCloud
import com.example.ui.components.drawStarShape
import com.example.ui.theme.BeeYellow
import com.example.ui.theme.ButterflyBlue
import com.example.ui.theme.ButterflyOrange
import com.example.ui.theme.ButterflyPink
import com.example.ui.theme.ButterflyPurple
import com.example.ui.theme.CloudBlue
import com.example.ui.theme.CornerCoral
import com.example.ui.theme.CornerLavender
import com.example.ui.theme.CornerMint
import com.example.ui.theme.DancingScriptFontFamily
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.HeaderSkyBlue
import com.example.ui.theme.extendedColors

@Composable
fun TrainingScreen(
    uiState: VocabularyUiState,
    isSpeaking: Boolean,
    isLoadingAudio: Boolean,
    onStrokesChanged: (List<InkStroke>, TracingMetrics) -> Unit,
    onTypedAnswerChanged: (String) -> Unit,
    onPracticeModeSelected: (PracticeMode) -> Unit,
    onClearAttempt: () -> Unit,
    onToggleSyllables: () -> Unit,
    onWritingStyleSelected: (WritingStyle) -> Unit,
    onPrimaryAction: () -> Unit,
    onSpeakWord: (String) -> Unit,
    onSpeakWordSlow: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentWord = uiState.currentWord
    val hasAttempt = when (uiState.practiceMode) {
        PracticeMode.TRACE -> uiState.strokes.isNotEmpty()
        PracticeMode.TYPE -> uiState.typedAnswer.isNotEmpty()
    }
    val canAdvance = uiState.feedback is CheckFeedback.Perfect ||
        uiState.feedback is CheckFeedback.WrongCapitalization

    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Bright sunny storybook decorative canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFFFFBEA), Color(0xFFF0FAFF)),
                ),
            )

            val wavePath = Path().apply {
                moveTo(0f, 0f)
                lineTo(w, 0f)
                lineTo(w, h * 0.22f)
                quadraticTo(w * 0.72f, h * 0.16f, w * 0.48f, h * 0.22f)
                quadraticTo(w * 0.22f, h * 0.27f, 0f, h * 0.19f)
                close()
            }
            drawPath(
                path = wavePath,
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFFFFF1C7), Color(0xFFFFE4EC), Color(0xFFE0F2FE)),
                ),
            )

            drawSoftCloud(center = Offset(w * 0.08f, h * 0.145f), scale = w * 0.11f, color = CloudBlue)
            drawStarShape(center = Offset(w * 0.23f, h * 0.18f), outerRadius = 10.dp.toPx(), color = BeeYellow, rotationDeg = 12f)
            drawStarShape(center = Offset(w * 0.79f, h * 0.04f), outerRadius = 8.dp.toPx(), color = BeeYellow, rotationDeg = -14f)
            drawStarShape(center = Offset(w * 0.40f, h * 0.03f), outerRadius = 6.dp.toPx(), color = ButterflyOrange, rotationDeg = 20f)

            drawCircle(color = CornerCoral, radius = w * 0.12f, center = Offset(w * 1.03f, h * 0.12f))
            drawCircle(color = CornerLavender.copy(alpha = 0.65f), radius = w * 0.08f, center = Offset(w * 0.98f, h * 0.04f))
            drawCircle(color = CornerMint.copy(alpha = 0.45f), radius = w * 0.06f, center = Offset(w * 0.01f, h * 0.03f))

            drawButterfly(Offset(w * 0.11f, h * 0.085f), 8.dp.toPx(), CornerCoral, BeeYellow, -20f)
            drawButterfly(Offset(w * 0.36f, h * 0.045f), 8.dp.toPx(), ButterflyPink, BeeYellow, 18f)
            drawButterfly(Offset(w * 0.61f, h * 0.04f), 8.dp.toPx(), ButterflyOrange, ButterflyPurple, -12f)
            drawButterfly(Offset(w * 0.84f, h * 0.075f), 11.5.dp.toPx(), ButterflyBlue, BeeYellow, 22f)

            drawCircle(color = HeaderSkyBlue.copy(alpha = 0.85f), radius = w * 0.18f, center = Offset(w * 0.01f, h * 0.99f))
            drawCircle(color = CornerCoral.copy(alpha = 0.90f), radius = w * 0.11f, center = Offset(w * 0.14f, h * 1.01f))
            drawCircle(color = CornerMint.copy(alpha = 0.80f), radius = w * 0.09f, center = Offset(w * 0.25f, h * 1.02f))
            drawCircle(color = BeeYellow.copy(alpha = 0.92f), radius = w * 0.16f, center = Offset(w * 0.99f, h * 0.99f))
            drawCircle(color = CornerLavender.copy(alpha = 0.80f), radius = w * 0.10f, center = Offset(w * 0.86f, h * 1.01f))
            drawCircle(color = ButterflyBlue.copy(alpha = 0.72f), radius = w * 0.07f, center = Offset(w * 0.76f, h * 1.02f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .padding(bottom = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // 1. Hero word band (tap word to toggle syllables)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 0.dp)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(
                    targetState = Triple(currentWord.word, uiState.showSyllables, uiState.writingStyle),
                    transitionSpec = {
                        (fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                            scaleIn(initialScale = 0.92f)).togetherWith(fadeOut())
                    },
                    label = "hero_word",
                ) { (word, showSyllables, style) ->
                    val display = if (showSyllables) currentWord.syllables else word
                    val fontFamily = if (style == WritingStyle.CURSIVE) DancingScriptFontFamily else FredokaFontFamily
                    val heroSize = when {
                        style == WritingStyle.PRINT && display.length >= 16 -> 26.sp
                        style == WritingStyle.PRINT && display.length >= 12 -> 32.sp
                        style == WritingStyle.PRINT -> 38.sp
                        display.length >= 16 -> 34.sp
                        display.length >= 12 -> 44.sp
                        else -> 50.sp
                    }
                    Text(
                        text = display,
                        fontFamily = fontFamily,
                        fontSize = heroSize,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onToggleSyllables)
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("hero_word_text"),
                    )
                }

                ButterflyBadge(
                    primaryColor = ButterflyPink,
                    accentColor = BeeYellow,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 2.dp)
                        .size(40.dp),
                )
            }

            // Colorful pill switcher: Schreibschrift | Normale Schrift
            WritingStyleSwitcher(
                selectedStyle = uiState.writingStyle,
                onSelect = onWritingStyleSelected,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 20.dp),
            )

            // 2. Friendly "Kinderstimme" audio player replacing static Nachspuren strip
            FriendlyVoiceCard(
                word = currentWord.word,
                syllables = currentWord.syllables,
                isSpeaking = isSpeaking,
                isLoadingAudio = isLoadingAudio,
                selectedMode = uiState.practiceMode,
                onPlayNormal = { onSpeakWord(currentWord.word) },
                onPlaySlow = { onSpeakWordSlow(currentWord.syllables.replace("·", ", ")) },
                onSelectMode = onPracticeModeSelected,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
            )

            // 3. "Dein Versuch:" — Interactive Tracing Pad OR Real Spelling Check Input
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.tracing_attempt_label),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    if (hasAttempt) {
                        IconButton(
                            onClick = onClearAttempt,
                            modifier = Modifier.testTag("clear_tracing_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = stringResource(R.string.tracing_clear_desc),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.height(48.dp))
                    }
                }

                if (uiState.practiceMode == PracticeMode.TRACE) {
                    InteractiveTracingPad(
                        word = currentWord.word,
                        writingStyle = uiState.writingStyle,
                        strokes = uiState.strokes,
                        onStrokesChanged = onStrokesChanged,
                    )
                    if (uiState.letterResults.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        LetterCheckRow(
                            letterResults = uiState.letterResults,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp),
                        )
                    }
                } else {
                    TypingCheckArea(
                        typedAnswer = uiState.typedAnswer,
                        letterResults = uiState.letterResults,
                        hasError = uiState.feedback is CheckFeedback.SpellingMismatch,
                        onValueChange = onTypedAnswerChanged,
                        onSubmit = onPrimaryAction,
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // 4. Detailed check feedback bubble + animated bee mascot + confetti
            FeedbackMascotRow(
                feedback = uiState.feedback,
                practiceMode = uiState.practiceMode,
                isSyncing = uiState.isSyncing,
                lastSyncedWord = uiState.lastSyncedWord,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 5. Big friendly grass-green pill CTA button ("ÜBERPRÜFEN ✓" / "WEITER →")
            Button(
                onClick = onPrimaryAction,
                enabled = !uiState.isCheckingHandwriting,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.extendedColors.success,
                    contentColor = Color.White,
                    disabledContainerColor = MaterialTheme.extendedColors.success.copy(alpha = 0.72f),
                    disabledContentColor = Color.White,
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                contentPadding = PaddingValues(vertical = 14.dp, horizontal = 24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .height(56.dp)
                    .testTag("check_answer_button"),
            ) {
                Text(
                    text = stringResource(
                        when {
                            uiState.isCheckingHandwriting -> R.string.tracing_checking_button
                            canAdvance -> R.string.tracing_next_button
                            else -> R.string.tracing_check_button
                        }
                    ),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                    ),
                )
                Spacer(modifier = Modifier.width(8.dp))
                if (uiState.isCheckingHandwriting) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.4.dp,
                        modifier = Modifier.size(20.dp),
                    )
                } else {
                    Icon(
                        imageVector = if (canAdvance) Icons.AutoMirrored.Filled.ArrowForward else Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TypingCheckArea(
    typedAnswer: String,
    letterResults: List<LetterCheckResult>,
    hasError: Boolean,
    onValueChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = typedAnswer,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = stringResource(R.string.typing_input_hint),
                    style = MaterialTheme.typography.bodyLarge,
                )
            },
            singleLine = true,
            isError = hasError,
            shape = RoundedCornerShape(20.dp),
            textStyle = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
            ),
            trailingIcon = {
                if (typedAnswer.isNotEmpty()) {
                    IconButton(
                        onClick = { onValueChange("") },
                        modifier = Modifier.testTag("clear_answer_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.typing_clear_desc),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = MaterialTheme.extendedColors.headerBar,
                unfocusedBorderColor = MaterialTheme.extendedColors.lineGuide,
            ),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { onSubmit() }),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("answer_input"),
        )

        if (letterResults.isNotEmpty()) {
            LetterCheckRow(
                letterResults = letterResults,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LetterCheckRow(
    letterResults: List<LetterCheckResult>,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.testTag("letter_check_row"),
    ) {
        letterResults.forEach { result ->
            val (bg, fg) = when (result.status) {
                LetterCheckStatus.CORRECT -> Color(0xFFDCFCE7) to Color(0xFF15803D)
                LetterCheckStatus.WRONG_CASE -> Color(0xFFFEF3C7) to Color(0xFF92400E)
                LetterCheckStatus.WRONG, LetterCheckStatus.MISSING -> Color(0xFFFFE4E6) to Color(0xFFBE123C)
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = bg,
                border = BorderStroke(1.dp, fg.copy(alpha = 0.3f)),
            ) {
                Text(
                    text = if (result.status == LetterCheckStatus.MISSING) "?" else result.char.toString(),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = fg,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                )
            }
        }
    }
}

@Composable
private fun PracticeModeChips(
    selectedMode: PracticeMode,
    onSelect: (PracticeMode) -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = { onSelect(PracticeMode.TRACE) },
            modifier = Modifier.testTag("mode_trace_button"),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (selectedMode == PracticeMode.TRACE) Color(0xFFE0F2FE) else Color.White,
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (selectedMode == PracticeMode.TRACE) Color(0xFF0EA5E9) else Color(0xFFCBD5E1),
                ),
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = stringResource(R.string.mode_trace),
                    tint = if (selectedMode == PracticeMode.TRACE) Color(0xFF0284C7) else Color(0xFF64748B),
                    modifier = Modifier
                        .padding(6.dp)
                        .size(18.dp),
                )
            }
        }
        IconButton(
            onClick = { onSelect(PracticeMode.TYPE) },
            modifier = Modifier.testTag("mode_type_button"),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (selectedMode == PracticeMode.TYPE) Color(0xFFF3E8FF) else Color.White,
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (selectedMode == PracticeMode.TYPE) Color(0xFFA855F7) else Color(0xFFCBD5E1),
                ),
            ) {
                Icon(
                    imageVector = Icons.Default.Keyboard,
                    contentDescription = stringResource(R.string.mode_type),
                    tint = if (selectedMode == PracticeMode.TYPE) Color(0xFF7E22CE) else Color(0xFF64748B),
                    modifier = Modifier
                        .padding(6.dp)
                        .size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun FeedbackMascotRow(
    feedback: CheckFeedback,
    practiceMode: PracticeMode,
    isSyncing: Boolean,
    lastSyncedWord: String?,
    modifier: Modifier = Modifier,
) {
    val isPerfect = feedback is CheckFeedback.Perfect || feedback is CheckFeedback.WrongCapitalization
    val isError = feedback is CheckFeedback.SpellingMismatch ||
        feedback is CheckFeedback.HandwritingMismatch ||
        feedback is CheckFeedback.Unreadable ||
        feedback is CheckFeedback.RecognitionError ||
        feedback is CheckFeedback.StraightLine ||
        feedback is CheckFeedback.OutsideLines ||
        feedback is CheckFeedback.TooShort

    val titleText = when (feedback) {
        CheckFeedback.Ready -> stringResource(R.string.bubble_ready_title)
        CheckFeedback.Checking -> stringResource(R.string.bubble_checking_title)
        CheckFeedback.Empty -> stringResource(R.string.bubble_empty_title)
        CheckFeedback.TooShort, CheckFeedback.StraightLine, CheckFeedback.OutsideLines ->
            stringResource(R.string.bubble_retry_title)
        is CheckFeedback.Unreadable -> stringResource(R.string.bubble_unreadable_title)
        is CheckFeedback.HandwritingMismatch ->
            stringResource(R.string.bubble_handwriting_mismatch_title, feedback.recognizedText)
        is CheckFeedback.RecognitionError -> stringResource(R.string.bubble_recognition_error_title)
        is CheckFeedback.SpellingMismatch -> stringResource(R.string.bubble_spelling_error_title)
        is CheckFeedback.WrongCapitalization -> stringResource(R.string.bubble_caps_title)
        is CheckFeedback.Perfect -> stringResource(R.string.bubble_perfect_title)
    }

    val subtitleText = when (feedback) {
        CheckFeedback.Ready -> stringResource(
            if (practiceMode == PracticeMode.TRACE) R.string.bubble_ready_subtitle else R.string.bubble_ready_type_subtitle
        )
        CheckFeedback.Checking -> stringResource(R.string.bubble_checking_subtitle)
        CheckFeedback.Empty -> stringResource(
            if (practiceMode == PracticeMode.TRACE) R.string.bubble_empty_subtitle else R.string.bubble_empty_type_subtitle
        )
        CheckFeedback.TooShort -> stringResource(R.string.bubble_retry_subtitle)
        CheckFeedback.StraightLine -> stringResource(R.string.bubble_straight_line_subtitle)
        CheckFeedback.OutsideLines -> stringResource(R.string.bubble_outside_lines_subtitle)
        is CheckFeedback.Unreadable ->
            feedback.detail.ifBlank { stringResource(R.string.bubble_unreadable_subtitle) }
        is CheckFeedback.HandwritingMismatch ->
            stringResource(
                R.string.bubble_handwriting_mismatch_subtitle,
                feedback.correctCount,
                feedback.totalCount,
                feedback.accuracy,
            )
        is CheckFeedback.RecognitionError -> feedback.message
        is CheckFeedback.SpellingMismatch ->
            stringResource(R.string.bubble_spelling_error_subtitle, feedback.correctCount, feedback.totalCount)
        is CheckFeedback.WrongCapitalization ->
            stringResource(R.string.bubble_caps_subtitle, feedback.firstChar.toString())
        is CheckFeedback.Perfect ->
            stringResource(R.string.bubble_perfect_subtitle, feedback.accuracy)
    }

    Box(
        modifier = modifier.height(94.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawConfettiCluster(
                origin = Offset(size.width * 0.28f, size.height * 0.50f),
                scale = size.height * 0.72f,
                showExtra = feedback is CheckFeedback.Perfect,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(modifier = Modifier.width(34.dp))

            AnimatedContent(
                targetState = Triple(titleText, subtitleText, isPerfect to isError),
                transitionSpec = {
                    (fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                        scaleIn(
                            initialScale = 0.85f,
                            animationSpec = spring(dampingRatio = 0.6f),
                        )).togetherWith(fadeOut())
                },
                label = "bubble_anim",
            ) { (title, subtitle, flags) ->
                val (perfectFlag, errorFlag) = flags
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shadowElevation = 4.dp,
                    border = BorderStroke(
                        width = if (perfectFlag || errorFlag) 1.8.dp else 1.dp,
                        color = when {
                            perfectFlag -> MaterialTheme.extendedColors.success.copy(alpha = 0.55f)
                            errorFlag -> MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                            else -> MaterialTheme.extendedColors.cardBorder
                        },
                    ),
                    modifier = Modifier.testTag("feedback_bubble"),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                            ),
                            color = when {
                                errorFlag -> MaterialTheme.colorScheme.error
                                perfectFlag -> MaterialTheme.extendedColors.onSuccessContainer
                                else -> MaterialTheme.colorScheme.onBackground
                            },
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        if (isPerfect && (isSyncing || lastSyncedWord != null)) {
                            Text(
                                text = stringResource(
                                    if (isSyncing) R.string.bubble_syncing else R.string.bubble_sync_saved
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.extendedColors.success,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            AnimatedBeeMascot(
                excited = isPerfect,
                modifier = Modifier.size(82.dp),
            )
        }
    }
}

@Composable
private fun FriendlyVoiceCard(
    word: String,
    syllables: String,
    isSpeaking: Boolean,
    isLoadingAudio: Boolean,
    selectedMode: PracticeMode,
    onPlayNormal: () -> Unit,
    onPlaySlow: () -> Unit,
    onSelectMode: (PracticeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isActive = isSpeaking || isLoadingAudio
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = if (isActive) Color(0xFFE0F7FF) else Color(0xFFF2FAFF),
        border = BorderStroke(
            width = if (isActive) 2.dp else 1.5.dp,
            color = if (isActive) Color(0xFF0EA5E9) else Color(0xFFBAE6FD),
        ),
        shadowElevation = 2.dp,
        modifier = modifier.testTag("kinderstimme_card"),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        tint = Color(0xFF0284C7),
                        modifier = Modifier.size(22.dp),
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.tracing_label),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        if (isLoadingAudio) {
                            Text(
                                text = stringResource(R.string.voice_loading_status),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF0284C7),
                            )
                        } else if (isSpeaking) {
                            Text(
                                text = stringResource(R.string.voice_playing_status),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF0284C7),
                            )
                        }
                    }
                }

                PracticeModeChips(
                    selectedMode = selectedMode,
                    onSelect = onSelectMode,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = onPlayNormal,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0EA5E9),
                        contentColor = Color.White,
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(48.dp)
                        .testTag("audio_button"),
                ) {
                    if (isLoadingAudio) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = stringResource(R.string.tracing_audio_desc),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.voice_play_button),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                Button(
                    onClick = onPlaySlow,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFEF08A),
                        contentColor = Color(0xFF854D0E),
                    ),
                    border = BorderStroke(1.2.dp, Color(0xFFFACC15)),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("audio_slow_button"),
                ) {
                    Text(
                        text = stringResource(R.string.voice_slow_button),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun WritingStyleSwitcher(
    selectedStyle: WritingStyle,
    onSelect: (WritingStyle) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.94f),
        border = BorderStroke(1.5.dp, MaterialTheme.extendedColors.lineGuide.copy(alpha = 0.7f)),
        shadowElevation = 2.dp,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StylePillButton(
                label = stringResource(R.string.style_cursive),
                selected = selectedStyle == WritingStyle.CURSIVE,
                activeBg = Color(0xFF0EA5E9),
                onClick = { onSelect(WritingStyle.CURSIVE) },
                isCursivePreview = true,
                tag = "style_cursive_button",
            )
            StylePillButton(
                label = stringResource(R.string.style_print),
                selected = selectedStyle == WritingStyle.PRINT,
                activeBg = Color(0xFFA855F7),
                onClick = { onSelect(WritingStyle.PRINT) },
                isCursivePreview = false,
                tag = "style_print_button",
            )
        }
    }
}

@Composable
private fun StylePillButton(
    label: String,
    selected: Boolean,
    activeBg: Color,
    isCursivePreview: Boolean,
    onClick: () -> Unit,
    tag: String,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) activeBg else Color.Transparent,
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag(tag),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                fontFamily = if (isCursivePreview) DancingScriptFontFamily else FredokaFontFamily,
                fontSize = if (isCursivePreview) 18.sp else 14.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}
