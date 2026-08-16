package com.example.ui.editor.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AudioTrack
import com.example.data.model.MediaClip
import com.example.data.model.TextOverlay
import com.example.data.model.TransitionType
import com.example.data.model.VideoProject
import com.example.ui.editor.engine.TimelineEngine
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandPink
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TimelineAudioWave
import com.example.ui.theme.TimelinePlayhead
import com.example.ui.theme.TimelineTextTrack
import com.example.ui.theme.TimelineTrackBg

@Composable
fun TimelineTrackView(
    project: VideoProject,
    currentPositionMs: Long,
    onSeek: (Long) -> Unit,
    selectedClipId: String?,
    onSelectClip: (String) -> Unit,
    selectedTextId: String?,
    onSelectText: (String) -> Unit,
    onOpenTransitionPicker: (String) -> Unit,
    onAddMediaClick: () -> Unit,
    onSplitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Zoom factor: pixels per second (dp)
    var pxPerSec by remember { mutableFloatStateOf(60f) }
    val totalDurationMs = project.totalDurationMs
    val totalWidthDp = ((totalDurationMs / 1000f) * pxPerSec).dp + 240.dp

    val scrollState = rememberScrollState()

    // Auto-scroll timeline to keep playhead in view when playing
    LaunchedEffect(currentPositionMs) {
        val currentPlayheadPx = (currentPositionMs / 1000f) * pxPerSec * 2.5f
        if (!scrollState.isScrollInProgress) {
            val targetScroll = (currentPlayheadPx - 300).toInt().coerceAtLeast(0)
            if (kotlin.math.abs(scrollState.value - targetScroll) > 400) {
                scrollState.animateScrollTo(targetScroll)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(DarkSurface)
            .border(width = 1.dp, color = DarkBorder)
    ) {
        // Timecode & Quick Action Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = TimelineEngine.formatTimecode(currentPositionMs),
                    color = BrandCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = " / ${TimelineEngine.formatTimecode(totalDurationMs)}",
                    color = TextMuted,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Split at playhead quick shortcut button
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DarkSurfaceElevated,
                    modifier = Modifier
                        .clickable { onSplitClick() }
                        .testTag("timeline_split_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCut,
                            contentDescription = "Split",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text("Split", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Add Media (+)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BrandCyan.copy(alpha = 0.15f),
                    modifier = Modifier
                        .clickable { onAddMediaClick() }
                        .testTag("timeline_add_media_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Media",
                            tint = BrandCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Text("Add Clip", color = BrandCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Timeline Scrollable Canvas Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .background(TimelineTrackBg)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .horizontalScroll(scrollState)
            ) {
                Box(modifier = Modifier.width(totalWidthDp).fillMaxHeight()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 32.dp, end = 32.dp)
                    ) {
                        // 1. Timecode Ruler (Top)
                        TimecodeRuler(
                            totalDurationMs = totalDurationMs,
                            pxPerSec = pxPerSec,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(22.dp)
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        // 2. Text Overlays Track (Top layer)
                        if (project.textOverlays.isNotEmpty()) {
                            TextOverlayTrack(
                                textOverlays = project.textOverlays,
                                selectedTextId = selectedTextId,
                                pxPerSec = pxPerSec,
                                onSelectText = onSelectText,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(24.dp)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                        }

                        // 3. Primary Video Clip Track (Main layer)
                        PrimaryVideoTrack(
                            clips = project.clips,
                            selectedClipId = selectedClipId,
                            pxPerSec = pxPerSec,
                            onSelectClip = onSelectClip,
                            onOpenTransition = onOpenTransitionPicker,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // 4. Audio & Music Track (Bottom layer)
                        if (project.audioTracks.isNotEmpty()) {
                            AudioTracksView(
                                audioTracks = project.audioTracks,
                                pxPerSec = pxPerSec,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(34.dp)
                            )
                        }
                    }

                    // Scrub detector overlay on ruler
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(totalDurationMs, pxPerSec) {
                                detectDragGestures { change, _ ->
                                    change.consume()
                                    val xOffset = change.position.x - 32.dp.toPx()
                                    val seconds = (xOffset / pxPerSec).coerceAtLeast(0f)
                                    val targetMs = (seconds * 1000f).toLong().coerceIn(0L, totalDurationMs)
                                    onSeek(targetMs)
                                }
                            }
                    )

                    // Moving Playhead Indicator Needle
                    val playheadOffsetDp = 32.dp + ((currentPositionMs / 1000f) * pxPerSec).dp
                    PlayheadNeedle(
                        modifier = Modifier
                            .offset(x = playheadOffsetDp)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun TimecodeRuler(
    totalDurationMs: Long,
    pxPerSec: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val totalSecs = (totalDurationMs / 1000L).toInt() + 1
        for (sec in 0..totalSecs) {
            val x = sec * pxPerSec
            // Major second mark
            drawLine(
                color = Color.White.copy(alpha = 0.4f),
                start = Offset(x, size.height),
                end = Offset(x, size.height * 0.4f),
                strokeWidth = 1.5f
            )

            // Sub-second half marks
            val halfX = x + (pxPerSec / 2f)
            drawLine(
                color = Color.White.copy(alpha = 0.2f),
                start = Offset(halfX, size.height),
                end = Offset(halfX, size.height * 0.7f),
                strokeWidth = 1f
            )
        }
    }
}

@Composable
private fun PrimaryVideoTrack(
    clips: List<MediaClip>,
    selectedClipId: String?,
    pxPerSec: Float,
    onSelectClip: (String) -> Unit,
    onOpenTransition: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in clips.indices) {
            val clip = clips[i]
            val durationSec = clip.effectiveDurationMs / 1000f
            val clipWidthDp = (durationSec * pxPerSec).dp.coerceAtLeast(48.dp)
            val isSelected = clip.id == selectedClipId

            // Video Clip Segment Card
            Box(
                modifier = Modifier
                    .width(clipWidthDp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(clip.samplePosterColor))
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) BrandCyan else Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .clickable { onSelectClip(clip.id) }
                    .padding(4.dp)
            ) {
                // Filmstrip simulated frames pattern inside clip
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    val frameCount = (clipWidthDp.value / 32).toInt().coerceAtLeast(1)
                    for (f in 0 until frameCount) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(Color.Black.copy(alpha = 0.25f), RoundedCornerShape(2.dp))
                        )
                    }
                }

                // Clip Metadata Info overlay
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(2.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = clip.title,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (clip.speed != 1.0f) {
                            Surface(
                                shape = RoundedCornerShape(3.dp),
                                color = Color.Black.copy(alpha = 0.6f)
                            ) {
                                Text(
                                    text = "${clip.speed}x",
                                    color = BrandAmber,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 3.dp)
                                )
                            }
                        }

                        Text(
                            text = "${"%.1f".format(clip.effectiveDurationMs / 1000f)}s",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Selected Trim Handles (Left and Right)
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .width(6.dp)
                            .fillMaxHeight()
                            .background(Color.White, RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp))
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .width(6.dp)
                            .fillMaxHeight()
                            .background(Color.White, RoundedCornerShape(topEnd = 6.dp, bottomEnd = 6.dp))
                    )
                }
            }

            // Transition Cut Button Node between clips
            if (i < clips.size - 1) {
                val hasTransition = clip.transitionType != TransitionType.NONE
                Surface(
                    shape = CircleShape,
                    color = if (hasTransition) BrandPink else DarkSurfaceElevated,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onOpenTransition(clip.id) }
                        .shadow(2.dp, CircleShape),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (hasTransition) "✦" else "＋",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TextOverlayTrack(
    textOverlays: List<TextOverlay>,
    selectedTextId: String?,
    pxPerSec: Float,
    onSelectText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        for (overlay in textOverlays) {
            val startSec = overlay.startMs / 1000f
            val durSec = overlay.durationMs / 1000f
            val startDp = (startSec * pxPerSec).dp
            val widthDp = (durSec * pxPerSec).dp.coerceAtLeast(36.dp)
            val isSelected = overlay.id == selectedTextId

            Box(
                modifier = Modifier
                    .offset(x = startDp)
                    .width(widthDp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(TimelineTextTrack)
                    .border(
                        width = if (isSelected) 1.5.dp else 0.5.dp,
                        color = if (isSelected) Color.White else Color.Black.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(4.dp)
                    )
                    .clickable { onSelectText(overlay.id) }
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.TextFields,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = overlay.text,
                        color = Color.Black,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun AudioTracksView(
    audioTracks: List<AudioTrack>,
    pxPerSec: Float,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        for (audio in audioTracks) {
            val startSec = audio.startMs / 1000f
            val durSec = audio.durationMs / 1000f
            val startDp = (startSec * pxPerSec).dp
            val widthDp = (durSec * pxPerSec).dp.coerceAtLeast(40.dp)

            Box(
                modifier = Modifier
                    .offset(x = startDp)
                    .width(widthDp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (audio.isVoiceover) BrandPurple else TimelineAudioWave)
                    .border(0.5.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (audio.isVoiceover) Icons.Default.Mic else Icons.Default.Audiotrack,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = audio.title,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Simulated Audio Waveform Bars
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(1.5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val heights = audio.audioWaveform.ifEmpty { listOf(0.4f, 0.8f, 0.6f, 0.9f, 0.5f, 0.7f, 0.3f) }
                        for (h in heights) {
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .height((18 * h).dp)
                                    .background(Color.White.copy(alpha = 0.8f), RoundedCornerShape(1.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayheadNeedle(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.width(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Glowing Needle Head Cap
        Box(
            modifier = Modifier
                .size(10.dp, 8.dp)
                .background(
                    TimelinePlayhead,
                    RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp)
                )
                .shadow(4.dp)
        )
        // Vertical Needle Line
        Box(
            modifier = Modifier
                .width(2.dp)
                .fillMaxHeight()
                .background(TimelinePlayhead)
        )
    }
}
