package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.data.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    projectId: String,
    onNavigateBack: () -> Unit,
    onNavigateToExport: (String) -> Unit
) {
    val projects by ProjectRepository.projects.collectAsState()
    val project = projects.find { it.id == projectId } ?: Project(id = projectId, title = "Editing Project")

    var currentTool by remember { mutableStateOf("Timeline") }
    var isPlaying by remember { mutableStateOf(false) }
    var selectedClipIndex by remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = project.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        Text(text = "${project.resolution} • ${project.fps} FPS", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = { /* Undo */ }) {
                        Icon(Icons.Default.Undo, contentDescription = "Undo", tint = TextPrimary)
                    }
                    IconButton(onClick = { /* Redo */ }) {
                        Icon(Icons.Default.Redo, contentDescription = "Redo", tint = TextPrimary)
                    }
                    Button(
                        onClick = { onNavigateToExport(project.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        bottomBar = {
            // Editing Toolbar & Tabs
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurface)
                    .navigationBarsPadding()
            ) {
                // Tool specific options bar
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = DarkSurfaceVariant
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Tool: $currentTool", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(onClick = {
                                val updatedClips = project.clips.toMutableList()
                                if (updatedClips.isNotEmpty() && selectedClipIndex < updatedClips.size) {
                                    val clip = updatedClips[selectedClipIndex]
                                    updatedClips[selectedClipIndex] = clip.copy(durationSeconds = clip.durationSeconds + 2.0f)
                                    ProjectRepository.updateCurrentProject(project.copy(clips = updatedClips))
                                }
                            }) {
                                Icon(Icons.Default.ContentCut, contentDescription = "Trim", tint = AccentBlue)
                            }
                            IconButton(onClick = {
                                val updatedClips = project.clips.toMutableList()
                                if (updatedClips.isNotEmpty() && selectedClipIndex < updatedClips.size) {
                                    val clip = updatedClips[selectedClipIndex]
                                    updatedClips.add(clip.copy(id = "clip_${System.currentTimeMillis()}", name = "${clip.name} (Copy)"))
                                    ProjectRepository.updateCurrentProject(project.copy(clips = updatedClips))
                                }
                            }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Duplicate", tint = AccentBlue)
                            }
                        }
                    }
                }

                // Main Tool Navigation Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ToolButton("Timeline", Icons.Default.Timeline, currentTool == "Timeline") { currentTool = "Timeline" }
                    ToolButton("Trim", Icons.Default.ContentCut, currentTool == "Trim") { currentTool = "Trim" }
                    ToolButton("Filters", Icons.Default.AutoFixHigh, currentTool == "Filters") { currentTool = "Filters" }
                    ToolButton("Audio", Icons.Default.Audiotrack, currentTool == "Audio") { currentTool = "Audio" }
                    ToolButton("Text", Icons.Default.Title, currentTool == "Text") { currentTool = "Text" }
                    ToolButton("Ratio", Icons.Default.AspectRatio, currentTool == "Ratio") { currentTool = "Ratio" }
                }
            }
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Video Preview Window
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = DarkSurface)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isPlaying) "Playing Preview..." else "Paused (${project.durationSeconds}s)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }

                    // Play/Pause Overlay Button
                    IconButton(
                        onClick = { isPlaying = !isPlaying },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp)
                            .background(PrimaryPurple, RoundedCornerShape(28.dp))
                            .size(56.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Toggle Play",
                            tint = TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Multi-Track Timeline Section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = DarkSurface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Multi-Track Timeline", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
                        Text(text = "${project.clips.size} Clips", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    if (project.clips.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(text = "No clips in timeline. Add media to begin.", color = TextSecondary)
                        }
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(project.clips) { clip ->
                                val index = project.clips.indexOf(clip)
                                val isSelected = index == selectedClipIndex
                                Card(
                                    modifier = Modifier
                                        .width(120.dp)
                                        .fillMaxHeight()
                                        .clickable { selectedClipIndex = index },
                                    shape = MaterialTheme.shapes.small,
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) PrimaryPurple.copy(alpha = 0.4f) else DarkSurfaceVariant
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(8.dp),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(Icons.Default.Movie, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(24.dp))
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(text = clip.name, style = MaterialTheme.typography.labelMedium, color = TextPrimary, maxLines = 1)
                                        Text(text = "${clip.durationSeconds}s", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ToolButton(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) PrimaryPurple else TextSecondary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isSelected) PrimaryPurple else TextSecondary
        )
    }
}
