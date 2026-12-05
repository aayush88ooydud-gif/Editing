package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.media.ExportedArtifact
import com.example.model.CaptionSegment
import com.example.model.SfxCue
import com.example.model.SfxType
import com.example.model.formatTimecode
import com.example.ui.components.color
import com.example.ui.components.icon
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AlertRose
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.TangerinePunch
import com.example.viewmodel.ExportStatus

@Composable
fun CaptionEditDialog(
    caption: CaptionSegment,
    maxDurationMs: Long,
    onSave: (CaptionSegment) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember(caption.id) { mutableStateOf(caption.text) }
    var highlight by remember(caption.id) { mutableStateOf(caption.highlightWord) }
    var startMs by remember(caption.id) { mutableLongStateOf(caption.startMs) }
    var endMs by remember(caption.id) { mutableLongStateOf(caption.endMs) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioCard,
        title = {
            Text(
                text = "Edit Caption",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Caption Text") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = highlight,
                    onValueChange = { highlight = it },
                    label = { Text("Pop Highlight Word") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Start: ${formatTimecode(startMs)}  •  End: ${formatTimecode(endMs)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = AcidLime
                )
                Slider(
                    value = startMs.toFloat(),
                    onValueChange = {
                        val s = it.toLong().coerceIn(0L, (maxDurationMs - 400L).coerceAtLeast(0L))
                        startMs = s
                        if (endMs <= s + 350L) endMs = (s + 800L).coerceAtMost(maxDurationMs)
                    },
                    valueRange = 0f..maxDurationMs.toFloat().coerceAtLeast(1000f),
                    colors = SliderDefaults.colors(thumbColor = AcidLime, activeTrackColor = AcidLime)
                )
                Slider(
                    value = endMs.toFloat(),
                    onValueChange = {
                        endMs = it.toLong().coerceIn((startMs + 350L).coerceAtMost(maxDurationMs), maxDurationMs)
                    },
                    valueRange = 0f..maxDurationMs.toFloat().coerceAtLeast(1000f),
                    colors = SliderDefaults.colors(thumbColor = TangerinePunch, activeTrackColor = TangerinePunch)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (text.isNotBlank()) {
                        onSave(
                            caption.copy(
                                text = text.trim(),
                                highlightWord = highlight.trim(),
                                startMs = startMs,
                                endMs = endMs
                            )
                        )
                    }
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = AcidLime, contentColor = ObsidianCanvas)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = {
                    onDelete()
                    onDismiss()
                }) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = AlertRose, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Delete", color = AlertRose)
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = InkSecondary)
                }
            }
        }
    )
}

@Composable
fun SfxCueEditDialog(
    cue: SfxCue,
    maxDurationMs: Long,
    onAudition: (SfxType, Float) -> Unit,
    onSave: (SfxCue) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedType by remember(cue.id) { mutableStateOf(cue.sfxType) }
    var momentLabel by remember(cue.id) { mutableStateOf(cue.momentLabel) }
    var timestampMs by remember(cue.id) { mutableLongStateOf(cue.timestampMs) }
    var volume by remember(cue.id) { mutableFloatStateOf(cue.volume) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioCard,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Edit Funny SFX", style = MaterialTheme.typography.titleLarge, color = Color.White)
                OutlinedButton(
                    onClick = { onAudition(selectedType, volume) },
                    border = BorderStroke(1.dp, selectedType.accent.color())
                ) {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = selectedType.accent.color(), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Test", color = Color.White)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SfxType.entries) { sfx ->
                        val active = sfx == selectedType
                        FilterChip(
                            selected = active,
                            onClick = {
                                selectedType = sfx
                                onAudition(sfx, volume)
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = sfx.icon(),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(sfx.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = sfx.accent.color(),
                                selectedLabelColor = ObsidianCanvas,
                                selectedLeadingIconColor = ObsidianCanvas
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = momentLabel,
                    onValueChange = { momentLabel = it },
                    label = { Text("Moment Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Cue Time: ${formatTimecode(timestampMs)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberCyan
                )
                Slider(
                    value = timestampMs.toFloat(),
                    onValueChange = { timestampMs = it.toLong().coerceIn(0L, maxDurationMs) },
                    valueRange = 0f..maxDurationMs.toFloat().coerceAtLeast(1000f),
                    colors = SliderDefaults.colors(thumbColor = CyberCyan, activeTrackColor = CyberCyan)
                )
                Text(
                    text = "SFX Punch Volume: ${(volume * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = TangerinePunch
                )
                Slider(
                    value = volume,
                    onValueChange = { volume = it },
                    valueRange = 0.2f..1.3f,
                    colors = SliderDefaults.colors(thumbColor = TangerinePunch, activeTrackColor = TangerinePunch)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        cue.copy(
                            sfxType = selectedType,
                            momentLabel = momentLabel.trim().ifBlank { selectedType.momentTag },
                            timestampMs = timestampMs,
                            volume = volume
                        )
                    )
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = TangerinePunch, contentColor = Color.White)
            ) {
                Text("Save Cue")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = {
                    onDelete()
                    onDismiss()
                }) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = AlertRose, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Remove", color = AlertRose)
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = InkSecondary)
                }
            }
        }
    )
}

@Composable
fun ExportStudioDialog(
    exportStatus: ExportStatus,
    onExportMp4: () -> Unit,
    onExportSrt: () -> Unit,
    onExportWav: () -> Unit,
    onShareArtifact: (ExportedArtifact) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioCard,
        title = {
            Text(
                text = "Export Short Cut",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (exportStatus) {
                    is ExportStatus.Exporting -> {
                        Text(
                            text = exportStatus.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CyberCyan
                        )
                        LinearProgressIndicator(
                            progress = { exportStatus.progress.coerceIn(0f, 1f) },
                            color = AcidLime,
                            trackColor = ObsidianCanvas,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is ExportStatus.Ready -> {
                        Surface(
                            color = ObsidianCanvas,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, AcidLime.copy(alpha = 0.7f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = AcidLime)
                                    Text(
                                        text = exportStatus.artifact.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White
                                    )
                                }
                                Button(
                                    onClick = { onShareArtifact(exportStatus.artifact) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AcidLime,
                                        contentColor = ObsidianCanvas
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Share Exported File")
                                }
                            }
                        }
                    }

                    is ExportStatus.Error -> {
                        Text(
                            text = exportStatus.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = AlertRose
                        )
                    }

                    ExportStatus.Idle -> {
                        Text(
                            text = "Render a vertical 9:16 MP4 with burned-in captions & mixed comedy SFX, or export standalone caption and audio stems.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary
                        )
                    }
                }

                if (exportStatus !is ExportStatus.Exporting) {
                    Spacer(Modifier.height(2.dp))
                    Button(
                        onClick = onExportMp4,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TangerinePunch,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Movie, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Render Short Video (.mp4)")
                    }
                    OutlinedButton(
                        onClick = onExportSrt,
                        border = BorderStroke(1.dp, AcidLime.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Subtitles, contentDescription = null, tint = AcidLime, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Export Captions (.srt)", color = Color.White)
                    }
                    OutlinedButton(
                        onClick = onExportWav,
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.AudioFile, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Export Comedy SFX Mix (.wav)", color = Color.White)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = InkSecondary)
            }
        }
    )
}
