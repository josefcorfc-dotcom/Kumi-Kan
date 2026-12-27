package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.CollatzMetrics
import com.example.core.DeviceTelemetry
import com.example.core.DeviceTelemetrySnapshot
import com.example.core.HammingAnalysis
import com.example.core.NeuroBinMath
import com.example.data.AiNote
import com.example.data.CantorExperiment
import com.example.data.KumiRepository
import com.example.data.LogCategory
import com.example.data.StreamUiState
import com.example.data.TelemetryLog
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LabParameters(
    val title: String = "Cantor m=1000 n=4",
    val vectorLengthM: Int = 1000,
    val cantorDepthN: Int = 4,
    val hammingDistanceD: Int = 3,
    val thresholdH: Double = NeuroBinMath.DEFAULT_THRESHOLD_H,
    val thresholdEps: Double = NeuroBinMath.DEFAULT_THRESHOLD_EPS,
    val collatzSeed: Int = 27,
    val notes: String = ""
)

class KumiViewModel(
    private val appContext: Application,
    private val repository: KumiRepository
) : ViewModel() {

    private val _labParams = MutableStateFlow(LabParameters())
    val labParams: StateFlow<LabParameters> = _labParams.asStateFlow()

    private val _collatzMetrics = MutableStateFlow(NeuroBinMath.computeCollatz(27, 0))
    val collatzMetrics: StateFlow<CollatzMetrics> = _collatzMetrics.asStateFlow()

    private val _deviceTelemetry = MutableStateFlow(DeviceTelemetry.capture(appContext))
    val deviceTelemetry: StateFlow<DeviceTelemetrySnapshot> = _deviceTelemetry.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    val experimentsState: StateFlow<StreamUiState<List<CantorExperiment>>> =
        repository.observeExperiments()
            .map<List<CantorExperiment>, StreamUiState<List<CantorExperiment>>> { StreamUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(StreamUiState.Error((firestoreError ?: error).message ?: "Error al cargar experimentos."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = StreamUiState.Loading
            )

    val logsState: StateFlow<StreamUiState<List<TelemetryLog>>> =
        repository.observeTelemetryLogs()
            .map<List<TelemetryLog>, StreamUiState<List<TelemetryLog>>> { StreamUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(StreamUiState.Error((firestoreError ?: error).message ?: "Error al cargar telemetría."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = StreamUiState.Loading
            )

    val aiNotesState: StateFlow<StreamUiState<List<AiNote>>> =
        repository.observeAiNotes()
            .map<List<AiNote>, StreamUiState<List<AiNote>>> { StreamUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(StreamUiState.Error((firestoreError ?: error).message ?: "Error al cargar notas de IA."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = StreamUiState.Loading
            )

    init {
        startLiveTelemetryTicker()
    }

    private fun startLiveTelemetryTicker() {
        viewModelScope.launch {
            var tick = 0
            while (true) {
                val seed = _labParams.value.collatzSeed
                _collatzMetrics.value = NeuroBinMath.computeCollatz(seed, tick)
                if (tick % 3 == 0) {
                    _deviceTelemetry.value = DeviceTelemetry.capture(appContext)
                }
                tick++
                delay(1400L)
            }
        }
    }

    fun currentHamming(): HammingAnalysis {
        val p = _labParams.value
        return NeuroBinMath.analyzeHamming(
            m = p.vectorLengthM,
            d = p.hammingDistanceD,
            thresholdH = p.thresholdH,
            thresholdEps = p.thresholdEps
        )
    }

    fun updateLabTitle(value: String) {
        _labParams.update { it.copy(title = value.take(80)) }
    }

    fun updateVectorLength(m: Int) {
        val safeM = m.coerceIn(1, 100_000)
        _labParams.update {
            it.copy(
                vectorLengthM = safeM,
                hammingDistanceD = it.hammingDistanceD.coerceIn(0, safeM)
            )
        }
    }

    fun updateCantorDepth(n: Int) {
        _labParams.update { it.copy(cantorDepthN = n.coerceIn(1, 10)) }
    }

    fun updateHammingDistance(d: Int) {
        _labParams.update { it.copy(hammingDistanceD = d.coerceIn(0, it.vectorLengthM)) }
    }

    fun updateCollatzSeed(seed: Int) {
        val safe = seed.coerceIn(1, 1_000_000)
        _labParams.update { it.copy(collatzSeed = safe) }
        _collatzMetrics.value = NeuroBinMath.computeCollatz(safe, 0)
    }

    fun updateThresholds(h: Double, eps: Double) {
        _labParams.update {
            it.copy(
                thresholdH = h.coerceIn(0.5, 1.0),
                thresholdEps = eps.coerceIn(0.5, 1.0)
            )
        }
    }

    fun updateNotes(value: String) {
        _labParams.update { it.copy(notes = value.take(1000)) }
    }

    fun applyPreset(title: String, m: Int, n: Int, d: Int, seed: Int) {
        _labParams.update {
            it.copy(
                title = title,
                vectorLengthM = m,
                cantorDepthN = n,
                hammingDistanceD = d.coerceIn(0, m),
                collatzSeed = seed
            )
        }
        _collatzMetrics.value = NeuroBinMath.computeCollatz(seed, 0)
    }

    fun loadExperiment(exp: CantorExperiment) {
        _labParams.value = LabParameters(
            title = exp.title,
            vectorLengthM = exp.vectorLengthM.toInt().coerceIn(1, 100_000),
            cantorDepthN = exp.cantorDepthN.toInt().coerceIn(1, 10),
            hammingDistanceD = exp.hammingDistanceD.toInt().coerceIn(0, 100_000),
            thresholdH = exp.thresholdH,
            thresholdEps = exp.thresholdEps,
            collatzSeed = exp.collatzSeed.toInt().coerceIn(1, 1_000_000),
            notes = exp.notes.orEmpty()
        )
        _statusMessage.value = "Experimento cargado en el laboratorio."
    }

    fun saveCurrentExperiment() {
        val p = _labParams.value
        val analysis = currentHamming()
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.saveExperiment(
                title = p.title,
                vectorLengthM = p.vectorLengthM,
                cantorDepthN = p.cantorDepthN,
                thresholdH = p.thresholdH,
                thresholdEps = p.thresholdEps,
                hammingDistanceD = p.hammingDistanceD,
                collatzSeed = p.collatzSeed,
                notes = p.notes
            )
            if (result.isSuccess) {
                repository.addTelemetryLog(
                    nodeId = "MX-SQ-3000",
                    category = LogCategory.CANTOR,
                    summary = "Guardado m=${p.vectorLengthM}, n=${p.cantorDepthN}, d=${p.hammingDistanceD} (β=${"%.5f".format(analysis.similarityBeta)})",
                    entropyValue = _collatzMetrics.value.entropyBits
                )
                _statusMessage.value = "Experimento sincronizado en Firestore."
            } else {
                _statusMessage.value = result.exceptionOrNull()?.localizedMessage ?: "No se pudo guardar el experimento."
            }
            _isSaving.value = false
        }
    }

    fun recordTelemetrySnapshot() {
        val metrics = _collatzMetrics.value
        val device = DeviceTelemetry.capture(appContext)
        _deviceTelemetry.value = device
        viewModelScope.launch {
            _isSaving.value = true
            val summary = "Pulso 3x+1 seed=${metrics.seed}, val=${metrics.currentValue}, H_bits=${"%.3f".format(metrics.entropyBits)}, heap=${device.heapUsedMb}/${device.heapMaxMb}MB"
            val result = repository.addTelemetryLog(
                nodeId = "MX-SQ-3000",
                category = LogCategory.TELEMETRY,
                summary = summary,
                entropyValue = metrics.entropyBits * 100.0
            )
            _statusMessage.value = if (result.isSuccess) {
                "Telemetría registrada en Cloud Firestore."
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Error al registrar telemetría."
            }
            _isSaving.value = false
        }
    }

    fun recordReferenceCheck(label: String, statusCode: String) {
        val metrics = _collatzMetrics.value
        viewModelScope.launch {
            val result = repository.addTelemetryLog(
                nodeId = "MX-SQ-3000",
                category = LogCategory.PROVISION,
                summary = "Verificación local [$statusCode]: $label",
                entropyValue = metrics.entropyBits * 100.0
            )
            _statusMessage.value = if (result.isSuccess) {
                "Revisión '$label' registrada en la bitácora."
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "No se pudo registrar la revisión."
            }
        }
    }

    fun deleteExperiment(id: String) {
        viewModelScope.launch {
            val result = repository.deleteExperiment(id)
            _statusMessage.value = if (result.isSuccess) "Experimento eliminado." else "Error al eliminar experimento."
        }
    }

    fun deleteLog(id: String) {
        viewModelScope.launch {
            val result = repository.deleteTelemetryLog(id)
            _statusMessage.value = if (result.isSuccess) "Registro eliminado." else "Error al eliminar registro."
        }
    }

    fun deleteAiNote(id: String) {
        viewModelScope.launch {
            val result = repository.deleteAiNote(id)
            _statusMessage.value = if (result.isSuccess) "Nota eliminada." else "Error al eliminar nota."
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }
}
