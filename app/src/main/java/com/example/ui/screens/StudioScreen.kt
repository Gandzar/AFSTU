package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.AppSettingsState
import com.example.data.local.SkillEntity
import com.example.data.local.StudioPresetEntity
import com.example.data.model.AspectRatioOption
import com.example.data.model.TargetDuration
import com.example.ui.StudioUiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.SelectablePill
import com.example.ui.components.TagBadge
import com.example.ui.components.TonalCard
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.KruzenBg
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
import com.example.ui.theme.KruzenTextSecondary
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudioScreen(
    state: StudioUiState,
    settings: AppSettingsState,
    presets: List<StudioPresetEntity>,
    skills: List<SkillEntity>,
    onProjectNameChange: (String) -> Unit,
    onProductNotesChange: (String) -> Unit,
    onProductPhotoPicked: (android.net.Uri) -> Unit,
    onClearProductPhoto: () -> Unit,
    onModelPhotoPicked: (android.net.Uri) -> Unit,
    onClearModelPhoto: () -> Unit,
    onSelectDuration: (TargetDuration) -> Unit,
    onSelectAspectRatio: (AspectRatioOption) -> Unit,
    onSelectPreset: (String) -> Unit,
    onToggleSkill: (String) -> Unit,
    onSkillFilterChange: (String) -> Unit,
    onGenerateClick: () -> Unit,
    onNewProjectClick: () -> Unit,
    onSelectOutputTab: (Int) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToZipLibrary: () -> Unit,
    onCopied: (String) -> Unit
) {
    val productPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let(onProductPhotoPicked) }

    val modelPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let(onModelPhotoPicked) }

    val filteredSkills = if (state.skillFilterQuery.isBlank()) {
        skills
    } else {
        val q = state.skillFilterQuery.trim().lowercase()
        skills.filter {
            it.name.lowercase().contains(q) ||
                it.slashCommand.lowercase().contains(q) ||
                it.category.lowercase().contains(q)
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Studio Banner Header
            item {
                TonalCard(contentPadding = PaddingValues(0.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(106.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_studio_banner_1797149988128),
                            contentDescription = "Banner Kruzen Affiliate Studio",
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
                                            KruzenBg.copy(alpha = 0.55f)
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
                                    text = "Kruzen Affiliate Studio",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (state.editingProjectId != null) {
                                        "Mode Edit Proyek • ${settings.selectedModel.displayName}"
                                    } else {
                                        "AFSKIL Studio • ${settings.selectedModel.displayName} (Ganti)"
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

            // Slot 1 & Slot 2 Photo Uploaders
            item {
                TonalCard {
                    SectionHeader(
                        title = "Input Referensi Multimodal",
                        subtitle = "Kompresi otomatis WebP maks 1024px hemat memori",
                        icon = Icons.Filled.AddPhotoAlternate
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PhotoSlotBox(
                            modifier = Modifier.weight(1f),
                            title = "Slot 1 • Produk",
                            badgeText = "Wajib",
                            badgeHighlight = true,
                            imagePath = state.productImagePath,
                            metaText = state.productImageMeta,
                            isCompressing = state.isCompressingProduct,
                            placeholderIcon = Icons.Filled.Inventory2,
                            testTag = "pick_product_photo_button",
                            onPickClick = {
                                productPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onClearClick = onClearProductPhoto
                        )
                        PhotoSlotBox(
                            modifier = Modifier.weight(1f),
                            title = "Slot 2 • Model",
                            badgeText = "Opsional",
                            badgeHighlight = false,
                            imagePath = state.modelImagePath,
                            metaText = state.modelImageMeta,
                            isCompressing = state.isCompressingModel,
                            placeholderIcon = Icons.Filled.Face,
                            testTag = "pick_model_photo_button",
                            onPickClick = {
                                modelPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onClearClick = onClearModelPhoto
                        )
                    }
                }
            }

            // Project Info & Parameters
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
                        placeholder = { Text("Contoh: Serum Vitamin C Glow 30ml") },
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
                        label = { Text("Catatan Keunggulan Singkat") },
                        placeholder = { Text("Tekstur ringan, botol kaca amber, promo keranjang kuning") },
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

            // Preset Ruangan & Pencahayaan (database.json)
            item {
                TonalCard {
                    SectionHeader(
                        title = "Preset Ruangan & Fusion",
                        subtitle = "${presets.size} preset studio tersedia",
                        icon = Icons.Filled.AutoAwesome,
                        trailing = {
                            TextButton(onClick = onNavigateToZipLibrary) {
                                Icon(
                                    imageVector = Icons.Filled.FolderZip,
                                    contentDescription = "Pustaka ZIP",
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("ZIP", style = MaterialTheme.typography.labelMedium)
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
                                sublabel = if (preset.isBuiltIn) "Bawaan" else "ZIP Preset",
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

            // Multi-Select Skill Chips / Slash-Command Selector
            item {
                TonalCard {
                    SectionHeader(
                        title = "Skill & Slash-Command",
                        subtitle = "${state.selectedSkillIds.size} dipilih dari ${skills.size} skill",
                        icon = Icons.Filled.Tune
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = state.skillFilterQuery,
                        onValueChange = onSkillFilterChange,
                        placeholder = { Text("Cari /faceless, /jj, lighting, camera…") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Cari skill"
                            )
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
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        filteredSkills.forEach { skill ->
                            SelectablePill(
                                label = skill.name,
                                monoPrefix = skill.slashCommand,
                                selected = state.selectedSkillIds.contains(skill.id),
                                onClick = { onToggleSkill(skill.id) },
                                modifier = Modifier.testTag("skill_chip_${skill.id}")
                            )
                        }
                    }
                }
            }

            // Error display + Generate CTA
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
                            text = "Meracik Prompt Multimodal…",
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
                            text = "Racik & Simpan Proyek",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Inline 3-Tab Output when generated or opened from Projects
            if (state.outputBundle != null) {
                item {
                    StudioOutputSection(
                        bundle = state.outputBundle,
                        activeOutputTab = state.activeOutputTab,
                        onSelectOutputTab = onSelectOutputTab,
                        onCopied = onCopied
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun PhotoSlotBox(
    modifier: Modifier,
    title: String,
    badgeText: String,
    badgeHighlight: Boolean,
    imagePath: String?,
    metaText: String,
    isCompressing: Boolean,
    placeholderIcon: ImageVector,
    testTag: String,
    onPickClick: () -> Unit,
    onClearClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(KruzenSurfaceElevated)
            .border(1.dp, KruzenHairline, RoundedCornerShape(14.dp))
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(4.dp))
            TagBadge(
                text = badgeText,
                containerColor = if (badgeHighlight) KruzenLavenderContainer else KruzenSurface,
                textColor = if (badgeHighlight) KruzenOnLavenderContainer else KruzenTextSecondary
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(KruzenSurface)
                .border(1.dp, KruzenHairline, RoundedCornerShape(12.dp))
                .clickable(onClick = onPickClick)
                .testTag(testTag),
            contentAlignment = Alignment.Center
        ) {
            when {
                isCompressing -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = KruzenLavender,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Kompresi…",
                            style = MaterialTheme.typography.labelSmall,
                            color = KruzenTextSecondary
                        )
                    }
                }
                !imagePath.isNullOrBlank() -> {
                    AsyncImage(
                        model = File(imagePath),
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    IconButton(
                        onClick = onClearClick,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(KruzenBg.copy(alpha = 0.78f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Hapus foto",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                else -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Icon(
                            imageVector = placeholderIcon,
                            contentDescription = title,
                            tint = KruzenLavender,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Ketuk Pilih Foto",
                            style = MaterialTheme.typography.labelMedium,
                            color = KruzenTextSecondary
                        )
                    }
                }
            }
        }

        if (metaText.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = metaText,
                fontFamily = JetBrainsMono,
                style = MaterialTheme.typography.labelSmall,
                color = KruzenMint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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
