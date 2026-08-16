package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.data.model.AspectRatio
import com.example.data.model.AudioTrack
import com.example.data.model.MediaClip
import com.example.data.model.SubtitleItem
import com.example.data.model.TextOverlay
import com.example.data.model.VideoProject
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@Entity(tableName = "projects")
@TypeConverters(ProjectConverters::class)
data class ProjectEntity(
    @PrimaryKey val id: String,
    val title: String,
    val aspectRatioName: String,
    val clipsJson: String,
    val audioTracksJson: String,
    val textOverlaysJson: String,
    val subtitlesJson: String,
    val canvasBgColor: Long,
    val fps: Int,
    val resolution: String,
    val lastModified: Long,
    val thumbnailColor: Long
)

class ProjectConverters {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    @TypeConverter
    fun fromClipsList(clips: List<MediaClip>): String {
        val type = Types.newParameterizedType(List::class.java, MediaClip::class.java)
        return moshi.adapter<List<MediaClip>>(type).toJson(clips)
    }

    @TypeConverter
    fun toClipsList(json: String?): List<MediaClip> {
        if (json.isNullOrEmpty()) return emptyList()
        val type = Types.newParameterizedType(List::class.java, MediaClip::class.java)
        return try {
            moshi.adapter<List<MediaClip>>(type).fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}

fun VideoProject.toEntity(): ProjectEntity {
    val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    val clipType = Types.newParameterizedType(List::class.java, MediaClip::class.java)
    val audioType = Types.newParameterizedType(List::class.java, AudioTrack::class.java)
    val textType = Types.newParameterizedType(List::class.java, TextOverlay::class.java)
    val subType = Types.newParameterizedType(List::class.java, SubtitleItem::class.java)

    return ProjectEntity(
        id = id,
        title = title,
        aspectRatioName = aspectRatio.name,
        clipsJson = moshi.adapter<List<MediaClip>>(clipType).toJson(clips),
        audioTracksJson = moshi.adapter<List<AudioTrack>>(audioType).toJson(audioTracks),
        textOverlaysJson = moshi.adapter<List<TextOverlay>>(textType).toJson(textOverlays),
        subtitlesJson = moshi.adapter<List<SubtitleItem>>(subType).toJson(subtitles),
        canvasBgColor = canvasBgColor,
        fps = fps,
        resolution = resolution,
        lastModified = lastModified,
        thumbnailColor = thumbnailColor
    )
}

fun ProjectEntity.toProject(): VideoProject {
    val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    val clipType = Types.newParameterizedType(List::class.java, MediaClip::class.java)
    val audioType = Types.newParameterizedType(List::class.java, AudioTrack::class.java)
    val textType = Types.newParameterizedType(List::class.java, TextOverlay::class.java)
    val subType = Types.newParameterizedType(List::class.java, SubtitleItem::class.java)

    val parsedClips = try {
        moshi.adapter<List<MediaClip>>(clipType).fromJson(clipsJson) ?: emptyList()
    } catch (e: Exception) { emptyList() }

    val parsedAudio = try {
        moshi.adapter<List<AudioTrack>>(audioType).fromJson(audioTracksJson) ?: emptyList()
    } catch (e: Exception) { emptyList() }

    val parsedTexts = try {
        moshi.adapter<List<TextOverlay>>(textType).fromJson(textOverlaysJson) ?: emptyList()
    } catch (e: Exception) { emptyList() }

    val parsedSubs = try {
        moshi.adapter<List<SubtitleItem>>(subType).fromJson(subtitlesJson) ?: emptyList()
    } catch (e: Exception) { emptyList() }

    val ratio = try {
        AspectRatio.valueOf(aspectRatioName)
    } catch (e: Exception) {
        AspectRatio.RATIO_9_16
    }

    return VideoProject(
        id = id,
        title = title,
        aspectRatio = ratio,
        clips = parsedClips,
        audioTracks = parsedAudio,
        textOverlays = parsedTexts,
        subtitles = parsedSubs,
        canvasBgColor = canvasBgColor,
        fps = fps,
        resolution = resolution,
        lastModified = lastModified,
        thumbnailColor = thumbnailColor
    )
}
