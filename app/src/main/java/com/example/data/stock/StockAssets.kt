package com.example.data.stock

import com.example.data.model.AspectRatio
import com.example.data.model.AudioTrack
import com.example.data.model.FilterType
import com.example.data.model.MediaClip
import com.example.data.model.TextAnimation
import com.example.data.model.TextFont
import com.example.data.model.TextOverlay
import com.example.data.model.TransitionType
import com.example.data.model.VideoTemplate

object StockAssets {

    val sampleMediaClips: List<MediaClip> = listOf(
        MediaClip(
            id = "clip_cyberpunk_1",
            title = "Cyberpunk City Drive",
            mediaUri = "stock://cyberpunk_city",
            durationMs = 4500L,
            samplePosterColor = 0xFF7C3AED,
            stockCategory = "Urban"
        ),
        MediaClip(
            id = "clip_drone_nature",
            title = "Mountain Drone Shot",
            mediaUri = "stock://drone_mountains",
            durationMs = 5000L,
            samplePosterColor = 0xFF0D9488,
            stockCategory = "Nature"
        ),
        MediaClip(
            id = "clip_dance_beat",
            title = "Neon Beat Dancer",
            mediaUri = "stock://dance_neon",
            durationMs = 3800L,
            samplePosterColor = 0xFFEC4899,
            stockCategory = "Music"
        ),
        MediaClip(
            id = "clip_sunset_surf",
            title = "Golden Sunset Beach",
            mediaUri = "stock://sunset_beach",
            durationMs = 4200L,
            samplePosterColor = 0xFFF59E0B,
            stockCategory = "Travel"
        ),
        MediaClip(
            id = "clip_street_vlog",
            title = "Tokyo Street Style Vlog",
            mediaUri = "stock://tokyo_vlog",
            durationMs = 3500L,
            samplePosterColor = 0xFF3B82F6,
            stockCategory = "Vlog"
        ),
        MediaClip(
            id = "clip_coffee_aesthetic",
            title = "Artisan Espresso Pour",
            mediaUri = "stock://coffee_artisan",
            durationMs = 3000L,
            samplePosterColor = 0xFF854D0E,
            stockCategory = "Aesthetic"
        ),
        MediaClip(
            id = "clip_sports_car",
            title = "Supercar Speed Drift",
            mediaUri = "stock://sports_car",
            durationMs = 4000L,
            samplePosterColor = 0xFFDC2626,
            stockCategory = "Action"
        ),
        MediaClip(
            id = "clip_festival_lights",
            title = "Electric Music Festival",
            mediaUri = "stock://festival_lights",
            durationMs = 4800L,
            samplePosterColor = 0xFF9333EA,
            stockCategory = "Party"
        )
    )

    val stockMusicTracks: List<AudioTrack> = listOf(
        AudioTrack(
            id = "music_hyper_beat",
            title = "Hyper Drift (128 BPM)",
            uri = "stock://audio_hyper_drift",
            durationMs = 15000L,
            audioWaveform = listOf(0.4f, 0.7f, 0.9f, 0.6f, 0.85f, 1.0f, 0.5f, 0.8f, 0.95f, 0.7f, 0.9f, 0.6f, 0.85f, 1.0f, 0.4f)
        ),
        AudioTrack(
            id = "music_lofi_sunset",
            title = "Lo-Fi Midnight Chill",
            uri = "stock://audio_lofi_midnight",
            durationMs = 18000L,
            audioWaveform = listOf(0.3f, 0.45f, 0.5f, 0.4f, 0.6f, 0.55f, 0.4f, 0.5f, 0.65f, 0.5f, 0.45f, 0.4f, 0.55f, 0.4f, 0.3f)
        ),
        AudioTrack(
            id = "music_cyber_trap",
            title = "Neon Tokyo Trap",
            uri = "stock://audio_cyber_trap",
            durationMs = 12000L,
            audioWaveform = listOf(0.5f, 0.9f, 0.4f, 0.95f, 0.6f, 1.0f, 0.4f, 0.95f, 0.7f, 1.0f, 0.5f, 0.9f, 0.6f, 0.95f, 0.5f)
        ),
        AudioTrack(
            id = "music_acoustic_vlog",
            title = "Sunny Horizon (Acoustic)",
            uri = "stock://audio_sunny_horizon",
            durationMs = 16000L,
            audioWaveform = listOf(0.25f, 0.5f, 0.65f, 0.7f, 0.6f, 0.8f, 0.75f, 0.6f, 0.7f, 0.85f, 0.6f, 0.5f, 0.65f, 0.5f, 0.3f)
        ),
        AudioTrack(
            id = "music_cinematic_epic",
            title = "Overture of Titans",
            uri = "stock://audio_cinematic_epic",
            durationMs = 20000L,
            audioWaveform = listOf(0.2f, 0.3f, 0.4f, 0.55f, 0.7f, 0.85f, 0.95f, 1.0f, 0.9f, 1.0f, 0.85f, 0.7f, 0.5f, 0.4f, 0.2f)
        )
    )

    val soundEffects: List<AudioTrack> = listOf(
        AudioTrack(
            id = "sfx_whoosh_fast",
            title = "Fast Whoosh",
            uri = "stock://sfx_whoosh",
            durationMs = 800L,
            isSoundEffect = true
        ),
        AudioTrack(
            id = "sfx_glitch_digital",
            title = "Digital Glitch",
            uri = "stock://sfx_glitch",
            durationMs = 1200L,
            isSoundEffect = true
        ),
        AudioTrack(
            id = "sfx_camera_shutter",
            title = "Camera Shutter Click",
            uri = "stock://sfx_shutter",
            durationMs = 600L,
            isSoundEffect = true
        ),
        AudioTrack(
            id = "sfx_bass_drop",
            title = "Impact Bass Drop",
            uri = "stock://sfx_bass_drop",
            durationMs = 1800L,
            isSoundEffect = true
        ),
        AudioTrack(
            id = "sfx_pop_bubble",
            title = "Pop Bubble",
            uri = "stock://sfx_pop",
            durationMs = 400L,
            isSoundEffect = true
        ),
        AudioTrack(
            id = "sfx_swoosh_transition",
            title = "Cinematic Swoosh",
            uri = "stock://sfx_swoosh",
            durationMs = 1000L,
            isSoundEffect = true
        ),
        AudioTrack(
            id = "sfx_applause",
            title = "Cheer & Applause",
            uri = "stock://sfx_applause",
            durationMs = 2500L,
            isSoundEffect = true
        ),
        AudioTrack(
            id = "sfx_ding_success",
            title = "Bright Ding",
            uri = "stock://sfx_ding",
            durationMs = 700L,
            isSoundEffect = true
        )
    )

    val templates: List<VideoTemplate> = listOf(
        VideoTemplate(
            id = "template_viral_reels",
            title = "Viral Beat Sync 9:16",
            category = "Trending Reels",
            description = "High-energy speed ramping, glitch transitions & bold animated caption overlays.",
            aspectRatio = AspectRatio.RATIO_9_16,
            clipCount = 4,
            sampleMusicTitle = "Hyper Drift (128 BPM)",
            tags = listOf("Fast", "Reels", "Beat Sync", "Glitch"),
            thumbnailGradient = listOf(0xFF7C3AED, 0xFFEC4899),
            defaultClips = listOf(
                MediaClip(
                    id = "t1_c1",
                    title = "City Flash",
                    mediaUri = "stock://cyberpunk_city",
                    durationMs = 2500L,
                    speed = 1.5f,
                    filterType = FilterType.CYBERPUNK,
                    transitionType = TransitionType.GLITCH,
                    samplePosterColor = 0xFF7C3AED
                ),
                MediaClip(
                    id = "t1_c2",
                    title = "Dancer Beat",
                    mediaUri = "stock://dance_neon",
                    durationMs = 2000L,
                    speed = 1.25f,
                    filterType = FilterType.CYBERPUNK,
                    transitionType = TransitionType.ZOOM_IN,
                    samplePosterColor = 0xFFEC4899
                ),
                MediaClip(
                    id = "t1_c3",
                    title = "Drift Car",
                    mediaUri = "stock://sports_car",
                    durationMs = 2200L,
                    speed = 1.5f,
                    filterType = FilterType.CINEMATIC,
                    transitionType = TransitionType.SLIDE_LEFT,
                    samplePosterColor = 0xFFDC2626
                ),
                MediaClip(
                    id = "t1_c4",
                    title = "Festival Outro",
                    mediaUri = "stock://festival_lights",
                    durationMs = 2800L,
                    speed = 1.0f,
                    filterType = FilterType.SUNSET,
                    samplePosterColor = 0xFF9333EA
                )
            ),
            defaultMusic = stockMusicTracks[0],
            defaultTexts = listOf(
                TextOverlay(
                    id = "t1_txt_1",
                    text = "LEVEL UP 🔥",
                    startMs = 200L,
                    durationMs = 2200L,
                    posYRatio = 0.45f,
                    fontSize = 32f,
                    font = TextFont.IMPACT,
                    fontColor = 0xFFFFFFFF,
                    strokeColor = 0xFF000000,
                    strokeWidth = 3f,
                    animation = TextAnimation.POP
                ),
                TextOverlay(
                    id = "t1_txt_2",
                    text = "Kamlesh Video Editor",
                    startMs = 2500L,
                    durationMs = 3000L,
                    posYRatio = 0.75f,
                    fontSize = 20f,
                    font = TextFont.NEON,
                    fontColor = 0xFF06B6D4,
                    animation = TextAnimation.GLITCH
                )
            )
        ),
        VideoTemplate(
            id = "template_cinematic_vlog",
            title = "Cinematic 4K Travel Vlog",
            category = "YouTube 16:9",
            description = "Letterboxed cinematic film look with smooth slow crossfades and serif typography.",
            aspectRatio = AspectRatio.RATIO_16_9,
            clipCount = 3,
            sampleMusicTitle = "Overture of Titans",
            tags = listOf("Cinematic", "4K", "Landscape", "Travel"),
            thumbnailGradient = listOf(0xFF0F172A, 0xFF0D9488),
            defaultClips = listOf(
                MediaClip(
                    id = "t2_c1",
                    title = "Mountain Drone",
                    mediaUri = "stock://drone_mountains",
                    durationMs = 4000L,
                    speed = 0.8f,
                    filterType = FilterType.CINEMATIC,
                    transitionType = TransitionType.FADE,
                    samplePosterColor = 0xFF0D9488
                ),
                MediaClip(
                    id = "t2_c2",
                    title = "Sunset Waves",
                    mediaUri = "stock://sunset_beach",
                    durationMs = 3800L,
                    speed = 0.8f,
                    filterType = FilterType.SUNSET,
                    transitionType = TransitionType.FADE,
                    samplePosterColor = 0xFFF59E0B
                ),
                MediaClip(
                    id = "t2_c3",
                    title = "Tokyo Lights",
                    mediaUri = "stock://tokyo_vlog",
                    durationMs = 3500L,
                    speed = 1.0f,
                    filterType = FilterType.MOODY,
                    samplePosterColor = 0xFF3B82F6
                )
            ),
            defaultMusic = stockMusicTracks[4],
            defaultTexts = listOf(
                TextOverlay(
                    id = "t2_txt_1",
                    text = "A JOURNEY BEYOND",
                    startMs = 500L,
                    durationMs = 3500L,
                    posYRatio = 0.5f,
                    fontSize = 28f,
                    font = TextFont.SERIF,
                    fontColor = 0xFFF8FAFC,
                    animation = TextAnimation.FADE_IN
                )
            )
        ),
        VideoTemplate(
            id = "template_aesthetic_square",
            title = "Aesthetic Minimalist Square",
            category = "Instagram 1:1",
            description = "Warm vintage vibes with soft transitions and elegant typewriter title animations.",
            aspectRatio = AspectRatio.RATIO_1_1,
            clipCount = 3,
            sampleMusicTitle = "Lo-Fi Midnight Chill",
            tags = listOf("Aesthetic", "Square", "Minimal", "Lo-Fi"),
            thumbnailGradient = listOf(0xFF78350F, 0xFFD97706),
            defaultClips = listOf(
                MediaClip(
                    id = "t3_c1",
                    title = "Artisan Coffee",
                    mediaUri = "stock://coffee_artisan",
                    durationMs = 3000L,
                    speed = 1.0f,
                    filterType = FilterType.VINTAGE,
                    transitionType = TransitionType.BLUR,
                    samplePosterColor = 0xFF854D0E
                ),
                MediaClip(
                    id = "t3_c2",
                    title = "Tokyo Street",
                    mediaUri = "stock://tokyo_vlog",
                    durationMs = 3200L,
                    speed = 0.9f,
                    filterType = FilterType.VINTAGE,
                    transitionType = TransitionType.FADE,
                    samplePosterColor = 0xFF3B82F6
                ),
                MediaClip(
                    id = "t3_c3",
                    title = "Golden Hour Beach",
                    mediaUri = "stock://sunset_beach",
                    durationMs = 3500L,
                    speed = 1.0f,
                    filterType = FilterType.SUNSET,
                    samplePosterColor = 0xFFF59E0B
                )
            ),
            defaultMusic = stockMusicTracks[1],
            defaultTexts = listOf(
                TextOverlay(
                    id = "t3_txt_1",
                    text = "daily moments ✨",
                    startMs = 300L,
                    durationMs = 2800L,
                    posYRatio = 0.5f,
                    fontSize = 22f,
                    font = TextFont.SCRIPT,
                    fontColor = 0xFFFEF3C7,
                    animation = TextAnimation.TYPEWRITER
                )
            )
        ),
        VideoTemplate(
            id = "template_social_promo",
            title = "Dynamic Social Promo 4:5",
            category = "Social Ads 4:5",
            description = "High-converting product and event teaser format optimized for mobile feeds.",
            aspectRatio = AspectRatio.RATIO_4_5,
            clipCount = 3,
            sampleMusicTitle = "Sunny Horizon (Acoustic)",
            tags = listOf("Promo", "4:5", "Commercial", "Modern"),
            thumbnailGradient = listOf(0xFF1E3A8A, 0xFF3B82F6),
            defaultClips = listOf(
                MediaClip(
                    id = "t4_c1",
                    title = "Supercar Speed",
                    mediaUri = "stock://sports_car",
                    durationMs = 2800L,
                    speed = 1.25f,
                    filterType = FilterType.CINEMATIC,
                    transitionType = TransitionType.SLIDE_RIGHT,
                    samplePosterColor = 0xFFDC2626
                ),
                MediaClip(
                    id = "t4_c2",
                    title = "Cyber City",
                    mediaUri = "stock://cyberpunk_city",
                    durationMs = 3000L,
                    speed = 1.0f,
                    filterType = FilterType.CYBERPUNK,
                    transitionType = TransitionType.ZOOM_OUT,
                    samplePosterColor = 0xFF7C3AED
                ),
                MediaClip(
                    id = "t4_c3",
                    title = "Dancer Energy",
                    mediaUri = "stock://dance_neon",
                    durationMs = 3200L,
                    speed = 1.0f,
                    filterType = FilterType.CYBERPUNK,
                    samplePosterColor = 0xFFEC4899
                )
            ),
            defaultMusic = stockMusicTracks[3],
            defaultTexts = listOf(
                TextOverlay(
                    id = "t4_txt_1",
                    text = "COMING SOON",
                    startMs = 200L,
                    durationMs = 2500L,
                    posYRatio = 0.35f,
                    fontSize = 28f,
                    font = TextFont.IMPACT,
                    fontColor = 0xFFFFFFFF,
                    animation = TextAnimation.BOUNCE
                )
            )
        )
    )
}
