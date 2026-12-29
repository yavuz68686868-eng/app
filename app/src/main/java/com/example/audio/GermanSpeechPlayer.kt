package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.util.Log
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File
import java.util.concurrent.ConcurrentHashMap

private const val TAG = "GermanSpeechPlayer"
private const val TTS_MODEL_NAME = "gemini-3.1-flash-tts-preview"
private const val CHILD_VOICE_NAME = "Leda"
private const val TTS_LANGUAGE_CODE = "de-DE"
private const val TTS_TIMEOUT_MS = 25_000L
private const val DEFAULT_PCM_SAMPLE_RATE = 24_000
private val SAMPLE_RATE_REGEX = Regex("rate=(\\d+)", RegexOption.IGNORE_CASE)

private data class CachedAudio(
    val bytes: ByteArray,
    val mimeType: String,
)

class GermanSpeechPlayer(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val audioCache = ConcurrentHashMap<String, CachedAudio>()

    @OptIn(PublicPreviewAPI::class)
    private val ttsModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = TTS_MODEL_NAME,
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO)
                speechConfig = SpeechConfig(
                    voice = Voice(CHILD_VOICE_NAME),
                    languageCode = TTS_LANGUAGE_CODE,
                )
            },
        )
    }

    private var activeJob: Job? = null
    private var mediaPlayer: MediaPlayer? = null
    private var audioTrack: AudioTrack? = null
    private var tempAudioFile: File? = null

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errors = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val errors: SharedFlow<String> = _errors.asSharedFlow()

    /**
     * Speaks German text using a natural neural child voice via Firebase AI Logic.
     * Set [slow] = true for gentle, syllable-by-syllable pronunciation.
     */
    fun speak(text: String, slow: Boolean = false) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return

        stopPlaybackOnly()
        activeJob?.cancel()
        activeJob = scope.launch {
            val cacheKey = "${slow}_$cleaned"
            try {
                val clip = audioCache[cacheKey] ?: run {
                    _isLoading.value = true
                    _isSpeaking.value = false
                    val generated = synthesizeSpeech(cleaned, slow)
                    audioCache[cacheKey] = generated
                    generated
                }
                _isLoading.value = false
                playAudio(clip)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Neural child voice timed out for: $cleaned", e)
                _isLoading.value = false
                _isSpeaking.value = false
                _errors.tryEmit(appContext.getString(R.string.voice_error_timeout))
            } catch (e: CancellationException) {
                _isLoading.value = false
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to synthesize neural child voice", e)
                _isLoading.value = false
                _isSpeaking.value = false
                val detail = e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: appContext.getString(R.string.tracing_audio_unavailable)
                _errors.tryEmit(appContext.getString(R.string.voice_error_generic, detail))
            }
        }
    }

    private suspend fun synthesizeSpeech(text: String, slow: Boolean): CachedAudio {
        val prompt = buildChildVoicePrompt(text, slow)
        val response = withTimeout(TTS_TIMEOUT_MS) {
            ttsModel.generateContent(prompt)
        }
        val audioPart = response.inlineDataParts.firstOrNull { part ->
            part.inlineData.isNotEmpty()
        } ?: throw IllegalStateException("Keine Audiodaten erhalten.")

        return CachedAudio(
            bytes = audioPart.inlineData,
            mimeType = audioPart.mimeType,
        )
    }

    private fun buildChildVoicePrompt(text: String, slow: Boolean): String {
        val paceInstruction = if (slow) {
            "Speak extra slowly, warmly, and very clearly, pausing briefly between syllables so a child learning to write can repeat each part."
        } else {
            "Speak at a natural, relaxed, cheerful pace with crisp German pronunciation."
        }
        return """
            Performance Profile:
            - Speaker: A friendly, natural-sounding 8-year-old child.
            - Voice Tone: Bright, warm, gentle, encouraging, authentic child voice — never robotic or exaggerated.
            - Language: Standard German (de-DE).
            - Pacing: $paceInstruction
            - Read ONLY the German text after #### TRANSCRIPT. Do not read any instructions aloud.

            #### TRANSCRIPT
            $text
        """.trimIndent()
    }

    private suspend fun playAudio(clip: CachedAudio) {
        val mime = clip.mimeType.lowercase()
        val isRiffWav = clip.bytes.size >= 4 &&
            clip.bytes[0] == 'R'.code.toByte() &&
            clip.bytes[1] == 'I'.code.toByte() &&
            clip.bytes[2] == 'F'.code.toByte() &&
            clip.bytes[3] == 'F'.code.toByte()
        val isCompressedOrContainer = isRiffWav ||
            mime.contains("mpeg") ||
            mime.contains("mp3") ||
            mime.contains("ogg") ||
            mime.contains("mp4") ||
            mime.contains("aac") ||
            mime.contains("wav")

        if (isCompressedOrContainer) {
            playWithMediaPlayer(clip)
        } else {
            playRawPcmWithAudioTrack(clip)
        }
    }

    private suspend fun playWithMediaPlayer(clip: CachedAudio) {
        val file = withContext(Dispatchers.IO) {
            val ext = when {
                clip.mimeType.contains("mpeg", ignoreCase = true) ||
                    clip.mimeType.contains("mp3", ignoreCase = true) -> ".mp3"
                clip.mimeType.contains("ogg", ignoreCase = true) -> ".ogg"
                else -> ".wav"
            }
            File.createTempFile("kinderstimme_", ext, appContext.cacheDir).apply {
                writeBytes(clip.bytes)
            }
        }
        tempAudioFile = file

        val player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
            setDataSource(file.absolutePath)
            setOnCompletionListener {
                _isSpeaking.value = false
                releaseMediaPlayer()
            }
            setOnErrorListener { _, what, extra ->
                Log.e(TAG, "MediaPlayer error: what=$what extra=$extra")
                _isSpeaking.value = false
                releaseMediaPlayer()
                _errors.tryEmit(appContext.getString(R.string.tracing_audio_unavailable))
                true
            }
            prepare()
        }
        mediaPlayer = player
        _isSpeaking.value = true
        player.start()
    }

    private suspend fun playRawPcmWithAudioTrack(clip: CachedAudio) {
        val sampleRate = SAMPLE_RATE_REGEX.find(clip.mimeType)
            ?.groupValues
            ?.getOrNull(1)
            ?.toIntOrNull()
            ?: DEFAULT_PCM_SAMPLE_RATE

        // Ensure even byte count for 16-bit PCM frames
        val evenLength = clip.bytes.size and 1.inv()
        if (evenLength <= 0) {
            throw IllegalStateException("Audiodaten sind leer.")
        }

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setBufferSizeInBytes(evenLength)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        audioTrack = track
        track.write(clip.bytes, 0, evenLength)
        _isSpeaking.value = true
        track.play()

        val durationMs = ((evenLength / 2L) * 1000L) / sampleRate.coerceAtLeast(8_000)
        delay(durationMs + 140L)
        if (audioTrack === track) {
            _isSpeaking.value = false
            releaseAudioTrack()
        }
    }

    private fun stopPlaybackOnly() {
        _isSpeaking.value = false
        releaseMediaPlayer()
        releaseAudioTrack()
    }

    private fun releaseMediaPlayer() {
        mediaPlayer?.let { player ->
            runCatching {
                if (player.isPlaying) player.stop()
            }
            runCatching { player.release() }
        }
        mediaPlayer = null
        tempAudioFile?.let { file ->
            runCatching { file.delete() }
        }
        tempAudioFile = null
    }

    private fun releaseAudioTrack() {
        audioTrack?.let { track ->
            runCatching { track.stop() }
            runCatching { track.release() }
        }
        audioTrack = null
    }

    fun release() {
        activeJob?.cancel()
        activeJob = null
        _isLoading.value = false
        stopPlaybackOnly()
        scope.cancel()
    }
}
