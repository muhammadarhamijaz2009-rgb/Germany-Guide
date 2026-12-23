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
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.VisaGuideCatalog
import com.example.model.ContactChannel
import com.example.model.ContactEvent
import com.example.model.UiState
import com.example.ui.theme.InkObsidian
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.WarmGold
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun AdminContactAlertsPane(
    isUrdu: Boolean,
    eventsState: UiState<List<ContactEvent>>,
    onEmailUser: (email: String, name: String) -> Unit,
    onWhatsAppUser: (phone: String) -> Unit,
    onCallUser: (phone: String) -> Unit,
    onDeleteEvent: (eventId: String) -> Unit
) {
    val dateFormatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    when (eventsState) {
        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
        }
        is UiState.Error -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(text = eventsState.message, color = MaterialTheme.colorScheme.error)
        }
        is UiState.Success -> {
            val events = eventsState.data
            if (events.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(28.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (isUrdu) "ابھی تک کوئی رابطہ الرٹ نہیں آیا" else "No contact alerts yet",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isUrdu) "جب بھی کوئی صارف ایپ سے واٹس ایپ، کال یا جی میل دبائے گا، اس کا نام اور تفصیل یہاں فوراً شو ہوگی۔"
                        else "Whenever any user taps WhatsApp, Call, or Gmail inside the app, their name, visa category, and time appear here instantly.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isUrdu) "نوٹ: یہ الرٹس ایپ کے اندر سے واٹس ایپ، کال یا جی میل بٹن دبانے پر فوراً محفوظ ہوتے ہیں۔"
                                else "Note: Alerts record every time a user initiates WhatsApp, Call, or Gmail from inside the app (Android blocks reading private external chats/calls).",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    items(events, key = { it.id.ifBlank { it.userId + it.hashCode() } }) { ev ->
                        val channel = ContactChannel.fromKey(ev.channel)
                        val pathway = VisaGuideCatalog.findById(ev.visaId)
                        val timeLabel = ev.createdAt?.toDate()?.let { dateFormatter.format(it) }.orEmpty()

                        val badgeColor = when (channel) {
                            ContactChannel.WHATSAPP -> Color(0xFF25D366)
                            ContactChannel.CALL -> StatusInfo
                            ContactChannel.EMAIL -> InkObsidian
                        }

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(badgeColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        when (channel) {
                                            ContactChannel.WHATSAPP -> Icon(
                                                painter = painterResource(R.drawable.ic_whatsapp),
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            ContactChannel.CALL -> Icon(
                                                imageVector = Icons.Rounded.Call,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            ContactChannel.EMAIL -> Icon(
                                                imageVector = Icons.Rounded.Email,
                                                contentDescription = null,
                                                tint = WarmGold,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isUrdu) {
                                                "${ev.userName} نے ${channel.label.ur} کے ذریعے رابطہ کیا"
                                            } else {
                                                "${ev.userName} reached out via ${channel.label.en}"
                                            },
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = buildString {
                                                append(pathway.code)
                                                if (timeLabel.isNotBlank()) append(" • $timeLabel")
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    IconButton(onClick = { onDeleteEvent(ev.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = stringResource(R.string.desc_delete_task),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                if (ev.userEmail.isNotBlank() || ev.note.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = listOfNotNull(
                                            ev.userEmail.takeIf { it.isNotBlank() },
                                            ev.note.takeIf { it.isNotBlank() }
                                        ).joinToString(" • "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    if (ev.userEmail.isNotBlank()) {
                                        IconButton(onClick = { onEmailUser(ev.userEmail, ev.userName) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Email,
                                                contentDescription = stringResource(R.string.desc_quick_email),
                                                tint = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    if (ev.userPhone.isNotBlank()) {
                                        IconButton(onClick = { onWhatsAppUser(ev.userPhone) }) {
                                            Icon(
                                                painter = painterResource(R.drawable.ic_whatsapp),
                                                contentDescription = stringResource(R.string.desc_quick_whatsapp),
                                                tint = Color(0xFF25D366),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        IconButton(onClick = { onCallUser(ev.userPhone) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Call,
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

                    item { Spacer(Modifier.height(24.dp)) }
                }
            }
        }
    }
}
