package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AiNote
import com.example.data.LogCategory
import com.example.data.StreamUiState
import com.example.data.TelemetryLog
import com.example.ui.components.CoConceptualStamp
import com.example.ui.components.DataProtectionLegalCard
import com.example.ui.components.GOOGLE_ADS_CUSTOMER_ID
import com.example.ui.components.GemmaAndOpenLicensesCard
import com.example.ui.components.GoogleAdsAccountCard
import com.example.ui.components.HyperCardinalCard
import com.example.ui.theme.AlephSky
import com.example.ui.theme.AlertRose
import com.example.ui.theme.CoGold
import com.example.ui.theme.IndustrialAmber
import com.example.ui.theme.SlateOutlineSubtle
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TransfinitePurple
import com.example.viewmodel.KumiViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun ManifestScreen(
    viewModel: KumiViewModel,
    userEmail: String,
    userName: String,
    onSignOut: () -> Unit,
    onAskAi: (prompt: String, logLabel: String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val logsState by viewModel.logsState.collectAsStateWithLifecycle()
    val aiNotesState by viewModel.aiNotesState.collectAsStateWithLifecycle()
    val dateFormat = rememberDateFormat()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Account Card
        item {
            HyperCardinalCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = AlephSky.copy(alpha = 0.3f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountCircle,
                            contentDescription = null,
                            tint = AlephSky,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = userName.ifBlank { "Operador NeuroBIN" },
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = userEmail.ifBlank { "Sesión Google verificada" },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    CoConceptualStamp(text = "ORCID")
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AlertRose.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertRose),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.action_sign_out), style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // 1b. Google Ads Account Reference (Creator Program Compliant)
        item {
            GoogleAdsAccountCard(
                customerId = GOOGLE_ADS_CUSTOMER_ID,
                statusLabel = "Config. en curso",
                onRecordStatus = {
                    viewModel.recordReferenceCheck(
                        "Google Ads $GOOGLE_ADS_CUSTOMER_ID (Config. en curso)",
                        "ADS-REF"
                    )
                }
            )
        }

        // 1c. Gemma & Open-Source Software Licenses
        item {
            GemmaAndOpenLicensesCard(
                onSaveSelection = { entry ->
                    viewModel.recordReferenceCheck(
                        "Licencia seleccionada: ${entry.name} (${entry.kind.label})",
                        "LIC-${entry.id.uppercase()}"
                    )
                },
                onAskAi = onAskAi
            )
        }

        // 1d. LFPDPPP Data Protection Reference (Mexico, DOF 05-07-2010)
        item {
            DataProtectionLegalCard(
                onAskAiArcoReview = onAskAi
            )
        }

        // 2. Honest Scientific Review Dossier Card
        item {
            HyperCardinalCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = CoGold.copy(alpha = 0.35f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Description, contentDescription = null, tint = CoGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "EXPEDIENTE CONCEPTUAL NEUROBIN",
                        style = MaterialTheme.typography.titleSmall,
                        color = CoGold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Proponente: ${stringResource(R.string.author_name)}\nORCID: https://orcid.org/${stringResource(R.string.author_orcid)}\nNodo de referencia: ${stringResource(R.string.node_reference_id)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = SlateOutlineSubtle)
                Text(
                    text = "Estado científico: borrador para revisión independiente. La expresión conceptual ∞ − n = NeuroBIN { ∞(H=0.9998) − n(ε=0.9940) = NeuroBin(∞) } no se presenta como identidad demostrada.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                VerificationRow("m = 167", "⌊m/5000⌋ = 0 vs ⌊3m/500⌋ = 1", "1ra separación")
                VerificationRow("m = 1000, n = 4", "d ≤ 0 vs d ≤ 6 · 16 interv. (1/81)", "Coherente")
                VerificationRow("m = 5000", "d ≤ 1 vs d ≤ 30", "Núcleo admite 1")
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = IndustrialAmber.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, IndustrialAmber.copy(alpha = 0.38f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Gobernanza operativa: los parámetros de operación, seguridad, privacidad y criterios de aceptación para cualquier integración de infraestructura deben ser establecidos por el órgano regulador competente. Esta aplicación no sustituye evaluación independiente ni otorga autorización regulatoria.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CoGold,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.disclaimer_conceptual),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        // 3. Saved AI Notes
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Bookmark, contentDescription = null, tint = TransfinitePurple, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "NOTAS DE IA GUARDADAS",
                    style = MaterialTheme.typography.titleSmall,
                    color = TransfinitePurple
                )
            }
        }

        when (val state = aiNotesState) {
            is StreamUiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = TransfinitePurple, modifier = Modifier.size(24.dp))
                    }
                }
            }
            is StreamUiState.Error -> {
                item {
                    HyperCardinalCard(borderColor = AlertRose.copy(alpha = 0.4f)) {
                        Text(state.message, color = AlertRose, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            is StreamUiState.Success -> {
                if (state.data.isEmpty()) {
                    item {
                        HyperCardinalCard {
                            Text(
                                text = stringResource(R.string.label_empty_ai_notes),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }
                } else {
                    items(state.data, key = { it.id }) { note ->
                        AiNoteCard(
                            note = note,
                            dateLabel = note.createdAt?.toDate()?.let { dateFormat.format(it) } ?: "Reciente",
                            onDelete = { viewModel.deleteAiNote(note.id) }
                        )
                    }
                }
            }
        }

        // 4. Telemetry Log Stream
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                Icon(Icons.Filled.History, contentDescription = null, tint = SuccessEmerald, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "BITÁCORA DE TELEMETRÍA",
                    style = MaterialTheme.typography.titleSmall,
                    color = SuccessEmerald
                )
            }
        }

        when (val state = logsState) {
            is StreamUiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = SuccessEmerald, modifier = Modifier.size(24.dp))
                    }
                }
            }
            is StreamUiState.Error -> {
                item {
                    HyperCardinalCard(borderColor = AlertRose.copy(alpha = 0.4f)) {
                        Text(state.message, color = AlertRose, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            is StreamUiState.Success -> {
                if (state.data.isEmpty()) {
                    item {
                        HyperCardinalCard {
                            Text(
                                text = stringResource(R.string.label_empty_logs),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }
                } else {
                    items(state.data, key = { it.id }) { log ->
                        TelemetryLogCard(
                            log = log,
                            dateLabel = log.createdAt?.toDate()?.let { dateFormat.format(it) } ?: "Reciente",
                            onDelete = { viewModel.deleteLog(log.id) }
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
    }
}

@Composable
private fun VerificationRow(param: String, rule: String, verdict: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(param, style = MaterialTheme.typography.labelSmall, color = AlephSky)
            Text(rule, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Surface(
            color = SuccessEmerald.copy(alpha = 0.14f),
            shape = RoundedCornerShape(6.dp)
        ) {
            Text(
                text = verdict,
                style = MaterialTheme.typography.labelSmall,
                color = SuccessEmerald,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
            )
        }
    }
}

@Composable
private fun AiNoteCard(note: AiNote, dateLabel: String, onDelete: () -> Unit) {
    HyperCardinalCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = TransfinitePurple.copy(alpha = 0.35f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${note.mode} · $dateLabel",
                style = MaterialTheme.typography.labelSmall,
                color = TransfinitePurple
            )
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.action_delete),
                    tint = AlertRose,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Text(
            text = note.prompt,
            style = MaterialTheme.typography.titleSmall,
            color = CoGold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = note.response,
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary,
            maxLines = 6,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TelemetryLogCard(log: TelemetryLog, dateLabel: String, onDelete: () -> Unit) {
    val category = LogCategory.safeParse(log.category)
    val accent = when (category) {
        LogCategory.CANTOR -> CoGold
        LogCategory.AI_AUDIT -> TransfinitePurple
        LogCategory.PROVISION -> IndustrialAmber
        LogCategory.TELEMETRY -> SuccessEmerald
    }
    HyperCardinalCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = accent.copy(alpha = 0.25f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${category.name} · ${log.nodeId} · $dateLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = log.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.action_delete),
                    tint = TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun rememberDateFormat(): SimpleDateFormat =
    androidx.compose.runtime.remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }
