package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SettingsPhone
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.VisaGuideCatalog
import com.example.model.AdvisorConfig
import com.example.model.ClientDetailSnapshot
import com.example.model.ContactEvent
import com.example.model.InquiryStatus
import com.example.model.StageStatus
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.VisaInquiry
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusSuccess
import com.example.util.ContactActions

@Composable
fun AdminDashboardScreen(
    isUrdu: Boolean,
    advisorConfig: AdvisorConfig,
    allUsersState: UiState<List<UserProfile>>,
    allInquiriesState: UiState<List<VisaInquiry>>,
    contactEventsState: UiState<List<ContactEvent>>,
    selectedClientState: UiState<ClientDetailSnapshot>?,
    onBack: () -> Unit,
    onInspectClient: (UserProfile) -> Unit,
    onDismissClientDetail: () -> Unit,
    onReplyInquiry: (inquiryId: String, reply: String, status: InquiryStatus, onResult: (Boolean, String) -> Unit) -> Unit,
    onDeleteContactEvent: (eventId: String) -> Unit,
    onSaveContactConfig: (name: String, email: String, phone: String, whatsapp: String, note: String, onResult: (Boolean, String) -> Unit) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    initialTab: Int = 0
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    val usersList = (allUsersState as? UiState.Success)?.data.orEmpty()
    val inquiriesList = (allInquiriesState as? UiState.Success)?.data.orEmpty()
    val eventsList = (contactEventsState as? UiState.Success)?.data.orEmpty()
    val openCount = inquiriesList.count { it.status == InquiryStatus.OPEN.key }

    val tabs = if (isUrdu) {
        listOf("صارفین (${usersList.size})", "پیغامات ($openCount)", "رابطے (${eventsList.size})", "سیٹنگ")
    } else {
        listOf("Users (${usersList.size})", "Inbox ($openCount)", "Alerts (${eventsList.size})", "Contact")
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("admin_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.desc_back),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isUrdu) "ایڈمن ڈیش بورڈ" else "Admin Dashboard",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (isUrdu) "تمام صارفین، ان کی پیشرفت اور پیغامات" else "All applicants, progress tracking & inbox",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // KPI Summary Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AdminKpiCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Groups,
                value = usersList.size.toString(),
                label = if (isUrdu) "کل صارفین" else "Total Users"
            )
            AdminKpiCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Forum,
                value = openCount.toString(),
                label = if (isUrdu) "نئے پیغامات" else "Open Inbox"
            )
            AdminKpiCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.SettingsPhone,
                value = eventsList.size.toString(),
                label = if (isUrdu) "رابطہ الرٹس" else "WA/Call Log"
            )
        }

        Spacer(Modifier.height(6.dp))

        SecondaryScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.testTag("admin_tab_$idx")
                )
            }
        }

        when (selectedTab) {
            0 -> AdminUsersPane(
                isUrdu = isUrdu,
                usersState = allUsersState,
                onSelectUser = onInspectClient,
                onEmailUser = { email, name ->
                    val ok = ContactActions.openEmailComposer(
                        context = context,
                        toEmail = email,
                        subject = "Germany Visa Guidance - Follow Up",
                        body = "Assalam-o-Alaikum $name,\n\n"
                    )
                    if (!ok) onShowMessage("No email app found")
                },
                onWhatsAppUser = { phone ->
                    if (!ContactActions.openWhatsApp(context, phone, "Assalam-o-Alaikum! Regarding your Germany visa progress:")) {
                        onShowMessage(if (isUrdu) "واٹس ایپ دستیاب نہیں" else "WhatsApp could not be opened")
                    }
                },
                onCallUser = { phone ->
                    if (!ContactActions.openDialer(context, phone)) {
                        onShowMessage(if (isUrdu) "فون ڈائلر دستیاب نہیں" else "Dialer could not be opened")
                    }
                }
            )
            1 -> AdminInboxPane(
                isUrdu = isUrdu,
                inquiriesState = allInquiriesState,
                onReply = onReplyInquiry,
                onEmailUser = { inq ->
                    val bodyText = buildString {
                        appendLine("Assalam-o-Alaikum ${inq.userName},")
                        appendLine()
                        appendLine("Regarding your Germany Guide inquiry:")
                        appendLine("Subject: ${inq.subject}")
                        appendLine("\"${inq.message}\"")
                        appendLine()
                        appendLine("Reply:")
                    }
                    val ok = ContactActions.openEmailComposer(
                        context = context,
                        toEmail = inq.userEmail,
                        subject = "Re: ${inq.subject}",
                        body = bodyText
                    )
                    if (!ok) onShowMessage(if (isUrdu) "کوئی ای میل ایپ دستیاب نہیں" else "No email app found")
                },
                onWhatsAppUser = { phone ->
                    if (!ContactActions.openWhatsApp(context, phone)) {
                        onShowMessage(if (isUrdu) "واٹس ایپ دستیاب نہیں" else "WhatsApp could not be opened")
                    }
                },
                onCallUser = { phone ->
                    if (!ContactActions.openDialer(context, phone)) {
                        onShowMessage(if (isUrdu) "فون ڈائلر دستیاب نہیں" else "Dialer could not be opened")
                    }
                }
            )
            2 -> AdminContactAlertsPane(
                isUrdu = isUrdu,
                eventsState = contactEventsState,
                onEmailUser = { email, name ->
                    val ok = ContactActions.openEmailComposer(
                        context = context,
                        toEmail = email,
                        subject = "Germany Visa Guidance - Follow Up",
                        body = "Assalam-o-Alaikum $name,\n\nI saw you reached out via Germany Guide. How can I help you?\n\n"
                    )
                    if (!ok) onShowMessage(if (isUrdu) "کوئی ای میل ایپ دستیاب نہیں" else "No email app found")
                },
                onWhatsAppUser = { phone ->
                    if (!ContactActions.openWhatsApp(context, phone, "Assalam-o-Alaikum! I saw you reached out via Germany Guide.")) {
                        onShowMessage(if (isUrdu) "واٹس ایپ دستیاب نہیں" else "WhatsApp could not be opened")
                    }
                },
                onCallUser = { phone ->
                    if (!ContactActions.openDialer(context, phone)) {
                        onShowMessage(if (isUrdu) "فون ڈائلر دستیاب نہیں" else "Dialer could not be opened")
                    }
                },
                onDeleteEvent = onDeleteContactEvent
            )
            else -> AdminContactSettingsPane(
                isUrdu = isUrdu,
                config = advisorConfig,
                onSave = onSaveContactConfig
            )
        }
    }

    if (selectedClientState != null) {
        AdminClientDetailSheet(
            isUrdu = isUrdu,
            state = selectedClientState,
            onDismiss = onDismissClientDetail,
            onEmailUser = { email, name ->
                val ok = ContactActions.openEmailComposer(
                    context = context,
                    toEmail = email,
                    subject = "Germany Visa Guidance - $name",
                    body = "Assalam-o-Alaikum $name,\n\n"
                )
                if (!ok) onShowMessage(if (isUrdu) "کوئی ای میل ایپ دستیاب نہیں" else "No email app found")
            },
            onWhatsAppUser = { phone ->
                if (!ContactActions.openWhatsApp(context, phone)) {
                    onShowMessage(if (isUrdu) "واٹس ایپ دستیاب نہیں" else "WhatsApp could not be opened")
                }
            },
            onCallUser = { phone ->
                if (!ContactActions.openDialer(context, phone)) {
                    onShowMessage(if (isUrdu) "فون ڈائلر دستیاب نہیں" else "Dialer could not be opened")
                }
            }
        )
    }
}

@Composable
private fun AdminKpiCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.height(4.dp))
            Text(text = value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun AdminUsersPane(
    isUrdu: Boolean,
    usersState: UiState<List<UserProfile>>,
    onSelectUser: (UserProfile) -> Unit,
    onEmailUser: (email: String, name: String) -> Unit,
    onWhatsAppUser: (phone: String) -> Unit,
    onCallUser: (phone: String) -> Unit
) {
    when (usersState) {
        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
        }
        is UiState.Error -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(text = usersState.message, color = MaterialTheme.colorScheme.error)
        }
        is UiState.Success -> {
            val users = usersState.data
            if (users.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (isUrdu) "ابھی تک کوئی صارف رجسٹر نہیں ہوا۔" else "No registered users yet.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(users, key = { it.userId.ifBlank { it.id } }) { user ->
                        val pathway = VisaGuideCatalog.findById(user.selectedVisaId)
                        Surface(
                            onClick = { onSelectUser(user) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth().testTag("admin_user_card_${user.userId}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.secondaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Person,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = user.displayName.ifBlank { "Traveler" },
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = user.email.ifBlank { user.userId.take(16) },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = pathway.code,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${pathway.title.get(isUrdu)}${if (user.targetDate.isNotBlank()) " • ${user.targetDate}" else ""}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row {
                                        if (user.email.isNotBlank()) {
                                            IconButton(onClick = { onEmailUser(user.email, user.displayName) }) {
                                                Icon(
                                                    Icons.Rounded.Email,
                                                    contentDescription = stringResource(R.string.desc_quick_email),
                                                    tint = MaterialTheme.colorScheme.secondary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        if (user.phoneNumber.isNotBlank()) {
                                            IconButton(onClick = { onWhatsAppUser(user.phoneNumber) }) {
                                                Icon(
                                                    painter = painterResource(R.drawable.ic_whatsapp),
                                                    contentDescription = stringResource(R.string.desc_quick_whatsapp),
                                                    tint = Color(0xFF25D366),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            IconButton(onClick = { onCallUser(user.phoneNumber) }) {
                                                Icon(
                                                    Icons.Rounded.Call,
                                                    contentDescription = stringResource(R.string.desc_quick_call),
                                                    tint = StatusInfo,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(24.dp)) }
                }
            }
        }
    }
}

@Composable
private fun AdminInboxPane(
    isUrdu: Boolean,
    inquiriesState: UiState<List<VisaInquiry>>,
    onReply: (inquiryId: String, reply: String, status: InquiryStatus, onResult: (Boolean, String) -> Unit) -> Unit,
    onEmailUser: (VisaInquiry) -> Unit,
    onWhatsAppUser: (phone: String) -> Unit,
    onCallUser: (phone: String) -> Unit
) {
    when (inquiriesState) {
        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
        }
        is UiState.Error -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(text = inquiriesState.message, color = MaterialTheme.colorScheme.error)
        }
        is UiState.Success -> {
            val inquiries = inquiriesState.data
            if (inquiries.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (isUrdu) "ابھی تک کوئی پیغام موصول نہیں ہوا۔" else "No inquiries yet.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(inquiries, key = { it.id.ifBlank { it.subject + it.hashCode() } }) { inq ->
                        AdminInquiryCard(
                            isUrdu = isUrdu,
                            inquiry = inq,
                            onReply = onReply,
                            onEmailUser = { onEmailUser(inq) },
                            onWhatsAppUser = onWhatsAppUser,
                            onCallUser = onCallUser
                        )
                    }
                    item { Spacer(Modifier.height(24.dp)) }
                }
            }
        }
    }
}

@Composable
private fun AdminInquiryCard(
    isUrdu: Boolean,
    inquiry: VisaInquiry,
    onReply: (inquiryId: String, reply: String, status: InquiryStatus, onResult: (Boolean, String) -> Unit) -> Unit,
    onEmailUser: () -> Unit,
    onWhatsAppUser: (String) -> Unit,
    onCallUser: (String) -> Unit
) {
    var replyText by remember(inquiry.id, inquiry.adminReply) { mutableStateOf(inquiry.adminReply) }
    var isEditing by remember { mutableStateOf(false) }
    val status = InquiryStatus.fromKey(inquiry.status)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = inquiry.subject,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "${inquiry.userName} • ${inquiry.userEmail}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (status == InquiryStatus.REPLIED) StatusSuccess.copy(alpha = 0.16f)
                    else MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = status.label.get(isUrdu),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (status == InquiryStatus.REPLIED) StatusSuccess else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = inquiry.message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onEmailUser,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isUrdu) "جی میل جواب" else "Reply Gmail", maxLines = 1)
                }
                if (inquiry.userPhone.isNotBlank()) {
                    IconButton(onClick = { onWhatsAppUser(inquiry.userPhone) }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_whatsapp),
                            contentDescription = stringResource(R.string.desc_quick_whatsapp),
                            tint = Color(0xFF25D366),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(onClick = { onCallUser(inquiry.userPhone) }) {
                        Icon(
                            Icons.Rounded.Call,
                            contentDescription = stringResource(R.string.desc_quick_call),
                            tint = StatusInfo,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                OutlinedButton(
                    onClick = { isEditing = !isEditing },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(if (isEditing) (if (isUrdu) "بند کریں" else "Cancel") else (if (isUrdu) "ایپ جواب" else "In-App Reply"))
                }
            }

            if (isEditing) {
                OutlinedTextField(
                    value = replyText,
                    onValueChange = { if (it.length <= 1500) replyText = it },
                    label = { Text(if (isUrdu) "مشیر کا جواب" else "Write your reply") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onReply(inquiry.id, replyText, InquiryStatus.REPLIED) { ok, _ ->
                            if (ok) isEditing = false
                        }
                    },
                    enabled = replyText.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(if (isUrdu) "جواب محفوظ کریں" else "Send Reply in App")
                }
            } else if (inquiry.adminReply.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "${if (isUrdu) "جواب: " else "Replied: "}${inquiry.adminReply}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp).fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminContactSettingsPane(
    isUrdu: Boolean,
    config: AdvisorConfig,
    onSave: (name: String, email: String, phone: String, whatsapp: String, note: String, onResult: (Boolean, String) -> Unit) -> Unit
) {
    var name by remember(config.advisorName) { mutableStateOf(config.advisorName) }
    var email by remember(config.email) { mutableStateOf(config.email) }
    var phone by remember(config.phoneNumber) { mutableStateOf(config.phoneNumber) }
    var whatsapp by remember(config.whatsappNumber) { mutableStateOf(config.whatsappNumber) }
    var note by remember(config.note) { mutableStateOf(config.note) }
    var isSaving by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = if (isUrdu) "آپ کی رابطہ تفصیلات" else "Public Advisor Contact Settings",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = if (isUrdu) "یہاں محفوظ کیا گیا فون، واٹس ایپ اور جی میل تمام صارفین کے آئیکنز پر فوراً اپ ڈیٹ ہو جائے گا۔"
                else "Your Gmail, Phone, and WhatsApp saved here immediately power the floating contact buttons for all users.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 100) name = it },
                label = { Text(if (isUrdu) "نام" else "Advisor Display Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("admin_config_name_input")
            )
        }
        item {
            OutlinedTextField(
                value = email,
                onValueChange = { if (it.length <= 160) email = it },
                label = { Text(if (isUrdu) "جی میل ایڈریس" else "Gmail Address") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("admin_config_email_input")
            )
        }
        item {
            OutlinedTextField(
                value = phone,
                onValueChange = { if (it.length <= 30) phone = it },
                label = { Text(if (isUrdu) "کال فون نمبر" else "Phone Number (for Call button)") },
                placeholder = { Text("+92 300 1234567") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("admin_config_phone_input")
            )
        }
        item {
            OutlinedTextField(
                value = whatsapp,
                onValueChange = { if (it.length <= 30) whatsapp = it },
                label = { Text(if (isUrdu) "واٹس ایپ نمبر (ملکی کوڈ کے ساتھ)" else "WhatsApp Number (with country code)") },
                placeholder = { Text("+923001234567") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("admin_config_whatsapp_input")
            )
        }
        item {
            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 300) note = it },
                label = { Text(if (isUrdu) "دستیابی نوٹ (اختیاری)" else "Availability Note (optional)") },
                placeholder = { Text(if (isUrdu) "مثلاً: پیر تا ہفتہ، صبح 10 سے رات 8 بجے تک" else "e.g. Mon–Sat, 10 AM – 8 PM PKT") },
                minLines = 2,
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Button(
                onClick = {
                    isSaving = true
                    onSave(name, email, phone, whatsapp, note) { _, _ ->
                        isSaving = false
                    }
                },
                enabled = !isSaving && name.isNotBlank() && email.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("admin_config_save_button")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (isUrdu) "محفوظ کریں اور تمام صارفین کے لیے اپ ڈیٹ کریں" else "Save Contact Settings")
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminClientDetailSheet(
    isUrdu: Boolean,
    state: UiState<ClientDetailSnapshot>,
    onDismiss: () -> Unit,
    onEmailUser: (email: String, name: String) -> Unit,
    onWhatsAppUser: (phone: String) -> Unit,
    onCallUser: (phone: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        when (state) {
            is UiState.Loading -> Box(
                modifier = Modifier.fillMaxWidth().height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
            }
            is UiState.Error -> Column(modifier = Modifier.padding(24.dp)) {
                Text(text = state.message, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(16.dp))
            }
            is UiState.Success -> {
                val detail = state.data
                val profile = detail.profile
                val pathway = VisaGuideCatalog.findById(profile.selectedVisaId)
                val docsDone = pathway.checklist.count { def ->
                    detail.checklist.any { it.visaId == pathway.id && it.itemKey == def.key && it.completed }
                }
                val stagesDone = pathway.stages.count { def ->
                    detail.stages.any {
                        it.visaId == pathway.id &&
                            it.stageKey == def.key &&
                            StageStatus.fromKey(it.status) == StageStatus.COMPLETED
                    }
                }
                val tasksDone = detail.tasks.count { it.completed }

                LazyColumn(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.displayName.ifBlank { "Traveler" },
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = profile.email.ifBlank { profile.userId },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (profile.phoneNumber.isNotBlank()) {
                                    Text(
                                        text = profile.phoneNumber,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StatusInfo
                                    )
                                }
                            }
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.desc_back))
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (profile.email.isNotBlank()) {
                                OutlinedButton(
                                    onClick = { onEmailUser(profile.email, profile.displayName) },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Gmail")
                                }
                            }
                            if (profile.phoneNumber.isNotBlank()) {
                                OutlinedButton(
                                    onClick = { onWhatsAppUser(profile.phoneNumber) },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_whatsapp),
                                        contentDescription = null,
                                        tint = Color(0xFF25D366),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("WA")
                                }
                                OutlinedButton(
                                    onClick = { onCallUser(profile.phoneNumber) },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Call")
                                }
                            }
                        }
                    }

                    item {
                        HorizontalDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AdminKpiCard(icon = Icons.Rounded.CheckCircle, value = "$docsDone/${pathway.checklist.size}", label = if (isUrdu) "دستاویزات" else "Docs", modifier = Modifier.weight(1f))
                            AdminKpiCard(icon = Icons.Rounded.Schedule, value = "$stagesDone/${pathway.stages.size}", label = if (isUrdu) "مراحل" else "Stages", modifier = Modifier.weight(1f))
                            AdminKpiCard(icon = Icons.Rounded.Forum, value = "$tasksDone/${detail.tasks.size}", label = if (isUrdu) "کام" else "Tasks", modifier = Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${pathway.title.get(isUrdu)} (${pathway.code})${if (profile.targetDate.isNotBlank()) " • ${profile.targetDate}" else ""}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    if (detail.tasks.isNotEmpty()) {
                        item {
                            Text(
                                text = if (isUrdu) "صارف کے کام" else "Applicant Tasks",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        items(detail.tasks, key = { it.id.ifBlank { it.title + it.hashCode() } }) { task ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (task.completed) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = if (task.completed) StatusSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = task.title, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
                                        if (task.dueDate.isNotBlank() || task.note.isNotBlank()) {
                                            Text(
                                                text = listOfNotNull(task.dueDate.takeIf { it.isNotBlank() }, task.note.takeIf { it.isNotBlank() }).joinToString(" • "),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(Modifier.height(28.dp)) }
                }
            }
        }
    }
}
