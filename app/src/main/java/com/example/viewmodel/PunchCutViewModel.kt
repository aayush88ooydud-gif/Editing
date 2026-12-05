package com.example.viewmodel

import android.app.Application
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.ComedyVideoAiRepository
import com.example.audio.SfxSoundEngine
import com.example.data.local.ProjectRepository
import com.example.data.local.PunchCutDatabase
import com.example.media.ExportedArtifact
import com.example.media.ShortVideoExporter
import com.example.model.CaptionAppearance
import com.example.model.CaptionLanguage
import com.example.model.CaptionSegment
import com.example.model.CaptionStyle
import com.example.model.ComedyVibe
import com.example.model.SfxCue
import com.example.model.SfxType
import com.example.model.ShortVideoProject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private const val TAG = "PunchCutViewModel"

enum class StudioDestination(val route: String) {
    STUDIO("studio"),
    EDITOR("editor"),
    SOUNDBOARD("soundboard")
}

sealed interface AiStatus {
    data object Idle : AiStatus
    data class Working(val message: String) : AiStatus
    data class Success(val message: String) : AiStatus
    data class Error(val message: String) : AiStatus
}

sealed interface ExportStatus {
    data object Idle : ExportStatus
    data class Exporting(val progress: Float, val message: String) : ExportStatus
    data class Ready(val artifact: ExportedArtifact) : ExportStatus
    data class Error(val message: String) : ExportStatus
}

data class ActiveSfxPopup(
    val cue: SfxCue,
    val triggeredAtMs: Long = System.currentTimeMillis()
)

class PunchCutViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val repository = ProjectRepository(PunchCutDatabase.getInstance(appContext).projectDao())
    private val aiRepository = ComedyVideoAiRepository(appContext)
    private val soundEngine = SfxSoundEngine(appContext)
    private val exporter = ShortVideoExporter(appContext)

    val projects: StateFlow<List<ShortVideoProject>> = repository.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _destination = MutableStateFlow(StudioDestination.STUDIO)
    val destination: StateFlow<StudioDestination> = _destination.asStateFlow()

    private val _activeProject = MutableStateFlow<ShortVideoProject?>(null)
    val activeProject: StateFlow<ShortVideoProject?> = _activeProject.asStateFlow()

    private val _playheadMs = MutableStateFlow(0L)
    val playheadMs: StateFlow<Long> = _playheadMs.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _isLooping = MutableStateFlow(true)
    val isLooping: StateFlow<Boolean> = _isLooping.asStateFlow()

    private val _activePopup = MutableStateFlow<ActiveSfxPopup?>(null)
    val activePopup: StateFlow<ActiveSfxPopup?> = _activePopup.asStateFlow()

    private val _aiStatus = MutableStateFlow<AiStatus>(AiStatus.Idle)
    val aiStatus: StateFlow<AiStatus> = _aiStatus.asStateFlow()

    private val _exportStatus = MutableStateFlow<ExportStatus>(ExportStatus.Idle)
    val exportStatus: StateFlow<ExportStatus> = _exportStatus.asStateFlow()

    private val _lastAuditionedSfx = MutableStateFlow<SfxType?>(null)
    val lastAuditionedSfx: StateFlow<SfxType?> = _lastAuditionedSfx.asStateFlow()

    private val _preferredLanguage = MutableStateFlow(CaptionLanguage.HINGLISH)
    val preferredLanguage: StateFlow<CaptionLanguage> = _preferredLanguage.asStateFlow()

    fun setPreferredLanguage(language: CaptionLanguage) {
        _preferredLanguage.value = language
    }

    private var stagePlaybackJob: Job? = null
    private var lastTriggerPlayheadMs: Long = -1L
    private val firedCueIdsInCycle = mutableSetOf<String>()

    init {
        viewModelScope.launch {
            soundEngine.prepare()
        }
    }

    fun navigateTo(dest: StudioDestination) {
        if (dest != StudioDestination.EDITOR && _isPlaying.value) {
            pausePlayback()
        }
        _destination.value = dest
    }

    fun openProject(project: ShortVideoProject) {
        pausePlayback()
        _activeProject.value = project
        _playheadMs.value = project.trimStartMs
        _aiStatus.value = AiStatus.Idle
        _exportStatus.value = ExportStatus.Idle
        firedCueIdsInCycle.clear()
        _destination.value = StudioDestination.EDITOR
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            repository.deleteProject(projectId)
            if (_activeProject.value?.id == projectId) {
                pausePlayback()
                _activeProject.value = null
            }
        }
    }

    fun createRecordingUri(): Uri {
        val dir = File(appContext.cacheDir, "recordings").apply { mkdirs() }
        val file = File(dir, "clip_${System.currentTimeMillis()}.mp4")
        return FileProvider.getUriForFile(appContext, "${appContext.packageName}.fileprovider", file)
    }

    fun importVideoUri(uri: Uri, autoRunAi: Boolean = true) {
        viewModelScope.launch {
            try {
                try {
                    appContext.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: SecurityException) {
                    // Photo Picker URIs may grant temporary read access; continue gracefully.
                }

                val duration = withContext(Dispatchers.IO) {
                    extractVideoDurationMs(uri)
                }.coerceIn(2_000L, 60_000L)

                val project = ShortVideoProject(
                    title = "New Short Cut",
                    videoUri = uri.toString(),
                    durationMs = duration,
                    trimStartMs = 0L,
                    trimEndMs = duration,
                    captionStyle = CaptionStyle.KINETIC_POP,
                    captionLanguage = _preferredLanguage.value,
                    comedyVibe = ComedyVibe.DESI_REELS,
                    detectedMood = "Analyzing video..."
                )
                repository.saveProject(project)
                openProject(project)

                if (autoRunAi) {
                    runAiAutoCaptionAndSfx()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to import video URI", e)
                _aiStatus.value = AiStatus.Error(
                    e.localizedMessage ?: "Could not load the selected video."
                )
            }
        }
    }

    fun createAiComedyShort(
        ideaPrompt: String,
        vibe: ComedyVibe,
        language: CaptionLanguage
    ) {
        val cleanIdea = ideaPrompt.trim()
        if (cleanIdea.isEmpty()) return
        _preferredLanguage.value = language

        viewModelScope.launch {
            _aiStatus.value = AiStatus.Working("Gemini is writing ${language.label} captions & trending SFX...")
            try {
                val result = aiRepository.generateComedyShortFromIdea(cleanIdea, vibe, language)
                val project = ShortVideoProject(
                    title = result.suggestedTitle,
                    videoUri = null,
                    durationMs = result.suggestedDurationMs,
                    trimStartMs = 0L,
                    trimEndMs = result.suggestedDurationMs,
                    captionStyle = CaptionStyle.KINETIC_POP,
                    captionLanguage = language,
                    comedyVibe = vibe,
                    detectedMood = result.detectedMood,
                    captions = result.captions,
                    sfxCues = result.sfxCues
                )
                repository.saveProject(project)
                openProject(project)
                _aiStatus.value = AiStatus.Success(
                    "Created ${result.captions.size} ${language.label} captions & ${result.sfxCues.size} trending SFX hits!"
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI comedy short generation timed out", e)
                _aiStatus.value = AiStatus.Error("AI request timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI comedy short generation failed", e)
                _aiStatus.value = AiStatus.Error(
                    e.localizedMessage ?: "AI generation failed. Check network or App Check."
                )
            }
        }
    }

    fun runAiAutoCaptionAndSfx(
        vibeOverride: ComedyVibe? = null,
        languageOverride: CaptionLanguage? = null
    ) {
        val current = _activeProject.value ?: return
        val vibe = vibeOverride ?: current.comedyVibe
        val language = languageOverride ?: current.captionLanguage

        viewModelScope.launch {
            pausePlayback()
            _aiStatus.value = AiStatus.Working("Gemini is crafting ${language.label} captions & trending SFX...")
            try {
                val result = if (!current.videoUri.isNullOrBlank()) {
                    aiRepository.analyzeVideoForCaptionsAndSfx(
                        videoUri = Uri.parse(current.videoUri),
                        durationMs = current.durationMs,
                        comedyVibe = vibe,
                        captionLanguage = language
                    )
                } else {
                    aiRepository.redesignSfxForProject(current, vibe, language)
                }

                val updated = current.copy(
                    title = if (current.title == "New Short Cut") result.suggestedTitle else current.title,
                    comedyVibe = vibe,
                    captionLanguage = language,
                    detectedMood = result.detectedMood,
                    captions = if (result.captions.isNotEmpty()) result.captions else current.captions,
                    sfxCues = if (result.sfxCues.isNotEmpty()) result.sfxCues else current.sfxCues
                )
                updateAndPersistProject(updated)
                _aiStatus.value = AiStatus.Success(
                    "Added ${updated.captions.size} ${language.label} captions & ${updated.sfxCues.size} trending SFX hits!"
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI video analysis timed out", e)
                _aiStatus.value = AiStatus.Error("AI analysis timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI video analysis failed", e)
                _aiStatus.value = AiStatus.Error(
                    e.localizedMessage ?: "AI analysis failed. Please retry."
                )
            }
        }
    }

    fun dismissAiStatus() {
        _aiStatus.value = AiStatus.Idle
    }

    fun dismissExportStatus() {
        _exportStatus.value = ExportStatus.Idle
    }

    // --- Playback & Timeline Sync ---

    fun togglePlayback() {
        if (_isPlaying.value) {
            pausePlayback()
        } else {
            startPlayback()
        }
    }

    fun startPlayback() {
        val project = _activeProject.value ?: return
        if (_playheadMs.value >= project.trimEndMs - 50L || _playheadMs.value < project.trimStartMs) {
            _playheadMs.value = project.trimStartMs
        }
        firedCueIdsInCycle.clear()
        lastTriggerPlayheadMs = _playheadMs.value - 1L
        _isPlaying.value = true

        // For script/stage shorts (no real MediaPlayer video), run a crisp 60fps playhead clock
        if (project.videoUri.isNullOrBlank()) {
            startStageClock()
        }
    }

    fun pausePlayback() {
        _isPlaying.value = false
        stagePlaybackJob?.cancel()
        stagePlaybackJob = null
    }

    fun toggleLoop() {
        _isLooping.update { !it }
    }

    fun seekTo(ms: Long) {
        val project = _activeProject.value ?: return
        val clamped = ms.coerceIn(project.trimStartMs, project.trimEndMs)
        _playheadMs.value = clamped
        firedCueIdsInCycle.clear()
        lastTriggerPlayheadMs = clamped
    }

    fun jumpBy(deltaMs: Long) {
        seekTo(_playheadMs.value + deltaMs)
    }

    fun onVideoPositionTick(positionMs: Long) {
        val project = _activeProject.value ?: return
        if (!_isPlaying.value) return

        val clamped = positionMs.coerceIn(0L, project.durationMs)
        if (clamped >= project.trimEndMs) {
            if (_isLooping.value) {
                _playheadMs.value = project.trimStartMs
                firedCueIdsInCycle.clear()
                lastTriggerPlayheadMs = project.trimStartMs - 1L
            } else {
                _playheadMs.value = project.trimEndMs
                pausePlayback()
            }
            return
        }

        _playheadMs.value = clamped
        checkAndFireSfxCues(project, clamped)
    }

    private fun startStageClock() {
        stagePlaybackJob?.cancel()
        stagePlaybackJob = viewModelScope.launch {
            var lastWallMs = System.currentTimeMillis()
            while (isActive && _isPlaying.value) {
                delay(24L)
                val now = System.currentTimeMillis()
                val delta = (now - lastWallMs).coerceIn(0L, 120L)
                lastWallMs = now
                val project = _activeProject.value ?: break
                val next = _playheadMs.value + delta
                if (next >= project.trimEndMs) {
                    if (_isLooping.value) {
                        _playheadMs.value = project.trimStartMs
                        firedCueIdsInCycle.clear()
                        lastTriggerPlayheadMs = project.trimStartMs - 1L
                    } else {
                        _playheadMs.value = project.trimEndMs
                        _isPlaying.value = false
                        break
                    }
                } else {
                    _playheadMs.value = next
                    checkAndFireSfxCues(project, next)
                }
            }
        }
    }

    private fun checkAndFireSfxCues(project: ShortVideoProject, currentMs: Long) {
        if (currentMs < lastTriggerPlayheadMs - 200L) {
            firedCueIdsInCycle.clear()
        }
        val windowStart = (lastTriggerPlayheadMs).coerceAtLeast(project.trimStartMs - 1L)
        project.sfxCues.forEach { cue ->
            if (cue.id !in firedCueIdsInCycle &&
                cue.timestampMs in windowStart..currentMs
            ) {
                firedCueIdsInCycle.add(cue.id)
                val effectiveVol = (cue.volume * project.sfxMasterVolume).coerceIn(0f, 1f)
                soundEngine.play(cue.sfxType, effectiveVol)
                _activePopup.value = ActiveSfxPopup(cue)
            }
        }
        lastTriggerPlayheadMs = currentMs

        // Clear popup badge after 900ms
        val popup = _activePopup.value
        if (popup != null && System.currentTimeMillis() - popup.triggeredAtMs > 900L) {
            _activePopup.value = null
        }
    }

    // --- Soundboard & Editing Actions ---

    fun auditionSfx(type: SfxType, volume: Float = 1.0f) {
        soundEngine.play(type, volume)
        _lastAuditionedSfx.value = type
    }

    fun stampSfxAtPlayhead(type: SfxType, customLabel: String? = null) {
        val current = _activeProject.value ?: return
        val ts = _playheadMs.value.coerceIn(current.trimStartMs, (current.trimEndMs - 100L).coerceAtLeast(current.trimStartMs))
        val newCue = SfxCue(
            timestampMs = ts,
            sfxType = type,
            momentLabel = customLabel ?: type.momentTag,
            funnyReason = "Added manually on timeline",
            volume = 0.95f
        )
        soundEngine.play(type, (newCue.volume * current.sfxMasterVolume).coerceIn(0f, 1f))
        _activePopup.value = ActiveSfxPopup(newCue)
        updateAndPersistProject(
            current.copy(sfxCues = (current.sfxCues + newCue).sortedBy { it.timestampMs })
        )
    }

    fun updateSfxCue(updatedCue: SfxCue) {
        val current = _activeProject.value ?: return
        val list = current.sfxCues
            .map { if (it.id == updatedCue.id) updatedCue else it }
            .sortedBy { it.timestampMs }
        updateAndPersistProject(current.copy(sfxCues = list))
    }

    fun deleteSfxCue(cueId: String) {
        val current = _activeProject.value ?: return
        updateAndPersistProject(current.copy(sfxCues = current.sfxCues.filterNot { it.id == cueId }))
    }

    fun addCaptionAtPlayhead(text: String = "Wait for it...") {
        val current = _activeProject.value ?: return
        val start = _playheadMs.value.coerceIn(0L, (current.durationMs - 600L).coerceAtLeast(0L))
        val end = (start + 1800L).coerceAtMost(current.durationMs)
        val seg = CaptionSegment(
            startMs = start,
            endMs = end,
            text = text,
            highlightWord = text.split(" ").lastOrNull().orEmpty(),
            emotion = "funny"
        )
        updateAndPersistProject(
            current.copy(captions = (current.captions + seg).sortedBy { it.startMs })
        )
    }

    fun updateCaption(updatedCap: CaptionSegment) {
        val current = _activeProject.value ?: return
        val list = current.captions
            .map { if (it.id == updatedCap.id) updatedCap else it }
            .sortedBy { it.startMs }
        updateAndPersistProject(current.copy(captions = list))
    }

    fun deleteCaption(captionId: String) {
        val current = _activeProject.value ?: return
        updateAndPersistProject(current.copy(captions = current.captions.filterNot { it.id == captionId }))
    }

    fun updateCaptionStyle(style: CaptionStyle) {
        val current = _activeProject.value ?: return
        updateAndPersistProject(current.copy(captionStyle = style))
    }

    fun updateCaptionLanguage(language: CaptionLanguage) {
        _preferredLanguage.value = language
        val current = _activeProject.value ?: return
        updateAndPersistProject(current.copy(captionLanguage = language))
    }

    fun updateCaptionAppearance(appearance: CaptionAppearance) {
        val current = _activeProject.value ?: return
        updateAndPersistProject(current.copy(captionAppearance = appearance))
    }

    fun resetCaptionAppearance() {
        val current = _activeProject.value ?: return
        updateAndPersistProject(current.copy(captionAppearance = CaptionAppearance()))
    }

    fun updateComedyVibe(vibe: ComedyVibe) {
        val current = _activeProject.value ?: return
        updateAndPersistProject(current.copy(comedyVibe = vibe))
    }

    fun updateProjectTitle(title: String) {
        val current = _activeProject.value ?: return
        if (title.isBlank()) return
        updateAndPersistProject(current.copy(title = title.trim()))
    }

    fun updateTrimRange(startMs: Long, endMs: Long) {
        val current = _activeProject.value ?: return
        val safeStart = startMs.coerceIn(0L, (current.durationMs - 1000L).coerceAtLeast(0L))
        val safeEnd = endMs.coerceIn(safeStart + 1000L, current.durationMs)
        updateAndPersistProject(current.copy(trimStartMs = safeStart, trimEndMs = safeEnd))
        if (_playheadMs.value !in safeStart..safeEnd) {
            _playheadMs.value = safeStart
        }
    }

    fun updateVolumes(originalVolume: Float, sfxMasterVolume: Float) {
        val current = _activeProject.value ?: return
        updateAndPersistProject(
            current.copy(
                originalVolume = originalVolume.coerceIn(0f, 1f),
                sfxMasterVolume = sfxMasterVolume.coerceIn(0f, 1.4f)
            )
        )
    }

    // --- Exports ---

    fun exportShortMp4() {
        val current = _activeProject.value ?: return
        viewModelScope.launch {
            pausePlayback()
            _exportStatus.value = ExportStatus.Exporting(0.05f, "Rendering captioned short MP4...")
            try {
                val artifact = exporter.exportShortMp4(current) { progress ->
                    _exportStatus.value = ExportStatus.Exporting(
                        progress = progress,
                        message = if (progress < 0.75f) "Burning captions & SFX pops..." else "Mixing comedic audio track..."
                    )
                }
                _exportStatus.value = ExportStatus.Ready(artifact)
            } catch (e: Exception) {
                Log.e(TAG, "MP4 export failed", e)
                _exportStatus.value = ExportStatus.Error(
                    e.localizedMessage ?: "Could not render MP4 on this device."
                )
            }
        }
    }

    fun exportSrtCaptions() {
        val current = _activeProject.value ?: return
        viewModelScope.launch {
            _exportStatus.value = ExportStatus.Exporting(0.5f, "Building SRT subtitle file...")
            try {
                val artifact = exporter.exportSrt(current)
                _exportStatus.value = ExportStatus.Ready(artifact)
            } catch (e: Exception) {
                Log.e(TAG, "SRT export failed", e)
                _exportStatus.value = ExportStatus.Error(e.localizedMessage ?: "Failed to export SRT.")
            }
        }
    }

    fun exportMixedSfxTrack() {
        val current = _activeProject.value ?: return
        viewModelScope.launch {
            _exportStatus.value = ExportStatus.Exporting(0.5f, "Rendering mixed comedy SFX WAV...")
            try {
                val artifact = exporter.exportMixedSfxWav(current)
                _exportStatus.value = ExportStatus.Ready(artifact)
            } catch (e: Exception) {
                Log.e(TAG, "WAV export failed", e)
                _exportStatus.value = ExportStatus.Error(e.localizedMessage ?: "Failed to export WAV.")
            }
        }
    }

    private fun updateAndPersistProject(updated: ShortVideoProject) {
        _activeProject.value = updated
        viewModelScope.launch {
            repository.saveProject(updated)
        }
    }

    private fun extractVideoDurationMs(uri: Uri): Long {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(appContext, uri)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
                ?: 12_000L
        } catch (e: Exception) {
            Log.w(TAG, "Failed to read video duration metadata", e)
            12_000L
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stagePlaybackJob?.cancel()
        soundEngine.release()
    }
}
