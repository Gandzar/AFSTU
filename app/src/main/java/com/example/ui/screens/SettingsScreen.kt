package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AppSettingsState
import com.example.data.model.ApiLogEntry
import com.example.data.model.GeminiModelInfo
import com.example.data.model.LogLevel
import com.example.engine.BackupImportMode
import com.example.ui.DiagnosticsUiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.SelectablePill
import com.example.ui.components.TagBadge
import com.example.ui.components.TonalCard
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.KruzenAmber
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
import com.example.ui.theme.KruzenSurface
import com.example.ui.theme.KruzenSurfaceElevated
import com.example.ui.theme.KruzenTextMuted
import com.example.ui.theme.KruzenTextPrimary
import com.example.ui.theme.KruzenTextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettingsState,
    diagnostics: DiagnosticsUiState,
    totalProjectCount: Int,
    logs: List<ApiLogEntry>,
    onSaveApiKey: (String) -> Unit,
    onSelectModelId: (String) -> Unit,
    onSyncModels: (String) -> Unit,
    onTestConnection: (String) -> Unit,
    onExportJsonUri: (Uri) -> Unit,
    onExportZipUri: (Uri) -> Unit,
    onImportBackupUri: (Uri, BackupImportMode) -> Unit,
    onExportTemplatesJsonUri: (Uri, Boolean) -> Unit,
    onImportTemplatesJsonUri: (Uri, BackupImportMode) -> Unit,
    onClearLogs: () -> Unit
) {
    var keyDraft by remember { mutableStateOf(settings.apiKey) }
    var showApiKey by remember { mutableStateOf(false) }
    var modelSearchQuery by remember { mutableStateOf("") }
    var selectedFamilyFilter by remember { mutableStateOf("Semua") }
    var customModelDraft by remember { mutableStateOf("") }
    var pendingBackupUri by remember { mutableStateOf<Uri?>(null) }
    var pendingTemplateJsonUri by remember { mutableStateOf<Uri?>(null) }
    var exportIncludeBuiltIn by remember { mutableStateOf(true) }

    LaunchedEffect(settings.apiKey) {
        if (keyDraft.isBlank() && settings.apiKey.isNotBlank()) {
            keyDraft = settings.apiKey
        }
    }

    val availableModels = settings.availableModels
    val families = remember(availableModels) {
        val distinct = availableModels.mapNotNull { it.family.takeIf { f -> f.isNotBlank() } }.distinct()
        listOf("Semua") + distinct
    }
    val filteredModels = remember(availableModels, modelSearchQuery, selectedFamilyFilter) {
        val q = modelSearchQuery.trim().lowercase()
        availableModels.filter { model ->
            val matchesFamily = selectedFamilyFilter == "Semua" || model.family == selectedFamilyFilter
            val matchesQuery = q.isBlank() ||
                model.modelId.lowercase().contains(q) ||
                model.displayName.lowercase().contains(q) ||
                model.subtitle.lowercase().contains(q)
            matchesFamily && matchesQuery
        }
    }

    val stamp = remember { SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date()) }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let(onExportJsonUri) }

    val exportZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri -> uri?.let(onExportZipUri) }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pendingBackupUri = uri
        }
    }

    val exportTemplatesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            onExportTemplatesJsonUri(uri, exportIncludeBuiltIn)
        }
    }

    val importTemplatesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pendingTemplateJsonUri = uri
        }
    }

    if (pendingBackupUri != null) {
        val targetUri = pendingBackupUri!!
        AlertDialog(
            onDismissRequest = { pendingBackupUri = null },
            containerColor = KruzenSurfaceElevated,
            title = { Text("Pilih Mode Impor Backup") },
            text = {
                Text(
                    "Pilih Gabung (Merge) untuk menambahkan proyek dari backup tanpa menimpa proyek lama, atau Timpa (Replace) untuk mengganti seluruh workspace saat ini."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onImportBackupUri(targetUri, BackupImportMode.MERGE)
                        pendingBackupUri = null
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
                    TextButton(onClick = { pendingBackupUri = null }) {
                        Text("Batal")
                    }
                    TextButton(
                        onClick = {
                            onImportBackupUri(targetUri, BackupImportMode.REPLACE)
                            pendingBackupUri = null
                        }
                    ) {
                        Text("Timpa (Replace)", color = KruzenError)
                    }
                }
            }
        )
    }

    if (pendingTemplateJsonUri != null) {
        val targetUri = pendingTemplateJsonUri!!
        AlertDialog(
            onDismissRequest = { pendingTemplateJsonUri = null },
            containerColor = KruzenSurfaceElevated,
            title = { Text("Impor Template (.JSON)") },
            text = {
                Text("Pilih Gabung untuk menambahkan template dari JSON ke koleksi saat ini, atau Timpa untuk mengganti template kustom.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onImportTemplatesJsonUri(targetUri, BackupImportMode.MERGE)
                        pendingTemplateJsonUri = null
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
                    TextButton(onClick = { pendingTemplateJsonUri = null }) {
                        Text("Batal")
                    }
                    TextButton(
                        onClick = {
                            onImportTemplatesJsonUri(targetUri, BackupImportMode.REPLACE)
                            pendingTemplateJsonUri = null
                        }
                    ) {
                        Text("Timpa Kustom", color = KruzenError)
                    }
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
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Gemini API Key & Connection Test
            item {
                TonalCard {
                    SectionHeader(
                        title = "Koneksi Gemini API Mandiri",
                        subtitle = "Key tersimpan lokal di perangkat Anda",
                        icon = Icons.Filled.Key
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = keyDraft,
                        onValueChange = { keyDraft = it },
                        label = { Text("Gemini API Key") },
                        placeholder = { Text("AIzaSy…") },
                        singleLine = true,
                        visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(
                                onClick = { showApiKey = !showApiKey },
                                modifier = Modifier.testTag("toggle_api_key_visibility")
                            ) {
                                Icon(
                                    imageVector = if (showApiKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = if (showApiKey) "Sembunyikan key" else "Tampilkan key"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_api_key_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = kruzenTextFieldColors()
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onSaveApiKey(keyDraft) },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("save_api_key_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, KruzenHairline)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Save,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Simpan Key")
                        }

                        Button(
                            onClick = { onTestConnection(keyDraft) },
                            enabled = !diagnostics.isTestingConnection,
                            modifier = Modifier
                                .weight(1.2f)
                                .height(46.dp)
                                .testTag("test_api_connection_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = KruzenLavender,
                                contentColor = KruzenOnLavender
                            )
                        ) {
                            if (diagnostics.isTestingConnection) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = KruzenOnLavender,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Menguji…")
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.NetworkCheck,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Tes Koneksi API", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    if (!diagnostics.connectionMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        TonalCard(
                            containerColor = if (diagnostics.connectionIsError) KruzenErrorContainer else KruzenMintContainer,
                            borderColor = (if (diagnostics.connectionIsError) KruzenError else KruzenMint).copy(alpha = 0.4f),
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (diagnostics.connectionIsError) Icons.Filled.ErrorOutline else Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = if (diagnostics.connectionIsError) KruzenError else KruzenMint,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = diagnostics.connectionMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (diagnostics.connectionIsError) KruzenOnErrorContainer else KruzenTextPrimary
                                )
                            }
                        }
                    }
                }
            }

            // 2. Live Model Catalog & Custom Model Selector
            item {
                TonalCard {
                    SectionHeader(
                        title = "Model AI Gemini Terbaru",
                        subtitle = "${availableModels.size} model multimodal tersedia",
                        icon = Icons.Filled.Memory,
                        trailing = {
                            OutlinedButton(
                                onClick = { onSyncModels(keyDraft) },
                                enabled = !diagnostics.isSyncingModels,
                                modifier = Modifier.testTag("sync_models_button"),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, KruzenHairline),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                if (diagnostics.isSyncingModels) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        color = KruzenLavender,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Sinkron…", style = MaterialTheme.typography.labelMedium)
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Sync,
                                        contentDescription = "Sinkronkan API",
                                        tint = KruzenLavender,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Sinkronkan API",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = KruzenLavender
                                    )
                                }
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Active Model Indicator
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(KruzenLavenderContainer.copy(alpha = 0.65f))
                            .border(1.dp, KruzenLavender.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Model Aktif Saat Ini",
                                style = MaterialTheme.typography.labelMedium,
                                color = KruzenOnLavenderContainer.copy(alpha = 0.8f)
                            )
                            Text(
                                text = settings.selectedModel.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                color = KruzenOnLavenderContainer
                            )
                        }
                        TagBadge(
                            text = settings.selectedModel.modelId,
                            containerColor = KruzenSurface,
                            textColor = KruzenLavender,
                            isMono = true
                        )
                    }

                    if (!diagnostics.modelSyncMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        TonalCard(
                            containerColor = if (diagnostics.modelSyncIsError) KruzenErrorContainer else KruzenMintContainer,
                            borderColor = (if (diagnostics.modelSyncIsError) KruzenError else KruzenMint).copy(alpha = 0.4f),
                            contentPadding = PaddingValues(10.dp)
                        ) {
                            Text(
                                text = diagnostics.modelSyncMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (diagnostics.modelSyncIsError) KruzenOnErrorContainer else KruzenTextPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Search models
                    OutlinedTextField(
                        value = modelSearchQuery,
                        onValueChange = { modelSearchQuery = it },
                        placeholder = { Text("Cari model (mis. gemini-4, gemini-3.8, flash, pro)…") },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = "Cari model")
                        },
                        trailingIcon = {
                            if (modelSearchQuery.isNotBlank()) {
                                IconButton(onClick = { modelSearchQuery = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Bersihkan")
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("model_search_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = kruzenTextFieldColors()
                    )

                    if (families.size > 2) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            families.forEach { family ->
                                SelectablePill(
                                    label = family,
                                    selected = selectedFamilyFilter == family,
                                    onClick = { selectedFamilyFilter = family }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        filteredModels.forEach { model ->
                            ModelOptionCard(
                                model = model,
                                selected = settings.selectedModel.modelId == model.modelId,
                                onClick = { onSelectModelId(model.modelId) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Custom Model ID manual input
                    Text(
                        text = "Atau Masukkan ID Model Kustom",
                        style = MaterialTheme.typography.labelLarge,
                        color = KruzenTextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = customModelDraft,
                            onValueChange = { customModelDraft = it },
                            placeholder = { Text("Contoh: gemini-4-carbon") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("custom_model_input"),
                            shape = RoundedCornerShape(12.dp),
                            colors = kruzenTextFieldColors()
                        )
                        Button(
                            onClick = {
                                onSelectModelId(customModelDraft)
                                customModelDraft = ""
                            },
                            enabled = customModelDraft.isNotBlank(),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("apply_custom_model_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = KruzenLavender,
                                contentColor = KruzenOnLavender
                            )
                        ) {
                            Text("Pakai", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // 3. Mass Backup & Restore
            item {
                TonalCard {
                    SectionHeader(
                        title = "Backup & Restore Massal",
                        subtitle = "$totalProjectCount proyek siap diekspor beserta gambar",
                        icon = Icons.Filled.Backup
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { exportJsonLauncher.launch("kruzen_backup_$stamp.json") },
                            enabled = !diagnostics.isBackupBusy && totalProjectCount > 0,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("export_json_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, KruzenHairline)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Download,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ekspor .JSON")
                        }

                        OutlinedButton(
                            onClick = { exportZipLauncher.launch("kruzen_backup_$stamp.zip") },
                            enabled = !diagnostics.isBackupBusy && totalProjectCount > 0,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("export_zip_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, KruzenHairline)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Download,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ekspor .ZIP")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            importBackupLauncher.launch(
                                arrayOf("application/json", "application/zip", "application/x-zip-compressed", "*/*")
                            )
                        },
                        enabled = !diagnostics.isBackupBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("import_backup_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KruzenSurfaceElevated,
                            contentColor = KruzenLavender
                        ),
                        border = BorderStroke(1.dp, KruzenHairline)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Restore,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Impor Backup Proyek (.JSON / .ZIP)")
                    }
                }
            }

            // 3B. Ekspor & Impor Template Preset (.JSON)
            item {
                TonalCard {
                    SectionHeader(
                        title = "Ekspor & Impor Template (.JSON)",
                        subtitle = "Simpan atau bagikan template bawaan maupun kustom",
                        icon = Icons.Filled.Backup
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                exportIncludeBuiltIn = true
                                exportTemplatesLauncher.launch("kruzen_all_templates_$stamp.json")
                            },
                            enabled = !diagnostics.isBackupBusy,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("settings_export_all_templates"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, KruzenHairline)
                        ) {
                            Icon(imageVector = Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ekspor Semua")
                        }

                        OutlinedButton(
                            onClick = {
                                exportIncludeBuiltIn = false
                                exportTemplatesLauncher.launch("kruzen_custom_templates_$stamp.json")
                            },
                            enabled = !diagnostics.isBackupBusy,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("settings_export_custom_templates"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, KruzenHairline)
                        ) {
                            Icon(imageVector = Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ekspor Kustom")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            importTemplatesLauncher.launch(arrayOf("application/json", "*/*"))
                        },
                        enabled = !diagnostics.isBackupBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_import_templates_json"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, KruzenLavender.copy(alpha = 0.45f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Restore,
                            contentDescription = null,
                            tint = KruzenLavender,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Impor Template (.JSON)", color = KruzenLavender)
                    }
                }
            }

            // 4. Diagnostics Log Panel
            item {
                TonalCard {
                    SectionHeader(
                        title = "Log Status & Error",
                        subtitle = "Riwayat aktivitas API, ZIP, dan backup",
                        icon = Icons.Filled.Terminal,
                        trailing = {
                            if (logs.isNotEmpty()) {
                                TextButton(onClick = onClearLogs) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteSweep,
                                        contentDescription = "Bersihkan log",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Bersihkan")
                                }
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (logs.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(KruzenSurfaceElevated)
                                .border(1.dp, KruzenHairline, RoundedCornerShape(12.dp))
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "Belum ada log aktivitas. Tekan 'Tes Koneksi API' atau 'Sinkronkan API' untuk memantau status.",
                                style = MaterialTheme.typography.bodySmall,
                                color = KruzenTextMuted
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            logs.take(15).forEach { entry ->
                                val levelColor = when (entry.level) {
                                    LogLevel.SUCCESS -> KruzenMint
                                    LogLevel.ERROR -> KruzenError
                                    LogLevel.WARNING -> KruzenAmber
                                    LogLevel.INFO -> KruzenLavender
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(KruzenSurface)
                                        .border(1.dp, KruzenHairline, RoundedCornerShape(10.dp))
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = entry.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = levelColor
                                        )
                                        TagBadge(
                                            text = entry.timestampFormatted,
                                            isMono = true
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = entry.detail,
                                        fontFamily = JetBrainsMono,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = KruzenTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModelOptionCard(
    model: GeminiModelInfo,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (selected) KruzenLavenderContainer else KruzenSurfaceElevated
    val border = if (selected) KruzenLavender.copy(alpha = 0.7f) else KruzenHairline

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(12.dp)
            .testTag("select_model_${model.modelId}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = model.displayName,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) KruzenOnLavenderContainer else KruzenTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TagBadge(
                    text = if (model.isSyncedFromApi) "Live API" else "Terbaru",
                    containerColor = if (model.isSyncedFromApi) KruzenMintContainer else KruzenSurface,
                    textColor = if (model.isSyncedFromApi) KruzenMint else KruzenLavender
                )
                if (model.inputTokenLimit >= 1000000) {
                    TagBadge(text = "1M ctx", isMono = true)
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = model.modelId,
            fontFamily = JetBrainsMono,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) KruzenOnLavenderContainer else KruzenLavender
        )
        if (model.subtitle.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = model.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (selected) KruzenOnLavenderContainer.copy(alpha = 0.85f) else KruzenTextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
