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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ScreeningReport
import com.example.ui.components.BodyScanPanel
import com.example.ui.components.HealthStatusBadge
import com.example.ui.components.OrganSpotlightCarousel
import com.example.ui.components.VitalWaveformsPanel
import com.example.ui.components.organIconFor
import com.example.ui.components.statusColorFor
import com.example.ui.theme.BioTeal
import com.example.ui.theme.ElectricCyan
import com.example.viewmodel.ScanPhase
import kotlin.math.roundToInt

@Composable
fun AnalysisLayerScreen(
    report: ScreeningReport,
    scanPhase: ScanPhase,
    scanProgress: Float,
    scannedOrganIds: Set<String>,
    selectedOrganId: String,
    onSelectOrgan: (String) -> Unit,
    onStartScan: () -> Unit,
    onNavigateToResults: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedEval = remember(report, selectedOrganId) {
        report.evaluations.firstOrNull { it.organ.id == selectedOrganId } ?: report.evaluations.first()
    }
    val selectedColor = statusColorFor(selectedEval.status)
    val scannedCount = if (scanPhase == ScanPhase.COMPLETED) 12 else scannedOrganIds.size

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1320.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header & Active Patient Pill
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "LAYER 2 • ANALISIS PEMINDAIAN",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                            )
                            Text(
                                text = "Dasbor Vital & 12 Organ",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (scanPhase == ScanPhase.SCANNING) ElectricCyan else MaterialTheme.colorScheme.outline,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when (scanPhase) {
                                                ScanPhase.SCANNING -> ElectricCyan
                                                ScanPhase.COMPLETED -> BioTeal
                                                ScanPhase.IDLE -> MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = when (scanPhase) {
                                        ScanPhase.SCANNING -> "${(scanProgress * 100).roundToInt()}%"
                                        ScanPhase.COMPLETED -> "12/12"
                                        ScanPhase.IDLE -> "SIAP"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan,
                                )
                            }
                        }
                    }

                    // Active patient summary strip
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = report.patient.fullName.ifBlank { "Pasien Baru" },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${report.patient.age} th • TD ${report.patient.systolicBp}/${report.patient.diastolicBp} • SpO2 ${report.patient.spo2Percent}% • IMT ${"%.1f".format(report.bmi)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = "${report.patient.heartRateBpm} bpm",
                                style = MaterialTheme.typography.labelMedium,
                                color = BioTeal,
                            )
                        }
                    }
                }
            }

            // Human Body Scan Column + 3-Channel Live Vital Waveforms + Alternating Animated Organ Scan Column
            item {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    when {
                        maxWidth >= 780.dp -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                BodyScanPanel(
                                    selectedOrgan = selectedEval,
                                    scanPhase = scanPhase,
                                    scanProgress = scanProgress,
                                    modifier = Modifier.weight(0.92f),
                                )
                                VitalWaveformsPanel(
                                    patient = report.patient,
                                    scanPhase = scanPhase,
                                    modifier = Modifier.weight(1.08f),
                                )
                                OrganSpotlightCarousel(
                                    evaluations = report.evaluations,
                                    selectedOrganId = selectedOrganId,
                                    scanPhase = scanPhase,
                                    onSelectOrgan = onSelectOrgan,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        maxWidth >= 520.dp -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    BodyScanPanel(
                                        selectedOrgan = selectedEval,
                                        scanPhase = scanPhase,
                                        scanProgress = scanProgress,
                                        modifier = Modifier.weight(0.92f),
                                    )
                                    OrganSpotlightCarousel(
                                        evaluations = report.evaluations,
                                        selectedOrganId = selectedOrganId,
                                        scanPhase = scanPhase,
                                        onSelectOrgan = onSelectOrgan,
                                        modifier = Modifier.weight(1.08f),
                                    )
                                }
                                VitalWaveformsPanel(
                                    patient = report.patient,
                                    scanPhase = scanPhase,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                        else -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                BodyScanPanel(
                                    selectedOrgan = selectedEval,
                                    scanPhase = scanPhase,
                                    scanProgress = scanProgress,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                VitalWaveformsPanel(
                                    patient = report.patient,
                                    scanPhase = scanPhase,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                OrganSpotlightCarousel(
                                    evaluations = report.evaluations,
                                    selectedOrganId = selectedOrganId,
                                    scanPhase = scanPhase,
                                    onSelectOrgan = onSelectOrgan,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
            }

            // Live scan progress bar (shown only during active scan)
            if (scanPhase == ScanPhase.SCANNING) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Memindai ${selectedEval.organ.nameId}...",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricCyan,
                            )
                            Text(
                                text = "$scannedCount / 12 organ",
                                style = MaterialTheme.typography.labelMedium,
                                color = BioTeal,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { scanProgress },
                            color = ElectricCyan,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(99.dp)),
                        )
                    }
                }
            }

            // 12 Organ Selector Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "12 Organ Tubuh",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(report.evaluations, key = { it.organ.id }) { eval ->
                            val isSelected = eval.organ.id == selectedOrganId
                            val c = statusColorFor(eval.status)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) c.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) c else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier
                                    .clickable { onSelectOrgan(eval.organ.id) }
                                    .testTag("organ_chip_${eval.organ.id}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = organIconFor(eval.organ.shapeKind),
                                        contentDescription = eval.organ.nameId,
                                        tint = c,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(7.dp))
                                    Column {
                                        Text(
                                            text = eval.organ.nameId,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = "${eval.score} • ${eval.status.label}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = c,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Selected Organ Live Telemetry Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, selectedColor.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(selectedColor.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = organIconFor(selectedEval.organ.shapeKind),
                                        contentDescription = null,
                                        tint = selectedColor,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = selectedEval.organ.nameId,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = selectedEval.organ.systemName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${selectedEval.score}/100",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = selectedColor,
                                )
                                HealthStatusBadge(selectedEval.status)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = selectedEval.metricReadout,
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricCyan,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }

                        Text(
                            text = selectedEval.interpretation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Actions Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = onStartScan,
                        enabled = scanPhase != ScanPhase.SCANNING,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = Color(0xFF001F25),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("start_scan_button"),
                    ) {
                        Icon(
                            imageVector = if (scanPhase == ScanPhase.COMPLETED) Icons.Outlined.Radar else Icons.Outlined.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when (scanPhase) {
                                ScanPhase.SCANNING -> "Memindai..."
                                ScanPhase.COMPLETED -> stringResource(R.string.action_rescan)
                                ScanPhase.IDLE -> stringResource(R.string.action_start_scan)
                            },
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                        )
                    }

                    OutlinedButton(
                        onClick = onNavigateToResults,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, BioTeal.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("view_results_button"),
                    ) {
                        Text(
                            text = "Hasil",
                            style = MaterialTheme.typography.labelLarge,
                            color = BioTeal,
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = null,
                            tint = BioTeal,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}
