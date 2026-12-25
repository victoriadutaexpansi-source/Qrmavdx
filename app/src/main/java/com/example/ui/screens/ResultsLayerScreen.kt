package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.HealthStatus
import com.example.data.OrganEvaluation
import com.example.data.ScreeningReport
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.HealthScoreGauge
import com.example.ui.components.HealthStatusBadge
import com.example.ui.components.statusColorFor
import com.example.ui.theme.BioTeal
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.OptimalGreen
import com.example.ui.theme.PerhatianCoral
import com.example.ui.theme.SedangAmber

@Composable
fun ResultsLayerScreen(
    report: ScreeningReport,
    activeFilter: HealthStatus?,
    isSaving: Boolean,
    shareText: String,
    onFilterChange: (HealthStatus?) -> Unit,
    onSaveToHistory: () -> Unit,
    onInspectOrganIn3D: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val filteredEvaluations = if (activeFilter == null) {
        report.evaluations
    } else {
        report.evaluations.filter { it.status == activeFilter }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val isWide = maxWidth >= 560.dp
        val pairedEvaluations = filteredEvaluations.chunked(2)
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
                        text = "LAYER 3 • HASIL PEMINDAIAN",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                    )
                    Text(
                        text = "Nilai Kesehatan 12 Organ",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }

            // Hero Overall Score Card + Breakdown Cards (side-by-side on horizontal web layout)
            item {
                val heroCard: @Composable (Modifier) -> Unit = { mod ->
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, statusColorFor(report.overallStatus).copy(alpha = 0.4f)),
                        modifier = mod,
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                HealthScoreGauge(
                                    score = report.overallScore,
                                    status = report.overallStatus,
                                    size = 118.dp,
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    HealthStatusBadge(report.overallStatus)
                                    Text(
                                        text = report.patient.fullName.ifBlank { "Pasien" },
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = report.summaryNote,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "IMT ${"%.1f".format(report.bmi)} (${report.bmiCategory})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricCyan,
                                    )
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Button(
                                    onClick = onSaveToHistory,
                                    enabled = !isSaving,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ElectricCyan,
                                        contentColor = Color(0xFF001F25),
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("save_history_button"),
                                ) {
                                    if (isSaving) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = Color(0xFF001F25),
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Outlined.BookmarkAdd,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.action_save_history),
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        val sendIntent = Intent().apply {
                                            action = Intent.ACTION_SEND
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                            type = "text/plain"
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "Bagikan Hasil BioScan 3D"))
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, BioTeal.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("share_results_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Share,
                                        contentDescription = "Bagikan hasil",
                                        tint = BioTeal,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.action_share),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = BioTeal,
                                    )
                                }
                            }
                        }
                    }
                }

                val statusRow: @Composable (Modifier) -> Unit = { mod ->
                    Row(
                        modifier = mod,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StatusCountCard(
                            label = "Optimal",
                            range = "80–100",
                            count = report.optimalCount,
                            color = OptimalGreen,
                            isSelected = activeFilter == HealthStatus.OPTIMAL,
                            onClick = {
                                onFilterChange(if (activeFilter == HealthStatus.OPTIMAL) null else HealthStatus.OPTIMAL)
                            },
                            modifier = Modifier.weight(1f),
                        )
                        StatusCountCard(
                            label = "Sedang",
                            range = "60–79",
                            count = report.sedangCount,
                            color = SedangAmber,
                            isSelected = activeFilter == HealthStatus.SEDANG,
                            onClick = {
                                onFilterChange(if (activeFilter == HealthStatus.SEDANG) null else HealthStatus.SEDANG)
                            },
                            modifier = Modifier.weight(1f),
                        )
                        StatusCountCard(
                            label = "Perhatian",
                            range = "< 60",
                            count = report.perhatianCount,
                            color = PerhatianCoral,
                            isSelected = activeFilter == HealthStatus.PERHATIAN,
                            onClick = {
                                onFilterChange(if (activeFilter == HealthStatus.PERHATIAN) null else HealthStatus.PERHATIAN)
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        heroCard(Modifier.weight(1.3f))
                        statusRow(Modifier.weight(1f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        heroCard(Modifier.fillMaxWidth())
                        statusRow(Modifier.fillMaxWidth())
                    }
                }
            }

            // Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = activeFilter == null,
                            onClick = { onFilterChange(null) },
                            label = { Text("Semua (${report.evaluations.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = ElectricCyan,
                            ),
                        )
                    }
                    items(HealthStatus.entries) { status ->
                        val count = when (status) {
                            HealthStatus.OPTIMAL -> report.optimalCount
                            HealthStatus.SEDANG -> report.sedangCount
                            HealthStatus.PERHATIAN -> report.perhatianCount
                        }
                        FilterChip(
                            selected = activeFilter == status,
                            onClick = { onFilterChange(status) },
                            label = { Text("${status.label} ($count)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = statusColorFor(status).copy(alpha = 0.2f),
                                selectedLabelColor = statusColorFor(status),
                            ),
                        )
                    }
                }
            }

            // Detailed Organ Evaluation Cards in a 2-column web grid on landscape screens
            if (isWide) {
                items(pairedEvaluations) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            OrganResultCard(
                                evaluation = pair[0],
                                onClick = { onInspectOrganIn3D(pair[0].organ.id) },
                            )
                        }
                        if (pair.size > 1) {
                            Box(modifier = Modifier.weight(1f)) {
                                OrganResultCard(
                                    evaluation = pair[1],
                                    onClick = { onInspectOrganIn3D(pair[1].organ.id) },
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(filteredEvaluations, key = { it.organ.id }) { eval ->
                    OrganResultCard(
                        evaluation = eval,
                        onClick = { onInspectOrganIn3D(eval.organ.id) },
                    )
                }
            }

            item {
                DisclaimerBanner()
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun StatusCountCard(
    label: String,
    range: String,
    count: Int,
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) color.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) color else color.copy(alpha = 0.35f),
        ),
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.displayMedium.copy(color = color),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Text(
                text = range,
                style = MaterialTheme.typography.labelSmall,
                color = color.copy(alpha = 0.85f),
            )
        }
    }
}

@Composable
private fun OrganResultCard(
    evaluation: OrganEvaluation,
    onClick: () -> Unit,
) {
    val accent = statusColorFor(evaluation.status)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.32f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    val previewPainter = if (LocalInspectionMode.current) {
                        painterResource(evaluation.organ.imageResId)
                    } else {
                        null
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black)
                            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        AsyncImage(
                            model = evaluation.organ.imageResId,
                            contentDescription = "Gambar X-ray ${evaluation.organ.nameId}",
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = evaluation.organ.nameId,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = evaluation.organ.systemName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${evaluation.score}",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                    )
                    HealthStatusBadge(evaluation.status)
                }
            }

            LinearProgressIndicator(
                progress = { (evaluation.score / 100f).coerceIn(0f, 1f) },
                color = accent,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(99.dp)),
            )

            Text(
                text = evaluation.metricReadout,
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan,
            )

            Text(
                text = evaluation.interpretation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Saran: ${evaluation.recommendation}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                )
            }
        }
    }
}
