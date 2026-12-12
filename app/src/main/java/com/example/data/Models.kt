package com.example.data

enum class ClipType {
    VIDEO, IMAGE, AUDIO
}

data class ClipItem(
    val id: String,
    val type: ClipType,
    val uriString: String,
    val name: String,
    val durationSeconds: Float = 5.0f,
    val trimStart: Float = 0.0f,
    val trimEnd: Float = 5.0f,
    val speed: Float = 1.0f,
    val volume: Float = 1.0f,
    val filterName: String = "Normal",
    val rotation: Float = 0f,
    val isMuted: Boolean = false
)

data class TextLayer(
    val id: String,
    val text: String,
    val font: String = "Default",
    val fontSize: Int = 24,
    val colorHex: String = "#FFFFFF",
    val startTime: Float = 0.0f,
    val duration: Float = 4.0f,
    val posX: Float = 0.5f,
    val posY: Float = 0.5f
)

data class AudioTrackItem(
    val id: String,
    val name: String,
    val uriString: String,
    val volume: Float = 0.8f,
    val startTime: Float = 0.0f,
    val duration: Float = 10.0f
)

data class Project(
    val id: String,
    val title: String,
    val lastModified: Long = System.currentTimeMillis(),
    val durationSeconds: Float = 15.0f,
    val resolution: String = "1080p",
    val fps: Int = 30,
    val aspectRatio: String = "16:9",
    val thumbnailUri: String = "",
    val clips: List<ClipItem> = emptyList(),
    val textLayers: List<TextLayer> = emptyList(),
    val audioTracks: List<AudioTrackItem> = emptyList(),
    val isDraft: Boolean = true
)
