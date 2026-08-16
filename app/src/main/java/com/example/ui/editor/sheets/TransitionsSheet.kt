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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MediaClip
import com.example.data.model.TransitionType
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandPink
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun TransitionsSheet(
    clip: MediaClip?,
    onSelectTransition: (TransitionType, Long) -> Unit,
    onApplyToAll: (TransitionType, Long) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var durationMs by remember(clip?.transitionDurationMs) {
        mutableFloatStateOf((clip?.transitionDurationMs ?: 500L).toFloat())
    }
    val currentType = clip?.transitionType ?: TransitionType.NONE

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(DarkSurface)
            .border(1.dp, DarkBorder)
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Transitions & Cut Effects",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            IconButton(onClick = onClose) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
            }
        }

        // Apply All Shortcut
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = DarkSurfaceElevated,
            border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onApplyToAll(currentType, durationMs.toLong()) }
                .testTag("apply_transitions_to_all_button")
        ) {
            Row(
                modifier = Modifier.padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.DoneAll, contentDescription = null, tint = BrandPink, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Apply Transition to All Cuts", color = TextPrimary, fontWeight = FontWeight.Medium, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Transition duration slider
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Transition Speed", color = TextSecondary, fontSize = 12.sp)
            Text("${(durationMs / 1000f)}s", color = BrandPink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        Slider(
            value = durationMs,
            onValueChange = {
                durationMs = it
                if (clip != null) onSelectTransition(currentType, it.toLong())
            },
            valueRange = 200f..1500f,
            colors = SliderDefaults.colors(thumbColor = BrandPink, activeTrackColor = BrandPink)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Grid of Transitions
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            items(TransitionType.values()) { trans ->
                val isSelected = currentType == trans
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) BrandPink.copy(alpha = 0.2f) else DarkSurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) BrandPink else DarkBorder
                    ),
                    modifier = Modifier
                        .clickable { onSelectTransition(trans, durationMs.toLong()) }
                        .testTag("transition_${trans.name}")
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = getTransitionIcon(trans),
                            fontSize = 18.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = trans.label,
                            color = if (isSelected) Color.White else TextSecondary,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

private fun getTransitionIcon(type: TransitionType): String {
    return when (type) {
        TransitionType.NONE -> "✕"
        TransitionType.FADE -> "🌫️"
        TransitionType.FADE_BLACK -> "🌑"
        TransitionType.SLIDE_LEFT -> "⬅️"
        TransitionType.SLIDE_RIGHT -> "➡️"
        TransitionType.ZOOM_IN -> "🔍"
        TransitionType.ZOOM_OUT -> "🔎"
        TransitionType.SPIN -> "🔄"
        TransitionType.BLUR -> "💫"
        TransitionType.GLITCH -> "⚡"
        TransitionType.WIPE -> "📐"
    }
}
