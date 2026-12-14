package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.MediaType
import com.example.data.model.PersonTypeOption
import com.example.data.model.ReferenceSlotItem
import com.example.data.model.RenderStyleOption
import com.example.data.model.SlotRole
import com.example.engine.VideoKeyframeExtractor
import com.example.ui.components.SectionHeader
import com.example.ui.components.SelectablePill
import com.example.ui.components.TagBadge
import com.example.ui.components.TonalCard
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.KruzenBg
import com.example.ui.theme.KruzenHairline
import com.example.ui.theme.KruzenLavender
import com.example.ui.theme.KruzenLavenderContainer
import com.example.ui.theme.KruzenMint
import com.example.ui.theme.KruzenMintContainer
import com.example.ui.theme.KruzenOnLavenderContainer
import com.example.ui.theme.KruzenSurface
import com.example.ui.theme.KruzenSurfaceElevated
import com.example.ui.theme.KruzenTextPrimary
import com.example.ui.theme.KruzenTextSecondary
import java.io.File

private val EXTRA_SLOT_LABELS = listOf(
    "Celana Pasangan",
    "Tas / Sepatu",
    "Pita / Aksesoris",
    "Video Gerakan"
)

@Composable
fun StudioReferenceSlotsCard(
    slots: List<ReferenceSlotItem>,
    processingSlotIds: Set<String>,
    onPickMedia: (slotId: String, uri: Uri) -> Unit,
    onClearOrRemoveSlot: (slotId: String) -> Unit,
    onUpdateSlotNote: (slotId: String, note: String) -> Unit,
    onUpdateSlotCategory: (slotId: String, categoryLabel: String) -> Unit,
    onAddExtraSlot: () -> Unit
) {
    var pendingSlotId by remember { mutableStateOf<String?>(null) }
    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val targetSlot = pendingSlotId
        pendingSlotId = null
        if (uri != null && !targetSlot.isNullOrBlank()) {
            onPickMedia(targetSlot, uri)
        }
    }

    TonalCard {
        SectionHeader(
            title = "Input Referensi Multimodal",
            subtitle = "Mendukung Foto (maks 1024px WebP) & Video (MP4/WebM keyframe)",
            icon = Icons.Filled.AddPhotoAlternate
        )
        Spacer(modifier = Modifier.height(12.dp))

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val cols = if (maxWidth >= 560.dp) 3 else 2
            val rows = slots.chunked(cols)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { rowSlots ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowSlots.forEach { slot ->
                            MultimodalSlotCard(
                                modifier = Modifier.weight(1f),
                                slot = slot,
                                isProcessing = processingSlotIds.contains(slot.slotId),
                                onPickClick = {
                                    pendingSlotId = slot.slotId
                                    mediaPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                    )
                                },
                                onClearOrRemove = { onClearOrRemoveSlot(slot.slotId) },
                                onNoteChange = { onUpdateSlotNote(slot.slotId, it) },
                                onCategoryChange = { onUpdateSlotCategory(slot.slotId, it) }
                            )
                        }
                        repeat(cols - rowSlots.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = onAddExtraSlot,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("add_reference_slot_button"),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, KruzenLavender.copy(alpha = 0.5f))
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Tambah slot referensi",
                tint = KruzenLavender,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "+ Tambah Slot Referensi (Aksesoris / Video Gerakan)",
                style = MaterialTheme.typography.labelLarge,
                color = KruzenLavender
            )
        }
    }
}

@Composable
private fun MultimodalSlotCard(
    modifier: Modifier,
    slot: ReferenceSlotItem,
    isProcessing: Boolean,
    onPickClick: () -> Unit,
    onClearOrRemove: () -> Unit,
    onNoteChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit
) {
    val icon: ImageVector = when (slot.role) {
        SlotRole.PRIMARY_PRODUCT -> Icons.Filled.Inventory2
        SlotRole.MODEL_PERSON -> Icons.Filled.Face
        SlotRole.STUDIO_BG -> Icons.Filled.Home
        SlotRole.ACCESSORY_MOTION -> Icons.Filled.Movie
    }
    val hasMedia = slot.thumbnailPath.isNotBlank() || slot.localMediaPath.isNotBlank()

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
                text = slot.categoryLabel,
                style = MaterialTheme.typography.labelMedium,
                color = KruzenTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(4.dp))
            TagBadge(
                text = if (slot.role.isMandatory) "Wajib" else "Opsional",
                containerColor = if (slot.role.isMandatory) KruzenLavenderContainer else KruzenSurface,
                textColor = if (slot.role.isMandatory) KruzenOnLavenderContainer else KruzenTextSecondary
            )
        }

        if (slot.role == SlotRole.ACCESSORY_MOTION) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                EXTRA_SLOT_LABELS.forEach { presetLabel ->
                    val active = slot.categoryLabel.startsWith(presetLabel)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) KruzenLavenderContainer else KruzenSurface)
                            .border(1.dp, KruzenHairline, RoundedCornerShape(8.dp))
                            .clickable { onCategoryChange(presetLabel) }
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = presetLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) KruzenOnLavenderContainer else KruzenTextSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(116.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(KruzenSurface)
                .border(1.dp, KruzenHairline, RoundedCornerShape(12.dp))
                .clickable(onClick = onPickClick)
                .testTag("pick_slot_${slot.slotId}"),
            contentAlignment = Alignment.Center
        ) {
            when {
                isProcessing -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = KruzenLavender,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Memproses…",
                            style = MaterialTheme.typography.labelSmall,
                            color = KruzenTextSecondary
                        )
                    }
                }
                hasMedia -> {
                    val thumb = slot.thumbnailPath.ifBlank { slot.localMediaPath }
                    AsyncImage(
                        model = File(thumb),
                        contentDescription = slot.categoryLabel,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (slot.mediaType == MediaType.VIDEO) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(6.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(KruzenBg.copy(alpha = 0.85f))
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Video",
                                tint = KruzenMint,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = VideoKeyframeExtractor.formatDuration(slot.durationMs),
                                fontFamily = JetBrainsMono,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                    IconButton(
                        onClick = onClearOrRemove,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(KruzenBg.copy(alpha = 0.78f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Hapus slot",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                else -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = slot.categoryLabel,
                            tint = KruzenLavender,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Foto / Video",
                            style = MaterialTheme.typography.labelMedium,
                            color = KruzenTextSecondary
                        )
                    }
                    if (slot.role == SlotRole.ACCESSORY_MOTION) {
                        IconButton(
                            onClick = onClearOrRemove,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(2.dp)
                                .size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Hapus slot tambahan",
                                tint = KruzenTextSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }

        if (slot.metaText.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = slot.metaText,
                fontFamily = JetBrainsMono,
                style = MaterialTheme.typography.labelSmall,
                color = KruzenMint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = slot.note,
            onValueChange = onNoteChange,
            placeholder = { Text("Catatan singkat…", style = MaterialTheme.typography.labelSmall) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            textStyle = MaterialTheme.typography.bodySmall,
            shape = RoundedCornerShape(10.dp),
            colors = kruzenTextFieldColors()
        )
    }
}

@Composable
fun VisualAndCastingSelectorCard(
    selectedRenderStyle: RenderStyleOption,
    selectedPersonType: PersonTypeOption,
    hasUploadedModelSlot: Boolean,
    onSelectRenderStyle: (RenderStyleOption) -> Unit,
    onSelectPersonType: (PersonTypeOption) -> Unit
) {
    TonalCard {
        SectionHeader(
            title = "Gaya Visual & Tipe Model",
            subtitle = "Pilih gaya render & karakter model/orang (otomatis jika Slot 2 kosong)",
            icon = Icons.Filled.AutoFixHigh
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "1. Gaya Render Visual",
            style = MaterialTheme.typography.labelLarge,
            color = KruzenLavender
        )
        Spacer(modifier = Modifier.height(8.dp))

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val cols = if (maxWidth >= 560.dp) 3 else 2
            val rows = RenderStyleOption.entries.chunked(cols)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { style ->
                            CastingOptionBox(
                                title = style.title,
                                subtitle = style.subtitle,
                                selected = selectedRenderStyle == style,
                                icon = Icons.Filled.AutoFixHigh,
                                onClick = { onSelectRenderStyle(style) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("render_style_${style.key}")
                            )
                        }
                        repeat(cols - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "2. Tipe Orang / Model",
                style = MaterialTheme.typography.labelLarge,
                color = KruzenLavender
            )
            if (hasUploadedModelSlot) {
                TagBadge(
                    text = "Mengikuti Slot 2 + Gaya",
                    containerColor = KruzenMintContainer,
                    textColor = KruzenMint
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val cols = if (maxWidth >= 560.dp) 3 else 2
            val rows = PersonTypeOption.entries.chunked(cols)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { person ->
                            CastingOptionBox(
                                title = person.title,
                                subtitle = person.subtitle,
                                selected = selectedPersonType == person,
                                icon = Icons.Filled.Person,
                                onClick = { onSelectPersonType(person) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("person_type_${person.key}")
                            )
                        }
                        repeat(cols - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CastingOptionBox(
    title: String,
    subtitle: String,
    selected: Boolean,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (selected) KruzenLavenderContainer else KruzenSurfaceElevated
    val border = if (selected) KruzenLavender.copy(alpha = 0.8f) else KruzenHairline
    val titleColor = if (selected) KruzenOnLavenderContainer else KruzenTextPrimary

    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 84.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) KruzenOnLavenderContainer else KruzenLavender,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = if (selected) KruzenOnLavenderContainer.copy(alpha = 0.85f) else KruzenTextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
