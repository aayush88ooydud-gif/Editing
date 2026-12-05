package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BubbleChart
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.DiscFull
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MoodBad
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.SentimentVeryDissatisfied
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.model.SfxAccent
import com.example.model.SfxType
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AcidLimeContainer
import com.example.ui.theme.AlertRose
import com.example.ui.theme.AlertRoseContainer
import com.example.ui.theme.ComedyViolet
import com.example.ui.theme.ComedyVioletContainer
import com.example.ui.theme.ComicYellow
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberCyanContainer
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.TangerineContainer
import com.example.ui.theme.TangerinePunch

fun SfxAccent.color(): Color = when (this) {
    SfxAccent.TANGERINE -> TangerinePunch
    SfxAccent.LIME -> AcidLime
    SfxAccent.CYAN -> CyberCyan
    SfxAccent.VIOLET -> ComedyViolet
    SfxAccent.YELLOW -> ComicYellow
    SfxAccent.ROSE -> AlertRose
}

fun SfxAccent.containerColor(): Color = when (this) {
    SfxAccent.TANGERINE -> TangerineContainer
    SfxAccent.LIME -> AcidLimeContainer
    SfxAccent.CYAN -> CyberCyanContainer
    SfxAccent.VIOLET -> ComedyVioletContainer
    SfxAccent.YELLOW -> Color(0xFF3B3208)
    SfxAccent.ROSE -> AlertRoseContainer
}

fun SfxAccent.onColor(): Color = when (this) {
    SfxAccent.LIME, SfxAccent.YELLOW, SfxAccent.CYAN -> ObsidianCanvas
    else -> Color.White
}

fun SfxType.icon(): ImageVector = when (this) {
    SfxType.VINE_BOOM -> Icons.Rounded.Bolt
    SfxType.BRUH_DROP -> Icons.Rounded.MoodBad
    SfxType.DESI_DHOL_HIT -> Icons.Rounded.Celebration
    SfxType.SIGMA_PHONK -> Icons.Rounded.LocalFireDepartment
    SfxType.RIZZ_CHORD -> Icons.Rounded.Favorite
    SfxType.WINDOWS_ERROR -> Icons.Rounded.ErrorOutline
    SfxType.CENSOR_BLEEP -> Icons.Rounded.Block
    SfxType.CHA_CHING -> Icons.Rounded.AttachMoney
    SfxType.OH_NO_GASP -> Icons.Rounded.PriorityHigh
    SfxType.RECORD_SCRATCH -> Icons.Rounded.DiscFull
    SfxType.RIMSHOT -> Icons.Rounded.MusicNote
    SfxType.BOING -> Icons.Rounded.AutoAwesome
    SfxType.SAD_TROMBONE -> Icons.Rounded.SentimentVeryDissatisfied
    SfxType.DRAMATIC_STING -> Icons.Rounded.GraphicEq
    SfxType.AIRHORN -> Icons.Rounded.Campaign
    SfxType.SLIDE_WHISTLE_UP -> Icons.Rounded.TrendingUp
    SfxType.SLIDE_WHISTLE_DOWN -> Icons.Rounded.TrendingDown
    SfxType.POP_BUBBLE -> Icons.Rounded.BubbleChart
    SfxType.CRICKETS -> Icons.Rounded.NightlightRound
    SfxType.WHOOSH -> Icons.Rounded.Air
}
