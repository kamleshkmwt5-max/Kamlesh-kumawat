package com.example.ui.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeminiAiService
import com.example.data.local.ProjectRepository
import com.example.data.model.AspectRatio
import com.example.data.model.AudioTrack
import com.example.data.model.FilterType
import com.example.data.model.MediaClip
import com.example.data.model.SubtitleItem
import com.example.data.model.TextAnimation
import com.example.data.model.TextFont
import com.example.data.model.TextOverlay
import com.example.data.model.TransitionType
import com.example.data.model.VideoProject
import com.example.data.stock.StockAssets
import com.example.ui.editor.engine.ActiveFrameState
import com.example.ui.editor.engine.TimelineEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

enum class EditorToolTab {
    NONE,
    CLIP_EDIT,
    AUDIO,
    TEXT,
    FILTERS,
    TRANSITIONS,
    CANVAS,
    AI_TOOLS
}

class EditorViewModel(
    private val repository: ProjectRepository
) : ViewModel() {

    private val _project = MutableStateFlow<VideoProject>(
        VideoProject(title = "New Project")
    )
    val project: StateFlow<VideoProject> = _project.asStateFlow()

    private val _currentPositionMs = MutableStateFlow(0L)
    val currentPositionMs: StateFlow<Long> = _currentPositionMs.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _activeToolTab = MutableStateFlow(EditorToolTab.NONE)
    val activeToolTab: StateFlow<EditorToolTab> = _activeToolTab.asStateFlow()

    private val _selectedClipId = MutableStateFlow<String?>(null)
    val selectedClipId: StateFlow<String?> = _selectedClipId.asStateFlow()

    private val _selectedTextId = MutableStateFlow<String?>(null)
    val selectedTextId: StateFlow<String?> = _selectedTextId.asStateFlow()

    private val _selectedAudioId = MutableStateFlow<String?>(null)
    val selectedAudioId: StateFlow<String?> = _selectedAudioId.asStateFlow()

    // Undo / Redo history
    private val undoStack = mutableListOf<VideoProject>()
    private val redoStack = mutableListOf<VideoProject>()

    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()

    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    // AI Processing state
    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    private val _aiStatusMessage = MutableStateFlow("")
    val aiStatusMessage: StateFlow<String> = _aiStatusMessage.asStateFlow()

    // Export state
    private val _isExporting = MutableStateFlow(false)
    val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()

    private val _exportProgress = MutableStateFlow(0f)
    val exportProgress: StateFlow<Float> = _exportProgress.asStateFlow()

    private val _exportStage = MutableStateFlow("")
    val exportStage: StateFlow<String> = _exportStage.asStateFlow()

    private val _exportCompleted = MutableStateFlow(false)
    val exportCompleted: StateFlow<Boolean> = _exportCompleted.asStateFlow()

    private var playbackJob: Job? = null

    fun loadProject(projectId: String) {
        viewModelScope.launch {
            val loaded = repository.getProjectById(projectId)
            if (loaded != null) {
                _project.value = loaded
                _selectedClipId.value = loaded.clips.firstOrNull()?.id
                _currentPositionMs.value = 0L
            }
        }
    }

    fun setProject(project: VideoProject) {
        _project.value = project
        _selectedClipId.value = project.clips.firstOrNull()?.id
        _currentPositionMs.value = 0L
    }

    // Playback loop
    fun togglePlayPause() {
        if (_isPlaying.value) {
            pause()
        } else {
            play()
        }
    }

    fun play() {
        _isPlaying.value = true
        playbackJob?.cancel()
        playbackJob = viewModelScope.launch {
            val intervalMs = 33L // ~30 fps update
            while (isActive && _isPlaying.value) {
                delay(intervalMs)
                val total = _project.value.totalDurationMs
                val next = _currentPositionMs.value + intervalMs
                if (next >= total) {
                    _currentPositionMs.value = 0L // Loop
                } else {
                    _currentPositionMs.value = next
                }
            }
        }
    }

    fun pause() {
        _isPlaying.value = false
        playbackJob?.cancel()
    }

    fun seekTo(positionMs: Long) {
        _currentPositionMs.value = positionMs.coerceIn(0L, _project.value.totalDurationMs)
    }

    fun selectToolTab(tab: EditorToolTab) {
        _activeToolTab.value = if (_activeToolTab.value == tab) EditorToolTab.NONE else tab
    }

    fun closeToolSheet() {
        _activeToolTab.value = EditorToolTab.NONE
    }

    fun selectClip(clipId: String?) {
        _selectedClipId.value = clipId
        if (clipId != null) {
            _selectedTextId.value = null
        }
    }

    fun selectText(textId: String?) {
        _selectedTextId.value = textId
        if (textId != null) {
            _selectedClipId.value = null
        }
    }

    // State Mutation Helper with Undo Support
    private fun mutateProject(action: (VideoProject) -> VideoProject) {
        val current = _project.value
        undoStack.add(current)
        redoStack.clear()
        _canUndo.value = true
        _canRedo.value = false

        val updated = action(current)
        _project.value = updated

        // Autosave to DB
        viewModelScope.launch {
            repository.saveProject(updated)
        }
    }

    fun undo() {
        if (undoStack.isNotEmpty()) {
            val prev = undoStack.removeAt(undoStack.size - 1)
            redoStack.add(_project.value)
            _project.value = prev
            _canUndo.value = undoStack.isNotEmpty()
            _canRedo.value = true
            viewModelScope.launch { repository.saveProject(prev) }
        }
    }

    fun redo() {
        if (redoStack.isNotEmpty()) {
            val next = redoStack.removeAt(redoStack.size - 1)
            undoStack.add(_project.value)
            _project.value = next
            _canUndo.value = true
            _canRedo.value = redoStack.isNotEmpty()
            viewModelScope.launch { repository.saveProject(next) }
        }
    }

    // --- CLIP OPERATIONS ---

    fun splitActiveClip() {
        val clipId = _selectedClipId.value ?: return
        mutateProject { current ->
            TimelineEngine.splitClipAtPosition(current, clipId, _currentPositionMs.value)
        }
    }

    fun updateClipSpeed(clipId: String, newSpeed: Float) {
        mutateProject { current ->
            current.copy(clips = current.clips.map { clip ->
                if (clip.id == clipId) clip.copy(speed = newSpeed.coerceIn(0.25f, 4.0f)) else clip
            })
        }
    }

    fun updateClipTrim(clipId: String, trimStartMs: Long, trimEndMs: Long) {
        mutateProject { current ->
            current.copy(clips = current.clips.map { clip ->
                if (clip.id == clipId) clip.copy(
                    trimStartMs = trimStartMs.coerceIn(0L, clip.durationMs - 200L),
                    trimEndMs = trimEndMs.coerceIn(trimStartMs + 200L, clip.durationMs)
                ) else clip
            })
        }
    }

    fun rotateActiveClip(clipId: String) {
        mutateProject { current ->
            current.copy(clips = current.clips.map { clip ->
                if (clip.id == clipId) clip.copy(rotation = (clip.rotation + 90) % 360) else clip
            })
        }
    }

    fun flipActiveClipH(clipId: String) {
        mutateProject { current ->
            current.copy(clips = current.clips.map { clip ->
                if (clip.id == clipId) clip.copy(isFlippedH = !clip.isFlippedH) else clip
            })
        }
    }

    fun flipActiveClipV(clipId: String) {
        mutateProject { current ->
            current.copy(clips = current.clips.map { clip ->
                if (clip.id == clipId) clip.copy(isFlippedV = !clip.isFlippedV) else clip
            })
        }
    }

    fun toggleReverseClip(clipId: String) {
        mutateProject { current ->
            current.copy(clips = current.clips.map { clip ->
                if (clip.id == clipId) clip.copy(isReversed = !clip.isReversed) else clip
            })
        }
    }

    fun freezeFrameAtPosition(clipId: String) {
        mutateProject { current ->
            val clipIndex = current.clips.indexOfFirst { it.id == clipId }
            if (clipIndex != -1) {
                val clip = current.clips[clipIndex]
                val freezeClip = clip.copy(
                    id = UUID.randomUUID().toString(),
                    title = "Freeze Frame",
                    durationMs = 2000L,
                    trimStartMs = 0L,
                    trimEndMs = 2000L,
                    isFreezeFrame = true
                )
                val newClips = current.clips.toMutableList()
                newClips.add(clipIndex + 1, freezeClip)
                current.copy(clips = newClips)
            } else current
        }
    }

    fun duplicateClip(clipId: String) {
        mutateProject { current ->
            val clip = current.clips.find { it.id == clipId } ?: return@mutateProject current
            val cloned = clip.copy(id = UUID.randomUUID().toString(), title = "${clip.title} (Copy)")
            val list = current.clips.toMutableList()
            val idx = list.indexOfFirst { it.id == clipId }
            if (idx != -1) list.add(idx + 1, cloned) else list.add(cloned)
            current.copy(clips = list)
        }
    }

    fun deleteClip(clipId: String) {
        mutateProject { current ->
            val updated = current.clips.filter { it.id != clipId }
            current.copy(clips = updated)
        }
        _selectedClipId.value = _project.value.clips.firstOrNull()?.id
    }

    fun updateClipVolume(clipId: String, volume: Float) {
        mutateProject { current ->
            current.copy(clips = current.clips.map { clip ->
                if (clip.id == clipId) clip.copy(volume = volume.coerceIn(0f, 2f)) else clip
            })
        }
    }

    fun addClips(newClips: List<MediaClip>) {
        mutateProject { current ->
            current.copy(clips = current.clips + newClips)
        }
    }

    fun reorderClips(fromIndex: Int, toIndex: Int) {
        mutateProject { current ->
            if (fromIndex in current.clips.indices && toIndex in current.clips.indices) {
                val list = current.clips.toMutableList()
                val item = list.removeAt(fromIndex)
                list.add(toIndex, item)
                current.copy(clips = list)
            } else current
        }
    }

    // --- AUDIO OPERATIONS ---

    fun addMusicTrack(track: AudioTrack) {
        mutateProject { current ->
            current.copy(audioTracks = current.audioTracks + track.copy(id = UUID.randomUUID().toString()))
        }
    }

    fun removeAudioTrack(audioId: String) {
        mutateProject { current ->
            current.copy(audioTracks = current.audioTracks.filter { it.id != audioId })
        }
    }

    fun updateAudioVolume(audioId: String, volume: Float) {
        mutateProject { current ->
            current.copy(audioTracks = current.audioTracks.map {
                if (it.id == audioId) it.copy(volume = volume.coerceIn(0f, 2f)) else it
            })
        }
    }

    fun updateAudioFades(audioId: String, fadeInMs: Long, fadeOutMs: Long) {
        mutateProject { current ->
            current.copy(audioTracks = current.audioTracks.map {
                if (it.id == audioId) it.copy(fadeInMs = fadeInMs, fadeOutMs = fadeOutMs) else it
            })
        }
    }

    fun extractAudioFromClip(clipId: String) {
        val clip = _project.value.clips.find { it.id == clipId } ?: return
        val extractedAudio = AudioTrack(
            id = UUID.randomUUID().toString(),
            title = "${clip.title} (Extracted Audio)",
            uri = clip.mediaUri,
            durationMs = clip.effectiveDurationMs,
            startMs = _currentPositionMs.value,
            volume = 1.0f,
            audioWaveform = listOf(0.3f, 0.6f, 0.8f, 0.5f, 0.7f, 0.9f, 0.4f, 0.8f, 0.6f, 0.5f)
        )
        // Mute video clip and add separate audio track
        mutateProject { current ->
            val updatedClips = current.clips.map {
                if (it.id == clipId) it.copy(volume = 0f) else it
            }
            current.copy(clips = updatedClips, audioTracks = current.audioTracks + extractedAudio)
        }
    }

    fun addVoiceoverRecording(durationMs: Long, title: String = "Voice-over Take") {
        val voiceoverTrack = AudioTrack(
            id = UUID.randomUUID().toString(),
            title = title,
            uri = "recorded://voiceover_${System.currentTimeMillis()}",
            durationMs = durationMs.coerceAtLeast(1000L),
            startMs = _currentPositionMs.value,
            volume = 1.2f,
            isVoiceover = true,
            audioWaveform = listOf(0.4f, 0.8f, 0.9f, 0.7f, 0.85f, 0.95f, 0.6f, 0.9f, 0.75f, 0.5f)
        )
        mutateProject { current ->
            current.copy(audioTracks = current.audioTracks + voiceoverTrack)
        }
    }

    // --- TEXT OPERATIONS ---

    fun addTextOverlay(text: String = "Double tap to edit") {
        val overlay = TextOverlay(
            id = UUID.randomUUID().toString(),
            text = text,
            startMs = _currentPositionMs.value,
            durationMs = 3000L,
            posYRatio = 0.6f,
            fontSize = 26f,
            font = TextFont.SANS,
            fontColor = 0xFFFFFFFF,
            animation = TextAnimation.POP
        )
        mutateProject { current ->
            current.copy(textOverlays = current.textOverlays + overlay)
        }
        _selectedTextId.value = overlay.id
    }

    fun updateTextOverlay(overlay: TextOverlay) {
        mutateProject { current ->
            current.copy(textOverlays = current.textOverlays.map {
                if (it.id == overlay.id) overlay else it
            })
        }
    }

    fun deleteTextOverlay(overlayId: String) {
        mutateProject { current ->
            current.copy(textOverlays = current.textOverlays.filter { it.id != overlayId })
        }
        _selectedTextId.value = null
    }

    // --- FILTERS & ADJUSTMENTS ---

    fun setClipFilter(clipId: String, filter: FilterType) {
        mutateProject { current ->
            current.copy(clips = current.clips.map { clip ->
                if (clip.id == clipId) {
                    clip.copy(
                        filterType = filter,
                        brightness = filter.brightness,
                        contrast = filter.contrast,
                        saturation = filter.saturation,
                        temperature = filter.temp
                    )
                } else clip
            })
        }
    }

    fun applyFilterToAllClips(filter: FilterType) {
        mutateProject { current ->
            current.copy(clips = current.clips.map { clip ->
                clip.copy(
                    filterType = filter,
                    brightness = filter.brightness,
                    contrast = filter.contrast,
                    saturation = filter.saturation,
                    temperature = filter.temp
                )
            })
        }
    }

    fun adjustClipParams(
        clipId: String,
        brightness: Float,
        contrast: Float,
        saturation: Float,
        sharpness: Float,
        temperature: Float,
        vignette: Float
    ) {
        mutateProject { current ->
            current.copy(clips = current.clips.map { clip ->
                if (clip.id == clipId) {
                    clip.copy(
                        brightness = brightness,
                        contrast = contrast,
                        saturation = saturation,
                        sharpness = sharpness,
                        temperature = temperature,
                        vignette = vignette
                    )
                } else clip
            })
        }
    }

    // --- TRANSITIONS ---

    fun setClipTransition(clipId: String, transitionType: TransitionType, durationMs: Long = 500L) {
        mutateProject { current ->
            current.copy(clips = current.clips.map { clip ->
                if (clip.id == clipId) clip.copy(
                    transitionType = transitionType,
                    transitionDurationMs = durationMs
                ) else clip
            })
        }
    }

    fun applyTransitionToAll(transitionType: TransitionType, durationMs: Long = 500L) {
        mutateProject { current ->
            current.copy(clips = current.clips.map { clip ->
                clip.copy(
                    transitionType = transitionType,
                    transitionDurationMs = durationMs
                )
            })
        }
    }

    // --- CANVAS & ASPECT RATIO ---

    fun setAspectRatio(ratio: AspectRatio) {
        mutateProject { current ->
            current.copy(aspectRatio = ratio)
        }
    }

    fun setCanvasBgColor(color: Long) {
        mutateProject { current ->
            current.copy(canvasBgColor = color)
        }
    }

    // --- AI FEATURES ---

    fun generateAiAutoCaptions() {
        viewModelScope.launch {
            _isAiLoading.value = true
            _aiStatusMessage.value = "AI analyzing scenes & transcribing audio..."
            try {
                val clipTitles = _project.value.clips.map { it.title }
                val duration = _project.value.totalDurationMs
                val captions = GeminiAiService.generateAutoCaptions(clipTitles, duration)
                
                mutateProject { current ->
                    current.copy(subtitles = captions)
                }
                _aiStatusMessage.value = "Generated ${captions.size} karaoke subtitles!"
            } catch (e: Exception) {
                _aiStatusMessage.value = "Failed to generate AI captions: ${e.message}"
            } finally {
                delay(1200)
                _isAiLoading.value = false
            }
        }
    }

    fun generateAiVoiceover(topic: String, persona: String) {
        viewModelScope.launch {
            _isAiLoading.value = true
            _aiStatusMessage.value = "Synthesizing AI Voiceover ($persona)..."
            try {
                val script = GeminiAiService.generateVoiceoverScript(topic, persona)
                val duration = 8000L
                val voiceoverTrack = AudioTrack(
                    id = UUID.randomUUID().toString(),
                    title = "AI Voice ($persona)",
                    uri = "ai://voice_$persona",
                    durationMs = duration,
                    startMs = _currentPositionMs.value,
                    volume = 1.3f,
                    isVoiceover = true,
                    audioWaveform = listOf(0.5f, 0.85f, 0.95f, 0.8f, 0.9f, 0.7f, 0.85f, 0.9f, 0.6f)
                )
                // Add script as subtitle too
                val subtitle = SubtitleItem(
                    text = script,
                    startMs = _currentPositionMs.value,
                    endMs = _currentPositionMs.value + duration,
                    highlightWord = script.split(" ").firstOrNull()
                )

                mutateProject { current ->
                    current.copy(
                        audioTracks = current.audioTracks + voiceoverTrack,
                        subtitles = current.subtitles + subtitle
                    )
                }
                _aiStatusMessage.value = "AI Voiceover generated successfully!"
            } catch (e: Exception) {
                _aiStatusMessage.value = "Error generating voiceover: ${e.message}"
            } finally {
                delay(1200)
                _isAiLoading.value = false
            }
        }
    }

    fun applyAiBeatSync() {
        viewModelScope.launch {
            _isAiLoading.value = true
            _aiStatusMessage.value = "AI detecting beat transients & snapping cuts..."
            delay(1500)
            mutateProject { current ->
                // Speed ramp and snap clips to beat intervals (e.g. 1.2s - 2.0s) with Glitch & Zoom transitions
                val beatSyncedClips = current.clips.mapIndexed { idx, clip ->
                    val beatSpeed = if (idx % 2 == 0) 1.25f else 1.5f
                    val beatTransition = if (idx % 2 == 0) TransitionType.ZOOM_IN else TransitionType.GLITCH
                    clip.copy(
                        speed = beatSpeed,
                        transitionType = beatTransition,
                        transitionDurationMs = 400L,
                        filterType = FilterType.CYBERPUNK
                    )
                }
                val beatMusic = StockAssets.stockMusicTracks[0]
                current.copy(
                    clips = beatSyncedClips,
                    audioTracks = listOf(beatMusic)
                )
            }
            _aiStatusMessage.value = "Beat Sync Applied! 128 BPM snapped."
            delay(1000)
            _isAiLoading.value = false
        }
    }

    fun applyAiAutoMontage(prompt: String) {
        viewModelScope.launch {
            _isAiLoading.value = true
            _aiStatusMessage.value = "AI assembling dynamic montage for '$prompt'..."
            delay(2000)
            mutateProject { current ->
                val sampleClips = StockAssets.sampleMediaClips.shuffled().take(4)
                val montageClips = sampleClips.mapIndexed { idx, clip ->
                    clip.copy(
                        id = UUID.randomUUID().toString(),
                        durationMs = 3000L,
                        speed = 1.2f,
                        filterType = FilterType.CINEMATIC,
                        transitionType = if (idx % 2 == 0) TransitionType.SLIDE_LEFT else TransitionType.FADE,
                        transitionDurationMs = 450L
                    )
                }
                val titleOverlay = TextOverlay(
                    id = UUID.randomUUID().toString(),
                    text = prompt.uppercase(),
                    startMs = 0L,
                    durationMs = 3000L,
                    fontSize = 30f,
                    font = TextFont.IMPACT,
                    fontColor = 0xFFFFFFFF,
                    animation = TextAnimation.POP
                )
                current.copy(
                    clips = montageClips,
                    audioTracks = listOf(StockAssets.stockMusicTracks[4]),
                    textOverlays = listOf(titleOverlay),
                    aspectRatio = AspectRatio.RATIO_9_16
                )
            }
            _aiStatusMessage.value = "Montage generated!"
            delay(1000)
            _isAiLoading.value = false
        }
    }

    fun applyAiVideoEnhance() {
        val clipId = _selectedClipId.value ?: return
        viewModelScope.launch {
            _isAiLoading.value = true
            _aiStatusMessage.value = "AI calculating HDR exposure & color balance..."
            delay(1200)
            mutateProject { current ->
                current.copy(clips = current.clips.map { clip ->
                    if (clip.id == clipId) {
                        val (b, c, s) = GeminiAiService.getEnhancementRecommendation(clip.filterType)
                        clip.copy(
                            brightness = b,
                            contrast = c,
                            saturation = s,
                            sharpness = 0.5f
                        )
                    } else clip
                })
            }
            _aiStatusMessage.value = "AI HDR enhancement applied!"
            delay(800)
            _isAiLoading.value = false
        }
    }

    // --- EXPORT SIMULATION ENGINE ---

    fun startExport(resolution: String, fps: Int, bitrate: String) {
        _isExporting.value = true
        _exportProgress.value = 0f
        _exportCompleted.value = false
        pause()

        viewModelScope.launch {
            val stages = listOf(
                "Compositing video tracks..." to 0.25f,
                "Rendering transitions & filters ($resolution)..." to 0.55f,
                "Mixing audio layers & waveforms..." to 0.80f,
                "Encoding MP4 ($fps FPS, $bitrate)..." to 0.98f,
                "Finalizing video export!" to 1.0f
            )

            for ((stageName, targetProg) in stages) {
                _exportStage.value = stageName
                val current = _exportProgress.value
                val diff = targetProg - current
                val steps = 10
                for (s in 1..steps) {
                    delay(70)
                    _exportProgress.value = current + (diff * (s.toFloat() / steps))
                }
            }

            _exportCompleted.value = true
        }
    }

    fun dismissExport() {
        _isExporting.value = false
        _exportCompleted.value = false
        _exportProgress.value = 0f
    }
}
