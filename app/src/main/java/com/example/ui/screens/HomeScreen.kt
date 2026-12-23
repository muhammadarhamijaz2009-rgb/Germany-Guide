package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FlightLand
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WorkHistory
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.VisaGuideCatalog
import com.example.model.AdvisorConfig
import com.example.model.ChecklistProgress
import com.example.model.StageProgress
import com.example.model.StageStatus
import com.example.model.ThemeMode
import com.example.model.UserProfile
import com.example.model.VisaPathway
import com.example.ui.components.DirectAdvisorContactCard
import com.example.ui.components.GermanAccentBar
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.ReadinessRing
import com.example.ui.components.SectionHeader
import com.example.ui.components.ThemeModeButton
import com.example.ui.components.pathwayIcon
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkObsidian
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.WarmGold

@Composable
fun HomeScreen(
    isUrdu: Boolean,
    themeMode: ThemeMode,
    profile: UserProfile?,
    fallbackName: String,
    activePathway: VisaPathway,
    checklistMap: Map<String, ChecklistProgress>,
    stageMap: Map<String, StageProgress>,
    pendingTasksCount: Int,
    advisorConfig: AdvisorConfig,
    isAdmin: Boolean,
    repliesCount: Int,
    onToggleLanguage: () -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectPathway: (String) -> Unit,
    onOpenPathwayDetail: (VisaPathway) -> Unit,
    onOpenPathwayContractGuide: (VisaPathway) -> Unit,
    onOpenChecklistTab: () -> Unit,
    onOpenToolsTab: () -> Unit,
    onOpenMotivationLetterTab: () -> Unit,
    onOpenProfileSheet: () -> Unit,
    onEmailAdvisor: () -> Unit,
    onWhatsAppAdvisor: () -> Unit,
    onCallAdvisor: () -> Unit,
    onSaveContactAdvisor: () -> Unit,
    onOpenInquirySheet: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onOpenArrivalGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayName = profile?.displayName?.ifBlank { fallbackName } ?: fallbackName
    val firstName = displayName.substringBefore(" ").ifBlank { displayName }

    val totalDocs = activePathway.checklist.size.coerceAtLeast(1)
    val doneDocs = remember(activePathway.id, checklistMap) {
        activePathway.checklist.count {
            checklistMap["${activePathway.id}_${it.key}"]?.completed == true
        }
    }
    val totalStages = activePathway.stages.size.coerceAtLeast(1)
    val doneStages = remember(activePathway.id, stageMap) {
        activePathway.stages.count {
            StageStatus.fromKey(stageMap["${activePathway.id}_${it.key}"]?.status) == StageStatus.COMPLETED
        }
    }
    val overallProgress = remember(doneDocs, totalDocs, doneStages, totalStages) {
        ((doneDocs + doneStages).toFloat() / (totalDocs + totalStages).toFloat()).coerceIn(0f, 1f)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Clean Top Action Bar + Full-Width Editorial Greeting
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GermanAccentBar(modifier = Modifier.width(34.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isUrdu) "جرمنی گائیڈ" else "GERMANY GUIDE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ThemeModeButton(
                            themeMode = themeMode,
                            isUrdu = isUrdu,
                            onSelectThemeMode = onSelectThemeMode
                        )
                        if (isAdmin) {
                            IconButton(
                                onClick = onOpenAdminDashboard,
                                modifier = Modifier.testTag("home_admin_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = stringResource(R.string.desc_admin_panel),
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        LanguageTogglePill(isUrdu = isUrdu, onToggle = onToggleLanguage)
                        IconButton(
                            onClick = onOpenProfileSheet,
                            modifier = Modifier.testTag("home_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = stringResource(R.string.desc_settings),
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (isUrdu) "خوش آمدید، $firstName" else "Willkommen, $firstName",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isUrdu) "آپ کا جرمنی ویزا اور تیاری ڈیش بورڈ" else "Your personal Germany visa dashboard",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Hero Active Pathway Card with Brandenburg Gate Art
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenPathwayDetail(activePathway) }
                    .testTag("home_active_pathway_card"),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(155.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.img_berlin_hero),
                            contentDescription = stringResource(R.string.desc_hero_berlin),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, InkObsidian.copy(alpha = 0.85f))
                                    )
                                )
                        )
                        Surface(
                            color = WarmGold,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = activePathway.code,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = InkObsidian,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Text(
                                text = if (isUrdu) "فعال ویزا راستہ" else "ACTIVE PATHWAY",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmGold
                            )
                            Text(
                                text = activePathway.title.get(isUrdu),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ReadinessRing(
                            progress = overallProgress,
                            label = if (isUrdu) "تیاری" else "Ready",
                            size = 86.dp,
                            strokeWidth = 8.dp
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ProgressMetricRow(
                                label = if (isUrdu) "دستاویزات" else "Documents",
                                value = "$doneDocs / $totalDocs",
                                fraction = doneDocs.toFloat() / totalDocs
                            )
                            ProgressMetricRow(
                                label = if (isUrdu) "مراحل" else "Roadmap steps",
                                value = "$doneStages / $totalStages",
                                fraction = doneStages.toFloat() / totalStages
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = activePathway.processingTime.get(isUrdu),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Visa Advisor AI Quick Launch Banner (high-contrast obsidian gradient in both Day & Night modes)
        item {
            Surface(
                onClick = onOpenToolsTab,
                shape = RoundedCornerShape(20.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_open_advisor_card")
            ) {
                Row(
                    modifier = Modifier
                        .background(Brush.linearGradient(listOf(InkObsidian, InkCharcoal)))
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(WarmGold.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = WarmGold,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isUrdu) "جرمنی ویزا مشیر سے پوچھیں" else "Ask Your Visa Advisor",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = if (isUrdu) "دستاویزات، انٹرویو اور بلاکڈ اکاؤنٹ پر فوری رہنمائی" else "Instant bilingual help on documents & interviews",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = WarmGold
                    )
                }
            }
        }

        // Both Employer Contract Guides Always Visible (Duales Studium + Ausbildung)
        item {
            val dualPathway = remember { VisaGuideCatalog.findById("duales_studium") }
            val ausbildungPathway = remember { VisaGuideCatalog.findById("ausbildung") }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isUrdu) "جرمن کمپنی معاہدہ گائیڈز" else "Employer Contract Guides",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                ContractGuideShortcutCard(
                    isUrdu = isUrdu,
                    isActive = activePathway.id == dualPathway.id,
                    icon = Icons.Rounded.WorkHistory,
                    title = if (isUrdu) "ڈول اسٹوڈیم کمپنی معاہدہ کیسے لیں؟" else "How to Get a Duales Studium Contract",
                    subtitle = if (isUrdu) "پارٹنر کمپنیاں، 6 مراحل، پورٹلز اور جرمن ای میل نمونہ" else "Partner companies, 6 steps, free portals & email template",
                    badgeLabel = dualPathway.code,
                    testTag = "home_open_dual_contract_guide_card",
                    onClick = { onOpenPathwayContractGuide(dualPathway) }
                )
                ContractGuideShortcutCard(
                    isUrdu = isUrdu,
                    isActive = activePathway.id == ausbildungPathway.id,
                    icon = Icons.Rounded.Handshake,
                    title = if (isUrdu) "آؤسبلڈنگ معاہدہ کیسے لیں؟" else "How to Get an Ausbildung Contract",
                    subtitle = if (isUrdu) "جرمن آجر سے رابطہ، 6 مراحل، سی وی اور ای میل نمونہ" else "Contact employers, 6 steps, CV pack & email template",
                    badgeLabel = ausbildungPathway.code,
                    testTag = "home_open_ausbildung_contract_guide_card",
                    onClick = { onOpenPathwayContractGuide(ausbildungPathway) }
                )
            }
        }

        // Motivation Letter Studio Quick Launch Card
        item {
            Surface(
                onClick = onOpenMotivationLetterTab,
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
                tonalElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_open_letter_card")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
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
                            imageVector = Icons.Rounded.Description,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isUrdu) "موٹیویشن لیٹر اسٹوڈیو (${activePathway.code})" else "Motivation Letter Studio (${activePathway.code})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = if (isUrdu) "لیٹر لکھنے کی گائیڈ اور اپنے ویزا کے مطابق تیار لیٹر بنائیں" else "Step-by-step guide & AI builder for your visa category",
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

        // Direct Personal Contact Card (Gmail, WhatsApp, Call, Save Contact & In-App Inquiry)
        item {
            DirectAdvisorContactCard(
                isUrdu = isUrdu,
                advisorConfig = advisorConfig,
                isAdmin = isAdmin,
                repliesCount = repliesCount,
                onEmailClick = onEmailAdvisor,
                onWhatsAppClick = onWhatsAppAdvisor,
                onCallClick = onCallAdvisor,
                onSaveContactClick = onSaveContactAdvisor,
                onOpenInquirySheet = onOpenInquirySheet
            )
        }

        // Quick Action Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickStatCard(
                    modifier = Modifier.weight(1f).testTag("home_open_checklist_button"),
                    title = if (isUrdu) "زیر التوا کام" else "Pending Tasks",
                    value = pendingTasksCount.toString(),
                    icon = Icons.Rounded.PendingActions,
                    onClick = onOpenChecklistTab
                )
                QuickStatCard(
                    modifier = Modifier.weight(1f).testTag("home_open_tools_button"),
                    title = if (isUrdu) "پوائنٹس اور لاگت" else "Visa Tools",
                    value = if (activePathway.blockedAccountRequiredEur > 0) "€${activePathway.blockedAccountRequiredEur}" else "€${activePathway.visaFeeEur}",
                    icon = Icons.Rounded.CheckCircle,
                    onClick = onOpenToolsTab
                )
            }
        }

        // First 14 Days in Germany Survival Guide Quick Card
        item {
            Surface(
                onClick = onOpenArrivalGuide,
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth().testTag("home_open_arrival_guide_card")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FlightLand,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isUrdu) "جرمنی پہنچنے کے بعد پہلے 14 دن" else "First 14 Days in Germany",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isUrdu) "Anmeldung، بینک اکاؤنٹ، سم، ٹیکس آئی ڈی اور ایمرجنسی نمبرز" else "Anmeldung, bank, SIM, Tax ID & emergency numbers",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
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

        // Switch Visa Pathway Carousel
        item {
            SectionHeader(
                title = if (isUrdu) "اپنا ویزا منتخب کریں" else "Switch Visa Pathway",
                subtitle = if (isUrdu) "فوری طور پر تمام 7 راستوں میں سے منتخب کریں" else "Tap any pathway to track its roadmap"
            )
            Spacer(Modifier.height(12.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(VisaGuideCatalog.allPathways, key = { it.id }) { pathway ->
                    val selected = pathway.id == activePathway.id
                    Surface(
                        onClick = { onSelectPathway(pathway.id) },
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        tonalElevation = if (selected) 4.dp else 1.dp,
                        modifier = Modifier.width(172.dp).testTag("home_chip_${pathway.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = pathwayIcon(pathway.id),
                                    contentDescription = null,
                                    tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = pathway.code,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = pathway.title.get(isUrdu),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Next Priority Steps Preview
        item {
            SectionHeader(
                title = if (isUrdu) "اگلے اہم مراحل" else "Next Priority Steps",
                actionLabel = if (isUrdu) "سب دیکھیں" else "View all",
                onActionClick = onOpenChecklistTab
            )
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                activePathway.stages.take(3).forEach { stage ->
                    val status = StageStatus.fromKey(stageMap["${activePathway.id}_${stage.key}"]?.status)
                    Surface(
                        onClick = onOpenChecklistTab,
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (status) {
                                            StageStatus.COMPLETED -> StatusSuccess.copy(alpha = 0.16f)
                                            StageStatus.IN_PROGRESS -> MaterialTheme.colorScheme.secondaryContainer
                                            StageStatus.NOT_STARTED -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (status == StageStatus.COMPLETED) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = when (status) {
                                        StageStatus.COMPLETED -> StatusSuccess
                                        StageStatus.IN_PROGRESS -> MaterialTheme.colorScheme.secondary
                                        StageStatus.NOT_STARTED -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stage.title.get(isUrdu),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stage.durationEstimate.get(isUrdu),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ProgressMetricRow(label: String, value: String, fraction: Float) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { fraction.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
            color = MaterialTheme.colorScheme.secondary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun QuickStatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 2.dp,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ContractGuideShortcutCard(
    isUrdu: Boolean,
    isActive: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    badgeLabel: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        border = BorderStroke(
            width = if (isActive) 1.5.dp else 1.dp,
            color = if (isActive) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    if (isActive) {
                        Surface(
                            color = StatusSuccess.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (isUrdu) "فعال" else "Active",
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusSuccess,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = subtitle,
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

