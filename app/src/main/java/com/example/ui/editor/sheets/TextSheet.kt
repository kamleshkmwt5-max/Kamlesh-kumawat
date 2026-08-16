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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TextAnimation
import com.example.data.model.TextFont
import com.example.data.model.TextOverlay
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandPink
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.BrandRed
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun TextSheet(
    activeOverlay: TextOverlay?,
    onAddText: (String) -> Unit,
    onUpdateText: (TextOverlay) -> Unit,
    onDeleteText: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var newTextInput by remember { mutableStateOf("") }

    val colorPalette = listOf(
        0xFFFFFFFF to "White",
        0xFFFACC15 to "Yellow",
        0xFF06B6D4 to "Cyan",
        0xFFEC4899 to "Pink",
        0xFFF97316 to "Orange",
        0xFF10B981 to "Green",
        0xFF000000 to "Black"
    )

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
            Text(
                text = if (activeOverlay != null) "Edit Text Overlay" else "Add Text & Titles",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            IconButton(onClick = onClose) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
            }
        }

        // Add new text input row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = if (activeOverlay != null) activeOverlay.text else newTextInput,
                onValueChange = {
                    if (activeOverlay != null) {
                        onUpdateText(activeOverlay.copy(text = it))
                    } else {
                        newTextInput = it
                    }
                },
                placeholder = { Text("Enter your text title...", color = TextMuted) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandCyan,
                    unfocusedBorderColor = DarkBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = DarkSurfaceElevated,
                    unfocusedContainerColor = DarkSurfaceElevated
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("text_input_field")
            )

            if (activeOverlay == null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BrandCyan,
                    modifier = Modifier
                        .clickable {
                            if (newTextInput.isNotBlank()) {
                                onAddText(newTextInput)
                                newTextInput = ""
                            }
                        }
                        .testTag("add_text_submit_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = Color.Black)
                        Text("Add", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            } else {
                IconButton(
                    onClick = { onDeleteText(activeOverlay.id) },
                    modifier = Modifier.testTag("delete_text_button")
                ) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = BrandRed)
                }
            }
        }

        if (activeOverlay != null) {
            Spacer(modifier = Modifier.height(14.dp))

            // Font Selector
            Text("Font Typography", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TextFont.values()) { font ->
                    val isSelected = activeOverlay.font == font
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) BrandCyan else DarkSurfaceElevated,
                        modifier = Modifier.clickable { onUpdateText(activeOverlay.copy(font = font)) }
                    ) {
                        Text(
                            text = font.label,
                            color = if (isSelected) Color.Black else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Animation Presets
            Text("Text Animation", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TextAnimation.values()) { anim ->
                    val isSelected = activeOverlay.animation == anim
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) BrandPink else DarkSurfaceElevated,
                        modifier = Modifier.clickable { onUpdateText(activeOverlay.copy(animation = anim)) }
                    ) {
                        Text(
                            text = anim.label,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Color Palette
            Text("Text Color", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(colorPalette) { (colorLong, name) ->
                    val isSelected = activeOverlay.fontColor == colorLong
                    Surface(
                        shape = CircleShape,
                        color = Color(colorLong),
                        border = androidx.compose.foundation.BorderStroke(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) BrandCyan else Color.Gray
                        ),
                        modifier = Modifier
                            .size(32.dp)
                            .clickable { onUpdateText(activeOverlay.copy(fontColor = colorLong)) }
                    ) {}
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Font Size Slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Font Size: ${activeOverlay.fontSize.toInt()}sp", color = TextSecondary, fontSize = 12.sp)
            }
            Slider(
                value = activeOverlay.fontSize,
                onValueChange = { onUpdateText(activeOverlay.copy(fontSize = it)) },
                valueRange = 16f..48f,
                colors = SliderDefaults.colors(thumbColor = BrandCyan, activeTrackColor = BrandCyan)
            )
        }
    }
}
