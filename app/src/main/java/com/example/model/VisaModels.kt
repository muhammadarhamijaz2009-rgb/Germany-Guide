package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val ADMIN_EMAIL = "muhammadarhamijaz2009@gmail.com"
const val DEFAULT_ADVISOR_NAME = "Muhammad Arham"
const val DEFAULT_PHONE_NUMBER = "+923158728953"
const val DEFAULT_WHATSAPP_NUMBER = "+923158728953"

data class LocalizedText(
    val en: String,
    val ur: String
) {
    fun get(isUrdu: Boolean): String = if (isUrdu) ur else en
}

enum class AppLanguage(val code: String, val label: String) {
    EN("en", "English"),
    UR("ur", "اردو");

    companion object {
        fun fromCode(raw: String?): AppLanguage =
            entries.firstOrNull { it.code == raw } ?: EN
    }
}

enum class ThemeMode(val key: String, val label: LocalizedText) {
    SYSTEM("system", LocalizedText("Device Default", "ڈیوائس کے مطابق")),
    LIGHT("light", LocalizedText("Day Mode", "ڈے موڈ")),
    DARK("dark", LocalizedText("Night Mode", "نائٹ موڈ"));

    companion object {
        fun fromKey(raw: String?): ThemeMode =
            entries.firstOrNull { it.key == raw } ?: SYSTEM
    }
}

enum class StageStatus(val key: String) {
    NOT_STARTED("NOT_STARTED"),
    IN_PROGRESS("IN_PROGRESS"),
    COMPLETED("COMPLETED");

    companion object {
        fun fromKey(raw: String?): StageStatus =
            entries.firstOrNull { it.key == raw } ?: NOT_STARTED
    }
}

enum class TaskCategory(val key: String, val label: LocalizedText) {
    DOCUMENT("DOCUMENT", LocalizedText("Document", "دستاویز")),
    APPOINTMENT("APPOINTMENT", LocalizedText("Appointment", "اپوائنٹمنٹ")),
    FINANCE("FINANCE", LocalizedText("Finance", "مالیات")),
    LANGUAGE("LANGUAGE", LocalizedText("Language", "زبان")),
    GENERAL("GENERAL", LocalizedText("General", "عمومی"));

    companion object {
        fun fromKey(raw: String?): TaskCategory =
            entries.firstOrNull { it.key == raw } ?: GENERAL
    }
}

enum class InquiryStatus(val key: String, val label: LocalizedText) {
    OPEN("OPEN", LocalizedText("Open", "زیر التوا")),
    REPLIED("REPLIED", LocalizedText("Replied", "جواب دیا گیا")),
    CLOSED("CLOSED", LocalizedText("Closed", "مکمل"));

    companion object {
        fun fromKey(raw: String?): InquiryStatus =
            entries.firstOrNull { it.key == raw } ?: OPEN
    }
}

enum class ContactChannel(val key: String, val label: LocalizedText) {
    WHATSAPP("WHATSAPP", LocalizedText("WhatsApp", "واٹس ایپ")),
    CALL("CALL", LocalizedText("Phone Call", "فون کال")),
    EMAIL("EMAIL", LocalizedText("Gmail", "جی میل"));

    companion object {
        fun fromKey(raw: String?): ContactChannel =
            entries.firstOrNull { it.key == raw } ?: WHATSAPP
    }
}

data class VisaChecklistDef(
    val key: String,
    val title: LocalizedText,
    val description: LocalizedText,
    val tip: LocalizedText,
    val required: Boolean = true
)

data class VisaStageDef(
    val key: String,
    val stepNumber: Int,
    val title: LocalizedText,
    val summary: LocalizedText,
    val durationEstimate: LocalizedText
)

data class VisaFaqDef(
    val question: LocalizedText,
    val answer: LocalizedText
)

data class EmployerPortalDef(
    val name: String,
    val url: String,
    val description: LocalizedText
)

data class ContractStepDef(
    val stepNumber: Int,
    val title: LocalizedText,
    val detail: LocalizedText
)

data class EmployerContractGuide(
    val headline: LocalizedText,
    val intro: LocalizedText,
    val steps: List<ContractStepDef>,
    val portals: List<EmployerPortalDef>,
    val requiredDocs: List<LocalizedText>,
    val warning: LocalizedText,
    val sampleOutreachEn: String
)

data class VisaPathway(
    val id: String,
    val code: String,
    val title: LocalizedText,
    val subtitle: LocalizedText,
    val overview: LocalizedText,
    val processingTime: LocalizedText,
    val financialRequirement: LocalizedText,
    val languageRequirement: LocalizedText,
    val visaFeeEur: Int,
    val blockedAccountRequiredEur: Int,
    val eligibilityPoints: List<LocalizedText>,
    val stages: List<VisaStageDef>,
    val checklist: List<VisaChecklistDef>,
    val faqs: List<VisaFaqDef>,
    val contractGuide: EmployerContractGuide? = null
)

// --- Firestore Persisted Models (Strict @Keep, @IgnoreExtraProperties, @DocumentId, Defaults) ---

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val preferredLanguage: String = "en",
    val selectedVisaId: String = "student",
    val targetDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChecklistProgress(
    @DocumentId val id: String = "",
    val visaId: String = "",
    val itemKey: String = "",
    val completed: Boolean = false,
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StageProgress(
    @DocumentId val id: String = "",
    val visaId: String = "",
    val stageKey: String = "",
    val status: String = StageStatus.NOT_STARTED.key,
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VisaTask(
    @DocumentId val id: String = "",
    val userId: String = "",
    val visaId: String = "student",
    val title: String = "",
    val category: String = TaskCategory.GENERAL.key,
    val dueDate: String = "",
    val note: String = "",
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdvisorConfig(
    @DocumentId val id: String = "",
    val advisorName: String = DEFAULT_ADVISOR_NAME,
    val email: String = ADMIN_EMAIL,
    val phoneNumber: String = DEFAULT_PHONE_NUMBER,
    val whatsappNumber: String = DEFAULT_WHATSAPP_NUMBER,
    val note: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VisaInquiry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val userPhone: String = "",
    val visaId: String = "student",
    val subject: String = "",
    val message: String = "",
    val status: String = InquiryStatus.OPEN.key,
    val adminReply: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ContactEvent(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val userPhone: String = "",
    val visaId: String = "student",
    val channel: String = ContactChannel.WHATSAPP.key,
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class ClientDetailSnapshot(
    val profile: UserProfile,
    val checklist: List<ChecklistProgress> = emptyList(),
    val stages: List<StageProgress> = emptyList(),
    val tasks: List<VisaTask> = emptyList()
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
