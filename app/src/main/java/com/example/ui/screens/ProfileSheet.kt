package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.ThemeMode
import com.example.model.UserProfile
import com.example.ui.components.themeModeLabel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileBottomSheet(
    isUrdu: Boolean,
    themeMode: ThemeMode,
    email: String,
    profile: UserProfile?,
    fallbackName: String,
    isAdmin: Boolean,
    onDismiss: () -> Unit,
    onSaveProfile: (displayName: String, targetDate: String, phoneNumber: String) -> Unit,
    onToggleLanguage: () -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onSignOut: () -> Unit
) {
    var name by remember(profile?.displayName) {
        mutableStateOf(profile?.displayName?.ifBlank { fallbackName } ?: fallbackName)
    }
    var targetDate by remember(profile?.targetDate) {
        mutableStateOf(profile?.targetDate.orEmpty())
    }
    var phoneNumber by remember(profile?.phoneNumber) {
        mutableStateOf(profile?.phoneNumber.orEmpty())
    }
    var showSignOutConfirm by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isUrdu) "پروفائل اور ترتیبات" else "Profile & Settings",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (email.isNotBlank()) {
                Text(
                    text = email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = if (isUrdu) "آپ تب تک لاگ ان رہیں گے جب تک خود سائن آؤٹ نہ کریں"
                else "You stay logged in until you choose to sign out",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )

            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 100) name = it },
                label = { Text(if (isUrdu) "نام" else "Display name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
            )
            OutlinedTextField(
                value = targetDate,
                onValueChange = { if (it.length <= 40) targetDate = it },
                label = { Text(if (isUrdu) "متوقع روانگی / انٹیک" else "Target intake / arrival") },
                placeholder = { Text(if (isUrdu) "مثال: اکتوبر 2026" else "e.g. Winter 2026") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("profile_target_input")
            )
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { if (it.length <= 30) phoneNumber = it },
                label = { Text(if (isUrdu) "آپ کا فون / واٹس ایپ (اختیاری)" else "Phone / WhatsApp (optional)") },
                placeholder = { Text("+92 300 1234567") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("profile_phone_input")
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))

            Text(
                text = if (isUrdu) "ظاہری موڈ (تھیم)" else "Appearance",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            val systemDark = isSystemInDarkTheme()
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ThemeMode.entries.forEach { mode ->
                    val icon = when (mode) {
                        ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                        ThemeMode.LIGHT -> Icons.Rounded.LightMode
                        ThemeMode.DARK -> Icons.Rounded.DarkMode
                    }
                    FilterChip(
                        selected = themeMode == mode,
                        onClick = { onSelectThemeMode(mode) },
                        leadingIcon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = { Text(themeModeLabel(mode, isUrdu, systemDark)) },
                        modifier = Modifier.testTag("profile_theme_${mode.key}")
                    )
                }
            }

            Text(
                text = if (isUrdu) "زبان" else "Language",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !isUrdu,
                    onClick = { if (isUrdu) onToggleLanguage() },
                    label = { Text(AppLanguage.EN.label) }
                )
                FilterChip(
                    selected = isUrdu,
                    onClick = { if (!isUrdu) onToggleLanguage() },
                    label = { Text(AppLanguage.UR.label) }
                )
            }

            Button(
                onClick = {
                    onSaveProfile(name, targetDate, phoneNumber)
                    onDismiss()
                },
                enabled = name.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("profile_save_button")
            ) {
                Text(if (isUrdu) "محفوظ کریں" else "Save Changes")
            }

            if (isAdmin) {
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenAdminDashboard()
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("profile_open_admin_button")
                ) {
                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (isUrdu) "ایڈمن ڈیش بورڈ کھولیں" else "Open Admin Dashboard")
                }
            }

            HorizontalDivider()

            OutlinedButton(
                onClick = { showSignOutConfirm = true },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("sign_out_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text(if (isUrdu) "سائن آؤٹ کریں" else stringResource(R.string.action_sign_out))
            }

            Spacer(Modifier.height(18.dp))
        }
    }

    if (showSignOutConfirm) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirm = false },
            title = {
                Text(if (isUrdu) "سائن آؤٹ کرنا چاہتے ہیں؟" else "Sign out of Germany Guide?")
            },
            text = {
                Text(
                    if (isUrdu) "سائن آؤٹ کرنے پر اگلی بار دوبارہ گوگل اکاؤنٹ سے لاگ ان کرنا ہوگا۔ آپ کا تمام ڈیٹا محفوظ رہے گا۔"
                    else "Your progress stays safely synced in the cloud, and you will need to sign in again next time."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutConfirm = false
                        onDismiss()
                        onSignOut()
                    },
                    modifier = Modifier.testTag("confirm_sign_out_button")
                ) {
                    Text(if (isUrdu) "ہاں، سائن آؤٹ کریں" else "Yes, Sign out")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showSignOutConfirm = false },
                    modifier = Modifier.testTag("cancel_sign_out_button")
                ) {
                    Text(if (isUrdu) "منسوخ کریں" else "Stay Logged In")
                }
            }
        )
    }
}
