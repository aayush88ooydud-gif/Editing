package com.example.ui.components

import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface as ComposeSurface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.IntOffset
import com.example.model.CaptionAlignment
import com.example.model.CaptionAppearance
import com.example.model.CaptionFont
import com.example.model.CaptionSegment
import com.example.model.CaptionStyle
import com.example.model.ShortVideoProject
import com.example.model.containsDevanagari
import com.example.model.formatTimecode
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AntonFontFamily
import com.example.ui.theme.BangersFontFamily
import com.example.ui.theme.BricolageFontFamily
import com.example.ui.theme.ComicYellow
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.PacificoFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.TangerinePunch
import com.example.viewmodel.ActiveSfxPopup
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

private const val TAG = "ShortVideoStage"

@Composable
fun ShortVideoStagePreview(
    project: ShortVideoProject,
    playheadMs: Long,
    isPlaying: Boolean,
    activePopup: ActiveSfxPopup?,
    onTogglePlayback: () -> Unit,
    onVideoPositionTick: (Long) -> Unit,
    onDragCaptionPosition: (verticalPosition: Float, horizontalOffset: Float) -> Unit = { _, _ -> },
    showFallbackCaptionWhenPaused: Boolean = false,
    modifier: Modifier = Modifier
) {
    val activeCaption = remember(project.captions, playheadMs, showFallbackCaptionWhenPaused) {
        project.captions.firstOrNull { playheadMs in it.startMs..it.endMs }
            ?: if (showFallbackCaptionWhenPaused) {
                project.captions.firstOrNull()
                    ?: CaptionSegment(
                        startMs = 0L,
                        endMs = 2000L,
                        text = "Sample PunchCut Caption!",
                        highlightWord = "PunchCut"
                    )
            } else {
                null
            }
    }

    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(9f / 16f)
            .clip(RoundedCornerShape(24.dp))
            .background(ObsidianCanvas)
            .border(1.dp, StudioOutline, RoundedCornerShape(24.dp))
            .clickable(onClick = onTogglePlayback)
            .testTag("video_stage_preview"),
        contentAlignment = Alignment.Center
    ) {
        val stageWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val stageHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        if (!project.videoUri.isNullOrBlank()) {
            RealVideoTexturePlayer(
                videoUri = project.videoUri,
                playheadMs = playheadMs,
                isPlaying = isPlaying,
                volume = project.originalVolume,
                onVideoPositionTick = onVideoPositionTick
            )
        } else {
            AnimatedComedyStageCanvas(
                playheadMs = playheadMs,
                isPlaying = isPlaying,
                mood = project.detectedMood
            )
        }

        // Bottom contrast scrim so captions are always legible
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.35f),
                        0.30f to Color.Transparent,
                        0.62f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.78f)
                    )
                )
        )

        // Top status pill (Vibe + live timecode)
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ComposeSurface(
                color = ObsidianCanvas.copy(alpha = 0.72f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, StudioOutline)
            ) {
                Text(
                    text = "${project.comedyVibe.label.uppercase()} • ${project.captionLanguage.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AcidLime,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            ComposeSurface(
                color = ObsidianCanvas.copy(alpha = 0.72f),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = formatTimecode(playheadMs),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        // Animated comedic SFX popup burst
        AnimatedVisibility(
            visible = activePopup != null,
            enter = scaleIn(
                initialScale = 0.45f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            ) + fadeIn(),
            exit = scaleOut(targetScale = 0.85f) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 56.dp)
        ) {
            activePopup?.let { popup ->
                val accent = popup.cue.sfxType.accent
                ComposeSurface(
                    color = accent.color(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(2.dp, Color.Black),
                    shadowElevation = 10.dp,
                    modifier = Modifier.rotate(-3.5f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = popup.cue.sfxType.icon(),
                            contentDescription = null,
                            tint = accent.onColor(),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = popup.cue.sfxType.badgeText,
                            fontFamily = BangersFontFamily,
                            fontSize = 20.sp,
                            letterSpacing = 1.sp,
                            color = accent.onColor()
                        )
                    }
                }
            }
        }

        // Center paused play badge
        if (!isPlaying) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(TangerinePunch.copy(alpha = 0.92f))
                    .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Play short preview",
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        // Live customizable & draggable caption overlay positioned anywhere on the frame
        val appearance = project.captionAppearance
        val latestAppearance by rememberUpdatedState(appearance)
        val latestOnDrag by rememberUpdatedState(onDragCaptionPosition)
        val captionAlignmentBox = when (appearance.alignment) {
            CaptionAlignment.START -> Alignment.TopStart
            CaptionAlignment.CENTER -> Alignment.TopCenter
            CaptionAlignment.END -> Alignment.TopEnd
        }
        val yOffsetPx = ((appearance.verticalPosition.coerceIn(0.14f, 0.90f) - 0.08f) * stageHeightPx).roundToInt()
        val xOffsetPx = (appearance.horizontalOffset.coerceIn(-0.30f, 0.30f) * stageWidthPx).roundToInt()

        Box(
            modifier = Modifier
                .align(captionAlignmentBox)
                .fillMaxWidth()
                .offset { IntOffset(xOffsetPx, yOffsetPx) }
                .padding(horizontal = 14.dp)
                .pointerInput(stageWidthPx, stageHeightPx) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val cur = latestAppearance
                        val nextV = (cur.verticalPosition + dragAmount.y / stageHeightPx).coerceIn(0.14f, 0.90f)
                        val nextH = (cur.horizontalOffset + dragAmount.x / stageWidthPx).coerceIn(-0.30f, 0.30f)
                        latestOnDrag(nextV, nextH)
                    }
                }
                .then(
                    if (showFallbackCaptionWhenPaused && activeCaption != null) {
                        Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                width = 1.dp,
                                color = CyberCyan.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    } else {
                        Modifier
                    }
                )
                .testTag("draggable_caption_overlay"),
            contentAlignment = when (appearance.alignment) {
                CaptionAlignment.START -> Alignment.CenterStart
                CaptionAlignment.CENTER -> Alignment.Center
                CaptionAlignment.END -> Alignment.CenterEnd
            }
        ) {
            if (activeCaption != null) {
                StyledCaptionOverlay(
                    caption = activeCaption,
                    style = project.captionStyle,
                    appearance = appearance
                )
            } else if (project.captions.isEmpty()) {
                ComposeSurface(
                    color = StudioCard.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Tap AI Magic to generate timed captions",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

fun CaptionFont.resolveFontFamily(style: CaptionStyle, isHindi: Boolean): FontFamily {
    if (isHindi) return DevanagariFontFamily
    return when (this) {
        CaptionFont.AUTO -> if (style == CaptionStyle.COMIC_BANGERS) BangersFontFamily else BricolageFontFamily
        CaptionFont.BRICOLAGE -> BricolageFontFamily
        CaptionFont.ANTON -> AntonFontFamily
        CaptionFont.BANGERS -> BangersFontFamily
        CaptionFont.JAKARTA -> PlusJakartaFontFamily
        CaptionFont.MONO -> JetBrainsMonoFontFamily
        CaptionFont.PACIFICO -> PacificoFontFamily
    }
}

@Composable
private fun StyledCaptionOverlay(
    caption: CaptionSegment,
    style: CaptionStyle,
    appearance: CaptionAppearance
) {
    val highlight = caption.highlightWord.trim()
    val isHindi = caption.text.containsDevanagari()
    val fontFamily = appearance.font.resolveFontFamily(style, isHindi)
    val baseSize = appearance.fontSizeSp.coerceIn(13f, 34f)
    val textColor = Color(appearance.textColorArgb.toInt())
    val accentColor = Color(appearance.accentColorArgb.toInt())
    val textAlign = when (appearance.alignment) {
        CaptionAlignment.START -> TextAlign.Start
        CaptionAlignment.CENTER -> TextAlign.Center
        CaptionAlignment.END -> TextAlign.End
    }

    when (style) {
        CaptionStyle.KINETIC_POP -> {
            val annotated = buildAnnotatedString {
                val words = caption.text.split(" ")
                words.forEachIndexed { idx, w ->
                    val isHit = highlight.isNotEmpty() && w.contains(highlight, ignoreCase = true)
                    withStyle(
                        SpanStyle(
                            color = if (isHit) accentColor else textColor,
                            fontSize = if (isHit) (baseSize + 3f).sp else baseSize.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    ) {
                        append(if (isHindi) w else w.uppercase())
                    }
                    if (idx < words.lastIndex) append(" ")
                }
            }
            Text(
                text = annotated,
                fontFamily = fontFamily,
                textAlign = textAlign,
                lineHeight = (baseSize * 1.28f).sp,
                style = MaterialTheme.typography.titleLarge.copy(
                    shadow = Shadow(
                        color = Color.Black,
                        offset = Offset(2f, 4f),
                        blurRadius = 6f
                    )
                )
            )
        }

        CaptionStyle.NEON_PILL -> {
            ComposeSurface(
                color = accentColor,
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 6.dp
            ) {
                Text(
                    text = caption.text,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (baseSize * 0.9f).sp,
                    color = textColor,
                    textAlign = textAlign,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        CaptionStyle.COMIC_BANGERS -> {
            Text(
                text = if (isHindi) caption.text else caption.text.uppercase(),
                fontFamily = fontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (if (isHindi) baseSize else baseSize + 3f).sp,
                letterSpacing = if (isHindi) 0.sp else 1.2.sp,
                lineHeight = (baseSize * 1.3f).sp,
                color = accentColor,
                textAlign = textAlign,
                modifier = Modifier.rotate(-2f),
                style = MaterialTheme.typography.headlineSmall.copy(
                    shadow = Shadow(
                        color = Color.Black,
                        offset = Offset(4f, 4f),
                        blurRadius = 2f
                    )
                )
            )
        }

        CaptionStyle.CINEMA_CLEAN -> {
            ComposeSurface(
                color = ObsidianCanvas.copy(alpha = 0.84f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
            ) {
                Text(
                    text = caption.text,
                    fontFamily = fontFamily,
                    fontSize = (baseSize * 0.88f).sp,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = textColor,
                    textAlign = textAlign,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
private fun AnimatedComedyStageCanvas(
    playheadMs: Long,
    isPlaying: Boolean,
    mood: String
) {
    val t = playheadMs / 1000f
    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF28203E), Color(0xFF131520), ObsidianCanvas),
                    center = Offset(size.width * 0.5f, size.height * 0.36f),
                    radius = size.height * 0.72f
                )
            )
            val barCount = 16
            val barW = size.width * 0.032f
            val gap = size.width * 0.022f
            val totalW = barCount * barW + (barCount - 1) * gap
            val startX = (size.width - totalW) / 2f
            val midY = size.height * 0.44f
            for (i in 0 until barCount) {
                val factor = if (isPlaying) abs(sin(t * 5.8f + i * 0.55f)) else 0.25f + 0.3f * abs(sin(i * 0.6f))
                val barH = size.height * (0.04f + 0.18f * factor)
                val color = when (i % 3) {
                    0 -> TangerinePunch
                    1 -> AcidLime
                    else -> CyberCyan
                }
                drawRoundRect(
                    color = color,
                    topLeft = Offset(startX + i * (barW + gap), midY - barH / 2f),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(12f, 12f)
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 86.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = CyberCyan.copy(alpha = 0.85f),
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = mood,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.75f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun RealVideoTexturePlayer(
    videoUri: String,
    playheadMs: Long,
    isPlaying: Boolean,
    volume: Float,
    onVideoPositionTick: (Long) -> Unit
) {
    val context = LocalContext.current
    var mediaPlayer by remember(videoUri) { mutableStateOf<MediaPlayer?>(null) }
    var isPrepared by remember(videoUri) { mutableStateOf(false) }

    DisposableEffect(videoUri) {
        onDispose {
            try {
                mediaPlayer?.stop()
            } catch (_: Exception) {}
            try {
                mediaPlayer?.release()
            } catch (_: Exception) {}
            mediaPlayer = null
            isPrepared = false
        }
    }

    LaunchedEffect(isPlaying, isPrepared, mediaPlayer) {
        val player = mediaPlayer ?: return@LaunchedEffect
        if (!isPrepared) return@LaunchedEffect
        try {
            if (isPlaying) {
                if (abs(player.currentPosition - playheadMs) > 250L) {
                    player.seekTo(playheadMs.toInt())
                }
                if (!player.isPlaying) player.start()
            } else {
                if (player.isPlaying) player.pause()
            }
        } catch (e: Exception) {
            Log.w(TAG, "MediaPlayer playback toggle issue", e)
        }
    }

    LaunchedEffect(playheadMs, isPlaying, isPrepared) {
        val player = mediaPlayer ?: return@LaunchedEffect
        if (!isPrepared) return@LaunchedEffect
        if (!isPlaying || abs(player.currentPosition - playheadMs) > 450L) {
            try {
                player.seekTo(playheadMs.toInt())
            } catch (_: Exception) {}
        }
    }

    LaunchedEffect(volume, isPrepared, mediaPlayer) {
        val player = mediaPlayer ?: return@LaunchedEffect
        if (isPrepared) {
            val v = volume.coerceIn(0f, 1f)
            try {
                player.setVolume(v, v)
            } catch (_: Exception) {}
        }
    }

    LaunchedEffect(isPlaying, isPrepared, mediaPlayer) {
        val player = mediaPlayer ?: return@LaunchedEffect
        while (isPlaying && isPrepared) {
            try {
                if (player.isPlaying) {
                    onVideoPositionTick(player.currentPosition.toLong())
                }
            } catch (_: Exception) {}
            delay(28L)
        }
    }

    AndroidView(
        factory = { ctx ->
            TextureView(ctx).apply {
                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(st: SurfaceTexture, w: Int, h: Int) {
                        try {
                            val mp = MediaPlayer().apply {
                                setDataSource(context, Uri.parse(videoUri))
                                setSurface(Surface(st))
                                isLooping = false
                                setOnPreparedListener { ready ->
                                    isPrepared = true
                                    ready.setVolume(volume, volume)
                                    ready.seekTo(playheadMs.toInt())
                                    if (isPlaying) ready.start()
                                }
                                setOnErrorListener { _, what, extra ->
                                    Log.e(TAG, "MediaPlayer error what=$what extra=$extra")
                                    true
                                }
                                prepareAsync()
                            }
                            mediaPlayer = mp
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed to prepare MediaPlayer for $videoUri", e)
                        }
                    }

                    override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, w: Int, h: Int) = Unit

                    override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                        try {
                            mediaPlayer?.release()
                        } catch (_: Exception) {}
                        mediaPlayer = null
                        isPrepared = false
                        return true
                    }

                    override fun onSurfaceTextureUpdated(st: SurfaceTexture) = Unit
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}
