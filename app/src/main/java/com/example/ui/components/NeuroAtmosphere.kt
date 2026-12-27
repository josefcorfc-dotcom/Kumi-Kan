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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AlephSky
import com.example.ui.theme.CoGold
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.IndustrialAmber
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TransfinitePurple

private val TRANSFINITE_LEFT_LINES = listOf(
    "ALEPH_AEA_V25_STABLE",
    "ℵ₀_CARDINAL_SYNC",
    "NODE_SAN_QUINTIN_ACTIVE",
    "LA VIDA ES COMPLICADA PERO MUY HERMOSA",
    "WELDING_PRECISION_AV1_5K",
    "EL MUNDO NO SE DETIENE",
    "TMPRSS11C_PROTEIN_LINK"
)

private val TRANSFINITE_RIGHT_LINES = listOf(
    "POST_QUANTUM_RESILIENCE",
    "GEO_ESTACIONAL_V26.5",
    "CANTORIANO_LEYVA_LAB",
    "NEUROBIN_HAMMING_ENGINE",
    "SOBERANIA_TECNOLOGICA_MX",
    "RESONANCIA_8750HZ_REF",
    "CANTOR_TERNA_3^-N"
)

/**
 * Full-bleed atmospheric backdrop recreating the HTML neuro-grid, dual binary-scroll stream,
 * and slow scanline sweep.
 */
@Composable
fun NeuroAtmosphereBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "atmosphere")
    val scanProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scan_y"
    )
    val scrollProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 38000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "binary_scroll"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        DeepSlate,
                        Color(0xFF040B1D),
                        DeepSlate
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val spacing = 36.dp.toPx()
            val dotRadius = 1.3.dp.toPx()
            val dotColor = AlephSky.copy(alpha = 0.08f)

            var x = spacing / 2f
            while (x < size.width) {
                var y = spacing / 2f
                while (y < size.height) {
                    drawCircle(color = dotColor, radius = dotRadius, center = Offset(x, y))
                    y += spacing
                }
                x += spacing
            }

            // Ambient radial glow at top-right inspired by kan-vector-display
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(TransfinitePurple.copy(alpha = 0.09f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.12f),
                    radius = size.width * 0.65f
                ),
                center = Offset(size.width * 0.85f, size.height * 0.12f),
                radius = size.width * 0.65f
            )

            // Subtle horizontal scanline sweep
            val scanY = size.height * scanProgress
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        AlephSky.copy(alpha = 0.14f),
                        Color.Transparent
                    )
                ),
                start = Offset(0f, scanY),
                end = Offset(size.width, scanY),
                strokeWidth = 2.dp.toPx()
            )
        }

        // Dual vertical scrolling transfinite data stream layer
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp)
                .graphicsLayer {
                    compositingStrategy = CompositingStrategy.Offscreen
                    alpha = 0.13f
                }
        ) {
            TransfiniteStreamColumn(
                lines = TRANSFINITE_LEFT_LINES,
                color = AlephSky,
                progress = scrollProgress,
                alignEnd = false,
                modifier = Modifier.weight(1f)
            )
            TransfiniteStreamColumn(
                lines = TRANSFINITE_RIGHT_LINES,
                color = IndustrialAmber,
                progress = (scrollProgress + 0.5f) % 1f,
                alignEnd = true,
                modifier = Modifier.weight(1f)
            )
        }

        content()
    }
}

@Composable
private fun TransfiniteStreamColumn(
    lines: List<String>,
    color: Color,
    progress: Float,
    alignEnd: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .graphicsLayer {
                translationY = (0.5f - progress) * 420f
            }
            .padding(vertical = 24.dp),
        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start
    ) {
        (lines + lines).forEach { line ->
            Text(
                text = line,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                textAlign = if (alignEnd) TextAlign.End else TextAlign.Start,
                maxLines = 1,
                modifier = Modifier.padding(vertical = 10.dp)
            )
        }
    }
}

/**
 * Translucent dark glass container with hyper-cardinal cyan border.
 */
@Composable
fun HyperCardinalCard(
    modifier: Modifier = Modifier,
    borderColor: Color = SlateOutline,
    backgroundColor: Color = SlateCard,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

/**
 * Pulsing live indicator matching the HTML status-pulse animation.
 */
@Composable
fun StatusPulseBadge(
    label: String,
    color: Color = SuccessEmerald,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Row(
        modifier = modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(999.dp))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .scale(pulseScale)
                .alpha(pulseAlpha)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}

/**
 * Conceptual CO double-bordered stamp rotated slightly as in the HTML stylesheet.
 */
@Composable
fun CoConceptualStamp(
    text: String = "CO · LAB",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .rotate(-6f)
            .border(2.dp, CoGold.copy(alpha = 0.75f), RoundedCornerShape(6.dp))
            .padding(3.dp)
            .border(1.dp, CoGold.copy(alpha = 0.55f), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = CoGold
        )
    }
}
