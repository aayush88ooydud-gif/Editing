package com.example.model

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class SfxAccent {
    TANGERINE,
    LIME,
    CYAN,
    VIOLET,
    YELLOW,
    ROSE
}

enum class SfxType(
    val id: String,
    val displayName: String,
    val momentTag: String,
    val badgeText: String,
    val durationMs: Long,
    val accent: SfxAccent,
    val isTrending: Boolean = false
) {
    VINE_BOOM(
        id = "VINE_BOOM",
        displayName = "Vine Boom",
        momentTag = "Deadpan / Shock",
        badgeText = "BOOM!",
        durationMs = 950L,
        accent = SfxAccent.TANGERINE,
        isTrending = true
    ),
    BRUH_DROP(
        id = "BRUH_DROP",
        displayName = "Bruh Drop",
        momentTag = "Trending / Cringe",
        badgeText = "BRUH...",
        durationMs = 820L,
        accent = SfxAccent.VIOLET,
        isTrending = true
    ),
    DESI_DHOL_HIT(
        id = "DESI_DHOL_HIT",
        displayName = "Desi Dhol Twist",
        momentTag = "Serial Drama / Twist",
        badgeText = "DHOOM TANA!",
        durationMs = 1350L,
        accent = SfxAccent.TANGERINE,
        isTrending = true
    ),
    SIGMA_PHONK(
        id = "SIGMA_PHONK",
        displayName = "Sigma Phonk",
        momentTag = "Boss Entry / Aura",
        badgeText = "AURA +999!",
        durationMs = 1280L,
        accent = SfxAccent.ROSE,
        isTrending = true
    ),
    RIZZ_CHORD(
        id = "RIZZ_CHORD",
        displayName = "Rizz Vibe",
        momentTag = "Smooth Flex / Wink",
        badgeText = "RIZZ!",
        durationMs = 1150L,
        accent = SfxAccent.CYAN,
        isTrending = true
    ),
    WINDOWS_ERROR(
        id = "WINDOWS_ERROR",
        displayName = "System Error",
        momentTag = "Brain Freeze / Glitch",
        badgeText = "ERROR 404!",
        durationMs = 760L,
        accent = SfxAccent.ROSE,
        isTrending = true
    ),
    CENSOR_BLEEP(
        id = "CENSOR_BLEEP",
        displayName = "Censor Bleep",
        momentTag = "Roast / Beep Out",
        badgeText = "*BEEP!*",
        durationMs = 640L,
        accent = SfxAccent.YELLOW,
        isTrending = true
    ),
    CHA_CHING(
        id = "CHA_CHING",
        displayName = "Cha-Ching",
        momentTag = "Smart Move / Paisa",
        badgeText = "CHA-CHING!",
        durationMs = 920L,
        accent = SfxAccent.LIME,
        isTrending = true
    ),
    OH_NO_GASP(
        id = "OH_NO_GASP",
        displayName = "Oh No Shock",
        momentTag = "Caught Red-Handed",
        badgeText = "OH NO!",
        durationMs = 880L,
        accent = SfxAccent.YELLOW,
        isTrending = true
    ),
    RECORD_SCRATCH(
        id = "RECORD_SCRATCH",
        displayName = "Record Scratch",
        momentTag = "Wait What?!",
        badgeText = "WAIT WHAT?!",
        durationMs = 680L,
        accent = SfxAccent.CYAN,
        isTrending = true
    ),
    RIMSHOT(
        id = "RIMSHOT",
        displayName = "Ba-Dum-Tss",
        momentTag = "Punchline / Joke",
        badgeText = "BA-DUM-TSS!",
        durationMs = 1150L,
        accent = SfxAccent.YELLOW
    ),
    BOING(
        id = "BOING",
        displayName = "Cartoon Boing",
        momentTag = "Jump / Silly Fail",
        badgeText = "BOING!",
        durationMs = 850L,
        accent = SfxAccent.LIME
    ),
    SAD_TROMBONE(
        id = "SAD_TROMBONE",
        displayName = "Sad Trombone",
        momentTag = "Epic Fail / Loss",
        badgeText = "WAH-WAH...",
        durationMs = 1900L,
        accent = SfxAccent.VIOLET
    ),
    DRAMATIC_STING(
        id = "DRAMATIC_STING",
        displayName = "Dun-Dun-Dun",
        momentTag = "Plot Twist",
        badgeText = "DUN-DUN-DUN!",
        durationMs = 1550L,
        accent = SfxAccent.ROSE
    ),
    AIRHORN(
        id = "AIRHORN",
        displayName = "Hype Airhorn",
        momentTag = "Sick Burn / Win",
        badgeText = "AIRHORN!",
        durationMs = 1350L,
        accent = SfxAccent.TANGERINE
    ),
    SLIDE_WHISTLE_UP(
        id = "SLIDE_WHISTLE_UP",
        displayName = "Whistle Up",
        momentTag = "Sudden Surprise",
        badgeText = "WHOA!",
        durationMs = 700L,
        accent = SfxAccent.CYAN
    ),
    SLIDE_WHISTLE_DOWN(
        id = "SLIDE_WHISTLE_DOWN",
        displayName = "Whistle Down",
        momentTag = "Slip / Falling",
        badgeText = "WHOOPS!",
        durationMs = 750L,
        accent = SfxAccent.VIOLET
    ),
    POP_BUBBLE(
        id = "POP_BUBBLE",
        displayName = "Comic Pop",
        momentTag = "Text / Blink",
        badgeText = "POP!",
        durationMs = 260L,
        accent = SfxAccent.LIME
    ),
    CRICKETS(
        id = "CRICKETS",
        displayName = "Awkward Crickets",
        momentTag = "Cringe Silence",
        badgeText = "*CRICKETS*",
        durationMs = 1600L,
        accent = SfxAccent.YELLOW
    ),
    WHOOSH(
        id = "WHOOSH",
        displayName = "Whip Whoosh",
        momentTag = "Zoom / Fast Cut",
        badgeText = "WHOOSH!",
        durationMs = 520L,
        accent = SfxAccent.ROSE
    );

    companion object {
        fun fromId(raw: String?): SfxType {
            if (raw.isNullOrBlank()) return VINE_BOOM
            val normalized = raw.trim().uppercase().replace(" ", "_").replace("-", "_")
            return entries.firstOrNull { it.id == normalized }
                ?: entries.firstOrNull { normalized.contains(it.id) }
                ?: VINE_BOOM
        }
    }
}

enum class CaptionLanguage(
    val id: String,
    val label: String,
    val promptInstruction: String
) {
    HINGLISH(
        id = "HINGLISH",
        label = "Hinglish",
        promptInstruction = "Write viral Hinglish captions mixing everyday spoken Hindi (written in Roman English letters) with punchy English words — e.g. 'Bhai ye kya twist hai!', 'Full confidence, zero planning!', 'Scene pura ulta ho gaya!'."
    ),
    HINDI(
        id = "HINDI",
        label = "हिन्दी Hindi",
        promptInstruction = "Write natural, funny Hindi captions in clean Devanagari script (हिन्दी) — e.g. 'भाई ये क्या हो गया?!', 'असली ट्विस्ट अभी बाकी है!', 'सारा प्लान फेल हो गया!'."
    ),
    ENGLISH(
        id = "ENGLISH",
        label = "English",
        promptInstruction = "Write crisp, viral short-form captions strictly in punchy modern English."
    ),
    AUTO_MIX(
        id = "AUTO_MIX",
        label = "Hindi + Eng",
        promptInstruction = "Match the speaker's exact mix of Hindi (Devanagari or Hinglish) and English naturally, keeping captions bold, conversational, and easy to read on vertical shorts."
    );

    companion object {
        fun fromId(id: String?): CaptionLanguage =
            entries.firstOrNull { it.id == id } ?: HINGLISH
    }
}

enum class CaptionStyle(
    val id: String,
    val label: String,
    val description: String
) {
    KINETIC_POP("KINETIC_POP", "Kinetic Pop", "Acid lime keyword bounce"),
    NEON_PILL("NEON_PILL", "Neon Pill", "Tangerine punch badge"),
    COMIC_BANGERS("COMIC_BANGERS", "Comic Burst", "Bold slanted punchline"),
    CINEMA_CLEAN("CINEMA_CLEAN", "Cinema Clean", "Crisp translucent bar");

    companion object {
        fun fromId(id: String?): CaptionStyle =
            entries.firstOrNull { it.id == id } ?: KINETIC_POP
    }
}

enum class CaptionFont(
    val id: String,
    val label: String
) {
    AUTO("AUTO", "Preset Default"),
    BRICOLAGE("BRICOLAGE", "Studio Bold"),
    ANTON("ANTON", "Viral Impact"),
    BANGERS("BANGERS", "Comic Burst"),
    JAKARTA("JAKARTA", "Clean Sans"),
    MONO("MONO", "Typewriter"),
    PACIFICO("PACIFICO", "Brush Script");

    companion object {
        fun fromId(id: String?): CaptionFont =
            entries.firstOrNull { it.id == id } ?: AUTO
    }
}

enum class CaptionAlignment(
    val id: String,
    val label: String
) {
    START("START", "Left"),
    CENTER("CENTER", "Center"),
    END("END", "Right");

    companion object {
        fun fromId(id: String?): CaptionAlignment =
            entries.firstOrNull { it.id == id } ?: CENTER
    }
}

data class CaptionAppearance(
    val font: CaptionFont = CaptionFont.AUTO,
    val fontSizeSp: Float = 21f,
    val textColorArgb: Long = 0xFFFFFFFFL,
    val accentColorArgb: Long = 0xFFC6FF00L,
    val verticalPosition: Float = 0.80f, // 0.14 (top) .. 0.90 (bottom)
    val horizontalOffset: Float = 0f,    // -0.30 (left) .. +0.30 (right)
    val alignment: CaptionAlignment = CaptionAlignment.CENTER
)

enum class ComedyVibe(
    val id: String,
    val label: String,
    val promptGuidance: String
) {
    DESI_REELS(
        id = "DESI_REELS",
        label = "Desi Viral",
        promptGuidance = "Trending Indian Reels/Shorts comedy editing using DESI_DHOL_HIT for dramatic twists, VINE_BOOM and BRUH_DROP for deadpan reactions, SIGMA_PHONK for swag moments, and CENSOR_BLEEP for funny roasts."
    ),
    MEME_CHAOS(
        id = "MEME_CHAOS",
        label = "Meme Chaos",
        promptGuidance = "Fast trending internet meme pacing with VINE_BOOM, BRUH_DROP, WINDOWS_ERROR, RECORD_SCRATCH, RIZZ_CHORD, and OH_NO_GASP on sudden reactions."
    ),
    SITCOM_TIMING(
        id = "SITCOM_TIMING",
        label = "Sitcom Timing",
        promptGuidance = "Classic punchline rhythm using RIMSHOT, CRICKETS for awkward silences, CHA_CHING on clever comebacks, and SAD_TROMBONE on fails."
    ),
    DEADPAN_VINE(
        id = "DEADPAN_VINE",
        label = "Deadpan Vine",
        promptGuidance = "Minimalist deadpan humor punctuated by VINE_BOOM, BRUH_DROP, RECORD_SCRATCH, and WHOOSH on zoom-ins."
    ),
    DRAMATIC_TWIST(
        id = "DRAMATIC_TWIST",
        label = "Plot Twist",
        promptGuidance = "Over-the-top soap-opera stakes using DESI_DHOL_HIT, DRAMATIC_STING, OH_NO_GASP, and VINE_BOOM on minor everyday mishaps."
    ),
    CARTOON_SLAPSTICK(
        id = "CARTOON_SLAPSTICK",
        label = "Cartoon Slapstick",
        promptGuidance = "Playful animated energy with BOING, SLIDE_WHISTLE_UP, SLIDE_WHISTLE_DOWN, and POP_BUBBLE on physical comedy."
    );

    companion object {
        fun fromId(id: String?): ComedyVibe =
            entries.firstOrNull { it.id == id } ?: DESI_REELS
    }
}

data class CaptionSegment(
    val id: String = UUID.randomUUID().toString(),
    val startMs: Long,
    val endMs: Long,
    val text: String,
    val highlightWord: String = "",
    val emotion: String = "funny"
)

data class SfxCue(
    val id: String = UUID.randomUUID().toString(),
    val timestampMs: Long,
    val sfxType: SfxType,
    val momentLabel: String,
    val funnyReason: String = "",
    val volume: Float = 0.95f
)

data class ShortVideoProject(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val videoUri: String? = null,
    val durationMs: Long = 12_000L,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 12_000L,
    val captionStyle: CaptionStyle = CaptionStyle.KINETIC_POP,
    val captionLanguage: CaptionLanguage = CaptionLanguage.HINGLISH,
    val captionAppearance: CaptionAppearance = CaptionAppearance(),
    val comedyVibe: ComedyVibe = ComedyVibe.DESI_REELS,
    val detectedMood: String = "Ready for AI Auto-Caption",
    val originalVolume: Float = 0.85f,
    val sfxMasterVolume: Float = 1.0f,
    val captions: List<CaptionSegment> = emptyList(),
    val sfxCues: List<SfxCue> = emptyList(),
    val updatedAt: Long = System.currentTimeMillis()
)

fun String.containsDevanagari(): Boolean = any { ch -> ch in '\u0900'..'\u097F' }

object ProjectJsonCodec {
    fun encodeCaptions(captions: List<CaptionSegment>): String {
        val array = JSONArray()
        captions.forEach { cap ->
            array.put(
                JSONObject().apply {
                    put("id", cap.id)
                    put("startMs", cap.startMs)
                    put("endMs", cap.endMs)
                    put("text", cap.text)
                    put("highlightWord", cap.highlightWord)
                    put("emotion", cap.emotion)
                }
            )
        }
        return array.toString()
    }

    fun decodeCaptions(json: String): List<CaptionSegment> {
        if (json.isBlank()) return emptyList()
        return try {
            val array = JSONArray(json)
            (0 until array.length()).mapNotNull { index ->
                val obj = array.optJSONObject(index) ?: return@mapNotNull null
                CaptionSegment(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    startMs = obj.optLong("startMs", 0L),
                    endMs = obj.optLong("endMs", 1500L),
                    text = obj.optString("text", ""),
                    highlightWord = obj.optString("highlightWord", ""),
                    emotion = obj.optString("emotion", "funny")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun encodeSfxCues(cues: List<SfxCue>): String {
        val array = JSONArray()
        cues.forEach { cue ->
            array.put(
                JSONObject().apply {
                    put("id", cue.id)
                    put("timestampMs", cue.timestampMs)
                    put("sfxType", cue.sfxType.id)
                    put("momentLabel", cue.momentLabel)
                    put("funnyReason", cue.funnyReason)
                    put("volume", cue.volume.toDouble())
                }
            )
        }
        return array.toString()
    }

    fun decodeSfxCues(json: String): List<SfxCue> {
        if (json.isBlank()) return emptyList()
        return try {
            val array = JSONArray(json)
            (0 until array.length()).mapNotNull { index ->
                val obj = array.optJSONObject(index) ?: return@mapNotNull null
                SfxCue(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    timestampMs = obj.optLong("timestampMs", 0L),
                    sfxType = SfxType.fromId(obj.optString("sfxType")),
                    momentLabel = obj.optString("momentLabel", "Funny Moment"),
                    funnyReason = obj.optString("funnyReason", ""),
                    volume = obj.optDouble("volume", 0.95).toFloat().coerceIn(0.1f, 1.5f)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun encodeAppearance(appearance: CaptionAppearance): String {
        return JSONObject().apply {
            put("font", appearance.font.id)
            put("fontSizeSp", appearance.fontSizeSp.toDouble())
            put("textColorArgb", appearance.textColorArgb)
            put("accentColorArgb", appearance.accentColorArgb)
            put("verticalPosition", appearance.verticalPosition.toDouble())
            put("horizontalOffset", appearance.horizontalOffset.toDouble())
            put("alignment", appearance.alignment.id)
        }.toString()
    }

    fun decodeAppearance(json: String?): CaptionAppearance {
        if (json.isNullOrBlank()) return CaptionAppearance()
        return try {
            val obj = JSONObject(json)
            CaptionAppearance(
                font = CaptionFont.fromId(obj.optString("font")),
                fontSizeSp = obj.optDouble("fontSizeSp", 21.0).toFloat().coerceIn(13f, 36f),
                textColorArgb = obj.optLong("textColorArgb", 0xFFFFFFFFL),
                accentColorArgb = obj.optLong("accentColorArgb", 0xFFC6FF00L),
                verticalPosition = obj.optDouble("verticalPosition", 0.80).toFloat().coerceIn(0.14f, 0.90f),
                horizontalOffset = obj.optDouble("horizontalOffset", 0.0).toFloat().coerceIn(-0.30f, 0.30f),
                alignment = CaptionAlignment.fromId(obj.optString("alignment"))
            )
        } catch (_: Exception) {
            CaptionAppearance()
        }
    }
}

fun formatTimecode(ms: Long): String {
    val clamped = ms.coerceAtLeast(0L)
    val totalSeconds = clamped / 1000L
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    val tenths = (clamped % 1000L) / 100L
    return "%02d:%02d.%d".format(minutes, seconds, tenths)
}
