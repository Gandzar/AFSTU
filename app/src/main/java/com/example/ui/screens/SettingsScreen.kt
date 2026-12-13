package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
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
import androidx.compose.ui.unit.dp
import com.example.data.local.AppSettingsState
import com.example.data.model.ApiLogEntry
import com.example.data.model.GeminiModelOption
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
import com.example.ui.theme.KruzenMint
import com.example.ui.theme.KruzenMintContainer
import com.example.ui.theme.KruzenOnErrorContainer
import com.example.ui.theme.KruzenOnLavender
import com.example.ui.theme.KruzenSurface
import com.example.ui.theme.KruzenSurfaceElevated
import com.example.ui.theme.KruzenTextMuted
import com.example.ui.theme.KruzenTextPrimary
import com.example.ui.theme.KruzenTextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(
    settings: AppSettingsState,
    diagnostics: DiagnosticsUiState,
    totalProjectCount: Int,
    logs: List<ApiLogEntry>,
    onSaveApiKey: (String) -> Unit,
    onSelectModel: (GeminiModelOption) -> Unit,
    onTestConnection: (String) -> Unit,
    onExportJsonUri: (Uri) -> Unit,
    onExportZipUri: (Uri) -> Unit,
    onImportBackupUri: (Uri, BackupImportMode) -> Unit,
    onClearLogs: () -> Unit
) {
    var keyDraft by remember { mutableStateOf(settings.apiKey) }
    var showApiKey by remember { mutableStateOf(false) }
    var pendingBackupUri by remember { mutableStateOf<Uri?>(null) }

    LaunchedEffect(settings.apiKey) {
        if (keyDraft.isBlank() && settings.apiKey.isNotBlank()) {
            keyDraft = settings.apiKey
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
            // Gemini API Key & Model Config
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

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Memory,
                            contentDescription = null,
                            tint = KruzenLavender,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Pemilihan Model AI",
                            style = MaterialTheme.typography.labelLarge,
                            color = KruzenTextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        GeminiModelOption.entries.forEach { model ->
                            SelectablePill(
                                label = model.displayName,
                                sublabel = "${model.modelId} • ${model.subtitle}",
                                selected = settings.selectedModel == model,
                                onClick = { onSelectModel(model) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("select_model_${model.modelId}")
                            )
                        }
                    }
                }
            }

            // Mass Backup & Restore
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

            // Diagnostics Log Panel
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
                                text = "Belum ada log aktivitas. Tekan 'Tes Koneksi API' atau racik proyek untuk memantau status.",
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
