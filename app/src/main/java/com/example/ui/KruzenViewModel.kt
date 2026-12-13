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

enum class MainTab {
    STUDIO,
    PROJECTS,
    ZIP_LIBRARY,
    SETTINGS
}

data class StudioUiState(
    val editingProjectId: String? = null,
    val projectName: String = "",
    val productNotes: String = "",
    val productImagePath: String? = null,
    val productImageMeta: String = "",
    val modelImagePath: String? = null,
    val modelImageMeta: String = "",
    val isCompressingProduct: Boolean = false,
    val isCompressingModel: Boolean = false,
    val selectedDuration: TargetDuration = TargetDuration.SEC_15,
    val selectedAspectRatio: AspectRatioOption = AspectRatioOption.RATIO_9_16,
    val selectedPresetId: String = "",
    val selectedSkillIds: Set<String> = emptySet(),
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

    fun onProductPhotoPicked(uri: Uri) {
        viewModelScope.launch {
            _studioState.update { it.copy(isCompressingProduct = true, generationError = null) }
            runCatching {
                repository.compressPickedImage(uri)
            }.onSuccess { res ->
                val kb = (res.sizeBytes / 1024).coerceAtLeast(1)
                _studioState.update {
                    it.copy(
                        isCompressingProduct = false,
                        productImagePath = res.filePath,
                        productImageMeta = "${res.width}×${res.height}px • ${kb} KB WebP"
                    )
                }
            }.onFailure { err ->
                _studioState.update { it.copy(isCompressingProduct = false) }
                emitSnackbar(err.message ?: "Gagal memproses foto produk.")
            }
        }
    }

    fun clearProductPhoto() {
        _studioState.update { it.copy(productImagePath = null, productImageMeta = "") }
    }

    fun onModelPhotoPicked(uri: Uri) {
        viewModelScope.launch {
            _studioState.update { it.copy(isCompressingModel = true) }
            runCatching {
                repository.compressPickedImage(uri)
            }.onSuccess { res ->
                val kb = (res.sizeBytes / 1024).coerceAtLeast(1)
                _studioState.update {
                    it.copy(
                        isCompressingModel = false,
                        modelImagePath = res.filePath,
                        modelImageMeta = "${res.width}×${res.height}px • ${kb} KB WebP"
                    )
                }
            }.onFailure { err ->
                _studioState.update { it.copy(isCompressingModel = false) }
                emitSnackbar(err.message ?: "Gagal memproses foto model.")
            }
        }
    }

    fun clearModelPhoto() {
        _studioState.update { it.copy(modelImagePath = null, modelImageMeta = "") }
    }

    fun generateAndSavePrompt() {
        val current = _studioState.value
        if (current.isGenerating) return
        val productPath = current.productImagePath
        if (productPath.isNullOrBlank()) {
            _studioState.update { it.copy(generationError = "Slot 1 Foto Produk wajib diisi sebelum meracik prompt.") }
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
                productImagePath = productPath,
                modelImagePath = current.modelImagePath,
                duration = current.selectedDuration,
                aspectRatio = current.selectedAspectRatio,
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

    // --- Projects Workspace ---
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

        _studioState.value = StudioUiState(
            editingProjectId = project.id,
            projectName = project.title,
            productNotes = project.notes,
            productImagePath = project.productImagePath.takeIf { it.isNotBlank() },
            productImageMeta = "Dimuat dari Proyek",
            modelImagePath = project.modelImagePath?.takeIf { it.isNotBlank() },
            modelImageMeta = if (!project.modelImagePath.isNullOrBlank()) "Dimuat dari Proyek" else "",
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
                    zipStatusMessage = "Pustaka dikembalikan ke preset & skill bawaan.",
                    zipStatusIsError = false
                )
            }
            emitSnackbar("Pustaka preset & skill dikembalikan ke bawaan.")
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
