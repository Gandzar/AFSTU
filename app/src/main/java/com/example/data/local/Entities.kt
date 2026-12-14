package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val title: String,
    val notes: String,
    val productImagePath: String,
    val modelImagePath: String? = null,
    val durationKey: String,
    val aspectRatio: String,
    val selectedPresetId: String,
    val selectedSkillSlugsCsv: String,
    val tagsCsv: String,
    val generatedOutputJson: String,
    val isPinned: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
    val renderStyleKey: String = "REALISTIC_HUMAN",
    val personTypeKey: String = "INDO_CASUAL_GIRL",
    val referenceSlotsJson: String = "[]"
)

@Entity(tableName = "skills")
data class SkillEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val slashCommand: String,
    val summary: String,
    val markdownContent: String,
    val isBuiltIn: Boolean = true,
    val updatedAt: Long,
    val iconKey: String = "auto_awesome",
    val isCustomTemplate: Boolean = false,
    val renderStyleHint: String = "",
    val personTypeHint: String = "",
    val motionTextGuide: String = "",
    val soundDesignGuide: String = ""
)

@Entity(tableName = "studio_presets")
data class StudioPresetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val roomStyle: String,
    val lightingSetup: String,
    val fusionAlgorithm: String,
    val promptDirectives: String,
    val isBuiltIn: Boolean = true,
    val updatedAt: Long
)
