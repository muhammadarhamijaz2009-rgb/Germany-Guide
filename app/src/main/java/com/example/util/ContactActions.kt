package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import androidx.core.net.toUri

enum class WhatsAppLaunchResult {
    OPENED_APP,
    OPENED_WEB,
    FAILED
}

object ContactActions {
    /**
     * Normalizes phone numbers for WhatsApp's international digits-only format.
     * Examples:
     *   `03158728953`     -> `923158728953`
     *   `3158728953`      -> `923158728953`
     *   `00923158728953`  -> `923158728953`
     *   `+92 315-8728953` -> `923158728953`
     */
    fun sanitizePhoneForWhatsApp(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.startsWith("00") && digits.length > 9 -> digits.removePrefix("00")
            digits.startsWith("03") && digits.length == 11 -> "92${digits.drop(1)}"
            digits.startsWith("3") && digits.length == 10 -> "92$digits"
            else -> digits
        }
    }

    /**
     * Normalizes phone numbers for `tel:` dialer and contact saving intents.
     * Example: Pakistan local `03158728953` -> `+923158728953`
     */
    fun sanitizePhoneForDial(raw: String): String {
        val stripped = buildString {
            raw.trim().forEachIndexed { index, ch ->
                if (ch.isDigit() || (index == 0 && ch == '+')) append(ch)
            }
        }
        return when {
            stripped.startsWith("03") && stripped.length == 11 -> "+92${stripped.drop(1)}"
            stripped.startsWith("3") && stripped.length == 10 -> "+92$stripped"
            stripped.startsWith("92") && stripped.length == 12 -> "+$stripped"
            stripped.startsWith("00") && stripped.length > 9 -> "+${stripped.drop(2)}"
            else -> stripped
        }
    }

    /**
     * Launches WhatsApp directly to the chat screen for [rawPhone], even if the number
     * is not saved in the user's contacts yet.
     * Tries in order:
     * 1. Official WhatsApp (`com.whatsapp`) via `whatsapp://send`
     * 2. WhatsApp Business (`com.whatsapp.w4b`) via `whatsapp://send`
     * 3. Any handler for `whatsapp://send` (e.g. dual/cloned WhatsApp)
     * 4. `https://api.whatsapp.com/send` universal link
     * 5. `https://wa.me/<digits>` web short link
     */
    fun openWhatsAppDetailed(
        context: Context,
        rawPhone: String,
        message: String = ""
    ): WhatsAppLaunchResult {
        val digits = sanitizePhoneForWhatsApp(rawPhone)
        if (digits.length < 10) return WhatsAppLaunchResult.FAILED

        val encodedMsg = if (message.isNotBlank()) "&text=${Uri.encode(message)}" else ""
        val deepLinkUri = "whatsapp://send?phone=$digits$encodedMsg".toUri()

        // 1. Direct WhatsApp app intent (most reliable way to open chat directly without browser hop)
        for (pkg in listOf("com.whatsapp", "com.whatsapp.w4b")) {
            val intent = Intent(Intent.ACTION_VIEW, deepLinkUri).apply {
                setPackage(pkg)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (tryStartActivity(context, intent)) {
                return WhatsAppLaunchResult.OPENED_APP
            }
        }

        // 2. Any installed handler for whatsapp:// (dual messenger / parallel space / alternative build)
        val genericWaIntent = Intent(Intent.ACTION_VIEW, deepLinkUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (tryStartActivity(context, genericWaIntent)) {
            return WhatsAppLaunchResult.OPENED_APP
        }

        // 3. Official HTTPS links (opens WhatsApp app link if supported, otherwise browser)
        val query = if (message.isNotBlank()) "?phone=$digits&text=${Uri.encode(message)}" else "?phone=$digits"
        val apiUrl = "https://api.whatsapp.com/send$query".toUri()
        if (tryStartActivity(context, Intent(Intent.ACTION_VIEW, apiUrl).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        ) {
            return WhatsAppLaunchResult.OPENED_WEB
        }

        val waMeUrl = if (message.isNotBlank()) {
            "https://wa.me/$digits?text=${Uri.encode(message)}".toUri()
        } else {
            "https://wa.me/$digits".toUri()
        }
        if (tryStartActivity(context, Intent(Intent.ACTION_VIEW, waMeUrl).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        ) {
            return WhatsAppLaunchResult.OPENED_WEB
        }

        return WhatsAppLaunchResult.FAILED
    }

    fun openWhatsApp(context: Context, rawPhone: String, message: String = ""): Boolean =
        openWhatsAppDetailed(context, rawPhone, message) != WhatsAppLaunchResult.FAILED

    /**
     * Opens the device Contacts app pre-filled with the advisor's name, phone, and email
     * so users can save the contact with one tap and see it inside WhatsApp & Phone.
     */
    fun openSaveContact(
        context: Context,
        name: String,
        rawPhone: String,
        email: String = ""
    ): Boolean {
        val cleanPhone = sanitizePhoneForDial(rawPhone)
        val intent = Intent(Intent.ACTION_INSERT).apply {
            type = ContactsContract.Contacts.CONTENT_TYPE
            if (name.isNotBlank()) putExtra(ContactsContract.Intents.Insert.NAME, name.trim())
            if (cleanPhone.length >= 7) {
                putExtra(ContactsContract.Intents.Insert.PHONE, cleanPhone)
                putExtra(ContactsContract.Intents.Insert.PHONE_TYPE, ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE)
            }
            if (email.isNotBlank()) {
                putExtra(ContactsContract.Intents.Insert.EMAIL, email.trim())
                putExtra(ContactsContract.Intents.Insert.EMAIL_TYPE, ContactsContract.CommonDataKinds.Email.TYPE_WORK)
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return tryStartActivity(context, intent)
    }

    fun openUrl(context: Context, url: String): Boolean {
        val trimmed = url.trim()
        if (!trimmed.startsWith("https://") && !trimmed.startsWith("http://")) return false
        val intent = Intent(Intent.ACTION_VIEW, trimmed.toUri()).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return tryStartActivity(context, intent)
    }

    fun openDialer(context: Context, rawPhone: String): Boolean {
        val clean = sanitizePhoneForDial(rawPhone)
        if (clean.length < 7) return false
        val intent = Intent(Intent.ACTION_DIAL, "tel:$clean".toUri()).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return tryStartActivity(context, intent)
    }

    /**
     * Opens Gmail / default email client safely across all Android versions.
     * Keeps `@` unencoded inside `mailto:` per RFC 6068 (avoiding `%40` rejection in some Gmail builds)
     * and ALSO populates Intent extras (`EXTRA_EMAIL`, `EXTRA_SUBJECT`, `EXTRA_TEXT`) so newlines
     * and Unicode (Urdu/English) text are never dropped.
     */
    fun openEmailComposer(
        context: Context,
        toEmail: String,
        subject: String = "",
        body: String = ""
    ): Boolean {
        val cleanEmail = toEmail.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) return false
        val mailtoUri = "mailto:$cleanEmail?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}".toUri()
        val sendToIntent = Intent(Intent.ACTION_SENDTO, mailtoUri).apply {
            putExtra(Intent.EXTRA_EMAIL, arrayOf(cleanEmail))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (tryStartActivity(context, sendToIntent)) return true

        val fallback = Intent(Intent.ACTION_SEND).apply {
            type = "message/rfc822"
            putExtra(Intent.EXTRA_EMAIL, arrayOf(cleanEmail))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return tryStartActivity(
            context,
            Intent.createChooser(fallback, "Send email").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
    }

    private fun tryStartActivity(context: Context, intent: Intent): Boolean = try {
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }
}
