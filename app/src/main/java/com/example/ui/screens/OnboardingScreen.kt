package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun OnboardingScreen(
    onGetStarted: () -> Unit
) {
    var page by remember { mutableStateOf(0) }
    val totalPages = 3

    val titles = listOf(
        "Multi-Track Timeline Editing",
        "Cinematic Filters & Effects",
        "Pro Export up to 4K 60FPS"
    )

    val descriptions = listOf(
        "Seamlessly cut, trim, split, and merge multiple video, image, and audio tracks with frame-by-frame precision.",
        "Enhance your footage with professional color grading, vintage looks, dramatic lighting, and smooth transitions.",
        "Render and export your masterpieces in crystal clear 4K or 1080p with lossless audio-video synchronization."
    )

    val icons = listOf(
        Icons.Default.Timeline,
        Icons.Default.AutoFixHigh,
        Icons.Default.HighQuality
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DarkBackground, DarkSurface)
                )
            )
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onGetStarted) {
                    Text("Skip", color = TextSecondary)
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = PrimaryPurple.copy(alpha = 0.2f),
                    modifier = Modifier.size(120.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icons[page],
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(64.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(40.dp))
                Text(
                    text = titles[page],
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = descriptions[page],
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = TextSecondary
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 24.dp)
                ) {
                    for (i in 0 until totalPages) {
                        Box(
                            modifier = Modifier
                                .size(if (i == page) 24.dp else 8.dp, 8.dp)
                                .background(
                                    color = if (i == page) PrimaryPurple else DarkSurfaceVariant,
                                    shape = MaterialTheme.shapes.small
                                )
                        )
                    }
                }

                Button(
                    onClick = {
                        if (page < totalPages - 1) {
                            page++
                        } else {
                            onGetStarted()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(
                        text = if (page < totalPages - 1) "Next" else "Get Started",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
