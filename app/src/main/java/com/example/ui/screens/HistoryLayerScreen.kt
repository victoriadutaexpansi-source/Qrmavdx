package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HealthScoringEngine
import com.example.data.HealthStatus
import com.example.data.ScreeningRecord
import com.example.data.UiState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.HealthStatusBadge
import com.example.ui.components.ScoreTrendChart
import com.example.ui.components.formatTimestampId
import com.example.ui.components.organIconFor
import com.example.ui.components.statusColorFor
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.OptimalGreen
import com.example.ui.theme.PerhatianCoral
import com.example.ui.theme.SedangAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryLayerScreen(
    screeningsState: UiState<List<ScreeningRecord>>,
    activeFilter: HealthStatus?,
    onFilterChange: (HealthStatus?) -> Unit,
    onDeleteScreening: (ScreeningRecord) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedRecord by remember { mutableStateOf<ScreeningRecord?>(null) }
    var recordPendingDelete by remember { mutableStateOf<ScreeningRecord?>(null) }

    BoxWithConstraints(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val isWide = maxWidth >= 560.dp
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1320.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "LAYER 4 • RIWAYAT PEMINDAIAN",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                    )
                    Text(
                        text = "Catatan & Tren Kesehatan",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }

            when (screeningsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = ElectricCyan)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = screeningsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    }
                }
                is UiState.Success -> {
                    val allRecords = screeningsState.data
                    val filtered = if (activeFilter == null) {
                        allRecords
                    } else {
                        allRecords.filter { it.statusEnum == activeFilter }
                    }

                    if (allRecords.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                icon = Icons.Outlined.History,
                                title = "Belum Ada Riwayat Pemindaian",
                                subtitle = "Lakukan pemindaian pada Layer Analisis lalu tekan 'Simpan ke Riwayat' di Layer Hasil agar progres kesehatan tercatat.",
                            )
                        }
                    } else if (isWide) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column(
                                    modifier = Modifier.weight(0.95f),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    ScoreTrendChart(records = allRecords)
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        item {
                                            FilterChip(
                                                selected = activeFilter == null,
                                                onClick = { onFilterChange(null) },
                                                label = { Text("Semua (${allRecords.size})") },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                    selectedLabelColor = ElectricCyan,
                                                ),
                                            )
                                        }
                                        items(HealthStatus.entries) { st ->
                                            val c = allRecords.count { it.statusEnum == st }
                                            FilterChip(
                                                selected = activeFilter == st,
                                                onClick = { onFilterChange(st) },
                                                label = { Text("${st.label} ($c)") },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = statusColorFor(st).copy(alpha = 0.2f),
                                                    selectedLabelColor = statusColorFor(st),
                                                ),
                                            )
                                        }
                                    }
                                }
                                Column(
                                    modifier = Modifier.weight(1.1f),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    filtered.forEach { record ->
                                        HistoryRecordCard(
                                            record = record,
                                            onClick = { selectedRecord = record },
                                            onDelete = { recordPendingDelete = record },
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        item {
                            ScoreTrendChart(records = allRecords)
                        }

                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    FilterChip(
                                        selected = activeFilter == null,
                                        onClick = { onFilterChange(null) },
                                        label = { Text("Semua (${allRecords.size})") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = ElectricCyan,
                                        ),
                                    )
                                }
                                items(HealthStatus.entries) { st ->
                                    val c = allRecords.count { it.statusEnum == st }
                                    FilterChip(
                                        selected = activeFilter == st,
                                        onClick = { onFilterChange(st) },
                                        label = { Text("${st.label} ($c)") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = statusColorFor(st).copy(alpha = 0.2f),
                                            selectedLabelColor = statusColorFor(st),
                                        ),
                                    )
                                }
                            }
                        }

                        items(filtered, key = { it.id }) { record ->
                            HistoryRecordCard(
                                record = record,
                                onClick = { selectedRecord = record },
                                onDelete = { recordPendingDelete = record },
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (selectedRecord != null) {
        val record = selectedRecord!!
        val reconstructed = remember(record) { HealthScoringEngine.reconstructFromHistory(record) }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        ModalBottomSheet(
            onDismissRequest = { selectedRecord = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = record.patientName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = formatTimestampId(record.createdAt),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    HealthStatusBadge(record.statusEnum)
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Skor ${record.overallScore}/100 • TD ${record.systolicBp}/${record.diastolicBp} • Nadi ${record.heartRateBpm} bpm • SpO2 ${record.spo2Percent}% • Gula ${record.bloodSugarMgDl} • Kol ${record.cholesterolMgDl} • IMT ${"%.1f".format(record.bmi)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                        modifier = Modifier.padding(12.dp),
                    )
                }

                reconstructed.evaluations.forEach { eval ->
                    val accent = statusColorFor(eval.status)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = organIconFor(eval.organ.shapeKind),
                                    contentDescription = eval.organ.nameId,
                                    tint = accent,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = eval.organ.nameId,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "${eval.score}/100",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent,
                                )
                                HealthStatusBadge(eval.status)
                            }
                        }
                    }
                }
            }
        }
    }

    if (recordPendingDelete != null) {
        val target = recordPendingDelete!!
        AlertDialog(
            onDismissRequest = { recordPendingDelete = null },
            title = { Text("Hapus Riwayat?") },
            text = { Text("Hasil pemindaian ${target.patientName} pada ${formatTimestampId(target.createdAt)} akan dihapus permanen.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteScreening(target)
                        recordPendingDelete = null
                    }
                ) {
                    Text(stringResource(R.string.action_delete), color = PerhatianCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { recordPendingDelete = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun HistoryRecordCard(
    record: ScreeningRecord,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val accent = statusColorFor(record.statusEnum)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("history_card_${record.id}"),
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "${record.overallScore}",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = record.patientName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    HealthStatusBadge(record.statusEnum)
                }
                Text(
                    text = formatTimestampId(record.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "O:${record.optimalCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = OptimalGreen,
                    )
                    Text(
                        text = "S:${record.sedangCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SedangAmber,
                    )
                    Text(
                        text = "P:${record.perhatianCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PerhatianCoral,
                    )
                    Text(
                        text = "• TD ${record.systolicBp}/${record.diastolicBp}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Hapus riwayat ${record.patientName}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
