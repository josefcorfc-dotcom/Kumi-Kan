package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.NeuroBinMath
import com.example.data.CantorExperiment
import com.example.data.StreamUiState
import com.example.ui.components.HyperCardinalCard
import com.example.ui.theme.AlephSky
import com.example.ui.theme.AlertRose
import com.example.ui.theme.CoGold
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.IndustrialAmber
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateOutlineSubtle
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TransfinitePurple
import com.example.viewmodel.KumiViewModel
import kotlin.math.roundToInt

private data class LabPreset(val label: String, val m: Int, val n: Int, val d: Int, val seed: Int)

private val LAB_PRESETS = listOf(
    LabPreset("m=167 (1ra sep.)", 167, 3, 1, 19),
    LabPreset("m=1000, n=4", 1000, 4, 3, 27),
    LabPreset("m=5000 (núcleo H)", 5000, 5, 1, 97),
    LabPreset("m=10000", 10000, 6, 42, 127)
)

@Composable
fun CantorLabScreen(
    viewModel: KumiViewModel,
    modifier: Modifier = Modifier
) {
    val params by viewModel.labParams.collectAsStateWithLifecycle()
    val experimentsState by viewModel.experimentsState.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()

    val hamming = remember(params) {
        NeuroBinMath.analyzeHamming(
            m = params.vectorLengthM,
            d = params.hammingDistanceD,
            thresholdH = params.thresholdH,
            thresholdEps = params.thresholdEps
        )
    }
    val cantorCount = remember(params.cantorDepthN) { NeuroBinMath.cantorIntervalCount(params.cantorDepthN) }
    val cantorDenom = remember(params.cantorDepthN) { NeuroBinMath.cantorIntervalDenominator(params.cantorDepthN) }
    val maxSliderD = remember(params.vectorLengthM) { minOf(params.vectorLengthM, 100).coerceAtLeast(1) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Simulador Hamming & Cantor",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "β = 1 − d/m · Intervalos clásicos 2ⁿ de longitud 1/3ⁿ",
                    style = MaterialTheme.typography.bodySmall,
                    color = AlephSky
                )
            }
        }

        // Quick preset chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LAB_PRESETS) { preset ->
                    FilterChip(
                        selected = params.vectorLengthM == preset.m && params.cantorDepthN == preset.n,
                        onClick = { viewModel.applyPreset(preset.label, preset.m, preset.n, preset.d, preset.seed) },
                        label = { Text(preset.label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AlephSky.copy(alpha = 0.2f),
                            selectedLabelColor = AlephSky,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = params.vectorLengthM == preset.m && params.cantorDepthN == preset.n,
                            borderColor = SlateOutlineSubtle,
                            selectedBorderColor = AlephSky.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier.testTag("preset_chip_${preset.m}")
                    )
                }
            }
        }

        // Finite Cantor Fractal Visualizer
        item {
            HyperCardinalCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = CoGold.copy(alpha = 0.35f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CONSTRUCCIÓN DE CANTOR (n = ${params.cantorDepthN})",
                        style = MaterialTheme.typography.titleSmall,
                        color = CoGold
                    )
                    Text(
                        text = "$cantorCount × (1/$cantorDenom)",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                CantorVisualizerCanvas(
                    depthN = params.cantorDepthN,
                    activeRatio = hamming.similarityBeta.toFloat(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Nota: la construcción se dibuja hasta nivel 6 para legibilidad visual; el cálculo exacto refleja n = ${params.cantorDepthN}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        // Live Hamming Verdict Card
        item {
            HyperCardinalCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (hamming.passesCoreH) SuccessEmerald.copy(alpha = 0.45f)
                else if (hamming.passesEnvelopeEps) AlephSky.copy(alpha = 0.45f)
                else IndustrialAmber.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("SEMEJANZA β", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(
                            text = "%.6f".format(hamming.similarityBeta),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                    Surface(
                        color = when {
                            hamming.passesCoreH -> SuccessEmerald.copy(alpha = 0.16f)
                            hamming.passesEnvelopeEps -> AlephSky.copy(alpha = 0.16f)
                            else -> IndustrialAmber.copy(alpha = 0.16f)
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = when {
                                hamming.passesCoreH -> "NÚCLEO H"
                                hamming.passesEnvelopeEps -> "ENVOLVENTE ε"
                                else -> "FUERA DE UMBRAL"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = when {
                                hamming.passesCoreH -> SuccessEmerald
                                hamming.passesEnvelopeEps -> AlephSky
                                else -> IndustrialAmber
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Núcleo H (0.9998): d ≤ ${hamming.maxDiscH}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SuccessEmerald
                    )
                    Text(
                        text = "Envolvente ε (0.9940): d ≤ ${hamming.maxDiscEps}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AlephSky
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (hamming.thresholdsDiverge)
                        "Los límites se diferencian en esta longitud (m = ${params.vectorLengthM})."
                    else
                        "Ambos límites coinciden en d ≤ ${hamming.maxDiscH} para m = ${params.vectorLengthM}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Interactive Parameter Sliders & Save Form
        item {
            HyperCardinalCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "PARÁMETROS DE SIMULACIÓN",
                    style = MaterialTheme.typography.titleSmall,
                    color = TransfinitePurple
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = params.title,
                    onValueChange = viewModel::updateLabTitle,
                    label = { Text("Título del experimento") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AlephSky,
                        unfocusedBorderColor = SlateOutline,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("experiment_title_input")
                )

                Spacer(modifier = Modifier.height(12.dp))
                SliderLabelRow("Longitud vector m", "${params.vectorLengthM}", AlephSky)
                Slider(
                    value = params.vectorLengthM.toFloat().coerceIn(50f, 10000f),
                    onValueChange = { viewModel.updateVectorLength(it.roundToInt()) },
                    valueRange = 50f..10000f,
                    colors = SliderDefaults.colors(thumbColor = AlephSky, activeTrackColor = AlephSky)
                )

                SliderLabelRow("Nivel Cantor n", "${params.cantorDepthN}", CoGold)
                Slider(
                    value = params.cantorDepthN.toFloat(),
                    onValueChange = { viewModel.updateCantorDepth(it.roundToInt()) },
                    valueRange = 1f..8f,
                    steps = 6,
                    colors = SliderDefaults.colors(thumbColor = CoGold, activeTrackColor = CoGold)
                )

                SliderLabelRow("Discrepancias Hamming d", "${params.hammingDistanceD}", IndustrialAmber)
                Slider(
                    value = params.hammingDistanceD.toFloat().coerceIn(0f, maxSliderD.toFloat()),
                    onValueChange = { viewModel.updateHammingDistance(it.roundToInt()) },
                    valueRange = 0f..maxSliderD.toFloat(),
                    colors = SliderDefaults.colors(thumbColor = IndustrialAmber, activeTrackColor = IndustrialAmber)
                )

                SliderLabelRow("Semilla Collatz (3x+1)", "${params.collatzSeed}", TransfinitePurple)
                Slider(
                    value = params.collatzSeed.toFloat().coerceIn(3f, 250f),
                    onValueChange = { viewModel.updateCollatzSeed(it.roundToInt()) },
                    valueRange = 3f..250f,
                    colors = SliderDefaults.colors(thumbColor = TransfinitePurple, activeTrackColor = TransfinitePurple)
                )

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = params.notes,
                    onValueChange = viewModel::updateNotes,
                    label = { Text("Notas u observaciones (opcional)") },
                    maxLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AlephSky,
                        unfocusedBorderColor = SlateOutline,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { viewModel.saveCurrentExperiment() },
                    enabled = !isSaving,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AlephSky,
                        contentColor = DeepSlate
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_experiment_button")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = DeepSlate, strokeWidth = 2.dp)
                    } else {
                        Icon(imageVector = Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.action_save_experiment), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Saved Experiments Header
        item {
            Text(
                text = "EXPERIMENTOS SINCRONIZADOS",
                style = MaterialTheme.typography.titleSmall,
                color = AlephSky,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        when (val state = experimentsState) {
            is StreamUiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AlephSky)
                    }
                }
            }
            is StreamUiState.Error -> {
                item {
                    HyperCardinalCard(borderColor = AlertRose.copy(alpha = 0.45f)) {
                        Text(state.message, color = AlertRose, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            is StreamUiState.Success -> {
                if (state.data.isEmpty()) {
                    item {
                        HyperCardinalCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Science, contentDescription = null, tint = TextMuted)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = stringResource(R.string.label_empty_experiments),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                } else {
                    items(state.data, key = { it.id }) { exp ->
                        SavedExperimentRow(
                            experiment = exp,
                            onLoad = { viewModel.loadExperiment(exp) },
                            onDelete = { viewModel.deleteExperiment(exp.id) }
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
    }
}

@Composable
private fun SliderLabelRow(label: String, value: String, accent: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(text = value, style = MaterialTheme.typography.titleSmall, color = accent)
    }
}

@Composable
private fun CantorVisualizerCanvas(
    depthN: Int,
    activeRatio: Float,
    modifier: Modifier = Modifier
) {
    val drawLevels = depthN.coerceIn(1, 6)
    Canvas(
        modifier = modifier
            .background(DeepSlate.copy(alpha = 0.8f), RoundedCornerShape(10.dp))
            .padding(8.dp)
    ) {
        val rowGap = size.height / (drawLevels + 1).toFloat()
        val barHeight = (rowGap * 0.48f).coerceAtLeast(6.dp.toPx())

        for (level in 0..drawLevels) {
            val intervals = NeuroBinMath.buildCantorIntervals(level)
            val y = level * rowGap + (rowGap - barHeight) / 2f
            val color = when {
                level == drawLevels -> CoGold
                level % 2 == 0 -> AlephSky.copy(alpha = 0.45f + 0.08f * level)
                else -> TransfinitePurple.copy(alpha = 0.45f + 0.08f * level)
            }
            for (interval in intervals) {
                val x = (interval.start * size.width).toFloat()
                val w = ((interval.end - interval.start) * size.width).toFloat().coerceAtLeast(1.2f)
                drawRect(
                    color = color,
                    topLeft = Offset(x, y),
                    size = Size(w, barHeight)
                )
            }
        }

        // Highlight current beta similarity marker line
        val markerX = (activeRatio.coerceIn(0f, 1f) * size.width)
        drawLine(
            color = SuccessEmerald.copy(alpha = 0.9f),
            start = Offset(markerX, 0f),
            end = Offset(markerX, size.height),
            strokeWidth = 2.dp.toPx()
        )
    }
}

@Composable
private fun SavedExperimentRow(
    experiment: CantorExperiment,
    onLoad: () -> Unit,
    onDelete: () -> Unit
) {
    val analysis = remember(experiment) {
        NeuroBinMath.analyzeHamming(
            m = experiment.vectorLengthM.toInt(),
            d = experiment.hammingDistanceD.toInt(),
            thresholdH = experiment.thresholdH,
            thresholdEps = experiment.thresholdEps
        )
    }

    HyperCardinalCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onLoad)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = experiment.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "m=${experiment.vectorLengthM} · n=${experiment.cantorDepthN} · d=${experiment.hammingDistanceD} · β=${"%.5f".format(analysis.similarityBeta)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = AlephSky
                )
                if (!experiment.notes.isNullOrBlank()) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 6.dp),
                        color = SlateOutlineSubtle
                    )
                    Text(
                        text = experiment.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row {
                IconButton(onClick = onLoad) {
                    Icon(
                        imageVector = Icons.Filled.Restore,
                        contentDescription = "Cargar experimento",
                        tint = CoGold
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.action_delete),
                        tint = AlertRose
                    )
                }
            }
        }
    }
}
