package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Vocabulary
import com.example.data.WritingStyle
import com.example.ui.theme.DancingScriptFontFamily
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.extendedColors

@Composable
fun ReadingScreen(
    uiState: VocabularyUiState,
    onSpeakText: (String) -> Unit,
    onSelectWordForPractice: (Int) -> Unit,
    onRestartTraining: () -> Unit,
    onBackToTraining: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBackToTraining() }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_reading_banner)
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
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.extendedColors.cardBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                AsyncImage(
                    model = R.drawable.img_reading_banner,
                    contentDescription = stringResource(R.string.reading_banner_desc),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f),
                )
            }

            Surface(
                shape = RoundedCornerShape(26.dp),
                color = com.example.ui.theme.ReadingCardTint,
                border = BorderStroke(1.5.dp, com.example.ui.theme.ReadingCardBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (uiState.allMastered) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.extendedColors.hintContainer,
                            border = BorderStroke(1.5.dp, MaterialTheme.extendedColors.star.copy(alpha = 0.55f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = MaterialTheme.extendedColors.star,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = stringResource(R.string.reading_completed_chip, uiState.words.size),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.extendedColors.onHintContainer,
                                )
                            }
                        }
                    }

                    Text(
                        text = stringResource(R.string.reading_summary_heading),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    Text(
                        text = stringResource(R.string.reading_summary_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    HorizontalDivider(color = MaterialTheme.extendedColors.cardBorder)

                    Text(
                        text = uiState.combinedReadingText,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.testTag("reading_summary_text"),
                    )

                    FilledTonalButton(
                        onClick = { onSpeakText(uiState.combinedReadingText) },
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("read_all_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.reading_read_all),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.reading_words_heading),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 4.dp),
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                uiState.words.forEachIndexed { index, vocab ->
                    ReadingWordCard(
                        vocabulary = vocab,
                        writingStyle = uiState.writingStyle,
                        index = index,
                        onSpeak = { onSpeakText("${vocab.word}. ${vocab.exampleSentence}") },
                        onClick = { onSelectWordForPractice(index) },
                    )
                }
            }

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
                    .testTag("restart_training_button"),
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.reading_restart_button),
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ReadingWordCard(
    vocabulary: Vocabulary,
    writingStyle: WritingStyle,
    index: Int,
    onSpeak: () -> Unit,
    onClick: () -> Unit,
) {
    val tintColors = listOf(
        com.example.ui.theme.SyllableSkyBg.copy(alpha = 0.55f) to com.example.ui.theme.SyllableSkyFg,
        com.example.ui.theme.SyllableMintBg.copy(alpha = 0.55f) to com.example.ui.theme.SyllableMintFg,
        com.example.ui.theme.SyllableLavenderBg.copy(alpha = 0.6f) to com.example.ui.theme.SyllableLavenderFg,
    )
    val (bg, accent) = tintColors[index % tintColors.size]
    val wordFont = if (writingStyle == WritingStyle.CURSIVE) DancingScriptFontFamily else FredokaFontFamily
    val wordSize = if (writingStyle == WritingStyle.CURSIVE) 28.sp else 21.sp

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = bg,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.22f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("reading_word_card_$index"),
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = if (vocabulary.mastered) Icons.Filled.Star else Icons.Outlined.StarOutline,
                contentDescription = null,
                tint = if (vocabulary.mastered) {
                    MaterialTheme.extendedColors.star
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(26.dp),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = vocabulary.word,
                    fontFamily = wordFont,
                    fontSize = wordSize,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = vocabulary.exampleSentence,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            IconButton(
                onClick = onSpeak,
                modifier = Modifier.testTag("reading_word_audio_$index"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = stringResource(R.string.tracing_audio_desc),
                    tint = MaterialTheme.extendedColors.headerIconActive,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}
