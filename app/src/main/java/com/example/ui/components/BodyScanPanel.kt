package com.example.ui.components

import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.os.Build
import android.widget.ImageView
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.R
import com.example.data.OrganEvaluation
import com.example.ui.theme.BioTeal
import com.example.ui.theme.ElectricCyan
import com.example.viewmodel.ScanPhase
import kotlin.math.roundToInt

/**
 * Kolom Pemindaian Tubuh Manusia menggunakan animasi GIF X-ray torso
 * dengan efek sapuan sinar laser biru/cyan dan sudut bidik holografik (tanpa titik-titik hijau).
 */
@Composable
fun BodyScanPanel(
    selectedOrgan: OrganEvaluation,
    scanPhase: ScanPhase,
    scanProgress: Float,
    modifier: Modifier = Modifier,
) {
    val isScanning = scanPhase == ScanPhase.SCANNING
    val infiniteTransition = rememberInfiniteTransition(label = "body_laser_scan")
    val autoSweep by infiniteTransition.animateFloat(
        initialValue = 0.04f,
        targetValue = 0.96f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "auto_sweep",
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow_pulse",
    )

    val beamNormY = if (isScanning) scanProgress.coerceIn(0.03f, 0.97f) else autoSweep
    val organColor = statusColorFor(selectedOrgan.status)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("body_scan_column"),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF04101A),
        border = BorderStroke(
            width = 1.2.dp,
            color = if (isScanning) ElectricCyan.copy(alpha = 0.72f) else ElectricCyan.copy(alpha = 0.34f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PEMINDAIAN TUBUH",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                    )
                    Text(
                        text = "Anatomi X-Ray",
                        style = MaterialTheme.typography.titleLarge,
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
                                .background(ElectricCyan.copy(alpha = glowPulse))
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = when (scanPhase) {
                                ScanPhase.SCANNING -> "${(scanProgress * 100).roundToInt()}%"
                                ScanPhase.COMPLETED -> "SELESAI"
                                ScanPhase.IDLE -> "SCANNING"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan,
                        )
                    }
                }
            }

            // Animated Human Body X-Ray Viewport with Clean Holographic Laser Beam Effect
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(438f / 390f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF010A18))
            ) {
                AnimatedTorsoGif(
                    gifResId = R.raw.body_scan_torso,
                    fallbackImageResId = R.drawable.img_body_scan_torso,
                    contentDescription = "Pemindaian tubuh manusia X-ray",
                    modifier = Modifier.fillMaxSize(),
                )

                // Clean sweeping laser scan plane + diagnostic scanlines + corner brackets (NO green dots)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Subtle horizontal scanlines
                    val stepY = 14.dp.toPx()
                    var gy = stepY
                    while (gy < h) {
                        drawLine(
                            color = ElectricCyan.copy(alpha = 0.05f),
                            start = Offset(0f, gy),
                            end = Offset(w, gy),
                            strokeWidth = 0.7.dp.toPx(),
                        )
                        gy += stepY
                    }

                    // Volumetric horizontal laser glow band
                    val beamY = beamNormY * h
                    val bandHalf = 28.dp.toPx()
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                ElectricCyan.copy(alpha = 0.16f * glowPulse),
                                BioTeal.copy(alpha = 0.36f * glowPulse),
                                ElectricCyan.copy(alpha = 0.16f * glowPulse),
                                Color.Transparent,
                            ),
                            startY = beamY - bandHalf,
                            endY = beamY + bandHalf,
                        ),
                        topLeft = Offset(0f, beamY - bandHalf),
                        size = Size(w, bandHalf * 2f),
                    )
                    // Sharp cyan laser scan line
                    drawLine(
                        color = ElectricCyan.copy(alpha = 0.96f),
                        start = Offset(0f, beamY),
                        end = Offset(w, beamY),
                        strokeWidth = 2.4.dp.toPx(),
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.88f),
                        start = Offset(0f, beamY),
                        end = Offset(w, beamY),
                        strokeWidth = 1.dp.toPx(),
                    )

                    // Corner targeting brackets
                    val pad = 10.dp.toPx()
                    val len = 18.dp.toPx()
                    val brStroke = 2.dp.toPx()
                    val brColor = ElectricCyan.copy(alpha = 0.85f)
                    drawLine(brColor, Offset(pad, pad), Offset(pad + len, pad), brStroke, StrokeCap.Round)
                    drawLine(brColor, Offset(pad, pad), Offset(pad, pad + len), brStroke, StrokeCap.Round)
                    drawLine(brColor, Offset(w - pad, pad), Offset(w - pad - len, pad), brStroke, StrokeCap.Round)
                    drawLine(brColor, Offset(w - pad, pad), Offset(w - pad, pad + len), brStroke, StrokeCap.Round)
                    drawLine(brColor, Offset(pad, h - pad), Offset(pad + len, h - pad), brStroke, StrokeCap.Round)
                    drawLine(brColor, Offset(pad, h - pad), Offset(pad, h - pad - len), brStroke, StrokeCap.Round)
                    drawLine(brColor, Offset(w - pad, h - pad), Offset(w - pad - len, h - pad), brStroke, StrokeCap.Round)
                    drawLine(brColor, Offset(w - pad, h - pad), Offset(w - pad, h - pad - len), brStroke, StrokeCap.Round)
                }

                // Bottom-left laser scan readout pill
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xCC03111E),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp),
                ) {
                    Text(
                        text = if (isScanning) "MEMINDAI ${(beamNormY * 100).roundToInt()}%" else "LASER SCAN AKTIF",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            if (isScanning) {
                LinearProgressIndicator(
                    progress = { scanProgress },
                    color = ElectricCyan,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(99.dp)),
                )
            }

            // Footer strip displaying active focused organ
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
                        text = "Fokus: ${selectedOrgan.organ.nameId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${selectedOrgan.score}/100 • ${selectedOrgan.status.label}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = organColor,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedTorsoGif(
    gifResId: Int,
    fallbackImageResId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val isPreview = LocalInspectionMode.current
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && !isPreview) {
        AndroidView(
            modifier = modifier,
            factory = { ctx ->
                ImageView(ctx).apply {
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    setBackgroundColor(android.graphics.Color.TRANSPARENT)
                    this.contentDescription = contentDescription
                }
            },
            update = { imageView ->
                imageView.contentDescription = contentDescription
                if (imageView.tag != gifResId) {
                    (imageView.drawable as? AnimatedImageDrawable)?.stop()
                    imageView.tag = gifResId
                    try {
                        val source = ImageDecoder.createSource(imageView.resources, gifResId)
                        val drawable = ImageDecoder.decodeDrawable(source)
                        imageView.setImageDrawable(drawable)
                        if (drawable is AnimatedImageDrawable) {
                            drawable.repeatCount = AnimatedImageDrawable.REPEAT_INFINITE
                            drawable.start()
                        }
                    } catch (_: Exception) {
                        imageView.setImageResource(fallbackImageResId)
                    }
                }
            },
        )
    } else {
        val previewPainter = if (isPreview) painterResource(fallbackImageResId) else null
        AsyncImage(
            model = fallbackImageResId,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Fit,
            modifier = modifier,
        )
    }
}
