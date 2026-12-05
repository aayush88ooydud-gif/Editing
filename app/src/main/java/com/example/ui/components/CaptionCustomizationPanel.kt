package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatAlignLeft
import androidx.compose.material.icons.automirrored.rounded.FormatAlignRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FormatAlignCenter
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CaptionAlignment
import com.example.model.CaptionAppearance
import com.example.model.CaptionFont
import com.example.model.CaptionStyle
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AlertRose
import com.example.ui.theme.ComedyViolet
import com.example.ui.theme.ComicYellow
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberCyanContainer
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioElevated
import com.example.ui.theme.StudioOutline
import com.example.ui.theme.TangerinePunch
import kotlin.math.abs
import kotlin.math.roundToInt

private data class ColorSwatchOption(
    val id: String,
    val label: String,
    val argb: Long
)

private data class FramePositionPreset(
    val id: String,
    val label: String,
    val verticalPosition: Float
)

private val TextColorSwatches = listOf(
    ColorSwatchOption("white", "Pure White", 0xFFFFFFFFL),
    ColorSwatchOption("lime", "Acid Lime", 0xFFC6FF00L),
    ColorSwatchOption("yellow", "Comic Yellow", 0xFFFFD600L),
    ColorSwatchOption("tangerine", "Tangerine", 0xFFFF5722L),
    ColorSwatchOption("cyan", "Cyber Cyan", 0xFF00E5FFL),
    ColorSwatchOption("rose", "Hot Pink", 0xFFFF4D6DL),
    ColorSwatchOption("violet", "Electric Violet", 0xFFB388FFL),
    ColorSwatchOption("obsidian", "Studio Black", 0xFF0E0F14L)
)

private val AccentColorSwatches = listOf(
    ColorSwatchOption("lime", "Acid Lime", 0xFFC6FF00L),
    ColorSwatchOption("tangerine", "Tangerine", 0xFFFF5722L),
    ColorSwatchOption("yellow", "Comic Yellow", 0xFFFFD600L),
    ColorSwatchOption("cyan", "Cyber Cyan", 0xFF00E5FFL),
    ColorSwatchOption("rose", "Hot Pink", 0xFFFF4D6DL),
    ColorSwatchOption("violet", "Electric Violet", 0xFFB388FFL),
    ColorSwatchOption("white", "Pure White", 0xFFFFFFFFL)
)

private val PositionPresets = listOf(
    FramePositionPreset("top", "Top", 0.18f),
    FramePositionPreset("upper", "Upper", 0.34f),
    FramePositionPreset("center", "Center", 0.52f),
    FramePositionPreset("lower_third", "Lower 3rd", 0.78f),
    FramePositionPreset("bottom", "Bottom", 0.88f)
)

@Composable
fun CaptionCustomizationPanel(
    captionStyle: CaptionStyle,
    appearance: CaptionAppearance,
    onUpdateStyle: (CaptionStyle) -> Unit,
    onUpdateAppearance: (CaptionAppearance) -> Unit,
    onResetAppearance: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        contentPadding = PaddingValues(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("caption_customization_panel")
    ) {
        // Header + Drag-on-preview hint + Reset button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.caption_style_panel_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenWith,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = stringResource(R.string.caption_style_drag_hint),
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan
                        )
                    }
                }
                TextButton(
                    onClick = onResetAppearance,
                    modifier = Modifier.testTag("reset_caption_style_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        tint = InkSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.action_reset_style),
                        style = MaterialTheme.typography.labelLarge,
                        color = InkSecondary
                    )
                }
            }
        }

        // Card 1: Style Template + Font Picker
        item {
            StudioPanelCard {
                Text(
                    text = "CAPTION PRESET",
                    style = MaterialTheme.typography.labelSmall,
                    color = AcidLime
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CaptionStyle.entries) { style ->
                        val selected = style == captionStyle
                        FilterChip(
                            selected = selected,
                            onClick = { onUpdateStyle(style) },
                            label = { Text(style.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AcidLime,
                                selectedLabelColor = ObsidianCanvas,
                                containerColor = StudioElevated,
                                labelColor = InkSecondary
                            ),
                            modifier = Modifier.testTag("style_preset_${style.id.lowercase()}")
                        )
                    }
                }

                Text(
                    text = "FONT FAMILY",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan,
                    modifier = Modifier.padding(top = 4.dp)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CaptionFont.entries) { font ->
                        val selected = font == appearance.font
                        Surface(
                            onClick = { onUpdateAppearance(appearance.copy(font = font)) },
                            color = if (selected) TangerinePunch else StudioElevated,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (selected) Color.White.copy(alpha = 0.8f) else StudioOutline
                            ),
                            modifier = Modifier.testTag("font_chip_${font.id.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Aa",
                                    fontFamily = font.resolveFontFamily(captionStyle, isHindi = false),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else AcidLime
                                )
                                Text(
                                    text = font.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) Color.White else InkSecondary
                                )
                            }
                        }
                    }
                }
                Text(
                    text = "Hindi Devanagari captions automatically pair with crisp Noto Sans Devanagari.",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
            }
        }

        // Card 2: Text Size + Text & Highlight Color Swatches
        item {
            StudioPanelCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TEXT SIZE",
                        style = MaterialTheme.typography.labelSmall,
                        color = TangerinePunch
                    )
                    Surface(
                        color = StudioElevated,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, StudioOutline)
                    ) {
                        Text(
                            text = "${appearance.fontSizeSp.roundToInt()} sp",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = {
                            val next = (appearance.fontSizeSp - 1f).coerceIn(13f, 34f)
                            onUpdateAppearance(appearance.copy(fontSizeSp = next))
                        },
                        modifier = Modifier.testTag("caption_size_decrease_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = stringResource(R.string.cd_decrease_caption_size),
                            tint = InkSecondary
                        )
                    }
                    Slider(
                        value = appearance.fontSizeSp.coerceIn(13f, 34f),
                        onValueChange = { next ->
                            onUpdateAppearance(appearance.copy(fontSizeSp = next))
                        },
                        valueRange = 13f..34f,
                        colors = SliderDefaults.colors(
                            thumbColor = TangerinePunch,
                            activeTrackColor = TangerinePunch,
                            inactiveTrackColor = StudioOutline
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("caption_size_slider")
                    )
                    IconButton(
                        onClick = {
                            val next = (appearance.fontSizeSp + 1f).coerceIn(13f, 34f)
                            onUpdateAppearance(appearance.copy(fontSizeSp = next))
                        },
                        modifier = Modifier.testTag("caption_size_increase_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.cd_increase_caption_size),
                            tint = AcidLime
                        )
                    }
                }

                Text(
                    text = "TEXT COLOR",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSecondary
                )
                ColorSwatchRow(
                    swatches = TextColorSwatches,
                    selectedArgb = appearance.textColorArgb,
                    testTagPrefix = "text_color",
                    onSelect = { argb ->
                        onUpdateAppearance(appearance.copy(textColorArgb = argb))
                    }
                )

                Text(
                    text = "HIGHLIGHT / PILL ACCENT COLOR",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
                ColorSwatchRow(
                    swatches = AccentColorSwatches,
                    selectedArgb = appearance.accentColorArgb,
                    testTagPrefix = "accent_color",
                    onSelect = { argb ->
                        onUpdateAppearance(appearance.copy(accentColorArgb = argb))
                    }
                )
            }
        }

        // Card 3: Frame Position Presets, Alignment, and Vertical/Horizontal Fine Sliders
        item {
            StudioPanelCard {
                Text(
                    text = "FRAME POSITION PRESETS",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PositionPresets) { preset ->
                        val selected = abs(appearance.verticalPosition - preset.verticalPosition) < 0.04f &&
                            abs(appearance.horizontalOffset) < 0.04f
                        FilterChip(
                            selected = selected,
                            onClick = {
                                onUpdateAppearance(
                                    appearance.copy(
                                        verticalPosition = preset.verticalPosition,
                                        horizontalOffset = 0f
                                    )
                                )
                            },
                            label = { Text(preset.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberCyan,
                                selectedLabelColor = ObsidianCanvas,
                                containerColor = StudioElevated,
                                labelColor = InkSecondary
                            ),
                            modifier = Modifier.testTag("position_preset_${preset.id}")
                        )
                    }
                }

                Text(
                    text = "TEXT ALIGNMENT",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CaptionAlignment.entries.forEach { align ->
                        val selected = appearance.alignment == align
                        val icon = when (align) {
                            CaptionAlignment.START -> Icons.AutoMirrored.Rounded.FormatAlignLeft
                            CaptionAlignment.CENTER -> Icons.Rounded.FormatAlignCenter
                            CaptionAlignment.END -> Icons.AutoMirrored.Rounded.FormatAlignRight
                        }
                        Surface(
                            onClick = { onUpdateAppearance(appearance.copy(alignment = align)) },
                            color = if (selected) CyberCyanContainer else StudioElevated,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (selected) CyberCyan else StudioOutline
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("caption_align_${align.id.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = align.label,
                                    tint = if (selected) CyberCyan else InkSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = align.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else InkSecondary
                                )
                            }
                        }
                    }
                }

                // Vertical position slider
                val verticalPercent = (appearance.verticalPosition.coerceIn(0.14f, 0.90f) * 100f).roundToInt()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Vertical Height (Top → Bottom)",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                    Text(
                        text = "$verticalPercent%",
                        style = MaterialTheme.typography.labelMedium,
                        color = AcidLime
                    )
                }
                Slider(
                    value = appearance.verticalPosition.coerceIn(0.14f, 0.90f),
                    onValueChange = { nextV ->
                        onUpdateAppearance(appearance.copy(verticalPosition = nextV))
                    },
                    valueRange = 0.14f..0.90f,
                    colors = SliderDefaults.colors(
                        thumbColor = AcidLime,
                        activeTrackColor = AcidLime,
                        inactiveTrackColor = StudioOutline
                    ),
                    modifier = Modifier.testTag("caption_vertical_slider")
                )

                // Horizontal offset slider
                val horizPercent = (appearance.horizontalOffset.coerceIn(-0.30f, 0.30f) * 100f).roundToInt()
                val horizLabel = when {
                    horizPercent == 0 -> "Centered"
                    horizPercent < 0 -> "${horizPercent}% Left"
                    else -> "+${horizPercent}% Right"
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Horizontal Shift",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = horizLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = ComedyViolet
                        )
                        if (horizPercent != 0) {
                            IconButton(
                                onClick = {
                                    onUpdateAppearance(appearance.copy(horizontalOffset = 0f))
                                },
                                modifier = Modifier
                                    .size(32.dp)
                                    .testTag("caption_center_horizontal_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CenterFocusStrong,
                                    contentDescription = stringResource(R.string.cd_center_caption_horizontal),
                                    tint = CyberCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
                Slider(
                    value = appearance.horizontalOffset.coerceIn(-0.30f, 0.30f),
                    onValueChange = { nextH ->
                        onUpdateAppearance(appearance.copy(horizontalOffset = nextH))
                    },
                    valueRange = -0.30f..0.30f,
                    colors = SliderDefaults.colors(
                        thumbColor = ComedyViolet,
                        activeTrackColor = ComedyViolet,
                        inactiveTrackColor = StudioOutline
                    ),
                    modifier = Modifier.testTag("caption_horizontal_slider")
                )
            }
        }
    }
}

@Composable
private fun StudioPanelCard(
    content: @Composable () -> Unit
) {
    Surface(
        color = StudioCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, StudioOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun ColorSwatchRow(
    swatches: List<ColorSwatchOption>,
    selectedArgb: Long,
    testTagPrefix: String,
    onSelect: (Long) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(swatches, key = { it.id }) { option ->
            val swatchColor = Color(option.argb.toInt())
            val selected = option.argb == selectedArgb
            val checkTint = if (swatchColor.luminance() > 0.52f) ObsidianCanvas else Color.White

            // 48dp touch target around 34dp visual swatch disc
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .semantics { contentDescription = option.label }
                    .clickable(role = Role.RadioButton) { onSelect(option.argb) }
                    .testTag("${testTagPrefix}_${option.id}"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(if (selected) 38.dp else 34.dp)
                        .clip(CircleShape)
                        .background(swatchColor)
                        .border(
                            width = if (selected) 2.5.dp else 1.5.dp,
                            color = if (selected) AcidLime else StudioOutline,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = checkTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
