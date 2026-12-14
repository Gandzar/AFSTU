package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ProjectEntity
import com.example.data.model.RenderStyleOption
import com.example.data.model.TargetDuration
import com.example.ui.ProjectsQueryParams
import com.example.ui.components.SectionHeader
import com.example.ui.components.SelectablePill
import com.example.ui.components.TagBadge
import com.example.ui.components.TonalCard
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.KruzenAmber
import com.example.ui.theme.KruzenAmberContainer
import com.example.ui.theme.KruzenError
import com.example.ui.theme.KruzenHairline
import com.example.ui.theme.KruzenLavender
import com.example.ui.theme.KruzenLavenderContainer
import com.example.ui.theme.KruzenMint
import com.example.ui.theme.KruzenMintContainer
import com.example.ui.theme.KruzenOnLavender
import com.example.ui.theme.KruzenOnLavenderContainer
import com.example.ui.theme.KruzenSurface
import com.example.ui.theme.KruzenSurfaceElevated
import com.example.ui.theme.KruzenTextMuted
import com.example.ui.theme.KruzenTextSecondary
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProjectsScreen(
    projects: List<ProjectEntity>,
    totalCount: Int,
    filteredCount: Int,
    queryParams: ProjectsQueryParams,
    availableTags: List<String>,
    onSearchChange: (String) -> Unit,
    onSelectTag: (String) -> Unit,
    onLoadMore: () -> Unit,
    onOpenInStudio: (ProjectEntity) -> Unit,
    onDuplicateProject: (ProjectEntity) -> Unit,
    onExportProjectZip: (ProjectEntity, Uri) -> Unit,
    onImportProjectZip: (Uri) -> Unit,
    onTogglePin: (ProjectEntity) -> Unit,
    onDeleteProject: (ProjectEntity) -> Unit,
    onGoToStudio: () -> Unit
) {
    var pendingDelete by remember { mutableStateOf<ProjectEntity?>(null) }
    var pendingExportProject by remember { mutableStateOf<ProjectEntity?>(null) }
    val dateFormat = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }
    val stampFormat = remember { SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()) }

    val exportProjectZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        val target = pendingExportProject
        pendingExportProject = null
        if (uri != null && target != null) {
            onExportProjectZip(target, uri)
        }
    }

    val importProjectZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportProjectZip(uri)
        }
    }

    if (pendingDelete != null) {
        val target = pendingDelete!!
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = KruzenSurfaceElevated,
            title = { Text("Hapus Proyek?") },
            text = {
                Text("Proyek \"${target.title}\" dan gambar referensinya akan dihapus permanen dari perangkat.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProject(target)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KruzenError)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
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
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header & Counter
            item {
                TonalCard {
                    SectionHeader(
                        title = "Workspace Proyek",
                        subtitle = "$totalCount Proyek Tersimpan secara lokal",
                        icon = Icons.Filled.FolderOpen,
                        trailing = {
                            OutlinedButton(
                                onClick = {
                                    importProjectZipLauncher.launch(
                                        arrayOf("application/zip", "application/x-zip-compressed", "*/*")
                                    )
                                },
                                modifier = Modifier.testTag("import_single_project_zip_button"),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, KruzenLavender.copy(alpha = 0.45f)),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.UploadFile,
                                    contentDescription = "Impor Proyek ZIP",
                                    tint = KruzenLavender,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Impor ZIP", style = MaterialTheme.typography.labelSmall, color = KruzenLavender)
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = queryParams.searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text("Cari nama produk, catatan, atau tag…") },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = "Cari proyek")
                        },
                        trailingIcon = {
                            if (queryParams.searchQuery.isNotBlank()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Hapus pencarian")
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("projects_search_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = kruzenTextFieldColors()
                    )

                    if (availableTags.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SelectablePill(
                                label = "Semua",
                                selected = queryParams.tagFilter.isBlank(),
                                onClick = { if (queryParams.tagFilter.isNotBlank()) onSelectTag(queryParams.tagFilter) }
                            )
                            availableTags.forEach { tag ->
                                SelectablePill(
                                    label = tag,
                                    selected = queryParams.tagFilter == tag,
                                    onClick = { onSelectTag(tag) }
                                )
                            }
                        }
                    }
                }
            }

            if (projects.isEmpty()) {
                item {
                    TonalCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_studio_banner_1797149988128),
                                contentDescription = "Ilustrasi workspace kosong",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = if (totalCount == 0) "Belum Ada Proyek Tersimpan" else "Tidak Ada Hasil Cocok",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (totalCount == 0) {
                                    "Racik prompt pertama Anda di tab Studio. Ratusan proyek & foto terkompresi aman tersimpan lokal."
                                } else {
                                    "Coba ubah kata kunci pencarian atau reset filter tag."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = KruzenTextSecondary
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = onGoToStudio,
                                modifier = Modifier.testTag("projects_empty_goto_studio"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = KruzenLavender,
                                    contentColor = KruzenOnLavender
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AddCircleOutline,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Buka Tab Studio")
                            }
                        }
                    }
                }
            } else {
                items(items = projects, key = { it.id }) { project ->
                    ProjectWorkspaceCard(
                        project = project,
                        formattedDate = dateFormat.format(Date(project.updatedAt)),
                        onOpen = { onOpenInStudio(project) },
                        onDuplicate = { onDuplicateProject(project) },
                        onExportZip = {
                            pendingExportProject = project
                            val slug = project.title.lowercase(Locale.ROOT)
                                .replace(Regex("[^a-z0-9]+"), "_")
                                .take(26)
                                .ifBlank { "kruzen_project" }
                            exportProjectZipLauncher.launch("${slug}_${stampFormat.format(Date())}.zip")
                        },
                        onTogglePin = { onTogglePin(project) },
                        onDelete = { pendingDelete = project }
                    )
                }

                if (projects.size < filteredCount) {
                    item {
                        OutlinedButton(
                            onClick = onLoadMore,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("projects_load_more_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, KruzenHairline)
                        ) {
                            Text(
                                text = "Muat 20 Proyek Berikutnya (${projects.size}/$filteredCount)",
                                color = KruzenLavender
                            )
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
private fun ProjectWorkspaceCard(
    project: ProjectEntity,
    formattedDate: String,
    onOpen: () -> Unit,
    onDuplicate: () -> Unit,
    onExportZip: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit
) {
    val dur = TargetDuration.fromName(project.durationKey)
    val renderStyle = RenderStyleOption.fromKey(project.renderStyleKey)
    val tags = project.tagsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.take(4)

    TonalCard(
        borderColor = if (project.isPinned) KruzenAmber.copy(alpha = 0.45f) else KruzenHairline
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(KruzenSurfaceElevated)
                    .border(1.dp, KruzenHairline, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (project.productImagePath.isNotBlank() && File(project.productImagePath).exists()) {
                    AsyncImage(
                        model = File(project.productImagePath),
                        contentDescription = project.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.FolderOpen,
                        contentDescription = null,
                        tint = KruzenTextMuted
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = project.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = formattedDate,
                            fontFamily = JetBrainsMono,
                            style = MaterialTheme.typography.labelSmall,
                            color = KruzenTextMuted
                        )
                    }
                    Row {
                        IconButton(
                            onClick = onTogglePin,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("pin_project_${project.id}")
                        ) {
                            Icon(
                                imageVector = if (project.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                contentDescription = if (project.isPinned) "Lepas Pin" else "Pin Proyek",
                                tint = if (project.isPinned) KruzenAmber else KruzenTextSecondary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("delete_project_${project.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Hapus Proyek",
                                tint = KruzenError,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                if (project.notes.isNotBlank()) {
                    Text(
                        text = project.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = KruzenTextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (project.isPinned) {
                        TagBadge(
                            text = "Pinned",
                            containerColor = KruzenAmberContainer,
                            textColor = KruzenAmber
                        )
                    }
                    TagBadge(
                        text = dur.shortLabel,
                        containerColor = KruzenLavenderContainer,
                        textColor = KruzenOnLavenderContainer
                    )
                    TagBadge(text = project.aspectRatio, isMono = true)
                    TagBadge(
                        text = renderStyle.title,
                        containerColor = KruzenMintContainer,
                        textColor = KruzenMint
                    )
                    tags.drop(3).forEach { tag ->
                        TagBadge(text = tag)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onOpen,
                modifier = Modifier
                    .weight(1.2f)
                    .height(44.dp)
                    .testTag("open_project_${project.id}"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = KruzenLavender,
                    contentColor = KruzenOnLavender
                ),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Buka",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }

            OutlinedButton(
                onClick = onDuplicate,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("duplicate_project_${project.id}"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, KruzenHairline),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = KruzenSurface,
                    contentColor = KruzenLavender
                ),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Salin",
                    style = MaterialTheme.typography.labelMedium
                )
            }

            OutlinedButton(
                onClick = onExportZip,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("export_project_zip_${project.id}"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, KruzenLavender.copy(alpha = 0.45f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = KruzenSurface,
                    contentColor = KruzenLavender
                ),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.FolderZip,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "ZIP",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}
