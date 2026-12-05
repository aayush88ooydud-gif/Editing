package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CaptionLanguage
import com.example.model.ComedyVibe
import com.example.model.ShortVideoProject
import com.example.model.formatTimecode
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AcidLimeContainer
import com.example.ui.theme.AlertRose
import com.example.ui.theme.AlertRoseContainer
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberCyanContainer
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioElevated
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.TangerinePunch
import com.example.viewmodel.AiStatus

private val QUICK_COMEDY_IDEAS = listOf(
    "Bhai full confidence me bike start kar raha hai aur band ho gayi",
    "Mummy calling full name after seeing messy room",
    "Trying to act cool right after tripping on stairs",
    "Salary aate hi EMI aur bills ka dramatic entry"
)

@Composable
fun StudioHomeScreen(
    projects: List<ShortVideoProject>,
    preferredLanguage: CaptionLanguage,
    aiStatus: AiStatus,
    onSelectPreferredLanguage: (CaptionLanguage) -> Unit,
    onImportVideo: () -> Unit,
    onRecordClip: () -> Unit,
    onCreateAiComedyShort: (String, ComedyVibe, CaptionLanguage) -> Unit,
    onOpenProject: (ShortVideoProject) -> Unit,
    onDeleteProject: (String) -> Unit,
    onDismissAiStatus: () -> Unit,
    modifier: Modifier = Modifier
) {
    var ideaText by rememberSaveable { mutableStateOf("") }
    var selectedVibe by rememberSaveable { mutableStateOf(ComedyVibe.DESI_REELS) }
    val isAiWorking = aiStatus is AiStatus.Working

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Atmospheric Hero Banner Card
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = StudioCard,
                    border = BorderStroke(1.dp, StudioOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(R.drawable.img_studio_hero_1796452470237),
                            contentDescription = stringResource(R.string.cd_hero_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                                .background(
                                    Brush.verticalGradient(
                                        0f to ObsidianCanvas.copy(alpha = 0.25f),
                                        0.45f to ObsidianCanvas.copy(alpha = 0.72f),
                                        1f to ObsidianCanvas.copy(alpha = 0.96f)
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = AcidLimeContainer.copy(alpha = 0.92f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, AcidLime.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = stringResource(R.string.hero_tagline),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AcidLime,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }

                            Text(
                                text = stringResource(R.string.hero_title),
                                style = MaterialTheme.typography.displaySmall,
                                color = Color.White
                            )
                            Text(
                                text = stringResource(R.string.hero_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = onImportVideo,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = TangerinePunch,
                                        contentColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(vertical = 14.dp, horizontal = 14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("import_video_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VideoLibrary,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.action_import_video),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }

                                OutlinedButton(
                                    onClick = onRecordClip,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.2.dp, AcidLime.copy(alpha = 0.75f)),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = ObsidianCanvas.copy(alpha = 0.7f),
                                        contentColor = AcidLime
                                    ),
                                    contentPadding = PaddingValues(vertical = 14.dp, horizontal = 14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("record_clip_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Videocam,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.action_record_short),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // AI Status Error / Progress Banner
            if (aiStatus is AiStatus.Working || aiStatus is AiStatus.Error) {
                item {
                    val isErr = aiStatus is AiStatus.Error
                    Surface(
                        color = if (isErr) AlertRoseContainer else CyberCyanContainer,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, if (isErr) AlertRose else CyberCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (aiStatus is AiStatus.Working) {
                                CircularProgressIndicator(
                                    color = CyberCyan,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = aiStatus.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White,
                                    modifier = Modifier.weight(1f)
                                )
                            } else if (aiStatus is AiStatus.Error) {
                                Text(
                                    text = aiStatus.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AlertRose,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "Dismiss",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(onClick = onDismissAiStatus)
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Instant AI Comedy Short Creator Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = StudioCard,
                    border = BorderStroke(1.dp, StudioOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(AcidLimeContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = AcidLime,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "AI Comedy Short Lab",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = "Describe a funny moment — Gemini scores timed captions & SFX",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }

                        OutlinedTextField(
                            value = ideaText,
                            onValueChange = { ideaText = it },
                            placeholder = {
                                Text(
                                    text = "e.g., Friend acting confident before spilling noodles...",
                                    color = InkMuted
                                )
                            },
                            singleLine = false,
                            maxLines = 2,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AcidLime,
                                unfocusedBorderColor = StudioOutline,
                                focusedContainerColor = ObsidianCanvas,
                                unfocusedContainerColor = ObsidianCanvas
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("comedy_idea_input")
                        )

                        // One-tap funny starter ideas
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(QUICK_COMEDY_IDEAS) { prompt ->
                                Surface(
                                    onClick = { ideaText = prompt },
                                    color = StudioElevated,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, StudioOutline)
                                ) {
                                    Text(
                                        text = prompt,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .widthIn(max = 220.dp)
                                            .padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }

                        // Caption Language selector (Hindi / Hinglish / English)
                        Text(
                            text = "CAPTION LANGUAGE (HINDI / ENGLISH)",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(CaptionLanguage.entries) { lang ->
                                val selected = lang == preferredLanguage
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectPreferredLanguage(lang) },
                                    label = { Text(lang.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CyberCyan,
                                        selectedLabelColor = ObsidianCanvas,
                                        containerColor = ObsidianCanvas,
                                        labelColor = InkSecondary
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = StudioOutline,
                                        selectedBorderColor = CyberCyan
                                    ),
                                    modifier = Modifier.testTag("lang_chip_${lang.id.lowercase()}")
                                )
                            }
                        }

                        // Comedy Vibe selector
                        Text(
                            text = "TRENDING SOUND VIBE",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ComedyVibe.entries) { vibe ->
                                val selected = vibe == selectedVibe
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedVibe = vibe },
                                    label = { Text(vibe.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = TangerinePunch,
                                        selectedLabelColor = Color.White,
                                        containerColor = ObsidianCanvas,
                                        labelColor = InkSecondary
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = StudioOutline,
                                        selectedBorderColor = TangerinePunch
                                    )
                                )
                            }
                        }

                        Button(
                            onClick = {
                                val prompt = ideaText.ifBlank { QUICK_COMEDY_IDEAS.first() }
                                onCreateAiComedyShort(prompt, selectedVibe, preferredLanguage)
                            },
                            enabled = !isAiWorking,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AcidLime,
                                contentColor = ObsidianCanvas
                            ),
                            contentPadding = PaddingValues(vertical = 13.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("create_ai_comedy_short_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.action_ai_script_short),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            // Recent Projects Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.recent_projects_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = "${projects.size} saved",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkMuted
                    )
                }
            }

            if (projects.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = StudioCard,
                        border = BorderStroke(1.dp, StudioOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.img_empty_stage_1796452470274),
                                contentDescription = stringResource(R.string.cd_empty_stage),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(170.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                            Text(
                                text = stringResource(R.string.empty_projects_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = stringResource(R.string.empty_projects_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary
                            )
                        }
                    }
                }
            } else {
                items(projects, key = { it.id }) { project ->
                    ProjectRowCard(
                        project = project,
                        onOpen = { onOpenProject(project) },
                        onDelete = { onDeleteProject(project.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun ProjectRowCard(
    project: ShortVideoProject,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(18.dp),
        color = StudioCard,
        border = BorderStroke(1.dp, StudioOutline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("project_card_${project.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(TangerinePunch.copy(alpha = 0.85f), Color(0xFF471B0E))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (project.videoUri != null) Icons.Rounded.PlayArrow else Icons.Rounded.MovieCreation,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatTimecode(project.trimEndMs - project.trimStartMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = TangerinePunch
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Subtitles,
                            contentDescription = null,
                            tint = AcidLime,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${project.captions.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AcidLime
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${project.sfxCues.size} SFX",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan
                        )
                    }
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_delete_item),
                    tint = InkMuted
                )
            }
        }
    }
}
