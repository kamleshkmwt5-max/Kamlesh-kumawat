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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FilterType
import com.example.data.model.MediaClip
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandPink
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun FiltersSheet(
    clip: MediaClip?,
    onSelectFilter: (FilterType) -> Unit,
    onApplyToAll: (FilterType) -> Unit,
    onAdjustParams: (Float, Float, Float, Float, Float, Float) -> Unit,
    onAiEnhance: () -> Unit,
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
            Text("Select a clip to apply cinematic filters & color grading.", color = TextSecondary)
        }
        return
    }

    var brightness by remember(clip.brightness) { mutableFloatStateOf(clip.brightness) }
    var contrast by remember(clip.contrast) { mutableFloatStateOf(clip.contrast) }
    var saturation by remember(clip.saturation) { mutableFloatStateOf(clip.saturation) }
    var temperature by remember(clip.temperature) { mutableFloatStateOf(clip.temperature) }
    var vignette by remember(clip.vignette) { mutableFloatStateOf(clip.vignette) }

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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Cinematic Filters & Color Grading",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
            IconButton(onClick = onClose) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
            }
        }

        // AI 1-Tap Auto Enhance Button & Apply All
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = BrandPurple,
                modifier = Modifier
                    .weight(1f)
                    .clickable { onAiEnhance() }
                    .testTag("ai_enhance_clip_button")
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AI Auto Color HDR", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = DarkSurfaceElevated,
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder),
                modifier = Modifier
                    .weight(1f)
                    .clickable { onApplyToAll(clip.filterType) }
                    .testTag("apply_filter_to_all_button")
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.DoneAll, contentDescription = null, tint = BrandCyan, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Apply to All Clips", color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Preset Filter Cards
        Text("Preset Styles", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(FilterType.values()) { filter ->
                val isSelected = clip.filterType == filter
                val gradientColors = when (filter) {
                    FilterType.ORIGINAL -> listOf(Color(0xFF334155), Color(0xFF1E293B))
                    FilterType.CINEMATIC -> listOf(Color(0xFF0F766E), Color(0xFF0F172A))
                    FilterType.CYBERPUNK -> listOf(Color(0xFF7C3AED), Color(0xFF06B6D4))
                    FilterType.VINTAGE -> listOf(Color(0xFFB45309), Color(0xFF78350F))
                    FilterType.BLACK_WHITE -> listOf(Color(0xFF525252), Color(0xFF171717))
                    FilterType.SUNSET -> listOf(Color(0xFFF97316), Color(0xFFEA580C))
                    FilterType.MOODY -> listOf(Color(0xFF312E81), Color(0xFF1E1B4B))
                    FilterType.RETRO_VHS -> listOf(Color(0xFFDB2777), Color(0xFF9D174D))
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onSelectFilter(filter) }
                        .testTag("filter_preset_${filter.name}")
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .size(60.dp, 60.dp)
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) BrandCyan else DarkBorder,
                                shape = RoundedCornerShape(10.dp)
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Brush.linearGradient(gradientColors)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                filter.label.take(3).uppercase(),
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = filter.label,
                        color = if (isSelected) BrandCyan else TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Manual Tuning Sliders
        Text("Manual Color Adjustments", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(6.dp))

        // Brightness
        AdjustmentSlider(
            label = "Brightness",
            value = brightness,
            valueRange = -0.5f..0.5f,
            displayValue = "${(brightness * 100).toInt()}%",
            onValueChange = {
                brightness = it
                onAdjustParams(brightness, contrast, saturation, 0f, temperature, vignette)
            }
        )

        // Contrast
        AdjustmentSlider(
            label = "Contrast",
            value = contrast,
            valueRange = 0.5f..2.0f,
            displayValue = "${"%.1f".format(contrast)}x",
            onValueChange = {
                contrast = it
                onAdjustParams(brightness, contrast, saturation, 0f, temperature, vignette)
            }
        )

        // Saturation
        AdjustmentSlider(
            label = "Saturation",
            value = saturation,
            valueRange = 0.0f..2.0f,
            displayValue = "${(saturation * 100).toInt()}%",
            onValueChange = {
                saturation = it
                onAdjustParams(brightness, contrast, saturation, 0f, temperature, vignette)
            }
        )

        // Vignette
        AdjustmentSlider(
            label = "Vignette Glow",
            value = vignette,
            valueRange = 0.0f..1.0f,
            displayValue = "${(vignette * 100).toInt()}%",
            onValueChange = {
                vignette = it
                onAdjustParams(brightness, contrast, saturation, 0f, temperature, vignette)
            }
        )
    }
}

@Composable
private fun AdjustmentSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    displayValue: String,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = TextPrimary, fontSize = 11.sp)
            Text(displayValue, color = BrandCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(thumbColor = BrandCyan, activeTrackColor = BrandCyan),
            modifier = Modifier.height(28.dp)
        )
    }
}
