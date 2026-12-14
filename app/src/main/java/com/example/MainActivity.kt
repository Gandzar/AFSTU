package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.KruzenViewModel
import com.example.ui.MainTab
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.ZipLibraryScreen
import com.example.ui.theme.KruzenBg
import com.example.ui.theme.KruzenHairline
import com.example.ui.theme.KruzenLavender
import com.example.ui.theme.KruzenLavenderContainer
import com.example.ui.theme.KruzenOnLavender
import com.example.ui.theme.KruzenOnLavenderContainer
import com.example.ui.theme.KruzenStudioTheme
import com.example.ui.theme.KruzenSurface
import com.example.ui.theme.KruzenSurfaceElevated
import com.example.ui.theme.KruzenTextPrimary
import com.example.ui.theme.KruzenTextSecondary
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            KruzenStudioTheme {
                KruzenAffiliateApp()
            }
        }
    }
}

private data class NavTabSpec(
    val tab: MainTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val NAV_ITEMS = listOf(
    NavTabSpec(MainTab.STUDIO, "Studio", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_studio"),
    NavTabSpec(MainTab.PROJECTS, "Proyek", Icons.Filled.FolderCopy, Icons.Outlined.FolderCopy, "nav_projects"),
    NavTabSpec(MainTab.ZIP_LIBRARY, "Preset & ZIP", Icons.Filled.FolderZip, Icons.Outlined.FolderZip, "nav_zip_library"),
    NavTabSpec(MainTab.SETTINGS, "Pengaturan", Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings")
)

@Composable
fun KruzenAffiliateApp(
    viewModel: KruzenViewModel = viewModel()
) {
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val studioState by viewModel.studioState.collectAsStateWithLifecycle()
    val settingsState by viewModel.settingsState.collectAsStateWithLifecycle()
    val presets by viewModel.presets.collectAsStateWithLifecycle()
    val skills by viewModel.skills.collectAsStateWithLifecycle()
    val projects by viewModel.pagedProjects.collectAsStateWithLifecycle()
    val totalProjectCount by viewModel.totalProjectCount.collectAsStateWithLifecycle()
    val filteredProjectCount by viewModel.filteredProjectCount.collectAsStateWithLifecycle()
    val projectsQuery by viewModel.projectsQuery.collectAsStateWithLifecycle()
    val availableTags by viewModel.availableProjectTags.collectAsStateWithLifecycle()
    val diagnostics by viewModel.diagnostics.collectAsStateWithLifecycle()
    val logs by viewModel.logs.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = activeTab != MainTab.STUDIO) {
        viewModel.selectTab(MainTab.STUDIO)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(KruzenBg)
    ) {
        val useNavigationRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = KruzenBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = KruzenSurfaceElevated,
                        contentColor = KruzenTextPrimary,
                        actionColor = KruzenLavender
                    )
                }
            },
            bottomBar = {
                if (!useNavigationRail) {
                    Column {
                        HorizontalDivider(color = KruzenHairline)
                        NavigationBar(
                            containerColor = KruzenSurface,
                            tonalElevation = 0.dp
                        ) {
                            NAV_ITEMS.forEach { item ->
                                val selected = activeTab == item.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(item.tab) },
                                    modifier = Modifier.testTag(item.testTag),
                                    icon = {
                                        TabIconWithOptionalBadge(
                                            item = item,
                                            selected = selected,
                                            projectCount = totalProjectCount
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = KruzenOnLavenderContainer,
                                        selectedTextColor = KruzenLavender,
                                        indicatorColor = KruzenLavenderContainer,
                                        unselectedIconColor = KruzenTextSecondary,
                                        unselectedTextColor = KruzenTextSecondary
                                    )
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = KruzenSurface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                    ) {
                        NAV_ITEMS.forEach { item ->
                            val selected = activeTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                modifier = Modifier.testTag(item.testTag),
                                icon = {
                                    TabIconWithOptionalBadge(
                                        item = item,
                                        selected = selected,
                                        projectCount = totalProjectCount
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = KruzenOnLavenderContainer,
                                    selectedTextColor = KruzenLavender,
                                    indicatorColor = KruzenLavenderContainer,
                                    unselectedIconColor = KruzenTextSecondary,
                                    unselectedTextColor = KruzenTextSecondary
                                )
                            )
                        }
                    }
                    VerticalDivider(color = KruzenHairline)
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    when (activeTab) {
                        MainTab.STUDIO -> StudioScreen(
                            state = studioState,
                            settings = settingsState,
                            presets = presets,
                            skills = skills,
                            onProjectNameChange = viewModel::updateProjectName,
                            onProductNotesChange = viewModel::updateProductNotes,
                            onSlotMediaPicked = viewModel::onSlotMediaPicked,
                            onClearOrRemoveSlot = viewModel::removeReferenceSlot,
                            onUpdateSlotNote = viewModel::updateSlotNote,
                            onUpdateSlotCategory = viewModel::updateSlotCategory,
                            onAddExtraSlot = { viewModel.addAccessoryOrMotionSlot() },
                            onSelectRenderStyle = viewModel::selectRenderStyle,
                            onSelectPersonType = viewModel::selectPersonType,
                            onSelectDuration = viewModel::selectDuration,
                            onSelectAspectRatio = viewModel::selectAspectRatio,
                            onSelectPreset = viewModel::selectPreset,
                            onSelectCategoryFilter = viewModel::selectCategoryFilter,
                            onToggleSkill = viewModel::toggleSkill,
                            onSkillFilterChange = viewModel::updateSkillFilterQuery,
                            onSaveStudioAsTemplate = viewModel::saveCurrentStudioAsTemplate,
                            onGenerateClick = viewModel::generateAndSavePrompt,
                            onNewProjectClick = viewModel::resetStudioForNewProject,
                            onSelectOutputTab = viewModel::selectOutputTab,
                            onExportActiveProjectZip = viewModel::exportActiveStudioProjectZip,
                            onNavigateToSettings = { viewModel.selectTab(MainTab.SETTINGS) },
                            onNavigateToZipLibrary = { viewModel.selectTab(MainTab.ZIP_LIBRARY) },
                            onCopied = viewModel::notifyCopied
                        )

                        MainTab.PROJECTS -> ProjectsScreen(
                            projects = projects,
                            totalCount = totalProjectCount,
                            filteredCount = filteredProjectCount,
                            queryParams = projectsQuery,
                            availableTags = availableTags,
                            onSearchChange = viewModel::updateProjectsSearch,
                            onSelectTag = viewModel::selectProjectTagFilter,
                            onLoadMore = viewModel::loadMoreProjects,
                            onOpenInStudio = viewModel::openProjectInStudio,
                            onDuplicateProject = viewModel::duplicateProject,
                            onExportProjectZip = viewModel::exportSingleProjectZip,
                            onImportProjectZip = viewModel::importSingleProjectZip,
                            onTogglePin = viewModel::togglePinProject,
                            onDeleteProject = viewModel::deleteProject,
                            onGoToStudio = { viewModel.selectTab(MainTab.STUDIO) }
                        )

                        MainTab.ZIP_LIBRARY -> ZipLibraryScreen(
                            settings = settingsState,
                            diagnostics = diagnostics,
                            presets = presets,
                            skills = skills,
                            onImportZipUri = viewModel::importAfskilZip,
                            onResetDefaults = viewModel::resetPluginsToDefault,
                            onExportTemplatesJsonUri = viewModel::exportTemplatesJson,
                            onImportTemplatesJsonUri = viewModel::importTemplatesJson,
                            onSaveCustomTemplate = viewModel::saveCustomTemplate,
                            onDeleteCustomTemplate = viewModel::deleteCustomTemplate
                        )

                        MainTab.SETTINGS -> SettingsScreen(
                            settings = settingsState,
                            diagnostics = diagnostics,
                            totalProjectCount = totalProjectCount,
                            logs = logs,
                            onSaveApiKey = viewModel::saveApiKey,
                            onSelectModelId = viewModel::selectModelId,
                            onSyncModels = viewModel::syncAvailableModels,
                            onTestConnection = viewModel::testConnection,
                            onExportJsonUri = viewModel::exportBackupJson,
                            onExportZipUri = viewModel::exportBackupZip,
                            onImportBackupUri = viewModel::importBackup,
                            onExportTemplatesJsonUri = viewModel::exportTemplatesJson,
                            onImportTemplatesJsonUri = viewModel::importTemplatesJson,
                            onClearLogs = viewModel::clearLogs
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TabIconWithOptionalBadge(
    item: NavTabSpec,
    selected: Boolean,
    projectCount: Int
) {
    val icon = if (selected) item.selectedIcon else item.unselectedIcon
    if (item.tab == MainTab.PROJECTS && projectCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = KruzenLavender,
                    contentColor = KruzenOnLavender
                ) {
                    Text(
                        text = if (projectCount > 99) "99+" else projectCount.toString(),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = item.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = item.label)
    }
}
