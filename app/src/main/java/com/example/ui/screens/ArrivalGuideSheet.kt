package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.DirectionsTransit
import androidx.compose.material.icons.rounded.FlightLand
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.HeritageCrimson
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkObsidian
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.WarmGold
import com.example.util.ContactActions

private data class ArrivalStep(
    val icon: ImageVector,
    val timeframeEn: String,
    val timeframeUr: String,
    val titleEn: String,
    val titleUr: String,
    val detailEn: String,
    val detailUr: String
)

private val arrivalSteps = listOf(
    ArrivalStep(
        icon = Icons.Rounded.HomeWork,
        timeframeEn = "Within 14 days",
        timeframeUr = "14 دن کے اندر",
        titleEn = "1. Anmeldung (Address Registration)",
        titleUr = "1. ایڈریس رجسٹریشن (Anmeldung)",
        detailEn = "Bring your passport + landlord's Wohnungsgeberbestätigung to the local Bürgeramt to register your address.",
        detailUr = "اپنا پاسپورٹ اور مالک مکان کا Wohnungsgeberbestätigung فارم لے کر Bürgeramt میں پتہ رجسٹر کروائیں۔"
    ),
    ArrivalStep(
        icon = Icons.Rounded.AccountBalance,
        timeframeEn = "Week 1",
        timeframeUr = "پہلا ہفتہ",
        titleEn = "2. Open Bank Account & Activate Payout",
        titleUr = "2. بینک اکاؤنٹ کھولیں اور بلاکڈ اکاؤنٹ چلائیں",
        detailEn = "Open a German IBAN account (e.g., Sparkasse, Commerzbank, N26) and link it to your blocked account provider for monthly payouts.",
        detailUr = "جرمن بینک اکاؤنٹ کھول کر اپنی بلاکڈ اکاؤنٹ کمپنی سے لنک کریں تاکہ ماہانہ رقم آنا شروع ہو۔"
    ),
    ArrivalStep(
        icon = Icons.Rounded.HealthAndSafety,
        timeframeEn = "Week 1",
        timeframeUr = "پہلا ہفتہ",
        titleEn = "3. Activate Health Insurance",
        titleUr = "3. ہیلتھ انشورنس فعال کریں",
        detailEn = "Notify TK, Barmer, AOK, or your provider that you have arrived so they send your insurance number and chip card.",
        detailUr = "اپنی انشورنس کمپنی (TK / Barmer / AOK) کو آمد کی اطلاع دیں تاکہ آپ کو انشورنس کارڈ اور نمبر مل جائے۔"
    ),
    ArrivalStep(
        icon = Icons.Rounded.SimCard,
        timeframeEn = "Day 1 – 3",
        timeframeUr = "پہلے 3 دن",
        titleEn = "4. Get a German SIM Card",
        titleUr = "4. جرمن سم کارڈ حاصل کریں",
        detailEn = "Pick up a prepaid or eSIM plan (Aldi Talk, Fraenk, Telekom, Vodafone, O2). Passport verification (PostIdent/VideoIdent) is required.",
        detailUr = "پاسپورٹ کی تصدیق کے ساتھ جرمن پری پیڈ سم یا eSIM حاصل کریں۔"
    ),
    ArrivalStep(
        icon = Icons.AutoMirrored.Rounded.ReceiptLong,
        timeframeEn = "Week 2 – 4",
        timeframeUr = "2 تا 4 ہفتے",
        titleEn = "5. Receive Tax ID (Steuer-ID) & Put Name on Mailbox",
        titleUr = "5. ٹیکس آئی ڈی (Steuer-ID) اور میل باکس پر نام",
        detailEn = "Your Steuer-ID arrives automatically by post after Anmeldung — make sure your surname is clearly visible on your mailbox.",
        detailUr = "Anmeldung کے بعد Steuer-ID خود ڈاک سے آتی ہے، اس لیے لیٹر باکس پر اپنا نام واضح ضرور لکھوائیں۔"
    ),
    ArrivalStep(
        icon = Icons.Rounded.School,
        timeframeEn = "Week 1 – 2",
        timeframeUr = "1 تا 2 ہفتے",
        titleEn = "6. Finalize Enrollment / Employer Onboarding",
        titleUr = "6. یونیورسٹی اندراج یا کمپنی جوائننگ",
        detailEn = "Submit your German IBAN, health insurance confirmation, and Anmeldung to your university or employer.",
        detailUr = "یونیورسٹی یا کمپنی کو اپنا IBAN، ہیلتھ انشورنس اور Anmeldung کی کاپی جمع کروائیں۔"
    ),
    ArrivalStep(
        icon = Icons.Rounded.DirectionsTransit,
        timeframeEn = "Week 1 – 2",
        timeframeUr = "1 تا 2 ہفتے",
        titleEn = "7. Public Transport Ticket",
        titleUr = "7. پبلک ٹرانسپورٹ پاس",
        detailEn = "Check if your university includes a Semesterticket; otherwise consider the nationwide Deutschlandticket subscription.",
        detailUr = "چیک کریں کہ آیا یونیورسٹی کارڈ میں فری ٹریول پاس شامل ہے، ورنہ Deutschlandticket حاصل کریں۔"
    ),
    ArrivalStep(
        icon = Icons.Rounded.Badge,
        timeframeEn = "6–8 wks before expiry",
        timeframeUr = "ویزا ختم ہونے سے 6–8 ہفتے پہلے",
        titleEn = "8. Apply for Residence Permit (Aufenthaltstitel)",
        titleUr = "8. ریزیڈنس پرمٹ (Aufenthaltstitel) کی درخواست",
        detailEn = "Book an appointment at the Ausländerbehörde to convert your entry visa into a multi-year electronic residence card.",
        detailUr = "Ausländerbehörde سے اپوائنٹمنٹ لے کر اپنے ویزے کو رہائشی کارڈ میں تبدیل کروائیں۔"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArrivalGuideBottomSheet(
    isUrdu: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Banner
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .background(Brush.linearGradient(listOf(InkObsidian, InkCharcoal)))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.FlightLand,
                            contentDescription = null,
                            tint = WarmGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isUrdu) "جرمنی پہنچنے کے بعد پہلے 14 دن" else "First 14 Days in Germany",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    Text(
                        text = if (isUrdu) "آمد کے بعد ہر ضروری کام کی ترتیب وار گائیڈ تاکہ کوئی جرمانہ یا تاخیر نہ ہو۔"
                        else "Essential post-arrival steps so you settle in smoothly with zero delays or penalties.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            arrivalSteps.forEach { step ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = step.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = if (isUrdu) step.titleUr else step.titleEn,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isUrdu) step.timeframeUr else step.timeframeEn,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = if (isUrdu) step.detailUr else step.detailEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Emergency Numbers in Germany
            Text(
                text = if (isUrdu) "جرمنی کے اہم ایمرجنسی نمبرز" else "Germany Emergency Numbers",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 4.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EmergencyPill(
                    modifier = Modifier.weight(1f).testTag("emergency_112"),
                    number = "112",
                    label = if (isUrdu) "ایمبولینس / فائر" else "Ambulance / Fire",
                    color = HeritageCrimson,
                    onClick = { ContactActions.openDialer(context, "112") }
                )
                EmergencyPill(
                    modifier = Modifier.weight(1f).testTag("emergency_110"),
                    number = "110",
                    label = if (isUrdu) "پولیس" else "Police",
                    color = StatusInfo,
                    onClick = { ContactActions.openDialer(context, "110") }
                )
                EmergencyPill(
                    modifier = Modifier.weight(1f).testTag("emergency_116117"),
                    number = "116 117",
                    label = if (isUrdu) "آن کال ڈاکٹر" else "On-Call Doctor",
                    color = MaterialTheme.colorScheme.secondary,
                    onClick = { ContactActions.openDialer(context, "116117") }
                )
            }

            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun EmergencyPill(
    number: String,
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(Icons.Rounded.Call, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            Text(
                text = number,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
