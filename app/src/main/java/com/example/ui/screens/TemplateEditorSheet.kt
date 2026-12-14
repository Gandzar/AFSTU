package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.SkillEntity
import com.example.data.model.PersonTypeOption
import com.example.data.model.PresetCategory
import com.example.data.model.RenderStyleOption
import com.example.ui.components.SelectablePill
import com.example.ui.components.TagBadge
import com.example.ui.components.TonalCard
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.KruzenError
import com.example.ui.theme.KruzenHairline
import com.example.ui.theme.KruzenLavender
import com.example.ui.theme.KruzenLavenderContainer
import com.example.ui.theme.KruzenMint
import com.example.ui.theme.KruzenMintContainer
import com.example.ui.theme.KruzenOnLavender
import com.example.ui.theme.KruzenOnLavenderContainer
import com.example.ui.theme.KruzenSurfaceElevated
import com.example.ui.theme.KruzenTextPrimary
import com.example.ui.theme.KruzenTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PresetInspectBottomSheet(
    skill: SkillEntity,
    onDismiss: () -> Unit,
    onEditCustom: (SkillEntity) -> Unit,
    onDeleteCustom: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = KruzenSurfaceElevated
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TagBadge(
                    text = skill.slashCommand,
                    containerColor = KruzenLavenderContainer,
                    textColor = KruzenOnLavenderContainer,
                    isMono = true
                )
                TagBadge(
                    text = PresetCategory.fromFolderOrCode(skill.category)?.displayTitle
                        ?: skill.category.uppercase()
                )
                TagBadge(
                    text = when {
                        skill.isCustomTemplate -> "Kustom"
                        skill.isBuiltIn -> "Bawaan v3.0"
                        else -> "ZIP Impor"
                    },
                    containerColor = KruzenMintContainer,
                    textColor = KruzenMint
                )
            }

            Text(
                text = skill.name,
                style = MaterialTheme.typography.headlineSmall,
                color = KruzenTextPrimary
            )
            Text(
                text = skill.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = KruzenTextSecondary
            )

            TonalCard {
                Text(
                    text = skill.markdownContent,
                    fontFamily = JetBrainsMono,
                    style = MaterialTheme.typography.bodySmall,
                    color = KruzenTextPrimary
                )
            }

            if (skill.motionTextGuide.isNotBlank()) {
                TonalCard {
                    Text(
                        text = "Panduan Motion & Teks",
                        style = MaterialTheme.typography.labelLarge,
                        color = KruzenLavender
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = skill.motionTextGuide,
                        style = MaterialTheme.typography.bodySmall,
                        color = KruzenTextPrimary
                    )
                }
            }

            if (skill.soundDesignGuide.isNotBlank()) {
                TonalCard {
                    Text(
                        text = "Panduan Audio & SFX",
                        style = MaterialTheme.typography.labelLarge,
                        color = KruzenMint
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = skill.soundDesignGuide,
                        style = MaterialTheme.typography.bodySmall,
                        color = KruzenTextPrimary
                    )
                }
            }

            if (skill.isCustomTemplate || !skill.isBuiltIn) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onEditCustom(skill) },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KruzenLavender,
                            contentColor = KruzenOnLavender
                        )
                    ) {
                        Icon(imageVector = Icons.Filled.Edit, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit Template")
                    }
                    OutlinedButton(
                        onClick = { onDeleteCustom(skill.id) },
                        modifier = Modifier.height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, KruzenError.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Hapus template",
                            tint = KruzenError
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Hapus", color = KruzenError)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateEditorBottomSheet(
    editingSkill: SkillEntity?,
    onDismiss: () -> Unit,
    onSave: (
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
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember(editingSkill) { mutableStateOf(editingSkill?.name.orEmpty()) }
    var slash by remember(editingSkill) { mutableStateOf(editingSkill?.slashCommand.orEmpty()) }
    var category by remember(editingSkill) {
        mutableStateOf(
            PresetCategory.fromFolderOrCode(editingSkill?.category.orEmpty())
                ?: PresetCategory.STUDIO_BG
        )
    }
    var summary by remember(editingSkill) { mutableStateOf(editingSkill?.summary.orEmpty()) }
    var renderHint by remember(editingSkill) { mutableStateOf(editingSkill?.renderStyleHint.orEmpty()) }
    var personHint by remember(editingSkill) { mutableStateOf(editingSkill?.personTypeHint.orEmpty()) }
    var instructions by remember(editingSkill) { mutableStateOf(editingSkill?.markdownContent.orEmpty()) }
    var motionGuide by remember(editingSkill) { mutableStateOf(editingSkill?.motionTextGuide.orEmpty()) }
    var soundGuide by remember(editingSkill) { mutableStateOf(editingSkill?.soundDesignGuide.orEmpty()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = KruzenSurfaceElevated
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (editingSkill != null) "Edit Template Kustom" else "Buat Template Kustom Baru",
                style = MaterialTheme.typography.titleLarge,
                color = KruzenTextPrimary
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nama Template") },
                placeholder = { Text("Contoh: Racun Hoodie Mirror") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("template_editor_name"),
                colors = kruzenTextFieldColors()
            )

            OutlinedTextField(
                value = slash,
                onValueChange = { slash = it },
                label = { Text("Slash Command (Opsional)") },
                placeholder = { Text("/custom-hoodie-mirror") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("template_editor_slash"),
                colors = kruzenTextFieldColors()
            )

            Text(
                text = "Kategori Preset (A–F)",
                style = MaterialTheme.typography.labelLarge,
                color = KruzenLavender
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
                        selected = category == cat,
                        onClick = { category = cat }
                    )
                }
            }

            Text(
                text = "Hint Gaya Render (Opsional)",
                style = MaterialTheme.typography.labelLarge,
                color = KruzenTextSecondary
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SelectablePill(
                    label = "Bebas",
                    selected = renderHint.isBlank(),
                    onClick = { renderHint = "" }
                )
                RenderStyleOption.entries.forEach { style ->
                    SelectablePill(
                        label = style.title,
                        selected = renderHint == style.key,
                        onClick = { renderHint = style.key }
                    )
                }
            }

            Text(
                text = "Hint Tipe Model (Opsional)",
                style = MaterialTheme.typography.labelLarge,
                color = KruzenTextSecondary
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SelectablePill(
                    label = "Bebas",
                    selected = personHint.isBlank(),
                    onClick = { personHint = "" }
                )
                PersonTypeOption.entries.forEach { person ->
                    SelectablePill(
                        label = person.title,
                        selected = personHint == person.key,
                        onClick = { personHint = person.key }
                    )
                }
            }

            OutlinedTextField(
                value = summary,
                onValueChange = { summary = it },
                label = { Text("Ringkasan Singkat") },
                placeholder = { Text("Deskripsi singkat kartu preset…") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = kruzenTextFieldColors()
            )

            OutlinedTextField(
                value = instructions,
                onValueChange = { instructions = it },
                label = { Text("Instruksi Prompt AI") },
                placeholder = { Text("Detail gaya kamera, pose, pencahayaan, dan suasana…") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth().testTag("template_editor_instructions"),
                colors = kruzenTextFieldColors()
            )

            OutlinedTextField(
                value = motionGuide,
                onValueChange = { motionGuide = it },
                label = { Text("Panduan Teks / Masking (Opsional)") },
                placeholder = { Text("Tips CapCut / posisi teks belakang objek…") },
                minLines = 2,
                maxLines = 3,
                modifier = Modifier.fillMaxWidth(),
                colors = kruzenTextFieldColors()
            )

            OutlinedTextField(
                value = soundGuide,
                onValueChange = { soundGuide = it },
                label = { Text("Panduan Audio / VO / SFX (Opsional)") },
                placeholder = { Text("Gaya VO, BPM musik latar, atau cue SFX…") },
                minLines = 2,
                maxLines = 3,
                modifier = Modifier.fillMaxWidth(),
                colors = kruzenTextFieldColors()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, KruzenHairline)
                ) {
                    Text("Batal")
                }
                Button(
                    onClick = {
                        onSave(
                            editingSkill?.id,
                            name,
                            slash,
                            category,
                            summary,
                            renderHint,
                            personHint,
                            instructions,
                            motionGuide,
                            soundGuide
                        )
                    },
                    enabled = name.isNotBlank(),
                    modifier = Modifier.weight(1.2f).height(48.dp).testTag("template_editor_save"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KruzenLavender,
                        contentColor = KruzenOnLavender
                    )
                ) {
                    Icon(imageVector = Icons.Filled.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Simpan Template", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
