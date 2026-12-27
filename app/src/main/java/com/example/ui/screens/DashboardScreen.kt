package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.core.NeuroBINGenerativeEngine
import com.example.core.NeuroBinMath
import com.example.data.StreamUiState
import com.example.ui.components.AlephResonanceCard
import com.example.ui.components.CoConceptualStamp
import com.example.ui.components.CollatzEntropyGauge
import com.example.ui.components.CommandDeckCard
import com.example.ui.components.HyperCardinalCard
import com.example.ui.components.KumiFooter
import com.example.ui.components.OmegaEngineCard
import com.example.ui.components.SanQuintinRadarCard
import com.example.ui.components.StatusPulseBadge
import com.example.ui.components.TerminalLogCard
import com.example.ui.theme.AlephSky
import com.example.ui.theme.CoGold
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.IndustrialAmber
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TransfinitePurple
import com.example.viewmodel.KumiViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun DashboardScreen(
    viewModel: KumiViewModel,
    userName: String,
    onNavigateToLab: () -> Unit,
    onNavigateToAi: () -> Unit,
    onEmitCommand: (prompt: String, logLabel: String) -> Unit = { _, _ -> onNavigateToAi() },
    isAiBusy: Boolean = false,
    modifier: Modifier = Modifier
) {
    val labParams by viewModel.labParams.collectAsStateWithLifecycle()
    val collatz by viewModel.collatzMetrics.collectAsStateWithLifecycle()
    val device by viewModel.deviceTelemetry.collectAsStateWithLifecycle()
    val experimentsState by viewModel.experimentsState.collectAsStateWithLifecycle()
    val logsState by viewModel.logsState.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()

    val binaryPulse = remember(collatz.seed, collatz.currentValue) {
        NeuroBinMath.toBinaryPulseLine(collatz.seed + (collatz.currentValue % 17L).toInt(), 52)
    }
    val hamming = remember(labParams) {
        NeuroBinMath.analyzeHamming(
            m = labParams.vectorLengthM,
            d = labParams.hammingDistanceD,
            thresholdH = labParams.thresholdH,
            thresholdEps = labParams.thresholdEps
        )
    }

    val expCount = (experimentsState as? StreamUiState.Success)?.data?.size ?: 0
    val recentLogs = (logsState as? StreamUiState.Success)?.data.orEmpty()
    val logCount = recentLogs.size

    // Live Mexico (San Quintín / Baja California) clock
    val mxFormatter = remember {
        SimpleDateFormat("HH:mm:ss", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("America/Tijuana")
        }
    }
    var mxClock by remember { mutableStateOf(mxFormatter.format(Date())) }
    LaunchedEffect(Unit) {
        while (true) {
            mxClock = mxFormatter.format(Date())
            delay(1000L)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Hyper-Cardinal CO Header Card (adapted from HTML header)
        item {
            HyperCardinalCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = CoGold.copy(alpha = 0.35f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(CoGold.copy(alpha = 0.12f), CircleShape)
                            .border(2.dp, CoGold.copy(alpha = 0.55f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "CO",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = CoGold
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "CONSOLA DE LA CO",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = CoGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Surface(
                                color = AlephSky.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, AlephSky.copy(alpha = 0.38f)),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "v26.5",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AlephSky,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Sincronización Transfinita · Nodo Cantoriano Leyva · San Quintín",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPulseBadge(label = "ALEPH-AEA-V25 · OPERATIVO_LOCAL", color = SuccessEmerald)
                    Text(
                        text = "MX: $mxClock",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CoGold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Operador: ${userName.ifBlank { stringResource(R.string.author_name) }} · ORCID ${stringResource(R.string.author_orcid)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = DeepSlate.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, SlateOutline)
                ) {
                    Text(
                        text = binaryPulse,
                        style = MaterialTheme.typography.labelSmall,
                        color = AlephSky.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // 1b. Centerpiece ℵ₀ | NEUROBIN Console Banner (from HTML terminal panel)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = DeepSlate.copy(alpha = 0.82f),
                border = BorderStroke(1.dp, SlateOutline)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Giant translucent Aleph watermark in top-right
                    Text(
                        text = "ℵ",
                        fontSize = 156.sp,
                        fontWeight = FontWeight.Bold,
                        color = AlephSky.copy(alpha = 0.05f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 10.dp)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "ℵ₀",
                                style = MaterialTheme.typography.displayLarge,
                                color = CoGold
                            )
                            Text(
                                text = "|",
                                style = MaterialTheme.typography.headlineLarge,
                                color = TextMuted.copy(alpha = 0.5f)
                            )
                            Text(
                                text = "NEUROBIN",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp
                                ),
                                color = AlephSky
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "# Bienvenido, Perito Cantoriano Leyva. El entorno KUMI KAN v26.5 mantiene sincronizadas las referencias conceptuales TMPRSS11C, AV1-L4 y ALEPH-AEA-V25 para exploración técnica y revisión documental.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // 2. Hero visual banner
        item {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.neurobin_hero_banner_1798364018280)
            } else {
                null
            }
            AsyncImage(
                model = R.drawable.neurobin_hero_banner_1798364018280,
                contentDescription = "Representación de pulsos binarios sobre intervalos fractales de Cantor",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(21f / 9f)
                    .clip(RoundedCornerShape(16.dp))
            )
        }

        // 3. Real-time Collatz (3x+1) Analog Entropy Gauge
        item {
            HyperCardinalCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = CoGold.copy(alpha = 0.3f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ShowChart,
                            contentDescription = null,
                            tint = CoGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.label_entropy_gauge),
                            style = MaterialTheme.typography.titleSmall,
                            color = CoGold
                        )
                    }
                    Text(
                        text = "kumi-aleph-engine",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                CollatzEntropyGauge(metrics = collatz)
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.recordTelemetrySnapshot() },
                    enabled = !isSaving,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoGold,
                        contentColor = DeepSlate
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("record_telemetry_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Save,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_log_telemetry),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // 4. Key Metrics Row (Hamming H vs Epsilon)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    title = "Límite H (${"%.4f".format(labParams.thresholdH)})",
                    value = "d ≤ ${hamming.maxDiscH}",
                    subtitle = "m=${labParams.vectorLengthM} · ${if (hamming.passesCoreH) "CUMPLE" else "EXCEDE"}",
                    accent = if (hamming.passesCoreH) SuccessEmerald else IndustrialAmber
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    title = "Límite ε (${"%.4f".format(labParams.thresholdEps)})",
                    value = "d ≤ ${hamming.maxDiscEps}",
                    subtitle = "β=${"%.5f".format(hamming.similarityBeta)}",
                    accent = if (hamming.passesEnvelopeEps) AlephSky else IndustrialAmber
                )
            }
        }

        // 5. Real Device Telemetry Card
        item {
            HyperCardinalCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Memory,
                            contentDescription = null,
                            tint = TransfinitePurple,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "TELEMETRÍA REAL DEL DISPOSITIVO",
                            style = MaterialTheme.typography.titleSmall,
                            color = TransfinitePurple
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.NetworkCheck,
                            contentDescription = null,
                            tint = SuccessEmerald,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = device.networkTransport,
                            style = MaterialTheme.typography.labelSmall,
                            color = SuccessEmerald
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "${device.deviceLabel} · Android ${device.androidVersion} (API ${device.apiLevel}) · ${device.primaryAbi}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { device.memoryRatio },
                    color = AlephSky,
                    trackColor = Color(0xFF1E293B),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Heap JVM: ${device.heapUsedMb} / ${device.heapMaxMb} MB",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Text(
                        text = "Uptime: ${device.uptimeMinutes} min",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // 5a. NEUROBIN ALEPH-Σ v28.3.1-OMEGA Reference Parameter Block
        item {
            val omegaConfig = remember { NeuroBINGenerativeEngine.defaultConfig }
            OmegaEngineCard(
                config = omegaConfig,
                isBusy = isAiBusy,
                onSaveSnapshot = {
                    viewModel.recordReferenceCheck(
                        "Bloque ${omegaConfig.engineVersion} (${omegaConfig.nodeId})",
                        "OMEGA-28.3.1"
                    )
                },
                onReviewWithAi = {
                    onEmitCommand(
                        NeuroBINGenerativeEngine.buildTechnicalReviewPrompt(omegaConfig),
                        "Revisión ${omegaConfig.engineVersion}"
                    )
                }
            )
        }

        // 5b. Geo-Resilient Radar (San Quintín) & Aleph Resonance 8750 Hz
        item {
            SanQuintinRadarCard(
                collatz = collatz,
                networkTransport = device.networkTransport
            )
        }
        item {
            AlephResonanceCard(entropyNormalized = collatz.entropyNormalized)
        }

        // 6. Conceptual Node & Technical Reference Panel (adapted from HTML lateral panel)
        item {
            HyperCardinalCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = CoGold.copy(alpha = 0.25f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.VerifiedUser,
                            contentDescription = null,
                            tint = CoGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ESTATUS DE REFERENCIA DEL NODO",
                            style = MaterialTheme.typography.titleSmall,
                            color = CoGold
                        )
                    }
                    CoConceptualStamp(text = "LOCAL")
                }
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReferenceStatusTile(
                        category = "Peritaje Industrial / Referencia 5K",
                        value = "REGISTRO LOCAL · AV1-L4",
                        code = "AV1-L4",
                        accent = AlephSky,
                        onClick = { viewModel.recordReferenceCheck("Peritaje Industrial 5K", "AV1-L4") }
                    )
                    ReferenceStatusTile(
                        category = "Resonancia Acústica Conceptual",
                        value = "8750 Hz (REF.)",
                        code = "GEO-26.5",
                        accent = TransfinitePurple,
                        onClick = { viewModel.recordReferenceCheck("Resonancia 8750 Hz", "GEO-26.5") }
                    )
                    ReferenceStatusTile(
                        category = "Referencia Bio-Secuencia TMPRSS11C",
                        value = "ENLACE CONCEPTUAL",
                        code = "ORCID-1205",
                        accent = SuccessEmerald,
                        onClick = { viewModel.recordReferenceCheck("Referencia TMPRSS11C", "ORCID-1205") }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Toca cualquier módulo para registrar una verificación en Cloud Firestore. Estos estados son notas internas del laboratorio, no certificaciones oficiales ni fiscales.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        // 7. Quick Actions & Synced Counters
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickNavButton(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_nav_lab"),
                    icon = Icons.Filled.Science,
                    label = "Laboratorio Cantor",
                    detail = "$expCount guardados",
                    accent = AlephSky,
                    onClick = onNavigateToLab
                )
                QuickNavButton(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_nav_ai"),
                    icon = Icons.Filled.AutoAwesome,
                    label = "Copiloto IA",
                    detail = "$logCount eventos",
                    accent = TransfinitePurple,
                    onClick = onNavigateToAi
                )
            }
        }

        // 7b. Terminal de Registro & Interfaz de Entrada (Command Deck)
        item {
            TerminalLogCard(logs = recentLogs)
        }
        item {
            CommandDeckCard(
                onEmitCommand = onEmitCommand,
                isBusy = isAiBusy
            )
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.disclaimer_conceptual),
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            KumiFooter()
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtitle: String,
    accent: Color
) {
    HyperCardinalCard(
        modifier = modifier,
        borderColor = accent.copy(alpha = 0.28f)
    ) {
        Text(text = title, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = accent
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
    }
}

@Composable
private fun QuickNavButton(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    detail: String,
    accent: Color,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = accent.copy(alpha = 0.08f),
            contentColor = accent
        ),
        contentPadding = PaddingValues(14.dp),
        modifier = modifier.height(78.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = detail,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun ReferenceStatusTile(
    category: String,
    value: String,
    code: String,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        color = DeepSlate.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = value,
                        style = MaterialTheme.typography.labelMedium,
                        color = accent
                    )
                }
            }
            Text(
                text = code,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}
