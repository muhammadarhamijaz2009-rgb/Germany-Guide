package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GermanyGuideRepository
import com.example.model.ADMIN_EMAIL
import com.example.model.AdvisorConfig
import com.example.model.AppLanguage
import com.example.model.ChecklistProgress
import com.example.model.ContactChannel
import com.example.model.DEFAULT_ADVISOR_NAME
import com.example.model.DEFAULT_PHONE_NUMBER
import com.example.model.DEFAULT_WHATSAPP_NUMBER
import com.example.model.StageProgress
import com.example.model.StageStatus
import com.example.model.TaskCategory
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.VisaInquiry
import com.example.model.VisaTask
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GermanyGuideViewModel(
    private val repository: GermanyGuideRepository,
    val currentUserId: String,
    private val initialDisplayName: String,
    private val initialUserEmail: String = ""
) : ViewModel() {

    private val _localLanguageOverride = MutableStateFlow<AppLanguage?>(null)
    private val _localVisaOverride = MutableStateFlow<String?>(null)

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error -> emitStreamError(error, "profile") }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val checklistState: StateFlow<UiState<Map<String, ChecklistProgress>>> =
        repository.observeChecklistProgress(currentUserId)
            .map<List<ChecklistProgress>, UiState<Map<String, ChecklistProgress>>> { list ->
                UiState.Success(list.associateBy { "${it.visaId}_${it.itemKey}" })
            }
            .catch { error -> emitStreamError(error, "checklist") }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val stageState: StateFlow<UiState<Map<String, StageProgress>>> =
        repository.observeStageProgress(currentUserId)
            .map<List<StageProgress>, UiState<Map<String, StageProgress>>> { list ->
                UiState.Success(list.associateBy { "${it.visaId}_${it.stageKey}" })
            }
            .catch { error -> emitStreamError(error, "stages") }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val tasksState: StateFlow<UiState<List<VisaTask>>> =
        repository.observeTasks(currentUserId)
            .map<List<VisaTask>, UiState<List<VisaTask>>> { list ->
                val sorted = list.sortedWith(
                    compareBy<VisaTask> { it.completed }
                        .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                )
                UiState.Success(sorted)
            }
            .catch { error -> emitStreamError(error, "tasks") }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val advisorConfig: StateFlow<AdvisorConfig> =
        repository.observeAdvisorConfig(currentUserId)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing advisor config", firestoreError ?: error)
                emit(
                    AdvisorConfig(
                        advisorName = DEFAULT_ADVISOR_NAME,
                        email = ADMIN_EMAIL,
                        phoneNumber = DEFAULT_PHONE_NUMBER,
                        whatsappNumber = DEFAULT_WHATSAPP_NUMBER
                    )
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = AdvisorConfig(
                    advisorName = DEFAULT_ADVISOR_NAME,
                    email = ADMIN_EMAIL,
                    phoneNumber = DEFAULT_PHONE_NUMBER,
                    whatsappNumber = DEFAULT_WHATSAPP_NUMBER
                )
            )

    val myInquiriesState: StateFlow<UiState<List<VisaInquiry>>> =
        repository.observeMyInquiries(currentUserId)
            .map<List<VisaInquiry>, UiState<List<VisaInquiry>>> { list ->
                val sorted = list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                UiState.Success(sorted)
            }
            .catch { error -> emitStreamError(error, "my_inquiries") }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val localLanguageOverride: StateFlow<AppLanguage?> = _localLanguageOverride.asStateFlow()
    val localVisaOverride: StateFlow<String?> = _localVisaOverride.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureProfileExists(
                displayName = initialDisplayName,
                email = initialUserEmail
            )
        }
    }

    private suspend fun kotlinx.coroutines.flow.FlowCollector<UiState<Nothing>>.emitStreamError(
        error: Throwable,
        streamName: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing $streamName", rootError)
        emit(UiState.Error(rootError.message ?: "Failed to load $streamName"))
    }

    fun showMessage(message: String) {
        _snackbarMessage.tryEmit(message)
    }

    fun toggleLanguage(current: AppLanguage) {
        val next = if (current == AppLanguage.EN) AppLanguage.UR else AppLanguage.EN
        _localLanguageOverride.value = next
        viewModelScope.launch {
            val result = repository.updateProfilePreferences(preferredLanguage = next.code)
            if (result.isFailure) {
                _snackbarMessage.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Failed to save language")
            }
        }
    }

    fun setSelectedVisa(visaId: String) {
        _localVisaOverride.value = visaId
        viewModelScope.launch {
            val result = repository.updateProfilePreferences(selectedVisaId = visaId)
            if (result.isFailure) {
                _snackbarMessage.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Failed to update pathway")
            }
        }
    }

    fun updateProfile(displayName: String, targetDate: String, phoneNumber: String = "") {
        viewModelScope.launch {
            val result = repository.updateProfilePreferences(
                displayName = displayName,
                email = initialUserEmail.takeIf { it.isNotBlank() },
                phoneNumber = phoneNumber,
                targetDate = targetDate
            )
            if (result.isSuccess) {
                _snackbarMessage.tryEmit("Profile saved")
            } else {
                _snackbarMessage.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Failed to save profile")
            }
        }
    }

    fun submitInquiry(
        userName: String,
        userPhone: String,
        visaId: String,
        subject: String,
        message: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = repository.submitInquiry(
                userName = userName,
                userEmail = initialUserEmail,
                userPhone = userPhone,
                visaId = visaId,
                subject = subject,
                message = message
            )
            if (result.isSuccess) {
                _snackbarMessage.tryEmit("Message sent to advisor")
                onComplete()
            } else {
                _snackbarMessage.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Failed to send message")
            }
        }
    }

    fun logContactEvent(
        userName: String,
        userPhone: String,
        visaId: String,
        channel: ContactChannel,
        note: String = ""
    ) {
        viewModelScope.launch {
            repository.logContactEvent(
                userName = userName,
                userEmail = initialUserEmail,
                userPhone = userPhone,
                visaId = visaId,
                channel = channel,
                note = note
            )
        }
    }

    fun toggleChecklistItem(visaId: String, itemKey: String, completed: Boolean, note: String? = null) {
        viewModelScope.launch {
            val result = repository.setChecklistItem(
                visaId = visaId,
                itemKey = itemKey,
                completed = completed,
                note = note
            )
            if (result.isFailure) {
                _snackbarMessage.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Could not update checklist item")
            }
        }
    }

    fun cycleStageStatus(visaId: String, stageKey: String, current: StageStatus) {
        val next = when (current) {
            StageStatus.NOT_STARTED -> StageStatus.IN_PROGRESS
            StageStatus.IN_PROGRESS -> StageStatus.COMPLETED
            StageStatus.COMPLETED -> StageStatus.NOT_STARTED
        }
        viewModelScope.launch {
            val result = repository.setStageProgress(
                visaId = visaId,
                stageKey = stageKey,
                status = next
            )
            if (result.isFailure) {
                _snackbarMessage.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Could not update stage")
            }
        }
    }

    fun saveStageStatus(visaId: String, stageKey: String, status: StageStatus, note: String?) {
        viewModelScope.launch {
            val result = repository.setStageProgress(
                visaId = visaId,
                stageKey = stageKey,
                status = status,
                note = note
            )
            if (result.isFailure) {
                _snackbarMessage.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Could not update stage")
            }
        }
    }

    fun addTask(visaId: String, title: String, category: TaskCategory, dueDate: String, note: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val result = repository.addTask(
                visaId = visaId,
                title = title,
                category = category,
                dueDate = dueDate,
                note = note
            )
            if (result.isFailure) {
                _snackbarMessage.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Could not create task")
            }
        }
    }

    fun toggleTaskCompleted(task: VisaTask) {
        viewModelScope.launch {
            val result = repository.updateTask(
                taskId = task.id,
                completed = !task.completed
            )
            if (result.isFailure) {
                _snackbarMessage.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Could not update task")
            }
        }
    }

    fun updateTask(taskId: String, visaId: String, title: String, category: TaskCategory, dueDate: String, note: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val result = repository.updateTask(
                taskId = taskId,
                visaId = visaId,
                title = title,
                category = category,
                dueDate = dueDate,
                note = note
            )
            if (result.isFailure) {
                _snackbarMessage.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Could not update task")
            }
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            val result = repository.deleteTask(taskId)
            if (result.isFailure) {
                _snackbarMessage.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Could not delete task")
            }
        }
    }

    private companion object {
        const val TAG = "GermanyGuideVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
