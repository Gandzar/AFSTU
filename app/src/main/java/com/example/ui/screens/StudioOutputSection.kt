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
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
    onCopied: (String) -> Unit
) {
    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. Visual Analysis Card
        VisualAnalysisCard(analysis = bundle.visualAnalysis)

        // 2. 3-Tab Output Selector
        TonalCard(
            contentPadding = PaddingValues(0.dp)
        ) {
            val tabTitles = listOf("Foto Lookbook", "Video Detik", "VO & Caption")
            TabRow(
                selectedTabIndex = activeOutputTab,
                containerColor = KruzenSurface,
                contentColor = KruzenLavender,
                indicator = { tabPositions ->
                    if (activeOutputTab < tabPositions.size) {
                        SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[activeOutputTab]),
                            height = 3.dp,
                            color = KruzenLavender
                        )
                    }
                },
                divider = { HorizontalDivider(color = KruzenHairline) }
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = activeOutputTab == index,
                        onClick = { onSelectOutputTab(index) },
                        modifier = Modifier.testTag("output_tab_$index"),
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (activeOutputTab == index) KruzenLavender else KruzenTextSecondary
                            )
                        }
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (activeOutputTab) {
                    0 -> {
                        SectionHeader(
                            title = "Prompt Foto Lookbook & Katalog",
                            subtitle = "${bundle.lookbookPrompts.size} variasi siap tempel ke Whisk / Imagen / Midjourney",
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

                    1 -> {
                        SectionHeader(
                            title = "Prompt Video Detik-per-Detik",
                            subtitle = "Dipecah per rentang waktu untuk Google Flow / Veo / Kling",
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
                                            onCopied("Prompt Video ${scene.timeRange}")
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

                    2 -> {
                        val vo = bundle.voiceOverAndCopy
                        val fullVoAndCaption = buildString {
                            appendLine("=== ON-SCREEN HOOKS (3 DETIK PERTAMA) ===")
                            vo.onScreenHooks.forEachIndexed { i, h -> appendLine("${i + 1}. $h") }
                            appendLine()
                            appendLine("=== NASKAH VOICE-OVER ===")
                            vo.voiceOverSegments.forEach { line ->
                                appendLine("[${line.timeRange}] ${line.intonationCue}")
                                appendLine(line.scriptId)
                                appendLine()
                            }
                            appendLine("=== CAPTION & TAGAR ===")
                            appendLine(vo.affiliateCaption)
                            appendLine(vo.hashtags.joinToString(" "))
                        }

                        SectionHeader(
                            title = "Voice-Over & Caption Afiliasi",
                            subtitle = "Sinkron timestamp dengan penanda intonasi",
                            icon = Icons.Filled.GraphicEq,
                            trailing = {
                                Button(
                                    onClick = {
                                        copyToClipboard(context, "VO & Caption", fullVoAndCaption)
                                        onCopied("Semua VO & Caption")
                                    },
                                    modifier = Modifier.testTag("copy_all_vo_button"),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = KruzenLavender,
                                        contentColor = KruzenOnLavender
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ContentCopy,
                                        contentDescription = "Salin Semua",
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Salin Semua", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        )

                        // 3 On-Screen Hooks
                        TonalCard(
                            containerColor = KruzenSurfaceElevated,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Text(
                                text = "Pilihan On-Screen Hook (3 Detik Pertama)",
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

                        // Voice-over timestamp lines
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
                            vo.voiceOverSegments.forEachIndexed { idx, line ->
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
                }
            }
        }
    }
}

@Composable
private fun VisualAnalysisCard(analysis: VisualAnalysis) {
    TonalCard {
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
        DetailBullet("Bentuk Kemasan", analysis.packagingShape)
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
