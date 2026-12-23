package com.example

import android.app.Activity
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.GermanyGuideRepository
import com.example.data.ThemePreferences
import com.example.data.VisaGuideCatalog
import com.example.model.ADMIN_EMAIL
import com.example.model.AppLanguage
import com.example.model.ContactChannel
import com.example.model.InquiryStatus
import com.example.model.ThemeMode
import com.example.model.UiState
import com.example.model.VisaPathway
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.performSignOut
import com.example.ui.components.FloatingQuickActionDock
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.ArrivalGuideBottomSheet
import com.example.ui.screens.ChecklistScreen
import com.example.ui.screens.ContactInquirySheet
import com.example.ui.screens.GuidesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PathwayDetailScreen
import com.example.ui.screens.ProfileBottomSheet
import com.example.ui.screens.TasksScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.theme.GermanyGuideTheme
import com.example.util.ContactActions
import com.example.util.WhatsAppLaunchResult
import com.example.util.configureAppCheck
import com.example.viewmodel.AdminViewModel
import com.example.viewmodel.GermanyGuideViewModel
import kotlinx.coroutines.launch
import com.example.viewmodel.MotivationLetterViewModel
import com.example.viewmodel.VisaAssistantViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure Firebase App Check with launch intent BEFORE setContent, ViewModels, or Firebase calls.
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            GermanyGuideRoot()
        }
    }
}

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

private data class NavTab(
    val index: Int,
    val labelEn: String,
    val labelUr: String,
    val iconSelected: ImageVector,
    val iconUnselected: ImageVector,
    val testTag: String
)

private val mainTabs = listOf(
    NavTab(0, "Home", "ہوم", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavTab(1, "Guides", "گائیڈز", Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_guides"),
    NavTab(2, "Tracker", "چیک لسٹ", Icons.Rounded.Checklist, Icons.Outlined.Checklist, "nav_tracker"),
    NavTab(3, "Tools", "ٹولز", Icons.Rounded.Calculate, Icons.Outlined.Calculate, "nav_tools"),
    NavTab(4, "Tasks", "کام", Icons.Rounded.TaskAlt, Icons.Outlined.TaskAlt, "nav_tasks"),
)

@Composable
fun GermanyGuideRoot(auth: FirebaseAuth = Firebase.auth) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val themePreferences = remember(context) { ThemePreferences(context.applicationContext) }
    val themeModeFlow = remember(themePreferences) { themePreferences.themeModeFlow }
    val persistedThemeMode by themeModeFlow.collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
    var selectedThemeKey by rememberSaveable { mutableStateOf<String?>(null) }
    val themeMode = selectedThemeKey?.let { ThemeMode.fromKey(it) } ?: persistedThemeMode
    val uiMode = LocalConfiguration.current.uiMode
    val systemDark = (uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
    val isDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !isDarkTheme
            insetsController.isAppearanceLightNavigationBars = !isDarkTheme
        }
    }

    val onSelectThemeMode: (ThemeMode) -> Unit = { mode ->
        selectedThemeKey = mode.key
        scope.launch { themePreferences.setThemeMode(mode) }
    }

    val authFlow = remember(auth) { auth.authStateFlow() }
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var guestIsUrdu by rememberSaveable { mutableStateOf(false) }
    val guestLanguage = if (guestIsUrdu) AppLanguage.UR else AppLanguage.EN

    val user = currentUser
    if (user == null) {
        GermanyGuideTheme(isUrdu = guestLanguage == AppLanguage.UR, darkTheme = isDarkTheme) {
            AuthScreen(
                isUrdu = guestLanguage == AppLanguage.UR,
                themeMode = themeMode,
                isDarkTheme = isDarkTheme,
                onSelectThemeMode = onSelectThemeMode,
                onToggleLanguage = {
                    guestIsUrdu = !guestIsUrdu
                },
                onAuthSuccess = { }
            )
        }
    } else {
        key(user.uid) {
            AuthenticatedApp(
                currentUserId = user.uid,
                userDisplayName = user.displayName ?: user.email?.substringBefore("@") ?: "Traveler",
                userEmail = user.email.orEmpty(),
                initialGuestLanguage = guestLanguage,
                themeMode = themeMode,
                isDarkTheme = isDarkTheme,
                onSelectThemeMode = onSelectThemeMode
            )
        }
    }
}

@Composable
private fun AuthenticatedApp(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String,
    initialGuestLanguage: AppLanguage,
    themeMode: ThemeMode,
    isDarkTheme: Boolean,
    onSelectThemeMode: (ThemeMode) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val isAdmin = remember(userEmail) { userEmail.equals(ADMIN_EMAIL, ignoreCase = true) }

    val viewModel: GermanyGuideViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                GermanyGuideViewModel(
                    repository = GermanyGuideRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = userDisplayName,
                    initialUserEmail = userEmail
                )
            }
        }
    )

    val assistantViewModel: VisaAssistantViewModel = viewModel(
        key = "assistant_$currentUserId"
    )
    val letterViewModel: MotivationLetterViewModel = viewModel(
        key = "letter_$currentUserId"
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val checklistState by viewModel.checklistState.collectAsStateWithLifecycle()
    val stageState by viewModel.stageState.collectAsStateWithLifecycle()
    val tasksState by viewModel.tasksState.collectAsStateWithLifecycle()
    val advisorConfig by viewModel.advisorConfig.collectAsStateWithLifecycle()
    val myInquiriesState by viewModel.myInquiriesState.collectAsStateWithLifecycle()
    val localLanguageOverride by viewModel.localLanguageOverride.collectAsStateWithLifecycle()
    val localVisaOverride by viewModel.localVisaOverride.collectAsStateWithLifecycle()

    val assistantMessages by assistantViewModel.messages.collectAsStateWithLifecycle()
    val assistantUiState by assistantViewModel.uiState.collectAsStateWithLifecycle()
    val letterUiState by letterViewModel.uiState.collectAsStateWithLifecycle()
    val generatedLetterText by letterViewModel.generatedText.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val checklistMap = (checklistState as? UiState.Success)?.data.orEmpty()
    val stageMap = (stageState as? UiState.Success)?.data.orEmpty()
    val tasksList = (tasksState as? UiState.Success)?.data.orEmpty()
    val myInquiries = (myInquiriesState as? UiState.Success)?.data.orEmpty()
    val repliesCount = remember(myInquiries) {
        myInquiries.count { it.status == InquiryStatus.REPLIED.key }
    }

    val language = localLanguageOverride
        ?: profile?.preferredLanguage?.let { AppLanguage.fromCode(it) }
        ?: initialGuestLanguage
    val isUrdu = language == AppLanguage.UR

    val activeVisaId = localVisaOverride ?: profile?.selectedVisaId ?: "student"
    val activePathway = remember(activeVisaId) { VisaGuideCatalog.findById(activeVisaId) }
    val docsCompleted = remember(activePathway.id, checklistMap) {
        activePathway.checklist.count {
            checklistMap["${activePathway.id}_${it.key}"]?.completed == true
        }
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var toolsInitialTab by rememberSaveable { mutableIntStateOf(0) }
    var activeToolTab by rememberSaveable { mutableIntStateOf(0) }
    var detailPathway by remember { mutableStateOf<VisaPathway?>(null) }
    var detailInitialTab by remember { mutableIntStateOf(0) }
    var showProfileSheet by remember { mutableStateOf(false) }
    var showInquirySheet by remember { mutableStateOf(false) }
    var showArrivalGuide by remember { mutableStateOf(false) }
    var showAdminDashboard by remember { mutableStateOf(false) }
    var adminInitialTab by remember { mutableIntStateOf(0) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.snackbarMessage.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val stagesCompleted = remember(activePathway.id, stageMap) {
        activePathway.stages.count {
            com.example.model.StageStatus.fromKey(stageMap["${activePathway.id}_${it.key}"]?.status) == com.example.model.StageStatus.COMPLETED
        }
    }
    val pendingTasksCount = remember(tasksList) { tasksList.count { !it.completed } }

    val handleEmailAdvisor: (customSubject: String, customMessage: String, customPhone: String) -> Unit = { customSubject, customMessage, customPhone ->
        val targetEmail = advisorConfig.email.ifBlank { ADMIN_EMAIL }
        val senderName = profile?.displayName?.ifBlank { userDisplayName } ?: userDisplayName
        val senderPhone = customPhone.ifBlank { profile?.phoneNumber.orEmpty() }.ifBlank { "Not provided" }
        val targetDate = profile?.targetDate?.ifBlank { "Not set" } ?: "Not set"
        val subjectLine = if (customSubject.isNotBlank()) {
            "Germany Visa - ${customSubject.trim()} ($senderName)"
        } else {
            "Germany Visa Inquiry - ${activePathway.title.en} ($senderName)"
        }
        val bodyText = buildString {
            appendLine("Assalam-o-Alaikum ${advisorConfig.advisorName},")
            appendLine()
            appendLine("--- Applicant Details ---")
            appendLine("Name: $senderName")
            appendLine("Gmail: $userEmail")
            appendLine("Phone / WhatsApp: $senderPhone")
            appendLine("Visa Pathway: ${activePathway.title.en} (${activePathway.code})")
            appendLine("Target Intake: $targetDate")
            appendLine("Progress: Docs $docsCompleted/${activePathway.checklist.size} | Stages $stagesCompleted/${activePathway.stages.size} | Pending Tasks: $pendingTasksCount")
            appendLine()
            appendLine("--- Message / Question ---")
            if (customMessage.isNotBlank()) {
                appendLine(customMessage.trim())
            } else {
                appendLine("(Write your question here)")
            }
        }
        val ok = ContactActions.openEmailComposer(
            context = context,
            toEmail = targetEmail,
            subject = subjectLine,
            body = bodyText
        )
        viewModel.logContactEvent(
            userName = senderName,
            userPhone = profile?.phoneNumber.orEmpty(),
            visaId = activePathway.id,
            channel = ContactChannel.EMAIL,
            note = if (customSubject.isNotBlank()) "Gmail: ${customSubject.take(120)}" else "Tapped Gmail contact button"
        )
        if (!ok) {
            viewModel.showMessage(if (isUrdu) "کوئی ای میل ایپ دستیاب نہیں — ای میل: $targetEmail" else "No email app found — email: $targetEmail")
        }
    }

    val handleSaveContactAdvisor: () -> Unit = {
        val targetPhone = advisorConfig.whatsappNumber.ifBlank { advisorConfig.phoneNumber }
        val ok = ContactActions.openSaveContact(
            context = context,
            name = advisorConfig.advisorName,
            rawPhone = targetPhone,
            email = advisorConfig.email.ifBlank { ADMIN_EMAIL }
        )
        if (!ok) {
            viewModel.showMessage(
                if (isUrdu) "رابطہ محفوظ کرنے کی ایپ نہیں ملی — نمبر: $targetPhone"
                else "No Contacts app found — number: $targetPhone"
            )
        }
    }

    val handleWhatsAppAdvisor: () -> Unit = {
        val targetWa = advisorConfig.whatsappNumber.ifBlank { advisorConfig.phoneNumber }
        if (targetWa.isBlank()) {
            if (isAdmin) {
                adminInitialTab = 3
                showAdminDashboard = true
                viewModel.showMessage(if (isUrdu) "براہ کرم اپنا واٹس ایپ نمبر شامل کریں" else "Add your WhatsApp number here to enable this button")
            } else {
                showInquirySheet = true
                viewModel.showMessage(if (isUrdu) "فون نمبر جلد شامل ہوگا، فی الحال جی میل یا پیغام بھیجیں" else "Phone number coming soon — contact via Gmail or message")
            }
        } else {
            val senderName = profile?.displayName?.ifBlank { userDisplayName } ?: userDisplayName
            viewModel.logContactEvent(
                userName = senderName,
                userPhone = profile?.phoneNumber.orEmpty(),
                visaId = activePathway.id,
                channel = ContactChannel.WHATSAPP,
                note = "Tapped WhatsApp to message advisor"
            )
            val result = ContactActions.openWhatsAppDetailed(
                context = context,
                rawPhone = targetWa,
                message = "Assalam-o-Alaikum! I am $senderName using Germany Guide (${activePathway.title.en}). I need guidance."
            )
            when (result) {
                WhatsAppLaunchResult.OPENED_APP -> Unit
                WhatsAppLaunchResult.OPENED_WEB -> {
                    viewModel.showMessage(
                        if (isUrdu) "واٹس ایپ لنک براؤزر میں کھولا گیا"
                        else "Opened WhatsApp link in browser"
                    )
                }
                WhatsAppLaunchResult.FAILED -> {
                    scope.launch {
                        val action = snackbarHostState.showSnackbar(
                            message = if (isUrdu) "واٹس ایپ انسٹال نہیں — نمبر محفوظ کریں: $targetWa"
                            else "WhatsApp not installed — save contact: $targetWa",
                            actionLabel = if (isUrdu) "محفوظ کریں" else "Save",
                            duration = SnackbarDuration.Long
                        )
                        if (action == SnackbarResult.ActionPerformed) {
                            handleSaveContactAdvisor()
                        }
                    }
                }
            }
        }
    }

    val handleCallAdvisor: () -> Unit = {
        val targetPhone = advisorConfig.phoneNumber.ifBlank { advisorConfig.whatsappNumber }
        if (targetPhone.isBlank()) {
            if (isAdmin) {
                adminInitialTab = 3
                showAdminDashboard = true
                viewModel.showMessage(if (isUrdu) "براہ کرم اپنا فون نمبر شامل کریں" else "Add your phone number here to enable direct calling")
            } else {
                showInquirySheet = true
                viewModel.showMessage(if (isUrdu) "فون نمبر جلد شامل ہوگا، فی الحال جی میل یا پیغام بھیجیں" else "Phone number coming soon — contact via Gmail or message")
            }
        } else {
            val senderName = profile?.displayName?.ifBlank { userDisplayName } ?: userDisplayName
            viewModel.logContactEvent(
                userName = senderName,
                userPhone = profile?.phoneNumber.orEmpty(),
                visaId = activePathway.id,
                channel = ContactChannel.CALL,
                note = "Tapped Call to dial advisor"
            )
            val ok = ContactActions.openDialer(context, targetPhone)
            if (!ok) {
                viewModel.showMessage(if (isUrdu) "فون ڈائلر دستیاب نہیں" else "Phone dialer could not be opened")
            }
        }
    }

    val showQuickDock = !showAdminDashboard &&
        detailPathway == null &&
        selectedTab != 4 &&
        !(selectedTab == 3 && (activeToolTab == 0 || activeToolTab == 1))

    GermanyGuideTheme(isUrdu = isUrdu, darkTheme = isDarkTheme) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (detailPathway == null && !showAdminDashboard) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        mainTabs.forEach { tab ->
                            val selected = selectedTab == tab.index
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedTab = tab.index },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.iconSelected else tab.iconUnselected,
                                        contentDescription = if (isUrdu) tab.labelUr else tab.labelEn
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (isUrdu) tab.labelUr else tab.labelEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()) {
                        val openDetail = detailPathway
                        if (showAdminDashboard && isAdmin) {
                            val adminViewModel: AdminViewModel = viewModel(
                                key = "admin_$currentUserId",
                                factory = viewModelFactory {
                                    initializer {
                                        val app = checkNotNull(this[APPLICATION_KEY]) {
                                            "APPLICATION_KEY missing from CreationExtras"
                                        }
                                        val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                                        AdminViewModel(
                                            repository = GermanyGuideRepository(db),
                                            adminUid = currentUserId
                                        )
                                    }
                                }
                            )
                            val allUsersState by adminViewModel.allUsersState.collectAsStateWithLifecycle()
                            val allInquiriesState by adminViewModel.allInquiriesState.collectAsStateWithLifecycle()
                            val contactEventsState by adminViewModel.contactEventsState.collectAsStateWithLifecycle()
                            val selectedClientState by adminViewModel.selectedClientState.collectAsStateWithLifecycle()

                            AdminDashboardScreen(
                                isUrdu = isUrdu,
                                advisorConfig = advisorConfig,
                                allUsersState = allUsersState,
                                allInquiriesState = allInquiriesState,
                                contactEventsState = contactEventsState,
                                selectedClientState = selectedClientState,
                                initialTab = adminInitialTab,
                                onBack = {
                                    adminViewModel.clearSelectedClient()
                                    showAdminDashboard = false
                                },
                                onInspectClient = { adminViewModel.inspectClient(it) },
                                onDismissClientDetail = { adminViewModel.clearSelectedClient() },
                                onReplyInquiry = { id, reply, status, cb ->
                                    adminViewModel.replyToInquiry(id, reply, status) { ok, msg ->
                                        viewModel.showMessage(msg)
                                        cb(ok, msg)
                                    }
                                },
                                onDeleteContactEvent = { eventId ->
                                    adminViewModel.deleteContactEvent(eventId) { _, msg ->
                                        viewModel.showMessage(msg)
                                    }
                                },
                                onSaveContactConfig = { name, email, phone, wa, note, cb ->
                                    adminViewModel.saveAdvisorConfig(name, email, phone, wa, note) { ok, msg ->
                                        viewModel.showMessage(msg)
                                        cb(ok, msg)
                                    }
                                },
                                onShowMessage = { viewModel.showMessage(it) }
                            )
                        } else if (openDetail != null) {
                            PathwayDetailScreen(
                                pathway = openDetail,
                                isUrdu = isUrdu,
                                isActive = openDetail.id == activePathway.id,
                                checklistMap = checklistMap,
                                stageMap = stageMap,
                                initialTab = detailInitialTab,
                                onBack = {
                                    detailPathway = null
                                    detailInitialTab = 0
                                },
                                onSetActive = {
                                    viewModel.setSelectedVisa(openDetail.id)
                                    detailPathway = null
                                    detailInitialTab = 0
                                    selectedTab = 0
                                },
                                onToggleChecklist = { key, completed ->
                                    viewModel.toggleChecklistItem(openDetail.id, key, completed)
                                },
                                onCycleStage = { key, status ->
                                    viewModel.cycleStageStatus(openDetail.id, key, status)
                                },
                                onOpenMotivationLetter = {
                                    detailPathway = null
                                    detailInitialTab = 0
                                    toolsInitialTab = 1
                                    activeToolTab = 1
                                    selectedTab = 3
                                },
                                onShowMessage = { viewModel.showMessage(it) }
                            )
                        } else if (profileState is UiState.Loading && checklistState is UiState.Loading) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
                            }
                        } else {
                            AnimatedContent(
                                targetState = selectedTab,
                                transitionSpec = {
                                    fadeIn(animationSpec = tween(160)) togetherWith fadeOut(animationSpec = tween(120))
                                },
                                label = "tab_content_transition"
                            ) { tabIndex ->
                                when (tabIndex) {
                                    0 -> HomeScreen(
                                        isUrdu = isUrdu,
                                        themeMode = themeMode,
                                        profile = profile,
                                        fallbackName = userDisplayName,
                                        activePathway = activePathway,
                                        checklistMap = checklistMap,
                                        stageMap = stageMap,
                                        pendingTasksCount = pendingTasksCount,
                                        advisorConfig = advisorConfig,
                                        isAdmin = isAdmin,
                                        repliesCount = repliesCount,
                                        onToggleLanguage = { viewModel.toggleLanguage(language) },
                                        onSelectThemeMode = onSelectThemeMode,
                                        onSelectPathway = { viewModel.setSelectedVisa(it) },
                                        onOpenPathwayDetail = {
                                            detailInitialTab = 0
                                            detailPathway = it
                                        },
                                        onOpenPathwayContractGuide = {
                                            detailInitialTab = 1
                                            detailPathway = it
                                        },
                                        onOpenChecklistTab = { selectedTab = 2 },
                                        onOpenToolsTab = {
                                            toolsInitialTab = 0
                                            activeToolTab = 0
                                            selectedTab = 3
                                        },
                                        onOpenMotivationLetterTab = {
                                            toolsInitialTab = 1
                                            activeToolTab = 1
                                            selectedTab = 3
                                        },
                                        onOpenProfileSheet = { showProfileSheet = true },
                                        onEmailAdvisor = { handleEmailAdvisor("", "", "") },
                                        onWhatsAppAdvisor = handleWhatsAppAdvisor,
                                        onCallAdvisor = handleCallAdvisor,
                                        onSaveContactAdvisor = handleSaveContactAdvisor,
                                        onOpenInquirySheet = { showInquirySheet = true },
                                        onOpenArrivalGuide = { showArrivalGuide = true },
                                        onOpenAdminDashboard = {
                                            adminInitialTab = 0
                                            showAdminDashboard = true
                                        }
                                    )
                                    1 -> GuidesScreen(
                                        isUrdu = isUrdu,
                                        activeVisaId = activePathway.id,
                                        checklistMap = checklistMap,
                                        onToggleLanguage = { viewModel.toggleLanguage(language) },
                                        onOpenPathway = {
                                            detailInitialTab = 0
                                            detailPathway = it
                                        },
                                        onOpenArrivalGuide = { showArrivalGuide = true },
                                        onOpenPathwayContractGuide = {
                                            detailInitialTab = 1
                                            detailPathway = it
                                        }
                                    )
                                    2 -> ChecklistScreen(
                                        isUrdu = isUrdu,
                                        activePathway = activePathway,
                                        checklistMap = checklistMap,
                                        stageMap = stageMap,
                                        onToggleLanguage = { viewModel.toggleLanguage(language) },
                                        onToggleChecklist = { key, completed, note ->
                                            viewModel.toggleChecklistItem(activePathway.id, key, completed, note)
                                        },
                                        onCycleStage = { key, status ->
                                            viewModel.cycleStageStatus(activePathway.id, key, status)
                                        },
                                        onSaveStageNote = { key, status, note ->
                                            viewModel.saveStageStatus(activePathway.id, key, status, note)
                                        }
                                    )
                                    3 -> ToolsScreen(
                                        isUrdu = isUrdu,
                                        activePathway = activePathway,
                                        docsCompleted = docsCompleted,
                                        docsTotal = activePathway.checklist.size,
                                        messages = assistantMessages,
                                        assistantUiState = assistantUiState,
                                        letterUiState = letterUiState,
                                        generatedLetterText = generatedLetterText,
                                        defaultUserName = profile?.displayName?.ifBlank { userDisplayName } ?: userDisplayName,
                                        initialTab = toolsInitialTab,
                                        onSendAssistantMessage = { prompt ->
                                            assistantViewModel.sendMessage(
                                                userText = prompt,
                                                activePathway = activePathway,
                                                isUrdu = isUrdu,
                                                docsCompleted = docsCompleted,
                                                docsTotal = activePathway.checklist.size
                                            )
                                        },
                                        onClearAssistantConversation = { assistantViewModel.clearConversation() },
                                        onDismissAssistantError = { assistantViewModel.clearError() },
                                        onGenerateLetter = { request ->
                                            letterViewModel.generateLetter(request, isUrdu)
                                        },
                                        onClearLetter = { letterViewModel.clearLetter() },
                                        onDismissLetterError = { letterViewModel.dismissError() },
                                        onSendLetterToAdvisor = { visaTitle, letterText ->
                                            handleEmailAdvisor(
                                                "Motivation Letter Review - $visaTitle",
                                                "Please review my Motivation Letter draft below:\n\n$letterText",
                                                profile?.phoneNumber.orEmpty()
                                            )
                                        },
                                        onShowMessage = { viewModel.showMessage(it) },
                                        onToggleLanguage = { viewModel.toggleLanguage(language) },
                                        onTabChanged = { activeToolTab = it }
                                    )
                                    else -> TasksScreen(
                                        isUrdu = isUrdu,
                                        activeVisaId = activePathway.id,
                                        tasks = tasksList,
                                        onToggleLanguage = { viewModel.toggleLanguage(language) },
                                        onAddTask = { visaId, title, category, dueDate, note ->
                                            viewModel.addTask(visaId, title, category, dueDate, note)
                                        },
                                        onToggleTask = { viewModel.toggleTaskCompleted(it) },
                                        onUpdateTask = { taskId, visaId, title, category, dueDate, note ->
                                            viewModel.updateTask(taskId, visaId, title, category, dueDate, note)
                                        },
                                        onDeleteTask = { viewModel.deleteTask(it) },
                                        onOpenProfileSheet = { showProfileSheet = true }
                                    )
                                }
                            }
                        }

                        // Floating Quick Action Dock: Assistant + WhatsApp (side) + Call (below WhatsApp)
                        if (showQuickDock) {
                            FloatingQuickActionDock(
                                onOpenAssistant = {
                                    toolsInitialTab = 0
                                    activeToolTab = 0
                                    selectedTab = 3
                                },
                                onOpenWhatsApp = handleWhatsAppAdvisor,
                                onOpenCall = handleCallAdvisor,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 12.dp, bottom = 12.dp)
                            )
                        }
                    }
                }
            }
        }

        if (showProfileSheet) {
            ProfileBottomSheet(
                isUrdu = isUrdu,
                themeMode = themeMode,
                email = userEmail,
                profile = profile,
                fallbackName = userDisplayName,
                isAdmin = isAdmin,
                onDismiss = { showProfileSheet = false },
                onSaveProfile = { name, targetDate, phone ->
                    viewModel.updateProfile(name, targetDate, phone)
                },
                onToggleLanguage = { viewModel.toggleLanguage(language) },
                onSelectThemeMode = onSelectThemeMode,
                onOpenAdminDashboard = {
                    adminInitialTab = 0
                    showAdminDashboard = true
                },
                onSignOut = {
                    performSignOut(
                        credentialManager = credentialManager,
                        scope = scope
                    )
                }
            )
        }

        if (showInquirySheet) {
            ContactInquirySheet(
                isUrdu = isUrdu,
                advisorConfig = advisorConfig,
                userName = profile?.displayName?.ifBlank { userDisplayName } ?: userDisplayName,
                userEmail = userEmail,
                userPhoneInitial = profile?.phoneNumber.orEmpty(),
                activeVisaId = activePathway.id,
                myInquiries = myInquiries,
                onDismiss = { showInquirySheet = false },
                onEmailAdvisor = handleEmailAdvisor,
                onWhatsAppAdvisor = handleWhatsAppAdvisor,
                onCallAdvisor = handleCallAdvisor,
                onSubmitInquiry = { subject, message, phone, onDone ->
                    val name = profile?.displayName?.ifBlank { userDisplayName } ?: userDisplayName
                    viewModel.submitInquiry(
                        userName = name,
                        userPhone = phone,
                        visaId = activePathway.id,
                        subject = subject,
                        message = message,
                        onComplete = onDone
                    )
                }
            )
        }

        if (showArrivalGuide) {
            ArrivalGuideBottomSheet(
                isUrdu = isUrdu,
                onDismiss = { showArrivalGuide = false }
            )
        }
    }
}
