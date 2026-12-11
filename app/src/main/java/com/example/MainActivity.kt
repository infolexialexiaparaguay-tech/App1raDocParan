package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.example.data.model.PlatformRole
import com.example.data.repository.LegalConsentPreferences
import com.example.data.security.NotificationHelper
import com.example.data.security.configureAppCheck
import com.example.ui.components.AppUserGuideDialog
import com.example.ui.components.LegalFrameworkDialog
import com.example.ui.components.LexiaBottomNavigationBar
import com.example.ui.components.LexiaCardBorder
import com.example.ui.components.LexiaNavigationRail
import com.example.ui.components.LexiaTopBar
import com.example.ui.components.MandatoryLegalConsentDialog
import com.example.ui.components.SecurityDialog
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.CasesScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.LawSearchScreen
import com.example.ui.screens.signOutWithCredentialManager
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.GoldTextInk
import com.example.ui.theme.LexiaPyTheme
import com.example.ui.theme.LocalLexiaIsDark
import com.example.ui.theme.StatusUrgent
import com.example.ui.theme.StatusUrgentBright
import com.example.ui.theme.ThemePreferences
import com.example.ui.viewmodel.LexiaViewModel
import com.example.ui.viewmodel.ScreenDestination
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        NotificationHelper.ensureChannel(this)
        enableEdgeToEdge()
        setContent {
            var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
            val savedDarkTheme = remember(currentUser) {
                ThemePreferences.isDarkTheme(applicationContext)
            }

            DisposableEffect(Unit) {
                val listener = FirebaseAuth.AuthStateListener { auth ->
                    currentUser = auth.currentUser
                }
                Firebase.auth.addAuthStateListener(listener)
                onDispose { Firebase.auth.removeAuthStateListener(listener) }
            }

            if (currentUser == null) {
                LexiaPyTheme(darkTheme = savedDarkTheme) {
                    AuthScreen(
                        onAuthSuccess = {
                            currentUser = Firebase.auth.currentUser
                        }
                    )
                }
            } else {
                val uid = currentUser!!.uid
                val userEmail = currentUser?.email.orEmpty()
                val userName = currentUser?.displayName.orEmpty()
                val app = applicationContext as Application
                key(uid) {
                    val viewModel: LexiaViewModel = viewModel(
                        key = uid,
                        factory = LexiaViewModel.Factory(app, uid)
                    )
                    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()

                    LexiaPyTheme(darkTheme = isDarkTheme) {
                        LexiaMainApp(
                            viewModel = viewModel,
                            userEmail = userEmail,
                            userName = userName
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LexiaMainApp(
    viewModel: LexiaViewModel,
    userEmail: String,
    userName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val platformRole by viewModel.platformRole.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    val isVaultUnlocked by viewModel.isVaultUnlocked.collectAsStateWithLifecycle()
    val snackBarMessage by viewModel.snackBarMessage.collectAsStateWithLifecycle()
    val showSecurityDialog by viewModel.showSecurityDialog.collectAsStateWithLifecycle()

    val cases by viewModel.cases.collectAsStateWithLifecycle()
    val clients by viewModel.clients.collectAsStateWithLifecycle()
    val deadlines by viewModel.deadlines.collectAsStateWithLifecycle()
    val alerts by viewModel.alerts.collectAsStateWithLifecycle()
    val allDocuments by viewModel.allDocuments.collectAsStateWithLifecycle()
    val contractAnalyses by viewModel.contractAnalyses.collectAsStateWithLifecycle()

    var hasAcceptedLegalPolicy by remember(context, viewModel.currentUserId) {
        mutableStateOf(LegalConsentPreferences.hasAcceptedCurrentPolicy(context))
    }
    var showLegalFrameworkDialog by remember { mutableStateOf(false) }
    var showUserGuideDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    val performCleanSignOut: () -> Unit = {
        scope.launch {
            withContext(NonCancellable) {
                viewModel.clearLocalDataForSignOut()
            }
            signOutWithCredentialManager(credentialManager, scope)
        }
    }

    LaunchedEffect(snackBarMessage) {
        snackBarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearFeedback()
        }
    }

    LaunchedEffect(deadlines, hasAcceptedLegalPolicy) {
        if (hasAcceptedLegalPolicy && deadlines.isNotEmpty()) {
            viewModel.autoCheckDeadlineAlerts(context)
        }
    }

    BackHandler(enabled = currentScreen != ScreenDestination.CHAT) {
        viewModel.navigateTo(ScreenDestination.CHAT)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useNavigationRail = maxWidth >= 840.dp

        Scaffold(
            topBar = {
                LexiaTopBar(
                    currentScreen = currentScreen,
                    userProfile = userProfile,
                    isDarkTheme = isDarkTheme,
                    isVaultUnlocked = isVaultUnlocked,
                    onToggleProfile = { viewModel.toggleUserProfile() },
                    onToggleDarkTheme = { viewModel.toggleDarkTheme() },
                    onOpenSecurity = { viewModel.openSecurityDialog() }
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    LexiaBottomNavigationBar(
                        currentScreen = currentScreen,
                        onNavigate = { viewModel.navigateTo(it) },
                        modifier = Modifier.navigationBarsPadding()
                    )
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    LexiaNavigationRail(
                        currentScreen = currentScreen,
                        onNavigate = { viewModel.navigateTo(it) }
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 1120.dp)
                    ) {
                        when (currentScreen) {
                            ScreenDestination.CHAT -> {
                                val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
                                val isGenerating by viewModel.isChatGenerating.collectAsStateWithLifecycle()
                                val inputText by viewModel.chatInputText.collectAsStateWithLifecycle()
                                val linkedCaseId by viewModel.linkedChatCaseId.collectAsStateWithLifecycle()
                                val savedConversations by viewModel.savedConversations.collectAsStateWithLifecycle()
                                val selectedAnalysisOption by viewModel.selectedAnalysisOption.collectAsStateWithLifecycle()
                                val selectedFuero by viewModel.selectedFuero.collectAsStateWithLifecycle()
                                val isTemporaryChat by viewModel.isTemporaryChat.collectAsStateWithLifecycle()
                                val isStructuredMode by viewModel.isStructuredMode.collectAsStateWithLifecycle()
                                val pendingAttachment by viewModel.pendingAttachment.collectAsStateWithLifecycle()
                                val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()
                                val citationVerificationState by viewModel.citationVerificationState.collectAsStateWithLifecycle()

                                ChatScreen(
                                    messages = messages,
                                    isGenerating = isGenerating,
                                    inputText = inputText,
                                    userProfile = userProfile,
                                    cases = cases,
                                    linkedCaseId = linkedCaseId,
                                    savedConversations = savedConversations,
                                    selectedAnalysisOption = selectedAnalysisOption,
                                    selectedFuero = selectedFuero,
                                    isTemporaryChat = isTemporaryChat,
                                    isStructuredMode = isStructuredMode,
                                    pendingAttachment = pendingAttachment,
                                    ttsState = ttsState,
                                    citationVerificationState = citationVerificationState,
                                    observeMessages = { convId -> viewModel.observeConversationMessages(convId) },
                                    onSelectLinkedCase = { viewModel.selectLinkedChatCase(it) },
                                    onSaveConsultation = { caseId, title -> viewModel.saveConversationToCase(caseId, title) },
                                    onInputChanged = { viewModel.onChatInputChanged(it) },
                                    onSendMessage = { viewModel.sendChatMessage(it) },
                                    onSelectAnalysisOption = { viewModel.selectAnalysisOption(it) },
                                    onSelectFuero = { viewModel.selectFuero(it) },
                                    onToggleTemporaryChat = { viewModel.toggleTemporaryChat() },
                                    onToggleStructuredMode = { viewModel.toggleStructuredMode() },
                                    onNewConversation = { viewModel.startNewConversation() },
                                    onAttachDeviceImage = { uri -> viewModel.attachDeviceImage(context, uri) },
                                    onAttachStorageDocument = { uri -> viewModel.attachStorageDocument(context, uri) },
                                    onClearAttachment = { viewModel.clearPendingAttachment() },
                                    onToggleTts = { msgId, text -> viewModel.toggleSpeechForMessage(msgId, text) },
                                    onVerifyCitations = { msg -> viewModel.verifyMessageCitations(msg) },
                                    onDismissCitationVerification = { viewModel.dismissCitationVerification() },
                                    onReportCitationIssue = { item, reason -> viewModel.reportCitationIssue(item, reason) },
                                    onSaveMessageAsDraft = { msg -> viewModel.saveMessageAsDraft(msg) },
                                    onCreateDeadlineFromChat = { title, days, isFatal ->
                                        viewModel.createDeadlineFromChat(context, title, days, isFatal)
                                    },
                                    onCancelGeneration = { viewModel.cancelChatGeneration() },
                                    onOpenUserGuide = { showUserGuideDialog = true }
                                )
                            }

                            ScreenDestination.LAWS -> {
                                val laws by viewModel.lawSearchResults.collectAsStateWithLifecycle()
                                val searchQuery by viewModel.lawSearchQuery.collectAsStateWithLifecycle()
                                val selectedField by viewModel.selectedLawField.collectAsStateWithLifecycle()
                                val selectedArticle by viewModel.selectedLawArticle.collectAsStateWithLifecycle()

                                LawSearchScreen(
                                    laws = laws,
                                    searchQuery = searchQuery,
                                    selectedField = selectedField,
                                    selectedArticle = selectedArticle,
                                    onSearchQueryChanged = { viewModel.onLawSearchQueryChanged(it) },
                                    onFieldSelected = { viewModel.onLawFieldSelected(it) },
                                    onSelectArticle = { viewModel.selectLawArticle(it) },
                                    onAskAiAboutArticle = { prompt ->
                                        viewModel.navigateTo(ScreenDestination.CHAT)
                                        viewModel.sendChatMessage(prompt)
                                    }
                                )
                            }

                            ScreenDestination.CASES -> {
                                if (!isVaultUnlocked) {
                                    VaultLockedOverlay(
                                        sectionTitle = "Bóveda de Expedientes y CRM",
                                        onUnlockWithPin = { pin -> viewModel.verifyPinAndUnlockVault(pin) }
                                    )
                                } else {
                                    val searchQuery by viewModel.caseSearchQuery.collectAsStateWithLifecycle()
                                    val statusFilter by viewModel.caseStatusFilter.collectAsStateWithLifecycle()
                                    val selectedCase by viewModel.selectedCaseDetail.collectAsStateWithLifecycle()
                                    val showNewCaseDialog by viewModel.showNewCaseDialog.collectAsStateWithLifecycle()
                                    val caseDocuments by viewModel.selectedCaseDocuments.collectAsStateWithLifecycle()
                                    val caseConversations by viewModel.selectedCaseConversations.collectAsStateWithLifecycle()
                                    val templates by viewModel.templates.collectAsStateWithLifecycle()
                                    val selectedAnalysisId by viewModel.selectedAnalysisId.collectAsStateWithLifecycle()
                                    val selectedFindings by viewModel.selectedAnalysisFindings.collectAsStateWithLifecycle()
                                    val isAnalyzingContract by viewModel.isAnalyzingContract.collectAsStateWithLifecycle()
                                    val isGeneratingDocument by viewModel.isGeneratingDocument.collectAsStateWithLifecycle()

                                    CasesScreen(
                                        cases = cases,
                                        clients = clients,
                                        caseDocuments = caseDocuments,
                                        caseConversations = caseConversations,
                                        templates = templates,
                                        contractAnalyses = contractAnalyses,
                                        selectedFindings = selectedFindings,
                                        isAnalyzingContract = isAnalyzingContract,
                                        isGeneratingDocument = isGeneratingDocument,
                                        searchQuery = searchQuery,
                                        statusFilter = statusFilter,
                                        selectedCase = selectedCase,
                                        showNewCaseDialog = showNewCaseDialog,
                                        onSearchChanged = { viewModel.onCaseSearchQueryChanged(it) },
                                        onStatusFilterSelected = { viewModel.onCaseStatusFilterSelected(it) },
                                        onSelectCase = { viewModel.selectCaseDetail(it) },
                                        onOpenNewCaseDialog = { viewModel.openNewCaseDialog() },
                                        onCloseNewCaseDialog = { viewModel.closeNewCaseDialog() },
                                        onCreateCase = { caseNumber, title, court, secretary, judge, clientId, clientName, counterparty, field, status, notes ->
                                            viewModel.createNewCase(
                                                caseNumber = caseNumber,
                                                title = title,
                                                court = court,
                                                secretary = secretary,
                                                judge = judge,
                                                clientId = clientId,
                                                clientName = clientName,
                                                counterparty = counterparty,
                                                field = field,
                                                status = status,
                                                notes = notes
                                            )
                                        },
                                        onCloseCase = { viewModel.closeCase(it) },
                                        onDeleteCase = { viewModel.deleteCase(it) },
                                        onSaveClient = { id, nombre, apellido, doc, tel, mail, dir, tipo, hon, crm ->
                                            viewModel.saveClient(id, nombre, apellido, doc, tel, mail, dir, tipo, hon, crm)
                                        },
                                        onDeleteClient = { viewModel.deleteClient(it) },
                                        onAttachDocument = { caseId, uri -> viewModel.attachDocumentToCase(context, caseId, uri) },
                                        onGenerateDocument = { caseItem, tpl, vars, name, useAi ->
                                            viewModel.generateDocumentFromTemplate(caseItem, tpl, vars, name, useAi)
                                        },
                                        onSaveDocumentVersion = { doc, content -> viewModel.createNewDocumentVersion(doc, content) },
                                        onRestoreDocumentVersion = { doc, maxVer -> viewModel.restoreDocumentVersion(doc, maxVer) },
                                        onApproveDocument = { viewModel.approveDocument(it) },
                                        onDeleteDocument = { viewModel.deleteDocument(it) },
                                        onExportDocPdf = { viewModel.exportDocumentPdf(context, it) },
                                        onExportDocx = { viewModel.exportDocumentDocx(context, it) },
                                        onSelectAnalysis = { viewModel.selectAnalysis(it) },
                                        onAnalyzeContractText = { docId, docName, text ->
                                            viewModel.analyzeContractText(docId, docName, text)
                                        },
                                        onMarkContractReviewed = { viewModel.markContractReviewed(it) },
                                        onAnalyzeContractFromUri = { caseId, uri ->
                                            viewModel.analyzeContractFromUri(context, caseId, uri)
                                        },
                                        allDocuments = allDocuments,
                                        selectedAnalysisId = selectedAnalysisId,
                                        onAssignDraftToCase = { doc, targetCase ->
                                            viewModel.assignDraftToCase(doc, targetCase)
                                        },
                                        isReadOnly = platformRole == PlatformRole.CLIENTE
                                    )
                                }
                            }

                            ScreenDestination.CALENDAR -> {
                                if (!isVaultUnlocked) {
                                    VaultLockedOverlay(
                                        sectionTitle = "Agenda y Plazos Procesales",
                                        onUnlockWithPin = { pin -> viewModel.verifyPinAndUnlockVault(pin) }
                                    )
                                } else {
                                    val showNewDeadlineDialog by viewModel.showNewDeadlineDialog.collectAsStateWithLifecycle()

                                    CalendarScreen(
                                        deadlines = deadlines,
                                        cases = cases,
                                        alerts = alerts,
                                        showNewDeadlineDialog = showNewDeadlineDialog,
                                        onOpenNewDeadlineDialog = { viewModel.openNewDeadlineDialog() },
                                        onCloseNewDeadlineDialog = { viewModel.closeNewDeadlineDialog() },
                                        onCreateDeadline = { caseId, caseTitle, title, description, eventType, businessDays, isFatal, reminderDays, reminderHour ->
                                            viewModel.createNewDeadline(
                                                context = context,
                                                caseId = caseId,
                                                caseTitle = caseTitle,
                                                title = title,
                                                description = description,
                                                eventType = eventType,
                                                businessDays = businessDays,
                                                isFatal = isFatal,
                                                reminderDaysBefore = reminderDays,
                                                reminderHour = reminderHour
                                            )
                                        },
                                        onDispatchPendingAlerts = { viewModel.dispatchPendingAlerts(context) },
                                        onToggleDeadline = { viewModel.toggleDeadline(it) },
                                        onDeleteDeadline = { viewModel.deleteDeadline(it) },
                                        isReadOnly = platformRole == PlatformRole.CLIENTE
                                    )
                                }
                            }

                            ScreenDestination.ANALYTICS -> {
                                if (!isVaultUnlocked) {
                                    VaultLockedOverlay(
                                        sectionTitle = "Analítica BI y Auditoría",
                                        onUnlockWithPin = { pin -> viewModel.verifyPinAndUnlockVault(pin) }
                                    )
                                } else {
                                    val auditLogs by viewModel.securityAuditLog.collectAsStateWithLifecycle()

                                    AnalyticsScreen(
                                        cases = cases,
                                        clients = clients,
                                        documents = allDocuments,
                                        deadlines = deadlines,
                                        alerts = alerts,
                                        contractAnalyses = contractAnalyses,
                                        auditLogs = auditLogs,
                                        onExportExcel = { ctx -> viewModel.exportExcel(ctx) },
                                        onExportPdf = { ctx -> viewModel.exportPrintablePdf(ctx) },
                                        onOpenLegalFramework = { showLegalFrameworkDialog = true },
                                        onOpenUserGuide = { showUserGuideDialog = true }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSecurityDialog) {
        SecurityDialog(
            userEmail = userEmail,
            userName = userName,
            currentRole = platformRole,
            isVaultUnlocked = isVaultUnlocked,
            onSelectRole = { viewModel.setPlatformRole(it) },
            onDismiss = { viewModel.closeSecurityDialog() },
            onUnlockWithPin = { pin -> viewModel.verifyPinAndUnlockVault(pin) },
            onLockVault = { viewModel.lockVault() },
            onSignOut = {
                viewModel.closeSecurityDialog()
                performCleanSignOut()
            },
            onChangeVaultPin = { currentPin, newPin -> viewModel.changeVaultPin(currentPin, newPin) },
            onOpenLegalFramework = {
                viewModel.closeSecurityDialog()
                showLegalFrameworkDialog = true
            },
            onMfaValidated = { valid -> viewModel.recordMfaVerification(valid) },
            onOpenUserGuide = {
                viewModel.closeSecurityDialog()
                showUserGuideDialog = true
            }
        )
    }

    if (showLegalFrameworkDialog) {
        LegalFrameworkDialog(
            onDismiss = { showLegalFrameworkDialog = false }
        )
    }

    if (showUserGuideDialog) {
        AppUserGuideDialog(
            onDismiss = { showUserGuideDialog = false }
        )
    }

    if (!hasAcceptedLegalPolicy) {
        MandatoryLegalConsentDialog(
            onAccepted = {
                LegalConsentPreferences.setPolicyAccepted(context, true)
                hasAcceptedLegalPolicy = true
            },
            onDeclineSignOut = performCleanSignOut
        )
    }
}

@Composable
private fun VaultLockedOverlay(
    sectionTitle: String,
    onUnlockWithPin: (String) -> Boolean
) {
    val isDark = LocalLexiaIsDark.current
    val errTint = if (isDark) StatusUrgentBright else StatusUrgent
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = LexiaCardBorder(),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = if (isDark) GoldSoft else GoldPrimary,
                    modifier = Modifier.size(34.dp)
                )
                Text(
                    text = "Bóveda Judicial Bloqueada",
                    fontFamily = CormorantGaramondFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Ingrese su PIN de seguridad para acceder a $sectionTitle y proteger el secreto profesional.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = {
                        if (it.length <= 6) {
                            pinInput = it
                            pinError = false
                        }
                    },
                    label = { Text("PIN de Bóveda (Inicial: 1234)") },
                    singleLine = true,
                    isError = pinError,
                    modifier = Modifier.fillMaxWidth()
                )
                if (pinError) {
                    Text("PIN incorrecto.", fontSize = 11.sp, color = errTint)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Button(
                    onClick = {
                        val ok = onUnlockWithPin(pinInput)
                        if (!ok) pinError = true else pinInput = ""
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldPrimary,
                        contentColor = GoldTextInk
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Desbloquear Bóveda", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
