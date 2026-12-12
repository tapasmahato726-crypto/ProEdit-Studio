package com.example.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object ProjectRepository {
    private val _projects = MutableStateFlow<MutableList<Project>>(
        mutableListOf(
            Project(
                id = "proj_1",
                title = "Cinematic Summer Vlog",
                lastModified = System.currentTimeMillis() - 3600000,
                durationSeconds = 24.5f,
                resolution = "1080p",
                fps = 30,
                aspectRatio = "16:9",
                clips = listOf(
                    ClipItem("clip_1", ClipType.VIDEO, "android.resource://com.aistudio.proeditstudio.vpxqkz/drawable/pro_edit_icon", "Beach Drone Shot", 8.0f),
                    ClipItem("clip_2", ClipType.VIDEO, "android.resource://com.aistudio.proeditstudio.vpxqkz/drawable/pro_edit_icon", "Sunset Waves", 16.5f)
                ),
                textLayers = listOf(
                    TextLayer("txt_1", "Summer Memories 2026", fontSize = 28, colorHex = "#3B82F6")
                ),
                isDraft = true
            ),
            Project(
                id = "proj_2",
                title = "Urban Nightlights",
                lastModified = System.currentTimeMillis() - 86400000,
                durationSeconds = 12.0f,
                resolution = "4K",
                fps = 60,
                aspectRatio = "9:16",
                clips = listOf(
                    ClipItem("clip_3", ClipType.VIDEO, "android.resource://com.aistudio.proeditstudio.vpxqkz/drawable/pro_edit_icon", "City Traffic Timelapse", 12.0f)
                ),
                isDraft = false
            ),
            Project(
                id = "proj_3",
                title = "Coffee Shop Chill",
                lastModified = System.currentTimeMillis() - 172800000,
                durationSeconds = 18.0f,
                resolution = "1080p",
                fps = 30,
                aspectRatio = "1:1",
                clips = listOf(
                    ClipItem("clip_4", ClipType.VIDEO, "android.resource://com.aistudio.proeditstudio.vpxqkz/drawable/pro_edit_icon", "Pouring Latte", 18.0f)
                ),
                isDraft = true
            )
        )
    )
    val projects: StateFlow<List<Project>> = _projects.asStateFlow()

    private val _currentProject = MutableStateFlow<Project?>(null)
    val currentProject: StateFlow<Project?> = _currentProject.asStateFlow()

    fun selectProject(project: Project?) {
        _currentProject.value = project ?: Project(
            id = "proj_${System.currentTimeMillis()}",
            title = "Untitled Project",
            clips = emptyList()
        )
    }

    fun updateCurrentProject(project: Project) {
        _currentProject.value = project
        val list = _projects.value.toMutableList()
        val index = list.indexOfFirst { it.id == project.id }
        if (index >= 0) {
            list[index] = project
        } else {
            list.add(0, project)
        }
        _projects.value = list
    }

    fun saveProject(project: Project) {
        val list = _projects.value.toMutableList()
        val index = list.indexOfFirst { it.id == project.id }
        if (index >= 0) {
            list[index] = project
        } else {
            list.add(0, project)
        }
        _projects.value = list
    }

    fun deleteProject(id: String) {
        val list = _projects.value.toMutableList()
        list.removeAll { it.id == id }
        _projects.value = list
    }
}
