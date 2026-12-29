package com.example.ai

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.Log
import com.example.ui.components.InkStroke
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "HandwritingVerifier"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class HandwritingRecognitionResult(
    val recognizedText: String,
    val isLegibleWord: Boolean,
    val feedbackShort: String,
)

class HandwritingVerifier {

    private val responseSchema = Schema.obj(
        properties = mapOf(
            "recognizedText" to Schema.string(
                description = "Exact text actually handwritten in the image, preserving capitalization. Empty string if only scribbles, lines, or unreadable.",
            ),
            "isLegibleWord" to Schema.boolean(
                description = "True only if the strokes actually form readable letters or a word. False for random lines, waves, circles, dots, or scribbles.",
            ),
            "feedbackShort" to Schema.string(
                description = "Very short, kind German message (max 8 words) for an 8-year-old child.",
            ),
        ),
    )

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = this@HandwritingVerifier.responseSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
        )

    private val primaryModel: GenerativeModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel: GenerativeModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    suspend fun recognize(
        strokes: List<InkStroke>,
        sourceWidthPx: Float,
        sourceHeightPx: Float,
        expectedLanguage: String = "German",
    ): HandwritingRecognitionResult {
        val bitmap = withContext(Dispatchers.Default) {
            renderStrokesToBitmap(strokes, sourceWidthPx, sourceHeightPx)
        }
        try {
            val prompt = content {
                image(bitmap)
                text(
                    """
                    Transcribe literally what is handwritten in black ink on this white canvas.
                    Language hint: $expectedLanguage letters (may include ä, ö, ü, ß).
                    Rules:
                    - Read ONLY what the strokes actually depict. NEVER guess or autocomplete an expected word.
                    - Preserve exact uppercase and lowercase letters as written.
                    - If the drawing is just scribbles, wavy lines, straight slashes, zigzags, doodles, or unreadable shapes, set isLegibleWord=false and recognizedText="".
                    - Do not add spaces inside a single word unless clearly separated.
                    - feedbackShort must be a very short, encouraging German note for an 8-year-old.
                    """.trimIndent(),
                )
            }

            val jsonText = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString()
            }

            if (jsonText.isBlank()) {
                throw IllegalStateException("Leere Antwort von der Handschrifterkennung.")
            }

            val json = JSONObject(jsonText)
            val rawText = json.optString("recognizedText", "").trim()
            val isLegible = json.optBoolean("isLegibleWord", false) && rawText.isNotEmpty()
            val feedback = json.optString("feedbackShort", "").trim()

            return HandwritingRecognitionResult(
                recognizedText = if (isLegible) rawText else "",
                isLegibleWord = isLegible,
                feedbackShort = feedback,
            )
        } finally {
            bitmap.recycle()
        }
    }

    private fun renderStrokesToBitmap(
        strokes: List<InkStroke>,
        sourceWidthPx: Float,
        sourceHeightPx: Float,
    ): Bitmap {
        val safeW = sourceWidthPx.coerceAtLeast(1f)
        val safeH = sourceHeightPx.coerceAtLeast(1f)
        val outWidth = 1024
        val outHeight = 288
        val bitmap = Bitmap.createBitmap(outWidth, outHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val padding = 28f
        val availW = (outWidth - padding * 2f).coerceAtLeast(1f)
        val availH = (outHeight - padding * 2f).coerceAtLeast(1f)
        val scale = minOf(availW / safeW, availH / safeH)
        val offsetX = (outWidth - safeW * scale) / 2f
        val offsetY = (outHeight - safeH * scale) / 2f

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = (10f * scale).coerceIn(7f, 18f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        for (stroke in strokes) {
            if (stroke.points.isEmpty()) continue
            val path = Path()
            val first = stroke.points.first()
            path.moveTo(first.x * scale + offsetX, first.y * scale + offsetY)
            for (i in 1 until stroke.points.size) {
                val prev = stroke.points[i - 1]
                val curr = stroke.points[i]
                val px = prev.x * scale + offsetX
                val py = prev.y * scale + offsetY
                val cx = curr.x * scale + offsetX
                val cy = curr.y * scale + offsetY
                path.quadTo(px, py, (px + cx) / 2f, (py + cy) / 2f)
            }
            val last = stroke.points.last()
            path.lineTo(last.x * scale + offsetX, last.y * scale + offsetY)
            canvas.drawPath(path, paint)
        }
        return bitmap
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary handwriting model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary handwriting model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }
}
