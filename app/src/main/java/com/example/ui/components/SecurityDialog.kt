package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PlatformRole
import com.example.data.security.SecurityManager
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.LocalLexiaIsDark
import com.example.ui.theme.StatusResolved
import com.example.ui.theme.StatusResolvedBright
import com.example.ui.theme.StatusUrgent
import com.example.ui.theme.StatusUrgentBright

@Composable
fun SecurityDialog(
    userEmail: String,
    userName: String,
    currentRole: PlatformRole,
    isVaultUnlocked: Boolean,
    onSelectRole: (PlatformRole) -> Unit,
    onDismiss: () -> Unit,
    onUnlockWithPin: (String) -> Boolean,
    onLockVault: () -> Unit,
    onSignOut: () -> Unit,
    onChangeVaultPin: ((currentPin: String, newPin: String) -> Boolean)? = null,
    onOpenLegalFramework: () -> Unit = {},
    onMfaValidated: (Boolean) -> Unit = {},
    onOpenUserGuide: () -> Unit = {}
) {
    val isDark = LocalLexiaIsDark.current
    val okTint = if (isDark) StatusResolvedBright else StatusResolved
    val errTint = if (isDark) StatusUrgentBright else StatusUrgent

    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    var showChangePin by remember { mutableStateOf(false) }
    var currentPinInput by remember { mutableStateOf("") }
    var newPinInput by remember { mutableStateOf("") }
    var pinChangeMessage by remember { mutableStateOf<String?>(null) }

    var testMfaInput by remember { mutableStateOf("") }
    var mfaVerifiedMessage by remember { mutableStateOf<String?>(null) }
    var currentTotpCode by remember { mutableStateOf(SecurityManager.generateMfaCode()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Seguridad, Roles & Cuenta",
                        fontFamily = CormorantGaramondFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Cerrar")
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Authenticated Google User & Role Card
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = LexiaCardBorder(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(userName.ifBlank { "Usuario Verificado" }, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Text(userEmail, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Rol RBAC: ${currentRole.label} — ${currentRole.permissionsSummary}", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }

                // RBAC Role Selector (Sec. 10.1 & Portal del Cliente)
                Text("Control de Acceso por Rol (Vista / Permisos):", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PlatformRole.entries.forEach { role ->
                        FilterChip(
                            selected = currentRole == role,
                            onClick = { onSelectRole(role) },
                            label = { Text(role.label, fontSize = 11.sp) }
                        )
                    }
                }

                // Vault Status Card (theme-aware)
                val vaultAccent = if (isVaultUnlocked) okTint else errTint
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = vaultAccent.copy(alpha = if (isDark) 0.16f else 0.10f)
                    ),
                    border = BorderStroke(1.dp, vaultAccent.copy(alpha = 0.42f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isVaultUnlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                            contentDescription = null,
                            tint = vaultAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isVaultUnlocked) "Bóveda Judicial: DESBLOQUEADA" else "Bóveda Judicial: BLOQUEADA",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = vaultAccent
                            )
                            Text(
                                text = if (isVaultUnlocked) "Acceso seguro a expedientes y documentos." else "Ingrese su PIN para consultar actuaciones.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (!isVaultUnlocked) {
                    Column {
                        Text("Desbloquear con PIN de Seguridad:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = pinInput,
                                onValueChange = {
                                    if (it.length <= 6) {
                                        pinInput = it
                                        pinError = false
                                    }
                                },
                                placeholder = { Text("PIN (Inicial: 1234)") },
                                singleLine = true,
                                isError = pinError,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(onClick = {
                                val success = onUnlockWithPin(pinInput)
                                if (!success) pinError = true else pinInput = ""
                            }) {
                                Text("Acceder")
                            }
                        }
                        if (pinError) {
                            Text("PIN incorrecto.", fontSize = 11.sp, color = errTint)
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = onLockVault,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = errTint),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Bloquear Bóveda Ahora")
                        }
                        if (onChangeVaultPin != null) {
                            OutlinedButton(
                                onClick = {
                                    showChangePin = !showChangePin
                                    pinChangeMessage = null
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (showChangePin) "Ocultar Cambio de PIN" else "Cambiar PIN de Bóveda")
                            }
                            if (showChangePin) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    border = LexiaCardBorder(),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = currentPinInput,
                                            onValueChange = { if (it.length <= 6) currentPinInput = it },
                                            label = { Text("PIN actual") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        OutlinedTextField(
                                            value = newPinInput,
                                            onValueChange = { if (it.length <= 6) newPinInput = it },
                                            label = { Text("Nuevo PIN (4 a 6 dígitos)") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Button(
                                            onClick = {
                                                val ok = onChangeVaultPin(currentPinInput.trim(), newPinInput.trim())
                                                pinChangeMessage = if (ok) {
                                                    currentPinInput = ""
                                                    newPinInput = ""
                                                    "PIN actualizado con cifrado SHA-256."
                                                } else {
                                                    "PIN actual incorrecto o nuevo PIN menor a 4 dígitos."
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Guardar Nuevo PIN")
                                        }
                                        pinChangeMessage?.let { msg ->
                                            Text(
                                                text = msg,
                                                fontSize = 11.sp,
                                                color = if (msg.contains("actualizado")) okTint else errTint
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // MFA Section
                Text(
                    text = "Autenticación Multifactor (MFA / TOTP)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    border = LexiaCardBorder(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Token TOTP Dinámico:", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${currentTotpCode.take(3)} ${currentTotpCode.takeLast(3)}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                IconButton(
                                    onClick = {
                                        currentTotpCode = SecurityManager.generateMfaCode()
                                        mfaVerifiedMessage = null
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Regenerar token TOTP",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = testMfaInput,
                                onValueChange = {
                                    testMfaInput = it
                                    mfaVerifiedMessage = null
                                },
                                placeholder = { Text("Código de 6 dígitos") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(onClick = {
                                val valid = SecurityManager.verifyMfaCode(testMfaInput, currentTotpCode)
                                mfaVerifiedMessage = if (valid) "Código verificado con éxito" else "Código inválido"
                                onMfaValidated(valid)
                            }) {
                                Text("Validar")
                            }
                        }

                        mfaVerifiedMessage?.let { msg ->
                            Text(
                                text = msg,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (msg.contains("éxito")) okTint else errTint,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = onOpenUserGuide,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Guía Instructiva de Funciones y Uso")
                }

                OutlinedButton(
                    onClick = onOpenLegalFramework,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Policy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Marco Legal, Privacidad (ARCO) y Términos")
                }

                OutlinedButton(
                    onClick = onSignOut,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = errTint),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cerrar Sesión de Google")
                }

                Text(
                    text = "• Aislamiento estricto por UID y App Check activo.\n" +
                        "• Integridad SHA-256 en archivos, PIN y expedientes.\n" +
                        "• Cumplimiento Ley N° 6534/2020 y Art. 135 CN (ARCO en 10 días hábiles).",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}
