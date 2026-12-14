package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AppSettingsState
import com.example.data.local.SkillEntity
import com.example.data.local.StudioPresetEntity
import com.example.data.model.AspectRatioOption
import com.example.data.model.PersonTypeOption
import com.example.data.model.PresetCategory
import com.example.data.model.RenderStyleOption
import com.example.data.model.SlotRole
import com.example.data.model.TargetDuration
import com.example.ui.StudioUiState
import com.example.ui.components.PresetCategoryFilterRow
import com.example.ui.components.PresetGridCatalogSection
import com.example.ui.components.SectionHeader
import com.example.ui.components.SelectablePill
import com.example.ui.components.TonalCard
import com.example.ui.theme.KruzenBg
import com.example.ui.theme.KruzenError
import com.example.ui.theme.KruzenErrorContainer
import com.example.ui.theme.KruzenHairline
import com.example.ui.theme.KruzenLavender
import com.example.ui.theme.KruzenOnErrorContainer
import com.example.ui.theme.KruzenOnLavender
import com.example.ui.theme.KruzenSurfaceElevated
import com.example.ui.theme.KruzenTextMuted
import com.example.ui.theme.KruzenTextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StudioScreen(
    state: StudioUiState,
    settings: AppSettingsState,
    presets: List<StudioPresetEntity>,
    skills: List<SkillEntity>,
    onProjectNameChange: (String) -> Unit,
    onProductNotesChange: (String) -> Unit,
    onSlotMediaPicked: (String, Uri) -> Unit,
    onClearOrRemoveSlot: (String) -> Unit,
    onUpdateSlotNote: (String, String) -> Unit,
    onUpdateSlotCategory: (String, String) -> Unit,
    onAddExtraSlot: () -> Unit,
    onSelectRenderStyle: (RenderStyleOption) -> Unit,
    onSelectPersonType: (PersonTypeOption) -> Unit,
    onSelectDuration: (TargetDuration) -> Unit,
    onSelectAspectRatio: (AspectRatioOption) -> Unit,
    onSelectPreset: (String) -> Unit,
    onSelectCategoryFilter: (PresetCategory?) -> Unit,
    onToggleSkill: (String) -> Unit,
    onSkillFilterChange: (String) -> Unit,
    onSaveStudioAsTemplate: (String, PresetCategory, String) -> Unit,
    onGenerateClick: () -> Unit,
    onNewProjectClick: () -> Unit,
    onSelectOutputTab: (Int) -> Unit,
    onExportActiveProjectZip: (Uri) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToZipLibrary: () -> Unit,
    onCopied: (String) -> Unit
) {
    var showSaveTemplateDialog by remember { mutableStateOf(false) }
    var templateNameDraft by remember { mutableStateOf("") }
    var templateSummaryDraft by remember { mutableStateOf("") }
    var templateCategoryDraft by remember { mutableStateOf(PresetCategory.STUDIO_BG) }

    val stamp = remember { SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date()) }
    val exportActiveZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri -> uri?.let(onExportActiveProjectZip) }

    val hasUploadedModelSlot = state.referenceSlots.any {
        it.role == SlotRole.MODEL_PERSON && (it.thumbnailPath.isNotBlank() || it.localMediaPath.isNotBlank())
    }

    val filteredSkills = remember(skills, state.selectedCategoryFilter, state.skillFilterQuery) {
        val catFilter = state.selectedCategoryFilter
        val q = state.skillFilterQuery.trim().lowercase()
        skills.filter { skill ->
            val catOk = catFilter == null || PresetCategory.fromFolderOrCode(skill.category) == catFilter
            val queryOk = q.isBlank() ||
                skill.name.lowercase().contains(q) ||
                skill.slashCommand.lowercase().contains(q) ||
                skill.summary.lowercase().contains(q) ||
                skill.category.lowercase().contains(q)
            catOk && queryOk
        }
    }

    if (showSaveTemplateDialog) {
        AlertDialog(
            onDismissRequest = { showSaveTemplateDialog = false },
            containerColor = KruzenSurfaceElevated,
            title = { Text("Simpan Konfigurasi sebagai Template") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Menyimpan gaya visual, tipe model, preset studio, & ${state.selectedSkillIds.size} preset pilihan ke template kustom yang bisa diekspor ke JSON.",
                        style = MaterialTheme.typography.bodySmall,
                        color = KruzenTextSecondary
                    )
                    OutlinedTextField(
                        value = templateNameDraft,
                        onValueChange = { templateNameDraft = it },
                        label = { Text("Nama Template") },
                        placeholder = { Text("Contoh: OOTD Mirror LED Racun") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = kruzenTextFieldColors()
                    )
                    OutlinedTextField(
                        value = templateSummaryDraft,
                        onValueChange = { templateSummaryDraft = it },
                        label = { Text("Ringkasan Singkat") },
                        placeholder = { Text("Mirror POV + teks belakang + VO racun") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = kruzenTextFieldColors()
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PresetCategory.entries.forEach { cat ->
                            SelectablePill(
                                label = "${cat.code} • ${cat.shortTitle}",
                                selected = templateCategoryDraft == cat,
                                onClick = { templateCategoryDraft = cat }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveStudioAsTemplate(
                            templateNameDraft,
                            templateCategoryDraft,
                            templateSummaryDraft
                        )
                        templateNameDraft = ""
                        templateSummaryDraft = ""
                        showSaveTemplateDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KruzenLavender,
                        contentColor = KruzenOnLavender
                    )
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveTemplateDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Studio Banner Header
            item {
                TonalCard(contentPadding = PaddingValues(0.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(104.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_studio_banner_1797149988128),
                            contentDescription = "Banner Kruzen Affiliate Studio v3.0",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            KruzenBg.copy(alpha = 0.92f),
                                            KruzenBg.copy(alpha = 0.58f)
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Kruzen Affiliate Studio v3.0",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (state.editingProjectId != null) {
                                        "Mode Edit Proyek • ${settings.selectedModel.displayName}"
                                    } else {
                                        "Multi-Slot Studio • ${settings.selectedModel.displayName} (Ganti)"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KruzenLavender,
                                    modifier = Modifier.clickable(onClick = onNavigateToSettings)
                                )
                            }
                            if (state.editingProjectId != null) {
                                OutlinedButton(
                                    onClick = onNewProjectClick,
                                    modifier = Modifier.testTag("studio_new_project_button"),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, KruzenHairline),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.NoteAdd,
                                        contentDescription = "Proyek Baru",
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Baru", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }

            // API Key Warning Strip when empty
            if (settings.apiKey.isBlank()) {
                item {
                    TonalCard(
                        containerColor = KruzenErrorContainer,
                        borderColor = KruzenError.copy(alpha = 0.35f),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Key,
                                    contentDescription = null,
                                    tint = KruzenError,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Gemini API Key Belum Diisi",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = KruzenOnErrorContainer
                                    )
                                    Text(
                                        text = "Masukkan key AIza… di tab Pengaturan untuk mulai meracik.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = KruzenOnErrorContainer.copy(alpha = 0.85f)
                                    )
                                }
                            }
                            TextButton(
                                onClick = onNavigateToSettings,
                                modifier = Modifier.testTag("studio_goto_settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Settings,
                                    contentDescription = "Buka Pengaturan",
                                    tint = KruzenOnErrorContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Atur", color = KruzenOnErrorContainer)
                            }
                        }
                    }
                }
            }

            // 2. Dynamic Multi-Slot Multimodal Reference Input (Photo & Video)
            item {
                StudioReferenceSlotsCard(
                    slots = state.referenceSlots,
                    processingSlotIds = state.processingSlotIds,
                    onPickMedia = onSlotMediaPicked,
                    onClearOrRemoveSlot = onClearOrRemoveSlot,
                    onUpdateSlotNote = onUpdateSlotNote,
                    onUpdateSlotCategory = onUpdateSlotCategory,
                    onAddExtraSlot = onAddExtraSlot
                )
            }

            // 3. Visual Render Style & Model/Person Casting Selector
            item {
                VisualAndCastingSelectorCard(
                    selectedRenderStyle = state.selectedRenderStyle,
                    selectedPersonType = state.selectedPersonType,
                    hasUploadedModelSlot = hasUploadedModelSlot,
                    onSelectRenderStyle = onSelectRenderStyle,
                    onSelectPersonType = onSelectPersonType
                )
            }

            // 4. Project Info, Duration & Aspect Ratio
            item {
                TonalCard {
                    SectionHeader(
                        title = "Parameter Produk & Video",
                        subtitle = "Detail produk, durasi klip, dan rasio layar",
                        icon = Icons.Filled.Tune
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = state.projectName,
                        onValueChange = onProjectNameChange,
                        label = { Text("Nama Proyek / Produk") },
                        placeholder = { Text("Contoh: Jaket Crop Oversize Katun Fleece") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("studio_project_name_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = kruzenTextFieldColors()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = state.productNotes,
                        onValueChange = onProductNotesChange,
                        label = { Text("Catatan Keunggulan / Detail Promo") },
                        placeholder = { Text("Bahan tebal tidak panas, jahitan overdeck rapi, promo keranjang kuning") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("studio_product_notes_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = kruzenTextFieldColors()
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Durasi Video Target",
                        style = MaterialTheme.typography.labelLarge,
                        color = KruzenTextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TargetDuration.entries.forEach { dur ->
                            SelectablePill(
                                label = dur.shortLabel,
                                sublabel = "${dur.clipCount} Klip @5dtk",
                                selected = state.selectedDuration == dur,
                                onClick = { onSelectDuration(dur) },
                                modifier = Modifier.testTag("duration_${dur.name}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Rasio Aspek",
                        style = MaterialTheme.typography.labelLarge,
                        color = KruzenTextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AspectRatioOption.entries.forEach { ratio ->
                            SelectablePill(
                                label = ratio.ratio,
                                sublabel = ratio.platformHint.substringBefore(" /"),
                                selected = state.selectedAspectRatio == ratio,
                                onClick = { onSelectAspectRatio(ratio) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ratio_${ratio.ratio}")
                            )
                        }
                    }
                }
            }

            // 5. Studio Room Preset Selector (when Slot 3 Studio is empty or as guide)
            item {
                TonalCard {
                    SectionHeader(
                        title = "Preset Ruangan & Latar",
                        subtitle = "${presets.size} latar studio siap pakai (otomatis jika Slot 3 kosong)",
                        icon = Icons.Filled.AutoAwesome,
                        trailing = {
                            TextButton(onClick = onNavigateToZipLibrary) {
                                Icon(
                                    imageVector = Icons.Filled.FolderZip,
                                    contentDescription = "Preset & ZIP",
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Preset", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presets.forEach { preset ->
                            SelectablePill(
                                label = preset.name,
                                sublabel = if (preset.isBuiltIn) "Studio" else "ZIP",
                                selected = state.selectedPresetId == preset.id,
                                onClick = { onSelectPreset(preset.id) },
                                modifier = Modifier
                                    .widthIn(min = 148.dp, max = 220.dp)
                                    .testTag("preset_${preset.id}")
                            )
                        }
                    }
                }
            }

            // 6. Katalog 48+ Preset Berkotak (Grid Cards A-F)
            item {
                TonalCard {
                    SectionHeader(
                        title = "Katalog Preset Produksi",
                        subtitle = "${state.selectedSkillIds.size} dipilih dari ${skills.size} preset & template",
                        icon = Icons.Filled.GridView,
                        trailing = {
                            OutlinedButton(
                                onClick = { showSaveTemplateDialog = true },
                                modifier = Modifier.testTag("save_studio_as_template_button"),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, KruzenHairline),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.BookmarkAdd,
                                    contentDescription = "Simpan Template",
                                    tint = KruzenLavender,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Simpan Template",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KruzenLavender
                                )
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = state.skillFilterQuery,
                        onValueChange = onSkillFilterChange,
                        placeholder = { Text("Cari /text-behind-subject, /mirror-ootd, studio, audio…") },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = "Cari preset")
                        },
                        trailingIcon = {
                            if (state.skillFilterQuery.isNotBlank()) {
                                IconButton(onClick = { onSkillFilterChange("") }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Bersihkan")
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("studio_skill_filter_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = kruzenTextFieldColors()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    PresetCategoryFilterRow(
                        selectedCategory = state.selectedCategoryFilter,
                        totalCount = skills.size,
                        onSelectCategory = onSelectCategoryFilter
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    PresetGridCatalogSection(
                        skills = filteredSkills,
                        selectedIds = state.selectedSkillIds,
                        onCardClick = { skill -> onToggleSkill(skill.id) }
                    )
                }
            }

            // 7. Error Display + Generate CTA
            item {
                AnimatedVisibility(visible = !state.generationError.isNullOrBlank()) {
                    TonalCard(
                        containerColor = KruzenErrorContainer,
                        borderColor = KruzenError.copy(alpha = 0.4f),
                        contentPadding = PaddingValues(12.dp),
                        modifier = Modifier.padding(bottom = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.ErrorOutline,
                                contentDescription = null,
                                tint = KruzenError,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = state.generationError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = KruzenOnErrorContainer
                            )
                        }
                    }
                }

                Button(
                    onClick = onGenerateClick,
                    enabled = !state.isGenerating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("generate_prompt_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KruzenLavender,
                        contentColor = KruzenOnLavender
                    )
                ) {
                    if (state.isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = KruzenOnLavender,
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Meracik Produksi v3.0…",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Racik & Simpan Proyek v3.0",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 8. v3.0 Output Package (Master Prompt + 4 Tabs + ZIP Export)
            if (state.outputBundle != null) {
                item {
                    val safeSlug = state.projectName.ifBlank { "kruzen_project" }
                        .lowercase(Locale.ROOT)
                        .replace(Regex("[^a-z0-9]+"), "_")
                        .take(28)
                    StudioOutputSection(
                        bundle = state.outputBundle,
                        activeOutputTab = state.activeOutputTab,
                        onSelectOutputTab = onSelectOutputTab,
                        onExportProjectZipClick = {
                            exportActiveZipLauncher.launch("${safeSlug}_$stamp.zip")
                        },
                        onCopied = onCopied
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
fun kruzenTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = KruzenLavender,
    unfocusedBorderColor = KruzenHairline,
    focusedContainerColor = KruzenSurfaceElevated,
    unfocusedContainerColor = KruzenSurfaceElevated,
    focusedLabelColor = KruzenLavender,
    unfocusedLabelColor = KruzenTextSecondary,
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
    focusedPlaceholderColor = KruzenTextMuted,
    unfocusedPlaceholderColor = KruzenTextMuted
)
