package com.example.ai

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Log
import com.example.model.CaptionLanguage
import com.example.model.CaptionSegment
import com.example.model.ComedyVibe
import com.example.model.SfxCue
import com.example.model.SfxType
import com.example.model.ShortVideoProject
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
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
import kotlin.math.min

private const val TAG = "ComedyVideoAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_INLINE_VIDEO_BYTES = 15 * 1024 * 1024 // Stay safely below 20MB limit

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

data class VideoAiAnalysisResult(
    val suggestedTitle: String,
    val detectedMood: String,
    val suggestedDurationMs: Long,
    val captions: List<CaptionSegment>,
    val sfxCues: List<SfxCue>
)

class ComedyVideoAiRepository(private val context: Context) {

    private val allowedSfxIds = SfxType.entries.map { it.id }

    private val analysisSchema: Schema by lazy {
        Schema.obj(
            properties = mapOf(
                "suggestedTitle" to Schema.string(
                    description = "Short punchy viral title (3-6 words) for the short video."
                ),
                "detectedMood" to Schema.string(
                    description = "Short 2-4 word comedy vibe summary (e.g. 'Chaotic Kitchen Fail')."
                ),
                "durationMs" to Schema.integer(
                    description = "Total video duration in milliseconds."
                ),
                "captions" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "startMs" to Schema.integer(description = "Caption start time in milliseconds."),
                            "endMs" to Schema.integer(description = "Caption end time in milliseconds."),
                            "text" to Schema.string(description = "Punchy short-form caption line (2-8 words)."),
                            "highlightWord" to Schema.string(description = "Single funniest or boldest word from text to pop."),
                            "emotion" to Schema.string(description = "Moment emotion like shock, deadpan, fail, hype, awkward.")
                        ),
                        optionalProperties = listOf("highlightWord", "emotion")
                    ),
                    description = "Timed automatic captions covering speech and visual comedy beats."
                ),
                "sfxCues" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "timestampMs" to Schema.integer(description = "Exact millisecond when the sound effect should hit."),
                            "sfxId" to Schema.enumeration(
                                values = allowedSfxIds,
                                description = "Exact comedic sound effect identifier."
                            ),
                            "momentLabel" to Schema.string(description = "Short label for this funny moment (e.g. 'Slow-mo Drop')."),
                            "funnyReason" to Schema.string(description = "Brief explanation of why this sound effect enhances the moment."),
                            "volume" to Schema.double(description = "Playback gain between 0.6 and 1.2.")
                        ),
                        optionalProperties = listOf("funnyReason", "volume")
                    ),
                    description = "Timed comedic sound design effects placed on funny moments."
                )
            ),
            optionalProperties = listOf("durationMs")
        )
    }

    private val systemPromptContent: Content by lazy {
        content {
            text(
                """
                You are PunchCut, an expert viral short-form video editor and comedy sound designer.
                Your job is to create tight, punchy timed captions (2-7 words per beat for vertical shorts)
                in the requested language (Hindi Devanagari, viral Hinglish, English, or natural Hindi+English mix)
                and design hilarious, trending sound-effect cues across different kinds of funny moments
                (deadpan stares, desi serial twists, sigma aura entries, brain freezes, censor roasts, epic fails, awkward silences).
                Always spread captions and SFX cues smoothly within 0..durationMs without overlapping identical timestamps.
                Use a lively variety of sfxId choices from the schema enum, prioritizing trending sounds when fitting.
                """.trimIndent()
            )
        }
    }

    private fun structuredConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = analysisSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = structuredConfig(ThinkingLevel.LOW),
            systemInstruction = systemPromptContent
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = structuredConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPromptContent
        )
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

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    private suspend fun streamStructuredJson(prompt: Content): String {
        return runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }
    }

    suspend fun analyzeVideoForCaptionsAndSfx(
        videoUri: Uri,
        durationMs: Long,
        comedyVibe: ComedyVibe,
        captionLanguage: CaptionLanguage
    ): VideoAiAnalysisResult = withContext(Dispatchers.IO) {
        val safeDuration = durationMs.coerceIn(3_000L, 60_000L)
        val mimeType = context.contentResolver.getType(videoUri) ?: "video/mp4"
        val videoBytes = readBytesWithinLimit(videoUri, MAX_INLINE_VIDEO_BYTES)

        val prompt = if (videoBytes != null && videoBytes.isNotEmpty()) {
            content {
                inlineData(videoBytes, mimeType)
                text(
                    """
                    Analyze this short video (duration: ${safeDuration}ms).
                    1. Transcribe all spoken dialogue (Hindi, English, or Hinglish) into energetic, accurate short-form captions with exact startMs and endMs. If there is no speech, write funny narrator captions matching the visual action!
                    Caption Language Rule (${captionLanguage.label}): ${captionLanguage.promptInstruction}
                    2. Detect 4 to 8 distinct comedic or reaction moments and score each with the best trending sound effect cue for the "${comedyVibe.label}" comedy style.
                    Style guidance: ${comedyVibe.promptGuidance}
                    Keep all timestamps strictly between 0 and ${safeDuration}ms.
                    """.trimIndent()
                )
            }
        } else {
            val frames = extractSampleFrames(videoUri, safeDuration, maxFrames = 6)
            content {
                frames.forEach { frame -> image(frame) }
                text(
                    """
                    These ${frames.size} evenly spaced keyframes represent a short video of duration ${safeDuration}ms.
                    1. Write hilarious, punchy timed short-video captions matching the visual story across 0..${safeDuration}ms.
                    Caption Language Rule (${captionLanguage.label}): ${captionLanguage.promptInstruction}
                    2. Design 5 to 8 trending comedic sound effects placed at the exact funny beats for the "${comedyVibe.label}" style.
                    Style guidance: ${comedyVibe.promptGuidance}
                    Keep all timestamps strictly between 0 and ${safeDuration}ms.
                    """.trimIndent()
                )
            }
        }

        val jsonText = streamStructuredJson(prompt)
        parseAnalysisJson(jsonText, fallbackDurationMs = safeDuration)
    }

    suspend fun redesignSfxForProject(
        project: ShortVideoProject,
        vibe: ComedyVibe,
        captionLanguage: CaptionLanguage
    ): VideoAiAnalysisResult = withContext(Dispatchers.IO) {
        val safeDuration = project.durationMs.coerceIn(4_000L, 60_000L)
        val captionSummary = if (project.captions.isEmpty()) {
            "No captions yet; generate 6 punchy comedic captions and matching trending SFX cues."
        } else {
            project.captions.joinToString("\n") { cap ->
                "[${cap.startMs}ms - ${cap.endMs}ms] ${cap.text}"
            }
        }

        val prompt = content {
            text(
                """
                Re-write the captions in the requested language and re-design the trending comedy sound effects for this short video:
                Title: "${project.title}"
                Duration: ${safeDuration}ms
                Requested Caption Language (${captionLanguage.label}): ${captionLanguage.promptInstruction}
                Requested Comedy Vibe: ${vibe.label}
                Style Guidance: ${vibe.promptGuidance}

                Current timed captions:
                $captionSummary

                Return timed captions strictly following the Requested Caption Language covering 0..${safeDuration}ms and 5 to 8 varied, trending sfxCues placed precisely on the comedic beats and punchlines!
                """.trimIndent()
            )
        }

        val jsonText = streamStructuredJson(prompt)
        parseAnalysisJson(jsonText, fallbackDurationMs = safeDuration)
    }

    suspend fun generateComedyShortFromIdea(
        idea: String,
        vibe: ComedyVibe,
        captionLanguage: CaptionLanguage
    ): VideoAiAnalysisResult = withContext(Dispatchers.IO) {
        val targetDurationMs = 12_000L
        val prompt = content {
            text(
                """
                Create a hilarious 12-second (12000ms) vertical short-video comedy script about: "$idea"
                Caption Language (${captionLanguage.label}): ${captionLanguage.promptInstruction}
                Comedy Style: ${vibe.label}
                Style Guidance: ${vibe.promptGuidance}

                Generate:
                - 6 to 8 rapid-fire timed captions spanning 300ms to 11600ms (2 to 7 words each, with a punchy highlightWord) strictly in the requested Caption Language.
                - 6 to 8 varied trending comedic SFX cues (using different sfxId effects!) hitting the exact funny twists, awkward pauses, and punchlines across 0..11800ms.
                """.trimIndent()
            )
        }
        val jsonText = streamStructuredJson(prompt)
        parseAnalysisJson(jsonText, fallbackDurationMs = targetDurationMs)
    }

    private fun parseAnalysisJson(
        rawJson: String,
        fallbackDurationMs: Long
    ): VideoAiAnalysisResult {
        if (rawJson.isBlank()) {
            throw IllegalStateException("Gemini returned an empty response.")
        }
        val root = JSONObject(rawJson)
        val title = root.optString("suggestedTitle", "Punchy Short").ifBlank { "Punchy Short" }
        val mood = root.optString("detectedMood", "Comedy Cut").ifBlank { "Comedy Cut" }
        val duration = root.optLong("durationMs", fallbackDurationMs).coerceIn(4_000L, 60_000L)

        val captionsList = mutableListOf<CaptionSegment>()
        val captionsArr = root.optJSONArray("captions")
        if (captionsArr != null) {
            for (i in 0 until captionsArr.length()) {
                val obj = captionsArr.optJSONObject(i) ?: continue
                val text = obj.optString("text", "").trim()
                if (text.isEmpty()) continue
                val start = obj.optLong("startMs", i * 1500L).coerceIn(0L, duration - 300L)
                val end = obj.optLong("endMs", start + 1400L).coerceIn(start + 350L, duration)
                captionsList.add(
                    CaptionSegment(
                        startMs = start,
                        endMs = end,
                        text = text,
                        highlightWord = obj.optString("highlightWord", "").trim(),
                        emotion = obj.optString("emotion", "funny").trim()
                    )
                )
            }
        }

        val cuesList = mutableListOf<SfxCue>()
        val cuesArr = root.optJSONArray("sfxCues")
        if (cuesArr != null) {
            for (i in 0 until cuesArr.length()) {
                val obj = cuesArr.optJSONObject(i) ?: continue
                val ts = obj.optLong("timestampMs", i * 1800L).coerceIn(0L, duration - 100L)
                val sfx = SfxType.fromId(obj.optString("sfxId"))
                cuesList.add(
                    SfxCue(
                        timestampMs = ts,
                        sfxType = sfx,
                        momentLabel = obj.optString("momentLabel", sfx.momentTag).ifBlank { sfx.momentTag },
                        funnyReason = obj.optString("funnyReason", ""),
                        volume = obj.optDouble("volume", 0.95).toFloat().coerceIn(0.4f, 1.3f)
                    )
                )
            }
        }

        return VideoAiAnalysisResult(
            suggestedTitle = title,
            detectedMood = mood,
            suggestedDurationMs = duration,
            captions = captionsList.sortedBy { it.startMs },
            sfxCues = cuesList.sortedBy { it.timestampMs }
        )
    }

    private fun readBytesWithinLimit(uri: Uri, maxBytes: Int): ByteArray? {
        return try {
            context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                val len = afd.length
                if (len > maxBytes) return null
            }
            context.contentResolver.openInputStream(uri)?.use { input ->
                val buffer = java.io.ByteArrayOutputStream()
                val chunk = ByteArray(16_384)
                var total = 0
                while (true) {
                    val read = input.read(chunk)
                    if (read == -1) break
                    total += read
                    if (total > maxBytes) return null
                    buffer.write(chunk, 0, read)
                }
                buffer.toByteArray()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to read raw video bytes; falling back to keyframes", e)
            null
        }
    }

    private fun extractSampleFrames(uri: Uri, durationMs: Long, maxFrames: Int): List<Bitmap> {
        val frames = mutableListOf<Bitmap>()
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            val count = min(maxFrames, (durationMs / 1500L).toInt().coerceIn(3, maxFrames))
            for (i in 0 until count) {
                val timeUs = ((durationMs * (i + 0.5)) / count).toLong() * 1000L
                val raw = retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                if (raw != null) {
                    val maxDim = 480
                    val scale = min(1f, maxDim.toFloat() / maxOf(raw.width, raw.height).coerceAtLeast(1))
                    val scaled = if (scale < 1f) {
                        Bitmap.createScaledBitmap(
                            raw,
                            (raw.width * scale).toInt().coerceAtLeast(1),
                            (raw.height * scale).toInt().coerceAtLeast(1),
                            true
                        ).also { raw.recycle() }
                    } else {
                        raw
                    }
                    frames.add(scaled)
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Keyframe extraction encountered error", e)
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
        return frames
    }
}
