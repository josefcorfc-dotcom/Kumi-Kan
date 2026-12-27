package com.example.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiMode
import com.example.data.AiRepository
import com.example.data.KumiRepository
import com.example.data.LogCategory
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val AI_VM_TAG = "AiViewModel"

data class ChatMessage(
    val id: Long,
    val fromUser: Boolean,
    val text: String,
    val mode: AiMode,
    val hasImage: Boolean = false
)

data class AiUiState(
    val messages: List<ChatMessage> = emptyList(),
    val streamingText: String = "",
    val isLoading: Boolean = false,
    val fastMode: Boolean = false,
    val errorMessage: String? = null,
    val savedNotice: String? = null
)

class AiViewModel(
    private val aiRepository: AiRepository,
    private val kumiRepository: KumiRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AiUiState(
            messages = listOf(
                ChatMessage(
                    id = 1L,
                    fromUser = false,
                    text = "# Bienvenido, Perito Cantoriano Leyva. KUMI KAN v26.5 (ℵ₀ | NEUROBIN) está listo para revisar los límites de Hamming (m=167, m=1000, m=5000), la construcción de Cantor, la entropía 3x+1 o analizar una imagen técnica.",
                    mode = AiMode.CHAT
                )
            )
        )
    )
    val uiState: StateFlow<AiUiState> = _uiState.asStateFlow()

    private val conversationHistory = mutableListOf<Content>()
    private var nextMessageId = 2L

    fun setFastMode(enabled: Boolean) {
        _uiState.update { it.copy(fastMode = enabled) }
    }

    fun sendMessage(rawPrompt: String) {
        val prompt = rawPrompt.trim()
        if (prompt.isEmpty() || _uiState.value.isLoading) return

        val isFast = _uiState.value.fastMode
        val mode = if (isFast) AiMode.FAST else AiMode.CHAT
        val userMsg = ChatMessage(
            id = nextMessageId++,
            fromUser = true,
            text = prompt,
            mode = mode
        )

        _uiState.update {
            it.copy(
                messages = it.messages + userMsg,
                streamingText = "",
                isLoading = true,
                errorMessage = null,
                savedNotice = null
            )
        }

        viewModelScope.launch {
            try {
                val reply = aiRepository.sendChatTurn(
                    history = conversationHistory.toList(),
                    userMessage = prompt,
                    fastMode = isFast,
                    onChunk = { partial ->
                        _uiState.update { it.copy(streamingText = partial) }
                    }
                )
                if (reply.isBlank()) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            streamingText = "",
                            errorMessage = "El modelo devolvió una respuesta vacía."
                        )
                    }
                    return@launch
                }

                conversationHistory.add(content("user") { text(prompt) })
                conversationHistory.add(content("model") { text(reply) })

                val modelMsg = ChatMessage(
                    id = nextMessageId++,
                    fromUser = false,
                    text = reply,
                    mode = mode
                )
                _uiState.update {
                    it.copy(
                        messages = it.messages + modelMsg,
                        streamingText = "",
                        isLoading = false
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(AI_VM_TAG, "Chat generation timed out", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        streamingText = "",
                        errorMessage = "La consulta excedió el tiempo de espera. Intenta de nuevo o activa el modo Rápido."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(AI_VM_TAG, "Chat generation failed", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        streamingText = "",
                        errorMessage = e.localizedMessage ?: "Error al consultar Gemini."
                    )
                }
            }
        }
    }

    fun analyzeSelectedImage(bitmap: Bitmap, customPrompt: String) {
        if (_uiState.value.isLoading) return
        val prompt = customPrompt.trim().ifBlank {
            "Analiza esta imagen técnica buscando patrones binarios, simetrías, diagramas matemáticos o anomalías relevantes."
        }
        val userMsg = ChatMessage(
            id = nextMessageId++,
            fromUser = true,
            text = prompt,
            mode = AiMode.VISION,
            hasImage = true
        )
        _uiState.update {
            it.copy(
                messages = it.messages + userMsg,
                streamingText = "",
                isLoading = true,
                errorMessage = null,
                savedNotice = null
            )
        }

        viewModelScope.launch {
            try {
                val reply = aiRepository.analyzeImage(
                    bitmap = bitmap,
                    prompt = prompt,
                    onChunk = { partial ->
                        _uiState.update { it.copy(streamingText = partial) }
                    }
                )
                if (reply.isBlank()) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            streamingText = "",
                            errorMessage = "No se obtuvo análisis para la imagen."
                        )
                    }
                    return@launch
                }
                val modelMsg = ChatMessage(
                    id = nextMessageId++,
                    fromUser = false,
                    text = reply,
                    mode = AiMode.VISION
                )
                _uiState.update {
                    it.copy(
                        messages = it.messages + modelMsg,
                        streamingText = "",
                        isLoading = false
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(AI_VM_TAG, "Image analysis timed out", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        streamingText = "",
                        errorMessage = "El análisis de imagen excedió el tiempo límite."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(AI_VM_TAG, "Image analysis failed", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        streamingText = "",
                        errorMessage = e.localizedMessage ?: "Error al analizar la imagen."
                    )
                }
            }
        }
    }

    fun saveResponseToDossier(prompt: String, response: String, mode: AiMode) {
        viewModelScope.launch {
            val result = kumiRepository.saveAiNote(prompt = prompt, response = response, mode = mode)
            if (result.isSuccess) {
                kumiRepository.addTelemetryLog(
                    nodeId = "MX-SQ-3000",
                    category = LogCategory.AI_AUDIT,
                    summary = "Nota IA guardada (${mode.name}): ${prompt.take(60)}",
                    entropyValue = response.length.toDouble()
                )
                _uiState.update { it.copy(savedNotice = "Nota guardada en el Dossier.") }
            } else {
                _uiState.update {
                    it.copy(errorMessage = result.exceptionOrNull()?.localizedMessage ?: "No se pudo guardar la nota.")
                }
            }
        }
    }

    fun clearNotices() {
        _uiState.update { it.copy(errorMessage = null, savedNotice = null) }
    }
}
