package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.media.ExportedArtifact
import com.example.ui.screens.SoundboardScreen
import com.example.ui.screens.StudioHomeScreen
import com.example.ui.screens.VideoEditorScreen
import com.example.ui.theme.AcidLime
import com.example.ui.theme.InkMuted
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.PunchCutTheme
import com.example.ui.theme.StudioSlate
import com.example.ui.theme.TangerineContainer
import com.example.ui.theme.TangerinePunch
import com.example.viewmodel.PunchCutViewModel
import com.example.viewmodel.StudioDestination

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        setContent {
            PunchCutTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PunchCutApp()
                }
            }
        }
    }
}

@Composable
fun PunchCutApp(
    viewModel: PunchCutViewModel = viewModel()
) {
    val context = LocalContext.current
    val destination by viewModel.destination.collectAsStateWithLifecycle()
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val activeProject by viewModel.activeProject.collectAsStateWithLifecycle()
    val playheadMs by viewModel.playheadMs.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val isLooping by viewModel.isLooping.collectAsStateWithLifecycle()
    val activePopup by viewModel.activePopup.collectAsStateWithLifecycle()
    val aiStatus by viewModel.aiStatus.collectAsStateWithLifecycle()
    val exportStatus by viewModel.exportStatus.collectAsStateWithLifecycle()
    val lastAuditioned by viewModel.lastAuditionedSfx.collectAsStateWithLifecycle()
    val preferredLanguage by viewModel.preferredLanguage.collectAsStateWithLifecycle()

    var pendingRecordingUri by remember { mutableStateOf<Uri?>(null) }

    // Zero-permission Android Photo Picker for importing videos (Play Policy compliant)
    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.importVideoUri(uri, autoRunAi = true)
        }
    }

    // Standard system camera video capture via FileProvider URI
    val recordVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo()
    ) { saved ->
        val uri = pendingRecordingUri
        if (saved && uri != null) {
            viewModel.importVideoUri(uri, autoRunAi = true)
        }
        pendingRecordingUri = null
    }

    val launchVideoPicker = {
        videoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
        )
    }

    val launchVideoRecorder = {
        val uri = viewModel.createRecordingUri()
        pendingRecordingUri = uri
        recordVideoLauncher.launch(uri)
    }

    val shareArtifact: (ExportedArtifact) -> Unit = { artifact ->
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = artifact.mimeType
            putExtra(Intent.EXTRA_STREAM, artifact.shareUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share PunchCut Export"))
    }

    // Return to Studio tab on system Back when viewing secondary destinations
    BackHandler(enabled = destination != StudioDestination.STUDIO) {
        viewModel.navigateTo(StudioDestination.STUDIO)
    }

    val navItems = listOf(
        Triple(StudioDestination.STUDIO, stringResource(R.string.nav_studio), Pair(Icons.Rounded.Home, Icons.Outlined.Home)),
        Triple(StudioDestination.EDITOR, stringResource(R.string.nav_editor), Pair(Icons.Rounded.MovieCreation, Icons.Outlined.MovieCreation)),
        Triple(StudioDestination.SOUNDBOARD, stringResource(R.string.nav_soundboard), Pair(Icons.Rounded.GraphicEq, Icons.Outlined.GraphicEq))
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp

        if (useRail) {
            Scaffold(
                containerColor = ObsidianCanvas,
                contentWindowInsets = WindowInsets.safeDrawing
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavigationRail(
                        containerColor = StudioSlate,
                        contentColor = Color.White
                    ) {
                        navItems.forEach { (dest, label, icons) ->
                            val selected = destination == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(dest) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = TangerinePunch,
                                    selectedTextColor = TangerinePunch,
                                    indicatorColor = TangerineContainer,
                                    unselectedIconColor = InkMuted,
                                    unselectedTextColor = InkMuted
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }

                    MainScreenContent(
                        destination = destination,
                        projects = projects,
                        preferredLanguage = preferredLanguage,
                        activeProject = activeProject,
                        playheadMs = playheadMs,
                        isPlaying = isPlaying,
                        isLooping = isLooping,
                        activePopup = activePopup,
                        aiStatus = aiStatus,
                        exportStatus = exportStatus,
                        lastAuditioned = lastAuditioned,
                        viewModel = viewModel,
                        onImportVideo = launchVideoPicker,
                        onRecordClip = launchVideoRecorder,
                        onShareArtifact = shareArtifact,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            Scaffold(
                containerColor = ObsidianCanvas,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar(
                        containerColor = StudioSlate,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        navItems.forEach { (dest, label, icons) ->
                            val selected = destination == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(dest) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = if (dest == StudioDestination.SOUNDBOARD) AcidLime else TangerinePunch,
                                    selectedTextColor = if (dest == StudioDestination.SOUNDBOARD) AcidLime else TangerinePunch,
                                    indicatorColor = TangerineContainer,
                                    unselectedIconColor = InkMuted,
                                    unselectedTextColor = InkMuted
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                MainScreenContent(
                    destination = destination,
                    projects = projects,
                    preferredLanguage = preferredLanguage,
                    activeProject = activeProject,
                    playheadMs = playheadMs,
                    isPlaying = isPlaying,
                    isLooping = isLooping,
                    activePopup = activePopup,
                    aiStatus = aiStatus,
                    exportStatus = exportStatus,
                    lastAuditioned = lastAuditioned,
                    viewModel = viewModel,
                    onImportVideo = launchVideoPicker,
                    onRecordClip = launchVideoRecorder,
                    onShareArtifact = shareArtifact,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun MainScreenContent(
    destination: StudioDestination,
    projects: List<com.example.model.ShortVideoProject>,
    preferredLanguage: com.example.model.CaptionLanguage,
    activeProject: com.example.model.ShortVideoProject?,
    playheadMs: Long,
    isPlaying: Boolean,
    isLooping: Boolean,
    activePopup: com.example.viewmodel.ActiveSfxPopup?,
    aiStatus: com.example.viewmodel.AiStatus,
    exportStatus: com.example.viewmodel.ExportStatus,
    lastAuditioned: com.example.model.SfxType?,
    viewModel: PunchCutViewModel,
    onImportVideo: () -> Unit,
    onRecordClip: () -> Unit,
    onShareArtifact: (ExportedArtifact) -> Unit,
    modifier: Modifier = Modifier
) {
    when (destination) {
        StudioDestination.STUDIO -> StudioHomeScreen(
            projects = projects,
            preferredLanguage = preferredLanguage,
            aiStatus = aiStatus,
            onSelectPreferredLanguage = viewModel::setPreferredLanguage,
            onImportVideo = onImportVideo,
            onRecordClip = onRecordClip,
            onCreateAiComedyShort = viewModel::createAiComedyShort,
            onOpenProject = viewModel::openProject,
            onDeleteProject = viewModel::deleteProject,
            onDismissAiStatus = viewModel::dismissAiStatus,
            modifier = modifier
        )

        StudioDestination.EDITOR -> VideoEditorScreen(
            project = activeProject,
            playheadMs = playheadMs,
            isPlaying = isPlaying,
            isLooping = isLooping,
            activePopup = activePopup,
            aiStatus = aiStatus,
            exportStatus = exportStatus,
            onBack = { viewModel.navigateTo(StudioDestination.STUDIO) },
            onImportVideo = onImportVideo,
            onTogglePlayback = viewModel::togglePlayback,
            onJumpBy = viewModel::jumpBy,
            onToggleLoop = viewModel::toggleLoop,
            onSeek = viewModel::seekTo,
            onVideoPositionTick = viewModel::onVideoPositionTick,
            onRunAiAnalyze = viewModel::runAiAutoCaptionAndSfx,
            onDismissAiStatus = viewModel::dismissAiStatus,
            onAddCaption = { viewModel.addCaptionAtPlayhead() },
            onUpdateCaption = viewModel::updateCaption,
            onDeleteCaption = viewModel::deleteCaption,
            onUpdateCaptionStyle = viewModel::updateCaptionStyle,
            onUpdateCaptionAppearance = viewModel::updateCaptionAppearance,
            onResetCaptionAppearance = viewModel::resetCaptionAppearance,
            onUpdateCaptionLanguage = viewModel::updateCaptionLanguage,
            onStampSfx = { viewModel.stampSfxAtPlayhead(it) },
            onAuditionSfx = viewModel::auditionSfx,
            onUpdateSfxCue = viewModel::updateSfxCue,
            onDeleteSfxCue = viewModel::deleteSfxCue,
            onUpdateComedyVibe = viewModel::updateComedyVibe,
            onUpdateTrim = viewModel::updateTrimRange,
            onUpdateVolumes = viewModel::updateVolumes,
            onExportMp4 = viewModel::exportShortMp4,
            onExportSrt = viewModel::exportSrtCaptions,
            onExportWav = viewModel::exportMixedSfxTrack,
            onShareArtifact = onShareArtifact,
            onDismissExport = viewModel::dismissExportStatus,
            modifier = modifier
        )

        StudioDestination.SOUNDBOARD -> SoundboardScreen(
            activeProject = activeProject,
            playheadMs = playheadMs,
            lastAuditioned = lastAuditioned,
            onAuditionSfx = { viewModel.auditionSfx(it) },
            onStampToTimeline = { viewModel.stampSfxAtPlayhead(it) },
            modifier = modifier
        )
    }
}
