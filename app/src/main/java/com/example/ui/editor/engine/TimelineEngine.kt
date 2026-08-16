package com.example.ui.editor.engine

import com.example.data.model.AudioTrack
import com.example.data.model.MediaClip
import com.example.data.model.SubtitleItem
import com.example.data.model.TextOverlay
import com.example.data.model.TransitionType
import com.example.data.model.VideoProject
import java.util.UUID

data class ActiveFrameState(
    val currentClip: MediaClip?,
    val nextClip: MediaClip?,
    val transitionProgress: Float, // 0.0 to 1.0 if in transition, 0.0 otherwise
    val activeTransition: TransitionType,
    val clipLocalProgress: Float, // 0.0 to 1.0 within the clip
    val activeTexts: List<Pair<TextOverlay, Float>>, // Overlay + animation progress (0..1)
    val activeSubtitle: SubtitleItem?,
    val activeAudios: List<Pair<AudioTrack, Float>> // AudioTrack + effective volume
)

object TimelineEngine {

    /**
     * Compute current state at a given timestamp in milliseconds
     */
    fun evaluateFrame(project: VideoProject, positionMs: Long): ActiveFrameState {
        var elapsedMs = 0L
        var currentClip: MediaClip? = null
        var nextClip: MediaClip? = null
        var transitionProgress = 0f
        var activeTrans = TransitionType.NONE
        var clipLocalProgress = 0f

        val clampedPos = positionMs.coerceIn(0L, project.totalDurationMs)

        for (i in project.clips.indices) {
            val clip = project.clips[i]
            val clipDuration = clip.effectiveDurationMs
            val clipEnd = elapsedMs + clipDuration

            if (clampedPos in elapsedMs..clipEnd) {
                currentClip = clip
                val offsetInsideClip = clampedPos - elapsedMs
                clipLocalProgress = (offsetInsideClip.toFloat() / clipDuration.toFloat()).coerceIn(0f, 1f)

                // Check if near transition end of clip
                if (clip.transitionType != TransitionType.NONE && i < project.clips.size - 1) {
                    val transDuration = clip.transitionDurationMs.coerceAtMost(clipDuration / 2)
                    val transStart = clipEnd - transDuration
                    if (clampedPos >= transStart) {
                        nextClip = project.clips[i + 1]
                        activeTrans = clip.transitionType
                        transitionProgress = ((clampedPos - transStart).toFloat() / transDuration.toFloat()).coerceIn(0f, 1f)
                    }
                }
                break
            }
            elapsedMs = clipEnd
        }

        // Active texts
        val activeTexts = mutableListOf<Pair<TextOverlay, Float>>()
        for (text in project.textOverlays) {
            if (clampedPos in text.startMs..(text.startMs + text.durationMs)) {
                val animProg = ((clampedPos - text.startMs).toFloat() / text.durationMs.toFloat()).coerceIn(0f, 1f)
                activeTexts.add(text to animProg)
            }
        }

        // Active subtitle
        val activeSub = project.subtitles.firstOrNull { clampedPos in it.startMs..it.endMs }

        // Active audios
        val activeAudios = mutableListOf<Pair<AudioTrack, Float>>()
        for (audio in project.audioTracks) {
            val audioEnd = audio.startMs + audio.durationMs
            if (clampedPos in audio.startMs..audioEnd) {
                val offset = clampedPos - audio.startMs
                var vol = audio.volume
                if (audio.fadeInMs > 0 && offset < audio.fadeInMs) {
                    vol *= (offset.toFloat() / audio.fadeInMs.toFloat())
                }
                val remaining = audioEnd - clampedPos
                if (audio.fadeOutMs > 0 && remaining < audio.fadeOutMs) {
                    vol *= (remaining.toFloat() / audio.fadeOutMs.toFloat())
                }
                activeAudios.add(audio to vol.coerceIn(0f, 2f))
            }
        }

        return ActiveFrameState(
            currentClip = currentClip ?: project.clips.firstOrNull(),
            nextClip = nextClip,
            transitionProgress = transitionProgress,
            activeTransition = activeTrans,
            clipLocalProgress = clipLocalProgress,
            activeTexts = activeTexts,
            activeSubtitle = activeSub,
            activeAudios = activeAudios
        )
    }

    /**
     * Split selected clip into two clips at current playhead position
     */
    fun splitClipAtPosition(
        project: VideoProject,
        clipId: String,
        positionMs: Long
    ): VideoProject {
        var elapsedMs = 0L
        val newClips = mutableListOf<MediaClip>()

        for (clip in project.clips) {
            val clipDuration = clip.effectiveDurationMs
            val clipEnd = elapsedMs + clipDuration

            if (clip.id == clipId && positionMs in (elapsedMs + 100L)..(clipEnd - 100L)) {
                val offsetInside = positionMs - elapsedMs
                val rawOffsetMs = (offsetInside * clip.speed).toLong()
                val splitPointInSource = clip.trimStartMs + rawOffsetMs

                val part1 = clip.copy(
                    id = UUID.randomUUID().toString(),
                    title = "${clip.title} (Part 1)",
                    trimEndMs = splitPointInSource
                )
                val part2 = clip.copy(
                    id = UUID.randomUUID().toString(),
                    title = "${clip.title} (Part 2)",
                    trimStartMs = splitPointInSource,
                    transitionType = clip.transitionType
                )
                newClips.add(part1)
                newClips.add(part2)
            } else {
                newClips.add(clip)
            }
            elapsedMs = clipEnd
        }

        return project.copy(clips = newClips)
    }

    /**
     * Format milliseconds to timecode string (00:00.00)
     */
    fun formatTimecode(ms: Long): String {
        val totalSeconds = ms / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        val centiseconds = (ms % 1000) / 10
        return String.format("%02d:%02d.%02d", minutes, seconds, centiseconds)
    }
}
