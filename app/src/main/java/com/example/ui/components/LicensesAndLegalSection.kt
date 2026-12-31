package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.LegalPillar
import com.example.core.LicenseEntry
import com.example.core.LicenseKind
import com.example.core.LicensingAndLegalCatalog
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
fun GemmaAndOpenLicensesCard(
    onSaveSelection: (LicenseEntry) -> Unit,
    onAskAi: (prompt: String, logLabel: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val licenses = remember { LicensingAndLegalCatalog.openLicenses }
    var selectedId by rememberSaveable { mutableStateOf("apache2") }
    val selected = remember(selectedId) {
        licenses.firstOrNull { it.id == selectedId } ?: licenses.first()
    }
    var showStack by rememberSaveable { mutableStateOf(false) }

    val badgeColor = when (selected.kind) {
        LicenseKind.OPEN_WEIGHTS -> TransfinitePurple
        LicenseKind.PERMISSIVE -> SuccessEmerald
        LicenseKind.COPYLEFT -> IndustrialAmber
    }

    HyperCardinalCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("licenses_card"),
        borderColor = AlephSky.copy(alpha = 0.34f)
    ) {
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
                    imageVector = Icons.Filled.Balance,
                    contentDescription = null,
                    tint = AlephSky,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "LICENCIAS Y MODELOS ABIERTOS",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = AlephSky,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            CoConceptualStamp(text = "OSS + GEMMA")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Referencia de licenciamiento para Gemma (pesos abiertos de Google) y las principales licencias de código abierto del ecosistema.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Selectable license chips (48.dp+ interactive height)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            licenses.forEach { entry ->
                val isSelected = entry.id == selected.id
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedId = entry.id },
                    label = {
                        Text(
                            text = entry.name.substringBefore(" ("),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = DeepSlate.copy(alpha = 0.72f),
                        labelColor = TextSecondary,
                        selectedContainerColor = AlephSky.copy(alpha = 0.2f),
                        selectedLabelColor = AlephSky
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = SlateOutlineSubtle,
                        selectedBorderColor = AlephSky.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("license_chip_${entry.id}")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Detail panel for selected license
        Surface(
            color = DeepSlate.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.35f)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selected.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        color = badgeColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = selected.kind.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
                Text(
                    text = selected.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )
                Text(
                    text = "Condiciones clave: ${selected.keyTerms}",
                    style = MaterialTheme.typography.bodySmall,
                    color = badgeColor.copy(alpha = 0.92f)
                )
                Text(
                    text = selected.distributionNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Collapsible list of open-source licenses used by this Android app
        Surface(
            color = DeepSlate.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, SlateOutlineSubtle),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable { showStack = !showStack }
                .testTag("toggle_app_stack_licenses")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Licencias de componentes de esta app (${LicensingAndLegalCatalog.appStackLicenses.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = CoGold,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = if (showStack) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (showStack) "Ocultar licencias" else "Mostrar licencias",
                        tint = CoGold,
                        modifier = Modifier.size(20.dp)
                    )
                }
                AnimatedVisibility(visible = showStack) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        HorizontalDivider(color = SlateOutlineSubtle)
                        Spacer(modifier = Modifier.height(2.dp))
                        LicensingAndLegalCatalog.appStackLicenses.forEach { dep ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = dep.component,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = dep.license,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SuccessEmerald
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { onSaveSelection(selected) },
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
                    .testTag("save_license_selection_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Save,
                    contentDescription = "Guardar licencia seleccionada en Firestore",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Guardar licencia",
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OutlinedButton(
                onClick = {
                    onAskAi(
                        LicensingAndLegalCatalog.buildLicenseAdvicePrompt(selected),
                        "Consulta licencia ${selected.name}"
                    )
                },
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
                    .testTag("ask_ai_license_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = "Evaluar licencia con Copiloto IA",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Evaluar con IA",
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun DataProtectionLegalCard(
    onAskAiArcoReview: (prompt: String, logLabel: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    HyperCardinalCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("lfpdppp_legal_card"),
        borderColor = SuccessEmerald.copy(alpha = 0.34f)
    ) {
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
                    imageVector = Icons.Filled.Policy,
                    contentDescription = null,
                    tint = SuccessEmerald,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "MARCO LFPDPPP (MÉXICO)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = SuccessEmerald,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Protección de datos personales · DOF 05-07-2010",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            CoConceptualStamp(text = "DOC. REF.")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = LicensingAndLegalCatalog.LFPDPPP_SOURCE_NOTE,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Always show first 3 pillars; expand for full 6 pillars
        val visiblePillars = if (expanded) {
            LicensingAndLegalCatalog.lfpdpppPillars
        } else {
            LicensingAndLegalCatalog.lfpdpppPillars.take(3)
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            visiblePillars.forEach { pillar ->
                LegalPillarRow(pillar = pillar)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { expanded = !expanded },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, SuccessEmerald.copy(alpha = 0.45f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SuccessEmerald.copy(alpha = 0.08f),
                    contentColor = SuccessEmerald
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("toggle_lfpdppp_pillars_button")
            ) {
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Mostrar menos artículos" else "Ver los 6 pilares LFPDPPP",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (expanded) "Ver menos" else "Ver 6 pilares",
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OutlinedButton(
                onClick = {
                    onAskAiArcoReview(
                        LicensingAndLegalCatalog.buildArcoReviewPrompt(),
                        "Revisión ARCO / LFPDPPP"
                    )
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AlephSky.copy(alpha = 0.45f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = AlephSky.copy(alpha = 0.08f),
                    contentColor = AlephSky
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("ask_ai_arco_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Gavel,
                    contentDescription = "Generar lista técnica de derechos ARCO con IA",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Revisar ARCO",
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun LegalPillarRow(pillar: LegalPillar) {
    Surface(
        color = DeepSlate.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, SuccessEmerald.copy(alpha = 0.2f)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = pillar.title,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = pillar.articles,
                    style = MaterialTheme.typography.labelSmall,
                    color = SuccessEmerald
                )
            }
            Text(
                text = pillar.summary,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = TextSecondary
            )
        }
    }
}
