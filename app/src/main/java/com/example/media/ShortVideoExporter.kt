package com.example.media

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.audio.SfxSynthesizer
import com.example.model.CaptionAlignment
import com.example.model.CaptionAppearance
import com.example.model.CaptionFont
import com.example.model.CaptionSegment
import com.example.model.CaptionStyle
import com.example.model.SfxAccent
import com.example.model.SfxCue
import com.example.model.ShortVideoProject
import com.example.model.containsDevanagari
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

private const val TAG = "ShortVideoExporter"

data class ExportedArtifact(
    val file: File,
    val shareUri: Uri,
    val mimeType: String,
    val savedToGallery: Boolean,
    val label: String
)

class ShortVideoExporter(private val context: Context) {

    private fun exportDir(): File = File(context.cacheDir, "exports").apply { mkdirs() }

    private fun shareUriFor(file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    suspend fun exportSrt(project: ShortVideoProject): ExportedArtifact = withContext(Dispatchers.IO) {
        val safeName = project.title.replace(Regex("[^A-Za-z0-9_-]"), "_").take(28).ifBlank { "punchcut" }
        val file = File(exportDir(), "${safeName}_captions.srt")
        val sb = StringBuilder()
        val trimOffset = project.trimStartMs
        val sorted = project.captions
            .filter { it.endMs > project.trimStartMs && it.startMs < project.trimEndMs }
            .sortedBy { it.startMs }

        sorted.forEachIndexed { idx, cap ->
            val start = (cap.startMs - trimOffset).coerceAtLeast(0L)
            val end = (cap.endMs - trimOffset).coerceAtLeast(start + 300L)
            sb.appendLine(idx + 1)
            sb.appendLine("${formatSrtTime(start)} --> ${formatSrtTime(end)}")
            sb.appendLine(cap.text.trim())
            sb.appendLine()
        }
        file.writeText(sb.toString())
        ExportedArtifact(
            file = file,
            shareUri = shareUriFor(file),
            mimeType = "text/plain",
            savedToGallery = false,
            label = "SRT Captions (${sorted.size} cues)"
        )
    }

    suspend fun exportMixedSfxWav(project: ShortVideoProject): ExportedArtifact = withContext(Dispatchers.IO) {
        val pcm = buildMixedSfxPcm(project)
        val safeName = project.title.replace(Regex("[^A-Za-z0-9_-]"), "_").take(28).ifBlank { "punchcut" }
        val file = File(exportDir(), "${safeName}_sfx_mix.wav")
        SfxSynthesizer.writeWavFile(file, pcm, SfxSynthesizer.SAMPLE_RATE)
        ExportedArtifact(
            file = file,
            shareUri = shareUriFor(file),
            mimeType = "audio/wav",
            savedToGallery = false,
            label = "Mixed Comedy SFX Track (.wav)"
        )
    }

    suspend fun exportShortMp4(
        project: ShortVideoProject,
        onProgress: (Float) -> Unit = {}
    ): ExportedArtifact = withContext(Dispatchers.IO) {
        val safeName = project.title.replace(Regex("[^A-Za-z0-9_-]"), "_").take(28).ifBlank { "punchcut" }
        val outFile = File(exportDir(), "${safeName}_short_${System.currentTimeMillis()}.mp4")
        if (outFile.exists()) outFile.delete()

        val trimStart = project.trimStartMs.coerceAtLeast(0L)
        val trimEnd = project.trimEndMs.coerceAtLeast(trimStart + 1000L)
        val exportDurationMs = (trimEnd - trimStart).coerceIn(1000L, 45_000L)

        val width = 540
        val height = 960
        val fps = 20
        val totalFrames = ((exportDurationMs / 1000.0) * fps).toInt().coerceAtLeast(20)

        val videoFormat = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
            setInteger(MediaFormat.KEY_BIT_RATE, 2_400_000)
            setInteger(MediaFormat.KEY_FRAME_RATE, fps)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }

        val audioPcm = buildMixedSfxPcm(project)
        val audioFormat = MediaFormat.createAudioFormat(
            MediaFormat.MIMETYPE_AUDIO_AAC,
            SfxSynthesizer.SAMPLE_RATE,
            1
        ).apply {
            setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
            setInteger(MediaFormat.KEY_BIT_RATE, 128_000)
            setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384)
        }

        val videoEncoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
        val audioEncoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
        val muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

        var retriever: MediaMetadataRetriever? = null
        if (!project.videoUri.isNullOrBlank()) {
            try {
                retriever = MediaMetadataRetriever().apply {
                    setDataSource(context, Uri.parse(project.videoUri))
                }
            } catch (e: Exception) {
                Log.w(TAG, "Could not open source video for frame extraction; falling back to stage render", e)
            }
        }

        val exportFonts = ExportFontPack(
            bricolage = ResourcesCompat.getFont(context, R.font.bricolage_grotesque) ?: Typeface.DEFAULT_BOLD,
            bangers = ResourcesCompat.getFont(context, R.font.bangers) ?: Typeface.DEFAULT_BOLD,
            anton = ResourcesCompat.getFont(context, R.font.anton) ?: Typeface.DEFAULT_BOLD,
            jakarta = ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) ?: Typeface.SANS_SERIF,
            mono = ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE,
            pacifico = ResourcesCompat.getFont(context, R.font.pacifico) ?: Typeface.DEFAULT_BOLD,
            devanagari = ResourcesCompat.getFont(context, R.font.noto_sans_devanagari) ?: Typeface.DEFAULT_BOLD
        )

        var muxerStarted = false
        var videoTrackIndex = -1
        var audioTrackIndex = -1

        try {
            videoEncoder.configure(videoFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            val inputSurface = videoEncoder.createInputSurface()
            videoEncoder.start()

            audioEncoder.configure(audioFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            audioEncoder.start()

            // Pass 1: Determine both output formats by priming first buffers or encoding sequentially via temp buffers
            val videoBuffers = mutableListOf<Pair<ByteArray, MediaCodec.BufferInfo>>()
            val audioBuffers = mutableListOf<Pair<ByteArray, MediaCodec.BufferInfo>>()
            var resolvedVideoFormat: MediaFormat? = null
            var resolvedAudioFormat: MediaFormat? = null

            val vInfo = MediaCodec.BufferInfo()
            var cachedFrame: Bitmap? = null
            var lastSampledFrameMs = -1000L

            for (frameIdx in 0 until totalFrames) {
                val relMs = (frameIdx * 1000L) / fps
                val absMs = trimStart + relMs
                val canvas = inputSurface.lockCanvas(null)
                try {
                    if (retriever != null && absMs - lastSampledFrameMs >= 95L) {
                        cachedFrame?.recycle()
                        cachedFrame = try {
                            retriever.getFrameAtTime(absMs * 1000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                        } catch (_: Exception) {
                            null
                        }
                        lastSampledFrameMs = absMs
                    }
                    drawExportFrame(
                        canvas = canvas,
                        width = width,
                        height = height,
                        sourceBitmap = cachedFrame,
                        project = project,
                        currentAbsMs = absMs,
                        fonts = exportFonts
                    )
                } finally {
                    inputSurface.unlockCanvasAndPost(canvas)
                }

                drainEncoderToMemory(videoEncoder, vInfo, videoBuffers) { resolvedVideoFormat = it }
                onProgress((frameIdx.toFloat() / totalFrames) * 0.72f)
            }

            cachedFrame?.recycle()
            videoEncoder.signalEndOfInputStream()
            drainEncoderToMemory(videoEncoder, vInfo, videoBuffers, waitForEos = true) {
                resolvedVideoFormat = it
            }

            // Pass 2: Encode mixed comedy SFX PCM into AAC frames
            val aInfo = MediaCodec.BufferInfo()
            val pcmBytes = ByteBuffer.allocate(audioPcm.size * 2).order(ByteOrder.LITTLE_ENDIAN)
            for (s in audioPcm) pcmBytes.putShort(s)
            val rawAudio = pcmBytes.array()
            var offset = 0
            var audioPtsUs = 0L
            var inputDone = false
            var outputDone = false

            while (!outputDone) {
                if (!inputDone) {
                    val inIdx = audioEncoder.dequeueInputBuffer(10_000L)
                    if (inIdx >= 0) {
                        val inBuf = audioEncoder.getInputBuffer(inIdx)!!
                        inBuf.clear()
                        if (offset >= rawAudio.size) {
                            audioEncoder.queueInputBuffer(inIdx, 0, 0, audioPtsUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            val chunk = min(inBuf.remaining(), rawAudio.size - offset)
                            inBuf.put(rawAudio, offset, chunk)
                            audioEncoder.queueInputBuffer(inIdx, 0, chunk, audioPtsUs, 0)
                            offset += chunk
                            val samplesSent = chunk / 2
                            audioPtsUs += (samplesSent * 1_000_000L) / SfxSynthesizer.SAMPLE_RATE
                        }
                    }
                }
                val outIdx = audioEncoder.dequeueOutputBuffer(aInfo, 10_000L)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        resolvedAudioFormat = audioEncoder.outputFormat
                    }
                    outIdx >= 0 -> {
                        val outBuf = audioEncoder.getOutputBuffer(outIdx)!!
                        if ((aInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && aInfo.size > 0) {
                            outBuf.position(aInfo.offset)
                            outBuf.limit(aInfo.offset + aInfo.size)
                            val copy = ByteArray(aInfo.size)
                            outBuf.get(copy)
                            val copyInfo = MediaCodec.BufferInfo().apply {
                                set(0, aInfo.size, aInfo.presentationTimeUs, aInfo.flags)
                            }
                            audioBuffers.add(copy to copyInfo)
                        }
                        audioEncoder.releaseOutputBuffer(outIdx, false)
                        if ((aInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            outputDone = true
                        }
                    }
                }
            }
            onProgress(0.90f)

            val vFmt = resolvedVideoFormat ?: throw IllegalStateException("Video encoder did not produce output format")
            videoTrackIndex = muxer.addTrack(vFmt)
            if (resolvedAudioFormat != null && audioBuffers.isNotEmpty()) {
                audioTrackIndex = muxer.addTrack(resolvedAudioFormat!!)
            }
            muxer.start()
            muxerStarted = true

            // Write video samples with uniform monotonic timestamps
            var lastVideoPts = -1L
            videoBuffers.forEachIndexed { idx, (bytes, info) ->
                val pts = maxOf(lastVideoPts + 1L, (idx * 1_000_000L) / fps)
                lastVideoPts = pts
                info.presentationTimeUs = pts
                muxer.writeSampleData(videoTrackIndex, ByteBuffer.wrap(bytes), info)
            }
            if (audioTrackIndex >= 0) {
                audioBuffers.forEach { (bytes, info) ->
                    muxer.writeSampleData(audioTrackIndex, ByteBuffer.wrap(bytes), info)
                }
            }
            onProgress(0.96f)
        } finally {
            try { retriever?.release() } catch (_: Exception) {}
            try { videoEncoder.stop() } catch (_: Exception) {}
            try { videoEncoder.release() } catch (_: Exception) {}
            try { audioEncoder.stop() } catch (_: Exception) {}
            try { audioEncoder.release() } catch (_: Exception) {}
            if (muxerStarted) {
                try { muxer.stop() } catch (_: Exception) {}
            }
            try { muxer.release() } catch (_: Exception) {}
        }

        val savedGallery = saveMp4ToGallery(outFile, "${safeName}_punchcut.mp4")
        onProgress(1.0f)
        ExportedArtifact(
            file = outFile,
            shareUri = shareUriFor(outFile),
            mimeType = "video/mp4",
            savedToGallery = savedGallery,
            label = if (savedGallery) "Saved to Movies/PunchCut" else "Ready to Share (.mp4)"
        )
    }

    private fun drainEncoderToMemory(
        encoder: MediaCodec,
        info: MediaCodec.BufferInfo,
        sink: MutableList<Pair<ByteArray, MediaCodec.BufferInfo>>,
        waitForEos: Boolean = false,
        onFormatChanged: (MediaFormat) -> Unit
    ) {
        var safety = 0
        while (safety < 200) {
            safety++
            val outIdx = encoder.dequeueOutputBuffer(info, if (waitForEos) 10_000L else 0L)
            when {
                outIdx == MediaCodec.INFO_TRY_AGAIN_LATER -> {
                    if (!waitForEos) return
                }
                outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    onFormatChanged(encoder.outputFormat)
                }
                outIdx >= 0 -> {
                    val buf = encoder.getOutputBuffer(outIdx)
                    if (buf != null && (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0 && info.size > 0) {
                        buf.position(info.offset)
                        buf.limit(info.offset + info.size)
                        val bytes = ByteArray(info.size)
                        buf.get(bytes)
                        val copyInfo = MediaCodec.BufferInfo().apply {
                            set(0, info.size, info.presentationTimeUs, info.flags)
                        }
                        sink.add(bytes to copyInfo)
                    }
                    encoder.releaseOutputBuffer(outIdx, false)
                    if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) return
                }
            }
        }
    }

    private data class ExportFontPack(
        val bricolage: Typeface,
        val bangers: Typeface,
        val anton: Typeface,
        val jakarta: Typeface,
        val mono: Typeface,
        val pacifico: Typeface,
        val devanagari: Typeface
    )

    private fun drawExportFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        sourceBitmap: Bitmap?,
        project: ShortVideoProject,
        currentAbsMs: Long,
        fonts: ExportFontPack
    ) {
        // 1. Background video frame or vibrant animated comedy stage
        if (sourceBitmap != null) {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            canvas.drawColor(Color.parseColor("#0E0F14"))
            val srcRatio = sourceBitmap.width.toFloat() / sourceBitmap.height.coerceAtLeast(1)
            val dstRatio = width.toFloat() / height
            val dstRect = if (srcRatio > dstRatio) {
                val drawH = height
                val drawW = (drawH * srcRatio).toInt()
                val left = (width - drawW) / 2
                Rect(left, 0, left + drawW, drawH)
            } else {
                val drawW = width
                val drawH = (drawW / srcRatio).toInt()
                val top = (height - drawH) / 2
                Rect(0, top, drawW, top + drawH)
            }
            canvas.drawBitmap(sourceBitmap, null, dstRect, bgPaint)
            val scrim = Paint().apply {
                shader = LinearGradient(
                    0f, height * 0.55f, 0f, height.toFloat(),
                    Color.TRANSPARENT, Color.argb(190, 10, 11, 16), Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, height * 0.55f, width.toFloat(), height.toFloat(), scrim)
        } else {
            val t = currentAbsMs / 1000.0
            val bgPaint = Paint().apply {
                shader = LinearGradient(
                    0f, 0f, width.toFloat(), height.toFloat(),
                    Color.parseColor("#141724"),
                    Color.parseColor("#0D0E14"),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

            val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val barCount = 18
            val barW = width * 0.028f
            val gap = width * 0.018f
            val totalW = barCount * barW + (barCount - 1) * gap
            val startX = (width - totalW) / 2f
            val centerY = height * 0.42f
            for (i in 0 until barCount) {
                val wave = abs(sin(t * 5.2 + i * 0.55)).toFloat()
                val barH = 32f + wave * 150f
                barPaint.color = if (i % 3 == 0) Color.parseColor("#FF5722")
                else if (i % 3 == 1) Color.parseColor("#C6FF00")
                else Color.parseColor("#00E5FF")
                val x = startX + i * (barW + gap)
                canvas.drawRoundRect(
                    RectF(x, centerY - barH / 2f, x + barW, centerY + barH / 2f),
                    12f, 12f, barPaint
                )
            }

            val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(170, 30, 33, 48) }
            canvas.drawRoundRect(RectF(40f, 56f, width - 40f, 126f), 26f, 26f, pillPaint)
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#F5F6FA")
                textSize = 26f
                typeface = if (project.title.containsDevanagari()) fonts.devanagari else fonts.bricolage
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(project.title.take(28), width / 2f, 100f, titlePaint)
        }

        // 2. Active SFX Visual Pop Badge
        val activeCue = project.sfxCues.firstOrNull { cue ->
            currentAbsMs >= cue.timestampMs && currentAbsMs <= cue.timestampMs + 850L
        }
        if (activeCue != null) {
            drawSfxPopBadge(canvas, width, activeCue, fonts.bangers)
        }

        // 3. Active Styled Caption Burn-in with CaptionAppearance
        val activeCaption = project.captions.firstOrNull { cap ->
            currentAbsMs in cap.startMs..cap.endMs
        }
        if (activeCaption != null) {
            drawCaptionBurnIn(
                canvas = canvas,
                width = width,
                height = height,
                caption = activeCaption,
                style = project.captionStyle,
                appearance = project.captionAppearance,
                fonts = fonts
            )
        }
    }

    private fun drawSfxPopBadge(
        canvas: Canvas,
        width: Int,
        cue: SfxCue,
        bangersTypeface: Typeface
    ) {
        val accentColor = when (cue.sfxType.accent) {
            SfxAccent.TANGERINE -> Color.parseColor("#FF5722")
            SfxAccent.LIME -> Color.parseColor("#C6FF00")
            SfxAccent.CYAN -> Color.parseColor("#00E5FF")
            SfxAccent.VIOLET -> Color.parseColor("#B388FF")
            SfxAccent.YELLOW -> Color.parseColor("#FFD600")
            SfxAccent.ROSE -> Color.parseColor("#FF4D6D")
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (cue.sfxType.accent == SfxAccent.LIME || cue.sfxType.accent == SfxAccent.YELLOW) {
                Color.parseColor("#101218")
            } else {
                Color.WHITE
            }
            textSize = 36f
            typeface = bangersTypeface
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.08f
        }
        val label = cue.sfxType.badgeText
        val textW = textPaint.measureText(label)
        val rect = RectF(
            width / 2f - textW / 2f - 36f,
            156f,
            width / 2f + textW / 2f + 36f,
            224f
        )
        canvas.save()
        canvas.rotate(-4f, width / 2f, 190f)
        val badgeBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            this.style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        canvas.drawRoundRect(rect, 22f, 22f, badgeBg)
        canvas.drawRoundRect(rect, 22f, 22f, stroke)
        canvas.drawText(label, width / 2f, 203f, textPaint)
        canvas.restore()
    }

    private fun drawCaptionBurnIn(
        canvas: Canvas,
        width: Int,
        height: Int,
        caption: CaptionSegment,
        style: CaptionStyle,
        appearance: CaptionAppearance,
        fonts: ExportFontPack
    ) {
        val isHindi = caption.text.containsDevanagari()
        val words = caption.text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (word in words) {
            if (current.length + word.length > 22 && current.isNotEmpty()) {
                lines.add(current.toString())
                current = StringBuilder(word)
            } else {
                if (current.isNotEmpty()) current.append(" ")
                current.append(word)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())

        val resolvedTypeface = if (isHindi) {
            Typeface.create(fonts.devanagari, Typeface.BOLD)
        } else {
            when (appearance.font) {
                CaptionFont.AUTO -> if (style == CaptionStyle.COMIC_BANGERS) fonts.bangers else fonts.bricolage
                CaptionFont.BRICOLAGE -> fonts.bricolage
                CaptionFont.ANTON -> fonts.anton
                CaptionFont.BANGERS -> fonts.bangers
                CaptionFont.JAKARTA -> Typeface.create(fonts.jakarta, Typeface.BOLD)
                CaptionFont.MONO -> Typeface.create(fonts.mono, Typeface.BOLD)
                CaptionFont.PACIFICO -> fonts.pacifico
            }
        }

        val scaledPx = (appearance.fontSizeSp.coerceIn(13f, 34f) * 1.85f)
        val mainColor = appearance.textColorArgb.toInt()
        val accentColor = appearance.accentColorArgb.toInt()

        val paintAlign = when (appearance.alignment) {
            CaptionAlignment.START -> Paint.Align.LEFT
            CaptionAlignment.CENTER -> Paint.Align.CENTER
            CaptionAlignment.END -> Paint.Align.RIGHT
        }

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = paintAlign
            textSize = if (style == CaptionStyle.COMIC_BANGERS && !isHindi) scaledPx * 1.12f else scaledPx
            typeface = resolvedTypeface
            color = when (style) {
                CaptionStyle.COMIC_BANGERS -> accentColor
                else -> mainColor
            }
        }
        val strokePaint = Paint(textPaint).apply {
            color = Color.BLACK
            this.style = Paint.Style.STROKE
            strokeWidth = 10f
        }

        val lineHeight = textPaint.textSize * 1.32f
        val blockHeight = lines.size * lineHeight
        val anchorY = (height * appearance.verticalPosition.coerceIn(0.14f, 0.90f))
        val baseY = (anchorY - blockHeight / 2f).coerceIn(textPaint.textSize + 24f, height - blockHeight)
        val baseX = when (appearance.alignment) {
            CaptionAlignment.START -> 46f
            CaptionAlignment.CENTER -> width / 2f
            CaptionAlignment.END -> width - 46f
        } + (appearance.horizontalOffset.coerceIn(-0.30f, 0.30f) * width)

        if (style == CaptionStyle.NEON_PILL || style == CaptionStyle.CINEMA_CLEAN) {
            val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (style == CaptionStyle.NEON_PILL) {
                    accentColor
                } else {
                    Color.argb(205, 14, 15, 20)
                }
            }
            val boxOffset = (appearance.horizontalOffset.coerceIn(-0.30f, 0.30f) * width)
            canvas.drawRoundRect(
                RectF(
                    (36f + boxOffset).coerceAtLeast(12f),
                    baseY - textPaint.textSize,
                    (width - 36f + boxOffset).coerceAtMost(width - 12f),
                    baseY + blockHeight - 10f
                ),
                24f, 24f, boxPaint
            )
        }

        lines.forEachIndexed { idx, line ->
            val y = baseY + idx * lineHeight
            val rendered = if (!isHindi && (style == CaptionStyle.KINETIC_POP || style == CaptionStyle.COMIC_BANGERS)) {
                line.uppercase()
            } else {
                line
            }
            if (style == CaptionStyle.KINETIC_POP || style == CaptionStyle.COMIC_BANGERS) {
                canvas.drawText(rendered, baseX, y, strokePaint)
                canvas.drawText(rendered, baseX, y, textPaint)
            } else {
                canvas.drawText(rendered, baseX, y, textPaint)
            }
        }
    }

    private fun buildMixedSfxPcm(project: ShortVideoProject): ShortArray {
        val trimStart = project.trimStartMs.coerceAtLeast(0L)
        val trimEnd = project.trimEndMs.coerceAtLeast(trimStart + 1000L)
        val durationMs = (trimEnd - trimStart).coerceIn(1000L, 45_000L)
        val totalSamples = ((durationMs / 1000.0) * SfxSynthesizer.SAMPLE_RATE).toInt().coerceAtLeast(SfxSynthesizer.SAMPLE_RATE)
        val mix = FloatArray(totalSamples)
        val cache = mutableMapOf<String, ShortArray>()

        project.sfxCues
            .filter { it.timestampMs in trimStart..trimEnd }
            .forEach { cue ->
                val relMs = cue.timestampMs - trimStart
                val startSample = ((relMs / 1000.0) * SfxSynthesizer.SAMPLE_RATE).toInt()
                val sfxPcm = cache.getOrPut(cue.sfxType.id) { SfxSynthesizer.synthesizePcm(cue.sfxType) }
                val gain = (cue.volume * project.sfxMasterVolume).coerceIn(0f, 1.5f)
                for (i in sfxPcm.indices) {
                    val dst = startSample + i
                    if (dst in 0 until totalSamples) {
                        mix[dst] += (sfxPcm[i] / 32768f) * gain
                    }
                }
            }

        return ShortArray(totalSamples) { idx ->
            (mix[idx].coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun saveMp4ToGallery(source: File, displayName: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Video.Media.DISPLAY_NAME, displayName)
                    put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                    put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/PunchCut")
                    put(MediaStore.Video.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values) ?: return false
                resolver.openOutputStream(uri)?.use { out ->
                    FileInputStream(source).use { inp -> inp.copyTo(out) }
                }
                values.clear()
                values.put(MediaStore.Video.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                true
            } else {
                val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_MOVIES), "PunchCut").apply { mkdirs() }
                val dst = File(dir, displayName)
                FileInputStream(source).use { inp -> FileOutputStream(dst).use { out -> inp.copyTo(out) } }
                true
            }
        } catch (e: Exception) {
            Log.w(TAG, "Gallery save skipped, share URI still available", e)
            false
        }
    }

    private fun formatSrtTime(ms: Long): String {
        val clamped = ms.coerceAtLeast(0L)
        val hours = clamped / 3_600_000L
        val minutes = (clamped % 3_600_000L) / 60_000L
        val seconds = (clamped % 60_000L) / 1000L
        val millis = clamped % 1000L
        return "%02d:%02d:%02d,%03d".format(hours, minutes, seconds, millis)
    }
}
