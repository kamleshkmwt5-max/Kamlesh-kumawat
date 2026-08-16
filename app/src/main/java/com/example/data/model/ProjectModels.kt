package com.example.data.model

import java.util.UUID

/**
 * Supported video aspect ratios
 */
enum class AspectRatio(val label: String, val widthRatio: Float, val heightRatio: Float, val description: String) {
    RATIO_9_16("9:16", 9f, 16f, "Reels / TikTok / Shorts"),
    RATIO_16_9("16:9", 16f, 9f, "YouTube / Landscape"),
    RATIO_1_1("1:1", 1f, 1f, "Instagram Square"),
    RATIO_4_5("4:5", 4f, 5f, "Social Media Post"),
    RATIO_21_9("21:9", 21f, 9f, "Cinematic Ultrawide")
}

/**
 * Filter Presets
 */
enum class FilterType(val label: String, val brightness: Float, val contrast: Float, val saturation: Float, val temp: Float) {
    ORIGINAL("Original", 0f, 1f, 1f, 0f),
    CINEMATIC("Cinematic", 0.05f, 1.25f, 1.15f, -0.1f),
    VINTAGE("Vintage 90s", 0.1f, 0.9f, 0.7f, 0.3f),
    BLACK_WHITE("B & W Noir", 0f, 1.3f, 0f, 0f),
    CYBERPUNK("Cyber Neon", 0.05f, 1.35f, 1.4f, -0.25f),
    SUNSET("Sunset Glow", 0.08f, 1.1f, 1.3f, 0.4f),
    MOODY("Moody Urban", -0.05f, 1.4f, 0.8f, -0.15f),
    RETRO_VHS("Retro VHS", 0.05f, 1.15f, 1.1f, 0.1f)
}

/**
 * Transition Types between clips
 */
enum class TransitionType(val label: String) {
    NONE("None"),
    FADE("Crossfade"),
    FADE_BLACK("Fade Black"),
    SLIDE_LEFT("Slide Left"),
    SLIDE_RIGHT("Slide Right"),
    ZOOM_IN("Zoom In"),
    ZOOM_OUT("Zoom Out"),
    SPIN("Spin 360"),
    BLUR("Motion Blur"),
    GLITCH("Digital Glitch"),
    WIPE("Wipe Left")
}

/**
 * Text Animation Styles
 */
enum class TextAnimation(val label: String) {
    NONE("Static"),
    FADE_IN("Fade In"),
    TYPEWRITER("Typewriter"),
    BOUNCE("Bounce In"),
    POP("Pop Scale"),
    SLIDE_UP("Slide Up"),
    GLITCH("Cyber Glitch")
}

/**
 * Text Font Options
 */
enum class TextFont(val label: String) {
    SANS("Modern Sans"),
    SERIF("Classic Serif"),
    IMPACT("Bold Impact"),
    NEON("Cyber Neon"),
    SCRIPT("Elegance Script"),
    MONO("Retro Mono")
}

/**
 * Media Clip on the primary video track
 */
data class MediaClip(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val mediaUri: String,
    val durationMs: Long,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = durationMs,
    val speed: Float = 1.0f,
    val volume: Float = 1.0f,
    val rotation: Int = 0, // 0, 90, 180, 270
    val isFlippedH: Boolean = false,
    val isFlippedV: Boolean = false,
    val isReversed: Boolean = false,
    val isFreezeFrame: Boolean = false,
    val filterType: FilterType = FilterType.ORIGINAL,
    val brightness: Float = 0f, // -0.5 to 0.5
    val contrast: Float = 1f,   // 0.5 to 2.0
    val saturation: Float = 1f, // 0.0 to 2.0
    val sharpness: Float = 0f,  // 0.0 to 1.0
    val temperature: Float = 0f,// -0.5 to 0.5
    val vignette: Float = 0f,   // 0.0 to 1.0
    val transitionType: TransitionType = TransitionType.NONE,
    val transitionDurationMs: Long = 500L,
    val samplePosterColor: Long = 0xFF2A2D39,
    val stockCategory: String = "Video"
) {
    val effectiveDurationMs: Long
        get() {
            val raw = (trimEndMs - trimStartMs).coerceAtLeast(100L)
            return (raw / speed).toLong()
        }
}

/**
 * Audio Track (Music, Sound Effect, Voice-Over)
 */
data class AudioTrack(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val uri: String,
    val durationMs: Long,
    val startMs: Long = 0L,
    val volume: Float = 1.0f,
    val fadeInMs: Long = 0L,
    val fadeOutMs: Long = 0L,
    val isVoiceover: Boolean = false,
    val isSoundEffect: Boolean = false,
    val audioWaveform: List<Float> = emptyList()
)

/**
 * Draggable Text Overlay on Video Canvas
 */
data class TextOverlay(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val startMs: Long = 0L,
    val durationMs: Long = 3000L,
    val posXRatio: Float = 0.5f, // Center 0.0 to 1.0
    val posYRatio: Float = 0.7f,
    val fontSize: Float = 24f,
    val font: TextFont = TextFont.SANS,
    val fontColor: Long = 0xFFFFFFFF,
    val bgColor: Long = 0x00000000,
    val strokeColor: Long = 0xFF000000,
    val strokeWidth: Float = 2f,
    val isBold: Boolean = true,
    val isItalic: Boolean = false,
    val animation: TextAnimation = TextAnimation.POP
)

/**
 * AI Auto Subtitle item
 */
data class SubtitleItem(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val startMs: Long,
    val endMs: Long,
    val highlightWord: String? = null
)

/**
 * Complete Project Model
 */
data class VideoProject(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Untitled Project",
    val aspectRatio: AspectRatio = AspectRatio.RATIO_9_16,
    val clips: List<MediaClip> = emptyList(),
    val audioTracks: List<AudioTrack> = emptyList(),
    val textOverlays: List<TextOverlay> = emptyList(),
    val subtitles: List<SubtitleItem> = emptyList(),
    val canvasBgColor: Long = 0xFF000000,
    val fps: Int = 30,
    val resolution: String = "1080p",
    val lastModified: Long = System.currentTimeMillis(),
    val thumbnailColor: Long = 0xFF3B82F6
) {
    val totalDurationMs: Long
        get() {
            var sum = 0L
            for (clip in clips) {
                sum += clip.effectiveDurationMs
            }
            return sum.coerceAtLeast(1000L)
        }
}

/**
 * Pre-made Video Template
 */
data class VideoTemplate(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val aspectRatio: AspectRatio,
    val clipCount: Int,
    val sampleMusicTitle: String,
    val tags: List<String>,
    val defaultClips: List<MediaClip>,
    val defaultMusic: AudioTrack,
    val defaultTexts: List<TextOverlay>,
    val thumbnailGradient: List<Long>
)
