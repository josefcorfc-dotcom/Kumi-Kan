package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "AiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

private val NEUROBIN_SYSTEM_PROMPT = content {
    text(
        """
        Eres el asistente científico y técnico de KUMI KAN v26.5 (laboratorio conceptual NeuroBIN, nodo de referencia MX-SQ-3000).
        Responde siempre en español claro, preciso y estructurado (a menos que el usuario pida otro idioma).
        Rigor científico obligatorio:
        - Distingue claramente entre definiciones matemáticas verificables (como la semejanza de Hamming beta = 1 - d/m, límites floor(m*(1-t)), intervalos clásicos de Cantor 2^n de longitud 3^-n y órbitas de Collatz 3x+1) e hipótesis conceptuales pendientes de evaluación independiente.
        - Nunca afirmes que la expresión conceptual "∞ - n = NeuroBIN { ∞(H=0.9998) - n(ε=0.9940) = NeuroBin(∞) }" es un teorema demostrado, ni declares certificaciones regulatorias, gubernamentales o acuerdos bursátiles reales.
        - Cuando analices imágenes, describe con precisión los patrones geométricos, diagramas, métricas o anomalías visuales que observes.
        - Mantén respuestas concisas y accionables para pantalla móvil.
        """.trimIndent()
    )
}

class AiRepository {

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = NEUROBIN_SYSTEM_PROMPT,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400.
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fastModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        useFastOnly: Boolean = false,
        block: suspend (GenerativeModel) -> T
    ): T {
        if (useFastOnly) {
            return withTimeout(FALLBACK_TIMEOUT_MS) { block(fastModel) }
        }
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fastModel) }
    }

    suspend fun sendChatTurn(
        history: List<Content>,
        userMessage: String,
        fastMode: Boolean,
        onChunk: (String) -> Unit
    ): String = runWithFallback(useFastOnly = fastMode) { model ->
        val chat = model.startChat(history = history)
        val buffer = StringBuilder()
        chat.sendMessageStream(userMessage).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
                onChunk(buffer.toString())
            }
        }
        buffer.toString()
    }

    suspend fun analyzeImage(
        bitmap: Bitmap,
        prompt: String,
        onChunk: (String) -> Unit
    ): String = runWithFallback(useFastOnly = false) { model ->
        val multimodalPrompt = content {
            image(bitmap)
            text(prompt.ifBlank { "Analiza esta imagen técnica desde la perspectiva de patrones binarios, simetría, estructura y posibles anomalías." })
        }
        val buffer = StringBuilder()
        model.generateContentStream(multimodalPrompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
                onChunk(buffer.toString())
            }
        }
        buffer.toString()
    }
}
