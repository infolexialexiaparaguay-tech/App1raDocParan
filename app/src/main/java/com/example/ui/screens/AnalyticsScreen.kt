package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AlertEntity
import com.example.data.local.CaseEntity
import com.example.data.local.ClientEntity
import com.example.data.local.ContractAnalysisEntity
import com.example.data.local.DeadlineEntity
import com.example.data.local.DocumentEntity
import com.example.data.model.CaseStatus
import com.example.data.model.DocumentReviewStatus
import com.example.data.model.LegalField
import com.example.ui.components.InstitutionalPhotoBanner
import com.example.ui.components.LexiaCardBorder
import com.example.ui.components.LexiaPhotoSlot
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.GoldMutedInk
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.GoldTextInk
import com.example.ui.theme.LocalLexiaIsDark
import com.example.ui.theme.StatusAppeal
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusPendingBright
import com.example.ui.theme.StatusResolved
import com.example.ui.theme.StatusResolvedBright
import com.example.ui.theme.StatusUrgent
import com.example.ui.theme.StatusUrgentBright
import com.example.ui.theme.StatusWebOfficial

@Composable
private fun analyticsCaseStatusColor(status: CaseStatus, isDark: Boolean): Color = when (status) {
    CaseStatus.ABIERTO -> StatusWebOfficial
    CaseStatus.EN_TRAMITE -> if (isDark) StatusPendingBright else StatusPending
    CaseStatus.AUTOS_PARA_SENTENCIA -> if (isDark) GoldSoft else GoldMutedInk
    CaseStatus.APELACION -> StatusAppeal
    CaseStatus.PLAZO_URGENTE -> if (isDark) StatusUrgentBright else StatusUrgent
    CaseStatus.CONCLUIDO -> if (isDark) StatusResolvedBright else StatusResolved
}

@Composable
fun AnalyticsScreen(
    cases: List<CaseEntity>,
    clients: List<ClientEntity>,
    documents: List<DocumentEntity>,
    deadlines: List<DeadlineEntity>,
    alerts: List<AlertEntity>,
    contractAnalyses: List<ContractAnalysisEntity>,
    auditLogs: List<String>,
    onExportExcel: (android.content.Context) -> Unit,
    onExportPdf: (android.content.Context) -> Unit,
    onOpenLegalFramework: () -> Unit = {},
    onOpenUserGuide: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDark = LocalLexiaIsDark.current
    val goldAccent = if (isDark) GoldSoft else GoldMutedInk
    val resolvedColor = if (isDark) StatusResolvedBright else StatusResolved
    val pendingColor = if (isDark) StatusPendingBright else StatusPending
    val urgentColor = if (isDark) StatusUrgentBright else StatusUrgent

    val totalCases = cases.size
    val pendingDeadlines = deadlines.filter { !it.isCompleted }
    val fatalDeadlines = pendingDeadlines.filter { it.isFatal && it.businessDaysRemaining <= 3 }
    val completedDeadlines = deadlines.filter { it.isCompleted }
    val complianceRate = if (deadlines.isNotEmpty()) {
        (completedDeadlines.size * 100) / deadlines.size
    } else 100

    val totalHonorariosGs = clients.sumOf { it.honorariosGs }
    val approvedDocs = documents.count { it.estadoRevision == DocumentReviewStatus.REVISADO_APROBADO.name }
    val draftDocs = documents.count { it.estadoRevision == DocumentReviewStatus.BORRADOR_IA.name }
    val highRiskContracts = contractAnalyses.count { it.riesgoGeneral == "ALTO" }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Institutional Photographic Banner
        InstitutionalPhotoBanner(
            slot = LexiaPhotoSlot.ANALYTICS_JUSTICE,
            eyebrow = "Indicadores del estudio",
            title = "Analítica y BI Jurídico",
            subtitle = "Causas, CRM, contratos e integridad SHA-256",
            minHeight = 112.dp
        )

        // Summary Metric Grid (pure corporate stat cards, no photo clutter)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricCard(
                title = "Expedientes",
                value = "$totalCases",
                subtitle = "${clients.size} clientes CRM",
                icon = Icons.Default.Folder,
                tint = goldAccent,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "Términos Críticos",
                value = "${fatalDeadlines.size}",
                subtitle = "${alerts.size} alertas enviadas",
                icon = Icons.Default.Warning,
                tint = if (fatalDeadlines.isNotEmpty()) urgentColor else resolvedColor,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "Cumplimiento",
                value = "$complianceRate%",
                subtitle = "Términos atendidos",
                icon = Icons.Default.Gavel,
                tint = resolvedColor,
                modifier = Modifier.weight(1f)
            )
        }

        // BI Operativo y CRM
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = LexiaCardBorder(),
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Indicadores BI Operativos y Compliance",
                    fontFamily = CormorantGaramondFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp
                )
                BiRow("Honorarios / Cotizaciones CRM:", "Gs. $totalHonorariosGs")
                BiRow("Documentos Revisados / Aprobados:", "$approvedDocs (${draftDocs} borradores IA pendientes)")
                BiRow("Contratos Analizados con IA:", "${contractAnalyses.size} ($highRiskContracts riesgo ALTO)")
                BiRow("Alertas Judiciales Emitidas:", "${alerts.size} notificación(es)")
            }
        }

        // Export Actions Section (PDF & Excel)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = LexiaCardBorder(),
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Generación y Exportación de Informes",
                    fontFamily = CormorantGaramondFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Exporte en formato binario PDF real o Excel CSV (UTF-8).",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onExportExcel(context) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = GoldTextInk
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_excel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.TableChart,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Excel (CSV)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedButton(
                        onClick = { onExportPdf(context) },
                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = goldAccent),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_pdf_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PictureAsPdf,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Informe PDF", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Distribution by Legal Field (Fuero)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = LexiaCardBorder(),
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Distribución de Causas por Fuero",
                    fontFamily = CormorantGaramondFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(10.dp))

                LegalField.entries.forEach { field ->
                    val count = cases.count { it.legalField == field.name }
                    val ratio = if (totalCases > 0) count.toFloat() / totalCases else 0f

                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = field.displayName, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Text(text = "$count casos (${(ratio * 100).toInt()}%)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = GoldPrimary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        }

        // Distribution by Status
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = LexiaCardBorder(),
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Estado Procesal de Expedientes",
                    fontFamily = CormorantGaramondFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(10.dp))

                CaseStatus.entries.forEach { status ->
                    val count = cases.count { it.status == status.name }
                    val stColor = analyticsCaseStatusColor(status, isDark)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(stColor)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = status.label, fontSize = 12.sp)
                        }
                        Text(text = "$count", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Estado real de integraciones
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = LexiaCardBorder(),
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Estado Real de Servicios e Integraciones",
                    fontFamily = CormorantGaramondFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp
                )
                IntegrationStatusRow("Motor IA Gemini + RAG Jurídico", "Activo", resolvedColor)
                IntegrationStatusRow("Persistencia Local + Cloud Firestore", "Activo", resolvedColor)
                IntegrationStatusRow("Exportación PDF / DOCX / CSV", "Activo", resolvedColor)
                IntegrationStatusRow("Portal Judicial CSJ (Expediente Electrónico)", "Enlace directo CSJ", resolvedColor)
                IntegrationStatusRow("WhatsApp Business API", "Requiere API Meta", pendingColor)
                IntegrationStatusRow("Firma Electrónica Cualificada (Ley 4017/10)", "Requiere PSC habilitado", pendingColor)

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val portals = listOf(
                        "Portal CSJ" to "https://www.csj.gov.py/portal",
                        "Gestión CSJ" to "https://www.csj.gov.py/gestion/",
                        "Ingresos Judiciales" to "https://apps.csj.gov.py/ingresos-judiciales",
                        "Poder Judicial" to "https://www.pj.gov.py/"
                    )
                    portals.forEach { (label, url) ->
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                runCatching { context.startActivity(intent) }
                                    .onFailure {
                                        Toast.makeText(context, "Portal: $url", Toast.LENGTH_LONG).show()
                                    }
                            }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(label, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Guía Instructiva y Marco Legal Integral
        OutlinedButton(
            onClick = onOpenUserGuide,
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("open_user_guide_button")
        ) {
            Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, tint = goldAccent, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Guía Instructiva de Funciones y Uso (Manual)", fontSize = 12.sp, color = goldAccent)
        }

        OutlinedButton(
            onClick = onOpenLegalFramework,
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Policy, contentDescription = null, tint = goldAccent, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Ver Marco Legal Integral, Privacidad y Términos", fontSize = 12.sp, color = goldAccent)
        }

        // Real-Time Cybersecurity Audit Log
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = LexiaCardBorder(),
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = goldAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Registro de Auditoría Persistente",
                        fontFamily = CormorantGaramondFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                if (auditLogs.isEmpty()) {
                    Text(
                        text = "Sin eventos registrados todavía.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    auditLogs.take(8).forEach { log ->
                        Text(
                            text = "• $log",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun BiRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun IntegrationStatusRow(service: String, status: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(service, fontSize = 11.sp, modifier = Modifier.weight(1f))
        Surface(shape = RoundedCornerShape(4.dp), color = color.copy(alpha = 0.14f)) {
            Text(
                text = status,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = color,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = LexiaCardBorder(),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = tint.copy(alpha = 0.14f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier
                        .padding(6.dp)
                        .size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontFamily = CormorantGaramondFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 24.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
