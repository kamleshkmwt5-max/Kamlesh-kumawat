package com.example.data.local

import com.example.data.model.AspectRatio
import com.example.data.model.MediaClip
import com.example.data.model.VideoProject
import com.example.data.model.VideoTemplate
import com.example.data.stock.StockAssets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

class ProjectRepository(private val projectDao: ProjectDao) {

    val allProjects: Flow<List<VideoProject>> = projectDao.getAllProjects().map { entities ->
        entities.map { it.toProject() }
    }

    suspend fun getProjectById(id: String): VideoProject? = withContext(Dispatchers.IO) {
        projectDao.getProjectById(id)?.toProject()
    }

    suspend fun saveProject(project: VideoProject) = withContext(Dispatchers.IO) {
        val updated = project.copy(lastModified = System.currentTimeMillis())
        projectDao.insertProject(updated.toEntity())
    }

    suspend fun deleteProject(id: String) = withContext(Dispatchers.IO) {
        projectDao.deleteProjectById(id)
    }

    suspend fun createNewProject(
        title: String = "New Project",
        aspectRatio: AspectRatio = AspectRatio.RATIO_9_16,
        initialClips: List<MediaClip> = emptyList()
    ): VideoProject = withContext(Dispatchers.IO) {
        val clips = if (initialClips.isNotEmpty()) {
            initialClips
        } else {
            // Default with 2 nice sample clips so user immediately sees video on timeline
            listOf(
                StockAssets.sampleMediaClips[0],
                StockAssets.sampleMediaClips[1]
            )
        }
        val project = VideoProject(
            id = UUID.randomUUID().toString(),
            title = title,
            aspectRatio = aspectRatio,
            clips = clips,
            thumbnailColor = clips.firstOrNull()?.samplePosterColor ?: 0xFF8B5CF6
        )
        saveProject(project)
        project
    }

    suspend fun createFromTemplate(template: VideoTemplate): VideoProject = withContext(Dispatchers.IO) {
        val project = VideoProject(
            id = UUID.randomUUID().toString(),
            title = "${template.title} (Edit)",
            aspectRatio = template.aspectRatio,
            clips = template.defaultClips,
            audioTracks = listOf(template.defaultMusic),
            textOverlays = template.defaultTexts,
            thumbnailColor = template.thumbnailGradient.first()
        )
        saveProject(project)
        project
    }

    suspend fun seedInitialDataIfEmpty() = withContext(Dispatchers.IO) {
        val template1 = StockAssets.templates[0]
        val template2 = StockAssets.templates[1]
        
        val p1 = VideoProject(
            id = "seed_proj_1",
            title = "My First Reel 🔥",
            aspectRatio = AspectRatio.RATIO_9_16,
            clips = template1.defaultClips,
            audioTracks = listOf(template1.defaultMusic),
            textOverlays = template1.defaultTexts,
            lastModified = System.currentTimeMillis() - 1000 * 60 * 30, // 30 min ago
            thumbnailColor = 0xFF7C3AED
        )

        val p2 = VideoProject(
            id = "seed_proj_2",
            title = "Tokyo Vacation Vlog",
            aspectRatio = AspectRatio.RATIO_16_9,
            clips = template2.defaultClips,
            audioTracks = listOf(template2.defaultMusic),
            textOverlays = template2.defaultTexts,
            lastModified = System.currentTimeMillis() - 1000 * 60 * 60 * 5, // 5 hours ago
            thumbnailColor = 0xFF0D9488
        )

        projectDao.insertProject(p1.toEntity())
        projectDao.insertProject(p2.toEntity())
    }
}
