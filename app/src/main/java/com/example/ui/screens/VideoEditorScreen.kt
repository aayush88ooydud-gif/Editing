package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FormatColorText
import androidx.compose.material.icons.rounded.Forward5
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Replay5
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.media.ExportedArtifact
import com.example.model.CaptionAppearance
import com.example.model.CaptionLanguage
import com.example.model.CaptionSegment
import com.example.model.CaptionStyle
import com.example.model.ComedyVibe
import com.example.model.SfxCue
import com.example.model.SfxType
import com.example.model.ShortVideoProject
import com.example.model.formatTimecode
import com.example.ui.components.CaptionCustomizationPanel
import com.example.ui.components.MultiTrackTimeline
import com.example.ui.components.ShortVideoStagePreview
import com.example.ui.components.color
import com.example.ui.components.containerColor
import com.example.ui.components.icon
import com.example.ui.components.onColor
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AcidLimeContainer
import com.example.ui.theme.AlertRose
import com.example.ui.theme.AlertRoseContainer
import com.example.ui.theme.ComedyViolet
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberCyanContainer
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioElevated
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.TangerinePunch
import com.example.viewmodel.ActiveSfxPopup
import com.example.viewmodel.AiStatus
import com.example.viewmodel.ExportStatus

@Composable
fun VideoEditorScreen(
    project: ShortVideoProject?,
    playheadMs: Long,
    isPlaying: Boolean,
    isLooping: Boolean,
    activePopup: ActiveSfxPopup?,
    aiStatus: AiStatus,
    exportStatus: ExportStatus,
    onBack: () -> Unit,
    onImportVideo: () -> Unit,
    onTogglePlayback: () -> Unit,
    onJumpBy: (Long) -> Unit,
    onToggleLoop: () -> Unit,
    onSeek: (Long) -> Unit,
    onVideoPositionTick: (Long) -> Unit,
    onRunAiAnalyze: (ComedyVibe?, CaptionLanguage?) -> Unit,
    onDismissAiStatus: () -> Unit,
    onAddCaption: () -> Unit,
    onUpdateCaption: (CaptionSegment) -> Unit,
    onDeleteCaption: (String) -> Unit,
    onUpdateCaptionStyle: (CaptionStyle) -> Unit,
    onUpdateCaptionAppearance: (CaptionAppearance) -> Unit,
    onResetCaptionAppearance: () -> Unit,
    onUpdateCaptionLanguage: (CaptionLanguage) -> Unit,
    onStampSfx: (SfxType) -> Unit,
    onAuditionSfx: (SfxType, Float) -> Unit,
    onUpdateSfxCue: (SfxCue) -> Unit,
    onDeleteSfxCue: (String) -> Unit,
    onUpdateComedyVibe: (ComedyVibe) -> Unit,
    onUpdateTrim: (Long, Long) -> Unit,
    onUpdateVolumes: (Float, Float) -> Unit,
    onExportMp4: () -> Unit,
    onExportSrt: () -> Unit,
    onExportWav: () -> Unit,
    onShareArtifact: (ExportedArtifact) -> Unit,
    onDismissExport: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (project == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "No Short Loaded",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
                Text(
                    text = "Import a video or create an AI Comedy Short in the Studio tab to start editing captions & SFX.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
                Button(
                    onClick = onImportVideo,
                    colors = ButtonDefaults.buttonColors(containerColor = TangerinePunch, contentColor = Color.White)
                ) {
                    Text(stringResource(R.string.action_import_video))
                }
            }
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var editingCaption by remember { mutableStateOf<CaptionSegment?>(null) }
    var editingSfxCue by remember { mutableStateOf<SfxCue?>(null) }
    var showExportDialog by remember { mutableStateOf(false) }
    val isAiWorking = aiStatus is AiStatus.Working

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Top Editor Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("editor_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to Studio",
                    tint = Color.White
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = project.detectedMood,
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                onClick = { if (!isAiWorking) onRunAiAnalyze(project.comedyVibe, project.captionLanguage) },
                color = AcidLime,
                shape = RoundedCornerShape(50),
                modifier = Modifier.testTag("editor_ai_magic_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (isAiWorking) {
                        CircularProgressIndicator(
                            color = ObsidianCanvas,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(14.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "AI Auto-Caption and SFX",
                            tint = ObsidianCanvas,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = if (isAiWorking) "Scoring..." else "AI Magic",
                        style = MaterialTheme.typography.labelLarge,
                        color = ObsidianCanvas
                    )
                }
            }

            Surface(
                onClick = { showExportDialog = true },
                color = TangerinePunch,
                shape = RoundedCornerShape(50),
                modifier = Modifier.testTag("editor_export_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.IosShare,
                        contentDescription = "Export Short",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = stringResource(R.string.action_export),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
        }

        // Inline AI feedback strip
        if (aiStatus !is AiStatus.Idle) {
            val (bg, stroke, textColor, msg) = when (aiStatus) {
                is AiStatus.Working -> Quad(CyberCyanContainer, CyberCyan, Color.White, aiStatus.message)
                is AiStatus.Success -> Quad(AcidLimeContainer, AcidLime, AcidLime, aiStatus.message)
                is AiStatus.Error -> Quad(AlertRoseContainer, AlertRose, AlertRose, aiStatus.message)
                AiStatus.Idle -> Quad(StudioCard, StudioOutline, Color.White, "")
            }
            Surface(
                color = bg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, stroke),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onDismissAiStatus)
            ) {
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = textColor,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        // Adaptive Workspace (Side-by-side on wide screens, vertical on phones)
        BoxWithConstraints(modifier = Modifier.weight(1f)) {
            val isWide = maxWidth >= 780.dp
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.42f)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ShortVideoStagePreview(
                            project = project,
                            playheadMs = playheadMs,
                            isPlaying = isPlaying,
                            activePopup = activePopup,
                            onTogglePlayback = onTogglePlayback,
                            onVideoPositionTick = onVideoPositionTick,
                            onDragCaptionPosition = { nextV, nextH ->
                                onUpdateCaptionAppearance(
                                    project.captionAppearance.copy(
                                        verticalPosition = nextV,
                                        horizontalOffset = nextH
                                    )
                                )
                            },
                            showFallbackCaptionWhenPaused = selectedTab == 1,
                            modifier = Modifier.weight(1f)
                        )
                        TransportControlsRow(
                            isPlaying = isPlaying,
                            isLooping = isLooping,
                            onTogglePlayback = onTogglePlayback,
                            onJumpBy = onJumpBy,
                            onToggleLoop = onToggleLoop,
                            onAddCaption = onAddCaption
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MultiTrackTimeline(
                            project = project,
                            playheadMs = playheadMs,
                            onSeek = onSeek,
                            onSelectCaption = { editingCaption = it },
                            onSelectSfxCue = { editingSfxCue = it }
                        )
                        EditorWorkbenchTabs(
                            project = project,
                            selectedTab = selectedTab,
                            isAiWorking = isAiWorking,
                            onSelectTab = { selectedTab = it },
                            onEditCaption = { editingCaption = it },
                            onUpdateCaptionStyle = onUpdateCaptionStyle,
                            onUpdateCaptionAppearance = onUpdateCaptionAppearance,
                            onResetCaptionAppearance = onResetCaptionAppearance,
                            onSelectLanguageAndRecaption = { lang ->
                                onUpdateCaptionLanguage(lang)
                                onRunAiAnalyze(project.comedyVibe, lang)
                            },
                            onAddCaption = onAddCaption,
                            onStampSfx = onStampSfx,
                            onEditSfxCue = { editingSfxCue = it },
                            onAuditionSfx = onAuditionSfx,
                            onSelectVibeAndRescore = { vibe ->
                                onUpdateComedyVibe(vibe)
                                onRunAiAnalyze(vibe, project.captionLanguage)
                            },
                            onUpdateTrim = onUpdateTrim,
                            onUpdateVolumes = onUpdateVolumes,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ShortVideoStagePreview(
                            project = project,
                            playheadMs = playheadMs,
                            isPlaying = isPlaying,
                            activePopup = activePopup,
                            onTogglePlayback = onTogglePlayback,
                            onVideoPositionTick = onVideoPositionTick,
                            onDragCaptionPosition = { nextV, nextH ->
                                onUpdateCaptionAppearance(
                                    project.captionAppearance.copy(
                                        verticalPosition = nextV,
                                        horizontalOffset = nextH
                                    )
                                )
                            },
                            showFallbackCaptionWhenPaused = selectedTab == 1,
                            modifier = Modifier.fillMaxHeight()
                        )
                    }
                    TransportControlsRow(
                        isPlaying = isPlaying,
                        isLooping = isLooping,
                        onTogglePlayback = onTogglePlayback,
                        onJumpBy = onJumpBy,
                        onToggleLoop = onToggleLoop,
                        onAddCaption = onAddCaption
                    )
                    MultiTrackTimeline(
                        project = project,
                        playheadMs = playheadMs,
                        onSeek = onSeek,
                        onSelectCaption = { editingCaption = it },
                        onSelectSfxCue = { editingSfxCue = it }
                    )
                    EditorWorkbenchTabs(
                        project = project,
                        selectedTab = selectedTab,
                        isAiWorking = isAiWorking,
                        onSelectTab = { selectedTab = it },
                        onEditCaption = { editingCaption = it },
                        onUpdateCaptionStyle = onUpdateCaptionStyle,
                        onUpdateCaptionAppearance = onUpdateCaptionAppearance,
                        onResetCaptionAppearance = onResetCaptionAppearance,
                        onSelectLanguageAndRecaption = { lang ->
                            onUpdateCaptionLanguage(lang)
                            onRunAiAnalyze(project.comedyVibe, lang)
                        },
                        onAddCaption = onAddCaption,
                        onStampSfx = onStampSfx,
                        onEditSfxCue = { editingSfxCue = it },
                        onAuditionSfx = onAuditionSfx,
                        onSelectVibeAndRescore = { vibe ->
                            onUpdateComedyVibe(vibe)
                            onRunAiAnalyze(vibe, project.captionLanguage)
                        },
                        onUpdateTrim = onUpdateTrim,
                        onUpdateVolumes = onUpdateVolumes,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    editingCaption?.let { cap ->
        CaptionEditDialog(
            caption = cap,
            maxDurationMs = project.durationMs,
            onSave = onUpdateCaption,
            onDelete = { onDeleteCaption(cap.id) },
            onDismiss = { editingCaption = null }
        )
    }

    editingSfxCue?.let { cue ->
        SfxCueEditDialog(
            cue = cue,
            maxDurationMs = project.durationMs,
            onAudition = onAuditionSfx,
            onSave = onUpdateSfxCue,
            onDelete = { onDeleteSfxCue(cue.id) },
            onDismiss = { editingSfxCue = null }
        )
    }

    if (showExportDialog) {
        ExportStudioDialog(
            exportStatus = exportStatus,
            onExportMp4 = onExportMp4,
            onExportSrt = onExportSrt,
            onExportWav = onExportWav,
            onShareArtifact = onShareArtifact,
            onDismiss = {
                showExportDialog = false
                onDismissExport()
            }
        )
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun TransportControlsRow(
    isPlaying: Boolean,
    isLooping: Boolean,
    onTogglePlayback: () -> Unit,
    onJumpBy: (Long) -> Unit,
    onToggleLoop: () -> Unit,
    onAddCaption: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onToggleLoop,
            modifier = Modifier.testTag("loop_toggle_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Repeat,
                contentDescription = stringResource(R.string.cd_loop_toggle),
                tint = if (isLooping) AcidLime else InkMuted
            )
        }
        IconButton(onClick = { onJumpBy(-2000L) }) {
            Icon(
                imageVector = Icons.Rounded.Replay5,
                contentDescription = stringResource(R.string.cd_jump_back),
                tint = Color.White
            )
        }
        Surface(
            onClick = onTogglePlayback,
            color = TangerinePunch,
            shape = CircleShape,
            modifier = Modifier
                .size(48.dp)
                .testTag("play_pause_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.cd_play_pause),
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        IconButton(onClick = { onJumpBy(2000L) }) {
            Icon(
                imageVector = Icons.Rounded.Forward5,
                contentDescription = stringResource(R.string.cd_jump_forward),
                tint = Color.White
            )
        }
        Surface(
            onClick = onAddCaption,
            color = StudioElevated,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, AcidLime.copy(alpha = 0.55f)),
            modifier = Modifier.testTag("quick_add_caption_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.cd_add_caption),
                    tint = AcidLime,
                    modifier = Modifier.size(16.dp)
                )
                Text("Caption", style = MaterialTheme.typography.labelSmall, color = AcidLime)
            }
        }
    }
}

@Composable
private fun EditorWorkbenchTabs(
    project: ShortVideoProject,
    selectedTab: Int,
    isAiWorking: Boolean,
    onSelectTab: (Int) -> Unit,
    onEditCaption: (CaptionSegment) -> Unit,
    onUpdateCaptionStyle: (CaptionStyle) -> Unit,
    onUpdateCaptionAppearance: (CaptionAppearance) -> Unit,
    onResetCaptionAppearance: () -> Unit,
    onSelectLanguageAndRecaption: (CaptionLanguage) -> Unit,
    onAddCaption: () -> Unit,
    onStampSfx: (SfxType) -> Unit,
    onEditSfxCue: (SfxCue) -> Unit,
    onAuditionSfx: (SfxType, Float) -> Unit,
    onSelectVibeAndRescore: (ComedyVibe) -> Unit,
    onUpdateTrim: (Long, Long) -> Unit,
    onUpdateVolumes: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = ObsidianCanvas,
            contentColor = Color.White,
            indicator = { positions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                    color = when (selectedTab) {
                        0 -> AcidLime
                        1 -> TangerinePunch
                        2 -> CyberCyan
                        else -> ComedyViolet
                    }
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { onSelectTab(0) },
                text = { Text(stringResource(R.string.tab_captions), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                icon = { Icon(Icons.Rounded.Subtitles, contentDescription = null, modifier = Modifier.size(17.dp)) },
                modifier = Modifier.testTag("editor_tab_captions")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { onSelectTab(1) },
                text = { Text(stringResource(R.string.tab_style), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                icon = { Icon(Icons.Rounded.FormatColorText, contentDescription = null, modifier = Modifier.size(17.dp)) },
                modifier = Modifier.testTag("editor_tab_style")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { onSelectTab(2) },
                text = { Text(stringResource(R.string.tab_sound_fx), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                icon = { Icon(Icons.Rounded.GraphicEq, contentDescription = null, modifier = Modifier.size(17.dp)) },
                modifier = Modifier.testTag("editor_tab_sfx")
            )
            Tab(
                selected = selectedTab == 3,
                onClick = { onSelectTab(3) },
                text = { Text(stringResource(R.string.tab_mix), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                icon = { Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(17.dp)) },
                modifier = Modifier.testTag("editor_tab_mix")
            )
        }

        when (selectedTab) {
            0 -> CaptionsTabContent(
                project = project,
                isAiWorking = isAiWorking,
                onUpdateCaptionStyle = onUpdateCaptionStyle,
                onOpenStylePanel = { onSelectTab(1) },
                onSelectLanguageAndRecaption = onSelectLanguageAndRecaption,
                onEditCaption = onEditCaption,
                onAddCaption = onAddCaption
            )

            1 -> CaptionCustomizationPanel(
                captionStyle = project.captionStyle,
                appearance = project.captionAppearance,
                onUpdateStyle = onUpdateCaptionStyle,
                onUpdateAppearance = onUpdateCaptionAppearance,
                onResetAppearance = onResetCaptionAppearance
            )

            2 -> SoundDesignTabContent(
                project = project,
                isAiWorking = isAiWorking,
                onStampSfx = onStampSfx,
                onEditSfxCue = onEditSfxCue,
                onAuditionSfx = onAuditionSfx,
                onSelectVibeAndRescore = onSelectVibeAndRescore
            )

            else -> MixAndTrimTabContent(
                project = project,
                onUpdateTrim = onUpdateTrim,
                onUpdateVolumes = onUpdateVolumes
            )
        }
    }
}

@Composable
private fun CaptionsTabContent(
    project: ShortVideoProject,
    isAiWorking: Boolean,
    onUpdateCaptionStyle: (CaptionStyle) -> Unit,
    onOpenStylePanel: () -> Unit,
    onSelectLanguageAndRecaption: (CaptionLanguage) -> Unit,
    onEditCaption: (CaptionSegment) -> Unit,
    onAddCaption: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                onClick = onOpenStylePanel,
                color = StudioElevated,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, TangerinePunch.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_caption_style_panel_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FormatColorText,
                            contentDescription = null,
                            tint = TangerinePunch,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.action_open_style_panel),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = TangerinePunch,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "CAPTION LANGUAGE (TAP TO AI RE-CAPTION)",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CaptionLanguage.entries) { lang ->
                        val selected = lang == project.captionLanguage
                        FilterChip(
                            selected = selected,
                            enabled = !isAiWorking,
                            onClick = { onSelectLanguageAndRecaption(lang) },
                            label = { Text(lang.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberCyan,
                                selectedLabelColor = ObsidianCanvas,
                                containerColor = StudioCard,
                                labelColor = InkSecondary
                            ),
                            modifier = Modifier.testTag("editor_lang_${lang.id.lowercase()}")
                        )
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CaptionStyle.entries) { style ->
                    val selected = style == project.captionStyle
                    FilterChip(
                        selected = selected,
                        onClick = { onUpdateCaptionStyle(style) },
                        label = { Text(style.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AcidLime,
                            selectedLabelColor = ObsidianCanvas,
                            containerColor = StudioCard,
                            labelColor = InkSecondary
                        )
                    )
                }
            }
        }

        if (project.captions.isEmpty()) {
            item {
                Surface(
                    onClick = onAddCaption,
                    color = StudioCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, StudioOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No captions yet — tap AI Magic above or tap here to add your first timed caption.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(project.captions, key = { it.id }) { cap ->
                Surface(
                    onClick = { onEditCaption(cap) },
                    color = StudioCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, StudioOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = cap.text,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White
                            )
                            Text(
                                text = "${formatTimecode(cap.startMs)} → ${formatTimecode(cap.endMs)}" +
                                    if (cap.highlightWord.isNotBlank()) "  •  Pop: ${cap.highlightWord}" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = AcidLime
                            )
                        }
                        Text("Edit", style = MaterialTheme.typography.labelLarge, color = InkMuted)
                    }
                }
            }
        }
    }
}

@Composable
private fun SoundDesignTabContent(
    project: ShortVideoProject,
    isAiWorking: Boolean,
    onStampSfx: (SfxType) -> Unit,
    onEditSfxCue: (SfxCue) -> Unit,
    onAuditionSfx: (SfxType, Float) -> Unit,
    onSelectVibeAndRescore: (ComedyVibe) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "COMEDY VIBE (TAP TO AI RE-SCORE)",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ComedyVibe.entries) { vibe ->
                        val selected = vibe == project.comedyVibe
                        FilterChip(
                            selected = selected,
                            enabled = !isAiWorking,
                            onClick = { onSelectVibeAndRescore(vibe) },
                            label = { Text(vibe.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TangerinePunch,
                                selectedLabelColor = Color.White,
                                containerColor = StudioCard,
                                labelColor = InkSecondary
                            )
                        )
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "TRENDING & FUNNY SFX (TAP TO DROP AT PLAYHEAD)",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SfxType.entries) { sfx ->
                        val accent = sfx.accent
                        Surface(
                            onClick = { onStampSfx(sfx) },
                            color = accent.containerColor(),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, accent.color()),
                            modifier = Modifier.testTag("quick_drop_${sfx.id.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = sfx.icon(),
                                    contentDescription = sfx.displayName,
                                    tint = accent.color(),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (sfx.isTrending) "${sfx.displayName} • HOT" else sfx.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        items(project.sfxCues, key = { it.id }) { cue ->
            val accent = cue.sfxType.accent
            Surface(
                onClick = { onEditSfxCue(cue) },
                color = StudioCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, accent.color().copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(accent.color()),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = cue.sfxType.icon(),
                            contentDescription = null,
                            tint = accent.onColor(),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${cue.sfxType.displayName} • ${cue.momentLabel}",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${formatTimecode(cue.timestampMs)}" +
                                if (cue.funnyReason.isNotBlank()) " — ${cue.funnyReason}" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { onAuditionSfx(cue.sfxType, cue.volume) }) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = "Preview ${cue.sfxType.displayName}",
                            tint = accent.color()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MixAndTrimTabContent(
    project: ShortVideoProject,
    onUpdateTrim: (Long, Long) -> Unit,
    onUpdateVolumes: (Float, Float) -> Unit
) {
    val maxDur = project.durationMs.toFloat().coerceAtLeast(1000f)
    LazyColumn(
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                color = StudioCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, StudioOutline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Short Clip Trim (${formatTimecode(project.trimStartMs)} → ${formatTimecode(project.trimEndMs)})",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White
                    )
                    RangeSlider(
                        value = project.trimStartMs.toFloat().coerceIn(0f, maxDur)..project.trimEndMs.toFloat().coerceIn(0f, maxDur),
                        onValueChange = { range ->
                            onUpdateTrim(range.start.toLong(), range.endInclusive.toLong())
                        },
                        valueRange = 0f..maxDur,
                        colors = SliderDefaults.colors(
                            thumbColor = TangerinePunch,
                            activeTrackColor = TangerinePunch
                        )
                    )
                }
            }
        }

        item {
            Surface(
                color = StudioCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, StudioOutline)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Original Video Audio: ${(project.originalVolume * 100).toInt()}%",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White
                    )
                    Slider(
                        value = project.originalVolume,
                        onValueChange = { onUpdateVolumes(it, project.sfxMasterVolume) },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(thumbColor = AcidLime, activeTrackColor = AcidLime)
                    )

                    Text(
                        text = "Comedy SFX Master Punch: ${(project.sfxMasterVolume * 100).toInt()}%",
                        style = MaterialTheme.typography.titleSmall,
                        color = CyberCyan
                    )
                    Slider(
                        value = project.sfxMasterVolume,
                        onValueChange = { onUpdateVolumes(project.originalVolume, it) },
                        valueRange = 0f..1.4f,
                        colors = SliderDefaults.colors(thumbColor = CyberCyan, activeTrackColor = CyberCyan)
                    )
                }
            }
        }
    }
}
