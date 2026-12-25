package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.HealthStatus
import com.example.data.PatientRecord
import com.example.ui.theme.BioTeal
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.OptimalGreen
import com.example.ui.theme.PerhatianCoral
import com.example.ui.theme.SedangAmber
import com.example.viewmodel.ScanPhase
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

/**
 * Panel monitor multiparameter yang menampilkan tiga gelombang fisiologis real-time:
 * 1. EKG (Lead II P-QRS-T)
 * 2. SpO2 (Plethysmograph / PPG)
 * 3. BPM (Frekuensi & ritme denyut nadi)
 */
@Composable
fun VitalWaveformsPanel(
    patient: PatientRecord,
    scanPhase: ScanPhase,
    modifier: Modifier = Modifier,
) {
    val hr = patient.heartRateBpm.coerceIn(40L, 180L)
    val spo2 = patient.spo2Percent.coerceIn(70L, 100L)
    val cycleMs = (60000L / hr).toInt().coerceIn(420, 1500)
    val isScanning = scanPhase == ScanPhase.SCANNING

    val infiniteTransition = rememberInfiniteTransition(label = "vital_waveforms")
    val waveShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleMs * 2, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wave_shift",
    )
    val slowShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleMs * 4, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "slow_shift",
    )
    val ledAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isScanning) 480 else 950, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "led_pulse",
    )

    val ekgColor = ElectricCyan
    val spo2Color = when {
        spo2 >= 95L -> OptimalGreen
        spo2 >= 91L -> SedangAmber
        else -> PerhatianCoral
    }
    val bpmColor = when {
        hr in 58L..95L -> SedangAmber
        else -> PerhatianCoral
    }

    val ekgStatus = when {
        hr < 55L -> "BRADI"
        hr > 100L -> "TAKI"
        else -> "SINUS"
    }
    val spo2Status = when {
        spo2 >= 95L -> "NORMAL"
        spo2 >= 91L -> "PANTAU"
        else -> "RENDAH"
    }
    val bpmStatus = when {
        hr < 55L -> "LAMBAT"
        hr in 55L..95L -> "IDEAL"
        else -> "CEPAT"
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("vital_waveforms_panel"),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF04101A),
        border = BorderStroke(
            width = 1.2.dp,
            color = if (isScanning) ElectricCyan.copy(alpha = 0.7f) else ElectricCyan.copy(alpha = 0.30f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Top monitor header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MONITOR VITAL REAL-TIME",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                    )
                    Text(
                        text = "Gelombang EKG • SpO2 • BPM",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = Color(0xFF071E2E),
                    border = BorderStroke(
                        1.dp,
                        (if (isScanning) ElectricCyan else BioTeal).copy(alpha = 0.55f),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(
                                    (if (isScanning) ElectricCyan else OptimalGreen).copy(alpha = ledAlpha)
                                )
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = when (scanPhase) {
                                ScanPhase.SCANNING -> "SCAN AKTIF"
                                ScanPhase.COMPLETED -> "SELESAI"
                                ScanPhase.IDLE -> "LIVE"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isScanning) ElectricCyan else BioTeal,
                        )
                    }
                }
            }

            // Channel 1: EKG (Lead II P-QRS-T)
            WaveformChannelRow(
                tag = "EKG",
                subtitle = "Lead II • $ekgStatus",
                valueText = "${patient.systolicBp}/${patient.diastolicBp}",
                unitText = "mmHg",
                accentColor = ekgColor,
                testTagName = "waveform_ekg_row",
            ) {
                drawMonitorGrid(ekgColor)
                drawEkgTrace(
                    shift = waveShift,
                    color = ekgColor,
                    isScanning = isScanning,
                )
            }

            // Channel 2: SpO2 (Arterial Plethysmograph / PPG)
            val spo2Amplitude = (0.55f + ((spo2 - 70L) / 30f) * 0.40f).coerceIn(0.45f, 0.96f)
            WaveformChannelRow(
                tag = "SpO2",
                subtitle = "Pleth PPG • $spo2Status",
                valueText = "$spo2",
                unitText = "%",
                accentColor = spo2Color,
                testTagName = "waveform_spo2_row",
            ) {
                drawMonitorGrid(spo2Color)
                drawSpo2Trace(
                    shift = waveShift,
                    amplitudeScale = spo2Amplitude,
                    color = spo2Color,
                )
            }

            // Channel 3: BPM (Heart Rate Rhythm & Trend Envelope)
            WaveformChannelRow(
                tag = "BPM",
                subtitle = "Ritme Nadi • $bpmStatus",
                valueText = "$hr",
                unitText = "bpm",
                accentColor = bpmColor,
                testTagName = "waveform_bpm_row",
            ) {
                drawMonitorGrid(bpmColor)
                drawBpmTrace(
                    fastShift = waveShift,
                    slowShift = slowShift,
                    heartRate = hr,
                    color = bpmColor,
                )
            }

            // Compact vital footer strip
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF071A28),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "TD ${patient.systolicBp}/${patient.diastolicBp} mmHg",
                        style = MaterialTheme.typography.labelSmall,
                        color = ekgColor.copy(alpha = 0.9f),
                    )
                    Text(
                        text = "Gula ${patient.bloodSugarMgDl} mg/dL",
                        style = MaterialTheme.typography.labelSmall,
                        color = spo2Color.copy(alpha = 0.9f),
                    )
                    Text(
                        text = "Kol ${patient.cholesterolMgDl} mg/dL",
                        style = MaterialTheme.typography.labelSmall,
                        color = bpmColor.copy(alpha = 0.9f),
                    )
                }
            }
        }
    }
}

@Composable
private fun WaveformChannelRow(
    tag: String,
    subtitle: String,
    valueText: String,
    unitText: String,
    accentColor: Color,
    testTagName: String,
    onDrawWave: DrawScope.() -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(78.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF061624))
            .border(1.dp, accentColor.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag(testTagName),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Left: Waveform oscilloscope trace
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF030D16))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 4.dp),
                onDraw = onDrawWave,
            )
            // Small floating channel tag in top-left of trace
            Text(
                text = tag,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = accentColor,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 6.dp, top = 3.dp),
            )
        }

        // Right: Live numerical readout
        Column(
            modifier = Modifier.width(96.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Center,
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = valueText,
                    style = if (valueText.length >= 6) {
                        MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    } else {
                        MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    },
                    color = accentColor,
                    maxLines = 1,
                    softWrap = false,
                )
            }
            Text(
                text = unitText,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor.copy(alpha = 0.85f),
                maxLines = 1,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun DrawScope.drawMonitorGrid(accentColor: Color) {
    val gridColor = accentColor.copy(alpha = 0.08f)
    val cols = 6
    val rows = 3
    for (c in 1 until cols) {
        val x = size.width * (c / cols.toFloat())
        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 0.7.dp.toPx())
    }
    for (r in 1 until rows) {
        val y = size.height * (r / rows.toFloat())
        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 0.7.dp.toPx())
    }
}

private fun DrawScope.drawEkgTrace(
    shift: Float,
    color: Color,
    isScanning: Boolean,
) {
    val w = size.width
    val h = size.height
    val midY = h * 0.62f
    val amp = h * (if (isScanning) 0.44f else 0.39f)
    val steps = 110
    val path = Path()
    var headOffset = Offset.Zero

    for (i in 0..steps) {
        val normX = i / steps.toFloat()
        val raw = (normX * 2.5f - shift * 2f) % 1f
        val u = if (raw < 0f) raw + 1f else raw
        // Realistic Lead II P-QRS-T complex
        val yOffset = when {
            u in 0.08f..0.18f -> -sin(((u - 0.08f) / 0.10f) * PI).toFloat() * 0.18f // P wave
            u in 0.27f..0.31f -> sin(((u - 0.27f) / 0.04f) * PI).toFloat() * 0.22f  // Q dip
            u in 0.31f..0.37f -> -sin(((u - 0.31f) / 0.06f) * PI).toFloat() * 1.00f // R spike
            u in 0.37f..0.42f -> sin(((u - 0.37f) / 0.05f) * PI).toFloat() * 0.36f  // S dip
            u in 0.56f..0.72f -> -sin(((u - 0.56f) / 0.16f) * PI).toFloat() * 0.26f // T wave
            else -> 0f
        }
        val px = normX * w
        val py = midY + yOffset * amp
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        if (i == steps) headOffset = Offset(px, py)
    }

    drawPath(
        path = path,
        color = color.copy(alpha = 0.22f),
        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    drawCircle(color = Color.White, radius = 2.4.dp.toPx(), center = headOffset)
}

private fun DrawScope.drawSpo2Trace(
    shift: Float,
    amplitudeScale: Float,
    color: Color,
) {
    val w = size.width
    val h = size.height
    val baseY = h * 0.86f
    val amp = h * 0.62f * amplitudeScale
    val steps = 100
    val linePath = Path()
    val fillPath = Path()
    var headOffset = Offset.Zero

    for (i in 0..steps) {
        val normX = i / steps.toFloat()
        val raw = (normX * 2.5f - shift * 2f) % 1f
        val u = if (raw < 0f) raw + 1f else raw
        // Arterial plethysmograph (systolic peak + dicrotic notch + diastolic wave)
        val systolic = exp(-((u - 0.24f) / 0.10f).toDouble().pow(2.0)).toFloat() * 0.96f
        val dicrotic = exp(-((u - 0.49f) / 0.13f).toDouble().pow(2.0)).toFloat() * 0.42f
        val notchDip = -exp(-((u - 0.37f) / 0.045f).toDouble().pow(2.0)).toFloat() * 0.14f
        val wave = (systolic + dicrotic + notchDip).coerceIn(0f, 1.0f)

        val px = normX * w
        val py = baseY - wave * amp
        if (i == 0) {
            linePath.moveTo(px, py)
            fillPath.moveTo(px, baseY)
            fillPath.lineTo(px, py)
        } else {
            linePath.lineTo(px, py)
            fillPath.lineTo(px, py)
        }
        if (i == steps) headOffset = Offset(px, py)
    }
    fillPath.lineTo(w, baseY)
    fillPath.close()

    drawPath(
        path = fillPath,
        brush = Brush.verticalGradient(
            colors = listOf(color.copy(alpha = 0.28f), Color.Transparent),
            startY = baseY - amp,
            endY = baseY,
        ),
    )
    drawPath(
        path = linePath,
        color = color,
        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    drawCircle(color = Color.White, radius = 2.4.dp.toPx(), center = headOffset)
}

private fun DrawScope.drawBpmTrace(
    fastShift: Float,
    slowShift: Float,
    heartRate: Long,
    color: Color,
) {
    val w = size.width
    val h = size.height
    val baseY = h * 0.86f
    val levelNorm = ((heartRate - 40f) / 110f).coerceIn(0.22f, 0.90f)
    val midY = baseY - h * 0.56f * levelNorm

    // Subtle rhythmic pulse bars across the trace
    val barCount = 24
    val barStep = w / barCount
    for (b in 0 until barCount) {
        val normX = b / barCount.toFloat()
        val raw = (normX * 2.5f - fastShift * 2f) % 1f
        val u = if (raw < 0f) raw + 1f else raw
        val pulse = exp(-((u - 0.3f) / 0.14f).toDouble().pow(2.0)).toFloat()
        val barH = (h * 0.14f) + pulse * (h * 0.38f * levelNorm)
        val bx = b * barStep + barStep * 0.5f
        drawLine(
            color = color.copy(alpha = 0.22f + pulse * 0.35f),
            start = Offset(bx, baseY),
            end = Offset(bx, (baseY - barH).coerceAtLeast(h * 0.12f)),
            strokeWidth = (barStep * 0.34f).coerceIn(2.dp.toPx(), 5.dp.toPx()),
            cap = StrokeCap.Round,
        )
    }

    // Continuous smooth BPM heart-rate variability wave overlay
    val steps = 80
    val linePath = Path()
    var headOffset = Offset.Zero
    for (i in 0..steps) {
        val normX = i / steps.toFloat()
        val phase1 = (normX * 4f - fastShift * 2f) * 2f * PI.toFloat()
        val phase2 = (normX * 2f - slowShift * 2f) * 2f * PI.toFloat()
        val wave = sin(phase1) * 0.14f + sin(phase2) * 0.08f
        val px = normX * w
        val py = (midY - wave * h).coerceIn(h * 0.14f, baseY - 4.dp.toPx())
        if (i == 0) linePath.moveTo(px, py) else linePath.lineTo(px, py)
        if (i == steps) headOffset = Offset(px, py)
    }
    drawPath(
        path = linePath,
        color = color,
        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    drawCircle(color = Color.White, radius = 2.4.dp.toPx(), center = headOffset)
}

fun statusColorFor(status: HealthStatus): Color = when (status) {
    HealthStatus.OPTIMAL -> OptimalGreen
    HealthStatus.SEDANG -> SedangAmber
    HealthStatus.PERHATIAN -> PerhatianCoral
}
