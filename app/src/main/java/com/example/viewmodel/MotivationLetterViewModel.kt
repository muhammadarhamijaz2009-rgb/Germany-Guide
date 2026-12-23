package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.LocalizedText
import com.example.model.VisaPathway
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val LETTER_TAG = "MotivationLetterVM"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

enum class LetterLanguage(val code: String, val label: LocalizedText) {
    ENGLISH("en", LocalizedText("English", "انگریزی (English)")),
    GERMAN("de", LocalizedText("German (Deutsch)", "جرمن (Deutsch)"))
}

enum class LetterTone(val promptName: String, val label: LocalizedText) {
    FORMAL("formal German embassy style", LocalizedText("Embassy Formal", "ایمبیسی فارمل")),
    ACADEMIC("structured academic and analytical style", LocalizedText("Academic", "اکیڈمک")),
    CONFIDENT("confident, clear, and goal-driven style", LocalizedText("Confident", "پُراعتماد"))
}

data class MotivationLetterRequest(
    val pathway: VisaPathway,
    val fullName: String,
    val originCityCountry: String,
    val targetInstitutionOrCity: String,
    val targetProgramOrRole: String,
    val backgroundSummary: String,
    val languageLevel: String,
    val letterLanguage: LetterLanguage,
    val tone: LetterTone
)

sealed interface LetterUiState {
    data object Idle : LetterUiState
    data object Loading : LetterUiState
    data object Streaming : LetterUiState
    data class Success(val text: String) : LetterUiState
    data class Error(val message: String) : LetterUiState
}

class MotivationLetterViewModel : ViewModel() {

    private val systemInstruction: Content = content {
        text(
            "You are an expert German visa and university admissions writer. " +
                "Write authentic, natural, embassy-ready Motivation Letters (Motivationsschreiben) tailored strictly " +
                "to the applicant's selected Germany visa category (§16b Student, §16a Ausbildung, §16f Language Course, " +
                "§20a Opportunity Card, §18g EU Blue Card, or §28/§30 Family Reunion). " +
                "Output ONLY the finished letter — clean header placeholders (Date, Recipient), salutation, " +
                "well-structured paragraphs (around 450–650 words, fitting cleanly on 1 to 1.5 A4 pages), and formal sign-off. " +
                "Do not add extra meta commentary or markdown code fences. Never invent fake institutions, employers, or grades; " +
                "if a detail is left blank, write a clean bracketed placeholder like [University Name] so the applicant can customize it."
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW minimizes latency safely.
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val _uiState = MutableStateFlow<LetterUiState>(LetterUiState.Idle)
    val uiState: StateFlow<LetterUiState> = _uiState.asStateFlow()

    private val _generatedText = MutableStateFlow("")
    val generatedText: StateFlow<String> = _generatedText.asStateFlow()

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_REGEX.containsMatchIn(message) ||
                TRANSIENT_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(LETTER_TAG, "Primary model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(LETTER_TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun generateLetter(request: MotivationLetterRequest, isUrduUi: Boolean) {
        if (_uiState.value is LetterUiState.Loading || _uiState.value is LetterUiState.Streaming) return

        val prompt = buildString {
            appendLine("Write a complete, embassy-ready Motivation Letter in ${if (request.letterLanguage == LetterLanguage.GERMAN) "formal German (Deutsch)" else "clear formal English"}.")
            appendLine("Visa Category: ${request.pathway.title.en} (${request.pathway.code})")
            appendLine("Tone: ${request.tone.promptName}")
            appendLine("Applicant Name: ${request.fullName.ifBlank { "[Your Full Name]" }}")
            appendLine("Applicant City & Country: ${request.originCityCountry.ifBlank { "[City, Country]" }}")
            appendLine("Target Institution / Company / City in Germany: ${request.targetInstitutionOrCity.ifBlank { "[Target University / Employer / City]" }}")
            appendLine("Target Program / Job Role / Course: ${request.targetProgramOrRole.ifBlank { "[Program / Job / Course Title]" }}")
            appendLine("Education, Work Experience & Achievements: ${request.backgroundSummary.ifBlank { "[Summarize your degrees, work experience, and key projects]" }}")
            appendLine("Language Proficiency: ${request.languageLevel.ifBlank { "[e.g. IELTS 6.5 / German B1]" }}")
            appendLine()
            appendLine("Category-specific requirements to address naturally:")
            appendLine(
                when (request.pathway.id) {
                    "student" -> "- Connect prior academic background directly to the chosen German degree modules.\n- Explain why Germany (research quality, practical focus, affordable tuition) and why this specific university.\n- Briefly mention financial readiness (blocked account / sponsor) and realistic post-graduation career plans."
                    "duales_studium" -> "- Explain why combining an accredited German university degree with practical company training fits your goals.\n- Connect your school/academic background, projects, and work ethic to the partner company and field.\n- Highlight university eligibility (HZB/VPD), German B2/C1 (or English if applicable), and commitment to completing both theory and practice phases."
                    "ausbildung" -> "- Show genuine hands-on passion for this exact vocational trade and training company.\n- Highlight relevant schooling, internships, discipline, and German language readiness.\n- Explain long-term commitment to completing the full Ausbildung training."
                    "language_course" -> "- Clearly justify why an intensive German language course in Germany (18+ hours/week) is necessary right now.\n- Connect it to a concrete next goal (e.g., university admission, Studienkolleg, Ausbildung, or career growth).\n- Confirm financial self-sufficiency."
                    "opportunity_card" -> "- Present strong employability matching Germany's labor market needs and your qualifications.\n- Outline a concrete 12-month job search plan (target sectors, cities, networking, skill recognition).\n- Reassure financial coverage via blocked account or part-time work rights."
                    "eu_blue_card" -> "- Highlight measurable professional achievements matching the German job offer and company mission.\n- Confirm degree alignment and readiness to integrate quickly into the team and life in Germany."
                    "family_reunion" -> "- Express sincere intent to establish a stable family life together in Germany.\n- Mention spouse/family ties, basic German language commitment (A1 or exemption if applicable), and smooth social integration plans."
                    else -> "- Clearly state purpose of stay, qualifications, preparation, and future goals in Germany."
                }
            )
        }

        _uiState.value = LetterUiState.Loading
        _generatedText.value = ""

        viewModelScope.launch {
            try {
                val result = runWithFallback { model ->
                    val sb = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            sb.append(delta)
                            _generatedText.value = sb.toString()
                            _uiState.value = LetterUiState.Streaming
                        }
                    }
                    sb.toString()
                }
                if (result.isNotBlank()) {
                    _generatedText.value = result
                    _uiState.value = LetterUiState.Success(result)
                } else {
                    _uiState.value = LetterUiState.Error(
                        if (isUrduUi) "لیٹر تیار نہیں ہو سکا۔ دوبارہ کوشش کریں۔"
                        else "Could not generate the letter. Please try again."
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(LETTER_TAG, "Motivation letter generation timed out", e)
                _uiState.value = LetterUiState.Error(
                    if (isUrduUi) "وقت ختم ہو گیا۔ دوبارہ کوشش کریں۔"
                    else "Request timed out. Please try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(LETTER_TAG, "Motivation letter generation failed", e)
                _uiState.value = LetterUiState.Error(
                    e.localizedMessage ?: if (isUrduUi) "لیٹر بنانے میں مسئلہ پیش آیا۔ دوبارہ کوشش کریں۔"
                    else "Unable to generate the letter right now. Please try again."
                )
            }
        }
    }

    fun clearLetter() {
        _generatedText.value = ""
        _uiState.value = LetterUiState.Idle
    }

    fun dismissError() {
        if (_uiState.value is LetterUiState.Error) {
            _uiState.value = if (_generatedText.value.isNotBlank()) {
                LetterUiState.Success(_generatedText.value)
            } else {
                LetterUiState.Idle
            }
        }
    }
}
