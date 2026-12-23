package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GermanyGuideRepository
import com.example.model.ClientDetailSnapshot
import com.example.model.ContactEvent
import com.example.model.InquiryStatus
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.VisaInquiry
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
    private val repository: GermanyGuideRepository,
    private val adminUid: String
) : ViewModel() {

    val allUsersState: StateFlow<UiState<List<UserProfile>>> =
        repository.observeAllUsers(adminUid)
            .map<List<UserProfile>, UiState<List<UserProfile>>> { list ->
                UiState.Success(list.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) })
            }
            .catch { error -> emitStreamError(error, "all_users") }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val allInquiriesState: StateFlow<UiState<List<VisaInquiry>>> =
        repository.observeAllInquiries(adminUid)
            .map<List<VisaInquiry>, UiState<List<VisaInquiry>>> { list ->
                val sorted = list.sortedWith(
                    compareBy<VisaInquiry> { if (it.status == InquiryStatus.OPEN.key) 0 else 1 }
                        .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                )
                UiState.Success(sorted)
            }
            .catch { error -> emitStreamError(error, "all_inquiries") }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val contactEventsState: StateFlow<UiState<List<ContactEvent>>> =
        repository.observeContactEvents(adminUid)
            .map<List<ContactEvent>, UiState<List<ContactEvent>>> { list ->
                UiState.Success(list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) })
            }
            .catch { error -> emitStreamError(error, "contact_events") }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private val _selectedClientState = MutableStateFlow<UiState<ClientDetailSnapshot>?>(null)
    val selectedClientState: StateFlow<UiState<ClientDetailSnapshot>?> = _selectedClientState.asStateFlow()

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

    fun inspectClient(profile: UserProfile) {
        _selectedClientState.value = UiState.Loading
        viewModelScope.launch {
            val result = repository.fetchClientDetail(profile)
            _selectedClientState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.localizedMessage ?: "Failed to load applicant details") }
            )
        }
    }

    fun clearSelectedClient() {
        _selectedClientState.value = null
    }

    fun saveAdvisorConfig(
        advisorName: String,
        email: String,
        phoneNumber: String,
        whatsappNumber: String,
        note: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.saveAdvisorConfig(
                advisorName = advisorName,
                email = email,
                phoneNumber = phoneNumber,
                whatsappNumber = whatsappNumber,
                note = note
            )
            if (result.isSuccess) {
                onResult(true, "Contact details saved")
            } else {
                onResult(false, result.exceptionOrNull()?.localizedMessage ?: "Could not save contact settings")
            }
        }
    }

    fun replyToInquiry(
        inquiryId: String,
        reply: String,
        status: InquiryStatus,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.replyToInquiry(
                inquiryId = inquiryId,
                adminReply = reply,
                status = status
            )
            if (result.isSuccess) {
                onResult(true, "Reply saved")
            } else {
                onResult(false, result.exceptionOrNull()?.localizedMessage ?: "Failed to save reply")
            }
        }
    }

    fun deleteContactEvent(eventId: String, onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            val result = repository.deleteContactEvent(eventId)
            if (result.isSuccess) {
                onResult(true, "Alert cleared")
            } else {
                onResult(false, result.exceptionOrNull()?.localizedMessage ?: "Could not delete alert")
            }
        }
    }

    private companion object {
        const val TAG = "AdminViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
