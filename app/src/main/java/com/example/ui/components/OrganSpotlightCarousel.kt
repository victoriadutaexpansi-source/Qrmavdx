package com.example.ui.components

import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import android.os.Build
import android.widget.ImageView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.data.OrganEvaluation
import com.example.ui.theme.BioTeal
import com.example.ui.theme.ElectricCyan
import com.example.viewmodel.ScanPhase
import kotlinx.coroutines.delay

/**
 * Kolom Pindai Organ Bergantian yang menampilkan animasi X-ray GIF 12 organ
 * secara bergantian dengan efek laser pemindai holografik, HUD target, dan kontrol interaktif.
 */
@Composable
fun OrganSpotlightCarousel(
    evaluations: List<OrganEvaluation>,
    selectedOrganId: String,
    scanPhase: ScanPhase,
    onSelectOrgan: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (evaluations.isEmpty()) return

    var autoCycle by remember { mutableStateOf(true) }
    var cycleProgress by remember { mutableFloatStateOf(0f) }

    val currentIndex = remember(evaluations, selectedOrganId) {
        evaluations.indexOfFirst { it.organ.id == selectedOrganId }.takeIf { it >= 0 } ?: 0
    }
    val activeEval = evaluations[currentIndex]
    val accentColor = statusColorFor(activeEval.status)

    // Auto-alternate through all 12 organs when autoCycle is ON and full scan isn't driving the selection
    LaunchedEffect(autoCycle, scanPhase, currentIndex, evaluations.size) {
        if (!autoCycle || scanPhase == ScanPhase.SCANNING) {
            cycleProgress = 0f
            return@LaunchedEffect
        }
        val durationMs = 3000L
        val tickMs = 50L
        val steps = (durationMs / tickMs).toInt()
        for (i in 1..steps) {
            delay(tickMs)
            cycleProgress = i / steps.toFloat()
        }
        val nextIdx = (currentIndex + 1) % evaluations.size
        onSelectOrgan(evaluations[nextIdx].organ.id)
    }

    // Smooth vertical holographic laser beam sweeping over the active organ image
    val infiniteTransition = rememberInfiniteTransition(label = "organ_laser_scan")
    val beamPos by infiniteTransition.animateFloat(
        initialValue = 0.04f,
        targetValue = 0.96f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (scanPhase == ScanPhase.SCANNING) 1100 else 1900,
                easing = FastOutSlowInEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "beam_y",
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow_pulse",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("organ_spotlight_column"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.50f)),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PINDAI ORGAN BERGANTIAN",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                    )
                    Text(
                        text = "${activeEval.organ.nameId} (${currentIndex + 1}/${evaluations.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                HealthStatusBadge(activeEval.status)
            }

            // Animated Organ X-Ray Viewport with Holographic Laser Scan Overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black)
            ) {
                AnimatedContent(
                    targetState = activeEval,
                    transitionSpec = {
                        (fadeIn(tween(420)) + scaleIn(tween(420), initialScale = 0.94f))
                            .togetherWith(fadeOut(tween(300)) + scaleOut(tween(300), targetScale = 1.04f))
                    },
                    label = "organ_image_switch",
                    modifier = Modifier.fillMaxSize(),
                ) { eval ->
                    AnimatedOrganVisual(
                        gifResId = eval.organ.gifResId,
                        fallbackImageResId = eval.organ.imageResId,
                        contentDescription = "Animasi pindai organ ${eval.organ.nameId}",
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                // Subtle holographic scan grid + corner targeting brackets + laser scan beam
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Faint horizontal diagnostic scanlines
                    val lineStep = 14.dp.toPx()
                    var gy = lineStep
                    while (gy < h) {
                        drawLine(
                            color = ElectricCyan.copy(alpha = 0.055f),
                            start = Offset(0f, gy),
                            end = Offset(w, gy),
                            strokeWidth = 0.7.dp.toPx(),
                        )
                        gy += lineStep
                    }

                    // Active sweeping volumetric scan glow
                    val beamY = beamPos * h
                    val bandHalf = 26.dp.toPx()
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                ElectricCyan.copy(alpha = 0.16f * glowPulse),
                                accentColor.copy(alpha = 0.34f * glowPulse),
                                ElectricCyan.copy(alpha = 0.16f * glowPulse),
                                Color.Transparent,
                            ),
                            startY = beamY - bandHalf,
                            endY = beamY + bandHalf,
                        ),
                        topLeft = Offset(0f, beamY - bandHalf),
                        size = Size(w, bandHalf * 2f),
                    )
                    // Sharp horizontal laser beam
                    drawLine(
                        color = Color.White.copy(alpha = 0.85f),
                        start = Offset(0f, beamY),
                        end = Offset(w, beamY),
                        strokeWidth = 1.6.dp.toPx(),
                    )
                    drawLine(
                        color = accentColor.copy(alpha = 0.95f),
                        start = Offset(0f, beamY),
                        end = Offset(w, beamY),
                        strokeWidth = 3.2.dp.toPx(),
                    )

                    // Corner targeting brackets
                    val pad = 10.dp.toPx()
                    val len = 18.dp.toPx()
                    val brStroke = 2.dp.toPx()
                    val brColor = ElectricCyan.copy(alpha = 0.82f)
                    // Top-left
                    drawLine(brColor, Offset(pad, pad), Offset(pad + len, pad), brStroke, StrokeCap.Round)
                    drawLine(brColor, Offset(pad, pad), Offset(pad, pad + len), brStroke, StrokeCap.Round)
                    // Top-right
                    drawLine(brColor, Offset(w - pad, pad), Offset(w - pad - len, pad), brStroke, StrokeCap.Round)
                    drawLine(brColor, Offset(w - pad, pad), Offset(w - pad, pad + len), brStroke, StrokeCap.Round)
                    // Bottom-left
                    drawLine(brColor, Offset(pad, h - pad), Offset(pad + len, h - pad), brStroke, StrokeCap.Round)
                    drawLine(brColor, Offset(pad, h - pad), Offset(pad, h - pad - len), brStroke, StrokeCap.Round)
                    // Bottom-right
                    drawLine(brColor, Offset(w - pad, h - pad), Offset(w - pad - len, h - pad), brStroke, StrokeCap.Round)
                    drawLine(brColor, Offset(w - pad, h - pad), Offset(w - pad, h - pad - len), brStroke, StrokeCap.Round)
                }

                // Top-left live HUD indicator
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xCC04111B),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (autoCycle || scanPhase == ScanPhase.SCANNING) ElectricCyan else BioTeal)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (scanPhase == ScanPhase.SCANNING) "SCAN AKTIF" else if (autoCycle) "AUTO PINDAI" else "TERJEDA",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan,
                        )
                    }
                }

                // Bottom-right score pill
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xCC04111B),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(14.dp),
                ) {
                    Text(
                        text = "${activeEval.score}/100",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            // Slim auto-advance cycle progress bar
            if (autoCycle && scanPhase != ScanPhase.SCANNING) {
                LinearProgressIndicator(
                    progress = { cycleProgress },
                    color = ElectricCyan,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(99.dp)),
                )
            }

            // 12-segment indicator bar colored by each organ's real-time health status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                evaluations.forEach { eval ->
                    val isActive = eval.organ.id == activeEval.organ.id
                    val c = statusColorFor(eval.status)
                    Box(
                        modifier = Modifier
                            .weight(if (isActive) 1.9f else 1f)
                            .height(if (isActive) 6.dp else 4.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(if (isActive) c else c.copy(alpha = 0.32f))
                            .clickable { onSelectOrgan(eval.organ.id) }
                    )
                }
            }

            // Bottom metric readout & Prev / Play-Pause / Next controls (48.dp touch targets!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activeEval.organ.systemName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = activeEval.metricReadout,
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            val prevIdx = if (currentIndex == 0) evaluations.lastIndex else currentIndex - 1
                            onSelectOrgan(evaluations[prevIdx].organ.id)
                        },
                        modifier = Modifier.testTag("spotlight_prev_organ"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                            contentDescription = "Organ sebelumnya",
                            tint = ElectricCyan,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    IconButton(
                        onClick = { autoCycle = !autoCycle },
                        modifier = Modifier.testTag("spotlight_toggle_cycle"),
                    ) {
                        Icon(
                            imageVector = if (autoCycle) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                            contentDescription = if (autoCycle) "Jeda pergantian otomatis" else "Putar pergantian otomatis",
                            tint = if (autoCycle) BioTeal else ElectricCyan,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    IconButton(
                        onClick = {
                            val nextIdx = (currentIndex + 1) % evaluations.size
                            onSelectOrgan(evaluations[nextIdx].organ.id)
                        },
                        modifier = Modifier.testTag("spotlight_next_organ"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                            contentDescription = "Organ berikutnya",
                            tint = ElectricCyan,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Memutar animasi GIF asli menggunakan ImageDecoder/AnimatedImageDrawable pada API 28+,
 * dengan fallback AsyncImage JPG untuk API 24–27 dan mode Compose Preview.
 */
@Composable
private fun AnimatedOrganVisual(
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
                    setBackgroundColor(android.graphics.Color.BLACK)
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
            modifier = modifier.background(Color.Black),
        )
    }
}
