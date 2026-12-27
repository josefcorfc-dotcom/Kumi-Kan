package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.CollatzMetrics
import com.example.ui.theme.AlephSky
import com.example.ui.theme.CoGold
import com.example.ui.theme.IndustrialAmber
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TransfinitePurple
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Analog radial gauge reflecting real-time Collatz (3x+1) parity entropy and amplitude.
 */
@Composable
fun CollatzEntropyGauge(
    metrics: CollatzMetrics,
    modifier: Modifier = Modifier
) {
    val animatedNeedle by animateFloatAsState(
        targetValue = metrics.entropyNormalized.toFloat().coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "collatz_needle"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .aspectRatio(1.45f),
            contentAlignment = Alignment.BottomCenter
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 14.dp.toPx()
                val arcDiameter = minOf(size.width * 0.88f, size.height * 1.45f)
                val arcLeft = (size.width - arcDiameter) / 2f
                val arcTop = size.height * 0.14f
                val arcSize = Size(arcDiameter, arcDiameter)
                val startAngle = 165f
                val sweepTotal = 210f

                // Track arc
                drawArc(
                    color = Color(0xFF1E293B),
                    startAngle = startAngle,
                    sweepAngle = sweepTotal,
                    useCenter = false,
                    topLeft = Offset(arcLeft, arcTop),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Active gradient arc
                drawArc(
                    brush = Brush.sweepGradient(
                        0.0f to SuccessEmerald,
                        0.45f to AlephSky,
                        0.75f to CoGold,
                        1.0f to IndustrialAmber,
                        center = Offset(size.width / 2f, arcTop + arcDiameter / 2f)
                    ),
                    startAngle = startAngle,
                    sweepAngle = sweepTotal * animatedNeedle,
                    useCenter = false,
                    topLeft = Offset(arcLeft, arcTop),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Tick marks around the dial
                val center = Offset(size.width / 2f, arcTop + arcDiameter / 2f)
                val tickOuter = arcDiameter / 2f - strokeWidth * 0.85f
                val tickInnerMajor = tickOuter - 12.dp.toPx()
                val tickInnerMinor = tickOuter - 6.dp.toPx()
                val totalTicks = 20
                for (i in 0..totalTicks) {
                    val deg = startAngle + (sweepTotal * i / totalTicks)
                    val rad = deg * PI / 180.0
                    val isMajor = i % 5 == 0
                    val inner = if (isMajor) tickInnerMajor else tickInnerMinor
                    drawLine(
                        color = if (i / totalTicks.toFloat() <= animatedNeedle) AlephSky else TextMuted.copy(alpha = 0.5f),
                        start = Offset(
                            (center.x + inner * cos(rad)).toFloat(),
                            (center.y + inner * sin(rad)).toFloat()
                        ),
                        end = Offset(
                            (center.x + tickOuter * cos(rad)).toFloat(),
                            (center.y + tickOuter * sin(rad)).toFloat()
                        ),
                        strokeWidth = if (isMajor) 2.2.dp.toPx() else 1.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Needle
                val needleDeg = startAngle + sweepTotal * animatedNeedle
                val needleRad = needleDeg * PI / 180.0
                val needleLength = arcDiameter / 2f - strokeWidth * 1.15f
                val tip = Offset(
                    (center.x + needleLength * cos(needleRad)).toFloat(),
                    (center.y + needleLength * sin(needleRad)).toFloat()
                )
                drawLine(
                    color = CoGold,
                    start = center,
                    end = tip,
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(color = CoGold, radius = 7.dp.toPx(), center = center)
                drawCircle(color = Color(0xFF020617), radius = 3.dp.toPx(), center = center)
            }

            Column(
                modifier = Modifier.padding(bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "%.3f".format(metrics.entropyBits),
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Text(
                    text = "bits · índice %.0f%%".format(metrics.entropyNormalized * 100),
                    style = MaterialTheme.typography.labelSmall,
                    color = AlephSky
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            GaugeReadoutPill("SEED", "${metrics.seed}", TransfinitePurple)
            GaugeReadoutPill("VAL(n)", "${metrics.currentValue}", CoGold)
            GaugeReadoutPill("PICO", "${metrics.peakValue}", IndustrialAmber)
            GaugeReadoutPill("PASOS", "${metrics.stepsToOne}", SuccessEmerald)
        }
    }
}

@Composable
private fun GaugeReadoutPill(label: String, value: String, accent: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = accent
        )
    }
}
