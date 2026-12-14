package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {

    @Query("SELECT COUNT(*) FROM projects")
    fun observeTotalCount(): Flow<Int>

    @Query(
        """
        SELECT COUNT(*) FROM projects
        WHERE (:query = '' OR title LIKE '%' || :query || '%' OR notes LIKE '%' || :query || '%' OR tagsCsv LIKE '%' || :query || '%')
          AND (:tagFilter = '' OR tagsCsv LIKE '%' || :tagFilter || '%' OR selectedSkillSlugsCsv LIKE '%' || :tagFilter || '%')
        """
    )
    fun observeFilteredCount(query: String, tagFilter: String): Flow<Int>

    @Query(
        """
        SELECT * FROM projects
        WHERE (:query = '' OR title LIKE '%' || :query || '%' OR notes LIKE '%' || :query || '%' OR tagsCsv LIKE '%' || :query || '%')
          AND (:tagFilter = '' OR tagsCsv LIKE '%' || :tagFilter || '%' OR selectedSkillSlugsCsv LIKE '%' || :tagFilter || '%')
        ORDER BY isPinned DESC, updatedAt DESC
        LIMIT :limit
        """
    )
    fun observeProjectsPaged(query: String, tagFilter: String, limit: Int): Flow<List<ProjectEntity>>

    @Query("SELECT tagsCsv FROM projects")
    fun observeAllTagsCsv(): Flow<List<String>>

    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    suspend fun getAllOnce(): List<ProjectEntity>

    @Query("SELECT * FROM projects WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(project: ProjectEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(projects: List<ProjectEntity>)

    @Query("UPDATE projects SET isPinned = :pinned, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updatePinned(id: String, pinned: Boolean, updatedAt: Long)

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM projects")
    suspend fun deleteAll()
}

@Dao
interface SkillDao {
    @Query("SELECT * FROM skills ORDER BY isCustomTemplate DESC, isBuiltIn ASC, category ASC, name ASC")
    fun observeAllSkills(): Flow<List<SkillEntity>>

    @Query("SELECT * FROM skills")
    suspend fun getAllOnce(): List<SkillEntity>

    @Query("SELECT COUNT(*) FROM skills")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(skill: SkillEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(skills: List<SkillEntity>)

    @Query("DELETE FROM skills WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM skills WHERE isCustomTemplate = 1")
    suspend fun deleteCustomTemplates()

    @Query("DELETE FROM skills WHERE isBuiltIn = 0 AND isCustomTemplate = 0")
    suspend fun deleteImportedSkills()

    @Query("DELETE FROM skills")
    suspend fun deleteAll()
}

@Dao
interface PresetDao {
    @Query("SELECT * FROM studio_presets ORDER BY isBuiltIn ASC, name ASC")
    fun observeAllPresets(): Flow<List<StudioPresetEntity>>

    @Query("SELECT * FROM studio_presets")
    suspend fun getAllOnce(): List<StudioPresetEntity>

    @Query("SELECT COUNT(*) FROM studio_presets")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(presets: List<StudioPresetEntity>)

    @Query("DELETE FROM studio_presets WHERE isBuiltIn = 0")
    suspend fun deleteImportedPresets()

    @Query("DELETE FROM studio_presets")
    suspend fun deleteAll()
}
