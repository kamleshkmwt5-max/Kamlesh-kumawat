package com.example.ui.editor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Filter
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Redo
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Transform
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.editor.components.CanvasVideoPlayer
import com.example.ui.editor.components.TimelineTrackView
import com.example.ui.editor.dialogs.ExportDialog
import com.example.ui.editor.sheets.AiSheet
import com.example.ui.editor.sheets.AudioSheet
import com.example.ui.editor.sheets.CanvasSheet
import com.example.ui.editor.sheets.ClipEditSheet
import com.example.ui.editor.sheets.FiltersSheet
import com.example.ui.editor.sheets.TextSheet
import com.example.ui.editor.sheets.TransitionsSheet
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandCyanDark
import com.example.ui.theme.BrandPink
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

data class ToolBarItem(
    val tab: EditorToolTab,
    val title: String,
    val icon: ImageVector,
    val isAi: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    onNavigateToMediaPicker: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val project by viewModel.project.collectAsState()
    val currentPositionMs by viewModel.currentPositionMs.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val activeToolTab by viewModel.activeToolTab.collectAsState()
    val selectedClipId by viewModel.selectedClipId.collectAsState()
    val selectedTextId by viewModel.selectedTextId.collectAsState()
    val canUndo by viewModel.canUndo.collectAsState()
    val canRedo by viewModel.canRedo.collectAsState()

    val isExporting by viewModel.isExporting.collectAsState()
    val exportProgress by viewModel.exportProgress.collectAsState()
    val exportStage by viewModel.exportStage.collectAsState()
    val exportCompleted by viewModel.exportCompleted.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()
    val aiStatusMessage by viewModel.aiStatusMessage.collectAsState()

    val activeClip = project.clips.find { it.id == selectedClipId }
    val activeOverlay = project.textOverlays.find { it.id == selectedTextId }

    val toolBarItems = listOf(
        ToolBarItem(EditorToolTab.CLIP_EDIT, "Edit", Icons.Default.ContentCut),
        ToolBarItem(EditorToolTab.AUDIO, "Audio", Icons.Default.Audiotrack),
        ToolBarItem(EditorToolTab.TEXT, "Text", Icons.Default.TextFields),
        ToolBarItem(EditorToolTab.FILTERS, "Filters", Icons.Default.Filter),
        ToolBarItem(EditorToolTab.TRANSITIONS, "Transitions", Icons.Default.Transform),
        ToolBarItem(EditorToolTab.CANVAS, "Canvas", Icons.Default.Crop),
        ToolBarItem(EditorToolTab.AI_TOOLS, "AI Studio", Icons.Default.AutoAwesome, isAi = true)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = project.title,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1
                        )
                        Text(
                            text = "Kamlesh Video Editor • ${project.aspectRatio.label}",
                            color = BrandCyan,
                            fontSize = 11.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.undo() },
                        enabled = canUndo,
                        modifier = Modifier.testTag("undo_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Undo,
                            contentDescription = "Undo",
                            tint = if (canUndo) Color.White else TextMuted
                        )
                    }

                    IconButton(
                        onClick = { viewModel.redo() },
                        enabled = canRedo,
                        modifier = Modifier.testTag("redo_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Redo,
                            contentDescription = "Redo",
                            tint = if (canRedo) Color.White else TextMuted
                        )
                    }

                    // Export Button
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BrandCyan,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clickable { viewModel.startExport("1080p Full HD", 30, "High Quality") }
                            .testTag("export_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Download, contentDescription = "Export", tint = BrandCyanDark, modifier = Modifier.size(16.dp))
                            Text("Export", color = BrandCyanDark, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        containerColor = DarkBackground
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // 1. Video Canvas Preview Area (Top half)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.0f)
            ) {
                CanvasVideoPlayer(
                    project = project,
                    currentPositionMs = currentPositionMs,
                    isPlaying = isPlaying,
                    onTogglePlay = { viewModel.togglePlayPause() },
                    selectedTextId = selectedTextId,
                    onSelectText = { viewModel.selectText(it) },
                    onUpdateTextPosition = { overlay, newX, newY ->
                        viewModel.updateTextOverlay(overlay.copy(posXRatio = newX, posYRatio = newY))
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // 2. Multi-Track Timeline (Middle section)
            TimelineTrackView(
                project = project,
                currentPositionMs = currentPositionMs,
                onSeek = { viewModel.seekTo(it) },
                selectedClipId = selectedClipId,
                onSelectClip = {
                    viewModel.selectClip(it)
                    viewModel.selectToolTab(EditorToolTab.CLIP_EDIT)
                },
                selectedTextId = selectedTextId,
                onSelectText = {
                    viewModel.selectText(it)
                    viewModel.selectToolTab(EditorToolTab.TEXT)
                },
                onOpenTransitionPicker = {
                    viewModel.selectClip(it)
                    viewModel.selectToolTab(EditorToolTab.TRANSITIONS)
                },
                onAddMediaClick = onNavigateToMediaPicker,
                onSplitClick = { viewModel.splitActiveClip() },
                modifier = Modifier.fillMaxWidth()
            )

            // 3. Bottom Tool Sheet (Animated expansion)
            AnimatedVisibility(
                visible = activeToolTab != EditorToolTab.NONE,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                when (activeToolTab) {
                    EditorToolTab.CLIP_EDIT -> ClipEditSheet(
                        clip = activeClip,
                        onSplit = { viewModel.splitActiveClip() },
                        onSpeedChange = { activeClip?.let { c -> viewModel.updateClipSpeed(c.id, it) } },
                        onRotate = { activeClip?.let { c -> viewModel.rotateActiveClip(c.id) } },
                        onFlipH = { activeClip?.let { c -> viewModel.flipActiveClipH(c.id) } },
                        onFlipV = { activeClip?.let { c -> viewModel.flipActiveClipV(c.id) } },
                        onReverseToggle = { activeClip?.let { c -> viewModel.toggleReverseClip(c.id) } },
                        onFreezeFrame = { activeClip?.let { c -> viewModel.freezeFrameAtPosition(c.id) } },
                        onDuplicate = { activeClip?.let { c -> viewModel.duplicateClip(c.id) } },
                        onDelete = { activeClip?.let { c -> viewModel.deleteClip(c.id) } },
                        onVolumeChange = { activeClip?.let { c -> viewModel.updateClipVolume(c.id, it) } },
                        onExtractAudio = { activeClip?.let { c -> viewModel.extractAudioFromClip(c.id) } },
                        onClose = { viewModel.closeToolSheet() }
                    )
                    EditorToolTab.AUDIO -> AudioSheet(
                        activeAudios = project.audioTracks,
                        onAddTrack = { viewModel.addMusicTrack(it) },
                        onRemoveTrack = { viewModel.removeAudioTrack(it) },
                        onUpdateVolume = { id, vol -> viewModel.updateAudioVolume(id, vol) },
                        onUpdateFades = { id, fIn, fOut -> viewModel.updateAudioFades(id, fIn, fOut) },
                        onAddVoiceover = { dur -> viewModel.addVoiceoverRecording(dur) },
                        onClose = { viewModel.closeToolSheet() }
                    )
                    EditorToolTab.TEXT -> TextSheet(
                        activeOverlay = activeOverlay,
                        onAddText = { viewModel.addTextOverlay(it) },
                        onUpdateText = { viewModel.updateTextOverlay(it) },
                        onDeleteText = { viewModel.deleteTextOverlay(it) },
                        onClose = { viewModel.closeToolSheet() }
                    )
                    EditorToolTab.FILTERS -> FiltersSheet(
                        clip = activeClip,
                        onSelectFilter = { activeClip?.let { c -> viewModel.setClipFilter(c.id, it) } },
                        onApplyToAll = { viewModel.applyFilterToAllClips(it) },
                        onAdjustParams = { b, c, s, sh, t, v ->
                            activeClip?.let { cl -> viewModel.adjustClipParams(cl.id, b, c, s, sh, t, v) }
                        },
                        onAiEnhance = { viewModel.applyAiVideoEnhance() },
                        onClose = { viewModel.closeToolSheet() }
                    )
                    EditorToolTab.TRANSITIONS -> TransitionsSheet(
                        clip = activeClip,
                        onSelectTransition = { type, dur ->
                            activeClip?.let { c -> viewModel.setClipTransition(c.id, type, dur) }
                        },
                        onApplyToAll = { type, dur -> viewModel.applyTransitionToAll(type, dur) },
                        onClose = { viewModel.closeToolSheet() }
                    )
                    EditorToolTab.CANVAS -> CanvasSheet(
                        currentRatio = project.aspectRatio,
                        currentBgColor = project.canvasBgColor,
                        onSelectRatio = { viewModel.setAspectRatio(it) },
                        onSelectBgColor = { viewModel.setCanvasBgColor(it) },
                        onClose = { viewModel.closeToolSheet() }
                    )
                    EditorToolTab.AI_TOOLS -> AiSheet(
                        isLoading = isAiLoading,
                        statusMessage = aiStatusMessage,
                        onAutoCaptions = { viewModel.generateAiAutoCaptions() },
                        onGenerateVoiceover = { topic, persona -> viewModel.generateAiVoiceover(topic, persona) },
                        onBeatSync = { viewModel.applyAiBeatSync() },
                        onAutoMontage = { prompt -> viewModel.applyAiAutoMontage(prompt) },
                        onVideoEnhance = { viewModel.applyAiVideoEnhance() },
                        onClose = { viewModel.closeToolSheet() }
                    )
                    else -> {}
                }
            }

            // 4. Main Bottom Toolbar (Icon Tabs)
            Surface(
                color = DarkSurfaceElevated,
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(toolBarItems) { item ->
                        val isSelected = activeToolTab == item.tab
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable { viewModel.selectToolTab(item.tab) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("toolbar_${item.tab.name.lowercase()}")
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) {
                                    if (item.isAi) BrandPurple else BrandCyan
                                } else Color.Transparent,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.title,
                                        tint = if (isSelected) {
                                            if (item.isAi) Color.White else BrandCyanDark
                                        } else {
                                            if (item.isAi) BrandPurple else TextSecondary
                                        },
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.title,
                                color = if (isSelected) {
                                    if (item.isAi) BrandPurple else BrandCyan
                                } else TextMuted,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        // 5. Export Rendering Dialog
        if (isExporting || exportCompleted) {
            ExportDialog(
                isExporting = isExporting,
                progress = exportProgress,
                stage = exportStage,
                isCompleted = exportCompleted,
                onStartExport = { res, fps, bit -> viewModel.startExport(res, fps, bit) },
                onDismiss = { viewModel.dismissExport() }
            )
        }
    }
}
