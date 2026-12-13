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
    val updatedAt: Long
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
    val updatedAt: Long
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
