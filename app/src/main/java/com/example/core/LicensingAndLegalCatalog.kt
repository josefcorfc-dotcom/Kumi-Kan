package com.example.core

/**
 * Structured catalog derived directly from the user's attached reference documents:
 * 1) "Gemma y Licencias de Código Abierto"
 * 2) "Ley Federal de Protección de Datos Personales en Posesión de los Particulares"
 *    (DOF 05-07-2010, Mexico — informational reference only)
 */

enum class LicenseKind(val label: String) {
    OPEN_WEIGHTS("Pesos Abiertos"),
    PERMISSIVE("Permisiva"),
    COPYLEFT("Copyleft")
}

data class LicenseEntry(
    val id: String,
    val name: String,
    val kind: LicenseKind,
    val shortTag: String,
    val summary: String,
    val keyTerms: String,
    val distributionNote: String
)

data class StackDependencyLicense(
    val component: String,
    val license: String
)

data class LegalPillar(
    val id: String,
    val title: String,
    val articles: String,
    val summary: String
)

object LicensingAndLegalCatalog {

    val openLicenses: List<LicenseEntry> = listOf(
        LicenseEntry(
            id = "gemma",
            name = "Gemma (Google)",
            kind = LicenseKind.OPEN_WEIGHTS,
            shortTag = "Gemma Terms",
            summary = "Familia de modelos ligeros de pesos abiertos derivados de la investigación de Gemini. Permite descarga, ejecución local, ajuste fino (fine-tuning) e integración en apps.",
            keyTerms = "Licencia comercialmente permisiva (Gemma Terms of Use) sujeta a políticas de uso responsable.",
            distributionNote = "Disponible en Kaggle, Hugging Face y Google AI Studio."
        ),
        LicenseEntry(
            id = "apache2",
            name = "Apache 2.0",
            kind = LicenseKind.PERMISSIVE,
            shortTag = "Patentes + Cambios",
            summary = "Licencia permisiva muy usada en proyectos empresariales y de inteligencia artificial.",
            keyTerms = "Incluye concesión explícita de patentes y exige documentar los cambios realizados en el código y conservar los avisos de licencia.",
            distributionNote = "Ideal para código compartido y ecosistemas corporativos."
        ),
        LicenseEntry(
            id = "mit",
            name = "MIT",
            kind = LicenseKind.PERMISSIVE,
            shortTag = "Simple",
            summary = "Corta y sencilla; permite usar, copiar, modificar y distribuir o vender el software con mínimas restricciones.",
            keyTerms = "Único requisito principal: conservar el aviso de copyright original y el texto de la licencia.",
            distributionNote = "Ampliamente adoptada en bibliotecas y herramientas."
        ),
        LicenseEntry(
            id = "gpl3",
            name = "GNU GPL v3",
            kind = LicenseKind.COPYLEFT,
            shortTag = "Copyleft",
            summary = "Permite usar y modificar el código, protegiendo que las mejoras sigan siendo abiertas.",
            keyTerms = "Exige que cualquier obra derivada se publique bajo la misma licencia GPL con el código fuente disponible.",
            distributionNote = "Elegida cuando se busca reciprocidad estricta de código abierto."
        ),
        LicenseEntry(
            id = "bsd",
            name = "BSD (2 y 3 cláusulas)",
            kind = LicenseKind.PERMISSIVE,
            shortTag = "Sin aval implícito",
            summary = "Muy parecida a MIT en flexibilidad para uso y modificación.",
            keyTerms = "La versión de 3 cláusulas prohíbe usar el nombre de los creadores originales para promocionar productos derivados sin permiso.",
            distributionNote = "Común en software científico y de sistemas."
        )
    )

    val appStackLicenses: List<StackDependencyLicense> = listOf(
        StackDependencyLicense("AndroidX / Jetpack Compose", "Apache License 2.0"),
        StackDependencyLicense("Kotlin / Coroutines", "Apache License 2.0"),
        StackDependencyLicense("Firebase Android SDK", "Apache License 2.0"),
        StackDependencyLicense("Coil Image Loader", "Apache License 2.0"),
        StackDependencyLicense("JetBrains Mono & Space Grotesk", "SIL OFL 1.1")
    )

    const val LFPDPPP_SOURCE_NOTE =
        "Resumen informativo basado en el documento adjunto: Ley Federal de Protección de Datos Personales en Posesión de los Particulares (DOF 05-07-2010, México). No constituye asesoría jurídica ni certificación; verificar texto vigente con asesoría legal o autoridad competente."

    val lfpdpppPillars: List<LegalPillar> = listOf(
        LegalPillar(
            id = "objeto",
            title = "Objeto y sujetos regulados",
            articles = "Art. 1–2",
            summary = "Regula el tratamiento legítimo, controlado e informado de datos personales por particulares para garantizar privacidad y autodeterminación informativa."
        ),
        LegalPillar(
            id = "principios",
            title = "Principios rectores y consentimiento",
            articles = "Art. 6–14",
            summary = "Exige licitud, consentimiento (expreso para datos sensibles/financieros), información, calidad, finalidad, lealtad, proporcionalidad, responsabilidad y cancelación cuando los datos dejan de ser necesarios."
        ),
        LegalPillar(
            id = "aviso",
            title = "Aviso de Privacidad",
            articles = "Art. 15–17",
            summary = "Debe informar identidad y domicilio del responsable, finalidades, opciones para limitar uso o divulgación, medios para derechos ARCO, transferencias y mecanismo de cambios."
        ),
        LegalPillar(
            id = "seguridad",
            title = "Seguridad y confidencialidad",
            articles = "Art. 19–21",
            summary = "Obliga a mantener medidas administrativas, técnicas y físicas contra pérdida o acceso no autorizado, notificar vulneraciones significativas y guardar confidencialidad permanente."
        ),
        LegalPillar(
            id = "arco",
            title = "Derechos ARCO y plazos",
            articles = "Art. 22–35",
            summary = "Garantiza Acceso, Rectificación, Cancelación y Oposición. Plazo máximo de respuesta: 20 días; ejecución procedente en los 15 días siguientes (Art. 32)."
        ),
        LegalPillar(
            id = "transferencias",
            title = "Transferencias y regulación",
            articles = "Art. 36–37, 40",
            summary = "Toda transferencia a terceros requiere comunicar el aviso de privacidad y respetar sus finalidades; las dependencias observan este marco al emitir regulación sectorial."
        )
    )

    fun buildLicenseAdvicePrompt(selected: LicenseEntry): String =
        """
        Analiza la licencia "${selected.name}" (tipo: ${selected.kind.label}) para el proyecto conceptual NeuroBIN / KUMI KAN v26.5 en Android.
        Explica brevemente:
        1. Qué obligaciones prácticas implica si se publica código fuente o una app derivada.
        2. Compatibilidad con dependencias Apache 2.0 (AndroidX, Kotlin, Firebase) y con el uso de modelos Gemma bajo sus Gemma Terms of Use.
        3. Qué documentación mínima (LICENSE, NOTICE, registro de cambios) conviene incluir.
        Mantén un tono técnico, claro y conciso.
        """.trimIndent()

    fun buildArcoReviewPrompt(): String =
        """
        Con base en la referencia de la Ley Federal de Protección de Datos Personales en Posesión de los Particulares (LFPDPPP, documento DOF 05-07-2010), elabora una lista práctica de verificación técnica para una app Android con Firebase Auth (Google Sign-In) y Cloud Firestore que cubra:
        1. Elementos mínimos del Aviso de Privacidad (Art. 15–17).
        2. Controles técnicos de seguridad, minimización y confidencialidad (Art. 19–21).
        3. Flujos para ejercer derechos ARCO (Acceso, Rectificación, Cancelación y Oposición) y tiempos de respuesta (Art. 22–35).
        Aclara brevemente que es una guía técnica informativa y no asesoría legal definitiva ni validación de la vigencia actual de la ley.
        """.trimIndent()
}
