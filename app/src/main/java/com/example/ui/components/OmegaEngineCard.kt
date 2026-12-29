package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.NeuroBINEngineConfig
import com.example.core.NeuroBINGenerativeEngine
import com.example.core.RegulatoryParameterRequirement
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

@Composable
fun OmegaEngineCard(
    config: NeuroBINEngineConfig = NeuroBINGenerativeEngine.defaultConfig,
    isBusy: Boolean = false,
    onSaveSnapshot: () -> Unit,
    onReviewWithAi: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snap = config.referenceSnapshot

    HyperCardinalCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("omega_engine_card"),
        borderColor = TransfinitePurple.copy(alpha = 0.38f)
    ) {
        // Header row: Engine name + namespace + REFERENCIA stamp
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Filled.Hub,
                    contentDescription = null,
                    tint = TransfinitePurple,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "${config.engineName} ${config.engineVersion}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = AlephSky,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Nodo ${config.nodeId} (${config.nodeAlias}) · Namespace ${config.namespace}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            CoConceptualStamp(text = "PROPUESTA")
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Regulatory Governance Banner (explicit requirement from user)
        Surface(
            color = IndustrialAmber.copy(alpha = 0.10f),
            border = BorderStroke(1.dp, IndustrialAmber.copy(alpha = 0.45f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("regulatory_governance_banner")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Gavel,
                        contentDescription = null,
                        tint = IndustrialAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "GOBERNANZA REGULATORIA REQUERIDA",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        ),
                        color = CoGold
                    )
                }
                Text(
                    text = "Los parámetros operativos definitivos deben ser establecidos por el órgano regulador competente antes de cualquier integración en infraestructura.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )
                OmegaMetaRow(label = "ESTADO", value = config.governanceStatus.label, valueColor = IndustrialAmber)
                OmegaMetaRow(label = "AUTORIDAD", value = config.regulatoryAuthority, valueColor = TextSecondary)
                OmegaMetaRow(label = "ALCANCE", value = config.integrationScope, valueColor = SuccessEmerald)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Identity / Seal / Pulse metadata
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            OmegaMetaRow(label = "CUSTODIA", value = config.operatorCode, valueColor = CoGold)
            OmegaMetaRow(label = "SELLO_REF", value = config.sealLabel, valueColor = TransfinitePurple)
            OmegaMetaRow(label = "PULSO_REF", value = "${config.frequencyGHz} · ${config.pulseTag}", valueColor = AlephSky)
            OmegaMetaRow(label = "CIFRADO", value = snap.cipherTag, valueColor = TextPrimary)
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = TextPrimary.copy(alpha = 0.08f))
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "VALORES PROPUESTOS (NO APROBADOS POR REGULADOR)",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
            color = TextMuted
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 2x2 Grid of Reference Telemetry Blocks
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OmegaMetricTile(
                    title = "SRT / Pérdida",
                    value = snap.srtLossLabel,
                    detail = snap.srtIntegrityNote,
                    accent = SuccessEmerald,
                    modifier = Modifier.weight(1f)
                )
                OmegaMetricTile(
                    title = "Latencia RTM / E2E",
                    value = "${snap.rtmLatencyLabel} / ${snap.e2eLatencyLabel}",
                    detail = "Valor propuesto (no aprobado)",
                    accent = AlephSky,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OmegaMetricTile(
                    title = "Búfer L2",
                    value = snap.l2BufferPercentLabel,
                    detail = snap.overflowRiskLabel,
                    accent = CoGold,
                    modifier = Modifier.weight(1f)
                )
                OmegaMetricTile(
                    title = "PCM Jitter / Fase",
                    value = "${snap.pcmJitterLabel} · ${snap.pcmPhaseLabel}",
                    detail = snap.coherenceNote,
                    accent = TransfinitePurple,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // L2 Ring Buffer visual indicator
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = snap.l2BufferDetail,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = snap.l2BufferPercentLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CoGold
                )
            }
            LinearProgressIndicator(
                progress = { snap.l2BufferPercent },
                color = CoGold,
                trackColor = SlateOutlineSubtle,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = TextPrimary.copy(alpha = 0.08f))
        Spacer(modifier = Modifier.height(10.dp))

        // Parameters pending regulatory establishment
        Text(
            text = "PARÁMETROS SUJETOS AL ÓRGANO REGULADOR",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
            color = IndustrialAmber
        )
        Spacer(modifier = Modifier.height(6.dp))
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            config.regulatoryRequirements.forEach { item ->
                RegulatoryRequirementRow(item = item)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "${config.approvalStatus}. Esta tarjeta documenta valores de referencia en entorno aislado; no representa telemetría en vivo ni integración productiva.",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Action Buttons (min 48.dp touch target)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onSaveSnapshot,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CoGold.copy(alpha = 0.45f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = CoGold.copy(alpha = 0.08f),
                    contentColor = CoGold
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("save_omega_snapshot_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Save,
                    contentDescription = "Guardar estado y propuesta OMEGA en Firestore",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Guardar bloque",
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OutlinedButton(
                onClick = onReviewWithAi,
                enabled = !isBusy,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, TransfinitePurple.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = TransfinitePurple.copy(alpha = 0.1f),
                    contentColor = TransfinitePurple
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("review_omega_ai_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = "Evaluar requisitos regulatorios con Copiloto IA",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Revisar con IA",
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun RegulatoryRequirementRow(item: RegulatoryParameterRequirement) {
    Surface(
        color = DeepSlate.copy(alpha = 0.62f),
        border = BorderStroke(1.dp, IndustrialAmber.copy(alpha = 0.22f)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.domain,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
                Text(
                    text = item.requirement,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                color = IndustrialAmber.copy(alpha = 0.14f),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = item.statusLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = IndustrialAmber,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun OmegaMetaRow(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                letterSpacing = 0.7.sp
            ),
            color = TextMuted
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun OmegaMetricTile(
    title: String,
    value: String,
    detail: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = DeepSlate.copy(alpha = 0.68f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
