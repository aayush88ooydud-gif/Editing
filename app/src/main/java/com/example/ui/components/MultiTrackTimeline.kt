package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.model.CaptionSegment
import com.example.model.SfxCue
import com.example.model.ShortVideoProject
import com.example.model.formatTimecode
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AcidLimeContainer
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.InkMuted
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioElevated
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.TangerinePunch
import kotlin.math.roundToInt

@Composable
fun MultiTrackTimeline(
    project: ShortVideoProject,
    playheadMs: Long,
    onSeek: (Long) -> Unit,
    onSelectCaption: (CaptionSegment) -> Unit,
    onSelectSfxCue: (SfxCue) -> Unit,
    modifier: Modifier = Modifier
) {
    val safeDuration = project.durationMs.coerceAtLeast(1000L)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("multi_track_timeline"),
        color = StudioCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, StudioOutline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Timecode header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${formatTimecode(playheadMs)} / ${formatTimecode(safeDuration)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TangerinePunch
                )
                Text(
                    text = "TRIM ${formatTimecode(project.trimStartMs)}–${formatTimecode(project.trimEndMs)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
            ) {
                val timelineMaxWidth = maxWidth
                val trackWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                val playheadFraction = (playheadMs.toFloat() / safeDuration).coerceIn(0f, 1f)
                val playheadX = (playheadFraction * trackWidthPx).roundToInt()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(safeDuration, trackWidthPx) {
                            detectTapGestures { offset ->
                                val frac = (offset.x / trackWidthPx).coerceIn(0f, 1f)
                                onSeek((frac * safeDuration).toLong())
                            }
                        }
                        .pointerInput(safeDuration, trackWidthPx) {
                            detectHorizontalDragGestures { change, _ ->
                                change.consume()
                                val frac = (change.position.x / trackWidthPx).coerceIn(0f, 1f)
                                onSeek((frac * safeDuration).toLong())
                            }
                        },
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Trim & ruler strip
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(ObsidianCanvas)
                    ) {
                        val trimStartFrac = (project.trimStartMs.toFloat() / safeDuration).coerceIn(0f, 1f)
                        val trimEndFrac = (project.trimEndMs.toFloat() / safeDuration).coerceIn(trimStartFrac, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth((trimEndFrac - trimStartFrac).coerceAtLeast(0.02f))
                                .offset { IntOffset((trimStartFrac * trackWidthPx).roundToInt(), 0) }
                                .background(StudioElevated)
                                .border(1.dp, TangerinePunch.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                        )
                    }

                    // Track 1: Auto Captions
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ObsidianCanvas.copy(alpha = 0.78f))
                    ) {
                        if (project.captions.isEmpty()) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Subtitles,
                                    contentDescription = null,
                                    tint = InkMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Caption track — tap AI Auto-Caption or + Add",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                            }
                        } else {
                            project.captions.forEach { cap ->
                                val startFrac = (cap.startMs.toFloat() / safeDuration).coerceIn(0f, 0.96f)
                                val widthFrac = ((cap.endMs - cap.startMs).toFloat() / safeDuration)
                                    .coerceIn(0.08f, 1f - startFrac)
                                val isActive = playheadMs in cap.startMs..cap.endMs
                                Box(
                                    modifier = Modifier
                                        .offset { IntOffset((startFrac * trackWidthPx).roundToInt(), 0) }
                                        .width((timelineMaxWidth * widthFrac).coerceAtLeast(36.dp))
                                        .fillMaxHeight()
                                        .padding(vertical = 4.dp, horizontal = 1.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isActive) AcidLime else AcidLimeContainer)
                                        .border(
                                            1.dp,
                                            if (isActive) Color.White else AcidLime.copy(alpha = 0.55f),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable {
                                            onSeek(cap.startMs)
                                            onSelectCaption(cap)
                                        }
                                        .padding(horizontal = 6.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = cap.text,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isActive) ObsidianCanvas else AcidLime,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Track 2: Comedy Sound Design SFX
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ObsidianCanvas.copy(alpha = 0.78f))
                    ) {
                        if (project.sfxCues.isEmpty()) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    tint = CyberCyan.copy(alpha = 0.7f),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "SFX track — funny sound cues appear here",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                            }
                        } else {
                            project.sfxCues.forEach { cue ->
                                val startFrac = (cue.timestampMs.toFloat() / safeDuration).coerceIn(0f, 0.90f)
                                val accent = cue.sfxType.accent
                                Box(
                                    modifier = Modifier
                                        .offset { IntOffset((startFrac * trackWidthPx).roundToInt(), 0) }
                                        .fillMaxHeight()
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(accent.containerColor())
                                        .border(1.dp, accent.color(), RoundedCornerShape(8.dp))
                                        .clickable {
                                            onSeek(cue.timestampMs)
                                            onSelectSfxCue(cue)
                                        }
                                        .padding(horizontal = 7.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = cue.sfxType.icon(),
                                            contentDescription = cue.sfxType.displayName,
                                            tint = accent.color(),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = cue.sfxType.displayName.split(" ").last(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Glowing vertical playhead needle
                Box(
                    modifier = Modifier
                        .offset { IntOffset((playheadX - 6).coerceIn(0, trackWidthPx.toInt()), 0) }
                        .fillMaxHeight()
                        .width(12.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(TangerinePunch)
                            .border(1.5.dp, Color.White, CircleShape)
                    )
                    Spacer(
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .width(2.5.dp)
                            .fillMaxHeight()
                            .background(TangerinePunch)
                    )
                }
            }
        }
    }
}
