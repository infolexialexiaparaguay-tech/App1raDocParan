package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.GoldMutedInk
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.GoldTextInk
import com.example.ui.theme.LineGoldSoft
import com.example.ui.theme.LineWarm
import com.example.ui.theme.LocalLexiaIsDark

data class GuideModuleItem(
    val id: String,
    val tabLabel: String,
    val title: String,
    val summary: String,
    val contentItems: List<String>,
    val steps: List<String>
)

object LexiaUserGuideData {
    val modules: List<GuideModuleItem> = listOf(
        GuideModuleItem(
            id = "inicio",
            tabLabel = "1. Inicio",
            title = "Acceso, Consentimiento Legal y Modos de Uso",
            summary = "Configuración inicial de cuenta Google, aceptación normativa y personalización de perfil.",
            contentItems = listOf(
                "Autenticación segura con Google (Credential Manager) y aislamiento estricto de datos por UID en Cloud Firestore.",
                "Consentimiento expreso de la Política de Privacidad, Aviso Legal de IA y Términos de LexIAParaguay (Ley N° 6534/2020 y Art. 135 CN).",
                "Selector de perfil superior: Profesional (lenguaje forense técnico) y Ciudadano (explicación clara y accesible).",
                "Alternancia inmediata entre Modo Claro (Crema/Azul Marino) y Modo Oscuro (Azul Marino Nocturno/Oro)."
            ),
            steps = listOf(
                "1. Inicie sesión con su cuenta Google verificada desde la pantalla de ingreso.",
                "2. Lea y marque la casilla del Marco Legal Integral antes de operar la plataforma.",
                "3. En la barra superior, toque el chip de perfil para alternar entre Profesional y Ciudadano, o el ícono de sol/luna para cambiar el tema visual."
            )
        ),
        GuideModuleItem(
            id = "chat_ia",
            tabLabel = "2. Chat IA",
            title = "Asistente Jurídico Inteligente en Tiempo Real",
            summary = "Streaming jurídico fundamentado en normativa paraguaya, RAG híbrido, voz, dictámenes JSON y verificación de citas.",
            contentItems = listOf(
                "6 Modos de Análisis: Búsqueda web, Explicar, Investigación profunda, Analizar contrato, Estructurar escrito y Resumir expediente.",
                "Filtro por Fuero jurídico (Civil y Comercial, Penal, Laboral, Niñez, Constitucional, Contencioso Administrativo, Agrario y Registral).",
                "Dictamen estructurado JSON: organiza la respuesta en título, resumen ejecutivo, normativa aplicable, análisis jurídico y advertencia.",
                "Adjuntos multimodales: imágenes desde galería y documentos PDF, DOCX o TXT hasta 15 MB para análisis directo.",
                "Dictado por voz (es-PY), lectura en voz alta con Gemini TTS, Verificador de Citas y Chat Temporal sin historial ni auditoría."
            ),
            steps = listOf(
                "1. Toque el ícono de chispas en la barra inferior para elegir uno de los 6 modos de análisis y el botón '...' para definir Fuero o Dictamen estructurado.",
                "2. Opcionalmente, abra el menú lateral izquierdo para vincular un expediente y dotar a la IA de memoria contextual de esa causa.",
                "3. Escriba, dicte con el micrófono o adjunte un documento/imagen y presione Enviar (mientras responde, el mismo botón actúa como Detener).",
                "4. En cada respuesta de la IA puede copiar, escuchar con TTS, abrir 'Verificar citas', 'Guardar Borrador' o 'Agendar Plazo'."
            )
        ),
        GuideModuleItem(
            id = "leyes",
            tabLabel = "3. Leyes",
            title = "Buscador de Leyes Paraguayas y Jurisprudencia",
            summary = "Catálogo curado de Constitución, Códigos y leyes vigentes junto a enlaces oficiales BACN, PJ y CSJ.",
            contentItems = listOf(
                "Catálogo normativo local inmediato con Constitución Nacional, Código Civil, CPC, Código Penal, CPP, Código del Trabajo y Ley N° 6534/2020.",
                "Criterios y acordadas relevantes de la Corte Suprema de Justicia (Sala Civil y Comercial, Sala Penal y Constitucional).",
                "Acceso directo a portales oficiales: BACN (leyes-paraguayas), Poder Judicial, Portal CSJ, Gestión CSJ e Ingresos Judiciales."
            ),
            steps = listOf(
                "1. Ingrese a la pestaña 'Leyes' y escriba artículo, ley o palabra clave en el buscador.",
                "2. Filtre por materia jurídica utilizando los chips horizontales superiores.",
                "3. Toque cualquier artículo para leer su texto completo y pulse 'Consultar con IA' para profundizar en el chat, o abra los enlaces oficiales BACN/CSJ."
            )
        ),
        GuideModuleItem(
            id = "expedientes",
            tabLabel = "4. Expedientes",
            title = "Expedientes, CRM, Plantillas IA y Contratos",
            summary = "Gestión integral de causas judiciales, clientes, borradores, versionado SHA-256 y análisis contractual.",
            contentItems = listOf(
                "Visor de Expedientes con búsqueda por carátula, número o partes y filtros por estado procesal.",
                "CRM de Clientes: registro de Personas Físicas y Jurídicas, C.I./R.U.C., contacto y cotización de honorarios en Guaraníes.",
                "Borradores IA Generales: repositorio dedicado para escritos guardados desde el chat sin causa asignada, listos para editar, exportar o vincular.",
                "Generador desde Plantillas IA (NDA, demanda, contestación, poder, etc.) con precarga automática de datos del expediente.",
                "Editor con historial y comparación de versiones, restauración, aprobación profesional y exportación binaria PDF y DOCX real.",
                "Analizador Contractual con IA: evalúa riesgo general (ALTO/MEDIO/BAJO), cláusulas críticas y recomendaciones sobre texto o archivos PDF/DOCX/TXT."
            ),
            steps = listOf(
                "1. Desbloquee la Bóveda Judicial con su PIN (inicial: 1234).",
                "2. Cree clientes desde 'Clientes/CRM' y abra causas con el botón '+'.",
                "3. Dentro de un expediente, use las pestañas Resumen, Documentos (subir PDF/DOCX o Plantilla IA), Contratos IA y Consultas.",
                "4. En Documentos o 'Borradores IA', edite, compare versiones, apruebe el escrito y expórtelo en PDF o DOCX."
            )
        ),
        GuideModuleItem(
            id = "agenda",
            tabLabel = "5. Agenda",
            title = "Agenda Procesal y Cómputo de Días Hábiles",
            summary = "Control de audiencias, plazos fatales (Art. 145 C.P.C.) y alertas automáticas en tiempo real.",
            contentItems = listOf(
                "Cálculo automático de vencimiento excluyendo sábados y domingos y actualización continua en tiempo real de días hábiles restantes.",
                "Semáforo de Términos Críticos cuando restan 3 días hábiles o menos para el vencimiento.",
                "Notificaciones del sistema al crear o detectar plazos dentro del umbral de anticipación configurado."
            ),
            steps = listOf(
                "1. En 'Agenda', toque '+' para registrar una audiencia o plazo vinculado a un expediente.",
                "2. Indique tipo de evento, cantidad de días hábiles, hora, días de anticipación y si el plazo es fatal.",
                "3. Pulse 'Activar Avisos' / 'Alertar' para otorgar permisos de notificación y despachar recordatorios pendientes; marque cumplido con el círculo lateral."
            )
        ),
        GuideModuleItem(
            id = "analitica",
            tabLabel = "6. Analítica BI",
            title = "Analítica BI, Exportación y Auditoría en Vivo",
            summary = "Métricas operativas del estudio, exportación consolidada e historial de trazabilidad sincronizado.",
            contentItems = listOf(
                "Tablero de causas totales, términos críticos, tasa de cumplimiento, honorarios CRM, documentos aprobados y riesgo contractual.",
                "Gráficos de distribución por Fuero y por Estado Procesal.",
                "Exportación de reporte general en formato Excel CSV (UTF-8 con BOM) e Informe PDF multipágina real.",
                "Registro de Auditoría Persistente sincronizado en tiempo real con Cloud Firestore."
            ),
            steps = listOf(
                "1. Acceda a 'Analítica' con la bóveda desbloqueada para revisar indicadores en vivo.",
                "2. Use 'Excel (CSV)' o 'Informe PDF' para generar y compartir reportes del estudio.",
                "3. Consulte los accesos rápidos a Portal CSJ, Gestión CSJ, Ingresos Judiciales y el Registro de Auditoría al final de la pantalla."
            )
        ),
        GuideModuleItem(
            id = "seguridad",
            tabLabel = "7. Seguridad",
            title = "Bóveda PIN, Roles RBAC, MFA/TOTP y Derechos ARCO",
            summary = "Protección del secreto profesional, control por roles y cumplimiento de la Ley N° 6534/2020.",
            contentItems = listOf(
                "Control de acceso por rol (RBAC): Abogado Titular, Asociado, Procurador y Cliente (modo estricto de solo lectura).",
                "Bóveda Judicial con bloqueo/desbloqueo por PIN personalizable almacenado mediante hash SHA-256 con sal por instalación.",
                "Generador y validador de token MFA/TOTP dinámico con registro inmediato en auditoría.",
                "Canal directo ARCO / Habeas Data (abgparanderi1@gmail.com y WhatsApp +595 983 649 896) con respuesta en 10 días hábiles."
            ),
            steps = listOf(
                "1. Toque el ícono de escudo en la barra superior para abrir Seguridad, Roles & Cuenta.",
                "2. Seleccione el rol activo (al elegir Cliente, todos los botones de edición quedan bloqueados).",
                "3. Bloquee o cambie su PIN en cualquier momento, valide el código TOTP dinámico o cierre sesión de forma limpia."
            )
        )
    )
}

@Composable
fun AppUserGuideDialog(
    onDismiss: () -> Unit,
    initialModuleIndex: Int = 0
) {
    val isDark = LocalLexiaIsDark.current
    val borderColor = if (isDark) LineGoldSoft else LineWarm
    val goldAccent = if (isDark) GoldSoft else GoldMutedInk
    val modules = LexiaUserGuideData.modules

    var selectedTab by remember(initialModuleIndex) {
        mutableIntStateOf(initialModuleIndex.coerceIn(0, modules.lastIndex))
    }
    var searchQuery by remember { mutableStateOf("") }

    val matchingModules = remember(searchQuery, modules) {
        if (searchQuery.isBlank()) modules
        else modules.filter { mod ->
            mod.title.contains(searchQuery, ignoreCase = true) ||
                mod.summary.contains(searchQuery, ignoreCase = true) ||
                mod.contentItems.any { it.contains(searchQuery, ignoreCase = true) } ||
                mod.steps.any { it.contains(searchQuery, ignoreCase = true) }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 24.dp)
            .testTag("user_guide_dialog"),
        title = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = null,
                            tint = goldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Guía Instructiva · LexiaPy",
                            fontFamily = CormorantGaramondFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar guía")
                    }
                }
                Text(
                    text = "Contenido completo y método de uso de todas las funciones",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Buscar función (ej: TOTP, PDF, plazo, voz)...", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = goldAccent) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Limpiar búsqueda")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (searchQuery.isBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        modules.forEachIndexed { index, mod ->
                            val selected = selectedTab == index
                            FilterChip(
                                selected = selected,
                                onClick = { selectedTab = index },
                                label = {
                                    Text(
                                        text = mod.tabLabel,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldPrimary,
                                    selectedLabelColor = GoldTextInk
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = borderColor,
                                    selectedBorderColor = GoldPrimary
                                )
                            )
                        }
                    }
                }

                val displayModules = if (searchQuery.isBlank()) listOf(modules[selectedTab]) else matchingModules
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 240.dp, max = 400.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (displayModules.isEmpty()) {
                            Text(
                                text = "No se encontraron apartados para '$searchQuery'.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            displayModules.forEach { mod ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = LexiaCardBorder(),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = mod.title,
                                            fontFamily = CormorantGaramondFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = goldAccent
                                        )
                                        Text(
                                            text = mod.summary,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Contenido y servicios incluidos:",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        mod.contentItems.forEach { item ->
                                            Text(
                                                text = "• $item",
                                                fontSize = 11.5.sp,
                                                lineHeight = 16.sp
                                            )
                                        }
                                        Text(
                                            text = "Método de uso paso a paso:",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = goldAccent,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                        mod.steps.forEach { step ->
                                            Text(
                                                text = step,
                                                fontSize = 11.5.sp,
                                                lineHeight = 16.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = GoldTextInk
                )
            ) {
                Text("Entendido")
            }
        }
    )
}
