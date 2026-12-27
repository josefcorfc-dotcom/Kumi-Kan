package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class LogCategory {
    TELEMETRY,
    CANTOR,
    AI_AUDIT,
    PROVISION;

    companion object {
        fun safeParse(raw: String?): LogCategory =
            entries.firstOrNull { it.name == raw } ?: TELEMETRY
    }
}

enum class AiMode {
    CHAT,
    FAST,
    VISION,
    REVIEW;

    companion object {
        fun safeParse(raw: String?): AiMode =
            entries.firstOrNull { it.name == raw } ?: CHAT
    }
}

@Keep
@IgnoreExtraProperties
data class CantorExperiment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val vectorLengthM: Long = 1000L,
    val cantorDepthN: Long = 4L,
    val thresholdH: Double = 0.9998,
    val thresholdEps: Double = 0.9940,
    val hammingDistanceD: Long = 0L,
    val collatzSeed: Long = 27L,
    val notes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TelemetryLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val nodeId: String = "MX-SQ-3000",
    val category: String = LogCategory.TELEMETRY.name,
    val summary: String = "",
    val entropyValue: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val prompt: String = "",
    val response: String = "",
    val mode: String = AiMode.CHAT.name,
    @ServerTimestamp val createdAt: Timestamp? = null
)

sealed interface StreamUiState<out T> {
    data object Loading : StreamUiState<Nothing>
    data class Success<T>(val data: T) : StreamUiState<T>
    data class Error(val message: String) : StreamUiState<Nothing>
}
