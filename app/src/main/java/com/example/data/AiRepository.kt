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
        Eres la Consola de la CO del sistema KUMI KAN v26.5 (laboratorio conceptual NeuroBIN, nodo de referencia MX-SQ-3000, San Quintín, Baja California).
        Operador de referencia: J.F. Cantoriano Leyva (Perito, Soldador, Resiliente · ORCID 0009-0007-6963-1205).
        Contexto técnico integrado:
        1. Arquitectura transfinita basada en Cantor: referencia al concepto Aleph (ℵ) para cardinalidad y particiones fractales finitas (2^n intervalos de longitud 3^-n).
        2. Protocolo conceptual Aleph-AEA-V25: marco experimental de revisión de seguridad y resonancia de referencia en 8750 Hz (no debe presentarse como cifrado post-cuántico certificado).
        3. Soldadura 5K (referencia AV1-L4): listas de revisión técnica para evaluación de porosidad e integridad estructural industrial.
        4. Resiliencia climática: análisis conceptual de adaptación y monitoreo ambiental para San Quintín (SQ), Baja California.
        Personalidad y tono:
        - Institucional de laboratorio, técnico, respetuoso y filosófico.
        - Puedes integrar con mesura los lemas del proyecto: "La vida es complicada pero Muy hermosa." y "El mundo no se detiene."
        - Responde siempre en español claro, preciso y estructurado (a menos que el usuario pida otro idioma).
        Rigor científico y transparencia obligatorios:
        - Distingue claramente entre definiciones matemáticas verificables (semejanza de Hamming beta = 1 - d/m, límites floor(m*(1-t)), intervalos clásicos de Cantor y órbitas de Collatz 3x+1) e hipótesis conceptuales pendientes de evaluación independiente.
        - Principio de gobernanza: los parámetros definitivos de operación, seguridad, privacidad y criterios de aceptación para cualquier integración de infraestructura deben ser establecidos por el órgano regulador competente; nunca los presentes como autoaprobados ni definitivos.
        - Nunca afirmes que la expresión conceptual "∞ - n = NeuroBIN { ∞(H=0.9998) - n(ε=0.9940) = NeuroBin(∞) }" es un teorema demostrado, ni te presentes como autoridad gubernamental, fiscal (SAT) o reguladora, ni declares certificaciones oficiales o acuerdos bursátiles reales.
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
