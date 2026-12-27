package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CollatzMetrics
import com.example.ui.theme.AlephSky
import com.example.ui.theme.CoGold
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.IndustrialAmber
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TransfinitePurple
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Interactive radar visualization for the San Quintín reference node (MX-SQ-3000).
 * The vector indicator responds deterministically to the live Collatz (3x+1) trajectory.
 */
@Composable
fun SanQuintinRadarCard(
    collatz: CollatzMetrics,
    networkTransport: String,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "radar")
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep_angle"
    )

    val targetRadiusFraction = (0.22f + 0.62f * collatz.entropyNormalized.toFloat()).coerceIn(0.18f, 0.85f)
    val targetAngleRad = ((collatz.currentValue * 37L) % 360L).toFloat() * (PI.toFloat() / 180f)

    val animRadius by animateFloatAsState(
        targetValue = targetRadiusFraction,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "radar_radius"
    )
    val animAngle by animateFloatAsState(
        targetValue = targetAngleRad,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessVeryLow),
        label = "radar_angle"
    )

    HyperCardinalCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = CoGold.copy(alpha = 0.25f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Public,
                    contentDescription = null,
                    tint = AlephSky,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "NODO SAN QUINTÍN · GEO-REF",
                    style = MaterialTheme.typography.titleSmall,
                    color = AlephSky
                )
            }
            Text(
                text = networkTransport,
                style = MaterialTheme.typography.labelSmall,
                color = SuccessEmerald
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        val seasonLabel = remember {
            val cal = Calendar.getInstance(TimeZone.getTimeZone("America/Tijuana"))
            val month = cal.get(Calendar.MONTH)
            val year = cal.get(Calendar.YEAR)
            val season = when (month) {
                Calendar.MARCH, Calendar.APRIL, Calendar.MAY -> "PRIMAVERA"
                Calendar.JUNE, Calendar.JULY, Calendar.AUGUST -> "VERANO"
                Calendar.SEPTEMBER, Calendar.OCTOBER, Calendar.NOVEMBER -> "OTONO"
                else -> "INVIERNO"
            }
            "${season}_$year"
        }

        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            GeoMatrixRow(label = "COORDENADA", value = "30.48° N, 115.94° W", valueColor = AlephSky)
            GeoMatrixRow(label = "ESTACIONAL", value = seasonLabel, valueColor = SuccessEmerald)
            GeoMatrixRow(label = "RED_LOCAL", value = "$networkTransport [REAL]", valueColor = TextPrimary)
            GeoMatrixRow(label = "PROTEÍNA", value = "TMPRSS11C_REF", valueColor = CoGold)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "NODO MX-SQ-3000",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            Text(
                text = "AZ %03.0f° · r=%.2f".format(sweepAngle, animRadius),
                style = MaterialTheme.typography.bodySmall,
                color = CoGold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(152.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(CoGold.copy(alpha = 0.08f), DeepSlate.copy(alpha = 0.92f))
                    )
                )
                .border(1.dp, CoGold.copy(alpha = 0.2f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxR = minOf(size.width, size.height) * 0.44f

                // Concentric rings
                listOf(0.45f, 0.72f, 1.0f).forEach { factor ->
                    drawCircle(
                        color = AlephSky.copy(alpha = 0.18f),
                        radius = maxR * factor,
                        center = center,
                        style = Stroke(width = 1.dp.toPx())
                    )
                }

                // Crosshair axes
                drawLine(
                    color = AlephSky.copy(alpha = 0.12f),
                    start = Offset(center.x - maxR, center.y),
                    end = Offset(center.x + maxR, center.y),
                    strokeWidth = 1.dp.toPx()
                )
                drawLine(
                    color = AlephSky.copy(alpha = 0.12f),
                    start = Offset(center.x, center.y - maxR),
                    end = Offset(center.x, center.y + maxR),
                    strokeWidth = 1.dp.toPx()
                )

                // Trailing sweep sector
                drawArc(
                    brush = Brush.radialGradient(
                        colors = listOf(CoGold.copy(alpha = 0.28f), Color.Transparent),
                        center = center,
                        radius = maxR
                    ),
                    startAngle = sweepAngle - 46f,
                    sweepAngle = 46f,
                    useCenter = true,
                    topLeft = Offset(center.x - maxR, center.y - maxR),
                    size = Size(maxR * 2f, maxR * 2f)
                )

                // Primary sweep line
                val sweepRad = sweepAngle * PI / 180.0
                drawLine(
                    color = CoGold.copy(alpha = 0.75f),
                    start = center,
                    end = Offset(
                        (center.x + maxR * cos(sweepRad)).toFloat(),
                        (center.y + maxR * sin(sweepRad)).toFloat()
                    ),
                    strokeWidth = 1.8.dp.toPx()
                )

                // Active Collatz vector dot with halo
                val dotCenter = Offset(
                    center.x + maxR * animRadius * cos(animAngle),
                    center.y + maxR * animRadius * sin(animAngle)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(CoGold.copy(alpha = 0.55f), Color.Transparent),
                        center = dotCenter,
                        radius = 18.dp.toPx()
                    ),
                    radius = 18.dp.toPx(),
                    center = dotCenter
                )
                drawCircle(
                    color = CoGold,
                    radius = 4.5.dp.toPx(),
                    center = dotCenter
                )
            }

            Text(
                text = "SCAN_SQ_SECTOR",
                style = MaterialTheme.typography.labelSmall,
                color = IndustrialAmber.copy(alpha = 0.55f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp)
            )
        }
    }
}

@Composable
private fun GeoMatrixRow(
    label: String,
    value: String,
    valueColor: Color
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$label:",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    letterSpacing = 0.8.sp
                ),
                color = TextMuted
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = valueColor
            )
        }
        HorizontalDivider(color = TextPrimary.copy(alpha = 0.06f))
    }
}

/**
 * Indigo animated equalizer visualization matching the HTML "Resonancia Aleph 8750 Hz" panel.
 */
@Composable
fun AlephResonanceCard(
    entropyNormalized: Double,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "resonance")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    val barCount = 12
    val baseWeights = listOf(0.42f, 0.72f, 0.35f, 0.96f, 0.64f, 0.88f, 0.52f, 1.0f, 0.6f, 0.78f, 0.4f, 0.68f)

    HyperCardinalCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = TransfinitePurple.copy(alpha = 0.35f),
        backgroundColor = Color(0xCC1E1B4B).copy(alpha = 0.42f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Waves,
                    contentDescription = null,
                    tint = TransfinitePurple,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "RESONANCIA ALEPH",
                    style = MaterialTheme.typography.titleSmall,
                    color = TransfinitePurple
                )
            }
            Text(
                text = "8750 Hz · REF",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                color = TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            for (i in 0 until barCount) {
                val osc = 0.55f + 0.45f * sin(phase + i * 0.75f)
                val heightFraction = (baseWeights[i % baseWeights.size] * osc * (0.65f + 0.35f * entropyNormalized.toFloat()))
                    .coerceIn(0.18f, 1.0f)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(heightFraction)
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(AlephSky.copy(alpha = 0.75f), TransfinitePurple.copy(alpha = 0.48f))
                            )
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Indicador visual armónico vinculado al índice de entropía Collatz actual.",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
    }
}
