package com.example.ui.auth

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import android.widget.Toast
import java.security.MessageDigest
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.model.ThemeMode
import com.example.ui.components.ThemeModeButton
import com.example.ui.theme.HeritageCrimson
import com.example.ui.theme.InkObsidian
import com.example.ui.theme.WarmGold
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Returns the colon-separated SHA-1 fingerprint of the currently installed APK signing certificate.
 * Helpful when diagnosing Google Sign-In OAuth mismatches in locally built APKs.
 */
@Suppress("DEPRECATION")
fun getAppSigningSha1(context: Context): String? = try {
    val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_SIGNING_CERTIFICATES
        )
    } else {
        context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_SIGNATURES
        )
    }
    val certBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        pkgInfo.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
    } else {
        pkgInfo.signatures?.firstOrNull()?.toByteArray()
    } ?: return null
    val digest = MessageDigest.getInstance("SHA-1").digest(certBytes)
    digest.joinToString(":") { "%02X".format(it) }
} catch (e: Exception) {
    Log.w("Auth", "Could not read signing SHA-1: ${e.message}")
    null
}

private fun formatConfigError(context: Context, isUrdu: Boolean, rawDetail: String): String {
    val sha1 = getAppSigningSha1(context)
    return if (isUrdu) {
        buildString {
            appendLine("گوگل سائن ان مکمل نہیں ہو سکا (ممکنہ SHA-1 / Firebase کنفیگریشن فرق)۔")
            if (!sha1.isNullOrBlank()) {
                appendLine("اس APK کا SHA-1:")
                appendLine(sha1)
                appendLine("اسے Firebase Console ← Project Settings ← com.aistudio.germanyvisa.krmvqz میں Add fingerprint کریں اور نیا google-services.json استعمال کریں۔")
            }
            if (rawDetail.isNotBlank()) {
                append("تفصیل: $rawDetail")
            }
        }
    } else {
        buildString {
            appendLine("Google Sign-In failed (likely SHA-1 / Firebase OAuth mismatch for this APK).")
            if (!sha1.isNullOrBlank()) {
                appendLine("Installed APK SHA-1:")
                appendLine(sha1)
                appendLine("Add this fingerprint in Firebase Console → Project Settings → com.aistudio.germanyvisa.krmvqz, then re-download google-services.json.")
            }
            if (rawDetail.isNotBlank()) {
                append("Details: $rawDetail")
            }
        }
    }
}

private fun isUserDismissal(message: String?): Boolean {
    if (message.isNullOrBlank()) return false
    val lower = message.lowercase()
    return lower.contains("activity is cancelled by the user") ||
        lower.contains("canceled by user") ||
        lower.contains("cancelled by user") ||
        lower.contains("user canceled") ||
        lower.contains("user cancelled") ||
        lower.contains("user dismissed")
}

private fun looksLikeOAuthConfigError(message: String?): Boolean {
    if (message.isNullOrBlank()) return false
    val lower = message.lowercase()
    return lower.contains("28444") ||
        lower.contains("developer console") ||
        lower.contains("developer_error") ||
        lower.contains("whitelist") ||
        lower.contains("not set up") ||
        lower.contains("reauth") ||
        lower.contains("cannot find a matching") ||
        lower.contains("signature") ||
        lower.contains("12500") ||
        lower.contains("12501") ||
        lower.contains("[16]") ||
        lower.contains("[10]") ||
        lower.contains("invalid")
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    scope.launch {
        try {
            val result = withTimeoutOrNull(1500L) {
                credentialManager.getCredential(activity, request).credential
            }
            if (result is CustomCredential && result.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(result.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    isUrdu: Boolean,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError(
            if (isUrdu) "سائن ان لانچ کرنے کے لیے ایکٹیویٹی دستیاب نہیں ہے۔"
            else "Unable to launch Google Sign-In without an Activity context"
        )
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError(
            if (isUrdu) "گوگل سائن ان کنفیگریشن غائب ہے۔"
            else "Google Sign-In configuration missing: default_web_client_id not found"
        )
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val authResult = Firebase.auth
                    .signInWithCredential(GoogleAuthProvider.getCredential(token, null))
                    .await()
                if (authResult.user != null || Firebase.auth.currentUser != null) {
                    onAuthSuccess()
                } else {
                    onAuthError(
                        if (isUrdu) "لاگ ان کی تصدیق مکمل نہیں ہو سکی۔ دوبارہ کوشش کریں۔"
                        else "Google Sign-In completed without an active user session. Please try again."
                    )
                }
            } else {
                onAuthError(
                    if (isUrdu) "غیر متوقع لاگ ان جواب موصول ہوا۔ دوبارہ کوشش کریں۔"
                    else "Unexpected credential type returned. Please try again."
                )
            }
        } catch (e: GetCredentialCancellationException) {
            val msg = e.message.orEmpty()
            Log.w("Auth", "Google Sign-In cancelled/error: type=${e.type} msg=$msg", e)
            if (looksLikeOAuthConfigError(msg) || (!isUserDismissal(msg) && msg.isNotBlank())) {
                onAuthError(formatConfigError(context, isUrdu, msg))
            } else {
                onAuthCancelled()
            }
        } catch (e: NoCredentialException) {
            val msg = e.message.orEmpty()
            Log.w("Auth", "No Google credential returned: $msg", e)
            if (looksLikeOAuthConfigError(msg)) {
                onAuthError(formatConfigError(context, isUrdu, msg))
            } else {
                onAuthError(
                    if (isUrdu) "اس ڈیوائس پر کوئی گوگل اکاؤنٹ لاگ ان نہیں ملا یا اس APK کا SHA-1 رجسٹر نہیں ہے۔"
                    else "No Google account credential available. Sign in to Gmail on your phone, or verify this APK's SHA-1 is registered in Firebase."
                )
            }
        } catch (e: GetCredentialUnsupportedException) {
            Log.e("Auth", "Credential Manager unsupported: ${e.message}", e)
            onAuthError(
                if (isUrdu) "اس ڈیوائس پر Google Play Services دستیاب یا اپ ڈیٹ نہیں ہے۔"
                else "Google Play Services is required for Google Sign-In on this device."
            )
        } catch (e: GoogleIdTokenParsingException) {
            Log.e("Auth", "Invalid Google ID token: ${e.message}", e)
            onAuthError(formatConfigError(context, isUrdu, e.message ?: "GoogleIdTokenParsingException"))
        } catch (e: GetCredentialException) {
            val msg = "${e.type}: ${e.message.orEmpty()}"
            Log.e("Auth", "Credential Manager exception: $msg", e)
            onAuthError(formatConfigError(context, isUrdu, msg))
        } catch (e: FirebaseAuthException) {
            val msg = "${e.errorCode}: ${e.message.orEmpty()}"
            Log.e("Auth", "FirebaseAuthException: $msg", e)
            onAuthError(formatConfigError(context, isUrdu, msg))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            val msg = e.localizedMessage ?: e.javaClass.simpleName
            onAuthError(formatConfigError(context, isUrdu, msg))
        }
    }
}

fun performSignOut(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}

@Composable
fun AuthScreen(
    isUrdu: Boolean,
    onToggleLanguage: () -> Unit,
    onAuthSuccess: () -> Unit,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    isDarkTheme: Boolean = false,
    onSelectThemeMode: (ThemeMode) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser != null) {
            onAuthSuccess()
            return@LaunchedEffect
        }
        // Let the first two frames commit and SurfaceSyncGroup finish before Credential Manager IPC.
        withFrameNanos { }
        withFrameNanos { }
        delay(450L)
        attemptAutoSignIn(
            context = context,
            credentialManager = CredentialManager.create(context),
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    val bgBrush = if (isDarkTheme) {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF0E1117), Color(0xFF151922), MaterialTheme.colorScheme.background)
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.surfaceVariant)
        )
    }
    val topBarContentColor = if (isDarkTheme) Color.White else MaterialTheme.colorScheme.onBackground
    val topPillColor = if (isDarkTheme) Color.White.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with subtle flag indicator, theme switcher, and bilingual toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(width = 6.dp, height = 22.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                Brush.verticalGradient(listOf(InkObsidian, HeritageCrimson, WarmGold))
                            )
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (isUrdu) "جرمنی گائیڈ" else "GERMANY GUIDE",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = WarmGold
                        )
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    ThemeModeButton(
                        themeMode = themeMode,
                        isUrdu = isUrdu,
                        onSelectThemeMode = onSelectThemeMode
                    )
                    Spacer(Modifier.width(4.dp))
                    Surface(
                        onClick = onToggleLanguage,
                        shape = RoundedCornerShape(24.dp),
                        color = topPillColor,
                        tonalElevation = if (isDarkTheme) 0.dp else 1.dp,
                        modifier = Modifier.testTag("auth_language_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Translate,
                                contentDescription = stringResource(R.string.action_toggle_language),
                                tint = topBarContentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isUrdu) "EN" else "اردو",
                                style = MaterialTheme.typography.labelMedium,
                                color = topBarContentColor
                            )
                        }
                    }
                }
            }

            // Editorial Hero Artwork
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(210.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(R.drawable.img_auth_banner),
                    contentDescription = stringResource(R.string.desc_auth_banner),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, InkObsidian.copy(alpha = 0.72f))
                            )
                        )
                )
            }

            Spacer(Modifier.height(24.dp))

            // Elevated Sign-in Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isUrdu) "جرمنی ویزا کا مکمل رہنما" else "Your Roadmap to Germany",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (isUrdu)
                            "اسٹوڈنٹ، ڈول اسٹوڈیم، آؤسبلڈنگ، لینگویج کورس، اپورچونیٹی کارڈ، بلیو کارڈ اور فیملی ری یونین ویزا کے لیے مرحلہ وار چیک لسٹ اور کلاؤڈ سنک۔"
                        else
                            "Bilingual step-by-step guidance, checklists, and cloud-synced progress for all 7 major German visa pathways.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(20.dp))

                    FeatureBullet(
                        icon = Icons.Rounded.CheckCircle,
                        text = if (isUrdu) "7 ویزا کیٹیگریز اور مکمل چیک لسٹس" else "7 visa pathways with verified checklists"
                    )
                    Spacer(Modifier.height(10.dp))
                    FeatureBullet(
                        icon = Icons.Rounded.Calculate,
                        text = if (isUrdu) "اپورچونیٹی کارڈ پوائنٹس اور اخراجات کیلکولیٹر" else "Opportunity Card points & blocked account tools"
                    )
                    Spacer(Modifier.height(10.dp))
                    FeatureBullet(
                        icon = Icons.Rounded.CloudDone,
                        text = if (isUrdu) "گوگل اکاؤنٹ سے تمام ڈیٹا محفوظ سنک" else "Securely synced across devices with Google"
                    )

                    if (errorMessage != null) {
                        val currentError = errorMessage.orEmpty()
                        val appSha1 = remember(currentError) {
                            if (currentError.contains("SHA-1")) getAppSigningSha1(context) else null
                        }
                        Spacer(Modifier.height(14.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_error_banner")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                SelectionContainer {
                                    Text(
                                        text = currentError,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.tertiary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                if (!appSha1.isNullOrBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    TextButton(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText("App SHA-1", appSha1))
                                            Toast.makeText(
                                                context,
                                                if (isUrdu) "SHA-1 کاپی ہو گیا" else "SHA-1 copied",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        modifier = Modifier.testTag("copy_sha1_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ContentCopy,
                                            contentDescription = if (isUrdu) "SHA-1 کاپی کریں" else "Copy SHA-1",
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (isUrdu) "SHA-1 کاپی کریں" else "Copy SHA-1",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(22.dp))

                    Button(
                        onClick = {
                            errorMessage = null
                            isLoading = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = CredentialManager.create(context),
                                isUrdu = isUrdu,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                scope = scope,
                                onAuthCancelled = {
                                    isLoading = false
                                }
                            )
                        },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "G",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = InkObsidian
                                    )
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = if (isUrdu) "موجودہ Gmail سے سائن ان کریں" else "Continue with Google",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = if (isUrdu)
                            "آپ ایک بار سائن ان کرنے کے بعد خود سائن آؤٹ نہ کرنے تک لاگ ان رہیں گے۔ گوگل اسکرین پر اپنی موجودہ Gmail استعمال کریں۔"
                        else
                            "Once signed in on your phone, you stay logged in until you tap Sign out. Use your existing Gmail on the Google prompt.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun FeatureBullet(icon: ImageVector, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
