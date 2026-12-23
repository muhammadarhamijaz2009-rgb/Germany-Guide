package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.LanguageTogglePill
import com.example.ui.theme.HeritageCrimson
import com.example.ui.theme.StatusSuccess
import kotlin.math.roundToInt

@Composable
fun ToolsScreen(
    isUrdu: Boolean,
    activePathway: com.example.model.VisaPathway,
    docsCompleted: Int,
    docsTotal: Int,
    messages: List<com.example.viewmodel.AssistantChatMessage>,
    assistantUiState: com.example.viewmodel.AssistantUiState,
    letterUiState: com.example.viewmodel.LetterUiState,
    generatedLetterText: String,
    defaultUserName: String,
    onSendAssistantMessage: (String) -> Unit,
    onClearAssistantConversation: () -> Unit,
    onDismissAssistantError: () -> Unit,
    onGenerateLetter: (com.example.viewmodel.MotivationLetterRequest) -> Unit,
    onClearLetter: () -> Unit,
    onDismissLetterError: () -> Unit,
    onSendLetterToAdvisor: (visaTitle: String, letterText: String) -> Unit,
    onShowMessage: (String) -> Unit,
    onToggleLanguage: () -> Unit,
    modifier: Modifier = Modifier,
    initialTab: Int = 0,
    onTabChanged: (Int) -> Unit = {}
) {
    var toolTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    val tabs = if (isUrdu) listOf("مشیر", "لیٹر", "پوائنٹس", "لاگت", "انٹرویو")
               else listOf("Advisor", "Letter", "Points", "Cost Calc", "Interview")

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isUrdu) "ویزا ٹولز" else "Visa Tools",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (isUrdu) "مشیر، موٹیویشن لیٹر، پوائنٹس اور لاگت" else "Advisor, motivation letter, points & budget",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            LanguageTogglePill(isUrdu = isUrdu, onToggle = onToggleLanguage)
        }

        SecondaryScrollableTabRow(selectedTabIndex = toolTab, edgePadding = 16.dp) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = toolTab == idx,
                    onClick = {
                        toolTab = idx
                        onTabChanged(idx)
                    },
                    text = { Text(label, maxLines = 1) },
                    modifier = Modifier.testTag("tools_tab_$idx")
                )
            }
        }

        when (toolTab) {
            0 -> VisaAssistantPane(
                isUrdu = isUrdu,
                activePathway = activePathway,
                docsCompleted = docsCompleted,
                docsTotal = docsTotal,
                messages = messages,
                uiState = assistantUiState,
                onSendMessage = onSendAssistantMessage,
                onClearConversation = onClearAssistantConversation,
                onDismissError = onDismissAssistantError
            )
            1 -> MotivationLetterPane(
                isUrdu = isUrdu,
                defaultPathway = activePathway,
                defaultName = defaultUserName,
                uiState = letterUiState,
                generatedText = generatedLetterText,
                onGenerate = onGenerateLetter,
                onClearLetter = onClearLetter,
                onDismissError = onDismissLetterError,
                onSendToAdvisor = onSendLetterToAdvisor,
                onShowMessage = onShowMessage
            )
            2 -> OpportunityPointsCalculator(isUrdu = isUrdu)
            3 -> CostEstimatorSection(isUrdu = isUrdu)
            else -> InterviewGuideSection(isUrdu = isUrdu)
        }
    }
}

@Composable
private fun OpportunityPointsCalculator(isUrdu: Boolean) {
    var hasBasicLang by remember { mutableStateOf(true) }
    var fullRecognition by remember { mutableStateOf(false) }
    var partialRecognition by remember { mutableStateOf(false) }
    var shortageOccupation by remember { mutableStateOf(false) }
    var experienceLevel by remember { mutableIntStateOf(0) } // 0 none, 1=2yrs(+2), 2=5yrs(+3)
    var ageGroup by remember { mutableIntStateOf(0) } // 0=<=35(+2), 1=36-40(+1), 2=>40(0)
    var germanLevel by remember { mutableIntStateOf(0) } // 0 none, 1=A2(+1), 2=B1(+2), 3=B2+(+3)
    var englishC1 by remember { mutableStateOf(false) }
    var priorStayGermany by remember { mutableStateOf(false) }
    var spouseApplying by remember { mutableStateOf(false) }

    val points = (if (partialRecognition) 4 else 0) +
        (if (shortageOccupation) 1 else 0) +
        (when (experienceLevel) { 1 -> 2; 2 -> 3; else -> 0 }) +
        (when (ageGroup) { 0 -> 2; 1 -> 1; else -> 0 }) +
        germanLevel +
        (if (englishC1) 1 else 0) +
        (if (priorStayGermany) 1 else 0) +
        (if (spouseApplying) 1 else 0)

    val eligible = fullRecognition || (hasBasicLang && points >= 6)

    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = if (eligible) StatusSuccess.copy(alpha = 0.14f) else MaterialTheme.colorScheme.tertiaryContainer,
                modifier = Modifier.fillMaxWidth().testTag("points_result_card")
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(if (eligible) StatusSuccess else HeritageCrimson),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (fullRecognition) "★" else "$points",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (eligible) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = if (eligible) StatusSuccess else HeritageCrimson,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = when {
                                    fullRecognition -> if (isUrdu) "مکمل مساوی ڈگری (اہل)" else "Direct Skilled Worker Eligible"
                                    eligible -> if (isUrdu) "اہل ($points/6 پوائنٹس)" else "Eligible ($points / 6 pts)"
                                    else -> if (isUrdu) "مزید پوائنٹس درکار" else "Needs ${6 - points} more pts"
                                },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = if (!hasBasicLang && !fullRecognition) {
                                if (isUrdu) "جرمن A1 یا انگریزی B2 لازمی بنیادی شرط ہے۔" else "Basic gate requires German A1 or English B2."
                            } else {
                                if (isUrdu) "سرکاری چانسن کارٹے معیار پر مبنی تخمینہ۔" else "Official Chancenkarte (§20a) self-assessment estimate."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            ToggleCard(
                title = if (isUrdu) "بنیادی شرط: جرمن A1 یا انگریزی B2" else "Basic Gate: German A1 or English B2",
                checked = hasBasicLang,
                onCheckedChange = { hasBasicLang = it }
            )
            Spacer(Modifier.height(8.dp))
            ToggleCard(
                title = if (isUrdu) "مکمل تسلیم شدہ جرمن/اینابِن مساوی ڈگری (استثنا)" else "Full German degree equivalency (bypasses points)",
                checked = fullRecognition,
                onCheckedChange = { fullRecognition = it }
            )
            Spacer(Modifier.height(8.dp))
            ToggleCard(
                title = if (isUrdu) "جزوی ڈگری تسلیم شدگی (+4)" else "Partial qualification recognition (+4 pts)",
                checked = partialRecognition,
                onCheckedChange = { partialRecognition = it }
            )
            Spacer(Modifier.height(8.dp))
            ToggleCard(
                title = if (isUrdu) "شارٹیج پروفیشن / IT / Engineering (+1)" else "Shortage occupation (IT, Eng, Health) (+1 pt)",
                checked = shortageOccupation,
                onCheckedChange = { shortageOccupation = it }
            )
        }

        item {
            ChipGroupCard(
                title = if (isUrdu) "متعلقہ کام کا تجربہ" else "Work Experience",
                options = listOf(
                    0 to if (isUrdu) "< 2 سال (0)" else "< 2 yrs (0)",
                    1 to if (isUrdu) "2–4 سال (+2)" else "2–4 yrs (+2)",
                    2 to if (isUrdu) "5+ سال (+3)" else "5+ yrs (+3)"
                ),
                selected = experienceLevel,
                onSelect = { experienceLevel = it }
            )
        }

        item {
            ChipGroupCard(
                title = if (isUrdu) "عمر کی حد" else "Age",
                options = listOf(
                    0 to if (isUrdu) "35 یا کم (+2)" else "≤ 35 (+2)",
                    1 to if (isUrdu) "36–40 (+1)" else "36–40 (+1)",
                    2 to if (isUrdu) "41+ (0)" else "41+ (0)"
                ),
                selected = ageGroup,
                onSelect = { ageGroup = it }
            )
        }

        item {
            ChipGroupCard(
                title = if (isUrdu) "جرمن زبان کا لیول" else "German Language Level",
                options = listOf(
                    0 to "A1 / 0",
                    1 to "A2 (+1)",
                    2 to "B1 (+2)",
                    3 to "B2+ (+3)"
                ),
                selected = germanLevel,
                onSelect = { germanLevel = it }
            )
        }

        item {
            ToggleCard(
                title = if (isUrdu) "انگریزی C1 یا اوپر (+1)" else "English C1 or higher (+1 pt)",
                checked = englishC1,
                onCheckedChange = { englishC1 = it }
            )
            Spacer(Modifier.height(8.dp))
            ToggleCard(
                title = if (isUrdu) "گزشتہ 5 سال میں جرمنی میں 6 ماہ قیام (+1)" else "Stayed 6+ months in Germany (last 5 yrs) (+1 pt)",
                checked = priorStayGermany,
                onCheckedChange = { priorStayGermany = it }
            )
            Spacer(Modifier.height(8.dp))
            ToggleCard(
                title = if (isUrdu) "اہل شریک حیات کے ساتھ درخواست (+1)" else "Applying with qualifying spouse (+1 pt)",
                checked = spouseApplying,
                onCheckedChange = { spouseApplying = it }
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CostEstimatorSection(isUrdu: Boolean) {
    var rateType by remember { mutableIntStateOf(0) } // 0=Student 992, 1=OppCard/Lang 1091
    var months by remember { mutableFloatStateOf(12f) }
    val monthlyEur = if (rateType == 0) 992 else 1091
    val monthsInt = months.roundToInt()
    val blockedTotal = monthlyEur * monthsInt
    val visaFee = 75
    val providerFee = 100
    val insurance = 135
    val translationBuffer = 160
    val grandTotal = blockedTotal + visaFee + providerFee + insurance + translationBuffer

    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isUrdu) "بلاکڈ اکاؤنٹ کی قسم" else "Blocked Account Standard",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = rateType == 0,
                            onClick = { rateType = 0 },
                            label = { Text(if (isUrdu) "اسٹوڈنٹ (€992)" else "Student (€992/mo)") },
                            modifier = Modifier.testTag("cost_type_student")
                        )
                        FilterChip(
                            selected = rateType == 1,
                            onClick = { rateType = 1 },
                            label = { Text(if (isUrdu) "چانسن/کورس (€1,091)" else "§20a / §16f (€1,091)") },
                            modifier = Modifier.testTag("cost_type_opp")
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = if (isUrdu) "مدت: $monthsInt ماہ" else "Duration: $monthsInt months",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Slider(
                        value = months,
                        onValueChange = { months = it },
                        valueRange = 3f..12f,
                        steps = 8
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CostLine(if (isUrdu) "بلاکڈ اکاؤنٹ ($monthsInt × €$monthlyEur)" else "Blocked Account ($monthsInt × €$monthlyEur)", "€$blockedTotal")
                    CostLine(if (isUrdu) "قومی ویزا فیس (ایمبیسی)" else "National Visa Fee (Embassy)", "€$visaFee")
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        CostLine(if (isUrdu) "بلاکڈ اکاؤنٹ کمپنی فیس (تخمینہ)" else "Blocked Account Company Fee (est.)", "€$providerFee")
                        Text(
                            text = if (isUrdu) "Expatrio / Fintiba / Coracle کی ون ٹائم فیس — اس ایپ کی فیس نہیں"
                            else "One-time fee paid to Expatrio/Fintiba/Coracle — not this app",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    CostLine(if (isUrdu) "ہیلتھ / ٹریول انشورنس (پہلا ماہ)" else "Health / Travel Insurance (1st mo)", "€$insurance")
                    CostLine(if (isUrdu) "تصدیق اور ترجمہ (تخمینہ)" else "Attestation & Translation (est.)", "€$translationBuffer")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isUrdu) "کل تخمینی لاگت" else "Estimated Total",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "€$grandTotal",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Calculate, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (isUrdu) "ایمبیسی اور ایکسچینج ریٹ وقت کے ساتھ بدل سکتے ہیں۔ روانگی سے پہلے سرکاری ریٹس ضرور چیک کریں۔"
                        else "Amounts are 2025/2026 planning estimates; always verify final figures on your local German embassy checklist.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun InterviewGuideSection(isUrdu: Boolean) {
    val questions = listOf(
        Triple(
            if (isUrdu) "آپ نے جرمنی اور یہی پروگرام کیوں منتخب کیا؟" else "Why did you choose Germany and this exact program?",
            if (isUrdu) "اپنی پچھلی ڈگری کا لنک نئے پروگرام کے مخصوص ماڈیولز سے جوڑیں۔" else "Connect your prior education/work to specific modules in the German syllabus.",
            "Student / Language"
        ),
        Triple(
            if (isUrdu) "آپ اپنے قیام اور تعلیم کے اخراجات کیسے پورے کریں گے؟" else "How will you finance your stay and studies?",
            if (isUrdu) "بلاکڈ اکاؤنٹ رقم (€992 یا €1,091 ماہانہ)، اسپانسر یا اسکالرشپ کی واضح تفصیل بتائیں۔" else "State your exact blocked account amount, provider, or sponsor/scholarship proof clearly.",
            "All Pathways"
        ),
        Triple(
            if (isUrdu) "جرمنی میں قیام کے دوران رہائش کا کیا بندوبست ہے؟" else "Where will you stay upon arrival in Germany?",
            if (isUrdu) "شہر کا نام، ہاسٹل/فلیٹ کی عارضی بکنگ یا کمپنی رہائش کی تصدیق تیار رکھیں۔" else "Know your destination city, postal code, and temporary housing or employer confirmation.",
            "All Pathways"
        ),
        Triple(
            if (isUrdu) "کورس یا جاب سیکر ویزا کے بعد آپ کا کیا منصوبہ ہے؟" else "What are your plans after completing the program or job search?",
            if (isUrdu) "ہدف شدہ صنعتوں، ممکنہ کمپنیوں اور حقیقت پسندانہ کیریئر اہداف پر بات کریں۔" else "Outline realistic career goals, target industries, and how German qualifications help you.",
            "Opportunity / Student"
        )
    )

    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(questions) { (q, a, badge) ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.QuestionAnswer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(text = q, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(6.dp))
                    Text(text = a, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun ToggleCard(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(12.dp))
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun ChipGroupCard(
    title: String,
    options: List<Pair<Int, String>>,
    selected: Int,
    onSelect: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                options.forEach { (id, label) ->
                    FilterChip(
                        selected = selected == id,
                        onClick = { onSelect(id) },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CostLine(label: String, amount: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = amount, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
    }
}
