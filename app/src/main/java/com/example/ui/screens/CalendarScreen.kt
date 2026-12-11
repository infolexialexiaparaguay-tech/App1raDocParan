package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AlertEntity
import com.example.data.local.CaseEntity
import com.example.data.local.DeadlineEntity
import com.example.data.model.JudicialEventType
import com.example.data.security.NotificationHelper
import com.example.ui.components.InstitutionalPhotoBanner
import com.example.ui.components.LexiaCardBorder
import com.example.ui.components.LexiaPhotoSlot
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.CreamHeadline
import com.example.ui.theme.GoldMutedInk
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.GoldTextInk
import com.example.ui.theme.LineGoldSoft
import com.example.ui.theme.LineWarm
import com.example.ui.theme.LocalLexiaIsDark
import com.example.ui.theme.Navy950
import com.example.ui.theme.StatusResolved
import com.example.ui.theme.StatusResolvedBright
import com.example.ui.theme.StatusUrgent
import com.example.ui.theme.StatusUrgentBright
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CalendarScreen(
    deadlines: List<DeadlineEntity>,
    cases: List<CaseEntity>,
    alerts: List<AlertEntity>,
    showNewDeadlineDialog: Boolean,
    onOpenNewDeadlineDialog: () -> Unit,
    onCloseNewDeadlineDialog: () -> Unit,
    onCreateDeadline: (
        caseId: String,
        caseTitle: String,
        title: String,
        description: String,
        eventType: JudicialEventType,
        businessDays: Int,
        isFatal: Boolean,
        reminderDaysBefore: Int,
        reminderHour: Int
    ) -> Unit,
    onDispatchPendingAlerts: () -> Unit,
    onToggleDeadline: (DeadlineEntity) -> Unit,
    onDeleteDeadline: (DeadlineEntity) -> Unit,
    isReadOnly: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDark = LocalLexiaIsDark.current
    val goldAccent = if (isDark) GoldSoft else GoldMutedInk
    val urgentColor = if (isDark) StatusUrgentBright else StatusUrgent
    val borderColor = if (isDark) LineGoldSoft else LineWarm

    var hasNotifPermission by remember { mutableStateOf(NotificationHelper.hasNotificationPermission(context)) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        if (granted) {
            onDispatchPendingAlerts()
        }
    }

    val pendingDeadlines = deadlines.filter { !it.isCompleted }
    val completedDeadlines = deadlines.filter { it.isCompleted }
    val urgentDeadlines = pendingDeadlines.filter { it.businessDaysRemaining <= 3 }

    Scaffold(
        floatingActionButton = {
            if (!isReadOnly) {
                FloatingActionButton(
                    onClick = onOpenNewDeadlineDialog,
                    containerColor = GoldPrimary,
                    contentColor = GoldTextInk,
                    modifier = Modifier.testTag("add_deadline_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agendar Plazo")
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Institutional photographic header + disclaimer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InstitutionalPhotoBanner(
                    slot = LexiaPhotoSlot.CALENDAR_HALL,
                    eyebrow = "Control procesal · Art. 145 C.P.C.",
                    title = "Agenda de Plazos y Audiencias",
                    subtitle = "Vencimientos vinculados al expediente",
                    minHeight = 108.dp,
                    trailingAction = {
                        OutlinedButton(
                            onClick = {
                                if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onDispatchPendingAlerts()
                                }
                            },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Navy950.copy(alpha = 0.72f),
                                contentColor = CreamHeadline
                            ),
                            border = BorderStroke(1.dp, GoldSoft.copy(alpha = 0.55f)),
                            modifier = Modifier.testTag("dispatch_alerts_button")
                        ) {
                            Icon(
                                Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = GoldSoft,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (hasNotifPermission) "Alertar (${alerts.size})" else "Activar Avisos",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Registro manual vinculado al expediente (Art. 145 C.P.C.). El cómputo final de plazos procesales y feriados judiciales requiere validación profesional.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 15.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            if (urgentDeadlines.isNotEmpty()) {
                Surface(
                    color = urgentColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, urgentColor.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = urgentColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Alerta de Términos Críticos",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = urgentColor
                            )
                            Text(
                                text = "Tiene ${urgentDeadlines.size} evento(s) con vencimiento en 3 días hábiles o menos.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = "Eventos y Plazos Activos (${pendingDeadlines.size})",
                        fontFamily = CormorantGaramondFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = goldAccent,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                if (pendingDeadlines.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = LexiaCardBorder(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No hay audiencias ni plazos agendados. Pulse '+' para registrar un evento vinculado a su expediente.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                } else {
                    items(pendingDeadlines, key = { it.id }) { deadline ->
                        DeadlineCard(
                            deadline = deadline,
                            isReadOnly = isReadOnly,
                            onToggle = { onToggleDeadline(deadline) },
                            onDelete = { onDeleteDeadline(deadline) }
                        )
                    }
                }

                if (completedDeadlines.isNotEmpty()) {
                    item {
                        Text(
                            text = "Plazos Cumplidos (${completedDeadlines.size})",
                            fontFamily = CormorantGaramondFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }

                    items(completedDeadlines, key = { it.id }) { deadline ->
                        DeadlineCard(
                            deadline = deadline,
                            isReadOnly = isReadOnly,
                            onToggle = { onToggleDeadline(deadline) },
                            onDelete = { onDeleteDeadline(deadline) }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }

    if (showNewDeadlineDialog) {
        NewDeadlineDialog(
            cases = cases,
            onDismiss = onCloseNewDeadlineDialog,
            onConfirm = onCreateDeadline
        )
    }
}

@Composable
fun DeadlineCard(
    deadline: DeadlineEntity,
    isReadOnly: Boolean = false,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val isDark = LocalLexiaIsDark.current
    val goldAccent = if (isDark) GoldSoft else GoldMutedInk
    val urgentColor = if (isDark) StatusUrgentBright else StatusUrgent
    val resolvedColor = if (isDark) StatusResolvedBright else StatusResolved

    val isUrgent = !deadline.isCompleted && deadline.businessDaysRemaining <= 3
    val dueDate = Date(deadline.dueDateMillis)
    val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(dueDate)
    val dayStr = SimpleDateFormat("dd", Locale.getDefault()).format(dueDate)
    val monthStr = SimpleDateFormat("MMM", Locale("es", "PY")).format(dueDate).replace(".", "").uppercase()
    val typeEnum = runCatching { JudicialEventType.valueOf(deadline.eventType) }.getOrDefault(JudicialEventType.PLAZO_PROCESAL)

    val cardBg = when {
        deadline.isCompleted -> MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
        isUrgent -> urgentColor.copy(alpha = if (isDark) 0.14f else 0.08f)
        else -> MaterialTheme.colorScheme.surface
    }
    val cardBorder = if (isUrgent) {
        BorderStroke(1.dp, urgentColor.copy(alpha = 0.45f))
    } else {
        LexiaCardBorder()
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = cardBorder,
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (deadline.isCompleted) 0.dp else 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Mockup-inspired .ag-date column
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isUrgent) urgentColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, if (isUrgent) urgentColor.copy(alpha = 0.4f) else goldAccent.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier
                        .width(46.dp)
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = dayStr,
                        fontFamily = CormorantGaramondFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        lineHeight = 20.sp,
                        color = if (isUrgent) urgentColor else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = monthStr,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = if (isUrgent) urgentColor else goldAccent
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${typeEnum.label}: ${deadline.title}",
                        fontFamily = CormorantGaramondFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 17.sp,
                        lineHeight = 20.sp,
                        color = if (deadline.isCompleted)
                            MaterialTheme.colorScheme.onSurfaceVariant
                        else
                            MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    if (!deadline.isCompleted) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isUrgent) urgentColor else GoldPrimary.copy(alpha = 0.18f),
                            border = if (isUrgent) null else BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = "${deadline.businessDaysRemaining} d. háb.",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isUrgent) Color.White else goldAccent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Text(
                    text = "Causa: ${deadline.caseTitle}",
                    fontSize = 11.sp,
                    color = goldAccent,
                    fontWeight = FontWeight.SemiBold
                )

                if (deadline.description.isNotBlank()) {
                    Text(
                        text = deadline.description,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Alarm,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = if (isUrgent) urgentColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Vence: $dateStr (${deadline.reminderHour}:00h) • Aviso ${deadline.reminderDaysBefore}d antes" +
                            if (deadline.alertSent) " • Notificado" else "",
                        fontSize = 10.sp,
                        color = if (isUrgent) urgentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (isUrgent) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }

            if (!isReadOnly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = onToggle, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = if (deadline.isCompleted)
                                Icons.Default.CheckCircle
                            else
                                Icons.Default.RadioButtonUnchecked,
                            contentDescription = "Marcar Cumplido",
                            tint = if (deadline.isCompleted)
                                resolvedColor
                            else if (isUrgent)
                                urgentColor
                            else
                                goldAccent
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NewDeadlineDialog(
    cases: List<CaseEntity>,
    onDismiss: () -> Unit,
    onConfirm: (
        caseId: String,
        caseTitle: String,
        title: String,
        description: String,
        eventType: JudicialEventType,
        businessDays: Int,
        isFatal: Boolean,
        reminderDaysBefore: Int,
        reminderHour: Int
    ) -> Unit
) {
    var selectedCaseId by remember { mutableStateOf(cases.firstOrNull()?.id ?: "") }
    var caseTitle by remember { mutableStateOf(cases.firstOrNull()?.title ?: "") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(JudicialEventType.AUDIENCIA) }
    var businessDaysText by remember { mutableStateOf("5") }
    var reminderDays by remember { mutableIntStateOf(2) }
    var reminderHourText by remember { mutableStateOf("9") }
    var isFatal by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Agendar Actuación / Plazo Judicial",
                fontFamily = CormorantGaramondFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Tipo de Evento:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    JudicialEventType.entries.forEach { t ->
                        FilterChip(
                            selected = selectedType == t,
                            onClick = { selectedType = t },
                            label = { Text(t.label, fontSize = 10.sp) }
                        )
                    }
                }

                if (cases.isNotEmpty()) {
                    Text("Vincular Expediente:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        cases.forEach { c ->
                            FilterChip(
                                selected = selectedCaseId == c.id,
                                onClick = {
                                    selectedCaseId = c.id
                                    caseTitle = "${c.caseNumber} - ${c.title}"
                                },
                                label = { Text(c.caseNumber, fontSize = 10.sp) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Actuación / Audiencia *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = caseTitle,
                    onValueChange = { caseTitle = it },
                    label = { Text("Carátula o N° de Causa") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = businessDaysText,
                        onValueChange = { businessDaysText = it.filter { c -> c.isDigit() } },
                        label = { Text("Días Hábiles *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = reminderHourText,
                        onValueChange = { reminderHourText = it.filter { c -> c.isDigit() } },
                        label = { Text("Hora (0-23)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Anticipación de Alerta:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0, 1, 2, 3, 5).forEach { daysBefore ->
                        FilterChip(
                            selected = reminderDays == daysBefore,
                            onClick = { reminderDays = daysBefore },
                            label = { Text("${daysBefore}d antes", fontSize = 10.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Fundamento o Instrucciones") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Plazo Fatal / Perentorio", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Requiere validación profesional (Art. 145 CPC)", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = isFatal, onCheckedChange = { isFatal = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val days = businessDaysText.toIntOrNull() ?: 5
                    val hour = reminderHourText.toIntOrNull()?.coerceIn(0, 23) ?: 9
                    if (title.isNotBlank()) {
                        onConfirm(
                            selectedCaseId.ifBlank { "general" },
                            caseTitle,
                            title,
                            description,
                            selectedType,
                            days,
                            isFatal,
                            reminderDays,
                            hour
                        )
                    }
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = GoldTextInk
                )
            ) {
                Text("Agendar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
