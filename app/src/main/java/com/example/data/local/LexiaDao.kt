package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LexiaDao {
    // --- Usuarios ---
    @Query("SELECT * FROM usuarios WHERE id = :id")
    fun observeUser(id: String): Flow<UserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    // --- Clientes / CRM ---
    @Query("SELECT * FROM clientes ORDER BY createdAt DESC")
    fun getAllClients(): Flow<List<ClientEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClient(client: ClientEntity)

    @Delete
    suspend fun deleteClient(client: ClientEntity)

    // --- Expedientes ---
    @Query("SELECT * FROM cases ORDER BY lastUpdated DESC")
    fun getAllCases(): Flow<List<CaseEntity>>

    @Query("SELECT * FROM cases WHERE id = :id")
    suspend fun getCaseById(id: String): CaseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCase(caseEntity: CaseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCases(cases: List<CaseEntity>)

    @Update
    suspend fun updateCase(caseEntity: CaseEntity)

    @Delete
    suspend fun deleteCase(caseEntity: CaseEntity)

    @Query("UPDATE cases SET documentsCount = (SELECT COUNT(*) FROM documentos WHERE expedienteId = :caseId), lastUpdated = :updatedAt WHERE id = :caseId")
    suspend fun refreshCaseDocumentCount(caseId: String, updatedAt: Long = System.currentTimeMillis())

    // --- Documentos y Versionado ---
    @Query("SELECT * FROM documentos ORDER BY createdAt DESC")
    fun getAllDocuments(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documentos WHERE expedienteId = :caseId ORDER BY createdAt DESC")
    fun getDocumentsByCase(caseId: String): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documentos WHERE expedienteId = :caseId AND (nombre LIKE '%' || :query || '%' OR contenido LIKE '%' || :query || '%') ORDER BY version DESC")
    fun searchDocumentsInCase(caseId: String, query: String): Flow<List<DocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(doc: DocumentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocuments(docs: List<DocumentEntity>)

    @Delete
    suspend fun deleteDocument(doc: DocumentEntity)

    @Query("SELECT id FROM cases")
    suspend fun getAllCaseIds(): List<String>

    // --- Plantillas ---
    @Query("SELECT * FROM plantillas ORDER BY nombre ASC")
    fun getAllTemplates(): Flow<List<TemplateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplates(templates: List<TemplateEntity>)

    // --- Conversaciones y Mensajes ---
    @Query("SELECT * FROM conversaciones ORDER BY createdAt DESC")
    fun getAllConversations(): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM conversaciones WHERE expedienteId = :caseId ORDER BY createdAt DESC")
    fun getConversationsByCase(caseId: String): Flow<List<ConversationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversation(conv: ConversationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversations(convs: List<ConversationEntity>)

    @Query("SELECT * FROM mensajes WHERE conversacionId = :convId ORDER BY createdAt ASC")
    fun getMessagesByConversation(convId: String): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(msg: MessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(msgs: List<MessageEntity>)

    // --- Normativas y Jurisprudencias ---
    @Query("SELECT * FROM normativas ORDER BY titulo ASC")
    fun getAllNormativas(): Flow<List<NormativaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNormativas(items: List<NormativaEntity>)

    @Query("SELECT * FROM jurisprudencias ORDER BY fecha DESC")
    fun getAllJurisprudencias(): Flow<List<JurisprudenciaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJurisprudencias(items: List<JurisprudenciaEntity>)

    // --- Agenda y Plazos (Eventos) ---
    @Query("SELECT * FROM deadlines ORDER BY dueDateMillis ASC")
    fun getAllDeadlines(): Flow<List<DeadlineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeadline(deadline: DeadlineEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeadlines(deadlines: List<DeadlineEntity>)

    @Update
    suspend fun updateDeadline(deadline: DeadlineEntity)

    @Delete
    suspend fun deleteDeadline(deadline: DeadlineEntity)

    @Query("UPDATE deadlines SET isCompleted = :completed WHERE id = :id")
    suspend fun setDeadlineCompleted(id: String, completed: Boolean)

    @Query("UPDATE deadlines SET alertSent = :sent WHERE id = :id")
    suspend fun setDeadlineAlertSent(id: String, sent: Boolean)

    // --- Alertas ---
    @Query("SELECT * FROM alertas ORDER BY sentAt DESC")
    fun getAllAlerts(): Flow<List<AlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: AlertEntity)

    // --- Análisis de Contratos y Hallazgos ---
    @Query("SELECT * FROM analisis_contratos ORDER BY createdAt DESC")
    fun getAllContractAnalyses(): Flow<List<ContractAnalysisEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContractAnalysis(analysis: ContractAnalysisEntity)

    @Query("UPDATE analisis_contratos SET revisadoPorAbogado = :reviewed WHERE id = :id")
    suspend fun markContractReviewed(id: String, reviewed: Boolean)

    @Query("SELECT * FROM hallazgos WHERE analisisId = :analysisId")
    fun getFindingsForAnalysis(analysisId: String): Flow<List<ContractFindingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFindings(findings: List<ContractFindingEntity>)

    // --- Auditoría ---
    @Query("SELECT * FROM auditoria ORDER BY createdAt DESC LIMIT 100")
    fun getAllAuditLogs(): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLogs(logs: List<AuditLogEntity>)

    // --- Aislamiento por sesión / Sign-Out ---
    @Query("DELETE FROM clientes")
    suspend fun deleteAllClients()

    @Query("DELETE FROM cases")
    suspend fun deleteAllCases()

    @Query("DELETE FROM documentos")
    suspend fun deleteAllDocuments()

    @Query("DELETE FROM conversaciones")
    suspend fun deleteAllConversations()

    @Query("DELETE FROM mensajes")
    suspend fun deleteAllMessages()

    @Query("DELETE FROM deadlines")
    suspend fun deleteAllDeadlines()

    @Query("DELETE FROM alertas")
    suspend fun deleteAllAlerts()

    @Query("DELETE FROM analisis_contratos")
    suspend fun deleteAllContractAnalyses()

    @Query("DELETE FROM hallazgos")
    suspend fun deleteAllFindings()

    @Query("DELETE FROM auditoria")
    suspend fun deleteAllAuditLogs()

    @Query("DELETE FROM usuarios")
    suspend fun deleteAllUsers()

    @Transaction
    suspend fun clearUserScopedData() {
        deleteAllFindings()
        deleteAllContractAnalyses()
        deleteAllMessages()
        deleteAllConversations()
        deleteAllAlerts()
        deleteAllDeadlines()
        deleteAllDocuments()
        deleteAllCases()
        deleteAllClients()
        deleteAllAuditLogs()
        deleteAllUsers()
    }
}
