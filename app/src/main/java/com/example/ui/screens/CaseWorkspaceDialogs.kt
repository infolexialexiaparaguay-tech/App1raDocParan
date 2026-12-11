package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DriveFileMove
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CaseEntity
import com.example.data.local.ClientEntity
import com.example.data.local.ContractAnalysisEntity
import com.example.data.local.ContractFindingEntity
import com.example.data.local.DocumentEntity
import com.example.data.local.TemplateEntity
import com.example.data.model.ClientType
import com.example.data.model.CrmStatus
import com.example.data.model.RiskLevel
import com.example.ui.components.LexiaCardBorder
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.GoldMutedInk
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.GoldTextInk
import com.example.ui.theme.LocalLexiaIsDark
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusPendingBright
import com.example.ui.theme.StatusResolved
import com.example.ui.theme.StatusResolvedBright
import com.example.ui.theme.StatusUrgent
import com.example.ui.theme.StatusUrgentBright

@Composable
private fun harmonizedRiskColor(level: RiskLevel, isDark: Boolean): Color = when (level) {
    RiskLevel.ALTO -> if (isDark) StatusUrgentBright else StatusUrgent
    RiskLevel.MEDIO -> if (isDark) StatusPendingBright else StatusPending
    RiskLevel.BAJO -> if (isDark) StatusResolvedBright else StatusResolved
}

@Composable
fun ClientsCrmDialog(
    clients: List<ClientEntity>,
    onDismiss: () -> Unit,
    onSaveClient: (
        id: String?,
        nombre: String,
        apellido: String,
        documento: String,
        telefono: String,
        email: String,
        direccion: String,
        tipoCliente: String,
        honorariosGs: Long,
        estadoCrm: String
    ) -> Unit,
    onDeleteClient: (ClientEntity) -> Unit,
    isReadOnly: Boolean = false
) {
    val isDark = LocalLexiaIsDark.current
    val goldAccent = if (isDark) GoldSoft else GoldMutedInk
    val urgentColor = if (isDark) StatusUrgentBright else StatusUrgent

    var editingClient by remember { mutableStateOf<ClientEntity?>(null) }
    var showForm by remember { mutableStateOf(false) }

    var nombre by remember { mutableStateOf("") }
    var apellido by remember { mutableStateOf("") }
    var documento by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    var honorariosText by remember { mutableStateOf("0") }
    var tipoCliente by remember { mutableStateOf(ClientType.PERSONA_FISICA) }
    var estadoCrm by remember { mutableStateOf(CrmStatus.ACTIVO) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Clientes & CRM Jurídico",
                    fontFamily = CormorantGaramondFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp
                )
                if (!isReadOnly) {
                    TextButton(
                        onClick = {
                            editingClient = null
                            nombre = ""; apellido = ""; documento = ""; telefono = ""
                            email = ""; direccion = ""; honorariosText = "0"
                            tipoCliente = ClientType.PERSONA_FISICA
                            estadoCrm = CrmStatus.ACTIVO
                            showForm = !showForm
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = goldAccent)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text(if (showForm) "Ver Lista" else "Nuevo")
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (showForm && !isReadOnly) {
                    OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre / Razón Social *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = apellido, onValueChange = { apellido = it }, label = { Text("Apellido / Tipo Societario *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = documento, onValueChange = { documento = it }, label = { Text("C.I. o R.U.C. *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = telefono, onValueChange = { telefono = it }, label = { Text("Teléfono / WhatsApp") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Correo electrónico") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = direccion, onValueChange = { direccion = it }, label = { Text("Dirección") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = honorariosText, onValueChange = { honorariosText = it.filter { ch -> ch.isDigit() } }, label = { Text("Cotización / Honorarios (Gs.)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                    Text("Tipo de Cliente:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ClientType.entries.forEach { t ->
                            FilterChip(selected = tipoCliente == t, onClick = { tipoCliente = t }, label = { Text(t.label, fontSize = 11.sp) })
                        }
                    }

                    Text("Estado CRM:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CrmStatus.entries.forEach { st ->
                            FilterChip(selected = estadoCrm == st, onClick = { estadoCrm = st }, label = { Text(st.label, fontSize = 10.sp) })
                        }
                    }

                    Button(
                        onClick = {
                            onSaveClient(
                                editingClient?.id,
                                nombre,
                                apellido,
                                documento,
                                telefono,
                                email,
                                direccion,
                                tipoCliente.name,
                                honorariosText.toLongOrNull() ?: 0L,
                                estadoCrm.name
                            )
                            showForm = false
                        },
                        enabled = nombre.isNotBlank() && documento.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = GoldTextInk
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (editingClient == null) "Guardar Cliente" else "Actualizar Cliente")
                    }
                } else if (clients.isEmpty()) {
                    Text(
                        text = if (isReadOnly) "No hay clientes registrados." else "No hay clientes registrados. Pulse '+ Nuevo' para crear el primer cliente.",
                        fontSize = 12.sp
                    )
                } else {
                    clients.forEach { c ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                            border = LexiaCardBorder(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (!isReadOnly) {
                                        Modifier.clickable {
                                            editingClient = c
                                            nombre = c.nombre
                                            apellido = c.apellido
                                            documento = c.documento
                                            telefono = c.telefono
                                            email = c.email
                                            direccion = c.direccion
                                            honorariosText = c.honorariosGs.toString()
                                            tipoCliente = runCatching { ClientType.valueOf(c.tipoCliente) }.getOrDefault(ClientType.PERSONA_FISICA)
                                            estadoCrm = runCatching { CrmStatus.valueOf(c.estadoCrm) }.getOrDefault(CrmStatus.ACTIVO)
                                            showForm = true
                                        }
                                    } else Modifier
                                )
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${c.nombre} ${c.apellido}".trim(), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Doc: ${c.documento} • CRM: ${c.estadoCrm}", fontSize = 11.sp, color = goldAccent)
                                    if (c.honorariosGs > 0L) {
                                        Text("Honorarios: Gs. ${c.honorariosGs}", fontSize = 11.sp)
                                    }
                                }
                                if (!isReadOnly) {
                                    IconButton(onClick = { onDeleteClient(c) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Eliminar cliente", tint = urgentColor, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        }
    )
}

@Composable
fun TemplateGeneratorDialog(
    caseEntity: CaseEntity,
    templates: List<TemplateEntity>,
    onDismiss: () -> Unit,
    onGenerate: (
        template: TemplateEntity,
        variables: Map<String, String>,
        customName: String,
        useAiRefinement: Boolean
    ) -> Unit
) {
    var selectedTemplate by remember(templates) { mutableStateOf(templates.firstOrNull()) }
    var customName by remember { mutableStateOf("") }
    var useAi by remember { mutableStateOf(true) }
    val variableValues = remember { mutableStateMapOf<String, String>() }

    // Pre-populate known case fields when dialog opens or template changes
    val currentTpl = selectedTemplate
    val varList = remember(currentTpl?.id) {
        currentTpl?.variablesCsv?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() }.orEmpty()
    }
    LaunchedEffect(currentTpl?.id, caseEntity.id) {
        if (currentTpl != null) {
            variableValues["CLIENTE"] = variableValues["CLIENTE"].takeUnless { it.isNullOrBlank() } ?: caseEntity.clientName
            variableValues["DEMANDADO"] = variableValues["DEMANDADO"].takeUnless { it.isNullOrBlank() } ?: caseEntity.counterpartyName
            variableValues["JUZGADO"] = variableValues["JUZGADO"].takeUnless { it.isNullOrBlank() } ?: caseEntity.court
            variableValues["CARATULA"] = variableValues["CARATULA"].takeUnless { it.isNullOrBlank() } ?: caseEntity.title
            variableValues["EXPEDIENTE_NRO"] = variableValues["EXPEDIENTE_NRO"].takeUnless { it.isNullOrBlank() } ?: caseEntity.caseNumber
            variableValues["CIUDAD"] = variableValues["CIUDAD"].takeUnless { it.isNullOrBlank() } ?: "Asunción"
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Generar Documento desde Plantilla",
                fontFamily = CormorantGaramondFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 19.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (templates.isEmpty()) {
                    Text("Cargando plantillas jurídicas...", fontSize = 12.sp)
                } else {
                    Text("Seleccione plantilla:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    templates.forEach { tpl ->
                        FilterChip(
                            selected = currentTpl?.id == tpl.id,
                            onClick = {
                                selectedTemplate = tpl
                                variableValues.clear()
                                variableValues["CLIENTE"] = caseEntity.clientName
                                variableValues["DEMANDADO"] = caseEntity.counterpartyName
                                variableValues["JUZGADO"] = caseEntity.court
                                variableValues["CARATULA"] = caseEntity.title
                                variableValues["EXPEDIENTE_NRO"] = caseEntity.caseNumber
                                variableValues["CIUDAD"] = "Asunción"
                            },
                            label = { Text(tpl.nombre, fontSize = 11.sp, maxLines = 1) }
                        )
                    }

                    OutlinedTextField(
                        value = customName,
                        onValueChange = { customName = it },
                        label = { Text("Nombre del documento resultante") },
                        placeholder = { Text(currentTpl?.nombre ?: "Escrito procesal") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Asistencia IA (Gemini)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("Pulir redacción forense paraguaya antes de revisión", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = useAi, onCheckedChange = { useAi = it })
                    }

                    Text("Variables de la plantilla:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    varList.forEach { key ->
                        OutlinedTextField(
                            value = variableValues[key] ?: "",
                            onValueChange = { variableValues[key] = it },
                            label = { Text(key) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (currentTpl != null) {
                        onGenerate(currentTpl, variableValues.toMap(), customName, useAi)
                        onDismiss()
                    }
                },
                enabled = currentTpl != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = GoldTextInk
                )
            ) {
                Text("Generar Borrador")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
fun DocumentEditorVersionDialog(
    document: DocumentEntity,
    allCaseDocuments: List<DocumentEntity>,
    onDismiss: () -> Unit,
    onSaveNewVersion: (DocumentEntity, String) -> Unit,
    onRestoreVersion: (DocumentEntity, Int) -> Unit,
    onApprove: (DocumentEntity) -> Unit,
    onExportPdf: (DocumentEntity) -> Unit,
    onExportDocx: (DocumentEntity) -> Unit,
    isReadOnly: Boolean = false
) {
    val isDark = LocalLexiaIsDark.current
    val resolvedColor = if (isDark) StatusResolvedBright else StatusResolved
    val urgentColor = if (isDark) StatusUrgentBright else StatusUrgent

    var editedContent by remember(document.id) { mutableStateOf(document.contenido) }
    var compareWithDoc by remember { mutableStateOf<DocumentEntity?>(null) }

    val relatedVersions = remember(allCaseDocuments, document) {
        val rootId = document.parentDocId.ifBlank { document.id }
        allCaseDocuments.filter {
            it.id == rootId || it.parentDocId == rootId || it.nombre == document.nombre
        }.sortedByDescending { it.version }
    }
    val maxVersion = relatedVersions.maxOfOrNull { it.version } ?: document.version

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    "${document.nombre} (v${document.version})",
                    fontFamily = CormorantGaramondFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 19.sp
                )
                Text("Estado: ${document.estadoRevision} • SHA-256: ${document.sha256Hash.take(12)}...", fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = { onExportPdf(document) }, modifier = Modifier.weight(1f)) {
                        Text("PDF", fontSize = 11.sp)
                    }
                    OutlinedButton(onClick = { onExportDocx(document) }, modifier = Modifier.weight(1f)) {
                        Text("DOCX", fontSize = 11.sp)
                    }
                    if (!isReadOnly && document.estadoRevision != "REVISADO_APROBADO") {
                        Button(
                            onClick = { onApprove(document) },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = GoldTextInk),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Aprobar", fontSize = 11.sp)
                        }
                    }
                }

                OutlinedTextField(
                    value = editedContent,
                    onValueChange = { if (!isReadOnly) editedContent = it },
                    readOnly = isReadOnly,
                    label = { Text(if (isReadOnly) "Contenido del documento (solo lectura)" else "Contenido editable (para revisión profesional)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )

                if (!isReadOnly) {
                    Button(
                        onClick = {
                            onSaveNewVersion(document, editedContent)
                            onDismiss()
                        },
                        enabled = editedContent.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = GoldTextInk),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Guardar como Nueva Versión (v${document.version + 1})")
                    }
                }

                if (relatedVersions.size > 1) {
                    Text("Historial y Comparación de Versiones:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    relatedVersions.forEach { ver ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                            border = LexiaCardBorder(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("v${ver.version} • ${ver.estadoRevision}", fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                                    Text("${ver.contenido.length} caracteres", fontSize = 10.sp)
                                }
                                IconButton(onClick = { compareWithDoc = if (compareWithDoc?.id == ver.id) null else ver }) {
                                    Icon(Icons.Default.CompareArrows, contentDescription = "Comparar", modifier = Modifier.size(18.dp))
                                }
                                if (!isReadOnly && ver.id != document.id) {
                                    IconButton(onClick = {
                                        onRestoreVersion(ver, maxVersion)
                                        onDismiss()
                                    }) {
                                        Icon(Icons.Default.Restore, contentDescription = "Restaurar", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                compareWithDoc?.let { other ->
                    val currentLines = editedContent.lines().toSet()
                    val otherLines = other.contenido.lines().toSet()
                    val added = (currentLines - otherLines).take(5)
                    val removed = (otherLines - currentLines).take(5)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = LexiaCardBorder(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text("Comparación v${document.version} vs v${other.version}:", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            added.forEach { line ->
                                if (line.isNotBlank()) Text("+ $line", fontSize = 10.sp, color = resolvedColor)
                            }
                            removed.forEach { line ->
                                if (line.isNotBlank()) Text("- $line", fontSize = 10.sp, color = urgentColor)
                            }
                            if (added.isEmpty() && removed.isEmpty()) {
                                Text("Sin diferencias de texto entre ambas versiones.", fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        }
    )
}

@Composable
fun ContractAnalysisDialog(
    initialTitle: String,
    initialText: String,
    existingAnalyses: List<ContractAnalysisEntity>,
    selectedFindings: List<ContractFindingEntity>,
    isAnalyzing: Boolean,
    onSelectAnalysis: (String) -> Unit,
    onRunAnalysis: (docName: String, text: String) -> Unit,
    onMarkReviewed: (ContractAnalysisEntity) -> Unit,
    onDismiss: () -> Unit,
    onAnalyzeContractUri: ((Uri) -> Unit)? = null,
    selectedAnalysisId: String? = null,
    isReadOnly: Boolean = false
) {
    val isDark = LocalLexiaIsDark.current
    val resolvedColor = if (isDark) StatusResolvedBright else StatusResolved

    var docName by remember { mutableStateOf(initialTitle) }
    var contractText by remember { mutableStateOf(initialText) }
    val activeAnalysisId = selectedAnalysisId?.takeIf { id -> existingAnalyses.any { it.id == id } }
        ?: existingAnalyses.firstOrNull()?.id

    LaunchedEffect(existingAnalyses, selectedAnalysisId) {
        val targetId = activeAnalysisId
        if (targetId != null && targetId != selectedAnalysisId) {
            onSelectAnalysis(targetId)
        }
    }

    val contractPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            onAnalyzeContractUri?.invoke(uri)
        }
    }

    val activeAnalysis = existingAnalyses.firstOrNull { it.id == activeAnalysisId }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Análisis Contractual con IA (HU-009 / HU-010)",
                fontFamily = CormorantGaramondFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 19.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isReadOnly) {
                    if (onAnalyzeContractUri != null) {
                        OutlinedButton(
                            onClick = {
                                contractPicker.launch(
                                    arrayOf(
                                        "application/pdf",
                                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                        "text/*"
                                    )
                                )
                            },
                            enabled = !isAnalyzing,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isAnalyzing) "Procesando archivo contractual..." else "Subir Contrato (PDF / DOCX / TXT)",
                                fontSize = 12.sp
                            )
                        }
                    }
                    OutlinedTextField(
                        value = docName,
                        onValueChange = { docName = it },
                        label = { Text("Nombre del contrato") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = contractText,
                        onValueChange = { contractText = it },
                        label = { Text("Texto del contrato a analizar *") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                    )
                    Button(
                        onClick = { onRunAnalysis(docName.ifBlank { "Contrato" }, contractText) },
                        enabled = contractText.isNotBlank() && !isAnalyzing,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = GoldTextInk),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isAnalyzing) "Analizando cláusulas..." else "Ejecutar Análisis de Riesgos")
                    }
                }

                if (existingAnalyses.isNotEmpty()) {
                    Text("Reportes Generados:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    existingAnalyses.forEach { a ->
                        FilterChip(
                            selected = activeAnalysisId == a.id,
                            onClick = { onSelectAnalysis(a.id) },
                            label = { Text("${a.nombreDocumento} (${a.riesgoGeneral})", fontSize = 11.sp, maxLines = 1) }
                        )
                    }
                } else if (isReadOnly) {
                    Text("No hay análisis contractuales registrados todavía.", fontSize = 12.sp)
                }

                activeAnalysis?.let { analysis ->
                    val riskEnum = runCatching { RiskLevel.valueOf(analysis.riesgoGeneral) }.getOrDefault(RiskLevel.MEDIO)
                    val riskTint = harmonizedRiskColor(riskEnum, isDark)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = riskTint.copy(alpha = 0.12f)),
                        border = LexiaCardBorder(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = riskTint, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Riesgo General: ${riskEnum.label}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = riskTint)
                            }
                            Text(analysis.resumen, fontSize = 12.sp)
                            Text("Recomendaciones: ${analysis.recomendaciones}", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            if (!analysis.revisadoPorAbogado && !isReadOnly) {
                                OutlinedButton(onClick = { onMarkReviewed(analysis) }, modifier = Modifier.fillMaxWidth()) {
                                    Text("Marcar como Revisado por Abogado", fontSize = 11.sp)
                                }
                            } else if (analysis.revisadoPorAbogado) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = resolvedColor, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Revisado y aprobado por profesional", fontSize = 11.sp, color = resolvedColor, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    selectedFindings.forEach { finding ->
                        val fRisk = runCatching { RiskLevel.valueOf(finding.nivelRiesgo) }.getOrDefault(RiskLevel.MEDIO)
                        val fRiskTint = harmonizedRiskColor(fRisk, isDark)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = fRiskTint.copy(alpha = 0.10f),
                            border = LexiaCardBorder(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text("[${finding.nivelRiesgo}] ${finding.tipo}", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = fRiskTint)
                                if (finding.clausulaFragmento.isNotBlank()) {
                                    Text("\"${finding.clausulaFragmento}\"", fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                }
                                Text(finding.descripcion, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        }
    )
}

@Composable
fun GeneralDraftsDialog(
    drafts: List<DocumentEntity>,
    cases: List<CaseEntity>,
    isReadOnly: Boolean = false,
    onDismiss: () -> Unit,
    onSaveNewVersion: (DocumentEntity, String) -> Unit,
    onRestoreVersion: (DocumentEntity, Int) -> Unit,
    onApprove: (DocumentEntity) -> Unit,
    onDelete: (DocumentEntity) -> Unit,
    onAssignToCase: (DocumentEntity, CaseEntity) -> Unit,
    onExportPdf: (DocumentEntity) -> Unit,
    onExportDocx: (DocumentEntity) -> Unit
) {
    val isDark = LocalLexiaIsDark.current
    val goldAccent = if (isDark) GoldSoft else GoldMutedInk
    val urgentColor = if (isDark) StatusUrgentBright else StatusUrgent
    var editingDoc by remember { mutableStateOf<DocumentEntity?>(null) }
    var assigningDoc by remember { mutableStateOf<DocumentEntity?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Borradores IA Generales (${drafts.size})",
                fontFamily = CormorantGaramondFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (drafts.isEmpty()) {
                    Text(
                        text = "No hay borradores generales pendientes. Desde cualquier respuesta del Asistente IA pulse 'Guardar Borrador' para redactar y exportar escritos.",
                        fontSize = 12.sp
                    )
                } else {
                    drafts.forEach { doc ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                            border = LexiaCardBorder(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${doc.nombre} (v${doc.version})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(
                                    text = "Estado: ${doc.estadoRevision} • ${doc.contenido.take(90).replace("\n", " ")}...",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(onClick = { editingDoc = doc }) {
                                        Text(if (isReadOnly) "Ver / Versiones" else "Editar / Versiones", fontSize = 11.sp)
                                    }
                                    TextButton(onClick = { onExportPdf(doc) }) { Text("PDF", fontSize = 11.sp) }
                                    TextButton(onClick = { onExportDocx(doc) }) { Text("DOCX", fontSize = 11.sp) }
                                    if (!isReadOnly && cases.isNotEmpty()) {
                                        TextButton(onClick = { assigningDoc = doc }) {
                                            Icon(Icons.Default.DriveFileMove, contentDescription = null, tint = goldAccent, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text("Vincular", fontSize = 11.sp)
                                        }
                                    }
                                    if (!isReadOnly) {
                                        IconButton(onClick = { onDelete(doc) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Eliminar borrador", tint = urgentColor, modifier = Modifier.size(16.dp))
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
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        }
    )

    editingDoc?.let { doc ->
        DocumentEditorVersionDialog(
            document = doc,
            allCaseDocuments = drafts,
            isReadOnly = isReadOnly,
            onDismiss = { editingDoc = null },
            onSaveNewVersion = onSaveNewVersion,
            onRestoreVersion = onRestoreVersion,
            onApprove = {
                onApprove(it)
                editingDoc = null
            },
            onExportPdf = onExportPdf,
            onExportDocx = onExportDocx
        )
    }

    assigningDoc?.let { doc ->
        AlertDialog(
            onDismissRequest = { assigningDoc = null },
            title = { Text("Vincular Borrador a Expediente", fontFamily = CormorantGaramondFamily, fontWeight = FontWeight.SemiBold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    cases.forEach { target ->
                        OutlinedButton(
                            onClick = {
                                onAssignToCase(doc, target)
                                assigningDoc = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("${target.caseNumber} · ${target.title}", fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { assigningDoc = null }) { Text("Cancelar") }
            }
        )
    }
}
