package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Bloodtype
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.Wc
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HealthStatus
import com.example.data.OrganShapeKind
import com.example.data.ScreeningRecord
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.OptimalContainer
import com.example.ui.theme.OptimalGreen
import com.example.ui.theme.PerhatianContainer
import com.example.ui.theme.PerhatianCoral
import com.example.ui.theme.SedangAmber
import com.example.ui.theme.SedangContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun statusContainerColorFor(status: HealthStatus): Color = when (status) {
    HealthStatus.OPTIMAL -> OptimalContainer
    HealthStatus.SEDANG -> SedangContainer
    HealthStatus.PERHATIAN -> PerhatianContainer
}

fun organIconFor(kind: OrganShapeKind): ImageVector = when (kind) {
    OrganShapeKind.BRAIN -> Icons.Outlined.Psychology
    OrganShapeKind.LUNGS -> Icons.Outlined.Air
    OrganShapeKind.HEART -> Icons.Outlined.FavoriteBorder
    OrganShapeKind.LIVER -> Icons.Outlined.Science
    OrganShapeKind.GALLBLADDER -> Icons.Outlined.Bloodtype
    OrganShapeKind.SPLEEN -> Icons.Outlined.HealthAndSafety
    OrganShapeKind.STOMACH -> Icons.Outlined.Medication
    OrganShapeKind.PANCREAS -> Icons.Outlined.MonitorHeart
    OrganShapeKind.KIDNEYS -> Icons.Outlined.WaterDrop
    OrganShapeKind.INTESTINES -> Icons.Outlined.Spa
    OrganShapeKind.BLADDER -> Icons.Outlined.Wc
    OrganShapeKind.JOINTS -> Icons.Outlined.Shield
}

fun formatTimestampId(epochMillis: Long): String {
    val date = Date(epochMillis.takeIf { it > 0L } ?: System.currentTimeMillis())
    val fmt = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
    return fmt.format(date)
}

@Composable
fun HealthStatusBadge(
    status: HealthStatus,
    modifier: Modifier = Modifier,
) {
    val fg = statusColorFor(status)
    val bg = statusContainerColorFor(status)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(99.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.55f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(fg)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = status.label,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
            )
        }
    }
}

@Composable
fun HealthScoreGauge(
    score: Int,
    status: HealthStatus,
    size: Dp = 148.dp,
    modifier: Modifier = Modifier,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (score / 100f).coerceIn(0f, 1f),
        animationSpec = tween(750),
        label = "gauge_progress",
    )
    val accent = statusColorFor(status)

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeW = 12.dp.toPx()
            val inset = strokeW / 2f + 4.dp.toPx()
            val arcSize = Size(this.size.width - inset * 2f, this.size.height - inset * 2f)

            drawArc(
                color = Color(0xFF1A3649),
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeW, cap = StrokeCap.Round),
            )
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(ElectricCyan, accent, accent)
                ),
                startAngle = 140f,
                sweepAngle = 260f * animatedProgress,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeW, cap = StrokeCap.Round),
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$score",
                style = MaterialTheme.typography.displayLarge.copy(color = accent),
            )
            Text(
                text = "/ 100",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun ScoreTrendChart(
    records: List<ScreeningRecord>,
    modifier: Modifier = Modifier,
) {
    val ordered = records.take(10).reversed()
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Tren Skor Kesehatan",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${ordered.size} pemindaian",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan,
                )
            }
            Spacer(Modifier.height(12.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                val padX = 18.dp.toPx()
                val padY = 16.dp.toPx()
                val chartW = size.width - padX * 2f
                val chartH = size.height - padY * 2f

                fun yForScore(s: Float): Float = padY + (1f - s.coerceIn(0f, 100f) / 100f) * chartH

                val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                // Optimal line (80) & Sedang line (60)
                drawLine(
                    color = OptimalGreen.copy(alpha = 0.35f),
                    start = Offset(padX, yForScore(80f)),
                    end = Offset(size.width - padX, yForScore(80f)),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = dash,
                )
                drawLine(
                    color = SedangAmber.copy(alpha = 0.35f),
                    start = Offset(padX, yForScore(60f)),
                    end = Offset(size.width - padX, yForScore(60f)),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = dash,
                )

                if (ordered.isEmpty()) return@Canvas

                val points = ordered.mapIndexed { idx, rec ->
                    val px = if (ordered.size == 1) {
                        size.width * 0.5f
                    } else {
                        padX + (idx.toFloat() / (ordered.size - 1)) * chartW
                    }
                    val py = yForScore(rec.overallScore.toFloat())
                    Offset(px, py) to rec.statusEnum
                }

                if (points.size >= 2) {
                    val linePath = Path()
                    val areaPath = Path()
                    points.forEachIndexed { idx, (pt, _) ->
                        if (idx == 0) {
                            linePath.moveTo(pt.x, pt.y)
                            areaPath.moveTo(pt.x, size.height - padY)
                            areaPath.lineTo(pt.x, pt.y)
                        } else {
                            linePath.lineTo(pt.x, pt.y)
                            areaPath.lineTo(pt.x, pt.y)
                        }
                    }
                    areaPath.lineTo(points.last().first.x, size.height - padY)
                    areaPath.close()

                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(ElectricCyan.copy(alpha = 0.25f), Color.Transparent),
                            startY = padY,
                            endY = size.height - padY,
                        ),
                    )
                    drawPath(
                        path = linePath,
                        color = ElectricCyan,
                        style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round),
                    )
                }

                points.forEach { (pt, status) ->
                    val dotColor = statusColorFor(status)
                    drawCircle(color = dotColor.copy(alpha = 0.35f), radius = 9.dp.toPx(), center = pt)
                    drawCircle(color = dotColor, radius = 4.5.dp.toPx(), center = pt)
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                LegendDot(OptimalGreen, "Optimal ≥80")
                LegendDot(SedangAmber, "Sedang 60–79")
                LegendDot(PerhatianCoral, "Perhatian <60")
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun DisclaimerBanner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier
                    .size(18.dp)
                    .padding(top = 1.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.disclaimer_banner),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun EmptyStatePanel(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(ElectricCyan.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(30.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
