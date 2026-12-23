package com.example.data

import com.example.model.LocalizedText
import com.example.model.VisaChecklistDef
import com.example.model.VisaFaqDef
import com.example.model.VisaPathway
import com.example.model.VisaStageDef

object VisaGuideCatalogPart2 {

    fun opportunityCardPathway() = VisaPathway(
        id = "opportunity_card",
        code = "§ 20a",
        title = LocalizedText("Opportunity Card (Chancenkarte)", "اپورچونیٹی کارڈ (چانسن کارٹے)"),
        subtitle = LocalizedText("1-year points-based job seeker visa", "1 سالہ پوائنٹس پر مبنی جاب سیکر ویزا"),
        overview = LocalizedText(
            "Come to Germany for up to 12 months without a prior job offer to find qualified employment. Work up to 20 hours/week part-time or do 2-week trial jobs while interviewing directly with German employers.",
            "بغیر کسی جاب آفر کے 12 ماہ کے لیے جرمنی آئیں اور ملازمت تلاش کریں۔ اس دوران ہفتے میں 20 گھنٹے پارٹ ٹائم کام اور 2 ہفتے کی ٹرائل جاب کرنے کی بھی اجازت ہے۔"
        ),
        processingTime = LocalizedText("4 – 10 weeks", "4 تا 10 ہفتے"),
        financialRequirement = LocalizedText("€13,092 / yr (€1,091/mo)", "13,092 یورو سالانہ (1,091 ماہانہ)"),
        languageRequirement = LocalizedText("German A1 OR English B2", "جرمن A1 یا انگریزی B2"),
        visaFeeEur = 75,
        blockedAccountRequiredEur = 13092,
        eligibilityPoints = listOf(
            LocalizedText("Minimum 2-year vocational degree or university degree recognized in home country", "کم از کم 2 سالہ ڈپلومہ یا یونیورسٹی ڈگری"),
            LocalizedText("German A1 OR English B2 (mandatory basic gate)", "جرمن A1 یا انگریزی B2 (لازمی شرط)"),
            LocalizedText("Score at least 6 points (or hold full German equivalency / Fachkraft status)", "کم از کم 6 پوائنٹس یا جرمنی میں مکمل مساوی ڈگری"),
            LocalizedText("Blocked account of €1,091/month (€13,092/year) or part-time job contract", "13,092 یورو بلاکڈ اکاؤنٹ یا پارٹ ٹائم معاہدہ")
        ),
        stages = listOf(
            VisaStageDef("check_anabin_zab", 1, LocalizedText("Check Degree on Anabin / ZAB", "اینابِن یا زیڈ اے بی پر ڈگری چیک کریں"),
                LocalizedText("Confirm your university is H+ and degree is comparable — full recognition bypasses the 6-point test!", "تصدیق کریں کہ یونیورسٹی H+ ہے اور ڈگری مساوی ہے یا نہیں۔"),
                LocalizedText("2 – 6 weeks", "2 تا 6 ہفتے")),
            VisaStageDef("calculate_points", 2, LocalizedText("Verify 6+ Points via Calculator", "کیلکولیٹر سے 6+ پوائنٹس کی تصدیق کریں"),
                LocalizedText("Gather evidence for every claimed point: age, experience, language, prior Germany stay, spouse.", "ہر پوائنٹ کے ثبوت (تجربہ، زبان، عمر) جمع کریں۔"),
                LocalizedText("1 week", "1 ہفتہ")),
            VisaStageDef("secure_finances", 3, LocalizedText("Open €13,092 Blocked Account", "13,092 یورو کا بلاکڈ اکاؤنٹ کھلوائیں"),
                LocalizedText("Deposit €1,091 × 12 months (or bring a formal obligation letter Verpflichtungserklärung).", "1,091 یورو ماہانہ کے حساب سے 12 ماہ کی رقم بلاک کریں۔"),
                LocalizedText("1 – 2 weeks", "1 تا 2 ہفتے")),
            VisaStageDef("apply_portal", 4, LocalizedText("Submit via Consular Services Portal", "قونصلر سروسز پورٹل پر اپلائی کریں"),
                LocalizedText("Upload PDFs online for pre-check before your biometric appointment at the embassy or VFS.", "بائیومیٹرک اپوائنٹمنٹ سے قبل دستاویزات آن لائن اپ لوڈ کریں۔"),
                LocalizedText("4 – 10 weeks", "4 تا 10 ہفتے"))
        ),
        checklist = listOf(
            VisaChecklistDef("passport", LocalizedText("Valid Passport", "درست پاسپورٹ"),
                LocalizedText("Minimum 15 months validity recommended.", "کم از کم 15 ماہ کی میعاد تجویز کردہ۔"),
                LocalizedText("Include copies of bio page.", "بائیو پیج کی کاپیاں شامل کریں۔")),
            VisaChecklistDef("anabin_zab_proof", LocalizedText("Anabin Printout or ZAB Statement", "اینابِن پرنٹ آؤٹ یا زیڈ اے بی رپورٹ"),
                LocalizedText("Proof of degree recognition (H+ university & 'entspricht' degree).", "ڈگری اور یونیورسٹی کی تسلیم شدگی کا ثبوت۔"),
                LocalizedText("Use the Tools tab Points Calculator to verify your score.", "ٹولز ٹیب میں اپنا پوائنٹ اسکور چیک کریں۔")),
            VisaChecklistDef("language_proof_opp", LocalizedText("Language Certificate (EN B2 / DE A1–B2)", "زبان کا سرٹیفکیٹ (EN B2 / DE A1–B2)"),
                LocalizedText("IELTS 5.5–6.0+ (B2) or Goethe/Telc/ÖSD German certificate.", "آئی ای ایل ٹی ایس یا گوئتھے/ٹیلک سرٹیفکیٹ۔"),
                LocalizedText("Higher German (B1/B2) adds 2–3 bonus points.", "اعلیٰ جرمن لیول اضافی پوائنٹس دلاتا ہے۔")),
            VisaChecklistDef("experience_letters", LocalizedText("Employment Reference Letters", "ملازمت کے تجربے کے خطوط"),
                LocalizedText("Official letters proving 2–5+ years of qualified work experience.", "2 سے 5 سال کے تجربے کے تصدیق شدہ خطوط۔"),
                LocalizedText("Ensure dates, title, and duties are explicitly listed.", "تاریخیں، عہدہ اور ذمہ داریاں واضح درج ہوں۔")),
            VisaChecklistDef("blocked_account_opp", LocalizedText("Blocked Account (€13,092)", "بلاکڈ اکاؤنٹ (13,092 یورو)"),
                LocalizedText("Official PDF confirmation for 12 months.", "12 ماہ کی سرکاری تصدیق۔"),
                LocalizedText("A part-time German job contract can also substitute.", "پارٹ ٹائم جاب معاہدہ بھی قابل قبول ہے۔")),
        ),
        faqs = listOf(
            VisaFaqDef(
                LocalizedText("Do I need 6 points if my degree is fully recognized in Germany?", "اگر ڈگری مکمل تسلیم شدہ ہو تو کیا پھر بھی 6 پوائنٹس چاہئیں؟"),
                LocalizedText(
                    "No! If your degree is fully equivalent to a German qualification (or you hold a German degree), you qualify as a Skilled Worker and skip the points calculation.",
                    "نہیں! مکمل تسلیم شدہ ڈگری رکھنے والے امیدواروں کو 6 پوائنٹس کی شرط سے استثنا حاصل ہے۔"
                )
            )
        )
    )

    fun euBlueCardPathway() = VisaPathway(
        id = "eu_blue_card",
        code = "§ 18g",
        title = LocalizedText("EU Blue Card", "ای یو بلیو کارڈ"),
        subtitle = LocalizedText("Fast-track skilled worker residence", "ہنرمند پیشہ ور افراد کے لیے فاسٹ ٹریک ویزا"),
        overview = LocalizedText(
            "Germany's premier work permit for university graduates and experienced IT specialists with a binding job offer meeting salary thresholds. Offers fast permanent residency (21 months with B1 German, or 27 months with A1) and easy family reunion.",
            "یونیورسٹی گریجویٹس اور تجربہ کار آئی ٹی ماہرین کے لیے بہترین ورک ویزا۔ B1 جرمن کے ساتھ صرف 21 ماہ (یا A1 کے ساتھ 27 ماہ) میں مستقل رہائش (PR) حاصل کی جا سکتی ہے۔"
        ),
        processingTime = LocalizedText("4 – 8 weeks", "4 تا 8 ہفتے"),
        financialRequirement = LocalizedText("Salary €48,300+ (Shortage €43,759+)", "تنخواہ 48,300+ یورو (شارٹیج: 43,759+)"),
        languageRequirement = LocalizedText("None required for visa (A1/B1 for PR)", "ویزا کے لیے لازمی نہیں (PR کے لیے A1/B1)"),
        visaFeeEur = 75,
        blockedAccountRequiredEur = 0,
        eligibilityPoints = listOf(
            LocalizedText("Binding German employment contract for at least 6 months", "کم از کم 6 ماہ کا جرمن ملازمت کا معاہدہ"),
            LocalizedText("Gross annual salary meeting standard or shortage/IT threshold", "مقررہ سالانہ تنخواہ کی حد پر پورا اترنا"),
            LocalizedText("Recognized university degree (or 3 yrs IT experience within last 7 yrs)", "تسلیم شدہ ڈگری یا آئی ٹی میں 3 سالہ تجربہ"),
            LocalizedText("Erklärung zum Beschäftigungsverhältnis signed by employer", "آجر کا پر کردہ ایمپلائمنٹ ڈیکلریشن فارم")
        ),
        stages = listOf(
            VisaStageDef("sign_job_offer", 1, LocalizedText("Secure Job Offer & Employer Form", "جاب آفر اور ایمپلائمنٹ فارم حاصل کریں"),
                LocalizedText("Have your employer complete 'Erklärung zum Beschäftigungsverhältnis' and attach job description.", "آجر سے ملازمت کے معاہدے کے ساتھ سرکاری فارم مکمل کروائیں۔"),
                LocalizedText("1 – 2 weeks", "1 تا 2 ہفتے")),
            VisaStageDef("degree_anabin", 2, LocalizedText("Verify Degree on Anabin / ZAB", "اینابِن یا زیڈ اے بی تصدیق"),
                LocalizedText("Print H+ university and degree match pages, or request expedited ZAB statement for Blue Card.", "اینابِن کا پرنٹ نکالیں یا زیڈ اے بی سے تصدیق کروائیں۔"),
                LocalizedText("1 – 4 weeks", "1 تا 4 ہفتے")),
            VisaStageDef("visa_filing", 3, LocalizedText("Fast-Track or Embassy Visa Filing", "فاسٹ ٹریک یا سفارتخانہ درخواست"),
                LocalizedText("Optionally ask your employer to start the §81a accelerated skilled worker procedure.", "آجر کے ذریعے فاسٹ ٹریک (§81a) طریقہ کار استعمال کریں۔"),
                LocalizedText("4 – 8 weeks", "4 تا 8 ہفتے"))
        ),
        checklist = listOf(
            VisaChecklistDef("job_contract", LocalizedText("Signed Employment Contract", "دستخط شدہ جاب معاہدہ"),
                LocalizedText("States gross annual salary, hours, and start date.", "سالانہ تنخواہ، اوقات کار اور تاریخ آغاز درج ہو۔"),
                LocalizedText("Check that your salary meets the current Blue Card threshold.", "تنخواہ موجودہ بلیو کارڈ حد سے کم نہ ہو۔")),
            VisaChecklistDef("employer_declaration", LocalizedText("Erklärung zum Beschäftigungsverhältnis", "آجر کا ایمپلائمنٹ ڈیکلریشن فارم"),
                LocalizedText("Official Federal Employment Agency form filled by HR.", "ایچ آر سے مکمل اور دستخط شدہ سرکاری فارم۔"),
                LocalizedText("Ensure job title matches your contract exactly.", "عہدہ معاہدے کے عین مطابق ہو۔")),
            VisaChecklistDef("anabin_blue", LocalizedText("University Degree & Anabin Proof", "یونیورسٹی ڈگری اور اینابِن ثبوت"),
                LocalizedText("Degree + H+/entspricht printout (or IT experience letters).", "ڈگری اور اینابِن تصدیق (یا آئی ٹی تجربے کے خطوط)۔"),
                LocalizedText("ZAB applications for Blue Card are prioritized in ~2 weeks.", "بلیو کارڈ کے لیے زیڈ اے بی جلد پراسیس ہوتا ہے۔")),
            VisaChecklistDef("health_insurance_blue", LocalizedText("Incoming & Public Health Insurance", "ہیلتھ اور ٹریول انشورنس"),
                LocalizedText("Travel insurance until employment start date.", "ملازمت شروع ہونے تک کی ٹریول انشورنس۔"),
                LocalizedText("Register with TK, Barmer, or AOK once employed.", "ملازمت شروع ہونے پر پبلک انشورنس منتخب کریں۔")),
        ),
        faqs = listOf(
            VisaFaqDef(
                LocalizedText("Does my spouse need German A1 to join me on a Blue Card?", "کیا بلیو کارڈ ہولڈر کے شریک حیات کے لیے جرمن A1 ضروری ہے؟"),
                LocalizedText(
                    "No! Spouses of EU Blue Card holders are legally exempt from the A1 German language requirement for family reunion.",
                    "نہیں! ای یو بلیو کارڈ ہولڈر کے شریک حیات کو جرمن A1 کی شرط سے قانونی استثنا حاصل ہے۔"
                )
            )
        )
    )

    fun familyReunionPathway() = VisaPathway(
        id = "family_reunion",
        code = "§ 28 / § 30",
        title = LocalizedText("Family Reunion Visa", "فیملی ری یونین ویزا"),
        subtitle = LocalizedText("Join spouse or parent in Germany", "جرمنی میں شریک حیات یا والدین کے ساتھ رہیں"),
        overview = LocalizedText(
            "Bring your legally married spouse or minor children to live with you in Germany. Once granted, spouses receive full, unrestricted work rights immediately upon arrival.",
            "اپنے شریک حیات یا کم عمر بچوں کو جرمنی بلائیں۔ اس ویزا پر پہنچتے ہی شریک حیات کو مکمل اور غیر مشروط کام کرنے کا حق حاصل ہوتا ہے۔"
        ),
        processingTime = LocalizedText("8 – 16 weeks (longer if verification)", "8 تا 16 ہفتے (تصدیق کی صورت میں زیادہ)"),
        financialRequirement = LocalizedText("Adequate income & living space", "مناسب آمدنی اور رہائش کی گنجائش"),
        languageRequirement = LocalizedText("German A1 (Exemptions apply)", "جرمن A1 (چند استثنا موجود)"),
        visaFeeEur = 75,
        blockedAccountRequiredEur = 0,
        eligibilityPoints = listOf(
            LocalizedText("Valid marriage certificate (translated, MOFA-attested; verification may apply)", "مصدقہ نکاح نامہ اور میرج سرٹیفکیٹ"),
            LocalizedText("Sponsor in Germany holds valid residence permit, Blue Card, or citizenship", "جرمنی میں مقیم اسپانسر کے پاس درست ریزیڈنس پرمٹ یا شہریت"),
            LocalizedText("Adequate apartment size (approx. 12 m² per adult) and income proof", "مناسب رہائش اور کفالت کا مالی ثبوت"),
            LocalizedText("German A1 certificate (exempt for Blue Card, German citizen spouse, etc.)", "جرمن A1 سرٹیفکیٹ (بلیو کارڈ وغیرہ کے لیے استثنا)")
        ),
        stages = listOf(
            VisaStageDef("prepare_civil_docs", 1, LocalizedText("Prepare & Attest Marriage / Birth Docs", "نکاح نامہ اور برتھ سرٹیفکیٹ کی تصدیق"),
                LocalizedText("Obtain computerized NADRA MRC, Urdu Nikahnama + English/German translation, and MOFA stamps.", "نادرا ایم آر سی، نکاح نامہ، ترجمہ اور موفا تصدیق مکمل کریں۔"),
                LocalizedText("2 – 4 weeks", "2 تا 4 ہفتے")),
            VisaStageDef("german_a1", 2, LocalizedText("Pass German A1 (If Required)", "جرمن A1 پاس کریں (اگر لازمی ہو)"),
                LocalizedText("Take Goethe Start Deutsch 1, ÖSD A1, or Telc A1. Skip if joining a Blue Card holder.", "اگر استثنا نہ ہو تو گوئتھے، ٹیلک یا او ایس ڈی A1 پاس کریں۔"),
                LocalizedText("6 – 12 weeks", "6 تا 12 ہفتے")),
            VisaStageDef("sponsor_packet", 3, LocalizedText("Collect Sponsor's Packet from Germany", "جرمنی سے اسپانسر کے کاغذات منگوائیں"),
                LocalizedText("Rental contract, 3 latest payslips, passport copy, residence card (eAT), and Meldebescheinigung.", "کرایہ نامہ، 3 ماہ کی تنخواہ کی پرچیاں، پاسپورٹ اور ایڈریس رجسٹریشن۔"),
                LocalizedText("1 – 2 weeks", "1 تا 2 ہفتے")),
            VisaStageDef("embassy_verification", 4, LocalizedText("Embassy Submission & Document Verification", "سفارتخانہ درخواست اور دستاویزات کی تصدیق"),
                LocalizedText("Attend interview; allow extra time if local embassy document verification is triggered.", "انٹرویو میں شرکت کریں اور دستاویزی تصدیق کا وقت مدنظر رکھیں۔"),
                LocalizedText("8 – 16+ weeks", "8 تا 16+ ہفتے"))
        ),
        checklist = listOf(
            VisaChecklistDef("marriage_certificate", LocalizedText("Marriage Certificate & Nikahnama", "نکاح نامہ اور میرج رجسٹریشن سرٹیفکیٹ"),
                LocalizedText("NADRA MRC + original Nikahnama with German translation and MOFA attestation.", "نادرا ایم آر سی، اصل نکاح نامہ، جرمن ترجمہ اور موفا تصدیق۔"),
                LocalizedText("Check spelling of all names matches passports identically.", "ناموں کے ہجے پاسپورٹ کے عین مطابق ہوں۔")),
            VisaChecklistDef("sponsor_docs", LocalizedText("Sponsor Passport, eAT & Meldebescheinigung", "اسپانسر کا پاسپورٹ اور ریزیڈنس پرمٹ"),
                LocalizedText("Color copies of both sides of residence card and address registration.", "رہائشی کارڈ کے دونوں اطراف کی رنگین کاپیاں۔"),
                LocalizedText("Include a short signed invitation letter from your spouse.", "شریک حیات کا دستخط شدہ دعوت نامہ شامل کریں۔")),
            VisaChecklistDef("sponsor_income", LocalizedText("Rental Contract & 3 Months Payslips", "کرایہ نامہ اور 3 ماہ کی سیلری سلپس"),
                LocalizedText("Proof of living space and financial ability to support family.", "رہائشی رقبہ اور مالی کفالت کا ثبوت۔"),
                LocalizedText("Keep apartment square meters clearly visible on the lease.", "کرایہ نامے میں فلیٹ کا رقبہ واضح ہونا چاہیے۔")),
            VisaChecklistDef("a1_certificate", LocalizedText("German A1 Certificate (or Exemption)", "جرمن A1 سرٹیفکیٹ (یا استثنا)"),
                LocalizedText("Goethe / ÖSD / Telc A1 not older than 1 year (typically).", "عموماً 1 سال سے کم پرانا سرٹیفکیٹ۔"),
                LocalizedText("Exempt if spouse holds Blue Card, §18d researcher, or certain skilled visas.", "بلیو کارڈ ہولڈر کے شریک حیات کو استثنا ہے۔")),
        ),
        faqs = listOf(
            VisaFaqDef(
                LocalizedText("Can my spouse work immediately after arriving?", "کیا میرا شریک حیات آمد کے فوراً بعد کام کر سکتا ہے؟"),
                LocalizedText(
                    "Yes! Family reunion residence permits for spouses automatically include unrestricted employment authorization in Germany.",
                    "جی ہاں! فیملی ری یونین پر آنے والے شریک حیات کو بغیر کسی پابندی کے کام کرنے کی اجازت ہوتی ہے۔"
                )
            )
        )
    )
}
