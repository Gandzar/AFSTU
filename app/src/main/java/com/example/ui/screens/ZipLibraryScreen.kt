package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AppSettingsState
import com.example.data.local.SkillEntity
import com.example.data.local.StudioPresetEntity
import com.example.data.model.PresetCategory
import com.example.engine.BackupImportMode
import com.example.ui.DiagnosticsUiState
import com.example.ui.components.PresetCategoryFilterRow
import com.example.ui.components.PresetGridCatalogSection
import com.example.ui.components.SectionHeader
import com.example.ui.components.TagBadge
import com.example.ui.components.TonalCard
import com.example.ui.theme.KruzenError
import com.example.ui.theme.KruzenErrorContainer
import com.example.ui.theme.KruzenHairline
import com.example.ui.theme.KruzenLavender
import com.example.ui.theme.KruzenLavenderContainer
import com.example.ui.theme.KruzenMint
import com.example.ui.theme.KruzenMintContainer
import com.example.ui.theme.KruzenOnErrorContainer
import com.example.ui.theme.KruzenOnLavender
import com.example.ui.theme.KruzenOnLavenderContainer
import com.example.ui.theme.KruzenSurfaceElevated
import com.example.ui.theme.KruzenTextPrimary
import com.example.ui.theme.KruzenTextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ZipLibraryScreen(
    settings: AppSettingsState,
    diagnostics: DiagnosticsUiState,
    presets: List<StudioPresetEntity>,
    skills: List<SkillEntity>,
    onImportZipUri: (Uri) -> Unit,
    onResetDefaults: () -> Unit,
    onExportTemplatesJsonUri: (Uri, Boolean) -> Unit,
    onImportTemplatesJsonUri: (Uri, BackupImportMode) -> Unit,
    onSaveCustomTemplate: (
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
    ) -> Unit,
    onDeleteCustomTemplate: (String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf<PresetCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var inspectedSkill by remember { mutableStateOf<SkillEntity?>(null) }
    var editorTargetSkill by remember { mutableStateOf<SkillEntity?>(null) }
    var showEditorSheet by remember { mutableStateOf(false) }
    var exportIncludeBuiltIn by remember { mutableStateOf(true) }
    var pendingImportJsonUri by remember { mutableStateOf<Uri?>(null) }

    val stamp = remember { SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date()) }

    val zipPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(onImportZipUri) }

    val exportTemplateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            onExportTemplatesJsonUri(uri, exportIncludeBuiltIn)
        }
    }

    val importTemplateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pendingImportJsonUri = uri
        }
    }

    val filteredSkills = remember(skills, selectedCategory, searchQuery) {
        val q = searchQuery.trim().lowercase()
        skills.filter { skill ->
            val catOk = selectedCategory == null || PresetCategory.fromFolderOrCode(skill.category) == selectedCategory
            val queryOk = q.isBlank() ||
                skill.name.lowercase().contains(q) ||
                skill.slashCommand.lowercase().contains(q) ||
                skill.summary.lowercase().contains(q)
            catOk && queryOk
        }
    }

    if (pendingImportJsonUri != null) {
        val targetUri = pendingImportJsonUri!!
        AlertDialog(
            onDismissRequest = { pendingImportJsonUri = null },
            containerColor = KruzenSurfaceElevated,
            title = { Text("Impor Template (.json)") },
            text = {
                Text("Pilih Gabung untuk menambahkan template dari JSON tanpa menghapus template kustom yang sudah ada, atau Timpa untuk mengganti template kustom lama.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onImportTemplatesJsonUri(targetUri, BackupImportMode.MERGE)
                        pendingImportJsonUri = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KruzenLavender,
                        contentColor = KruzenOnLavender
                    )
                ) {
                    Text("Gabung (Merge)")
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { pendingImportJsonUri = null }) {
                        Text("Batal")
                    }
                    TextButton(
                        onClick = {
                            onImportTemplatesJsonUri(targetUri, BackupImportMode.REPLACE)
                            pendingImportJsonUri = null
                        }
                    ) {
                        Text("Timpa Kustom", color = KruzenError)
                    }
                }
            }
        )
    }

    if (inspectedSkill != null) {
        PresetInspectBottomSheet(
            skill = inspectedSkill!!,
            onDismiss = { inspectedSkill = null },
            onEditCustom = { target ->
                inspectedSkill = null
                editorTargetSkill = target
                showEditorSheet = true
            },
            onDeleteCustom = { id ->
                inspectedSkill = null
                onDeleteCustomTemplate(id)
            }
        )
    }

    if (showEditorSheet) {
        TemplateEditorBottomSheet(
            editingSkill = editorTargetSkill,
            onDismiss = {
                showEditorSheet = false
                editorTargetSkill = null
            },
            onSave = { id, name, slash, cat, summary, renderHint, personHint, instructions, motionGuide, soundGuide ->
                onSaveCustomTemplate(id, name, slash, cat, summary, renderHint, personHint, instructions, motionGuide, soundGuide)
                showEditorSheet = false
                editorTargetSkill = null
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Custom Template Editor + JSON Export / Import
            item {
                val customCount = skills.count { it.isCustomTemplate }
                TonalCard {
                    SectionHeader(
                        title = "Template Bawaan & Kustom (.JSON)",
                        subtitle = "${skills.size} total (${customCount} template kustom)",
                        icon = Icons.Filled.GridView,
                        trailing = {
                            Button(
                                onClick = {
                                    editorTargetSkill = null
                                    showEditorSheet = true
                                },
                                modifier = Modifier.testTag("create_custom_template_button"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = KruzenLavender,
                                    contentColor = KruzenOnLavender
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Buat", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Anda bisa mengekspor seluruh 48+ template bawaan maupun template kustom ke berkas .json untuk dibagikan atau diimpor kembali.",
                        style = MaterialTheme.typography.bodySmall,
                        color = KruzenTextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                exportIncludeBuiltIn = true
                                exportTemplateLauncher.launch("kruzen_all_templates_$stamp.json")
                            },
                            enabled = !diagnostics.isBackupBusy,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("export_all_templates_json_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, KruzenHairline)
                        ) {
                            Icon(imageVector = Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Ekspor Semua", style = MaterialTheme.typography.labelMedium)
                        }

                        OutlinedButton(
                            onClick = {
                                exportIncludeBuiltIn = false
                                exportTemplateLauncher.launch("kruzen_custom_templates_$stamp.json")
                            },
                            enabled = !diagnostics.isBackupBusy && customCount > 0,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("export_custom_templates_json_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, KruzenHairline)
                        ) {
                            Icon(imageVector = Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Ekspor Kustom", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            importTemplateLauncher.launch(arrayOf("application/json", "*/*"))
                        },
                        enabled = !diagnostics.isBackupBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("import_templates_json_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, KruzenLavender.copy(alpha = 0.45f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.UploadFile,
                            contentDescription = null,
                            tint = KruzenLavender,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Impor Template (.json)", color = KruzenLavender, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // 2. Katalog 48+ Preset Berkotak (Grid View A-F)
            item {
                TonalCard {
                    SectionHeader(
                        title = "Katalog Preset & Template",
                        subtitle = "Ketuk kotak untuk lihat detail, edit, atau hapus template kustom",
                        icon = Icons.Filled.AutoAwesome
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Cari preset / template…") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Cari") },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Bersihkan")
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = kruzenTextFieldColors()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    PresetCategoryFilterRow(
                        selectedCategory = selectedCategory,
                        totalCount = skills.size,
                        onSelectCategory = { selectedCategory = it }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    PresetGridCatalogSection(
                        skills = filteredSkills,
                        selectedIds = emptySet(),
                        onCardClick = { inspectedSkill = it }
                    )
                }
            }

            // 3. ZIP Plugin AFSKIL-main.zip Importer
            item {
                TonalCard {
                    SectionHeader(
                        title = "Pustaka Plugin ZIP (AFSKIL)",
                        subtitle = "Ekstrak paket AFSKIL-main.zip lokal",
                        icon = Icons.Filled.FolderZip
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TagBadge(
                            text = "${presets.size} Studio Rooms",
                            containerColor = KruzenLavenderContainer,
                            textColor = KruzenOnLavenderContainer
                        )
                        TagBadge(
                            text = "${skills.size} Presets",
                            containerColor = KruzenMintContainer,
                            textColor = KruzenMint
                        )
                        if (settings.lastImportedZipName.isNotBlank()) {
                            TagBadge(text = settings.lastImportedZipName, isMono = true)
                        }
                    }

                    if (!diagnostics.zipStatusMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        TonalCard(
                            containerColor = if (diagnostics.zipStatusIsError) KruzenErrorContainer else KruzenMintContainer,
                            borderColor = (if (diagnostics.zipStatusIsError) KruzenError else KruzenMint).copy(alpha = 0.4f),
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (diagnostics.zipStatusIsError) Icons.Filled.ErrorOutline else Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = if (diagnostics.zipStatusIsError) KruzenError else KruzenMint,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = diagnostics.zipStatusMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (diagnostics.zipStatusIsError) KruzenOnErrorContainer else KruzenTextPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                zipPickerLauncher.launch(
                                    arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream", "*/*")
                                )
                            },
                            enabled = !diagnostics.isImportingZip,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("zip_import_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = KruzenLavender,
                                contentColor = KruzenOnLavender
                            )
                        ) {
                            if (diagnostics.isImportingZip) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = KruzenOnLavender,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Mengekstrak…")
                            } else {
                                Icon(imageVector = Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Impor AFSKIL .ZIP", fontWeight = FontWeight.SemiBold)
                            }
                        }

                        OutlinedButton(
                            onClick = onResetDefaults,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("zip_reset_defaults_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, KruzenHairline)
                        ) {
                            Icon(imageVector = Icons.Filled.RestartAlt, contentDescription = "Reset bawaan", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Bawaan")
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}
