package com.example.ui.editor.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MediaClip
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandPink
import com.example.ui.theme.BrandRed
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ClipEditSheet(
    clip: MediaClip?,
    onSplit: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onRotate: () -> Unit,
    onFlipH: () -> Unit,
    onFlipV: () -> Unit,
    onReverseToggle: () -> Unit,
    onFreezeFrame: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onExtractAudio: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (clip == null) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .background(DarkSurface)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Select a video clip on the timeline to edit.", color = TextSecondary)
        }
        return
    }

    var volumeValue by remember(clip.volume) { mutableFloatStateOf(clip.volume) }
    val speedOptions = listOf(0.25f, 0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 4.0f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(DarkSurface)
            .border(1.dp, DarkBorder)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Clip Tools: ${clip.title}",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "Duration: ${"%.1f".format(clip.effectiveDurationMs / 1000f)}s • Speed: ${clip.speed}x",
                    color = BrandCyan,
                    fontSize = 12.sp
                )
            }
            IconButton(onClick = onClose) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Quick Action Chips Row
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                ActionChip(
                    icon = Icons.Default.ContentCut,
                    label = "Split",
                    accent = BrandCyan,
                    testTag = "clip_action_split",
                    onClick = onSplit
                )
            }
            item {
                ActionChip(
                    icon = Icons.Default.RotateRight,
                    label = "Rotate ${clip.rotation}°",
                    accent = Color.White,
                    testTag = "clip_action_rotate",
                    onClick = onRotate
                )
            }
            item {
                ActionChip(
                    icon = Icons.Default.SwapHoriz,
                    label = "Flip H",
                    accent = if (clip.isFlippedH) BrandCyan else Color.White,
                    testTag = "clip_action_flip_h",
                    onClick = onFlipH
                )
            }
            item {
                ActionChip(
                    icon = Icons.Default.Flip,
                    label = "Flip V",
                    accent = if (clip.isFlippedV) BrandCyan else Color.White,
                    testTag = "clip_action_flip_v",
                    onClick = onFlipV
                )
            }
            item {
                ActionChip(
                    icon = Icons.Default.FastForward,
                    label = if (clip.isReversed) "Reversed ◀" else "Reverse",
                    accent = if (clip.isReversed) BrandPink else Color.White,
                    testTag = "clip_action_reverse",
                    onClick = onReverseToggle
                )
            }
            item {
                ActionChip(
                    icon = Icons.Default.AcUnit,
                    label = "Freeze",
                    accent = BrandCyan,
                    testTag = "clip_action_freeze",
                    onClick = onFreezeFrame
                )
            }
            item {
                ActionChip(
                    icon = Icons.Default.GraphicEq,
                    label = "Extract Audio",
                    accent = BrandAmber,
                    testTag = "clip_action_extract_audio",
                    onClick = onExtractAudio
                )
            }
            item {
                ActionChip(
                    icon = Icons.Default.ContentCopy,
                    label = "Duplicate",
                    accent = Color.White,
                    testTag = "clip_action_duplicate",
                    onClick = onDuplicate
                )
            }
            item {
                ActionChip(
                    icon = Icons.Default.Delete,
                    label = "Delete",
                    accent = BrandRed,
                    testTag = "clip_action_delete",
                    onClick = onDelete
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Speed Multiplier Ramping
        Text(
            text = "Speed Ramping (${clip.speed}x)",
            color = TextSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            for (s in speedOptions) {
                val isSelected = clip.speed == s
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) BrandCyan else DarkSurfaceElevated,
                    modifier = Modifier
                        .clickable { onSpeedChange(s) }
                        .padding(horizontal = 2.dp)
                ) {
                    Text(
                        text = "${s}x",
                        color = if (isSelected) Color.Black else Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Volume Slider Control
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(imageVector = Icons.Default.VolumeUp, contentDescription = null, tint = BrandCyan, modifier = Modifier.size(18.dp))
                Text("Clip Audio Volume", color = TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            Text("${(volumeValue * 100).toInt()}%", color = BrandCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        Slider(
            value = volumeValue,
            onValueChange = {
                volumeValue = it
                onVolumeChange(it)
            },
            valueRange = 0f..2f,
            colors = SliderDefaults.colors(
                thumbColor = BrandCyan,
                activeTrackColor = BrandCyan,
                inactiveTrackColor = DarkBorder
            ),
            modifier = Modifier.testTag("clip_volume_slider")
        )
    }
}

@Composable
private fun ActionChip(
    icon: ImageVector,
    label: String,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = DarkSurfaceElevated,
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder),
        modifier = Modifier
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = accent, modifier = Modifier.size(16.dp))
            Text(label, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}
