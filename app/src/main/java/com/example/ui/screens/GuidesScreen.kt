package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlightLand
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkHistory
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import com.example.R
import com.example.data.VisaGuideCatalog
import com.example.model.ChecklistProgress
import com.example.model.StageProgress
import com.example.model.StageStatus
import com.example.model.VisaPathway
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.pathwayIcon
import com.example.ui.theme.InkObsidian
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.WarmGold
import com.example.util.ContactActions

@Composable
fun GuidesScreen(
    isUrdu: Boolean,
    activeVisaId: String,
    checklistMap: Map<String, ChecklistProgress>,
    onToggleLanguage: () -> Unit,
    onOpenPathway: (VisaPathway) -> Unit,
    modifier: Modifier = Modifier,
    onOpenArrivalGuide: () -> Unit = {},
    onOpenPathwayContractGuide: (VisaPathway) -> Unit = onOpenPathway
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    val normalizedQuery = searchQuery.trim().lowercase()

    val filteredPathways = remember(normalizedQuery) {
        if (normalizedQuery.isEmpty()) VisaGuideCatalog.allPathways
        else VisaGuideCatalog.allPathways.filter { pathway ->
            pathway.code.lowercase().contains(normalizedQuery) ||
                pathway.title.en.lowercase().contains(normalizedQuery) ||
                pathway.title.ur.lowercase().contains(normalizedQuery) ||
                pathway.overview.en.lowercase().contains(normalizedQuery) ||
                pathway.overview.ur.lowercase().contains(normalizedQuery)
        }
    }

    val filteredResources = remember(normalizedQuery) {
        if (normalizedQuery.isEmpty()) freeOfficialResources
        else freeOfficialResources.filter { res ->
            res.title.lowercase().contains(normalizedQuery) ||
                res.descEn.lowercase().contains(normalizedQuery) ||
                res.descUr.lowercase().contains(normalizedQuery)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isUrdu) "ویزا رہنمائی" else "Visa Guides",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (isUrdu) "تمام 7 جرمن ویزا کیٹیگریز کی تفصیل" else "All 7 Germany pathways explained",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LanguageTogglePill(isUrdu = isUrdu, onToggle = onToggleLanguage)
            }
        }

        // Fast Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                placeholder = {
                    Text(
                        text = if (isUrdu) "ویزا یا سرکاری پورٹل تلاش کریں..." else "Search visa pathway or portal...",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.testTag("guides_search_clear_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = if (isUrdu) "تلاش صاف کریں" else "Clear search"
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("guides_search_input")
            )
        }

        // Featured Student Illustration Banner
        if (normalizedQuery.isEmpty()) {
            item {
                val student = remember { VisaGuideCatalog.findById("student") }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenPathway(student) }
                        .testTag("guide_featured_student_card"),
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                        Image(
                            painter = painterResource(R.drawable.img_student_pathway),
                            contentDescription = stringResource(R.string.desc_student_pathway),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(InkObsidian.copy(alpha = 0.85f), InkObsidian.copy(alpha = 0.25f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier.align(Alignment.BottomStart).padding(18.dp)
                        ) {
                            Text(
                                text = if (isUrdu) "مقبول ترین راستہ" else "MOST POPULAR PATHWAY",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmGold
                            )
                            Text(
                                text = student.title.get(isUrdu),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Text(
                                text = student.financialRequirement.get(isUrdu),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.86f)
                            )
                        }
                    }
                }
            }
        }

        if (filteredPathways.isEmpty() && filteredResources.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = if (isUrdu) "کوئی نتیجہ نہیں ملا" else "No matching guides found",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isUrdu) "دوسرا لفظ آزمائیں جیسے Student یا Ausbildung"
                            else "Try keywords like Student, Dual, Ausbildung, or DAAD",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        items(filteredPathways, key = { it.id }) { pathway ->
            val isActive = pathway.id == activeVisaId
            val doneCount = remember(pathway.id, checklistMap) {
                pathway.checklist.count {
                    checklistMap["${pathway.id}_${it.key}"]?.completed == true
                }
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenPathway(pathway) }
                    .testTag("guide_card_${pathway.id}"),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(
                    1.dp,
                    if (isActive) MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
                ),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isActive) 3.dp else 1.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isActive) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = pathwayIcon(pathway.id),
                            contentDescription = null,
                            tint = if (isActive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = pathway.code,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.secondary
                            )
                            if (isActive) {
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    color = StatusSuccess.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = if (isUrdu) "فعال" else "Active",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StatusSuccess,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = pathway.title.get(isUrdu),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${pathway.processingTime.get(isUrdu)} • $doneCount/${pathway.checklist.size} ${if (isUrdu) "دستاویزات" else "docs"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Employer Contract Guide Shortcuts (Both Duales Studium & Ausbildung)
        if (normalizedQuery.isEmpty()) {
            item {
                val dualPathway = remember { VisaGuideCatalog.findById("duales_studium") }
                val ausbildungPathway = remember { VisaGuideCatalog.findById("ausbildung") }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (isUrdu) "جرمن کمپنی معاہدہ گائیڈز" else "Employer Contract Guides",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        onClick = { onOpenPathwayContractGuide(dualPathway) },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth().testTag("guides_open_dual_contract_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WorkHistory,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isUrdu) "ڈول اسٹوڈیم کمپنی معاہدہ" else "How to Get a Duales Studium Contract",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = if (isUrdu) "6 مراحل، سرکاری پورٹلز اور جرمن ای میل نمونہ"
                                    else "6 steps, partner portals & German email template",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }

                    Surface(
                        onClick = { onOpenPathwayContractGuide(ausbildungPathway) },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth().testTag("guides_open_ausbildung_contract_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Handshake,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isUrdu) "آؤسبلڈنگ کمپنی معاہدہ" else "How to Get an Ausbildung Contract",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = if (isUrdu) "جرمن آجر سے رابطہ، 6 مراحل اور ای میل نمونہ"
                                    else "Contact employers, 6 steps & German email template",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }
        }

        // First 14 Days in Germany Survival Guide
        if (normalizedQuery.isEmpty()) {
            item {
                Spacer(Modifier.height(4.dp))
                Surface(
                    onClick = onOpenArrivalGuide,
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth().testTag("guides_open_arrival_guide_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FlightLand,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isUrdu) "جرمنی پہنچنے کے بعد پہلے 14 دن" else "First 14 Days in Germany",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = if (isUrdu) "Anmeldung، بینک، انشورنس، سم اور ایمرجنسی نمبرز"
                                else "Anmeldung, bank, insurance, SIM & emergency numbers",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }

        // Official Free Germany Government & Study Resources
        if (filteredResources.isNotEmpty()) {
            item {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (isUrdu) "مفت سرکاری جرمن پورٹلز" else "Free Official Resources",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (isUrdu) "براہ راست تصدیق کے لیے سرکاری ویب سائٹس (کوئی ایجنٹ فیس نہیں)"
                    else "Direct government & education links — completely free",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(filteredResources, key = { it.url }) { resource ->
            Surface(
                onClick = { ContactActions.openUrl(context, resource.url) },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth().testTag("official_resource_${resource.tag}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = resource.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isUrdu) resource.descUr else resource.descEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = resource.title,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

private data class OfficialResource(
    val tag: String,
    val title: String,
    val descEn: String,
    val descUr: String,
    val url: String
)

private val freeOfficialResources = listOf(
    OfficialResource(
        tag = "consular",
        title = "Consular Services Portal",
        descEn = "Official German visa application portal (Auswärtiges Amt)",
        descUr = "جرمن وزارت خارجہ کا سرکاری آن لائن ویزا پورٹل",
        url = "https://digital.diplo.de"
    ),
    OfficialResource(
        tag = "daad",
        title = "DAAD Programme Database",
        descEn = "Search tuition-free Bachelor & Master programs and scholarships",
        descUr = "مفت یونیورسٹی پروگرامز اور اسکالرشپس تلاش کریں",
        url = "https://www2.daad.de/deutschland/studienangebote/international-programmes/en/"
    ),
    OfficialResource(
        tag = "anabin",
        title = "Anabin Database",
        descEn = "Verify if your university and degree are recognized in Germany",
        descUr = "اپنی یونیورسٹی اور ڈگری کی جرمن مساوات چیک کریں",
        url = "https://anabin.kmk.org/anabin.html"
    ),
    OfficialResource(
        tag = "make_it_in_germany",
        title = "Make it in Germany",
        descEn = "Official federal guide for visas, work & Ausbildung",
        descUr = "ویزا، ملازمت اور آؤسبلڈنگ کی سرکاری حکومتی گائیڈ",
        url = "https://www.make-it-in-germany.com/en/"
    ),
    OfficialResource(
        tag = "uni_assist",
        title = "uni-assist Portal",
        descEn = "Centralized university application evaluation service",
        descUr = "جرمن یونیورسٹیوں میں مشترکہ داخلہ درخواست پورٹل",
        url = "https://www.uni-assist.de/en/"
    ),
    OfficialResource(
        tag = "ausbildung",
        title = "Ausbildung.de",
        descEn = "Free vocational training & employer contract listings",
        descUr = "مفت آؤسبلڈنگ اور جرمن آجر معاہدوں کی فہرست",
        url = "https://www.ausbildung.de"
    )
)

@Composable
fun PathwayDetailScreen(
    pathway: VisaPathway,
    isUrdu: Boolean,
    isActive: Boolean,
    checklistMap: Map<String, ChecklistProgress>,
    stageMap: Map<String, StageProgress>,
    onBack: () -> Unit,
    onSetActive: () -> Unit,
    onToggleChecklist: (String, Boolean) -> Unit,
    onCycleStage: (String, StageStatus) -> Unit,
    modifier: Modifier = Modifier,
    initialTab: Int = 0,
    onOpenMotivationLetter: () -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val hasContractGuide = pathway.contractGuide != null
    val tabs = if (hasContractGuide) {
        if (isUrdu) listOf("جائزہ", "معاہدہ گائیڈ", "مراحل", "چیک لسٹ", "سوالات")
        else listOf("Overview", "Contract Guide", "Roadmap", "Checklist", "FAQ")
    } else {
        if (isUrdu) listOf("جائزہ", "مراحل", "چیک لسٹ", "سوالات")
        else listOf("Overview", "Roadmap", "Checklist", "FAQ")
    }
    var selectedTab by remember(pathway.id, initialTab) {
        mutableIntStateOf(initialTab.coerceIn(0, tabs.lastIndex))
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("pathway_detail_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.desc_back),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pathway.code,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = pathway.title.get(isUrdu),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        if (hasContractGuide) {
            SecondaryScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, style = MaterialTheme.typography.labelLarge, maxLines = 1) },
                        modifier = Modifier.testTag("pathway_tab_$index")
                    )
                }
            }
        } else {
            SecondaryTabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, style = MaterialTheme.typography.labelLarge, maxLines = 1) },
                        modifier = Modifier.testTag("pathway_tab_$index")
                    )
                }
            }
        }

        val normalizedTab = if (hasContractGuide) {
            when (selectedTab) {
                0 -> 0 // Overview
                1 -> 4 // Contract Guide
                2 -> 1 // Roadmap
                3 -> 2 // Checklist
                else -> 3 // FAQ
            }
        } else selectedTab

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (normalizedTab) {
                4 -> {
                    val guide = pathway.contractGuide
                    if (guide != null) {
                        contractGuideItems(
                            guide = guide,
                            isUrdu = isUrdu,
                            onOpenPortalUrl = { url ->
                                if (!ContactActions.openUrl(context, url)) {
                                    onShowMessage(
                                        if (isUrdu) "لنک نہیں کھل سکا: $url" else "Could not open link: $url"
                                    )
                                }
                            },
                            onCopyTemplate = { text ->
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Ausbildung Email Template", text))
                                onShowMessage(
                                    if (isUrdu) "جرمن ای میل نمونہ کاپی ہو گیا" else "German email template copied"
                                )
                            },
                            onOpenMotivationLetter = onOpenMotivationLetter
                        )
                    }
                }
                0 -> {
                    item {
                        Text(
                            text = pathway.overview.get(isUrdu),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    if (hasContractGuide) {
                        item {
                            Surface(
                                onClick = { selectedTab = 1 },
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth().testTag("overview_contract_guide_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surface),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Handshake,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isUrdu) "معاہدہ کیسے حاصل کریں؟" else "How to Get an Employer Contract",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                        Text(
                                            text = if (isUrdu) "6 مراحل، سرکاری پورٹلز اور جرمن ای میل نمونہ کھولیں" else "Tap for 6 steps, free portals & email template",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            InfoFactCard(Icons.Rounded.Schedule, if (isUrdu) "پراسیسنگ وقت" else "Processing Time", pathway.processingTime.get(isUrdu))
                            InfoFactCard(Icons.Rounded.AccountBalanceWallet, if (isUrdu) "مالی تقاضا" else "Financial Proof", pathway.financialRequirement.get(isUrdu))
                            InfoFactCard(Icons.Rounded.Language, if (isUrdu) "زبان کی شرط" else "Language Requirement", pathway.languageRequirement.get(isUrdu))
                        }
                    }
                    item {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (isUrdu) "اہلیت کی شرائط" else "Key Eligibility",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            pathway.eligibilityPoints.forEach { point ->
                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp).padding(top = 2.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = point.get(isUrdu),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                    if (!isActive) {
                        item {
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = onSetActive,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("set_active_pathway_button")
                            ) {
                                Text(
                                    text = if (isUrdu) "اسے میرا فعال ویزا راستہ بنائیں" else "Set as My Active Pathway",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
                1 -> {
                    items(pathway.stages, key = { it.key }) { stage ->
                        val status = StageStatus.fromKey(stageMap["${pathway.id}_${stage.key}"]?.status)
                        Surface(
                            onClick = { onCycleStage(stage.key, status) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when (status) {
                                                StageStatus.COMPLETED -> StatusSuccess
                                                StageStatus.IN_PROGRESS -> MaterialTheme.colorScheme.secondary
                                                StageStatus.NOT_STARTED -> MaterialTheme.colorScheme.surfaceVariant
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (status == StageStatus.COMPLETED) "✓" else stage.stepNumber.toString(),
                                        color = when (status) {
                                            StageStatus.NOT_STARTED -> MaterialTheme.colorScheme.onSurface
                                            StageStatus.IN_PROGRESS -> MaterialTheme.colorScheme.onSecondary
                                            StageStatus.COMPLETED -> Color.White
                                        },
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stage.title.get(isUrdu),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = stage.summary.get(isUrdu),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "${stage.durationEstimate.get(isUrdu)} • ${statusLabel(status, isUrdu)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }
                }
                2 -> {
                    items(pathway.checklist, key = { it.key }) { item ->
                        val checked = checklistMap["${pathway.id}_${item.key}"]?.completed == true
                        Surface(
                            onClick = { onToggleChecklist(item.key, !checked) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { onToggleChecklist(item.key, it) }
                                )
                                Column(modifier = Modifier.weight(1f).padding(top = 6.dp)) {
                                    Text(
                                        text = item.title.get(isUrdu),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = item.description.get(isUrdu),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = item.tip.get(isUrdu),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }
                }
                3 -> {
                    items(pathway.faqs) { faq ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = faq.question.get(isUrdu),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = faq.answer.get(isUrdu),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoFactCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

fun statusLabel(status: StageStatus, isUrdu: Boolean): String = when (status) {
    StageStatus.NOT_STARTED -> if (isUrdu) "شروع نہیں ہوا" else "Not started"
    StageStatus.IN_PROGRESS -> if (isUrdu) "جاری ہے" else "In progress"
    StageStatus.COMPLETED -> if (isUrdu) "مکمل" else "Completed"
}
