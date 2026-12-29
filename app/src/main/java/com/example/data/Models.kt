package com.example.data

enum class WritingStyle {
    CURSIVE,
    PRINT,
}

enum class PracticeMode {
    TRACE,
    TYPE,
}

enum class LetterCheckStatus {
    CORRECT,
    WRONG_CASE,
    WRONG,
    MISSING,
}

data class LetterCheckResult(
    val char: Char,
    val expected: Char,
    val status: LetterCheckStatus,
)

data class Vocabulary(
    val word: String,
    val syllables: String,
    val exampleSentence: String,
    val level: Int,
    val cefrLevel: String = "A1",
    val mastered: Boolean = false,
    val bestAccuracy: Int = 0,
    val earnedScore: Int = 0,
) {
    val syllableParts: List<String>
        get() = syllables.split("·").map { it.trim() }.filter { it.isNotEmpty() }
}

data class LearningActivity(
    val word: String,
    val accuracy: Int,
    val points: Int,
    val timestampLabel: String,
)

data class UserProfile(
    val id: Int,
    val name: String,
    val age: Int,
    val photoPath: String = "",
    val reminderIntervalHours: Int = 3,
    val difficultyLevel: String = "A2",
)

data class ProgressSyncPayload(
    val profileId: Int,
    val word: String,
    val mastered: Boolean,
)

object DemoVocabularyData {
    val availableLevels = listOf("A1", "A2", "B1", "B2", "C1")

    val profile = UserProfile(
        id = 1,
        name = "Profil 1",
        age = 8,
        photoPath = "",
        reminderIntervalHours = 3,
        difficultyLevel = "A2",
    )

    val words = listOf(
        Vocabulary(
            word = "Schmetterling",
            syllables = "Schmet · ter · ling",
            exampleSentence = "Der bunte Schmetterling fliegt über die Blumenwiese.",
            level = 1,
            cefrLevel = "A1",
        ),
        Vocabulary(
            word = "begeistert",
            syllables = "be · geis · tert",
            exampleSentence = "Sie ist begeistert von der neuen App.",
            level = 1,
            cefrLevel = "A2",
        ),
        Vocabulary(
            word = "Entscheidung",
            syllables = "Ent · schei · dung",
            exampleSentence = "Das war eine gute Entscheidung.",
            level = 2,
            cefrLevel = "B1",
        ),
    )
}
