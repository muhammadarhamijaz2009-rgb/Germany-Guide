package com.example.data

import com.example.model.ADMIN_EMAIL
import com.example.model.AdvisorConfig
import com.example.model.ChecklistProgress
import com.example.model.ClientDetailSnapshot
import com.example.model.ContactChannel
import com.example.model.ContactEvent
import com.example.model.DEFAULT_ADVISOR_NAME
import com.example.model.DEFAULT_PHONE_NUMBER
import com.example.model.DEFAULT_WHATSAPP_NUMBER
import com.example.model.InquiryStatus
import com.example.model.StageProgress
import com.example.model.StageStatus
import com.example.model.TaskCategory
import com.example.model.UserProfile
import com.example.model.VisaInquiry
import com.example.model.VisaTask
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class GermanyGuideRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        }
        return uid
    }

    private fun userDocRef(uid: String) = db.collection("users").document(uid)
    private fun contactConfigRef() = db.collection("app_config").document("contact")

    private fun validVisaId(raw: String): String =
        if (raw in VALID_VISA_IDS) raw else "student"

    private fun sanitizeIdSegment(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80).ifBlank { "item" }

    // --- Real-time Streams (Current User) ---

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            userDocRef(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamError(error, userId, OperationType.GET, path)
                    throw error
                }
        )
    }

    fun observeChecklistProgress(userId: String): Flow<List<ChecklistProgress>> = flow {
        val path = "users/$userId/checklist_progress"
        emitAll(
            userDocRef(userId).collection("checklist_progress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChecklistProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamError(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeStageProgress(userId: String): Flow<List<StageProgress>> = flow {
        val path = "users/$userId/stage_progress"
        emitAll(
            userDocRef(userId).collection("stage_progress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StageProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamError(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeTasks(userId: String): Flow<List<VisaTask>> = flow {
        val path = "users/$userId/tasks"
        emitAll(
            userDocRef(userId).collection("tasks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        VisaTask::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamError(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeAdvisorConfig(expectedUid: String): Flow<AdvisorConfig> = flow {
        val path = "app_config/contact"
        emitAll(
            contactConfigRef()
                .snapshots()
                .map { snapshot ->
                    val defaultConfig = AdvisorConfig(
                        advisorName = DEFAULT_ADVISOR_NAME,
                        email = ADMIN_EMAIL,
                        phoneNumber = DEFAULT_PHONE_NUMBER,
                        whatsappNumber = DEFAULT_WHATSAPP_NUMBER
                    )
                    if (!snapshot.exists()) {
                        defaultConfig
                    } else {
                        val raw = snapshot.toObject(
                            AdvisorConfig::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ) ?: defaultConfig
                        raw.copy(
                            advisorName = raw.advisorName.ifBlank { DEFAULT_ADVISOR_NAME },
                            email = raw.email.ifBlank { ADMIN_EMAIL },
                            phoneNumber = raw.phoneNumber.ifBlank { DEFAULT_PHONE_NUMBER },
                            whatsappNumber = raw.whatsappNumber.ifBlank { DEFAULT_WHATSAPP_NUMBER }
                        )
                    }
                }
                .catch { error ->
                    logStreamError(error, expectedUid, OperationType.GET, path)
                    throw error
                }
        )
    }

    fun observeMyInquiries(userId: String): Flow<List<VisaInquiry>> = flow {
        val path = "inquiries"
        emitAll(
            db.collection("inquiries")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        VisaInquiry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamError(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    // --- Real-time Streams (Admin Only) ---

    fun observeAllUsers(adminUid: String): Flow<List<UserProfile>> = flow {
        val path = "users"
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamError(error, adminUid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeAllInquiries(adminUid: String): Flow<List<VisaInquiry>> = flow {
        val path = "inquiries"
        emitAll(
            db.collection("inquiries")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        VisaInquiry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamError(error, adminUid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeContactEvents(adminUid: String): Flow<List<ContactEvent>> = flow {
        val path = "contact_events"
        emitAll(
            db.collection("contact_events")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ContactEvent::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamError(error, adminUid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun logContactEvent(
        userName: String,
        userEmail: String,
        userPhone: String,
        visaId: String,
        channel: ContactChannel,
        note: String = ""
    ): Result<Unit> {
        var path = "contact_events"
        return try {
            val uid = requireUserId()
            val ref = db.collection("contact_events").document()
            path = ref.path
            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("userName", userName.trim().take(100).ifBlank { "Traveler" })
                put("userEmail", userEmail.trim().take(160))
                userPhone.trim().take(30).takeIf { it.isNotEmpty() }?.let { put("userPhone", it) }
                put("visaId", validVisaId(visaId))
                put("channel", channel.key)
                note.trim().take(200).takeIf { it.isNotEmpty() }?.let { put("note", it) }
                put("createdAt", FieldValue.serverTimestamp())
            }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteContactEvent(eventId: String): Result<Unit> {
        val path = "contact_events/$eventId"
        return try {
            requireUserId()
            require(eventId.isNotBlank()) { "Event ID must not be blank" }
            db.collection("contact_events").document(eventId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchClientDetail(profile: UserProfile): Result<ClientDetailSnapshot> {
        val uid = profile.userId.ifBlank { profile.id }
        val path = "users/$uid"
        return try {
            requireUserId()
            require(uid.isNotBlank()) { "Client UID must not be blank" }
            val userRef = userDocRef(uid)
            val checklistSnap = userRef.collection("checklist_progress").get().await()
            val stageSnap = userRef.collection("stage_progress").get().await()
            val taskSnap = userRef.collection("tasks").get().await()
            Result.success(
                ClientDetailSnapshot(
                    profile = profile,
                    checklist = checklistSnap.toObjects(
                        ChecklistProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ),
                    stages = stageSnap.toObjects(
                        StageProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ),
                    tasks = taskSnap.toObjects(
                        VisaTask::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    private fun logStreamError(
        error: Throwable,
        expectedUid: String,
        operationType: OperationType,
        path: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }

    // --- Profile Mutations ---

    suspend fun ensureProfileExists(
        displayName: String,
        email: String = "",
        preferredLanguage: String = "en",
        selectedVisaId: String = "student"
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = userDocRef(uid)
            path = ref.path
            val safeEmail = email.trim().take(160)
            val existing = ref.get().await()
            if (!existing.exists()) {
                val safeName = displayName.trim().take(100).ifBlank { "Traveler" }
                val safeLang = if (preferredLanguage == "ur") "ur" else "en"
                val safeVisa = validVisaId(selectedVisaId)
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("displayName", safeName)
                    if (safeEmail.isNotEmpty()) put("email", safeEmail)
                    put("preferredLanguage", safeLang)
                    put("selectedVisaId", safeVisa)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                ref.set(payload).await()
            } else {
                val existingEmail = existing.getString("email").orEmpty()
                if (existingEmail.isBlank() && safeEmail.isNotEmpty()) {
                    ref.update(
                        mapOf(
                            "email" to safeEmail,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfilePreferences(
        displayName: String? = null,
        email: String? = null,
        phoneNumber: String? = null,
        preferredLanguage: String? = null,
        selectedVisaId: String? = null,
        targetDate: String? = null
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = userDocRef(uid)
            path = ref.path
            val updates = buildMap<String, Any> {
                displayName?.trim()?.take(100)?.takeIf { it.isNotEmpty() }?.let { put("displayName", it) }
                email?.trim()?.take(160)?.takeIf { it.isNotEmpty() }?.let { put("email", it) }
                phoneNumber?.let { put("phoneNumber", it.trim().take(30)) }
                preferredLanguage?.let { put("preferredLanguage", if (it == "ur") "ur" else "en") }
                selectedVisaId?.let { put("selectedVisaId", validVisaId(it)) }
                targetDate?.let { put("targetDate", it.trim().take(40)) }
                put("updatedAt", FieldValue.serverTimestamp())
            }
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(updates).await()
            } else {
                val fallbackName = (auth.currentUser?.displayName ?: displayName ?: "Traveler")
                    .trim().take(100).ifBlank { "Traveler" }
                val fallbackEmail = (email ?: auth.currentUser?.email.orEmpty()).trim().take(160)
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("displayName", fallbackName)
                    if (fallbackEmail.isNotEmpty()) put("email", fallbackEmail)
                    phoneNumber?.trim()?.take(30)?.takeIf { it.isNotEmpty() }?.let { put("phoneNumber", it) }
                    put("preferredLanguage", if (preferredLanguage == "ur") "ur" else "en")
                    put("selectedVisaId", validVisaId(selectedVisaId ?: "student"))
                    targetDate?.trim()?.take(40)?.takeIf { it.isNotEmpty() }?.let { put("targetDate", it) }
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Advisor Contact Config Mutation (Admin Only) ---

    suspend fun saveAdvisorConfig(
        advisorName: String,
        email: String,
        phoneNumber: String,
        whatsappNumber: String,
        note: String
    ): Result<Unit> {
        val path = "app_config/contact"
        return try {
            requireUserId()
            val cleanName = advisorName.trim().take(100).ifBlank { DEFAULT_ADVISOR_NAME }
            val cleanEmail = email.trim().take(160).ifBlank { ADMIN_EMAIL }
            require(cleanEmail.length >= 3) { "Valid email is required" }
            val ref = contactConfigRef()
            val payload = buildMap<String, Any> {
                put("advisorName", cleanName)
                put("email", cleanEmail)
                put("phoneNumber", phoneNumber.trim().take(30))
                put("whatsappNumber", whatsappNumber.trim().take(30))
                put("note", note.trim().take(300))
                put("updatedAt", FieldValue.serverTimestamp())
            }
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(payload).await()
            } else {
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Inquiry Mutations ---

    suspend fun submitInquiry(
        userName: String,
        userEmail: String,
        userPhone: String,
        visaId: String,
        subject: String,
        message: String
    ): Result<Unit> {
        var path = "inquiries"
        return try {
            val uid = requireUserId()
            val cleanSubject = subject.trim().take(120)
            val cleanMessage = message.trim().take(1500)
            require(cleanSubject.isNotEmpty()) { "Subject must not be empty" }
            require(cleanMessage.isNotEmpty()) { "Message must not be empty" }
            val ref = db.collection("inquiries").document()
            path = ref.path
            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("userName", userName.trim().take(100).ifBlank { "Traveler" })
                put("userEmail", userEmail.trim().take(160))
                userPhone.trim().take(30).takeIf { it.isNotEmpty() }?.let { put("userPhone", it) }
                put("visaId", validVisaId(visaId))
                put("subject", cleanSubject)
                put("message", cleanMessage)
                put("status", InquiryStatus.OPEN.key)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun replyToInquiry(
        inquiryId: String,
        adminReply: String,
        status: InquiryStatus = InquiryStatus.REPLIED
    ): Result<Unit> {
        val path = "inquiries/$inquiryId"
        return try {
            requireUserId()
            require(inquiryId.isNotBlank()) { "Inquiry ID must not be blank" }
            val updates = buildMap<String, Any> {
                put("status", status.key)
                put("adminReply", adminReply.trim().take(1500))
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("inquiries").document(inquiryId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Checklist Mutations ---

    suspend fun setChecklistItem(
        visaId: String,
        itemKey: String,
        completed: Boolean,
        note: String? = null
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/checklist_progress"
        return try {
            val uid = requireUserId()
            val safeVisa = validVisaId(visaId)
            val safeKey = sanitizeIdSegment(itemKey)
            val docId = "${safeVisa}_$safeKey".take(128)
            val ref = userDocRef(uid).collection("checklist_progress").document(docId)
            path = ref.path
            val snapshot = ref.get().await()
            if (snapshot.exists()) {
                val updates = buildMap<String, Any> {
                    put("completed", completed)
                    note?.let { put("note", it.trim().take(500)) }
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                ref.update(updates).await()
            } else {
                val payload = buildMap<String, Any> {
                    put("visaId", safeVisa)
                    put("itemKey", safeKey)
                    put("completed", completed)
                    note?.trim()?.take(500)?.let { put("note", it) }
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Roadmap Stage Mutations ---

    suspend fun setStageProgress(
        visaId: String,
        stageKey: String,
        status: StageStatus,
        note: String? = null
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/stage_progress"
        return try {
            val uid = requireUserId()
            val safeVisa = validVisaId(visaId)
            val safeKey = sanitizeIdSegment(stageKey)
            val docId = "${safeVisa}_$safeKey".take(128)
            val ref = userDocRef(uid).collection("stage_progress").document(docId)
            path = ref.path
            val snapshot = ref.get().await()
            if (snapshot.exists()) {
                val updates = buildMap<String, Any> {
                    put("status", status.key)
                    note?.let { put("note", it.trim().take(500)) }
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                ref.update(updates).await()
            } else {
                val payload = buildMap<String, Any> {
                    put("visaId", safeVisa)
                    put("stageKey", safeKey)
                    put("status", status.key)
                    note?.trim()?.take(500)?.let { put("note", it) }
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Task Mutations ---

    suspend fun addTask(
        visaId: String,
        title: String,
        category: TaskCategory,
        dueDate: String = "",
        note: String = ""
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tasks"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(120)
            require(cleanTitle.isNotEmpty()) { "Task title must not be empty" }
            val ref = userDocRef(uid).collection("tasks").document()
            path = ref.path
            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("visaId", validVisaId(visaId))
                put("title", cleanTitle)
                put("category", category.key)
                dueDate.trim().take(40).takeIf { it.isNotEmpty() }?.let { put("dueDate", it) }
                note.trim().take(500).takeIf { it.isNotEmpty() }?.let { put("note", it) }
                put("completed", false)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTask(
        taskId: String,
        visaId: String? = null,
        title: String? = null,
        category: TaskCategory? = null,
        dueDate: String? = null,
        note: String? = null,
        completed: Boolean? = null
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tasks/$taskId"
        return try {
            val uid = requireUserId()
            require(taskId.isNotBlank()) { "Task ID must not be blank" }
            val ref = userDocRef(uid).collection("tasks").document(taskId)
            path = ref.path
            val updates = buildMap<String, Any> {
                visaId?.let { put("visaId", validVisaId(it)) }
                title?.trim()?.take(120)?.takeIf { it.isNotEmpty() }?.let { put("title", it) }
                category?.let { put("category", it.key) }
                dueDate?.let { put("dueDate", it.trim().take(40)) }
                note?.let { put("note", it.trim().take(500)) }
                completed?.let { put("completed", it) }
                put("updatedAt", FieldValue.serverTimestamp())
            }
            ref.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTask(taskId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tasks/$taskId"
        return try {
            val uid = requireUserId()
            require(taskId.isNotBlank()) { "Task ID must not be blank" }
            val ref = userDocRef(uid).collection("tasks").document(taskId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    companion object {
        val VALID_VISA_IDS = setOf(
            "student",
            "duales_studium",
            "ausbildung",
            "language_course",
            "opportunity_card",
            "eu_blue_card",
            "family_reunion"
        )
    }
}
