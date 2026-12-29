package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.HandwritingVerifier
import com.example.data.ApiService
import com.example.data.DemoVocabularyData
import com.example.data.LearningActivity
import com.example.data.LetterCheckResult
import com.example.data.LetterCheckStatus
import com.example.data.PracticeMode
import com.example.data.ProgressSyncPayload
import com.example.data.UserProfile
import com.example.data.Vocabulary
import com.example.data.WritingStyle
import com.example.ui.components.InkStroke
import com.example.ui.components.TracingMetrics
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private const val TAG = "VocabularyViewModel"

enum class AppDestination {
    HOME,
    PROGRESS,
    READING,
}

sealed interface CheckFeedback {
    data object Ready : CheckFeedback
    data object Checking : CheckFeedback
    data object Empty : CheckFeedback
    data object TooShort : CheckFeedback
    data object StraightLine : CheckFeedback
    data object OutsideLines : CheckFeedback
    data class Unreadable(val detail: String) : CheckFeedback
    data class HandwritingMismatch(
        val recognizedText: String,
        val correctCount: Int,
        val totalCount: Int,
        val accuracy: Int,
    ) : CheckFeedback
    data class RecognitionError(val message: String) : CheckFeedback
    data class SpellingMismatch(val correctCount: Int, val totalCount: Int, val accuracy: Int) : CheckFeedback
    data class WrongCapitalization(val firstChar: Char, val accuracy: Int) : CheckFeedback
    data class Perfect(val accuracy: Int) : CheckFeedback
}

data class VocabularyUiState(
    val profile: UserProfile = DemoVocabularyData.profile,
    val words: List<Vocabulary> = DemoVocabularyData.words,
    val currentIndex: Int = 0,
    val practiceMode: PracticeMode = PracticeMode.TRACE,
    val strokes: List<InkStroke> = emptyList(),
    val tracingMetrics: TracingMetrics = TracingMetrics(),
    val typedAnswer: String = "",
    val letterResults: List<LetterCheckResult> = emptyList(),
    val recognizedText: String? = null,
    val isCheckingHandwriting: Boolean = false,
    val showSyllables: Boolean = false,
    val feedback: CheckFeedback = CheckFeedback.Ready,
    val isSyncing: Boolean = false,
    val lastSyncedWord: String? = null,
    val currentDestination: AppDestination = AppDestination.HOME,
    val showProfileSheet: Boolean = false,
    val recentActivities: List<LearningActivity> = emptyList(),
    val writingStyle: WritingStyle = WritingStyle.CURSIVE,
) {
    val currentWord: Vocabulary
        get() = words.getOrElse(currentIndex) { words.first() }

    val masteredCount: Int
        get() = words.count { it.mastered }

    val totalScore: Int
        get() = words.sumOf { it.earnedScore }

    val maxPossibleScore: Int
        get() = words.size * 100

    val averageAccuracy: Int
        get() {
            val attempted = words.filter { it.bestAccuracy > 0 }
            return if (attempted.isEmpty()) 0 else attempted.map { it.bestAccuracy }.average().roundToInt()
        }

    val streakDays: Int
        get() = if (masteredCount > 0) 1 else 0

    val combinedReadingText: String
        get() = words.joinToString(separator = " ") { it.exampleSentence }

    val allMastered: Boolean
        get() = words.isNotEmpty() && words.all { it.mastered }

    fun masteredCountForLevel(cefr: String): Int {
        return if (cefr == "B2+") {
            words.count { it.mastered && (it.cefrLevel == "B2" || it.cefrLevel == "C1" || it.cefrLevel == "B2+") }
        } else {
            words.count { it.mastered && it.cefrLevel == cefr }
        }
    }

    fun totalCountForLevel(cefr: String): Int {
        return if (cefr == "B2+") {
            words.count { it.cefrLevel == "B2" || it.cefrLevel == "C1" || it.cefrLevel == "B2+" }
        } else {
            words.count { it.cefrLevel == cefr }
        }
    }
}

class VocabularyViewModel(
    private val apiService: ApiService = ApiService(),
    private val handwritingVerifier: HandwritingVerifier = HandwritingVerifier(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(VocabularyUiState())
    val uiState: StateFlow<VocabularyUiState> = _uiState.asStateFlow()

    private var syncJob: Job? = null
    private var verifyJob: Job? = null

    fun setPracticeMode(mode: PracticeMode) {
        if (_uiState.value.practiceMode == mode) return
        verifyJob?.cancel()
        _uiState.update {
            it.copy(
                practiceMode = mode,
                feedback = CheckFeedback.Ready,
                letterResults = emptyList(),
                recognizedText = null,
                isCheckingHandwriting = false,
            )
        }
    }

    fun onStrokesChanged(newStrokes: List<InkStroke>, metrics: TracingMetrics) {
        verifyJob?.cancel()
        _uiState.update { state ->
            state.copy(
                strokes = newStrokes,
                tracingMetrics = metrics,
                letterResults = emptyList(),
                recognizedText = null,
                isCheckingHandwriting = false,
                feedback = if (state.feedback is CheckFeedback.Perfect) state.feedback else CheckFeedback.Ready,
            )
        }
    }

    fun onTypedAnswerChanged(value: String) {
        verifyJob?.cancel()
        _uiState.update { state ->
            state.copy(
                typedAnswer = value,
                letterResults = emptyList(),
                recognizedText = null,
                isCheckingHandwriting = false,
                feedback = if (state.feedback is CheckFeedback.Perfect) state.feedback else CheckFeedback.Ready,
            )
        }
    }

    fun clearCurrentAttempt() {
        verifyJob?.cancel()
        _uiState.update {
            it.copy(
                strokes = emptyList(),
                tracingMetrics = TracingMetrics(),
                typedAnswer = "",
                letterResults = emptyList(),
                recognizedText = null,
                isCheckingHandwriting = false,
                feedback = CheckFeedback.Ready,
            )
        }
    }

    fun toggleSyllables() {
        _uiState.update { it.copy(showSyllables = !it.showSyllables) }
    }

    fun setWritingStyle(style: WritingStyle) {
        if (_uiState.value.writingStyle == style) return
        verifyJob?.cancel()
        _uiState.update {
            it.copy(
                writingStyle = style,
                strokes = emptyList(),
                tracingMetrics = TracingMetrics(),
                letterResults = emptyList(),
                recognizedText = null,
                isCheckingHandwriting = false,
                feedback = CheckFeedback.Ready,
            )
        }
    }

    fun onPrimaryAction() {
        val state = _uiState.value
        if (state.isCheckingHandwriting) return
        if (state.feedback is CheckFeedback.Perfect || state.feedback is CheckFeedback.WrongCapitalization) {
            goToNextWordOrDashboard()
            return
        }

        when (state.practiceMode) {
            PracticeMode.TRACE -> verifyTracing(state)
            PracticeMode.TYPE -> verifyTypedWord(state)
        }
    }

    private fun verifyTracing(state: VocabularyUiState) {
        if (state.strokes.isEmpty()) {
            _uiState.update { it.copy(feedback = CheckFeedback.Empty, letterResults = emptyList(), recognizedText = null) }
            return
        }

        val target = state.currentWord.word
        val strokesSnapshot = state.strokes.toList()
        val widthPx = state.tracingMetrics.canvasWidthPx
        val heightPx = state.tracingMetrics.canvasHeightPx

        verifyJob?.cancel()
        _uiState.update {
            it.copy(
                isCheckingHandwriting = true,
                feedback = CheckFeedback.Checking,
                letterResults = emptyList(),
                recognizedText = null,
            )
        }

        verifyJob = viewModelScope.launch {
            try {
                val recognition = handwritingVerifier.recognize(
                    strokes = strokesSnapshot,
                    sourceWidthPx = widthPx,
                    sourceHeightPx = heightPx,
                )
                val readText = recognition.recognizedText.trim()

                if (!recognition.isLegibleWord || readText.isEmpty()) {
                    _uiState.update {
                        it.copy(
                            isCheckingHandwriting = false,
                            recognizedText = null,
                            letterResults = emptyList(),
                        )
                    }
                    recordAttempt(
                        accuracy = 0,
                        passed = false,
                        feedback = CheckFeedback.Unreadable(recognition.feedbackShort),
                    )
                    return@launch
                }

                val comparison = compareWords(target = target, actual = readText)
                _uiState.update {
                    it.copy(
                        isCheckingHandwriting = false,
                        recognizedText = readText,
                        letterResults = comparison.letterResults,
                    )
                }

                when {
                    readText == target -> {
                        recordAttempt(
                            accuracy = 100,
                            passed = true,
                            feedback = CheckFeedback.Perfect(100),
                        )
                    }
                    readText.equals(target, ignoreCase = true) -> {
                        val capScore = comparison.similarityPercent.coerceIn(85, 92)
                        recordAttempt(
                            accuracy = capScore,
                            passed = true,
                            feedback = CheckFeedback.WrongCapitalization(
                                firstChar = target.first(),
                                accuracy = capScore,
                            ),
                        )
                    }
                    else -> {
                        recordAttempt(
                            accuracy = comparison.similarityPercent.coerceAtMost(95),
                            passed = false,
                            feedback = CheckFeedback.HandwritingMismatch(
                                recognizedText = readText,
                                correctCount = comparison.exactMatches,
                                totalCount = target.length.coerceAtLeast(1),
                                accuracy = comparison.similarityPercent.coerceAtMost(95),
                            ),
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Handwriting verification timed out", e)
                _uiState.update {
                    it.copy(
                        isCheckingHandwriting = false,
                        feedback = CheckFeedback.RecognitionError("Zeitüberschreitung – bitte erneut prüfen."),
                    )
                }
            } catch (e: CancellationException) {
                _uiState.update { it.copy(isCheckingHandwriting = false) }
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Handwriting verification failed", e)
                _uiState.update {
                    it.copy(
                        isCheckingHandwriting = false,
                        feedback = CheckFeedback.RecognitionError(
                            e.localizedMessage?.takeIf { msg -> msg.isNotBlank() }
                                ?: "Handschrift konnte gerade nicht geprüft werden.",
                        ),
                    )
                }
            }
        }
    }

    private fun verifyTypedWord(state: VocabularyUiState) {
        val target = state.currentWord.word
        val input = state.typedAnswer.trim()

        if (input.isEmpty()) {
            _uiState.update { it.copy(feedback = CheckFeedback.Empty, letterResults = emptyList()) }
            return
        }

        val comparison = compareWords(target = target, actual = input)
        val total = target.length.coerceAtLeast(1)

        when {
            input == target -> {
                _uiState.update { it.copy(letterResults = comparison.letterResults) }
                recordAttempt(accuracy = 100, passed = true, feedback = CheckFeedback.Perfect(100))
            }
            input.equals(target, ignoreCase = true) -> {
                val capScore = comparison.similarityPercent.coerceIn(85, 92)
                _uiState.update { it.copy(letterResults = comparison.letterResults) }
                recordAttempt(
                    accuracy = capScore,
                    passed = true,
                    feedback = CheckFeedback.WrongCapitalization(firstChar = target.first(), accuracy = capScore),
                )
            }
            else -> {
                val accuracy = comparison.similarityPercent.coerceAtMost(95)
                _uiState.update { it.copy(letterResults = comparison.letterResults) }
                recordAttempt(
                    accuracy = accuracy,
                    passed = false,
                    feedback = CheckFeedback.SpellingMismatch(
                        correctCount = comparison.exactMatches,
                        totalCount = total,
                        accuracy = accuracy,
                    ),
                )
            }
        }
    }

    private data class WordComparison(
        val letterResults: List<LetterCheckResult>,
        val exactMatches: Int,
        val similarityPercent: Int,
    )

    private fun compareWords(target: String, actual: String): WordComparison {
        val results = mutableListOf<LetterCheckResult>()
        val maxLen = maxOf(target.length, actual.length)
        var exactMatches = 0

        for (i in 0 until maxLen) {
            val expectedChar = target.getOrNull(i)
            val typedChar = actual.getOrNull(i)
            when {
                expectedChar != null && typedChar != null && expectedChar == typedChar -> {
                    exactMatches++
                    results.add(LetterCheckResult(typedChar, expectedChar, LetterCheckStatus.CORRECT))
                }
                expectedChar != null && typedChar != null && expectedChar.equals(typedChar, ignoreCase = true) -> {
                    results.add(LetterCheckResult(typedChar, expectedChar, LetterCheckStatus.WRONG_CASE))
                }
                expectedChar != null && typedChar != null -> {
                    results.add(LetterCheckResult(typedChar, expectedChar, LetterCheckStatus.WRONG))
                }
                expectedChar != null && typedChar == null -> {
                    results.add(LetterCheckResult('_', expectedChar, LetterCheckStatus.MISSING))
                }
                expectedChar == null && typedChar != null -> {
                    results.add(LetterCheckResult(typedChar, ' ', LetterCheckStatus.WRONG))
                }
            }
        }

        val distance = levenshteinDistance(target.lowercase(), actual.lowercase())
        val baseLen = maxLen.coerceAtLeast(1)
        val rawSimilarity = ((1f - distance.toFloat() / baseLen.toFloat()) * 100f)
            .roundToInt()
            .coerceIn(0, 100)
        val finalSimilarity = if (target != actual) rawSimilarity.coerceAtMost(95) else 100

        return WordComparison(
            letterResults = results,
            exactMatches = exactMatches,
            similarityPercent = finalSimilarity,
        )
    }

    private fun levenshteinDistance(a: String, b: String): Int {
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        val prev = IntArray(b.length + 1) { it }
        val curr = IntArray(b.length + 1)
        for (i in 1..a.length) {
            curr[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                curr[j] = minOf(
                    curr[j - 1] + 1,
                    prev[j] + 1,
                    prev[j - 1] + cost,
                )
            }
            for (j in prev.indices) prev[j] = curr[j]
        }
        return prev[b.length]
    }

    private fun recordAttempt(accuracy: Int, passed: Boolean, feedback: CheckFeedback) {
        val state = _uiState.value
        val pointsEarned = if (passed) accuracy else 0

        val updatedWords = state.words.mapIndexed { idx, vocab ->
            if (idx == state.currentIndex) {
                vocab.copy(
                    mastered = vocab.mastered || passed,
                    bestAccuracy = maxOf(vocab.bestAccuracy, accuracy),
                    earnedScore = maxOf(vocab.earnedScore, pointsEarned),
                )
            } else {
                vocab
            }
        }

        val updatedActivities = if (passed) {
            val newEntry = LearningActivity(
                word = state.currentWord.word,
                accuracy = accuracy,
                points = pointsEarned,
                timestampLabel = "Heute",
            )
            (listOf(newEntry) + state.recentActivities.filterNot { it.word == state.currentWord.word }).take(5)
        } else {
            state.recentActivities
        }

        _uiState.update {
            it.copy(
                words = updatedWords,
                recentActivities = updatedActivities,
                feedback = feedback,
                isSyncing = passed,
            )
        }

        if (!passed) return

        syncJob?.cancel()
        syncJob = viewModelScope.launch {
            apiService.syncProgress(
                ProgressSyncPayload(
                    profileId = state.profile.id,
                    word = state.currentWord.word,
                    mastered = true,
                )
            )
            delay(100L)
            _uiState.update {
                it.copy(
                    isSyncing = false,
                    lastSyncedWord = state.currentWord.word,
                )
            }
        }
    }

    private fun goToNextWordOrDashboard() {
        verifyJob?.cancel()
        _uiState.update { state ->
            if (state.currentIndex + 1 < state.words.size) {
                state.copy(
                    currentIndex = state.currentIndex + 1,
                    strokes = emptyList(),
                    tracingMetrics = TracingMetrics(),
                    typedAnswer = "",
                    letterResults = emptyList(),
                    recognizedText = null,
                    isCheckingHandwriting = false,
                    showSyllables = false,
                    feedback = CheckFeedback.Ready,
                )
            } else {
                state.copy(
                    currentDestination = AppDestination.PROGRESS,
                    strokes = emptyList(),
                    tracingMetrics = TracingMetrics(),
                    typedAnswer = "",
                    letterResults = emptyList(),
                    recognizedText = null,
                    isCheckingHandwriting = false,
                    feedback = CheckFeedback.Ready,
                )
            }
        }
    }

    fun navigateBack() {
        val state = _uiState.value
        when {
            state.currentDestination != AppDestination.HOME -> navigateTo(AppDestination.HOME)
            state.currentIndex > 0 -> selectWord(state.currentIndex - 1)
            else -> Unit
        }
    }

    fun selectWord(index: Int) {
        if (index !in _uiState.value.words.indices) return
        verifyJob?.cancel()
        _uiState.update {
            it.copy(
                currentIndex = index,
                strokes = emptyList(),
                tracingMetrics = TracingMetrics(),
                typedAnswer = "",
                letterResults = emptyList(),
                recognizedText = null,
                isCheckingHandwriting = false,
                showSyllables = false,
                feedback = CheckFeedback.Ready,
                currentDestination = AppDestination.HOME,
            )
        }
    }

    fun navigateTo(destination: AppDestination) {
        _uiState.update { it.copy(currentDestination = destination) }
    }

    fun restartTraining() {
        syncJob?.cancel()
        verifyJob?.cancel()
        _uiState.update { state ->
            state.copy(
                words = state.words.map { it.copy(mastered = false, bestAccuracy = 0, earnedScore = 0) },
                recentActivities = emptyList(),
                currentIndex = 0,
                strokes = emptyList(),
                tracingMetrics = TracingMetrics(),
                typedAnswer = "",
                letterResults = emptyList(),
                recognizedText = null,
                isCheckingHandwriting = false,
                showSyllables = false,
                feedback = CheckFeedback.Ready,
                lastSyncedWord = null,
                currentDestination = AppDestination.HOME,
            )
        }
    }

    fun openProfileSheet() {
        _uiState.update { it.copy(showProfileSheet = true) }
    }

    fun closeProfileSheet() {
        _uiState.update { it.copy(showProfileSheet = false) }
    }

    fun updateProfile(
        name: String,
        age: Int,
        difficultyLevel: String,
        reminderIntervalHours: Int,
    ) {
        val cleanName = name.trim().ifEmpty { DemoVocabularyData.profile.name }
        val cleanAge = age.coerceIn(5, 120)
        val cleanReminder = reminderIntervalHours.coerceIn(1, 24)
        _uiState.update { state ->
            state.copy(
                profile = state.profile.copy(
                    name = cleanName,
                    age = cleanAge,
                    difficultyLevel = difficultyLevel,
                    reminderIntervalHours = cleanReminder,
                ),
                showProfileSheet = false,
            )
        }
    }
}
