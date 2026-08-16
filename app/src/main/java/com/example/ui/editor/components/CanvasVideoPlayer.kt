package com.example.ui.editor.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AspectRatio
import com.example.data.model.FilterType
import com.example.data.model.MediaClip
import com.example.data.model.TextAnimation
import com.example.data.model.TextFont
import com.example.data.model.TextOverlay
import com.example.data.model.TransitionType
import com.example.data.model.VideoProject
import com.example.ui.editor.engine.ActiveFrameState
import com.example.ui.editor.engine.TimelineEngine
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandPink
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun CanvasVideoPlayer(
    project: VideoProject,
    currentPositionMs: Long,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit,
    selectedTextId: String?,
    onSelectText: (String?) -> Unit,
    onUpdateTextPosition: (TextOverlay, Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val frameState = remember(project, currentPositionMs) {
        TimelineEngine.evaluateFrame(project, currentPositionMs)
    }

    val aspect = project.aspectRatio
    val ratioValue = aspect.widthRatio / aspect.heightRatio

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentAlignment = Alignment.Center
    ) {
        // Aspect Ratio Box Frame
        BoxWithConstraints(
            modifier = Modifier
                .padding(8.dp)
                .aspectRatio(ratioValue, matchHeightConstraintsFirst = true)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(project.canvasBgColor))
                .border(1.dp, Color(0xFF2A303F), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            val canvasWidth = constraints.maxWidth.toFloat()
            val canvasHeight = constraints.maxHeight.toFloat()

            // 1. Render Video Frame Canvas & Transition Compositor
            VideoCompositorCanvas(
                frameState = frameState,
                aspectRatio = aspect,
                modifier = Modifier.fillMaxSize()
            )

            // 2. Render Draggable/Animated Text Overlays
            for ((overlay, animProgress) in frameState.activeTexts) {
                TextOverlayView(
                    overlay = overlay,
                    animProgress = animProgress,
                    isSelected = overlay.id == selectedTextId,
                    canvasWidth = canvasWidth,
                    canvasHeight = canvasHeight,
                    onSelect = { onSelectText(overlay.id) },
                    onPositionChange = { newX, newY ->
                        onUpdateTextPosition(overlay, newX, newY)
                    }
                )
            }

            // 3. Render AI Karaoke Subtitles
            if (frameState.activeSubtitle != null) {
                val sub = frameState.activeSubtitle
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 24.dp, start = 16.dp, end = 16.dp)
                        .background(
                            Color(0xCC0F1115),
                            RoundedCornerShape(8.dp)
                        )
                        .border(1.dp, BrandCyan.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = sub.text,
                        color = Color(0xFFFACC15),
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp,
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            shadow = Shadow(
                                color = Color.Black,
                                offset = Offset(2f, 2f),
                                blurRadius = 4f
                            )
                        )
                    )
                }
            }

            // Aspect Ratio Badge & Safe Zone Watermark
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .background(Color(0x99000000), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${aspect.label} • ${project.resolution}",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // Play / Pause center tap overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onTogglePlay() },
                contentAlignment = Alignment.Center
            ) {
                if (!isPlaying) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0x99000000),
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Play",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoCompositorCanvas(
    frameState: ActiveFrameState,
    aspectRatio: AspectRatio,
    modifier: Modifier = Modifier
) {
    val clip = frameState.currentClip ?: return
    val nextClip = frameState.nextClip
    val transProgress = frameState.transitionProgress
    val transType = frameState.activeTransition
    val localProgress = frameState.clipLocalProgress

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Calculate clip transform parameters
        val rotation = if (clip.isReversed) -clip.rotation.toFloat() else clip.rotation.toFloat()
        val scaleX = if (clip.isFlippedH) -1f else 1f
        val scaleY = if (clip.isFlippedV) -1f else 1f

        // Draw primary clip
        drawClipFrame(
            clip = clip,
            localProgress = localProgress,
            w = w,
            h = h,
            rotation = rotation,
            scaleX = scaleX,
            scaleY = scaleY,
            alpha = if (transType == TransitionType.FADE) 1f - transProgress else 1f
        )

        // If in transition, composite secondary clip with transition effect
        if (nextClip != null && transProgress > 0f) {
            when (transType) {
                TransitionType.FADE -> {
                    drawClipFrame(
                        clip = nextClip,
                        localProgress = transProgress,
                        w = w,
                        h = h,
                        rotation = nextClip.rotation.toFloat(),
                        scaleX = 1f,
                        scaleY = 1f,
                        alpha = transProgress
                    )
                }
                TransitionType.FADE_BLACK -> {
                    val fadeVal = if (transProgress < 0.5f) transProgress * 2f else (1f - transProgress) * 2f
                    drawRect(Color.Black.copy(alpha = fadeVal.coerceIn(0f, 1f)))
                    if (transProgress >= 0.5f) {
                        drawClipFrame(
                            clip = nextClip,
                            localProgress = transProgress,
                            w = w,
                            h = h,
                            rotation = nextClip.rotation.toFloat(),
                            scaleX = 1f,
                            scaleY = 1f,
                            alpha = (transProgress - 0.5f) * 2f
                        )
                    }
                }
                TransitionType.SLIDE_LEFT -> {
                    val offsetNext = (1f - transProgress) * w
                    drawClipFrame(
                        clip = nextClip,
                        localProgress = transProgress,
                        w = w,
                        h = h,
                        rotation = nextClip.rotation.toFloat(),
                        scaleX = 1f,
                        scaleY = 1f,
                        offsetX = offsetNext
                    )
                }
                TransitionType.SLIDE_RIGHT -> {
                    val offsetNext = -(1f - transProgress) * w
                    drawClipFrame(
                        clip = nextClip,
                        localProgress = transProgress,
                        w = w,
                        h = h,
                        rotation = nextClip.rotation.toFloat(),
                        scaleX = 1f,
                        scaleY = 1f,
                        offsetX = offsetNext
                    )
                }
                TransitionType.ZOOM_IN -> {
                    val scaleNext = 0.5f + (0.5f * transProgress)
                    drawClipFrame(
                        clip = nextClip,
                        localProgress = transProgress,
                        w = w,
                        h = h,
                        rotation = nextClip.rotation.toFloat(),
                        scaleX = scaleNext,
                        scaleY = scaleNext,
                        alpha = transProgress
                    )
                }
                TransitionType.ZOOM_OUT -> {
                    val scaleNext = 1.5f - (0.5f * transProgress)
                    drawClipFrame(
                        clip = nextClip,
                        localProgress = transProgress,
                        w = w,
                        h = h,
                        rotation = nextClip.rotation.toFloat(),
                        scaleX = scaleNext,
                        scaleY = scaleNext,
                        alpha = transProgress
                    )
                }
                TransitionType.SPIN -> {
                    val spinAngle = transProgress * 360f
                    drawClipFrame(
                        clip = nextClip,
                        localProgress = transProgress,
                        w = w,
                        h = h,
                        rotation = spinAngle,
                        scaleX = transProgress,
                        scaleY = transProgress,
                        alpha = transProgress
                    )
                }
                TransitionType.BLUR, TransitionType.GLITCH -> {
                    // Visual chromatic shift overlay
                    drawClipFrame(
                        clip = nextClip,
                        localProgress = transProgress,
                        w = w,
                        h = h,
                        rotation = nextClip.rotation.toFloat(),
                        scaleX = 1f,
                        scaleY = 1f,
                        alpha = transProgress
                    )
                    val glitchAlpha = (sin(transProgress * 20.0).toFloat() * 0.3f + 0.3f).coerceIn(0f, 0.5f)
                    drawRect(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Cyan.copy(alpha = glitchAlpha), Color.Magenta.copy(alpha = glitchAlpha))
                        ),
                        blendMode = BlendMode.Screen
                    )
                }
                TransitionType.WIPE -> {
                    val clipWidth = transProgress * w
                    val path = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(clipWidth, 0f)
                        lineTo(clipWidth, h)
                        lineTo(0f, h)
                        close()
                    }
                    clipPath(path) {
                        drawClipFrame(
                            clip = nextClip,
                            localProgress = transProgress,
                            w = w,
                            h = h,
                            rotation = nextClip.rotation.toFloat(),
                            scaleX = 1f,
                            scaleY = 1f,
                            alpha = 1f
                        )
                    }
                }
                else -> {}
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawClipFrame(
    clip: MediaClip,
    localProgress: Float,
    w: Float,
    h: Float,
    rotation: Float = 0f,
    scaleX: Float = 1f,
    scaleY: Float = 1f,
    offsetX: Float = 0f,
    alpha: Float = 1f
) {
    val baseColor = Color(clip.samplePosterColor)

    // Dynamic gradient shifts simulating live video playback motion
    val motionShift = (localProgress * 100f) % w
    val color1 = baseColor
    val color2 = when (clip.filterType) {
        FilterType.CYBERPUNK -> Color(0xFF06B6D4)
        FilterType.SUNSET -> Color(0xFFF59E0B)
        FilterType.VINTAGE -> Color(0xFF78350F)
        FilterType.CINEMATIC -> Color(0xFF0F172A)
        FilterType.BLACK_WHITE -> Color(0xFF333333)
        FilterType.MOODY -> Color(0xFF1E1B4B)
        FilterType.RETRO_VHS -> Color(0xFFBE185D)
        FilterType.ORIGINAL -> Color(0xFF1E293B)
    }

    val brush = Brush.linearGradient(
        colors = listOf(color1, color2, color1.copy(alpha = 0.8f)),
        start = Offset(offsetX + motionShift, 0f),
        end = Offset(offsetX + w + motionShift, h)
    )

    rotate(rotation, pivot = Offset(w / 2, h / 2)) {
        scale(scaleX, scaleY, pivot = Offset(w / 2, h / 2)) {
            // Draw background video canvas
            drawRect(
                brush = brush,
                topLeft = Offset(offsetX, 0f),
                size = Size(w, h),
                alpha = alpha
            )

            // Draw procedural video scenery elements (grid / horizon / shapes)
            drawCircle(
                color = Color.White.copy(alpha = 0.15f * alpha),
                radius = (w / 3f) * (0.8f + (sin(localProgress * 3.14).toFloat() * 0.1f)),
                center = Offset(offsetX + (w / 2f), h * 0.45f)
            )

            // Cinematic scanlines / texture
            for (lineY in 0..h.toInt() step 24) {
                drawLine(
                    color = Color.Black.copy(alpha = 0.08f * alpha),
                    start = Offset(offsetX, lineY.toFloat()),
                    end = Offset(offsetX + w, lineY.toFloat()),
                    strokeWidth = 1f
                )
            }

            // Freeze Frame Indicator
            if (clip.isFreezeFrame) {
                drawRect(
                    color = Color.Cyan.copy(alpha = 0.2f * alpha),
                    topLeft = Offset(offsetX, 0f),
                    size = Size(w, h)
                )
            }

            // Manual Brightness / Contrast Overlay
            if (clip.brightness != 0f) {
                val bAlpha = (clip.brightness).coerceIn(-0.5f, 0.5f)
                if (bAlpha > 0) {
                    drawRect(Color.White.copy(alpha = bAlpha * alpha), topLeft = Offset(offsetX, 0f), size = Size(w, h))
                } else {
                    drawRect(Color.Black.copy(alpha = -bAlpha * alpha), topLeft = Offset(offsetX, 0f), size = Size(w, h))
                }
            }

            // Vignette effect
            if (clip.vignette > 0f) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = clip.vignette * alpha)),
                        center = Offset(offsetX + w / 2, h / 2),
                        radius = (w + h) / 3
                    ),
                    topLeft = Offset(offsetX, 0f),
                    size = Size(w, h)
                )
            }
        }
    }
}

@Composable
private fun TextOverlayView(
    overlay: TextOverlay,
    animProgress: Float,
    isSelected: Boolean,
    canvasWidth: Float,
    canvasHeight: Float,
    onSelect: () -> Unit,
    onPositionChange: (Float, Float) -> Unit
) {
    var posXRatio by remember(overlay.posXRatio) { mutableFloatStateOf(overlay.posXRatio) }
    var posYRatio by remember(overlay.posYRatio) { mutableFloatStateOf(overlay.posYRatio) }

    val fontFamily = when (overlay.font) {
        TextFont.SANS -> FontFamily.SansSerif
        TextFont.SERIF -> FontFamily.Serif
        TextFont.MONO -> FontFamily.Monospace
        TextFont.IMPACT -> FontFamily.SansSerif
        TextFont.NEON -> FontFamily.Cursive
        TextFont.SCRIPT -> FontFamily.Cursive
    }

    val animScale = when (overlay.animation) {
        TextAnimation.POP -> if (animProgress < 0.2f) (animProgress / 0.2f) * 1.2f else 1.0f
        TextAnimation.BOUNCE -> if (animProgress < 0.3f) (1f + (sin(animProgress * 10f) * 0.25f)) else 1.0f
        else -> 1.0f
    }

    val animAlpha = when (overlay.animation) {
        TextAnimation.FADE_IN -> (animProgress / 0.25f).coerceIn(0f, 1f)
        else -> 1.0f
    }

    val displayText = when (overlay.animation) {
        TextAnimation.TYPEWRITER -> {
            val charCount = (overlay.text.length * (animProgress / 0.4f).coerceIn(0f, 1f)).toInt()
            overlay.text.take(charCount)
        }
        else -> overlay.text
    }

    val currentX = posXRatio * canvasWidth
    val currentY = posYRatio * canvasHeight

    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    x = (currentX - (canvasWidth * 0.25f)).toInt().coerceIn(0, (canvasWidth * 0.6f).toInt()),
                    y = (currentY - 20).toInt().coerceIn(0, (canvasHeight * 0.85f).toInt())
                )
            }
            .scale(animScale)
            .pointerInput(overlay.id) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    val newXRatio = (posXRatio + (dragAmount.x / canvasWidth)).coerceIn(0.1f, 0.9f)
                    val newYRatio = (posYRatio + (dragAmount.y / canvasHeight)).coerceIn(0.1f, 0.9f)
                    posXRatio = newXRatio
                    posYRatio = newYRatio
                    onPositionChange(newXRatio, newYRatio)
                }
            }
            .clickable { onSelect() }
            .then(
                if (isSelected) {
                    Modifier
                        .border(1.5.dp, BrandCyan, RoundedCornerShape(4.dp))
                        .padding(4.dp)
                } else Modifier.padding(4.dp)
            )
            .background(Color(overlay.bgColor), RoundedCornerShape(4.dp))
    ) {
        Text(
            text = displayText,
            fontSize = overlay.fontSize.sp,
            fontFamily = fontFamily,
            fontWeight = if (overlay.isBold) FontWeight.Black else FontWeight.Normal,
            fontStyle = if (overlay.isItalic) FontStyle.Italic else FontStyle.Normal,
            color = Color(overlay.fontColor).copy(alpha = animAlpha),
            textAlign = TextAlign.Center,
            style = TextStyle(
                shadow = Shadow(
                    color = Color(overlay.strokeColor),
                    offset = Offset(overlay.strokeWidth, overlay.strokeWidth),
                    blurRadius = 3f
                )
            )
        )
    }
}
