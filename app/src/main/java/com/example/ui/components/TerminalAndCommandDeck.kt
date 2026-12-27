package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LogCategory
import com.example.data.TelemetryLog
import com.example.ui.theme.AlephSky
import com.example.ui.theme.CoGold
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.IndustrialAmber
import com.example.ui.theme.SlateOutlineSubtle
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TransfinitePurple
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

private data class QuickCommandPreset(
    val label: String,
    val logLabel: String,
    val prompt: String,
    val accent: Color,
    val testTag: String
)

private val QUICK_COMMANDS = listOf(
    QuickCommandPreset(
        label = "Comunicado CO",
        logLabel = "Comunicado CO",
        prompt = "Redacta un comunicado conceptual breve de la Consola de la CO saludando al Nodo Cantoriano Leyva (MX-SQ-3000) y destacando la resiliencia en San Quintín ante la temporada actual, distinguiendo claramente las ideas conceptuales de las métricas verificables (H=0.9998, ε=0.9940).",
        accent = CoGold,
        testTag = "cmd_comunicado_co"
    ),
    QuickCommandPreset(
        label = "Dictamen 5K",
        logLabel = "Dictamen 5K",
        prompt = "Elabora una guía técnica de revisión para soldadura industrial (referencia 5K AV1-L4: porosidad e integridad estructural) junto con criterios conceptuales de verificación de vectores binarios m=5000 (límites de Hamming d≤⌊m/5000⌋ y d≤⌊3m/500⌋).",
        accent = AlephSky,
        testTag = "cmd_dictamen_5k"
    ),
    QuickCommandPreset(
        label = "Resiliencia SQ",
        logLabel = "Resiliencia SQ",
        prompt = "Genera un análisis de adaptación climática y resiliencia operativa para el Nodo San Quintín (SQ, Baja California), considerando factores ambientales (viento, humedad, energía y conectividad) y pruebas controladas con datos sintéticos.",
        accent = SuccessEmerald,
        testTag = "cmd_resiliencia_sq"
    ),
    QuickCommandPreset(
        label = "Auditoría AEA",
        logLabel = "Auditoría AEA",
        prompt = "Realiza una revisión crítica de integridad y modelo de amenazas sobre el protocolo conceptual Aleph-AEA-V25 y la referencia de 8750 Hz del proyecto NeuroBIN, detallando qué controles criptográficos y pruebas independientes faltan antes de un piloto.",
        accent = TransfinitePurple,
        testTag = "cmd_auditoria_aea"
    )
)

@Composable
fun TerminalLogCard(
    logs: List<TelemetryLog>,
    modifier: Modifier = Modifier
) {
    val timeFormatter = remember {
        SimpleDateFormat("HH:mm:ss", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("America/Tijuana")
        }
    }
    val recentLogs = remember(logs) { logs.take(8) }
    val scrollState = rememberScrollState()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("terminal_log_card"),
        shape = RoundedCornerShape(20.dp),
        color = DeepSlate.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, TextPrimary.copy(alpha = 0.12f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header bar with terminal dots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.35f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(IndustrialAmber.copy(alpha = 0.85f))
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(CoGold.copy(alpha = 0.7f))
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(SuccessEmerald.copy(alpha = 0.85f))
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.Terminal,
                        contentDescription = null,
                        tint = AlephSky,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "TERMINAL DE REGISTRO",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                        color = TextSecondary
                    )
                }
                Text(
                    text = "${recentLogs.size} SYNC",
                    style = MaterialTheme.typography.labelSmall,
                    color = SuccessEmerald.copy(alpha = 0.85f)
                )
            }

            HorizontalDivider(color = TextPrimary.copy(alpha = 0.08f))

            // Scrollable monospace console body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 144.dp, max = 216.dp)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "[CO-LAB] Protocolo Consola 26.5 Inicializado.",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = CoGold.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "REF_ORCID_1205",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = TextMuted.copy(alpha = 0.55f)
                    )
                }
                Text(
                    text = "[AUTH] Nodo San Quintín sincronizado en sesión local verificada.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = SuccessEmerald.copy(alpha = 0.82f)
                )
                Text(
                    text = "[AEA] Canal de referencia Aleph-AEA-V25 activo (simulación local).",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = AlephSky.copy(alpha = 0.82f)
                )
                Text(
                    text = "[SYS] SISTEMA KUMI KAN v26.5 EN LÍNEA.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                    color = SuccessEmerald.copy(alpha = 0.90f)
                )
                Text(
                    text = "[REF] Referencia TMPRSS11C registrada · J.F. Cantoriano Leyva.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = TextSecondary
                )
                Text(
                    text = "[INFO] \"La vida es complicada pero Muy hermosa.\"",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = TextMuted
                )

                if (recentLogs.isNotEmpty()) {
                    HorizontalDivider(
                        color = TextPrimary.copy(alpha = 0.08f),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    recentLogs.forEach { entry ->
                        val cat = LogCategory.safeParse(entry.category)
                        val lineColor = when (cat) {
                            LogCategory.CANTOR -> AlephSky
                            LogCategory.AI_AUDIT -> TransfinitePurple
                            LogCategory.PROVISION -> CoGold
                            LogCategory.TELEMETRY -> SuccessEmerald
                        }
                        val timeText = entry.createdAt?.toDate()?.let { timeFormatter.format(it) } ?: "--:--:--"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "[$timeText] [${cat.name}] ${entry.summary}",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = lineColor.copy(alpha = 0.90f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "v26.5",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = TextMuted.copy(alpha = 0.55f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CommandDeckCard(
    onEmitCommand: (prompt: String, logLabel: String) -> Unit,
    isBusy: Boolean = false,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }

    fun submitQuery() {
        val trimmed = query.trim()
        if (trimmed.isEmpty() || isBusy) return
        query = ""
        onEmitCommand(trimmed, "Consola CO: ${trimmed.take(36)}")
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("command_deck_card"),
        shape = RoundedCornerShape(22.dp),
        color = IndustrialAmber.copy(alpha = 0.07f),
        border = BorderStroke(1.dp, IndustrialAmber.copy(alpha = 0.34f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "INTERFAZ DE ENTRADA",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                    color = CoGold
                )
                Text(
                    text = "KUMI-AI · GEMINI",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }

            // Input bar: LAB badge + text field + EMITIR button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = DeepSlate.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, SlateOutlineSubtle),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(52.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "LAB",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = IndustrialAmber
                        )
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = {
                        Text(
                            text = "Instrucción de análisis o revisión Aleph...",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = true,
                    enabled = !isBusy,
                    textStyle = MaterialTheme.typography.bodySmall.copy(color = TextPrimary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { submitQuery() }),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = DeepSlate.copy(alpha = 0.85f),
                        unfocusedContainerColor = DeepSlate.copy(alpha = 0.72f),
                        focusedBorderColor = IndustrialAmber.copy(alpha = 0.75f),
                        unfocusedBorderColor = SlateOutlineSubtle,
                        cursorColor = CoGold
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("command_deck_input")
                )
            }

            Button(
                onClick = { submitQuery() },
                enabled = query.isNotBlank() && !isBusy,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoGold,
                    contentColor = DeepSlate,
                    disabledContainerColor = CoGold.copy(alpha = 0.25f),
                    disabledContentColor = TextMuted
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("emit_command_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        color = DeepSlate,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "PROCESANDO...",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Emitir instrucción al Copiloto IA",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "EMITIR",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    )
                }
            }

            // 4 Quick Command Buttons (2x2 grid)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                QUICK_COMMANDS.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { preset ->
                            OutlinedButton(
                                onClick = {
                                    if (!isBusy) {
                                        onEmitCommand(preset.prompt, preset.logLabel)
                                    }
                                },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, preset.accent.copy(alpha = 0.4f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = DeepSlate.copy(alpha = 0.7f),
                                    contentColor = preset.accent
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag(preset.testTag)
                            ) {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KumiFooter(modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    val orcidUrl = "https://orcid.org/0009-0007-6963-1205"
    val transition = rememberInfiniteTransition(label = "kumi_footer_pulse")
    val pulseAlpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "footer_dot_alpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "\"El mundo no se detiene.\"",
            style = MaterialTheme.typography.bodySmall.copy(
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Medium
            ),
            color = AlephSky.copy(alpha = 0.72f),
            textAlign = TextAlign.Center
        )
        Text(
            text = "SOBERANÍA • RESILIENCIA • PERITAJE",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp
            ),
            color = CoGold.copy(alpha = 0.72f),
            textAlign = TextAlign.Center
        )
        OutlinedButton(
            onClick = { uriHandler.openUri(orcidUrl) },
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, SuccessEmerald.copy(alpha = 0.4f)),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = SuccessEmerald.copy(alpha = 0.08f),
                contentColor = SuccessEmerald
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("orcid_link_button")
        ) {
            Text(
                text = "ORCID 0009-0007-6963-1205",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Filled.OpenInNew,
                contentDescription = "Abrir perfil ORCID",
                modifier = Modifier.size(14.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .alpha(pulseAlpha)
                    .background(IndustrialAmber, CircleShape)
                    .border(1.dp, CoGold.copy(alpha = 0.5f), CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "© 2026 ECOSISTEMA KUMI-AI",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                color = TextMuted
            )
        }
    }
}
