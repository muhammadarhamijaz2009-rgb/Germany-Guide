package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AdvisorConfig
import com.example.model.InquiryStatus
import com.example.model.VisaInquiry
import com.example.ui.theme.StatusSuccess

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactInquirySheet(
    isUrdu: Boolean,
    advisorConfig: AdvisorConfig,
    userName: String,
    userEmail: String,
    userPhoneInitial: String,
    activeVisaId: String,
    myInquiries: List<VisaInquiry>,
    onDismiss: () -> Unit,
    onEmailAdvisor: (subject: String, message: String, phone: String) -> Unit,
    onWhatsAppAdvisor: () -> Unit,
    onCallAdvisor: () -> Unit,
    onSubmitInquiry: (subject: String, message: String, phone: String, onDone: () -> Unit) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var phone by remember(userPhoneInitial) { mutableStateOf(userPhoneInitial) }
    var isSending by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = if (isUrdu) "مشیر سے رابطہ کریں" else "Contact Advisor",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isUrdu) "ای میل، واٹس ایپ یا کال کے ذریعے رابطہ کریں یا پیغام بھیجیں۔"
                    else "Reach out directly by Gmail, WhatsApp, Call, or send a tracked message.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onEmailAdvisor(subject, message, phone) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isUrdu) "جی میل" else "Gmail", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onWhatsAppAdvisor,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_whatsapp),
                            contentDescription = null,
                            tint = Color(0xFF25D366),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("WA", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onCallAdvisor,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isUrdu) "کال" else "Call", maxLines = 1)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = advisorConfig.email,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                if (advisorConfig.phoneNumber.isNotBlank() || advisorConfig.whatsappNumber.isNotBlank()) {
                    Text(
                        text = advisorConfig.phoneNumber.ifBlank { advisorConfig.whatsappNumber },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                HorizontalDivider()
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (isUrdu) "نیا پیغام بھیجیں" else "Send a Message",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = subject,
                    onValueChange = { if (it.length <= 120) subject = it },
                    label = { Text(if (isUrdu) "موضوع" else "Subject") },
                    placeholder = { Text(if (isUrdu) "مثلاً: بلاکڈ اکاؤنٹ یا اپوائنٹمنٹ" else "e.g. Blocked account or appointment help") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("inquiry_subject_input")
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { if (it.length <= 30) phone = it },
                    label = { Text(if (isUrdu) "آپ کا فون / واٹس ایپ (اختیاری)" else "Your Phone / WhatsApp (optional)") },
                    placeholder = { Text("+92 300 1234567") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("inquiry_phone_input")
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = message,
                    onValueChange = { if (it.length <= 1500) message = it },
                    label = { Text(if (isUrdu) "آپ کا سوال / تفصیل" else "Your Question / Details") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth().testTag("inquiry_message_input")
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        isSending = true
                        onSubmitInquiry(subject, message, phone) {
                            subject = ""
                            message = ""
                            isSending = false
                        }
                    },
                    enabled = !isSending && subject.isNotBlank() && message.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("inquiry_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (isUrdu) "پیغام بھیجیں" else "Send Message")
                }
                if (userName.isNotBlank() && userEmail.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isUrdu) "بھیجنے والا: $userName ($userEmail)" else "Sending as $userName ($userEmail) • $activeVisaId",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (myInquiries.isNotEmpty()) {
                item {
                    HorizontalDivider()
                    Text(
                        text = if (isUrdu) "میرے پیغامات اور جوابات" else "My Messages & Replies",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                items(myInquiries, key = { it.id.ifBlank { it.subject + it.hashCode() } }) { inq ->
                    val status = InquiryStatus.fromKey(inq.status)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = inq.subject,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (status == InquiryStatus.REPLIED) StatusSuccess.copy(alpha = 0.16f)
                                    else MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = status.label.get(isUrdu),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (status == InquiryStatus.REPLIED) StatusSuccess
                                        else MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = inq.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (inq.adminReply.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Column(modifier = Modifier.padding(10.dp).fillMaxWidth()) {
                                        Text(
                                            text = if (isUrdu) "مشیر کا جواب:" else "Advisor Reply:",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = StatusSuccess
                                        )
                                        Text(
                                            text = inq.adminReply,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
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
