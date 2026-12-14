package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.EditingBlueprint
import com.example.data.model.GeneratedPromptBundle
import com.example.data.model.VisualAnalysis
import com.example.ui.components.CopyMiniButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.TagBadge
import com.example.ui.components.TonalCard
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.KruzenAmber
import com.example.ui.theme.KruzenAmberContainer
import com.example.ui.theme.KruzenHairline
import com.example.ui.theme.KruzenLavender
import com.example.ui.theme.KruzenLavenderContainer
import com.example.ui.theme.KruzenMint
import com.example.ui.theme.KruzenMintContainer
import com.example.ui.theme.KruzenOnLavender
import com.example.ui.theme.KruzenOnLavenderContainer
import com.example.ui.theme.KruzenSurface
import com.example.ui.theme.KruzenSurfaceElevated
import com.example.ui.theme.KruzenTextPrimary
import com.example.ui.theme.KruzenTextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudioOutputSection(
    bundle: GeneratedPromptBundle,
    activeOutputTab: Int,
    onSelectOutputTab: (Int) -> Unit,
    onExportProjectZipClick: () -> Unit,
    onCopied: (String) -> Unit
) {
    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // KARTU 0 — Master Prompt Terpadu (All-in-One) + Ekspor Proyek ZIP
        TonalCard(
            borderColor = KruzenLavender.copy(alpha = 0.55f)
        ) {
            SectionHeader(
                title = "Kartu 0 • Master Prompt Terpadu",
                subtitle = "All-in-One siap tempel ke Veo / Flow / Kling / Sora",
                icon = Icons.Filled.AutoAwesome
            )
            Spacer(modifier = Modifier.height(10.dp))

            val masterText = bundle.masterPromptAllInOne.ifBlank {
                bundle.videoScenes.joinToString("\n") { "[${it.timeRange}] ${it.promptEn}" }
            }
            PromptCodeBox(text = masterText)

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        copyToClipboard(context, "Master Prompt Terpadu", masterText)
                        onCopied("Master Prompt Terpadu")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("copy_master_prompt_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KruzenLavender,
                        contentColor = KruzenOnLavender
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Salin Semua", fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = onExportProjectZipClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("export_studio_project_zip_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, KruzenLavender.copy(alpha = 0.5f))
                ) {
                    Icon(
                        imageVector = Icons.Filled.FolderZip,
                        contentDescription = null,
                        tint = KruzenLavender,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ekspor ZIP", color = KruzenLavender, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // 4-Tab Production Package
        TonalCard(contentPadding = PaddingValues(0.dp)) {
            val tabTitles = listOf("Scene Video", "Editan & Teks", "Suara & SFX", "Lookbook")
            val safeTab = activeOutputTab.coerceIn(0, tabTitles.lastIndex)

            ScrollableTabRow(
                selectedTabIndex = safeTab,
                containerColor = KruzenSurface,
                contentColor = KruzenLavender,
                edgePadding = 12.dp,
                indicator = { tabPositions ->
                    if (safeTab < tabPositions.size) {
                        SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[safeTab]),
                            height = 3.dp,
                            color = KruzenLavender
                        )
                    }
                },
                divider = { HorizontalDivider(color = KruzenHairline) }
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = safeTab == index,
                        onClick = { onSelectOutputTab(index) },
                        modifier = Modifier.testTag("output_tab_$index"),
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (safeTab == index) KruzenLavender else KruzenTextSecondary
                            )
                        }
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (safeTab) {
                    0 -> {
                        SectionHeader(
                            title = "Kartu 1..N • Scene Breakdown",
                            subtitle = "Dipecah per detik untuk Google Flow / Veo / Kling",
                            icon = Icons.Filled.MovieCreation
                        )
                        bundle.videoScenes.forEachIndexed { idx, scene ->
                            TonalCard(
                                containerColor = KruzenSurfaceElevated,
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TagBadge(
                                            text = scene.timeRange,
                                            containerColor = KruzenLavenderContainer,
                                            textColor = KruzenOnLavenderContainer,
                                            isMono = true
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = scene.segmentLabel,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = KruzenTextPrimary
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    CopyMiniButton(
                                        label = "Copy",
                                        testTag = "copy_video_$idx",
                                        onClick = {
                                            copyToClipboard(context, scene.timeRange, scene.promptEn)
                                            onCopied("Scene ${scene.timeRange}")
                                        }
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                DetailBullet("Visual & Aksi Subjek", scene.subjectAction)
                                Spacer(modifier = Modifier.height(6.dp))
                                DetailBullet("Pergerakan Kamera", scene.cameraMovement)
                                Spacer(modifier = Modifier.height(6.dp))
                                DetailBullet("Pencahayaan & Suasana", scene.lightingAtmosphere)
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Videocam,
                                        contentDescription = null,
                                        tint = KruzenMint,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Ready-to-Paste Video Prompt (EN)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = KruzenMint
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                PromptCodeBox(text = scene.promptEn)
                            }
                        }
                    }

                    1 -> {
                        EditingBlueprintTabContent(
                            blueprint = bundle.editingBlueprint,
                            onCopyGuide = { text ->
                                copyToClipboard(context, "Panduan Editan & Teks", text)
                                onCopied("Panduan Editan & Masking")
                            }
                        )
                    }

                    2 -> {
                        AudioVoSfxTabContent(
                            bundle = bundle,
                            context = context,
                            onCopied = onCopied
                        )
                    }

                    else -> {
                        VisualAnalysisCard(analysis = bundle.visualAnalysis)
                        Spacer(modifier = Modifier.height(4.dp))
                        SectionHeader(
                            title = "Lookbook Foto (${bundle.lookbookPrompts.size} Variasi)",
                            subtitle = "Siap tempel ke Whisk / Imagen / Midjourney",
                            icon = Icons.Filled.CameraAlt
                        )
                        bundle.lookbookPrompts.forEachIndexed { idx, item ->
                            TonalCard(
                                containerColor = KruzenSurfaceElevated,
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${idx + 1}. ${item.title}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = KruzenLavender,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    CopyMiniButton(
                                        label = "Copy",
                                        testTag = "copy_lookbook_$idx",
                                        onClick = {
                                            copyToClipboard(context, item.title, item.promptEn)
                                            onCopied("Prompt Lookbook #${idx + 1}")
                                        }
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    TagBadge(text = item.lensAndFraming)
                                    TagBadge(text = item.lightingSetup)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                PromptCodeBox(text = item.promptEn)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditingBlueprintTabContent(
    blueprint: EditingBlueprint,
    onCopyGuide: (String) -> Unit
) {
    val fullGuide = buildString {
        appendLine("=== PANDUAN EDITING & TEKS BELAKANG OBJEK ===")
        appendLine("Masking Layer: ${blueprint.maskingGuide}")
        appendLine("Font & Warna: ${blueprint.fontRecommendation}")
        appendLine("Intro/Outro: ${blueprint.introOutroAnimation}")
        appendLine("Callout Spek: ${blueprint.calloutPlacements}")
        appendLine("Tips Editor: ${blueprint.editorTips}")
    }

    SectionHeader(
        title = "Kartu Editan & Teks Animasi",
        subtitle = "Panduan layer CapCut / Alight Motion & teks belakang subjek",
        icon = Icons.Filled.Layers,
        trailing = {
            CopyMiniButton(
                label = "Salin",
                testTag = "copy_editing_blueprint_button",
                onClick = { onCopyGuide(fullGuide) }
            )
        }
    )

    TonalCard(
        containerColor = KruzenSurfaceElevated,
        contentPadding = PaddingValues(14.dp)
    ) {
        DetailBullet("Panduan Masking / Teks Belakang Objek", blueprint.maskingGuide.ifBlank { "Duplikat klip ke Overlay -> Cutout subjek -> sisipkan Teks Bold di tengah layer." })
        Spacer(modifier = Modifier.height(10.dp))
        DetailBullet("Rekomendasi Font, Warna & Glow", blueprint.fontRecommendation.ifBlank { "Plus Jakarta Sans ExtraBold / Anton + warna Putih/Lavender dengan bayangan lembut." })
        Spacer(modifier = Modifier.height(10.dp))
        DetailBullet("Animasi Intro, Transisi & End-Card", blueprint.introOutroAnimation.ifBlank { "Pop-up 0.2s pada hook + end-card CTA keranjang kuning berdenyut." })
        Spacer(modifier = Modifier.height(10.dp))
        DetailBullet("Zona Callout Spek & Promo Badge", blueprint.calloutPlacements.ifBlank { "Callout pointing ke kerah/saku di 1/3 kanan atas agar tidak tertutup teks TikTok." })
        Spacer(modifier = Modifier.height(10.dp))
        DetailBullet("Checklist Eksekusi Editor", blueprint.editorTips.ifBlank { "Pastikan teks aman di dalam safe-zone rasio 9:16." })
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AudioVoSfxTabContent(
    bundle: GeneratedPromptBundle,
    context: Context,
    onCopied: (String) -> Unit
) {
    val vo = bundle.voiceOverAndCopy
    val fullAudioCopy = buildString {
        appendLine("=== ON-SCREEN HOOKS (3 DETIK PERTAMA) ===")
        vo.onScreenHooks.forEachIndexed { i, h -> appendLine("${i + 1}. $h") }
        appendLine()
        appendLine("=== NASKAH VOICE-OVER ===")
        vo.voiceOverSegments.forEach { line ->
            appendLine("[${line.timeRange}] ${line.intonationCue}")
            appendLine(line.scriptId)
            appendLine()
        }
        appendLine("=== TIMELINE SFX & BGM ===")
        appendLine("BGM: ${vo.bgmRecommendation}")
        vo.sfxTimeline.forEach { sfx ->
            appendLine("[${sfx.timeRange}] ${sfx.sfxName} -> ${sfx.placementNote}")
        }
        appendLine()
        appendLine("=== CAPTION & TAGAR ===")
        appendLine(vo.affiliateCaption)
        appendLine(vo.hashtags.joinToString(" "))
    }

    SectionHeader(
        title = "Kartu Naskah Suara, VO & SFX",
        subtitle = "Narasi berintonasi, SFX timeline & BGM",
        icon = Icons.Filled.GraphicEq,
        trailing = {
            CopyMiniButton(
                label = "Salin Semua",
                testTag = "copy_all_vo_button",
                onClick = {
                    copyToClipboard(context, "Audio, VO & Caption", fullAudioCopy)
                    onCopied("Semua VO, SFX & Caption")
                }
            )
        }
    )

    if (vo.bgmRecommendation.isNotBlank()) {
        TonalCard(
            containerColor = KruzenLavenderContainer.copy(alpha = 0.55f),
            borderColor = KruzenLavender.copy(alpha = 0.45f),
            contentPadding = PaddingValues(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.MusicNote,
                    contentDescription = null,
                    tint = KruzenLavender,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Rekomendasi Musik Latar (BGM)",
                        style = MaterialTheme.typography.labelLarge,
                        color = KruzenOnLavenderContainer
                    )
                    Text(
                        text = vo.bgmRecommendation,
                        style = MaterialTheme.typography.bodySmall,
                        color = KruzenTextPrimary
                    )
                }
            }
        }
    }

    // 3 On-Screen Hooks
    TonalCard(
        containerColor = KruzenSurfaceElevated,
        contentPadding = PaddingValues(14.dp)
    ) {
        Text(
            text = "On-Screen Hook (3 Detik Pertama)",
            style = MaterialTheme.typography.titleSmall,
            color = KruzenAmber
        )
        Spacer(modifier = Modifier.height(8.dp))
        vo.onScreenHooks.forEachIndexed { idx, hook ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(KruzenSurface)
                    .border(1.dp, KruzenHairline, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${idx + 1}. $hook",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KruzenTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                CopyMiniButton(
                    label = "Copy",
                    testTag = "copy_hook_$idx",
                    onClick = {
                        copyToClipboard(context, "Hook ${idx + 1}", hook)
                        onCopied("Hook #${idx + 1}")
                    }
                )
            }
        }
    }

    // Synchronized Voice-Over
    TonalCard(
        containerColor = KruzenSurfaceElevated,
        contentPadding = PaddingValues(14.dp)
    ) {
        Text(
            text = "Naskah Voice-Over Tersinkron",
            style = MaterialTheme.typography.titleSmall,
            color = KruzenLavender
        )
        Spacer(modifier = Modifier.height(8.dp))
        vo.voiceOverSegments.forEach { line ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(KruzenSurface)
                    .border(1.dp, KruzenHairline, RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TagBadge(
                        text = line.timeRange,
                        containerColor = KruzenLavenderContainer,
                        textColor = KruzenOnLavenderContainer,
                        isMono = true
                    )
                    TagBadge(
                        text = line.intonationCue,
                        containerColor = KruzenMintContainer,
                        textColor = KruzenMint
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = line.scriptId,
                    style = MaterialTheme.typography.bodyMedium,
                    color = KruzenTextPrimary
                )
            }
        }
    }

    // SFX Timeline
    if (vo.sfxTimeline.isNotEmpty()) {
        TonalCard(
            containerColor = KruzenSurfaceElevated,
            contentPadding = PaddingValues(14.dp)
        ) {
            Text(
                text = "Timeline Efek Suara (SFX)",
                style = MaterialTheme.typography.titleSmall,
                color = KruzenMint
            )
            Spacer(modifier = Modifier.height(8.dp))
            vo.sfxTimeline.forEach { sfx ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(KruzenSurface)
                        .border(1.dp, KruzenHairline, RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TagBadge(
                        text = sfx.timeRange,
                        containerColor = KruzenLavenderContainer,
                        textColor = KruzenOnLavenderContainer,
                        isMono = true
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = sfx.sfxName,
                            style = MaterialTheme.typography.labelLarge,
                            color = KruzenTextPrimary
                        )
                        if (sfx.placementNote.isNotBlank()) {
                            Text(
                                text = sfx.placementNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = KruzenTextSecondary
                            )
                        }
                    }
                }
            }
        }
    }

    // Caption & Hashtags
    TonalCard(
        containerColor = KruzenSurfaceElevated,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Caption TikTok / Shopee & Tagar",
                style = MaterialTheme.typography.titleSmall,
                color = KruzenMint
            )
            CopyMiniButton(
                label = "Copy",
                testTag = "copy_caption_button",
                onClick = {
                    val txt = "${vo.affiliateCaption}\n\n${vo.hashtags.joinToString(" ")}"
                    copyToClipboard(context, "Caption", txt)
                    onCopied("Caption & Tagar")
                }
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = vo.affiliateCaption,
            style = MaterialTheme.typography.bodyMedium,
            color = KruzenTextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            vo.hashtags.forEach { tag ->
                TagBadge(
                    text = tag,
                    containerColor = KruzenAmberContainer,
                    textColor = KruzenAmber
                )
            }
        }
    }
}

@Composable
private fun VisualAnalysisCard(analysis: VisualAnalysis) {
    TonalCard(containerColor = KruzenSurfaceElevated) {
        SectionHeader(
            title = "Analisis Visual Produk Otomatis",
            subtitle = "Jangkar konsistensi visual di seluruh foto & klip",
            icon = Icons.Filled.Palette
        )
        Spacer(modifier = Modifier.height(12.dp))
        DetailBullet("Warna Dominan", analysis.dominantColors)
        Spacer(modifier = Modifier.height(6.dp))
        DetailBullet("Tekstur & Bahan", analysis.materialTexture)
        Spacer(modifier = Modifier.height(6.dp))
        DetailBullet("Bentuk & Potongan", analysis.packagingShape)
        Spacer(modifier = Modifier.height(6.dp))
        DetailBullet("Pencahayaan Asli", analysis.originalLighting)
        Spacer(modifier = Modifier.height(6.dp))
        DetailBullet("Aturan Konsistensi", analysis.consistencyNotes)
    }
}

@Composable
private fun DetailBullet(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = KruzenLavender,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = KruzenTextPrimary
        )
    }
}

@Composable
private fun PromptCodeBox(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(KruzenSurface)
            .border(BorderStroke(1.dp, KruzenHairline), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(
            text = text,
            fontFamily = JetBrainsMono,
            style = MaterialTheme.typography.bodySmall,
            color = KruzenTextPrimary
        )
    }
}

fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
}
