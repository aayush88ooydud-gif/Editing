package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.SfxType
import com.example.model.ShortVideoProject
import com.example.model.formatTimecode
import com.example.ui.components.color
import com.example.ui.components.containerColor
import com.example.ui.components.icon
import com.example.ui.components.onColor
import com.example.ui.theme.AcidLime
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioOutline
import kotlinx.coroutines.delay

@Composable
fun SoundboardScreen(
    activeProject: ShortVideoProject?,
    playheadMs: Long,
    lastAuditioned: SfxType?,
    onAuditionSfx: (SfxType) -> Unit,
    onStampToTimeline: (SfxType) -> Unit,
    modifier: Modifier = Modifier
) {
    var showTrendingOnly by remember { mutableStateOf(true) }
    val displayedSfx = remember(showTrendingOnly) {
        if (showTrendingOnly) SfxType.entries.filter { it.isTrending } else SfxType.entries
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.soundboard_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = stringResource(R.string.soundboard_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = showTrendingOnly,
                onClick = { showTrendingOnly = true },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = { Text("Trending (${SfxType.entries.count { it.isTrending }})") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = com.example.ui.theme.TangerinePunch,
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = Color.White,
                    containerColor = StudioCard,
                    labelColor = InkSecondary
                ),
                modifier = Modifier.testTag("filter_trending_sfx")
            )
            FilterChip(
                selected = !showTrendingOnly,
                onClick = { showTrendingOnly = false },
                label = { Text("All SFX (${SfxType.entries.size})") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AcidLime,
                    selectedLabelColor = ObsidianCanvas,
                    containerColor = StudioCard,
                    labelColor = InkSecondary
                ),
                modifier = Modifier.testTag("filter_all_sfx")
            )
        }

        if (activeProject != null) {
            Surface(
                color = StudioCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, AcidLime.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ACTIVE TIMELINE: ${activeProject.title}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AcidLime,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Tap '+ Stamp' on any pad to drop at ${formatTimecode(playheadMs)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .weight(1f)
                .testTag("soundboard_grid")
        ) {
            items(displayedSfx, key = { it.id }) { sfx ->
                SoundPadCard(
                    sfx = sfx,
                    isRecentlyPlayed = lastAuditioned == sfx,
                    canStamp = activeProject != null,
                    onAudition = { onAuditionSfx(sfx) },
                    onStamp = { onStampToTimeline(sfx) }
                )
            }
        }
    }
}

@Composable
private fun SoundPadCard(
    sfx: SfxType,
    isRecentlyPlayed: Boolean,
    canStamp: Boolean,
    onAudition: () -> Unit,
    onStamp: () -> Unit
) {
    var pressedPulse by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressedPulse) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "pad_scale"
    )

    LaunchedEffect(pressedPulse) {
        if (pressedPulse) {
            delay(170L)
            pressedPulse = false
        }
    }

    val accentColor = sfx.accent.color()
    val containerColor = sfx.accent.containerColor()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(20.dp))
            .clickable {
                pressedPulse = true
                onAudition()
            }
            .testTag("sfx_pad_${sfx.id.lowercase()}"),
        shape = RoundedCornerShape(20.dp),
        color = StudioCard,
        border = BorderStroke(
            width = if (isRecentlyPlayed) 2.dp else 1.dp,
            color = if (isRecentlyPlayed) accentColor else StudioOutline
        )
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(containerColor.copy(alpha = 0.55f), StudioCard)
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(accentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = sfx.icon(),
                        contentDescription = sfx.displayName,
                        tint = sfx.accent.onColor(),
                        modifier = Modifier.size(22.dp)
                    )
                }

                if (sfx.isTrending) {
                    Surface(
                        color = ObsidianCanvas.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = "TRENDING",
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Rounded.VolumeUp,
                        contentDescription = "Play ${sfx.displayName}",
                        tint = if (isRecentlyPlayed) accentColor else InkMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = sfx.displayName,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = sfx.momentTag,
                style = MaterialTheme.typography.bodySmall,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (canStamp) {
                Surface(
                    onClick = {
                        pressedPulse = true
                        onStamp()
                    },
                    color = ObsidianCanvas.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stamp_sfx_${sfx.id.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddCircleOutline,
                            contentDescription = "Stamp ${sfx.displayName} onto timeline",
                            tint = accentColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.size(5.dp))
                        Text(
                            text = "Stamp",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
