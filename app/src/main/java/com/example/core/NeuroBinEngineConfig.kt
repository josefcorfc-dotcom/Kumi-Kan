package com.example.core

/**
 * Governance status for operational parameters required before any real
 * infrastructure integration.
 */
enum class ParameterGovernanceStatus(val label: String) {
    PENDIENTE_REGULADOR("Pendiente del órgano regulador"),
    PROPUESTA_INTERNA("Propuesta interna (no aprobada)"),
    EN_REVISION_TECNICA("En revisión técnica independiente")
}

data class RegulatoryParameterRequirement(
    val domain: String,
    val requirement: String,
    val statusLabel: String = "POR DEFINIR"
)

/**
 * Conceptual configuration and user-recorded reference parameter snapshot for
 * NEUROBIN ALEPH-Σ v28.3.1-OMEGA (Node SQ-3000_G6 / MX-SQ-3000).
 *
 * NOTE: Operational parameters for any real infrastructure integration must be
 * established by the competent regulatory body. All numeric metrics below are
 * labeled strictly as proponent reference values, NOT approved operating
 * thresholds or live hardware telemetry.
 */
data class NeuroBINEngineConfig(
    val engineName: String = "NEUROBIN ALEPH-Σ",
    val engineVersion: String = "v28.3.1-OMEGA",
    val namespace: String = "ℵ₁",
    val nodeId: String = "SQ-3000_G6",
    val nodeAlias: String = "MX-SQ-3000",
    val operatorName: String = "José Francisco Cantoriano Leyva",
    val operatorCode: String = "CALF8712186T5",
    val sealLabel: String = "AEA-LOCKED-512-CANTOR-V25",
    val frequencyGHz: String = "97.050 GHz",
    val pulseTag: String = "Na_K_97.050GHz_VIVA",
    val governanceStatus: ParameterGovernanceStatus = ParameterGovernanceStatus.PENDIENTE_REGULADOR,
    val regulatoryAuthority: String = "Órgano regulador competente (por confirmar)",
    val integrationScope: String = "Entorno aislado · solo referencia / datos sintéticos",
    val approvalStatus: String = "Sin autorización regulatoria vigente",
    val regulatoryRequirements: List<RegulatoryParameterRequirement> = defaultRegulatoryRequirements(),
    val referenceSnapshot: EngineReferenceSnapshot = EngineReferenceSnapshot()
)

data class EngineReferenceSnapshot(
    val srtLossLabel: String = "0.0000%",
    val srtIntegrityNote: String = "Valor propuesto (no aprobado)",
    val rtmLatencyLabel: String = "2.1 ms",
    val e2eLatencyLabel: String = "4.8 ms",
    val l2BufferPercent: Float = 0.142f,
    val l2BufferPercentLabel: String = "14.2%",
    val l2BufferDetail: String = "14.2 / 100 MB Ring · 512 MB diag. ℵ₁ (propuesta)",
    val overflowRiskLabel: String = "Por definir por regulador",
    val pcmJitterLabel: String = "< 0.11 ms",
    val pcmPhaseLabel: String = "0.11 ms",
    val coherenceNote: String = "Coherencia ℵ₁ (hipótesis)",
    val cipherTag: String = "AES-256 (sujeto a revisión regulatoria)"
)

private fun defaultRegulatoryRequirements(): List<RegulatoryParameterRequirement> = listOf(
    RegulatoryParameterRequirement(
        domain = "SLA y latencia",
        requirement = "Umbrales máximos de pérdida, latencia RTM/E2E y jitter"
    ),
    RegulatoryParameterRequirement(
        domain = "Capacidad y búfer",
        requirement = "Dimensionamiento L2, recuperación y criterios de parada"
    ),
    RegulatoryParameterRequirement(
        domain = "Seguridad criptográfica",
        requirement = "Estándares vigentes, gestión/rotación de llaves y control de acceso"
    ),
    RegulatoryParameterRequirement(
        domain = "Privacidad y datos",
        requirement = "Minimización, retención, borrado y prohibición de datos personales en logs"
    ),
    RegulatoryParameterRequirement(
        domain = "Infraestructura y piloto",
        requirement = "Entorno aislado aprobado, responsables y métricas de aceptación"
    )
)

object NeuroBINGenerativeEngine {
    val defaultConfig: NeuroBINEngineConfig = NeuroBINEngineConfig()

    fun buildTechnicalReviewPrompt(config: NeuroBINEngineConfig = defaultConfig): String {
        val snap = config.referenceSnapshot
        val domains = config.regulatoryRequirements.joinToString("\n") {
            "- ${it.domain}: ${it.requirement} [${it.statusLabel}]"
        }
        return """
            Revisa de forma crítica el siguiente bloque de parámetros propuestos para ${config.engineName} ${config.engineVersion} (namespace ${config.namespace}, nodo ${config.nodeId} / ${config.nodeAlias}), bajo la regla estricta de que los parámetros definitivos de operación deben ser establecidos por el órgano regulador competente antes de cualquier integración en infraestructura real.

            Estado de gobernanza:
            - Estado: ${config.governanceStatus.label}
            - Órgano regulador: ${config.regulatoryAuthority}
            - Alcance actual: ${config.integrationScope}
            - Autorización: ${config.approvalStatus}

            Valores propuestos por el proponente (NO regulatorios ni en vivo):
            - SRT / Pérdida de paquetes: ${snap.srtLossLabel}
            - Latencia RTM / E2E: ${snap.rtmLatencyLabel} / ${snap.e2eLatencyLabel}
            - Búfer L2: ${snap.l2BufferPercentLabel} (${snap.l2BufferDetail})
            - PCM Jitter & Fase: ${snap.pcmJitterLabel} / ${snap.pcmPhaseLabel}
            - Referencia de cifrado: ${snap.cipherTag}

            Dominios pendientes de definición regulatoria:
            $domains

            Organiza una matriz breve indicando qué evidencia técnica, pruebas en entorno aislado y documentación regulatoria debería prepararse para que el organismo competente establezca y valide los parámetros operativos seguros.
        """.trimIndent()
    }
}
