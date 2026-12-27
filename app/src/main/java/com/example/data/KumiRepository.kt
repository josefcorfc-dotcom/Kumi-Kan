package com.example.data

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class KumiRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Inicia sesión con Google para acceder a Cloud Firestore.")

    fun observeExperiments(): Flow<List<CantorExperiment>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/experiments"
        emitAll(
            db.collection("users").document(uid).collection("experiments")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CantorExperiment::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeTelemetryLogs(): Flow<List<TelemetryLog>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/telemetry_logs"
        emitAll(
            db.collection("users").document(uid).collection("telemetry_logs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        TelemetryLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAiNotes(): Flow<List<AiNote>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/ai_notes"
        emitAll(
            db.collection("users").document(uid).collection("ai_notes")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        AiNote::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveExperiment(
        title: String,
        vectorLengthM: Int,
        cantorDepthN: Int,
        thresholdH: Double,
        thresholdEps: Double,
        hammingDistanceD: Int,
        collatzSeed: Int,
        notes: String? = null
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/experiments"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(80).ifEmpty { "Cantor m=$vectorLengthM n=$cantorDepthN" }
            val cleanNotes = notes?.trim()?.take(1000)?.takeIf { it.isNotEmpty() }

            val docRef = db.collection("users").document(uid).collection("experiments").document()
            docPath = docRef.path

            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "title" to cleanTitle,
                "vectorLengthM" to vectorLengthM.coerceIn(1, 100_000).toLong(),
                "cantorDepthN" to cantorDepthN.coerceIn(1, 10).toLong(),
                "thresholdH" to thresholdH.coerceIn(0.0, 1.0),
                "thresholdEps" to thresholdEps.coerceIn(0.0, 1.0),
                "hammingDistanceD" to hammingDistanceD.coerceIn(0, 100_000).toLong(),
                "collatzSeed" to collatzSeed.coerceIn(1, 1_000_000).toLong(),
                "notes" to cleanNotes,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteExperiment(experimentId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/experiments/$experimentId"
        return try {
            val uid = requireUserId()
            require(experimentId.isNotBlank()) { "El identificador del experimento está vacío." }
            val docRef = db.collection("users").document(uid).collection("experiments").document(experimentId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addTelemetryLog(
        nodeId: String,
        category: LogCategory,
        summary: String,
        entropyValue: Double
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/telemetry_logs"
        return try {
            val uid = requireUserId()
            val cleanNode = nodeId.trim().take(64).ifEmpty { "MX-SQ-3000" }
            val cleanSummary = summary.trim().take(240).ifEmpty { "Evento de telemetría" }
            val safeEntropy = entropyValue.coerceIn(0.0, 1_000_000.0)

            val docRef = db.collection("users").document(uid).collection("telemetry_logs").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "nodeId" to cleanNode,
                "category" to category.name,
                "summary" to cleanSummary,
                "entropyValue" to safeEntropy,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTelemetryLog(logId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/telemetry_logs/$logId"
        return try {
            val uid = requireUserId()
            require(logId.isNotBlank()) { "El identificador del registro está vacío." }
            val docRef = db.collection("users").document(uid).collection("telemetry_logs").document(logId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveAiNote(prompt: String, response: String, mode: AiMode): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/ai_notes"
        return try {
            val uid = requireUserId()
            val cleanPrompt = prompt.trim().take(2000).ifEmpty { "Consulta NeuroBIN" }
            val cleanResponse = response.trim().take(12000).ifEmpty { "(Sin respuesta)" }

            val docRef = db.collection("users").document(uid).collection("ai_notes").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "prompt" to cleanPrompt,
                "response" to cleanResponse,
                "mode" to mode.name,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAiNote(noteId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/ai_notes/$noteId"
        return try {
            val uid = requireUserId()
            require(noteId.isNotBlank()) { "El identificador de la nota está vacío." }
            val docRef = db.collection("users").document(uid).collection("ai_notes").document(noteId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
