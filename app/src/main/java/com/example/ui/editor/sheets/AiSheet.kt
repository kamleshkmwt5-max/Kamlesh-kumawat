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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

@Composable
fun AiSheet(
    isLoading: Boolean,
    statusMessage: String,
    onAutoCaptions: () -> Unit,
    onGenerateVoiceover: (String, String) -> Unit,
    onBeatSync: () -> Unit,
    onAutoMontage: (String) -> Unit,
    onVideoEnhance: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var voiceTopic by remember { mutableStateOf("Epic highlights reel") }
    var voicePersona by remember { mutableStateOf("Energetic Creator") }
    var montagePrompt by remember { mutableStateOf("Tokyo nightlife aesthetic") }

    val personas = listOf("Energetic Creator", "Cinematic Narrator", "Chill Storyteller", "Tech Reviewer")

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
                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = BrandCyan)
                Text(
                    text = "AI Studio Tools (Powered by Gemini)",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
            IconButton(onClick = onClose) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
            }
        }

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(DarkSurfaceElevated, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = BrandCyan, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(statusMessage, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
            return
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 1. AI Auto Captions Card
        AiToolCard(
            title = "Auto-Captions & Subtitles",
            description = "AI listens to audio and generates timed, viral karaoke captions automatically.",
            buttonText = "Generate AI Captions",
            buttonIcon = Icons.Default.Subtitles,
            accentBrush = Brush.horizontalGradient(listOf(BrandCyan, BrandPurple)),
            testTag = "ai_auto_captions_button",
            onClick = onAutoCaptions
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 2. AI Beat Sync Card
        AiToolCard(
            title = "AI Beat-Sync Cuts (128 BPM)",
            description = "Analyzes musical transients and automatically snaps clip transitions to the beat.",
            buttonText = "Apply Beat Sync",
            buttonIcon = Icons.Default.GraphicEq,
            accentBrush = Brush.horizontalGradient(listOf(BrandPink, BrandAmber)),
            testTag = "ai_beat_sync_button",
            onClick = onBeatSync
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 3. AI Voiceover Studio Card
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = DarkSurfaceElevated,
            border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(imageVector = Icons.Default.Mic, contentDescription = null, tint = BrandPurple)
                    Text("AI Voice-Over Generator", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("Synthesizes custom voiceover scripts tailored to your video topic.", color = TextSecondary, fontSize = 11.sp)

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = voiceTopic,
                    onValueChange = { voiceTopic = it },
                    placeholder = { Text("Video topic / script outline...", color = TextMuted) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandPurple,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Persona selection
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    personas.forEach { persona ->
                        val isSelected = voicePersona == persona
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) BrandPurple else DarkSurface,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { voicePersona = persona }
                        ) {
                            Text(
                                text = persona.split(" ").first(),
                                color = if (isSelected) Color.White else TextSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = BrandPurple,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onGenerateVoiceover(voiceTopic, voicePersona) }
                        .testTag("generate_ai_voiceover_button")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Generate AI Voiceover", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 4. AI Auto Montage Card
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = DarkSurfaceElevated,
            border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(imageVector = Icons.Default.MovieCreation, contentDescription = null, tint = BrandCyan)
                    Text("AI Auto Montage Builder", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("Generates an instant cinematic montage from a prompt with synced cuts & music.", color = TextSecondary, fontSize = 11.sp)

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = montagePrompt,
                    onValueChange = { montagePrompt = it },
                    placeholder = { Text("Describe the vibe (e.g. Travel, Gym, Cyberpunk)...", color = TextMuted) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandCyan,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = BrandCyan,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAutoMontage(montagePrompt) }
                        .testTag("ai_montage_submit_button")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Assemble AI Montage", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun AiToolCard(
    title: String,
    description: String,
    buttonText: String,
    buttonIcon: ImageVector,
    accentBrush: Brush,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = DarkSurfaceElevated,
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(description, color = TextSecondary, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(accentBrush, RoundedCornerShape(8.dp))
                    .clickable { onClick() }
                    .padding(vertical = 8.dp)
                    .testTag(testTag),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(imageVector = buttonIcon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Text(buttonText, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}
