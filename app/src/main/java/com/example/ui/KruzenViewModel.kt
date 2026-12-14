package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppSettingsState
import com.example.data.local.ProjectEntity
import com.example.data.local.SkillEntity
import com.example.data.local.StudioPresetEntity
import com.example.data.model.ApiLogEntry
import com.example.data.model.AspectRatioOption
import com.example.data.model.GeneratedPromptBundle
import com.example.data.model.MediaType
import com.example.data.model.PersonTypeOption
import com.example.data.model.PresetCategory
import com.example.data.model.ReferenceSlotItem
import com.example.data.model.RenderStyleOption
import com.example.data.model.SlotRole
import com.example.data.model.TargetDuration
import com.example.data.repository.KruzenRepository
import com.example.engine.BackupImportMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class MainTab {
    STUDIO,
    PROJECTS,
    ZIP_LIBRARY,
    SETTINGS
}

fun defaultReferenceSlots(): List<ReferenceSlotItem> = listOf(
    ReferenceSlotItem(
        slotId = "slot_1",
        role = SlotRole.PRIMARY_PRODUCT,
        categoryLabel = "Produk Utama"
    ),
    ReferenceSlotItem(
        slotId = "slot_2",
        role = SlotRole.MODEL_PERSON,
        categoryLabel = "Model / Orang"
    ),
    ReferenceSlotItem(
        slotId = "slot_3",
        role = SlotRole.STUDIO_BG,
        categoryLabel = "Studio / Latar"
    )
)

data class StudioUiState(
    val editingProjectId: String? = null,
    val projectName: String = "",
    val productNotes: String = "",
    val referenceSlots: List<ReferenceSlotItem> = defaultReferenceSlots(),
    val processingSlotIds: Set<String> = emptySet(),
    val selectedRenderStyle: RenderStyleOption = RenderStyleOption.REALISTIC_HUMAN,
    val selectedPersonType: PersonTypeOption = PersonTypeOption.INDO_CASUAL_GIRL,
    val selectedDuration: TargetDuration = TargetDuration.SEC_15,
    val selectedAspectRatio: AspectRatioOption = AspectRatioOption.RATIO_9_16,
    val selectedPresetId: String = "",
    val selectedSkillIds: Set<String> = emptySet(),
    val selectedCategoryFilter: PresetCategory? = null,
    val skillFilterQuery: String = "",
    val isGenerating: Boolean = false,
    val generationError: String? = null,
    val activeOutputTab: Int = 0,
    val outputBundle: GeneratedPromptBundle? = null
)

data class ProjectsQueryParams(
    val searchQuery: String = "",
    val tagFilter: String = "",
    val limit: Int = 20
)

data class DiagnosticsUiState(
    val isTestingConnection: Boolean = false,
    val connectionMessage: String? = null,
    val connectionIsError: Boolean = false,
    val isSyncingModels: Boolean = false,
    val modelSyncMessage: String? = null,
    val modelSyncIsError: Boolean = false,
    val isImportingZip: Boolean = false,
    val zipStatusMessage: String? = null,
    val zipStatusIsError: Boolean = false,
    val isBackupBusy: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class KruzenViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = KruzenRepository(application.applicationContext)

    private val _activeTab = MutableStateFlow(MainTab.STUDIO)
    val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

    private val _studioState = MutableStateFlow(StudioUiState())
    val studioState: StateFlow<StudioUiState> = _studioState.asStateFlow()

    private val _projectsQuery = MutableStateFlow(ProjectsQueryParams())
    val projectsQuery: StateFlow<ProjectsQueryParams> = _projectsQuery.asStateFlow()

    private val _diagnostics = MutableStateFlow(DiagnosticsUiState())
    val diagnostics: StateFlow<DiagnosticsUiState> = _diagnostics.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    val settingsState: StateFlow<AppSettingsState> = repository.observeSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettingsState())

    val presets: StateFlow<List<StudioPresetEntity>> = repository.observePresets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val skills: StateFlow<List<SkillEntity>> = repository.observeSkills()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalProjectCount: StateFlow<Int> = repository.observeTotalProjectCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val filteredProjectCount: StateFlow<Int> = _projectsQuery
        .flatMapLatest { q -> repository.observeFilteredProjectCount(q.searchQuery.trim(), q.tagFilter) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val pagedProjects: StateFlow<List<ProjectEntity>> = _projectsQuery
        .flatMapLatest { q ->
            repository.observeProjectsPaged(q.searchQuery.trim(), q.tagFilter, q.limit)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val availableProjectTags: StateFlow<List<String>> = combine(
        repository.observeAllTagsCsv(),
        skills
    ) { allTagsCsv, allSkills ->
        val fromProjects = allTagsCsv
            .flatMap { it.split(",") }
            .map { it.trim() }
            .filter { it.isNotBlank() }
        val fromCategories = allSkills.map { it.category }.distinct()
        (fromProjects + fromCategories).distinct().take(24)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val logs: StateFlow<List<ApiLogEntry>> = repository.logs

    init {
        viewModelScope.launch {
            repository.ensureSeededDefaults()
            val firstPreset = repository.observePresets().map { it.firstOrNull()?.id.orEmpty() }
            firstPreset.collect { defaultId ->
                if (defaultId.isNotBlank() && _studioState.value.selectedPresetId.isBlank()) {
                    _studioState.update { it.copy(selectedPresetId = defaultId) }
                }
            }
        }
    }

    fun selectTab(tab: MainTab) {
        _activeTab.value = tab
    }

    fun updateProjectName(value: String) {
        _studioState.update { it.copy(projectName = value) }
    }

    fun updateProductNotes(value: String) {
        _studioState.update { it.copy(productNotes = value) }
    }

    fun updateSkillFilterQuery(value: String) {
        _studioState.update { it.copy(skillFilterQuery = value) }
    }

    fun selectCategoryFilter(category: PresetCategory?) {
        _studioState.update { it.copy(selectedCategoryFilter = category) }
    }

    fun selectRenderStyle(style: RenderStyleOption) {
        _studioState.update { it.copy(selectedRenderStyle = style) }
    }

    fun selectPersonType(person: PersonTypeOption) {
        _studioState.update { it.copy(selectedPersonType = person) }
    }

    fun selectDuration(duration: TargetDuration) {
        _studioState.update { it.copy(selectedDuration = duration) }
    }

    fun selectAspectRatio(ratio: AspectRatioOption) {
        _studioState.update { it.copy(selectedAspectRatio = ratio) }
    }

    fun selectPreset(presetId: String) {
        _studioState.update { it.copy(selectedPresetId = presetId) }
    }

    fun toggleSkill(skillId: String) {
        _studioState.update { state ->
            val updated = if (state.selectedSkillIds.contains(skillId)) {
                state.selectedSkillIds - skillId
            } else {
                state.selectedSkillIds + skillId
            }
            state.copy(selectedSkillIds = updated)
        }
    }

    fun selectOutputTab(index: Int) {
        _studioState.update { it.copy(activeOutputTab = index) }
    }

    fun resetStudioForNewProject() {
        val defaultPreset = presets.value.firstOrNull()?.id.orEmpty()
        _studioState.value = StudioUiState(selectedPresetId = defaultPreset)
    }

    // --- Dynamic Multi-Slot Multimodal References ---
    fun addAccessoryOrMotionSlot(categoryLabel: String = "Aksesoris / Mix & Match") {
        _studioState.update { state ->
            val nextNum = state.referenceSlots.size + 1
            val newSlot = ReferenceSlotItem(
                slotId = "slot_extra_${UUID.randomUUID().toString().take(6)}",
                role = SlotRole.ACCESSORY_MOTION,
                categoryLabel = "$categoryLabel #$nextNum"
            )
            state.copy(referenceSlots = state.referenceSlots + newSlot)
        }
    }

    fun removeReferenceSlot(slotId: String) {
        _studioState.update { state ->
            val target = state.referenceSlots.firstOrNull { it.slotId == slotId } ?: return@update state
            if (target.role == SlotRole.ACCESSORY_MOTION) {
                state.copy(referenceSlots = state.referenceSlots.filterNot { it.slotId == slotId })
            } else {
                clearSlotInternal(state, slotId)
            }
        }
    }

    fun clearSlotMedia(slotId: String) {
        _studioState.update { state -> clearSlotInternal(state, slotId) }
    }

    private fun clearSlotInternal(state: StudioUiState, slotId: String): StudioUiState {
        return state.copy(
            referenceSlots = state.referenceSlots.map { slot ->
                if (slot.slotId == slotId) {
                    slot.copy(
                        mediaType = MediaType.IMAGE,
                        localMediaPath = "",
                        thumbnailPath = "",
                        keyframePaths = emptyList(),
                        durationMs = 0L,
                        metaText = ""
                    )
                } else slot
            }
        )
    }

    fun updateSlotNote(slotId: String, note: String) {
        _studioState.update { state ->
            state.copy(
                referenceSlots = state.referenceSlots.map {
                    if (it.slotId == slotId) it.copy(note = note) else it
                }
            )
        }
    }

    fun updateSlotCategory(slotId: String, categoryLabel: String) {
        _studioState.update { state ->
            state.copy(
                referenceSlots = state.referenceSlots.map {
                    if (it.slotId == slotId) it.copy(categoryLabel = categoryLabel) else it
                }
            )
        }
    }

    fun onSlotMediaPicked(slotId: String, uri: Uri) {
        val currentSlot = _studioState.value.referenceSlots.firstOrNull { it.slotId == slotId } ?: return
        viewModelScope.launch {
            _studioState.update {
                it.copy(
                    processingSlotIds = it.processingSlotIds + slotId,
                    generationError = null
                )
            }
            runCatching {
                repository.processSlotMedia(uri, currentSlot)
            }.onSuccess { updatedSlot ->
                _studioState.update { state ->
                    state.copy(
                        processingSlotIds = state.processingSlotIds - slotId,
                        referenceSlots = state.referenceSlots.map {
                            if (it.slotId == slotId) updatedSlot else it
                        }
                    )
                }
                val kind = if (updatedSlot.mediaType == MediaType.VIDEO) "Video & keyframe" else "Foto terkompresi"
                emitSnackbar("$kind dimuat ke ${updatedSlot.categoryLabel}.")
            }.onFailure { err ->
                _studioState.update { it.copy(processingSlotIds = it.processingSlotIds - slotId) }
                emitSnackbar(err.message ?: "Gagal memproses media slot.")
            }
        }
    }

    fun generateAndSavePrompt() {
        val current = _studioState.value
        if (current.isGenerating) return
        val slot1 = current.referenceSlots.firstOrNull { it.role == SlotRole.PRIMARY_PRODUCT }
        if (slot1 == null || (slot1.localMediaPath.isBlank() && slot1.thumbnailPath.isBlank())) {
            _studioState.update {
                it.copy(generationError = "Slot 1 (Produk Utama) wajib diisi foto atau video sebelum meracik prompt.")
            }
            return
        }
        val key = settingsState.value.apiKey.trim()
        if (key.isBlank()) {
            _studioState.update {
                it.copy(generationError = "Gemini API Key belum diisi. Buka tab Pengaturan untuk memasukkan API Key Anda.")
            }
            return
        }

        val activePreset = presets.value.firstOrNull { it.id == current.selectedPresetId }
            ?: presets.value.firstOrNull()
        val activeSkills = skills.value.filter { current.selectedSkillIds.contains(it.id) }

        viewModelScope.launch {
            _studioState.update { it.copy(isGenerating = true, generationError = null) }
            val result = repository.generateAndSaveProject(
                editingProjectId = current.editingProjectId,
                projectName = current.projectName,
                productNotes = current.productNotes,
                referenceSlots = current.referenceSlots,
                duration = current.selectedDuration,
                aspectRatio = current.selectedAspectRatio,
                renderStyle = current.selectedRenderStyle,
                personType = current.selectedPersonType,
                preset = activePreset,
                selectedSkills = activeSkills
            )
            result.onSuccess { (savedEntity, bundle) ->
                _studioState.update {
                    it.copy(
                        editingProjectId = savedEntity.id,
                        projectName = savedEntity.title,
                        isGenerating = false,
                        generationError = null,
                        activeOutputTab = 0,
                        outputBundle = bundle
                    )
                }
                emitSnackbar("Proyek \"${savedEntity.title}\" berhasil diracik & disimpan.")
            }.onFailure { err ->
                _studioState.update {
                    it.copy(
                        isGenerating = false,
                        generationError = err.message ?: "Gagal memproses prompt ke Gemini API."
                    )
                }
            }
        }
    }

    // --- Custom Templates & JSON Export / Import ---
    fun saveCurrentStudioAsTemplate(
        name: String,
        category: PresetCategory,
        summary: String
    ) {
        val current = _studioState.value
        val activeSkills = skills.value.filter { current.selectedSkillIds.contains(it.id) }
        val activePreset = presets.value.firstOrNull { it.id == current.selectedPresetId }
        val cleanName = name.trim().ifBlank { "Template Studio Saya" }
        val cleanSlug = cleanName.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-').ifBlank { "studio" }
        val combinedInstructions = buildString {
            appendLine("# $cleanName")
            appendLine("- Render Style: ${current.selectedRenderStyle.title} (${current.selectedRenderStyle.promptDirective})")
            appendLine("- Model / Person Type: ${current.selectedPersonType.title} (${current.selectedPersonType.promptDirective})")
            if (activePreset != null) {
                appendLine("- Studio Room (${activePreset.name}): ${activePreset.promptDirectives}")
            }
            if (activeSkills.isNotEmpty()) {
                appendLine("- Presets: ${activeSkills.joinToString(", ") { it.slashCommand }}")
                activeSkills.forEach { s ->
                    appendLine("  * ${s.name}: ${s.summary}")
                }
            }
            if (current.productNotes.isNotBlank()) {
                appendLine("- Catatan Khas: ${current.productNotes}")
            }
        }

        val motionGuide = activeSkills.mapNotNull { it.motionTextGuide.takeIf { g -> g.isNotBlank() } }
            .joinToString(" | ")
        val soundGuide = activeSkills.mapNotNull { it.soundDesignGuide.takeIf { g -> g.isNotBlank() } }
            .joinToString(" | ")

        viewModelScope.launch {
            val entity = SkillEntity(
                id = "custom_${UUID.randomUUID().toString().take(8)}",
                name = cleanName,
                category = category.folderKey,
                slashCommand = "/custom-$cleanSlug",
                summary = summary.trim().ifBlank {
                    "Gaya ${current.selectedRenderStyle.title} • ${current.selectedPersonType.title}"
                },
                markdownContent = combinedInstructions,
                isBuiltIn = false,
                updatedAt = System.currentTimeMillis(),
                iconKey = "auto_awesome",
                isCustomTemplate = true,
                renderStyleHint = current.selectedRenderStyle.key,
                personTypeHint = current.selectedPersonType.key,
                motionTextGuide = motionGuide,
                soundDesignGuide = soundGuide
            )
            repository.saveCustomTemplate(entity)
            emitSnackbar("Template kustom \"${entity.name}\" disimpan & siap diekspor ke JSON.")
        }
    }

    fun saveCustomTemplate(
        existingId: String?,
        name: String,
        slashCommand: String,
        category: PresetCategory,
        summary: String,
        renderStyleHint: String,
        personTypeHint: String,
        promptInstructions: String,
        motionTextGuide: String,
        soundDesignGuide: String
    ) {
        val cleanName = name.trim().ifBlank { "Template Kustom" }
        val cleanSlug = cleanName.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-').ifBlank { "custom" }
        val formattedSlash = slashCommand.trim().let {
            when {
                it.startsWith("/") -> it
                it.isNotBlank() -> "/$it"
                else -> "/custom-$cleanSlug"
            }
        }
        val entity = SkillEntity(
            id = existingId?.takeIf { it.isNotBlank() } ?: "custom_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            category = category.folderKey,
            slashCommand = formattedSlash,
            summary = summary.trim().ifBlank { "Template kustom $cleanName" },
            markdownContent = promptInstructions.trim().ifBlank { "# $cleanName\n- $summary" },
            isBuiltIn = false,
            updatedAt = System.currentTimeMillis(),
            iconKey = "auto_awesome",
            isCustomTemplate = true,
            renderStyleHint = renderStyleHint,
            personTypeHint = personTypeHint,
            motionTextGuide = motionTextGuide.trim(),
            soundDesignGuide = soundDesignGuide.trim()
        )
        viewModelScope.launch {
            repository.saveCustomTemplate(entity)
            emitSnackbar("Template \"${entity.name}\" berhasil disimpan.")
        }
    }

    fun deleteCustomTemplate(skillId: String) {
        viewModelScope.launch {
            repository.deleteCustomTemplate(skillId)
            _studioState.update { it.copy(selectedSkillIds = it.selectedSkillIds - skillId) }
            emitSnackbar("Template kustom dihapus.")
        }
    }

    fun exportTemplatesJson(uri: Uri, includeBuiltIn: Boolean) {
        viewModelScope.launch {
            _diagnostics.update { it.copy(isBackupBusy = true) }
            repository.exportTemplatesJson(uri, includeBuiltIn)
                .onSuccess { count -> emitSnackbar("$count template diekspor ke berkas .JSON.") }
                .onFailure { err -> emitSnackbar(err.message ?: "Ekspor template JSON gagal.") }
            _diagnostics.update { it.copy(isBackupBusy = false) }
        }
    }

    fun importTemplatesJson(uri: Uri, mode: BackupImportMode) {
        viewModelScope.launch {
            _diagnostics.update { it.copy(isBackupBusy = true) }
            repository.importTemplatesJson(uri, mode)
                .onSuccess { count -> emitSnackbar("$count template berhasil diimpor (${mode.name}).") }
                .onFailure { err -> emitSnackbar(err.message ?: "Impor template JSON gagal.") }
            _diagnostics.update { it.copy(isBackupBusy = false) }
        }
    }

    // --- Projects Workspace & Single-Project ZIP ---
    fun updateProjectsSearch(query: String) {
        _projectsQuery.update { it.copy(searchQuery = query, limit = 20) }
    }

    fun selectProjectTagFilter(tag: String) {
        _projectsQuery.update {
            val next = if (it.tagFilter == tag) "" else tag
            it.copy(tagFilter = next, limit = 20)
        }
    }

    fun loadMoreProjects() {
        _projectsQuery.update { it.copy(limit = it.limit + 20) }
    }

    fun openProjectInStudio(project: ProjectEntity) {
        val allSkills = skills.value
        val savedSlugs = project.selectedSkillSlugsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet()
        val matchedSkillIds = allSkills
            .filter { savedSlugs.contains(it.slashCommand) || savedSlugs.contains(it.id) }
            .map { it.id }
            .toSet()

        val parsedBundle = repository.parseBundle(project.generatedOutputJson)
        val parsedSlots = repository.parseProjectSlots(project)

        _studioState.value = StudioUiState(
            editingProjectId = project.id,
            projectName = project.title,
            productNotes = project.notes,
            referenceSlots = parsedSlots,
            selectedRenderStyle = RenderStyleOption.fromKey(project.renderStyleKey),
            selectedPersonType = PersonTypeOption.fromKey(project.personTypeKey),
            selectedDuration = TargetDuration.fromName(project.durationKey),
            selectedAspectRatio = AspectRatioOption.fromRatio(project.aspectRatio),
            selectedPresetId = project.selectedPresetId.ifBlank { presets.value.firstOrNull()?.id.orEmpty() },
            selectedSkillIds = matchedSkillIds,
            activeOutputTab = 0,
            outputBundle = parsedBundle
        )
        _activeTab.value = MainTab.STUDIO
        emitSnackbar("Proyek \"${project.title}\" dimuat ke Studio.")
    }

    fun exportSingleProjectZip(project: ProjectEntity, uri: Uri) {
        viewModelScope.launch {
            _diagnostics.update { it.copy(isBackupBusy = true) }
            repository.exportSingleProjectZip(uri, project)
                .onSuccess { count ->
                    emitSnackbar("ZIP proyek \"${project.title}\" diekspor ($count aset media).")
                }
                .onFailure { err ->
                    emitSnackbar(err.message ?: "Gagal mengekspor ZIP proyek.")
                }
            _diagnostics.update { it.copy(isBackupBusy = false) }
        }
    }

    fun exportActiveStudioProjectZip(uri: Uri) {
        val state = _studioState.value
        val editingId = state.editingProjectId
        viewModelScope.launch {
            val savedProject = if (!editingId.isNullOrBlank()) {
                pagedProjects.value.firstOrNull { it.id == editingId }
            } else null

            val targetProject = savedProject ?: ProjectEntity(
                id = UUID.randomUUID().toString(),
                title = state.projectName.ifBlank { "Proyek Studio Kruzen" },
                notes = state.productNotes,
                productImagePath = state.referenceSlots.firstOrNull { it.role == SlotRole.PRIMARY_PRODUCT }?.thumbnailPath.orEmpty(),
                modelImagePath = state.referenceSlots.firstOrNull { it.role == SlotRole.MODEL_PERSON }?.thumbnailPath?.takeIf { it.isNotBlank() },
                durationKey = state.selectedDuration.name,
                aspectRatio = state.selectedAspectRatio.ratio,
                selectedPresetId = state.selectedPresetId,
                selectedSkillSlugsCsv = skills.value.filter { state.selectedSkillIds.contains(it.id) }.joinToString(",") { it.slashCommand },
                tagsCsv = "",
                generatedOutputJson = "",
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis(),
                renderStyleKey = state.selectedRenderStyle.key,
                personTypeKey = state.selectedPersonType.key,
                referenceSlotsJson = "[]"
            )
            _diagnostics.update { it.copy(isBackupBusy = true) }
            repository.exportSingleProjectZip(uri, targetProject)
                .onSuccess { count ->
                    emitSnackbar("Proyek ZIP lengkap diekspor ($count aset media di assets/).")
                }
                .onFailure { err ->
                    emitSnackbar(err.message ?: "Gagal ekspor proyek ZIP.")
                }
            _diagnostics.update { it.copy(isBackupBusy = false) }
        }
    }

    fun importSingleProjectZip(uri: Uri) {
        viewModelScope.launch {
            _diagnostics.update { it.copy(isBackupBusy = true) }
            repository.importSingleProjectZip(uri)
                .onSuccess { res ->
                    emitSnackbar("Proyek \"${res.project.title}\" (${res.assetCount} aset) berhasil diimpor!")
                    openProjectInStudio(res.project)
                }
                .onFailure { err ->
                    emitSnackbar(err.message ?: "Gagal mengimpor berkas ZIP proyek.")
                }
            _diagnostics.update { it.copy(isBackupBusy = false) }
        }
    }

    fun duplicateProject(project: ProjectEntity) {
        viewModelScope.launch {
            val clone = repository.duplicateProject(project)
            emitSnackbar("Duplikat \"${clone.title}\" dibuat.")
        }
    }

    fun togglePinProject(project: ProjectEntity) {
        viewModelScope.launch {
            repository.togglePinProject(project)
        }
    }

    fun deleteProject(project: ProjectEntity) {
        viewModelScope.launch {
            repository.deleteProject(project)
            if (_studioState.value.editingProjectId == project.id) {
                _studioState.update { it.copy(editingProjectId = null) }
            }
            emitSnackbar("Proyek \"${project.title}\" dihapus.")
        }
    }

    // --- ZIP Library ---
    fun importAfskilZip(uri: Uri) {
        viewModelScope.launch {
            _diagnostics.update { it.copy(isImportingZip = true, zipStatusMessage = null) }
            repository.importAfskilZip(uri)
                .onSuccess { res ->
                    val msg = "Ekstrak sukses: ${res.presets.size} preset studio & ${res.skills.size} skill (${res.totalEntriesScanned} entri dipindai)."
                    _diagnostics.update {
                        it.copy(
                            isImportingZip = false,
                            zipStatusMessage = msg,
                            zipStatusIsError = false
                        )
                    }
                    if (_studioState.value.selectedPresetId.isBlank() && res.presets.isNotEmpty()) {
                        _studioState.update { it.copy(selectedPresetId = res.presets.first().id) }
                    }
                    emitSnackbar(msg)
                }
                .onFailure { err ->
                    val msg = err.message ?: "Gagal mengekstrak berkas ZIP."
                    _diagnostics.update {
                        it.copy(
                            isImportingZip = false,
                            zipStatusMessage = msg,
                            zipStatusIsError = true
                        )
                    }
                }
        }
    }

    fun resetPluginsToDefault() {
        viewModelScope.launch {
            repository.resetPluginsToDefaults()
            _diagnostics.update {
                it.copy(
                    zipStatusMessage = "Pustaka dikembalikan ke 48 preset & template bawaan.",
                    zipStatusIsError = false
                )
            }
            emitSnackbar("Pustaka dikembalikan ke 48 preset & template bawaan.")
        }
    }

    // --- Settings & Backup ---
    fun saveApiKey(apiKey: String) {
        viewModelScope.launch {
            repository.saveApiKey(apiKey)
            emitSnackbar("API Key disimpan secara lokal.")
        }
    }

    fun selectModelId(modelId: String) {
        val clean = modelId.trim().removePrefix("models/")
        if (clean.isBlank()) {
            emitSnackbar("Masukkan ID model yang valid.")
            return
        }
        viewModelScope.launch {
            repository.saveModelId(clean)
            emitSnackbar("Model aktif diubah ke $clean")
        }
    }

    fun syncAvailableModels(pendingKeyInput: String) {
        viewModelScope.launch {
            if (pendingKeyInput.isNotBlank()) {
                repository.saveApiKey(pendingKeyInput)
            }
            _diagnostics.update { it.copy(isSyncingModels = true, modelSyncMessage = null) }
            repository.syncAvailableModels()
                .onSuccess { models ->
                    val msg = "${models.size} model multimodal aktif berhasil disinkronkan dari Google Gemini API."
                    _diagnostics.update {
                        it.copy(
                            isSyncingModels = false,
                            modelSyncMessage = msg,
                            modelSyncIsError = false
                        )
                    }
                    emitSnackbar("${models.size} model Gemini terbaru dimuat.")
                }
                .onFailure { err ->
                    val msg = err.message ?: "Gagal menyinkronkan daftar model."
                    _diagnostics.update {
                        it.copy(
                            isSyncingModels = false,
                            modelSyncMessage = msg,
                            modelSyncIsError = true
                        )
                    }
                }
        }
    }

    fun testConnection(pendingKeyInput: String) {
        viewModelScope.launch {
            repository.saveApiKey(pendingKeyInput)
            _diagnostics.update { it.copy(isTestingConnection = true, connectionMessage = null) }
            repository.testGeminiConnection()
                .onSuccess { msg ->
                    _diagnostics.update {
                        it.copy(
                            isTestingConnection = false,
                            connectionMessage = msg,
                            connectionIsError = false
                        )
                    }
                }
                .onFailure { err ->
                    _diagnostics.update {
                        it.copy(
                            isTestingConnection = false,
                            connectionMessage = err.message ?: "Koneksi gagal.",
                            connectionIsError = true
                        )
                    }
                }
        }
    }

    fun exportBackupJson(uri: Uri) {
        viewModelScope.launch {
            _diagnostics.update { it.copy(isBackupBusy = true) }
            repository.exportBackupJson(uri)
                .onSuccess { count -> emitSnackbar("Ekspor JSON selesai ($count proyek).") }
                .onFailure { err -> emitSnackbar(err.message ?: "Ekspor JSON gagal.") }
            _diagnostics.update { it.copy(isBackupBusy = false) }
        }
    }

    fun exportBackupZip(uri: Uri) {
        viewModelScope.launch {
            _diagnostics.update { it.copy(isBackupBusy = true) }
            repository.exportBackupZip(uri)
                .onSuccess { count -> emitSnackbar("Ekspor ZIP selesai ($count proyek + gambar).") }
                .onFailure { err -> emitSnackbar(err.message ?: "Ekspor ZIP gagal.") }
            _diagnostics.update { it.copy(isBackupBusy = false) }
        }
    }

    fun importBackup(uri: Uri, mode: BackupImportMode) {
        viewModelScope.launch {
            _diagnostics.update { it.copy(isBackupBusy = true) }
            repository.importBackup(uri, mode)
                .onSuccess { count ->
                    val modeLabel = if (mode == BackupImportMode.MERGE) "digabungkan" else "ditimpa"
                    emitSnackbar("$count proyek berhasil $modeLabel ke database.")
                }
                .onFailure { err -> emitSnackbar(err.message ?: "Impor backup gagal.") }
            _diagnostics.update { it.copy(isBackupBusy = false) }
        }
    }

    fun clearLogs() {
        repository.clearLogs()
    }

    fun notifyCopied(label: String) {
        emitSnackbar("$label disalin ke clipboard.")
    }

    private fun emitSnackbar(message: String) {
        _snackbarEvents.tryEmit(message)
    }
}
