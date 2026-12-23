package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VisaGuideCatalog
import com.example.model.VisaPathway
import com.example.ui.theme.HeritageCrimson
import com.example.ui.theme.InkObsidian
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.WarmGold
import com.example.viewmodel.LetterLanguage
import com.example.viewmodel.LetterTone
import com.example.viewmodel.LetterUiState
import com.example.viewmodel.MotivationLetterRequest

@Composable
fun MotivationLetterPane(
    isUrdu: Boolean,
    defaultPathway: VisaPathway,
    defaultName: String,
    uiState: LetterUiState,
    generatedText: String,
    onGenerate: (MotivationLetterRequest) -> Unit,
    onClearLetter: () -> Unit,
    onDismissError: () -> Unit,
    onSendToAdvisor: (visaTitle: String, letterText: String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var mode by remember { mutableIntStateOf(0) } // 0 = Generator, 1 = How-To Guide
    var selectedVisaId by remember(defaultPathway.id) { mutableStateOf(defaultPathway.id) }
    val selectedPathway = remember(selectedVisaId) { VisaGuideCatalog.findById(selectedVisaId) }

    var fullName by remember(defaultName) { mutableStateOf(defaultName) }
    var originCity by remember { mutableStateOf("") }
    var targetInstitution by remember { mutableStateOf("") }
    var targetProgram by remember { mutableStateOf("") }
    var background by remember { mutableStateOf("") }
    var languageLevel by remember { mutableStateOf("") }
    var letterLang by remember { mutableStateOf(LetterLanguage.ENGLISH) }
    var tone by remember { mutableStateOf(LetterTone.FORMAL) }

    val isBusy = uiState is LetterUiState.Loading || uiState is LetterUiState.Streaming

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Mode Switcher: Write Letter vs How to Write
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = mode == 0,
                    onClick = { mode = 0 },
                    leadingIcon = {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text(if (isUrdu) "لیٹر بنائیں" else "Write My Letter") },
                    modifier = Modifier.weight(1f).testTag("letter_mode_builder")
                )
                FilterChip(
                    selected = mode == 1,
                    onClick = { mode = 1 },
                    leadingIcon = {
                        Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text(if (isUrdu) "کیسے لکھیں (گائیڈ)" else "How to Write") },
                    modifier = Modifier.weight(1f).testTag("letter_mode_guide")
                )
            }
        }

        // Visa Category Selector (shared across both Generator & Guide!)
        item {
            Text(
                text = if (isUrdu) "ویزا کیٹیگری منتخب کریں" else "Select Visa Category",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(VisaGuideCatalog.allPathways, key = { it.id }) { p ->
                    FilterChip(
                        selected = p.id == selectedVisaId,
                        onClick = { selectedVisaId = p.id },
                        label = { Text("${p.title.get(isUrdu).substringBefore(" ")} (${p.code})", maxLines = 1) },
                        modifier = Modifier.testTag("letter_visa_${p.id}")
                    )
                }
            }
        }

        if (mode == 1) {
            // --- HOW TO WRITE GUIDE ---
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = InkObsidian,
                    border = androidx.compose.foundation.BorderStroke(1.dp, WarmGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = WarmGold)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isUrdu) "${selectedPathway.title.ur} کے لیے خاص نکات" else "Key Focus for ${selectedPathway.title.en}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = categorySpecificGuideTip(selectedPathway.id, isUrdu),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }

            items(buildStructureSteps(isUrdu)) { (stepNum, title, desc) ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$stepNum",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Spacer(Modifier.height(4.dp))
                            Text(text = desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Warning, contentDescription = null, tint = HeritageCrimson, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isUrdu) "عام غلطیوں سے بچیں" else "Common Mistakes to Avoid",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        Text(
                            text = if (isUrdu) {
                                "• انٹرنیٹ سے کاپی پیسٹ کیا ہوا لیٹر ہرگز استعمال نہ کریں۔\n" +
                                    "• 2 صفحات سے لمبا نہ لکھیں (1 سے 1.5 A4 صفحہ بہترین ہے)۔\n" +
                                    "• تاریخیں اور کورس کا نام اپنی CV اور ایڈمیشن لیٹر سے میچ کریں۔\n" +
                                    "• آخر میں شہر، تاریخ اور اپنا دستخط (Signature) ضرور شامل کریں۔"
                            } else {
                                "• Never submit a generic copy-pasted template.\n" +
                                    "• Keep it crisp: 1 to 1.5 A4 pages (450–650 words).\n" +
                                    "• Match all dates, degrees, and names strictly with your CV and admission/offer letter.\n" +
                                    "• Always end with City, Date, and your handwritten/digital signature."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { mode = 0 },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (isUrdu) "اب اپنا لیٹر تیار کریں" else "Build My Letter Now")
                }
            }
        } else {
            // --- AI MOTIVATION LETTER GENERATOR ---
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isUrdu) "اپنی تفصیلات درج کریں" else "Your Application Details",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = if (isUrdu) "جتنی واضح تفصیل دیں گے، اتنا ہی مضبوط اور اصلی موٹیویشن لیٹر بنے گا۔"
                            else "The more specific details you enter, the more tailored and convincing your letter will be.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { if (it.length <= 100) fullName = it },
                            label = { Text(if (isUrdu) "پورا نام" else "Full Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("letter_name_input")
                        )
                        OutlinedTextField(
                            value = originCity,
                            onValueChange = { if (it.length <= 100) originCity = it },
                            label = { Text(if (isUrdu) "آپ کا شہر اور ملک" else "Your City & Country") },
                            placeholder = { Text(if (isUrdu) "مثلاً: لاہور، پاکستان" else "e.g. Lahore, Pakistan") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = targetInstitution,
                            onValueChange = { if (it.length <= 140) targetInstitution = it },
                            label = { Text(if (isUrdu) "یونیورسٹی / کمپنی / جرمن شہر" else "German University / Employer / City") },
                            placeholder = { Text(if (isUrdu) "مثلاً: TU Munich / Berlin" else "e.g. TU Munich / Siemens Berlin") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("letter_target_input")
                        )
                        OutlinedTextField(
                            value = targetProgram,
                            onValueChange = { if (it.length <= 140) targetProgram = it },
                            label = { Text(if (isUrdu) "پروگرام / کورس / جاب رول" else "Program / Course / Job Role") },
                            placeholder = { Text(if (isUrdu) "مثلاً: M.Sc. Computer Science" else "e.g. M.Sc. Data Science / IT Specialist") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("letter_program_input")
                        )
                        OutlinedTextField(
                            value = background,
                            onValueChange = { if (it.length <= 800) background = it },
                            label = { Text(if (isUrdu) "تعلیم، تجربہ اور کامیابیاں" else "Education, Experience & Key Strengths") },
                            placeholder = {
                                Text(
                                    if (isUrdu) "مثلاً: BS Computer Science (3.5 CGPA)، 2 سال ڈویلپر تجربہ..."
                                    else "e.g. BS CS (3.5 GPA), 2 yrs Android dev experience, graduation project..."
                                )
                            },
                            minLines = 3,
                            maxLines = 5,
                            modifier = Modifier.fillMaxWidth().testTag("letter_background_input")
                        )
                        OutlinedTextField(
                            value = languageLevel,
                            onValueChange = { if (it.length <= 100) languageLevel = it },
                            label = { Text(if (isUrdu) "زبان کی مہارت (IELTS / German)" else "Language Level (IELTS / German)") },
                            placeholder = { Text("e.g. IELTS 7.0, German A2") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = if (isUrdu) "لیٹر کی زبان" else "Letter Language",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LetterLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = letterLang == lang,
                                    onClick = { letterLang = lang },
                                    label = { Text(lang.label.get(isUrdu)) }
                                )
                            }
                        }

                        Text(
                            text = if (isUrdu) "انداز (Tone)" else "Tone",
                            style = MaterialTheme.typography.labelLarge
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(LetterTone.entries) { t ->
                                FilterChip(
                                    selected = tone == t,
                                    onClick = { tone = t },
                                    label = { Text(t.label.get(isUrdu)) }
                                )
                            }
                        }

                        Button(
                            onClick = {
                                onGenerate(
                                    MotivationLetterRequest(
                                        pathway = selectedPathway,
                                        fullName = fullName.trim(),
                                        originCityCountry = originCity.trim(),
                                        targetInstitutionOrCity = targetInstitution.trim(),
                                        targetProgramOrRole = targetProgram.trim(),
                                        backgroundSummary = background.trim(),
                                        languageLevel = languageLevel.trim(),
                                        letterLanguage = letterLang,
                                        tone = tone
                                    )
                                )
                            },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("letter_generate_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(if (isUrdu) "لیٹر لکھا جا رہا ہے..." else "Writing your letter...")
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(if (isUrdu) "موٹیویشن لیٹر تیار کریں" else "Generate Motivation Letter")
                            }
                        }
                    }
                }
            }

            if (uiState is LetterUiState.Error) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = uiState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onDismissError) {
                                Text(if (isUrdu) "بند" else "OK")
                            }
                        }
                    }
                }
            }

            if (generatedText.isNotBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp,
                        modifier = Modifier.fillMaxWidth().testTag("letter_output_card")
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(InkObsidian),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Description, contentDescription = null, tint = WarmGold, modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = if (isUrdu) "تیار شدہ موٹیویشن لیٹر" else "Generated Motivation Letter",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                        Text(
                                            text = "${selectedPathway.code} • ${letterLang.label.en}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                                if (uiState is LetterUiState.Success) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = StatusSuccess)
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                            Text(
                                text = generatedText,
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(Modifier.height(14.dp))
                            HorizontalDivider()
                            Spacer(Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("Motivation Letter", generatedText))
                                        onShowMessage(if (isUrdu) "لیٹر کاپی ہو گیا!" else "Letter copied to clipboard!")
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("letter_copy_button")
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isUrdu) "کاپی" else "Copy", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = {
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, "Motivation Letter - ${selectedPathway.title.en}")
                                            putExtra(Intent.EXTRA_TEXT, generatedText)
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "Share Motivation Letter"))
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("letter_share_button")
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isUrdu) "شیئر" else "Share", maxLines = 1)
                                }
                            }

                            Spacer(Modifier.height(8.dp))

                            Button(
                                onClick = { onSendToAdvisor(selectedPathway.title.en, generatedText) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("letter_email_advisor_button")
                            ) {
                                Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(if (isUrdu) "ریویو کے لیے مشیر کو جی میل کریں" else "Email Draft to Advisor for Review")
                            }

                            TextButton(
                                onClick = onClearLetter,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (isUrdu) "صاف کریں / نیا لکھیں" else "Clear & Start Over")
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun categorySpecificGuideTip(visaId: String, isUrdu: Boolean): String = when (visaId) {
    "student" -> if (isUrdu) {
        "اسٹوڈنٹ ویزا میں واضح کریں کہ آپ کی پچھلی ڈگری نئے پروگرام سے کیسے جڑتی ہے، جرمنی اور یہی یونیورسٹی کیوں منتخب کی، اور ڈگری کے بعد آپ کے اہداف کیا ہیں۔"
    } else {
        "Connect your previous degree directly to specific German modules, explain why Germany and this exact university fit you, and note financial readiness plus post-study plans."
    }
    "duales_studium" -> if (isUrdu) {
        "ڈول اسٹوڈیم میں پڑھائی اور عملی ملازمت کے امتزاج میں اپنی دلچسپی، کمپنی کی قدر، مضبوط جرمن زبان (B2/C1) اور دونوں ذمہ داریاں سنبھالنے کی صلاحیت نمایاں کریں۔"
    } else {
        "Highlight why combining academic theory with hands-on company work excites you, connect your schooling/skills to the partner company's field, and confirm German B2/C1 readiness."
    }
    "ausbildung" -> if (isUrdu) {
        "آؤسبِلڈونگ میں اس شعبے میں عملی دلچسپی، محنت، جرمن زبان کی تیاری اور کمپنی میں طویل مدت تک تربیت مکمل کرنے کا عزم دکھائیں۔"
    } else {
        "Highlight hands-on interest in the specific vocational trade, relevant schooling or internships, German language effort, and full commitment to completing the training."
    }
    "language_course" -> if (isUrdu) {
        "واضح کریں کہ جرمنی میں ہفتے میں 18+ گھنٹے کا زبان کورس ابھی کیوں ضروری ہے اور اس کے بعد آپ کا اگلا قدم (ڈگری، آؤسبِلڈونگ یا کیریئر) کیا ہوگا۔"
    } else {
        "Justify why an intensive course (18+ hrs/week) inside Germany is necessary now, and link it clearly to your next step (university, Ausbildung, or career)."
    }
    "opportunity_card" -> if (isUrdu) {
        "چانسن کارٹے میں اپنی مہارتیں، جرمن مارکیٹ کی طلب، 12 ماہ کا واضح جاب سرچ پلان اور بلاکڈ اکاؤنٹ کی تیاری نمایاں کریں۔"
    } else {
        "Showcase employable skills matching German labor demand, outline a concrete 12-month job search plan (target sectors/cities), and confirm financial coverage."
    }
    "eu_blue_card" -> if (isUrdu) {
        "بلو کارڈ میں اپنے پیشہ ورانہ تجربے، کامیابیوں اور جرمن کمپنی کے جاب آفر کے ساتھ اپنی قابلیت کے تعلق کو مختصر مگر مضبوط انداز میں بیان کریں۔"
    } else {
        "Highlight measurable work achievements that align with your German job offer, degree recognition, and readiness to contribute immediately."
    }
    "family_reunion" -> if (isUrdu) {
        "فیملی ری یونین میں جرمنی میں مستقل اور خوشگوار خاندانی زندگی، زبان کی بنیادی تیاری (A1) اور سماجی ہم آہنگی کے عزم کو خلوص کے ساتھ لکھیں۔"
    } else {
        "Express sincere intent to build a stable family life together in Germany, mention spouse/family ties, basic German preparation (A1 if applicable), and integration readiness."
    }
    else -> if (isUrdu) "اپنا مقصد، اہلیت اور جرمنی کا منصوبہ صاف اور سادہ انداز میں بیان کریں۔" else "State your purpose of stay, qualifications, and concrete Germany plan clearly."
}

private fun buildStructureSteps(isUrdu: Boolean): List<Triple<Int, String, String>> = listOf(
    Triple(
        1,
        if (isUrdu) "ہیڈر اور تاریخ (Header)" else "Header & Date",
        if (isUrdu) "اوپر اپنا نام، پتہ، ای میل، فون نمبر، شہر، تاریخ اور ایمبیسی یا یونیورسٹی کا نام لکھیں۔"
        else "Top block with your name, address, email, phone, date, city, and recipient (Embassy or University)."
    ),
    Triple(
        2,
        if (isUrdu) "مضبوط آغاز (Opening)" else "Opening & Purpose",
        if (isUrdu) "پہلے پیراگراف میں صاف بتائیں کہ آپ کس ویزا یا پروگرام کے لیے درخواست دے رہے ہیں اور آپ کا بنیادی مقصد کیا ہے۔"
        else "State clearly in 2–3 sentences which visa category or program you are applying for and why you are writing."
    ),
    Triple(
        3,
        if (isUrdu) "تعلیم اور تجربہ (Background Fit)" else "Academic / Work Fit",
        if (isUrdu) "اپنی ڈگری، نمبرز، پروجیکٹس اور کام کے تجربے کو مختصر مثالوں کے ساتھ منتخب کردہ راستے سے جوڑیں۔"
        else "Link your prior education, grades, internships, or work achievements directly to your chosen German pathway."
    ),
    Triple(
        4,
        if (isUrdu) "جرمنی اور یہی انتخاب کیوں؟" else "Why Germany & This Choice",
        if (isUrdu) "عمومی تعریف کے بجائے مخصوص وجوہات لکھیں: جرمن سسٹم، خاص ماڈیولز، زبان یا لیبر مارکیٹ کا فائدہ۔"
        else "Avoid vague praise — name concrete reasons like specific modules, practical training quality, or sector demand."
    ),
    Triple(
        5,
        if (isUrdu) "مالی تیاری اور مستقبل کا منصوبہ" else "Finances & Future Plan",
        if (isUrdu) "بلاکڈ اکاؤنٹ/اسپانسر شپ کی تیاری اور ویزا/ڈگری مکمل ہونے کے بعد کا حقیقت پسندانہ منصوبہ بیان کریں۔"
        else "Reassure the officer about your financial preparation (blocked account, salary, or sponsor) and realistic next goals."
    ),
    Triple(
        6,
        if (isUrdu) "پُراحترام اختتام اور دستخط" else "Formal Closing & Signature",
        if (isUrdu) "شکریہ ادا کریں، انٹرویو یا اضافی دستاویزات کی دستیابی لکھیں اور اپنا نام و دستخط شامل کریں۔"
        else "Thank the reader, offer to provide additional documents if needed, and close with your full name and signature."
    )
)
