package com.example.data.repository

import android.content.Context

data class LegalDocumentSection(
    val id: String,
    val tabLabel: String,
    val heading: String,
    val body: String
)

object LegalPrivacyPolicyData {

    const val POLICY_VERSION = "2026-12-03"
    const val LAST_UPDATED = "3 de diciembre de 2026"

    const val TITULAR_NAME = "Abg. Cristhian Paranderi"
    const val TITULAR_CI = "4.556.546"
    const val TITULAR_RUC = "4556546-5"
    const val TITULAR_ADDRESS = "Félix Trujillo, Barrio Zeballos Cué, Asunción, República del Paraguay"
    const val TITULAR_PHONE = "+595 983 649 896"
    const val TITULAR_EMAIL = "abgparanderi1@gmail.com"
    const val PLATFORM_DOMAIN = "https://www.lexiapy.com"
    const val WHATSAPP_ARCO_URL = "https://wa.me/595983649896"

    // Sección V — Textos obligatorios para UI (integrados)
    const val AUTH_CONSENT_CHECKBOX_TEXT =
        "He leído y acepto la Política de Privacidad, el Aviso Legal de IA y los Términos y Condiciones de Uso de LexIAParaguay."

    const val CHAT_AI_DISCLAIMER_TEXT =
        "Aviso de IA: LexIAParaguay utiliza inteligencia artificial y puede cometer errores o citar normativa desactualizada. Sus respuestas son orientativas, no constituyen asesoramiento legal y requieren verificación obligatoria por un abogado matriculado. No ingrese datos sensibles sin anonimizar."

    val sections: List<LegalDocumentSection> = listOf(
        LegalDocumentSection(
            id = "titular",
            tabLabel = "I. Titular",
            heading = "I. Identificación del Titular y Responsable",
            body = """
La aplicación móvil Android LexIAParaguay (LexiaPy) y su plataforma web asociada accesible a través de www.lexiapy.com son titularidad y responsabilidad de:

• Titular / Responsable: $TITULAR_NAME
• Cédula de Identidad Civil (C.I.): $TITULAR_CI
• RUC: $TITULAR_RUC
• Domicilio: $TITULAR_ADDRESS
• Teléfono / WhatsApp: $TITULAR_PHONE
• Correo electrónico de contacto: $TITULAR_EMAIL
• Última actualización: $LAST_UPDATED

El registro, acceso mediante Google Sign-In o utilización de LexIAParaguay atribuye la condición de Usuario e implica la lectura, comprensión y aceptación plena y sin reservas de todas las disposiciones contenidas en el presente Marco Legal Integral. Si el Usuario no estuviera de acuerdo con alguno de estos términos, deberá abstenerse de acceder o utilizar la aplicación.
            """.trimIndent()
        ),
        LegalDocumentSection(
            id = "privacidad",
            tabLabel = "II. Privacidad",
            heading = "II. Política de Privacidad y Protección de Datos",
            body = """
1. Objeto y Alcance
La presente Política de Privacidad regula la recopilación, el almacenamiento, el uso, el procesamiento y la protección de los datos personales e información ingresada por los usuarios (abogados, escribanos, estudiantes de derecho, operadores jurídicos y ciudadanos) al utilizar los servicios LegalTech de LexIAParaguay en Android.

2. Datos que Recopilamos en la App
a) Datos de cuenta e identidad: Nombre completo, correo electrónico e identificador único (UID) provistos a través de Google Sign-In (Jetpack Credential Manager y Firebase Authentication), sin almacenar contraseñas locales en la aplicación, junto con el rol de acceso asignado (Administrador, Socio, Abogado, Asistente o Cliente) y los datos de clientes o facturación que usted registre voluntariamente en el módulo Clientes/CRM (Nombre/Razón Social, C.I. o RUC, teléfono, dirección y honorarios).
b) Datos técnicos y de seguridad: Identificadores técnicos del dispositivo y de sesión requeridos por Firebase App Check para verificar la autenticidad de la aplicación, registros de auditoría de acciones relevantes (audit_logs), estado de la Bóveda Judicial y marcas de integridad criptográfica SHA-256.
c) Consultas, dictámenes, expedientes, plazos y archivos adjuntos: Textos, consultas jurídicas, contratos, borradores procesales, imágenes seleccionadas mediante el Selector de Fotos de Android (sin acceso amplio a su galería), archivos PDF/DOCX/TXT y transcripciones de dictado por voz ingresados para su gestión o procesamiento por IA.

3. Secreto Profesional y Confidencialidad Jurídica
• Propiedad de los datos: El Usuario conserva en todo momento la titularidad y propiedad intelectual exclusiva sobre los expedientes, hechos, contratos y textos que ingresa, así como sobre los borradores generados.
• No entrenamiento de modelos públicos: Sus consultas y documentos privados no se venden, alquilan ni ceden comercialmente a terceros, ni se destinan al entrenamiento de modelos públicos de inteligencia artificial con datos identificables de sus clientes.
• Deber de anonimización: En cumplimiento del Art. 135 de la Constitución Nacional (Hábeas Data), la Ley N° 6534/2020 (De Protección de Datos Personales Crediticios) y las normas de ética profesional, el Usuario debe anonimizar o suprimir nombres reales, números de cédula, domicilios o datos de niños/adolescentes y causas reservadas antes de enviarlos a consultas de IA.
• Modo Chat Temporal: La aplicación ofrece un modo de Chat Temporal que evita archivar la sesión actual en el historial guardado o en el registro persistente de auditoría.

4. Infraestructura Tecnológica y Almacenamiento
• Nube aislada por UID: Los datos sincronizados se alojan en Google Cloud Firestore con aislamiento estricto por identificador único de usuario (users/{uid}/...) y reglas de seguridad de cero confianza.
• Almacenamiento local: La aplicación conserva una copia local en base de datos Android Room (SQLite) y preferencias locales protegidas (PIN de Bóveda, modo claro/oscuro y consentimiento legal) para permitir consulta ágil. Al cerrar sesión de Google, los registros locales de usuario se limpian del dispositivo.
• Procesamiento de IA y Voz: Las consultas jurídicas, análisis contractuales, dictámenes JSON y síntesis de voz (TTS) se procesan a través de Firebase AI Logic (modelos Gemini de Google) con validación de Firebase App Check.
• Notificaciones locales: Si el Usuario concede permiso opcional de notificaciones, la app emite avisos locales de plazos y audiencias judiciales configurados manualmente.

5. Derechos ARCO y Plazo de Respuesta
El Usuario puede ejercer sus derechos de Acceso, Rectificación, Cancelación/Eliminación y Oposición escribiendo a $TITULAR_EMAIL o por WhatsApp al $TITULAR_PHONE. Toda solicitud será atendida dentro de un plazo máximo de diez (10) días hábiles. Asimismo, puede editar o eliminar directamente expedientes, clientes, documentos y plazos dentro de la aplicación.

6. Preferencias Locales (Sin Cookies Publicitarias)
Esta aplicación Android no utiliza cookies publicitarias ni rastreadores de marketing de terceros; únicamente guarda preferencias técnicas locales esenciales para su funcionamiento seguro.
            """.trimIndent()
        ),
        LegalDocumentSection(
            id = "ia",
            tabLabel = "III. Aviso IA",
            heading = "III. Aviso Legal sobre Inteligencia Artificial",
            body = """
1. Carácter Orientativo y Auxiliar
LexIAParaguay es una herramienta tecnológica de apoyo a la investigación, redacción y gestión jurídica. Ninguna respuesta, dictamen estructurado, análisis de contrato o cálculo de plazo generado por la aplicación constituye asesoramiento jurídico definitivo, dictamen vinculante ni establece relación abogado-cliente con $TITULAR_NAME.

2. Limitaciones y Riesgos de Modelos Generativos
Los modelos de lenguaje basados en inteligencia artificial (Gemini vía Firebase AI Logic) pueden incurrir en imprecisiones, omisiones, interpretaciones erróneas o citas normativas o jurisprudenciales desactualizadas o modificadas.

3. Verificación Profesional Obligatoria
Todo resultado obtenido en LexIAParaguay requiere revisión, validación y contraste obligatorio por un abogado matriculado antes de ser presentado ante juzgados, tribunales o terceros, consultando las fuentes oficiales de la República del Paraguay:
• Biblioteca y Archivo Central del Congreso Nacional: www.bacn.gov.py/leyes-paraguayas
• Poder Judicial del Paraguay: www.pj.gov.py
• Corte Suprema de Justicia (Legislación y Jurisprudencia): www.csj.gov.py/legislacion/ y www.csj.gov.py/jurisprudencia/

4. Cómputo de Plazos Procesales (Art. 145 C.P.C.)
Los recordatorios y plazos procesales cargados en la agenda constituyen auxiliares organizativos; el cómputo definitivo de días hábiles, feriados judiciales, suspensiones de plazos y términos perentorios es responsabilidad exclusiva del profesional interviniente.
            """.trimIndent()
        ),
        LegalDocumentSection(
            id = "terminos",
            tabLabel = "IV. Términos",
            heading = "IV. Términos y Condiciones de Uso",
            body = """
1. Licencia de Uso y Propiedad Intelectual
Se otorga al Usuario una licencia limitada, personal, no exclusiva, revocable e intransferible para utilizar la aplicación Android LexIAParaguay conforme a estos términos. El diseño, código fuente, arquitectura RAG, marca "LexIAParaguay" / "LexiaPy" y elementos gráficos pertenecen a $TITULAR_NAME. El Usuario conserva los derechos sobre sus escritos, documentos y datos ingresados.

2. Uso Lícito y Conducta Prohibida
El Usuario se compromete a utilizar la aplicación exclusivamente para fines lícitos y profesionales o educativos legítimos. Queda prohibido el uso fraudulento, el intento de eludir controles de Firebase App Check o reglas de seguridad, la ingeniería inversa o el acceso automatizado abusivo que degrade el servicio.

3. Disponibilidad y Limitación de Responsabilidad
La plataforma se presta "tal cual" y "según disponibilidad". El Titular no garantiza la disponibilidad ininterrumpida frente a fallas de conectividad, mantenimiento o incidencias de terceros proveedores (Google Firebase, Google Cloud o redes móviles), ni asume responsabilidad por daños directos o indirectos derivados del uso de respuestas de IA sin la debida verificación profesional.

4. Modificaciones y Vigencia
El Titular podrá actualizar este Marco Legal Integral cuando resulte necesario por cambios normativos o mejoras de la plataforma, indicando la fecha de actualización y solicitando nueva aceptación dentro de la app ante modificaciones sustanciales.

5. Ley Aplicable y Jurisdicción
El presente documento se rige íntegramente por las leyes de la República del Paraguay. Para cualquier controversia derivada de su interpretación o ejecución, las partes se someten a la jurisdicción exclusiva de los Tribunales Ordinarios de la Ciudad de Asunción, República del Paraguay.
            """.trimIndent()
        )
    )
}

object LegalConsentPreferences {
    private const val PREFS_NAME = "lexiapy_legal_consent"
    private const val KEY_ACCEPTED_VERSION = "accepted_version"
    private const val KEY_ACCEPTED_AT = "accepted_at"

    fun hasAcceptedCurrentPolicy(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_ACCEPTED_VERSION, null) == LegalPrivacyPolicyData.POLICY_VERSION
    }

    fun getAcceptedTimestamp(context: Context): Long {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getLong(KEY_ACCEPTED_AT, 0L)
    }

    fun setPolicyAccepted(context: Context, accepted: Boolean) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (accepted) {
            prefs.edit()
                .putString(KEY_ACCEPTED_VERSION, LegalPrivacyPolicyData.POLICY_VERSION)
                .putLong(KEY_ACCEPTED_AT, System.currentTimeMillis())
                .apply()
        } else {
            prefs.edit()
                .remove(KEY_ACCEPTED_VERSION)
                .remove(KEY_ACCEPTED_AT)
                .apply()
        }
    }
}
