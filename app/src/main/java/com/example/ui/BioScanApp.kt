package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.AppLayer
import com.example.data.BioScanDatabase
import com.example.data.BioScanRepository
import com.example.ui.screens.AnalysisLayerScreen
import com.example.ui.screens.HistoryLayerScreen
import com.example.ui.screens.PatientLayerScreen
import com.example.ui.screens.ResultsLayerScreen
import com.example.ui.theme.BioTeal
import com.example.ui.theme.DeepVoid
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.OptimalGreen
import com.example.viewmodel.BioScanViewModel

private data class LayerNavItem(
    val layer: AppLayer,
    val labelRes: Int,
    val stepLabel: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val LAYER_NAV_ITEMS = listOf(
    LayerNavItem(AppLayer.PATIENT, R.string.nav_patient, "01", Icons.Filled.Person, Icons.Outlined.Person, "nav_layer_patient"),
    LayerNavItem(AppLayer.ANALYSIS, R.string.nav_analysis, "02", Icons.Filled.MonitorHeart, Icons.Outlined.MonitorHeart, "nav_layer_analysis"),
    LayerNavItem(AppLayer.RESULTS, R.string.nav_results, "03", Icons.Filled.Assessment, Icons.Outlined.Assessment, "nav_layer_results"),
    LayerNavItem(AppLayer.HISTORY, R.string.nav_history, "04", Icons.Filled.History, Icons.Outlined.History, "nav_layer_history"),
)

@Composable
fun AppContent() {
    val viewModel: BioScanViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = BioScanDatabase.getInstance(app)
                BioScanViewModel(BioScanRepository(db.patientDao(), db.screeningDao()))
            }
        }
    )

    val currentLayer by viewModel.currentLayer.collectAsStateWithLifecycle()
    val patientsState by viewModel.patientsState.collectAsStateWithLifecycle()
    val screeningsState by viewModel.screeningsState.collectAsStateWithLifecycle()
    val draft by viewModel.formDraft.collectAsStateWithLifecycle()
    val report by viewModel.currentReport.collectAsStateWithLifecycle()
    val scanPhase by viewModel.scanPhase.collectAsStateWithLifecycle()
    val scanProgress by viewModel.scanProgress.collectAsStateWithLifecycle()
    val scannedOrganIds by viewModel.scannedOrganIds.collectAsStateWithLifecycle()
    val selectedOrganId by viewModel.selectedOrganId.collectAsStateWithLifecycle()
    val resultsFilter by viewModel.resultsFilter.collectAsStateWithLifecycle()
    val historyFilter by viewModel.historyFilter.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val userMessage by viewModel.userMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(userMessage) {
        if (userMessage != null) {
            snackbarHostState.showSnackbar(userMessage!!)
            viewModel.clearMessage()
        }
    }

    // Back handler on secondary layers returns to Layer 1 (Data Pasien)
    BackHandler(enabled = currentLayer != AppLayer.PATIENT) {
        viewModel.selectLayer(AppLayer.PATIENT)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepVoid)
    ) {
        val useWebSidebar = maxWidth >= 600.dp

        Scaffold(
            containerColor = DeepVoid,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!useWebSidebar) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        LAYER_NAV_ITEMS.forEach { item ->
                            val selected = currentLayer == item.layer
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectLayer(item.layer) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ElectricCyan,
                                    selectedTextColor = ElectricCyan,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag(item.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
            ) {
                if (useWebSidebar) {
                    WebDashboardSidebar(
                        currentLayer = currentLayer,
                        patientName = report.patient.fullName.ifBlank { "Pasien Baru" },
                        overallScore = report.overallScore,
                        onSelectLayer = viewModel::selectLayer,
                    )
                    VerticalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                    )
                }

                // Main horizontal web content column with slim top header bar
                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    WebSlimHeaderBar(
                        currentLayer = currentLayer,
                        patientName = report.patient.fullName.ifBlank { "Pasien Baru" },
                        systolicBp = report.patient.systolicBp,
                        diastolicBp = report.patient.diastolicBp,
                        spo2Percent = report.patient.spo2Percent,
                        heartRateBpm = report.patient.heartRateBpm,
                    )
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                    )

                    AnimatedContent(
                        targetState = currentLayer,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "layer_switch",
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                    ) { layer ->
                        when (layer) {
                            AppLayer.PATIENT -> PatientLayerScreen(
                                patientsState = patientsState,
                                draft = draft,
                                isSaving = isSaving,
                                onDraftChange = viewModel::updateDraft,
                                onNewPatient = viewModel::startNewPatient,
                                onSelectPatient = viewModel::selectSavedPatient,
                                onDeletePatient = viewModel::deletePatient,
                                onSaveAndProceed = viewModel::savePatientAndProceedToScan,
                            )
                            AppLayer.ANALYSIS -> AnalysisLayerScreen(
                                report = report,
                                scanPhase = scanPhase,
                                scanProgress = scanProgress,
                                scannedOrganIds = scannedOrganIds,
                                selectedOrganId = selectedOrganId,
                                onSelectOrgan = viewModel::selectOrgan,
                                onStartScan = viewModel::startFullBodyScan,
                                onNavigateToResults = { viewModel.selectLayer(AppLayer.RESULTS) },
                            )
                            AppLayer.RESULTS -> ResultsLayerScreen(
                                report = report,
                                activeFilter = resultsFilter,
                                isSaving = isSaving,
                                shareText = viewModel.buildShareSummaryText(),
                                onFilterChange = viewModel::setResultsFilter,
                                onSaveToHistory = viewModel::saveCurrentScreeningToHistory,
                                onInspectOrganIn3D = { organId ->
                                    viewModel.selectOrgan(organId)
                                    viewModel.selectLayer(AppLayer.ANALYSIS)
                                },
                            )
                            AppLayer.HISTORY -> HistoryLayerScreen(
                                screeningsState = screeningsState,
                                activeFilter = historyFilter,
                                onFilterChange = viewModel::setHistoryFilter,
                                onDeleteScreening = viewModel::deleteScreening,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WebDashboardSidebar(
    currentLayer: AppLayer,
    patientName: String,
    overallScore: Int,
    onSelectLayer: (AppLayer) -> Unit,
) {
    Column(
        modifier = Modifier
            .width(164.dp)
            .fillMaxHeight()
            .background(Color(0xFF06131E))
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Brand Identity Block
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(ElectricCyan.copy(alpha = 0.16f))
                    .border(1.dp, ElectricCyan.copy(alpha = 0.55f), RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(ElectricCyan)
                )
            }
            Spacer(Modifier.width(9.dp))
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                )
                Text(
                    text = "DASHBOARD WEB",
                    style = MaterialTheme.typography.labelSmall,
                    color = BioTeal,
                    maxLines = 1,
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 4.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        )

        Text(
            text = "NAVIGASI",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )

        LAYER_NAV_ITEMS.forEach { item ->
            val selected = currentLayer == item.layer
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (selected) ElectricCyan.copy(alpha = 0.14f) else Color.Transparent,
                border = if (selected) BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)) else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectLayer(item.layer) }
                    .testTag(item.testTag),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(20.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(ElectricCyan)
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = stringResource(item.labelRes),
                        tint = if (selected) ElectricCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.width(9.dp))
                    Text(
                        text = stringResource(item.labelRes),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (selected) ElectricCyan else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = item.stepLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) BioTeal else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    )
                }
            }
        }

        Spacer(Modifier.weight(1f))

        // Active Patient Summary Footer inside Sidebar
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "PASIEN AKTIF",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "$overallScore",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = OptimalGreen,
                    )
                }
                Text(
                    text = patientName,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(OptimalGreen)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = stringResource(R.string.badge_local_mode),
                        style = MaterialTheme.typography.labelSmall,
                        color = BioTeal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun WebSlimHeaderBar(
    currentLayer: AppLayer,
    patientName: String,
    systolicBp: Long,
    diastolicBp: Long,
    spo2Percent: Long,
    heartRateBpm: Long,
) {
    val breadcrumb = when (currentLayer) {
        AppLayer.PATIENT -> "BioScan 3D  /  Data Pasien"
        AppLayer.ANALYSIS -> "BioScan 3D  /  Analisis & Monitor Vital"
        AppLayer.RESULTS -> "BioScan 3D  /  Hasil 12 Organ"
        AppLayer.HISTORY -> "BioScan 3D  /  Riwayat Pemeriksaan"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(Color(0xFF05111B))
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = breadcrumb,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = patientName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = Color(0xFF082032),
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.25f)),
            ) {
                Text(
                    text = "TD $systolicBp/$diastolicBp  •  SpO2 $spo2Percent%  •  $heartRateBpm bpm",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }
}
