package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.example.ui.DiagnosticsUiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.SelectablePill
import com.example.ui.components.TagBadge
import com.example.ui.components.TonalCard
import com.example.ui.theme.JetBrainsMono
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ZipLibraryScreen(
    settings: AppSettingsState,
    diagnostics: DiagnosticsUiState,
    presets: List<StudioPresetEntity>,
    skills: List<SkillEntity>,
    onImportZipUri: (android.net.Uri) -> Unit,
    onResetDefaults: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf("Semua") }
    var inspectedSkill by remember { mutableStateOf<SkillEntity?>(null) }

    val zipPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(onImportZipUri) }

    val categories = remember(skills) {
        listOf("Semua") + skills.map { it.category }.distinct().sorted()
    }
    val filteredSkills = remember(skills, selectedCategory) {
        if (selectedCategory == "Semua") skills
        else skills.filter { it.category == selectedCategory }
    }

    if (inspectedSkill != null) {
        val skill = inspectedSkill!!
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { inspectedSkill = null },
            sheetState = sheetState,
            containerColor = KruzenSurfaceElevated
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TagBadge(
                        text = skill.slashCommand,
                        containerColor = KruzenLavenderContainer,
                        textColor = KruzenOnLavenderContainer,
                        isMono = true
                    )
                    TagBadge(text = skill.category.uppercase())
                    TagBadge(
                        text = if (skill.isBuiltIn) "Bawaan" else "ZIP Impor",
                        containerColor = KruzenMintContainer,
                        textColor = KruzenMint
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = skill.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = KruzenTextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = skill.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = KruzenTextSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))
                TonalCard(contentPadding = PaddingValues(14.dp)) {
                    Text(
                        text = skill.markdownContent,
                        fontFamily = JetBrainsMono,
                        style = MaterialTheme.typography.bodySmall,
                        color = KruzenTextPrimary
                    )
                }
            }
        }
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ZIP Importer Card
            item {
                TonalCard {
                    SectionHeader(
                        title = "Pustaka Plugin ZIP",
                        subtitle = "Ekstrak AFSKIL-main.zip lokal tanpa server luar",
                        icon = Icons.Filled.FolderZip
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Memindai otomatis fusion/presets/database.json serta seluruh SKILL.md di folder studio/, camera/, lighting/, pose/, action/, faceless/, faceswap/, jj/, silent/, voice/, hook/, copy/, outfit/, product/, speed/, dan transition/.",
                        style = MaterialTheme.typography.bodySmall,
                        color = KruzenTextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TagBadge(
                            text = "${presets.size} Preset Studio",
                            containerColor = KruzenLavenderContainer,
                            textColor = KruzenOnLavenderContainer
                        )
                        TagBadge(
                            text = "${skills.size} Skill Modules",
                            containerColor = KruzenMintContainer,
                            textColor = KruzenMint
                        )
                        if (settings.lastImportedZipName.isNotBlank()) {
                            TagBadge(
                                text = settings.lastImportedZipName,
                                isMono = true
                            )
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

                    Spacer(modifier = Modifier.height(14.dp))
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
                                Icon(
                                    imageVector = Icons.Filled.UploadFile,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Impor .ZIP",
                                    fontWeight = FontWeight.SemiBold
                                )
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
                            Icon(
                                imageVector = Icons.Filled.RestartAlt,
                                contentDescription = "Reset bawaan",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Bawaan")
                        }
                    }
                }
            }

            // Studio Presets List (database.json)
            item {
                TonalCard {
                    SectionHeader(
                        title = "Preset Ruangan & Fusion (database.json)",
                        subtitle = "Otomatis tersedia di dropdown Studio",
                        icon = Icons.Filled.AutoAwesome
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        presets.forEach { preset ->
                            TonalCard(
                                containerColor = KruzenSurfaceElevated,
                                contentPadding = PaddingValues(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = preset.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = KruzenLavender
                                    )
                                    TagBadge(
                                        text = if (preset.isBuiltIn) "Built-in" else "ZIP",
                                        containerColor = if (preset.isBuiltIn) KruzenLavenderContainer else KruzenMintContainer,
                                        textColor = if (preset.isBuiltIn) KruzenOnLavenderContainer else KruzenMint
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${preset.roomStyle} • ${preset.lightingSetup}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KruzenTextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Category Filter for SKILL.md
            item {
                TonalCard {
                    SectionHeader(
                        title = "Modul SKILL.md Terekstrak",
                        subtitle = "Ketuk kartu untuk melihat isi aturan SKILL.md",
                        icon = Icons.Filled.Code
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { cat ->
                            SelectablePill(
                                label = cat,
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat }
                            )
                        }
                    }
                }
            }

            items(items = filteredSkills, key = { it.id }) { skill ->
                TonalCard(
                    modifier = Modifier.clickable { inspectedSkill = skill },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            TagBadge(
                                text = skill.slashCommand,
                                containerColor = KruzenLavenderContainer,
                                textColor = KruzenOnLavenderContainer,
                                isMono = true
                            )
                            Text(
                                text = skill.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = KruzenTextPrimary
                            )
                        }
                        TagBadge(
                            text = if (skill.isBuiltIn) "Built-in" else "ZIP",
                            containerColor = KruzenSurfaceElevated,
                            textColor = KruzenMint
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = skill.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = KruzenTextSecondary
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}
