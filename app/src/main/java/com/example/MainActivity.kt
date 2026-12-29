package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.GermanSpeechPlayer
import com.example.audio.configureAppCheck
import com.example.ui.AppDestination
import com.example.ui.ProfileBottomSheet
import com.example.ui.ProgressScreen
import com.example.ui.ReadingScreen
import com.example.ui.TrainingScreen
import com.example.ui.VocabularyViewModel
import com.example.ui.theme.VokabeltrainerTheme
import com.example.ui.theme.extendedColors

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            VokabeltrainerTheme {
                SchreibschriftMeisterApp()
            }
        }
    }
}

@Composable
fun SchreibschriftMeisterApp(
    viewModel: VocabularyViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val speechPlayer = remember(context) { GermanSpeechPlayer(context) }
    val isSpeaking by speechPlayer.isSpeaking.collectAsStateWithLifecycle()
    val isLoadingAudio by speechPlayer.isLoading.collectAsStateWithLifecycle()
    DisposableEffect(speechPlayer) {
        onDispose { speechPlayer.release() }
    }

    androidx.compose.runtime.LaunchedEffect(speechPlayer) {
        speechPlayer.errors.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val speakText: (String) -> Unit = { text ->
        speechPlayer.speak(text, slow = false)
    }

    val speakTextSlow: (String) -> Unit = { text ->
        speechPlayer.speak(text, slow = true)
    }

    androidx.compose.runtime.LaunchedEffect(uiState.feedback) {
        when (uiState.feedback) {
            is com.example.ui.CheckFeedback.Perfect -> speechPlayer.speak("Perfekt! Toll gemacht!", slow = false)
            is com.example.ui.CheckFeedback.WrongCapitalization -> speechPlayer.speak("Fast perfekt! Achte auf den Großbuchstaben.", slow = false)
            else -> Unit
        }
    }

    val canNavigateBack = uiState.currentDestination != AppDestination.HOME || uiState.currentIndex > 0

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.extendedColors.paperBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        },
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                            colors = listOf(
                                MaterialTheme.extendedColors.headerBar,
                                MaterialTheme.extendedColors.headerBarEnd,
                            ),
                        ),
                    )
                    .statusBarsPadding()
                    .height(58.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(
                        onClick = { viewModel.navigateBack() },
                        enabled = canNavigateBack,
                        modifier = Modifier.testTag("header_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = stringResource(R.string.header_back_desc),
                            tint = Color.White.copy(alpha = if (canNavigateBack) 1f else 0.78f),
                            modifier = Modifier.size(30.dp),
                        )
                    }

                    Text(
                        text = stringResource(R.string.app_header_title),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 21.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    IconButton(
                        onClick = viewModel::openProfileSheet,
                        modifier = Modifier.testTag("profile_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.header_settings_desc),
                            tint = Color.White,
                            modifier = Modifier.size(25.dp),
                        )
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = Color.White,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.navigationBarsPadding()) {
                    HorizontalDivider(color = MaterialTheme.extendedColors.cardBorder.copy(alpha = 0.7f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(62.dp)
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BottomTabIcon(
                            icon = Icons.Filled.Home,
                            contentDescription = stringResource(R.string.nav_home),
                            selected = uiState.currentDestination == AppDestination.HOME,
                            activeColor = Color(0xFF0284C7),
                            activeBg = Color(0xFFE0F2FE),
                            onClick = { viewModel.navigateTo(AppDestination.HOME) },
                            tag = "nav_home_item",
                        )
                        BottomTabIcon(
                            icon = Icons.Filled.BarChart,
                            contentDescription = stringResource(R.string.nav_progress),
                            selected = uiState.currentDestination == AppDestination.PROGRESS,
                            activeColor = Color(0xFF9333EA),
                            activeBg = Color(0xFFF3E8FF),
                            onClick = { viewModel.navigateTo(AppDestination.PROGRESS) },
                            tag = "nav_progress_item",
                        )
                        BottomTabIcon(
                            icon = Icons.AutoMirrored.Filled.Article,
                            contentDescription = stringResource(R.string.nav_reading),
                            selected = uiState.currentDestination == AppDestination.READING,
                            activeColor = Color(0xFFEA580C),
                            activeBg = Color(0xFFFFEDD5),
                            onClick = { viewModel.navigateTo(AppDestination.READING) },
                            tag = "nav_reading_item",
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        AnimatedContent(
            targetState = uiState.currentDestination,
            transitionSpec = { fadeIn().togetherWith(fadeOut()) },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            label = "screen_switch",
        ) { destination ->
            when (destination) {
                AppDestination.HOME -> TrainingScreen(
                    uiState = uiState,
                    isSpeaking = isSpeaking,
                    isLoadingAudio = isLoadingAudio,
                    onStrokesChanged = viewModel::onStrokesChanged,
                    onTypedAnswerChanged = viewModel::onTypedAnswerChanged,
                    onPracticeModeSelected = viewModel::setPracticeMode,
                    onClearAttempt = viewModel::clearCurrentAttempt,
                    onToggleSyllables = viewModel::toggleSyllables,
                    onWritingStyleSelected = viewModel::setWritingStyle,
                    onPrimaryAction = viewModel::onPrimaryAction,
                    onSpeakWord = speakText,
                    onSpeakWordSlow = speakTextSlow,
                )

                AppDestination.PROGRESS -> ProgressScreen(
                    uiState = uiState,
                    onPracticeWord = viewModel::selectWord,
                    onRestartTraining = viewModel::restartTraining,
                    onBackHome = { viewModel.navigateTo(AppDestination.HOME) },
                )

                AppDestination.READING -> ReadingScreen(
                    uiState = uiState,
                    onSpeakText = speakText,
                    onSelectWordForPractice = viewModel::selectWord,
                    onRestartTraining = viewModel::restartTraining,
                    onBackToTraining = { viewModel.navigateTo(AppDestination.HOME) },
                )
            }
        }

        if (uiState.showProfileSheet) {
            ProfileBottomSheet(
                profile = uiState.profile,
                writingStyle = uiState.writingStyle,
                onWritingStyleSelected = viewModel::setWritingStyle,
                onDismiss = viewModel::closeProfileSheet,
                onSave = viewModel::updateProfile,
            )
        }
    }
}

@Composable
private fun BottomTabIcon(
    icon: ImageVector,
    contentDescription: String,
    selected: Boolean,
    activeColor: Color,
    activeBg: Color,
    onClick: () -> Unit,
    tag: String,
) {
    Box(
        modifier = Modifier
            .size(64.dp, 48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(if (selected) activeBg else Color.Transparent)
            .clickable(onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (selected) activeColor else Color(0xFF94A3B8),
            modifier = Modifier.size(29.dp),
        )
    }
}
