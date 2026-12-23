package com.example.data

import com.example.model.ContractStepDef
import com.example.model.EmployerContractGuide
import com.example.model.EmployerPortalDef
import com.example.model.LocalizedText
import com.example.model.VisaChecklistDef
import com.example.model.VisaFaqDef
import com.example.model.VisaPathway
import com.example.model.VisaStageDef

object VisaGuideCatalog {

    val allPathways: List<VisaPathway> = listOf(
        studentPathway(),
        dualesStudiumPathway(),
        ausbildungPathway(),
        languageCoursePathway(),
        VisaGuideCatalogPart2.opportunityCardPathway(),
        VisaGuideCatalogPart2.euBlueCardPathway(),
        VisaGuideCatalogPart2.familyReunionPathway(),
    )

    fun findById(id: String): VisaPathway =
        allPathways.firstOrNull { it.id == id } ?: allPathways.first()

    private fun studentPathway() = VisaPathway(
        id = "student",
        code = "§ 16b",
        title = LocalizedText("Student Visa (Bachelor & Master)", "اسٹوڈنٹ ویزا (بیچلر اور ماسٹرز)"),
        subtitle = LocalizedText("Public & private German universities", "جرمن سرکاری اور نجی یونیورسٹیاں"),
        overview = LocalizedText(
            "Study a tuition-free public Bachelor's or Master's degree in Germany with up to 140 full days (or 280 half days) of part-time student work rights per year, plus an 18-month job-seeker visa after graduation.",
            "جرمنی کی سرکاری یونیورسٹیوں میں کم یا بغیر ٹیوشن فیس کے بیچلر یا ماسٹرز کی تعلیم حاصل کریں۔ پڑھائی کے دوران سال میں 140 مکمل دن (یا 280 نصف دن) پارٹ ٹائم کام کی اجازت اور ڈگری کے بعد 18 ماہ کا جاب سیکر ویزا ملتا ہے۔"
        ),
        processingTime = LocalizedText("6 – 12 weeks", "6 تا 12 ہفتے"),
        financialRequirement = LocalizedText("€11,904 / year (€992/mo)", "11,904 یورو سالانہ (992 ماہانہ)"),
        languageRequirement = LocalizedText("IELTS 6.0–6.5 or German B2/C1", "آئی ای ایل ٹی ایس 6.0–6.5 یا جرمن B2/C1"),
        visaFeeEur = 75,
        blockedAccountRequiredEur = 11904,
        eligibilityPoints = listOf(
            LocalizedText("Recognized university admission (Zulassungsbescheid) or Studienkolleg invite", "تسلیم شدہ یونیورسٹی کا ایڈمیشن لیٹر یا اسٹوڈین کولیگ دعوت نامہ"),
            LocalizedText("Academic records meeting Anabin / H+ status (12 years + 1yr univ or Studienkolleg for Bachelor)", "اینابِن کے مطابق تعلیمی اہلیت (بیچلر کے لیے 13 سالہ تعلیم یا اسٹوڈین کولیگ)"),
            LocalizedText("Proof of sufficient funds via Blocked Account (Sperrkonto) or scholarship", "بلاکڈ اکاؤنٹ یا اسکالرشپ کے ذریعے مالی ثبوت"),
            LocalizedText("Valid statutory or incoming travel health insurance", "منظور شدہ ہیلتھ انشورنس اور ٹریول انشورنس"),
        ),
        stages = listOf(
            VisaStageDef(
                key = "research_programs",
                stepNumber = 1,
                title = LocalizedText("Shortlist Universities & Check Anabin", "یونیورسٹیاں منتخب کریں اور اینابِن چیک کریں"),
                summary = LocalizedText(
                    "Search DAAD database for English or German-taught programs matching your GPA, credits, and deadlines.",
                    "ڈی اے اے ڈی پورٹل پر اپنے گریڈز اور ڈیڈ لائن کے مطابق انگریزی یا جرمن پروگرامز تلاش کریں۔"
                ),
                durationEstimate = LocalizedText("2 – 4 weeks", "2 تا 4 ہفتے")
            ),
            VisaStageDef(
                key = "language_tests",
                stepNumber = 2,
                title = LocalizedText("Complete IELTS / TestDaF / Goethe", "آئی ای ایل ٹی ایس یا جرمن زبان کا امتحان مکمل کریں"),
                summary = LocalizedText(
                    "Most English Master's programs ask for IELTS 6.5 (no band < 6.0). German-taught degrees require B2–C1.",
                    "انگریزی ماسٹرز کے لیے عموماً آئی ای ایل ٹی ایس 6.5 درکار ہے، جبکہ جرمن پروگرامز کے لیے B2 تا C1۔"
                ),
                durationEstimate = LocalizedText("4 – 8 weeks", "4 تا 8 ہفتے")
            ),
            VisaStageDef(
                key = "attestation_admission",
                stepNumber = 3,
                title = LocalizedText("Attest Degrees & Submit Applications", "اسناد کی تصدیق اور داخلہ درخواستیں جمع کروائیں"),
                summary = LocalizedText(
                    "Prepare HEC/IBCC/MOFA attestations as applicable and apply via uni-assist or directly on university portals.",
                    "ایچ ای سی/آئی بی سی سی/موفا کی تصدیق کروائیں اور یونی اسسٹ یا یونیورسٹی پورٹل پر اپلائی کریں۔"
                ),
                durationEstimate = LocalizedText("4 – 10 weeks", "4 تا 10 ہفتے")
            ),
            VisaStageDef(
                key = "blocked_account_insurance",
                stepNumber = 4,
                title = LocalizedText("Open Blocked Account & Health Insurance", "بلاکڈ اکاؤنٹ اور ہیلتھ انشورنس کھلوائیں"),
                summary = LocalizedText(
                    "Transfer €11,904 into Expatrio, Fintiba, or Coracle and secure TK/Barmer/AOK incoming insurance bundle.",
                    "ایکسپیٹریو، فنٹیبا یا کوریکل میں 11,904 یورو جمع کروائیں اور ہیلتھ انشورنس حاصل کریں۔"
                ),
                durationEstimate = LocalizedText("1 – 2 weeks", "1 تا 2 ہفتے")
            ),
            VisaStageDef(
                key = "embassy_appointment",
                stepNumber = 5,
                title = LocalizedText("Embassy / Consular Portal & Interview", "سفارتخانہ اپوائنٹمنٹ اور انٹرویو"),
                summary = LocalizedText(
                    "Register on the German Embassy / Consular Services Portal, pay €75 visa fee, submit biometrics, and attend your interview.",
                    "جرمن سفارتخانے کے پورٹل پر رجسٹریشن کروائیں، 75 یورو فیس ادا کریں اور انٹرویو دیں۔"
                ),
                durationEstimate = LocalizedText("6 – 12 weeks", "6 تا 12 ہفتے")
            ),
            VisaStageDef(
                key = "arrival_anmeldung",
                stepNumber = 6,
                title = LocalizedText("Arrival, Anmeldung & Residence Permit", "آمد، ایڈریس رجسٹریشن (Anmeldung) اور ریزیڈنس پرمٹ"),
                summary = LocalizedText(
                    "Register your address within 14 days, activate your blocked account payout, and enroll at the university.",
                    "14 دن کے اندر پتہ رجسٹر کروائیں، بلاکڈ اکاؤنٹ کی ماہانہ ادائیگی فعال کریں اور یونیورسٹی میں اندراج مکمل کریں۔"
                ),
                durationEstimate = LocalizedText("2 – 6 weeks", "2 تا 6 ہفتے")
            )
        ),
        checklist = listOf(
            VisaChecklistDef(
                key = "passport",
                title = LocalizedText("Valid Passport (2 Copies)", "درست پاسپورٹ (2 کاپیاں)"),
                description = LocalizedText("At least 12 months validity with 2 blank visa pages.", "کم از کم 12 ماہ کی میعاد اور 2 خالی صفحات۔"),
                tip = LocalizedText("Keep old passports handy if they show prior travel history.", "پرانے پاسپورٹ بھی ساتھ رکھیں۔")
            ),
            VisaChecklistDef(
                key = "admission_letter",
                title = LocalizedText("University Admission Letter", "یونیورسٹی کا داخلہ لیٹر"),
                description = LocalizedText("Official unconditional or conditional Zulassungsbescheid.", "یونیورسٹی کا باضابطہ ایڈمیشن لیٹر۔"),
                tip = LocalizedText("Verify the language of instruction is clearly stated.", "پروگرام کی زبان کا ذکر یقینی بنائیں۔")
            ),
            VisaChecklistDef(
                key = "blocked_account_proof",
                title = LocalizedText("Blocked Account Confirmation (Sperrkonto)", "بلاکڈ اکاؤنٹ کی تصدیق"),
                description = LocalizedText("Proof showing €11,904 deposited (€992/month payout).", "11,904 یورو جمع ہونے کی سرکاری رسید۔"),
                tip = LocalizedText("Use the official PDF showing your name, passport number, and IBAN.", "نام اور پاسپورٹ نمبر کی درستی چیک کریں۔")
            ),
            VisaChecklistDef(
                key = "academic_transcripts",
                title = LocalizedText("Attested Degrees & Transcripts", "تصدیق شدہ ڈگریاں اور ٹرانسکرپٹس"),
                description = LocalizedText("Matric/O-Level, Inter/A-Level, Bachelor's degrees and marksheets.", "میٹرک، انٹر اور بیچلر کی تمام اسناد اور رزلٹ کارڈز۔"),
                tip = LocalizedText("Bring originals plus two sets of A4 single-sided photocopies.", "اصل اسناد اور دو سیٹ فوٹو کاپیاں لے جائیں۔")
            ),
            VisaChecklistDef(
                key = "language_certificate",
                title = LocalizedText("Language Proof (IELTS / German)", "زبان کا سرٹیفکیٹ (IELTS / جرمن)"),
                description = LocalizedText("Official certificate not older than 2 years (or per embassy rule).", "2 سال سے کم پرانا سرٹیفکیٹ۔"),
                tip = LocalizedText("MOI letters alone are often not accepted by embassies.", "صرف ایم او آئی خط اکثر کافی نہیں ہوتا۔")
            ),
            VisaChecklistDef(
                key = "motivation_letter",
                title = LocalizedText("Motivation Letter (SOP) & Tabular CV", "موٹیویشن لیٹر اور سی وی"),
                description = LocalizedText("Clear 1–2 page study plan explaining why Germany and this course.", "1 سے 2 صفحات کا واضح اسٹڈی پلان اور تاریخ وار سی وی۔"),
                tip = LocalizedText("Mention exact modules and career plans in your own words.", "پروگرام کے مضامین اور مستقبل کے منصوبے واضح لکھیں۔")
            ),
            VisaChecklistDef(
                key = "health_insurance",
                title = LocalizedText("Travel & Health Insurance", "ٹریول اور ہیلتھ انشورنس"),
                description = LocalizedText("Coverage for at least 90 days from planned arrival date.", "آمد کی تاریخ سے کم از کم 90 دن کی کوریج۔"),
                tip = LocalizedText("Ensure incoming insurance matches statutory student insurance.", "پبلک اسٹوڈنٹ انشورنس کا پری-سرٹیفکیٹ ساتھ رکھیں۔")
            ),
            VisaChecklistDef(
                key = "biometric_photos",
                title = LocalizedText("Biometric Passport Photos (3)", "بائیومیٹرک تصاویر (3 عدد)"),
                description = LocalizedText("35×45 mm, light grey/white background, taken within 6 months.", "35×45 ملی میٹر، ہلکا پس منظر، گزشتہ 6 ماہ میں لی گئی۔"),
                tip = LocalizedText("Do not smile or wear glasses; keep ears visible where possible.", "چشمہ اتار کر اور سنجیدہ چہرے کے ساتھ تصویر بنوائیں۔")
            ),
        ),
        faqs = listOf(
            VisaFaqDef(
                LocalizedText("Can I work part-time on a Student Visa?", "کیا اسٹوڈنٹ ویزا پر پارٹ ٹائم کام کیا جا سکتا ہے؟"),
                LocalizedText(
                    "Yes. Students may work up to 140 full days or 280 half days per calendar year (roughly 20 hours/week during semester).",
                    "جی ہاں، طلبہ سال میں 140 مکمل دن یا 280 نصف دن (سمسٹر میں تقریباً 20 گھنٹے فی ہفتہ) کام کر سکتے ہیں۔"
                )
            ),
            VisaFaqDef(
                LocalizedText("Do public German universities charge tuition?", "کیا جرمن سرکاری یونیورسٹیوں کی ٹیوشن فیس ہوتی ہے؟"),
                LocalizedText(
                    "Most public universities are tuition-free even for international students, except small semester contributions (€150–€400) and non-EU fees in Baden-Württemberg / select TUM programs.",
                    "زیادہ تر سرکاری یونیورسٹیاں مفت ہیں؛ صرف سمسٹر کنٹری بیوشن (150 تا 400 یورو) ہوتا ہے۔ تاہم باڈن ورٹمبرگ اور چند خاص پروگرامز میں فیس لاگو ہو سکتی ہے۔"
                )
            ),
        )
    )

    private fun dualesStudiumPathway() = VisaPathway(
        id = "duales_studium",
        code = "§ 16b Dual",
        title = LocalizedText("Duales Studium (Dual Study Program)", "ڈول اسٹوڈیم (تعلیم اور ملازمت)"),
        subtitle = LocalizedText("Paid Bachelor degree + company training", "تنخواہ دار بیچلر ڈگری + عملی ملازمت"),
        overview = LocalizedText(
            "Combine an accredited German Bachelor's degree (e.g., at DHBW, Hochschulen, or Universities of Applied Sciences) with hands-on paid work at a partner company. You alternate between theory semesters and practical company phases while earning roughly €1,000–€1,500 gross/month — with high job security after graduation.",
            "جرمنی میں منظور شدہ یونیورسٹی (جیسے DHBW یا اپلائیڈ سائنسز یونیورسٹی) کی بیچلر ڈگری اور ایک پارٹنر کمپنی میں باقاعدہ ملازمت ساتھ ساتھ مکمل کریں۔ ہر 3 ماہ بعد تھیوری اور پریکٹیکل سمسٹر بدلتا ہے، ماہانہ تقریباً 1,000 تا 1,500 یورو تنخواہ ملتی ہے، اور ڈگری کے بعد مستقل ملازمت کے امکانات بہت زیادہ ہوتے ہیں۔"
        ),
        processingTime = LocalizedText("6 – 12 weeks", "6 تا 12 ہفتے"),
        financialRequirement = LocalizedText("Contract €992+/mo (or Blocked diff.)", "معاہدہ 992+ یورو ماہانہ یا فرق کی بلاکنگ"),
        languageRequirement = LocalizedText("German B2/C1 (some English IT/Bus.)", "جرمن B2/C1 (کچھ انگریزی آئی ٹی/بزنس پروگرامز)"),
        visaFeeEur = 75,
        blockedAccountRequiredEur = 0,
        eligibilityPoints = listOf(
            LocalizedText("Direct or indirect German university entrance qualification (HZB / 13 yrs education or Studienkolleg)", "جرمن یونیورسٹی داخلے کی اہلیت (HZB / 13 سالہ تعلیم یا اسٹوڈین کولیگ)"),
            LocalizedText("Signed Study & Training Contract (Studien- und Ausbildungsvertrag) with a partner German company", "جرمن پارٹنر کمپنی کے ساتھ دستخط شدہ ڈول اسٹوڈیم معاہدہ"),
            LocalizedText("Enrollment or confirmation from the partnered university / Duale Hochschule (e.g., DHBW)", "متعلقہ یونیورسٹی یا DHBW کی جانب سے داخلے کی تصدیق"),
            LocalizedText("German B2/C1 certificate (TestDaF, Goethe, DSH, Telc) or IELTS for English-taught dual tracks", "جرمن B2/C1 سرٹیفکیٹ یا انگریزی پروگرامز کے لیے IELTS"),
            LocalizedText("Sufficient monthly stipend (€992+/mo) or blocked account covering any shortfall", "992+ یورو ماہانہ تنخواہ یا کمی کی صورت میں بلاکڈ اکاؤنٹ")
        ),
        stages = listOf(
            VisaStageDef(
                "check_hzb_anabin",
                1,
                LocalizedText("Check University Eligibility (Anabin / HZB)", "تعلیمی اہلیت اور اینابِن چیک کریں"),
                LocalizedText(
                    "Confirm if your school diploma gives direct access to German Bachelor's programs or if 1 year of university / Studienkolleg is needed.",
                    "تصدیق کریں کہ آیا آپ کی سند سے براہِ راست داخلہ مل سکتا ہے یا 1 سالہ یونیورسٹی/اسٹوڈین کولیگ درکار ہے۔"
                ),
                LocalizedText("1 – 2 weeks", "1 تا 2 ہفتے")
            ),
            VisaStageDef(
                "language_prep",
                2,
                LocalizedText("Complete German B2 / C1 (or IELTS)", "جرمن B2/C1 (یا IELTS) مکمل کریں"),
                LocalizedText(
                    "Most Duales Studium programs are taught in German and require B2–C1. Only a few private/IT tracks run in English.",
                    "زیادہ تر ڈول اسٹوڈیم پروگرام جرمن زبان میں ہوتے ہیں اور B2 تا C1 مانگتے ہیں۔ کچھ خاص آئی ٹی/بزنس پروگرام انگریزی میں ہیں۔"
                ),
                LocalizedText("6 – 12 months", "6 تا 12 ماہ")
            ),
            VisaStageDef(
                "apply_partner_company",
                3,
                LocalizedText("Apply to Partner Companies (12 Mo Ahead)", "پارٹنر کمپنیوں میں 12 ماہ پہلے اپلائی کریں"),
                LocalizedText(
                    "Unlike normal degrees, you apply directly to the employer FIRST (often 9–15 months before the October intake) using a German CV and Anschreiben.",
                    "عام ڈگری کے برعکس پہلے پارٹنر کمپنی میں براہِ راست اپلائی کریں (عموماً اکتوبر انٹیک سے 9 تا 15 ماہ پہلے)۔"
                ),
                LocalizedText("2 – 6 months", "2 تا 6 ماہ")
            ),
            VisaStageDef(
                "contract_and_uni",
                4,
                LocalizedText("Sign Contract & Register at University", "معاہدے پر دستخط اور یونیورسٹی میں اندراج"),
                LocalizedText(
                    "Once hired, the company gives you a dual study contract and reserves your seat at its partnered university (e.g., DHBW, IU, HTW).",
                    "انتخاب کے بعد کمپنی آپ کو معاہدہ دیتی ہے اور اپنی پارٹنر یونیورسٹی میں آپ کی سیٹ کنفرم کروا دیتی ہے۔"
                ),
                LocalizedText("3 – 6 weeks", "3 تا 6 ہفتے")
            ),
            VisaStageDef(
                "visa_application",
                5,
                LocalizedText("Health Insurance & Embassy Visa Filing", "ہیلتھ انشورنس اور سفارتخانہ ویزا درخواست"),
                LocalizedText(
                    "Submit your contract, university confirmation, HZB/attested degrees, and language proof on the Consular Services Portal.",
                    "معاہدہ، یونیورسٹی تصدیق، تصدیق شدہ اسناد اور زبان کا سرٹیفکیٹ سفارتخانے کے پورٹل پر جمع کروائیں۔"
                ),
                LocalizedText("6 – 12 weeks", "6 تا 12 ہفتے")
            )
        ),
        checklist = listOf(
            VisaChecklistDef(
                "passport",
                LocalizedText("Valid Passport (2 Copies)", "درست پاسپورٹ (2 کاپیاں)"),
                LocalizedText("At least 12 months validity with 2 blank visa pages.", "کم از کم 12 ماہ کی میعاد اور 2 خالی صفحات۔"),
                LocalizedText("Keep old passports handy if they show prior travel history.", "پرانے پاسپورٹ بھی ساتھ رکھیں۔")
            ),
            VisaChecklistDef(
                "dual_contract",
                LocalizedText("Signed Dual Study Contract", "دستخط شدہ ڈول اسٹوڈیم معاہدہ"),
                LocalizedText("Official Studien-/Ausbildungsvertrag showing company, degree, dates, and monthly salary.", "کمپنی، ڈگری، تاریخوں اور ماہانہ تنخواہ والا سرکاری معاہدہ۔"),
                LocalizedText("Check whether tuition/semester fees are paid by the employer.", "چیک کریں کہ سمسٹر/ٹیوشن فیس کمپنی ادا کرے گی یا نہیں۔")
            ),
            VisaChecklistDef(
                "uni_confirmation",
                LocalizedText("Partner University Confirmation", "پارٹنر یونیورسٹی کی داخلہ تصدیق"),
                LocalizedText("Official admission or reservation letter from DHBW / Hochschule.", "DHBW یا متعلقہ یونیورسٹی کا داخلہ یا ریزرویشن لیٹر۔"),
                LocalizedText("Often issued directly after signing the company contract.", "یہ عموماً معاہدے کے فوراً بعد ملتا ہے۔")
            ),
            VisaChecklistDef(
                "hzb_transcripts",
                LocalizedText("HZB / Attested Academic Degrees", "تعلیمی اسناد اور مساوات (Anabin/HZB)"),
                LocalizedText("Matric, Inter (plus 1st yr university or Studienkolleg if required) attested & translated.", "میٹرک، انٹر اور ضروری اضافی تعلیم کی تصدیق شدہ کاپیاں اور ترجمہ۔"),
                LocalizedText("Include an Anabin printout or uni-assist VPD if applicable.", "اینابِن پرنٹ آؤٹ یا VPD ساتھ لگائیں۔")
            ),
            VisaChecklistDef(
                "language_proof",
                LocalizedText("German B2/C1 or IELTS Certificate", "زبان کا سرٹیفکیٹ (جرمن B2/C1 یا IELTS)"),
                LocalizedText("Goethe, Telc, TestDaF, DSH, or IELTS matching the program language.", "پروگرام کی زبان کے مطابق مصدقہ سرٹیفکیٹ۔"),
                LocalizedText("Confirm all required sub-scores are passed.", "تمام ماڈیولز پاس ہونا چیک کریں۔")
            ),
            VisaChecklistDef(
                "financial_insurance",
                LocalizedText("Salary Proof / Blocked Diff. + Insurance", "تنخواہ ثبوت / بلاکنگ اور ہیلتھ انشورنس"),
                LocalizedText("Show €992+/month stipend (or blocked shortfall) plus statutory/travel health insurance.", "992+ یورو ماہانہ تنخواہ یا کمی کی بلاکنگ اور ہیلتھ انشورنس۔"),
                LocalizedText("Dual students normally qualify for statutory German health insurance.", "ڈول اسٹوڈنٹس کو عموماً جرمن پبلک ہیلتھ انشورنس ملتی ہے۔")
            )
        ),
        faqs = listOf(
            VisaFaqDef(
                LocalizedText("What is the difference between Duales Studium and Ausbildung?", "ڈول اسٹوڈیم اور آؤسبلڈنگ میں کیا فرق ہے؟"),
                LocalizedText(
                    "Ausbildung is a practical vocational qualification (requires Matric/Inter & B1 German). Duales Studium awards a full university Bachelor's degree (B.Sc./B.A./B.Eng.) alongside paid company training — so it requires higher school eligibility (HZB) and usually B2/C1 German.",
                    "آؤسبلڈنگ پیشہ ورانہ تربیت (میٹرک/انٹر اور B1 جرمن) ہے، جبکہ ڈول اسٹوڈیم میں باقاعدہ یونیورسٹی کی بیچلر ڈگری (B.Sc./B.A./B.Eng.) اور کمپنی ملازمت دونوں ملتی ہیں — اس کے لیے HZB اہلیت اور عموماً B2/C1 جرمن درکار ہوتی ہے۔"
                )
            ),
            VisaFaqDef(
                LocalizedText("Do I need a Blocked Account for Duales Studium?", "کیا ڈول اسٹوڈیم کے لیے بلاکڈ اکاؤنٹ ضروری ہے؟"),
                LocalizedText(
                    "If your contract pays at least €992/month (net/gross per embassy guidance), most embassies waive the full blocked account. If it pays less, you only block the yearly difference.",
                    "اگر آپ کے معاہدے میں ماہانہ 992+ یورو تنخواہ درج ہے تو عام طور پر مکمل بلاکڈ اکاؤنٹ کی ضرورت نہیں ہوتی۔ اگر کم ہو تو صرف فرق کی رقم بلاک کرنی پڑتی ہے۔"
                )
            ),
            VisaFaqDef(
                LocalizedText("Are there English-taught Duales Studium programs?", "کیا انگریزی میں بھی ڈول اسٹوڈیم پروگرام ملتے ہیں؟"),
                LocalizedText(
                    "Yes, a limited number exist (mostly in Computer Science, Data, and International Business at universities like IU, EU|FH, or select DHBW tracks), though German B2+ unlocks far more paid employer slots.",
                    "جی ہاں، چند محدود پروگرام انگریزی میں بھی موجود ہیں (خاص کر آئی ٹی اور انٹرنیشنل بزنس میں)، تاہم جرمن B2/C1 سے مواقع کئی گنا بڑھ جاتے ہیں۔"
                )
            )
        ),
        contractGuide = EmployerContractGuide(
            headline = LocalizedText(
                "How to Get a Duales Studium Partner Company Contract",
                "ڈول اسٹوڈیم کے لیے جرمن پارٹنر کمپنی سے معاہدہ کیسے حاصل کریں"
            ),
            intro = LocalizedText(
                "For Duales Studium, the partner company IS your gateway — apply directly to employers 9–15 months before the October intake and secure your university seat through them.",
                "ڈول اسٹوڈیم میں پہلے پارٹنر کمپنی میں انتخاب ضروری ہے۔ اکتوبر انٹیک سے 9 تا 15 ماہ پہلے کمپنیوں میں براہِ راست اپلائی کریں اور انہی کے ذریعے یونیورسٹی میں داخلہ پائیں۔"
            ),
            steps = listOf(
                ContractStepDef(
                    1,
                    LocalizedText("Pick Study Model (Ausbildungs- vs. Praxisintegriert)", "پروگرام کی قسم منتخب کریں"),
                    LocalizedText(
                        "Praxisintegriert awards a Bachelor's degree + practical company blocks (most popular). Ausbildungsintegriert awards BOTH a Bachelor's degree and a vocational certificate.",
                        "Praxisintegriert میں ڈگری + عملی تجربہ ملتا ہے (سب سے مقبول)۔ Ausbildungsintegriert میں ڈگری اور ووکیشنل سرٹیفکیٹ دونوں ملتے ہیں۔"
                    )
                ),
                ContractStepDef(
                    2,
                    LocalizedText("Verify HZB & Language Level Early", "تعلیمی اہلیت (HZB) اور زبان کی تصدیق کریں"),
                    LocalizedText(
                        "Employers want proof you can legally enroll at the partnered university. Check Anabin and aim for German B2/C1 (or strong IELTS for English tracks).",
                        "اینابِن پر چیک کریں کہ آپ یونیورسٹی داخلے کے اہل ہیں، اور جرمن B2/C1 (یا انگریزی پروگرام کے لیے IELTS) کا سرٹیفکیٹ تیار رکھیں۔"
                    )
                ),
                ContractStepDef(
                    3,
                    LocalizedText("Shortlist Partner Companies via Official Portals", "سرکاری پورٹلز پر پارٹنر کمپنیاں تلاش کریں"),
                    LocalizedText(
                        "Browse DHBW, Wegweiser Duales Studium, and Hochschule partner lists in IT, Engineering, Finance, Supply Chain, and Business — big firms (Siemens, Bosch, SAP, BMW, DHL) open slots over a year early.",
                        "DHBW اور دیگر سرکاری پورٹلز پر آئی ٹی، انجینئرنگ، فنانس اور بزنس کی پارٹنر کمپنیاں تلاش کریں۔ بڑی کمپنیاں ایک سال سے پہلے بھرتی کھول دیتی ہیں۔"
                    )
                ),
                ContractStepDef(
                    4,
                    LocalizedText("Send a Tailored German Application Pack", "مکمل اور معیاری درخواست بھیجیں"),
                    LocalizedText(
                        "Include: German CV (Lebenslauf), 1-page Anschreiben mentioning both the degree & company, attested school transcripts + grades, language certificate, and HZB/VPD proof.",
                        "درخواست میں جرمن سی وی، کمپنی و ڈگری کے مطابق کور لیٹر (Anschreiben)، تصدیق شدہ مارک شیٹس، زبان سرٹیفکیٹ اور HZB/VPD شامل کریں۔"
                    )
                ),
                ContractStepDef(
                    5,
                    LocalizedText("Prepare for Online Tests & Interviews", "آن لائن ٹیسٹ اور انٹرویو کی تیاری کریں"),
                    LocalizedText(
                        "German employers often include short logic/math/language online assessments followed by a video interview (Vorstellungsgespräch) asking why you want both theory and practice.",
                        "اکثر کمپنیاں مختصر آن لائن ٹیسٹ کے بعد ویڈیو انٹرویو لیتی ہیں جس میں آپ کی پڑھائی، عملی دلچسپی اور جرمنی میں قیام کے منصوبے پوچھے جاتے ہیں۔"
                    )
                ),
                ContractStepDef(
                    6,
                    LocalizedText("Sign the Dual Study Contract & Confirm Uni Seat", "معاہدہ سائن کریں اور یونیورسٹی سیٹ کنفرم کریں"),
                    LocalizedText(
                        "Verify monthly salary, tuition coverage (many companies cover semester/private fees!), start date, and working hours — then obtain the official university enrollment letter.",
                        "ماہانہ تنخواہ، یونیورسٹی فیس کی کوریج (کئی کمپنیاں خود فیس ادا کرتی ہیں!)، شروع ہونے کی تاریخ اور اوقاتِ کار چیک کر کے معاہدہ اور یونیورسٹی کنفرمیشن لیں۔"
                    )
                )
            ),
            portals = listOf(
                EmployerPortalDef(
                    "Wegweiser Duales Studium",
                    "https://www.wegweiser-duales-studium.de",
                    LocalizedText("Germany's top directory for dual study programs & companies", "ڈول اسٹوڈیم پروگرامز اور کمپنیوں کی سب سے بڑی ڈائریکٹری")
                ),
                EmployerPortalDef(
                    "DHBW (Baden-Württemberg)",
                    "https://www.dhbw.de/english",
                    LocalizedText("Germany's largest dual university with 9,000+ partner companies", "9,000+ پارٹنر کمپنیوں کے ساتھ جرمنی کی سب سے بڑی ڈول یونیورسٹی")
                ),
                EmployerPortalDef(
                    "Hochschulkompass",
                    "https://www.hochschulkompass.de/en/study-in-germany.html",
                    LocalizedText("Official HRK database — filter by 'Dual study program'", "سرکاری یونیورسٹی پورٹل — Dual study فلٹر استعمال کریں")
                ),
                EmployerPortalDef(
                    "Ausbildung.de (Dual Study)",
                    "https://www.ausbildung.de/duales-studium/",
                    LocalizedText("Search open paid Duales Studium vacancies across Germany", "جرمنی بھر میں ڈول اسٹوڈیم کی خالی نشستیں تلاش کریں")
                ),
                EmployerPortalDef(
                    "Make it in Germany",
                    "https://www.make-it-in-germany.com/en/",
                    LocalizedText("Official German government guide for international students", "جرمن حکومت کی سرکاری معلوماتی ویب سائٹ")
                )
            ),
            requiredDocs = listOf(
                LocalizedText("German Tabular CV (Lebenslauf) with clear academic timeline", "جرمن سی وی (Lebenslauf) تعلیمی تاریخوں کے ساتھ"),
                LocalizedText("Tailored Cover Letter (Anschreiben) for the company + degree", "کمپنی اور ڈگری کے مطابق کور لیٹر (Anschreiben)"),
                LocalizedText("Matric, Inter & University Transcripts + German Translations", "میٹرک، انٹر اور یونیورسٹی اسناد مع جرمن ترجمہ"),
                LocalizedText("HZB Eligibility Proof (Anabin printout or uni-assist VPD)", "یونیورسٹی اہلیت کا ثبوت (Anabin یا uni-assist VPD)"),
                LocalizedText("German B2/C1 Certificate (or IELTS for English tracks)", "جرمن B2/C1 یا انگریزی پروگرام کے لیے IELTS سرٹیفکیٹ")
            ),
            warning = LocalizedText(
                "Safety Tip: Genuine Duales Studium employers never charge placement fees to issue a contract. Note that private dual universities may have monthly tuition (often paid by your employer — always confirm in writing before signing).",
                "اہم احتیاط: اصلی کمپنیاں کبھی معاہدہ دینے کی فیس نہیں لیتیں۔ پرائیویٹ ڈول یونیورسٹی کی فیس کے بارے میں دستخط سے پہلے تحریری تصدیق ضرور لیں کہ کمپنی ادا کرے گی۔"
            ),
            sampleOutreachEn = "Betreff: Bewerbung um ein Duales Studium im Bereich [Studiengang] ab [Monat/Jahr]\n\nSehr geehrte Damen und Herren,\n\nmit großem Interesse bewerbe ich mich um einen Studienplatz für das duale Studium [Studiengang] in Ihrem Unternehmen. Ich verfüge über die Hochschulzugangsberechtigung [Abschluss/VPD] sowie Deutschkenntnisse auf dem Niveau [B2/C1]. Die Verbindung von Theorie und Praxis motiviert mich sehr.\n\nMeine vollständigen Unterlagen finden Sie im Anhang. Über ein Online-Gespräch freue ich mich sehr.\n\nMit freundlichen Grüßen\n[Ihr Name]"
        )
    )

    private fun ausbildungPathway() = VisaPathway(
        id = "ausbildung",
        code = "§ 16a",
        title = LocalizedText("Ausbildung (Vocational Training)", "آؤسبلڈنگ (پیشہ ورانہ تربیت)"),
        subtitle = LocalizedText("Paid 2–3 year dual apprenticeship", "2 تا 3 سالہ تنخواہ دار ٹریننگ"),
        overview = LocalizedText(
            "Earn a monthly training stipend (€900–€1,400 gross/month) while combining practical work at a German company with vocational school in fields like Healthcare/Nursing, IT, Mechatronics, Hospitality, or Logistics.",
            "جرمنی میں کام سیکھتے ہوئے ماہانہ 900 تا 1,400 یورو وظیفہ حاصل کریں۔ نرسنگ، آئی ٹی، مکینیکل، ہوٹل مینجمنٹ اور لاجسٹکس کے شعبوں میں بہترین مواقع موجود ہیں۔"
        ),
        processingTime = LocalizedText("6 – 14 weeks", "6 تا 14 ہفتے"),
        financialRequirement = LocalizedText("Contract €903+/mo (or Blocked diff.)", "معاہدہ 903+ یورو ماہانہ یا فرق کی بلاکنگ"),
        languageRequirement = LocalizedText("German B1 (B2 for Nursing/Care)", "جرمن B1 (نرسنگ کے لیے B2)"),
        visaFeeEur = 75,
        blockedAccountRequiredEur = 0,
        eligibilityPoints = listOf(
            LocalizedText("Signed Ausbildungsvertrag (training contract) with a German employer", "جرمن کمپنی کے ساتھ دستخط شدہ آؤسبلڈنگ معاہدہ"),
            LocalizedText("German language certificate at B1 level minimum (B2 strongly advised for Pflege)", "کم از کم جرمن B1 سرٹیفکیٹ (نرسنگ کے لیے B2)"),
            LocalizedText("High school diploma (Matric/Intermediate) equivalent recognized in Germany", "میٹرک یا انٹرمیڈیٹ کے مساوی سند"),
            LocalizedText("Approval from the Federal Employment Agency (ZAV / Bundesagentur für Arbeit)", "فیڈرل ایمپلائمنٹ ایجنسی کی منظوری")
        ),
        stages = listOf(
            VisaStageDef("learn_german", 1, LocalizedText("Learn German to B1 / B2", "جرمن زبان B1 یا B2 تک سیکھیں"),
                LocalizedText("Pass Goethe, ÖSD, or Telc exam — B2 unlocks nursing and top IT apprenticeships.", "گوئتھے، او ایس ڈی یا ٹیلک امتحان پاس کریں۔"),
                LocalizedText("6 – 12 months", "6 تا 12 ماہ")),
            VisaStageDef("apply_employers", 2, LocalizedText("Apply with German CV & Cover Letter", "جرمن سی وی اور کور لیٹر کے ساتھ اپلائی کریں"),
                LocalizedText("Submit applications on Ausbildung.de, Azubiyo, and Bundesagentur portals 6–9 months before intake.", "آؤسبلڈنگ پورٹلز پر 6 سے 9 ماہ پہلے درخواستیں جمع کروائیں۔"),
                LocalizedText("2 – 4 months", "2 تا 4 ماہ")),
            VisaStageDef("contract_approval", 3, LocalizedText("Receive Signed Contract & Training Plan", "دستخط شدہ معاہدہ اور ٹریننگ پلان حاصل کریں"),
                LocalizedText("Employer registers the contract with IHK/HWK and sends you the official Ausbildungsvertrag.", "آجر آئی ایچ کے/ایچ ڈبلیو کے سے معاہدہ رجسٹر کروا کر بھیجے گا۔"),
                LocalizedText("3 – 6 weeks", "3 تا 6 ہفتے")),
            VisaStageDef("embassy_interview", 4, LocalizedText("Submit Visa File & Biometrics", "ویزا فائل اور بائیومیٹرکس جمع کروائیں"),
                LocalizedText("Ensure your stipend covers €903+/month (gross/net per embassy guide); otherwise block the shortfall.", "تصدیق کریں کہ تنخواہ کم از کم معیار پر پوری اترتی ہے۔"),
                LocalizedText("6 – 14 weeks", "6 تا 14 ہفتے"))
        ),
        checklist = listOf(
            VisaChecklistDef("passport", LocalizedText("Valid Passport", "درست پاسپورٹ"),
                LocalizedText("Minimum 12 months validity remaining.", "کم از کم 12 ماہ کی میعاد۔"),
                LocalizedText("Check all blank pages before appointment.", "خالی صفحات چیک کریں۔")),
            VisaChecklistDef("ausbildung_contract", LocalizedText("Signed Training Contract", "دستخط شدہ تربیتی معاہدہ"),
                LocalizedText("Original or digitally signed Ausbildungsvertrag with Ausbildung plan.", "اصل معاہدہ اور تربیتی شیڈول۔"),
                LocalizedText("Verify start date and monthly salary are printed clearly.", "آغاز کی تاریخ اور ماہانہ تنخواہ چیک کریں۔")),
            VisaChecklistDef("german_b1_b2", LocalizedText("German Certificate (B1 / B2)", "جرمن زبان کا سرٹیفکیٹ (B1/B2)"),
                LocalizedText("Goethe, Telc, or ÖSD certificate with all modules passed.", "گوئتھے، ٹیلک یا او ایس ڈی کے تمام ماڈیولز پاس۔"),
                LocalizedText("Keep verification code ready for embassy check.", "تصدیقی کوڈ محفوظ رکھیں۔")),
            VisaChecklistDef("school_certificates", LocalizedText("High School Diplomas & Translations", "تعلیمی اسناد اور جرمن ترجمہ"),
                LocalizedText("Matric / Intermediate certificates attested and translated to German.", "میٹرک/انٹر کی اسناد اور مصدقہ جرمن ترجمہ۔"),
                LocalizedText("Use a sworn/embassy-accepted translator.", "مستند مترجم سے ترجمہ کروائیں۔")),
            VisaChecklistDef("accommodation_proof", LocalizedText("Accommodation / Employer Letter", "رہائش کا ثبوت یا آجر کا خط"),
                LocalizedText("Address confirmation or confirmation of company-provided housing.", "عارضی یا مستقل رہائش کا ثبوت۔"),
                LocalizedText("Required to assess living costs.", "رہائشی اخراجات کے تعین کے لیے ضروری ہے۔")),
        ),
        faqs = listOf(
            VisaFaqDef(
                LocalizedText("Is there an age limit for Ausbildung?", "کیا آؤسبلڈنگ کے لیے عمر کی کوئی حد ہے؟"),
                LocalizedText(
                    "There is no official legal age limit, though most applicants are between 18 and 35 years old. Strong German skills matter most.",
                    "قانونی طور پر کوئی مقررہ حد نہیں، تاہم زیادہ تر امیدوار 18 تا 35 سال کے درمیان ہوتے ہیں۔ مضبوط جرمن زبان سب سے اہم ہے۔"
                )
            ),
            VisaFaqDef(
                LocalizedText("Do I need to pay an agent to get a contract?", "کیا معاہدہ حاصل کرنے کے لیے ایجنٹ کو پیسے دینا ضروری ہیں؟"),
                LocalizedText(
                    "No. Genuine German employers never sell training contracts. You can apply directly for free through official portals like Ausbildung.de and Bundesagentur für Arbeit.",
                    "نہیں! اصل جرمن کمپنیاں کبھی معاہدہ فروخت نہیں کرتیں۔ آپ Ausbildung.de اور فیڈرل ایمپلائمنٹ ایجنسی جیسے سرکاری پورٹلز پر مفت براہ راست اپلائی کر سکتے ہیں۔"
                )
            ),
            VisaFaqDef(
                LocalizedText("When should I start applying for Ausbildung?", "آؤسبلڈنگ کے لیے کب اپلائی کرنا چاہیے؟"),
                LocalizedText(
                    "Most programs start in August/September (some in February/March). Start applying 6 to 12 months before the start date so employers have time for interviews and visa approval.",
                    "زیادہ تر پروگرام اگست یا ستمبر (اور کچھ فروری/مارچ) میں شروع ہوتے ہیں۔ آغاز سے 6 تا 12 ماہ پہلے اپلائی شروع کریں تاکہ انٹرویو اور ویزا کے لیے پورا وقت مل سکے۔"
                )
            )
        ),
        contractGuide = EmployerContractGuide(
            headline = LocalizedText(
                "How to Get a German Ausbildung Contract (Ausbildungsvertrag)",
                "جرمن آجر سے آؤسبلڈنگ معاہدہ حاصل کرنے کا مکمل طریقہ"
            ),
            intro = LocalizedText(
                "You do not need a middleman to find an employer. German companies actively hire international trainees directly in shortage fields—follow these 6 practical steps.",
                "معاہدہ حاصل کرنے کے لیے کسی ایجنٹ کی ضرورت نہیں۔ جرمن کمپنیاں نرسنگ، آئی ٹی، مکینیکل اور ہوٹلنگ جیسے شعبوں میں براہ راست ٹرینی بھرتی کرتی ہیں۔ ان 6 عملی مراحل پر عمل کریں۔"
            ),
            steps = listOf(
                ContractStepDef(
                    1,
                    LocalizedText("Choose a High-Demand Field", "زیادہ مانگ والا شعبہ منتخب کریں"),
                    LocalizedText(
                        "Focus on shortage trades where companies sponsor non-EU applicants: Nursing/Care (Pflegefachmann/-frau), IT (Fachinformatiker), Mechatronics, Electronics, Hospitality (Hotelfachmann), Gastronomy, and Logistics.",
                        "ان شعبوں پر توجہ دیں جہاں غیر ملکی امیدواروں کو جلدی چانس ملتا ہے: نرسنگ/کیئر، آئی ٹی، میکاٹرانکس، الیکٹرانکس، ہوٹل مینجمنٹ، کوکنگ اور لاجسٹکس۔"
                    )
                ),
                ContractStepDef(
                    2,
                    LocalizedText("Reach German B1 (B2 for Nursing)", "جرمن زبان B1 یا B2 مکمل کریں"),
                    LocalizedText(
                        "Most employers skip applicants without proof of German. Pass Goethe, Telc, or ÖSD B1 (B2 for Healthcare/Care) and highlight your exam date if still studying.",
                        "زیادہ تر کمپنیاں زبان کے ثبوت کے بغیر درخواست مسترد کر دیتی ہیں۔ گوئتھے، ٹیلک یا او ایس ڈی B1 (نرسنگ کے لیے B2) پاس کریں۔"
                    )
                ),
                ContractStepDef(
                    3,
                    LocalizedText("Build a German-Format Application Pack", "جرمن انداز میں درخواست پیکج تیار کریں"),
                    LocalizedText(
                        "Combine 3 items in one neat PDF (max 5 MB): (a) Tabular German CV (Lebenslauf) with a professional photo, (b) tailored German Motivation Letter (Anschreiben) naming the exact company, and (c) attested Matric/Inter + German translations + B1/B2 certificate.",
                        "ایک صاف پی ڈی ایف (زیادہ سے زیادہ 5 ایم بی) میں 3 چیزیں رکھیں: (1) جرمن سی وی (Lebenslauf) مع پروفیشنل تصویر، (2) کمپنی کے نام مخصوص کور لیٹر (Anschreiben)، (3) میٹرک/انٹر کی اسناد، جرمن ترجمہ اور B1/B2 سرٹیفکیٹ۔"
                    )
                ),
                ContractStepDef(
                    4,
                    LocalizedText("Apply Directly on Official Free Portals", "سرکاری اور مفت پورٹلز پر براہ راست اپلائی کریں"),
                    LocalizedText(
                        "Search for 'Ausbildungsplatz 2026/2027' on Ausbildung.de, Bundesagentur für Arbeit, and IHK Lehrstellenbörse. Send 30–50 targeted, customized applications 6–12 months before the August/September intake.",
                        "نیچے دیے گئے سرکاری پورٹلز پر تلاش کریں اور ہر کمپنی کے لیے الگ کور لیٹر بنا کر 30 سے 50 معیاری درخواستیں 6 تا 12 ماہ پہلے بھیجیں۔"
                    )
                ),
                ContractStepDef(
                    5,
                    LocalizedText("Pass the Video Interview (Vorstellungsgespräch)", "آن لائن ویڈیو انٹرویو کی تیاری کریں"),
                    LocalizedText(
                        "Practice answering in German: why this profession, why their specific company, your school background, and your readiness to move to Germany. Keep answers polite, clear, and punctual.",
                        "جرمن زبان میں ان سوالوں کی مشق کریں: آپ نے یہ شعبہ کیوں چنا؟ یہی کمپنی کیوں؟ آپ کی تعلیم اور جرمنی منتقل ہونے کی تیاری۔ وقت کی پابندی لازمی ہے۔"
                    )
                ),
                ContractStepDef(
                    6,
                    LocalizedText("Verify & Sign the Official Ausbildungsvertrag", "سرکاری معاہدے کی جانچ کر کے دستخط کریں"),
                    LocalizedText(
                        "Before signing, verify: company name & address, start/end dates, training plan (Ausbildungsrahmenplan), IHK/HWK chamber registration, and monthly stipend (€903+/mo helps avoid needing a blocked account). Wait for the signed PDF/original for your embassy file.",
                        "دستخط سے پہلے چیک کریں: کمپنی کا نام و پتہ، شروع/اختتام کی تاریخ، ٹریننگ پلان، IHK/HWK رجسٹریشن اور ماہانہ وظیفہ (کم از کم 903+ یورو)۔ ایمبیسی فائل کے لیے دستخط شدہ کاپی/اصل لیں۔"
                    )
                )
            ),
            portals = listOf(
                EmployerPortalDef(
                    "Ausbildung.de",
                    "https://www.ausbildung.de",
                    LocalizedText("Largest German portal for apprenticeships across all fields", "جرمنی کا سب سے بڑا آؤسبلڈنگ پورٹل")
                ),
                EmployerPortalDef(
                    "Bundesagentur für Arbeit",
                    "https://www.arbeitsagentur.de/jobsuche",
                    LocalizedText("Official German Federal Employment Agency job board", "جرمن حکومت کا سرکاری جاب اور ٹریننگ پورٹل")
                ),
                EmployerPortalDef(
                    "IHK Lehrstellenbörse",
                    "https://www.ihk-lehrstellenboerse.de",
                    LocalizedText("Verified contracts registered with Chambers of Commerce", "آئی ایچ کے چیمبر سے تصدیق شدہ کمپنیوں کی فہرست")
                ),
                EmployerPortalDef(
                    "Azubiyo",
                    "https://www.azubiyo.de",
                    LocalizedText("Smart matching between your interests and open spots", "آپ کی صلاحیتوں کے مطابق ٹریننگ تلاش کرنے کا پورٹل")
                ),
                EmployerPortalDef(
                    "Make it in Germany",
                    "https://www.make-it-in-germany.com/en/study-vocational-training/training-in-germany",
                    LocalizedText("Official government guide for international trainees", "غیر ملکی امیدواروں کے لیے جرمن حکومت کی سرکاری گائیڈ")
                )
            ),
            requiredDocs = listOf(
                LocalizedText("German Tabular CV (Lebenslauf) — reverse chronological", "جرمن سی وی (Lebenslauf) — تازہ ترین تعلیم پہلے"),
                LocalizedText("Tailored Cover Letter (Anschreiben) — 1 page in German", "کمپنی کے مطابق جرمن کور لیٹر (Anschreiben) — 1 صفحہ"),
                LocalizedText("B1 / B2 German Certificate (Goethe, Telc, or ÖSD)", "جرمن B1/B2 سرٹیفکیٹ (گوئتھے، ٹیلک یا او ایس ڈی)"),
                LocalizedText("School Certificates (Matric/Inter) + Sworn German Translation", "میٹرک/انٹر کی اسناد اور مصدقہ جرمن ترجمہ"),
                LocalizedText("Passport copy & optional internship / experience letters", "پاسپورٹ کاپی اور انٹرن شپ/تجربے کے سرٹیفکیٹ (اگر ہوں)")
            ),
            warning = LocalizedText(
                "Safety Tip: Real German employers never charge money for an Ausbildungsvertrag. Avoid paying agents for 'guaranteed contracts' — always verify the company address, official email domain, and IHK/HWK registration.",
                "اہم احتیاط: اصلی جرمن کمپنیاں کبھی معاہدہ دینے کے پیسے نہیں لیتیں۔ جعلی ایجنٹوں کو 'گارنٹیڈ کانٹریکٹ' کے پیسے دینے سے بچیں اور کمپنی کی ویب سائٹ و IHK/HWK رجسٹریشن خود چیک کریں۔"
            ),
            sampleOutreachEn = "Betreff: Bewerbung um einen Ausbildungsplatz als [Beruf] ab [Monat/Jahr]\n\nSehr geehrte Damen und Herren,\n\nmit großem Interesse habe ich Ihre Stellenausschreibung gesehen. Ich bringe den Schulabschluss [Abschluss], gute Deutschkenntnisse auf dem Niveau [B1/B2] sowie hohe Motivation mit. Meine vollständigen Bewerbungsunterlagen finden Sie im Anhang.\n\nÜber ein Online-Vorstellungsgespräch freue ich mich sehr.\n\nMit freundlichen Grüßen\n[Ihr Name]"
        )
    )

    private fun languageCoursePathway() = VisaPathway(
        id = "language_course",
        code = "§ 16f",
        title = LocalizedText("Language Course Visa", "لینگویج کورس ویزا"),
        subtitle = LocalizedText("Intensive German study (3–12 months)", "مکمل جرمن زبان کا کورس (3 تا 12 ماہ)"),
        overview = LocalizedText(
            "Move to Germany to attend an intensive daily German language course (minimum 18 hours/week) to prepare for university admission, Ausbildung, or professional certification.",
            "جرمنی میں ہفتہ وار کم از کم 18 گھنٹے کے انٹینسو جرمن لینگویج کورس کے لیے قیام کریں۔ یہ کورس یونیورسٹی، آؤسبلڈنگ یا پیشہ ورانہ لائسنس کی تیاری کے لیے بہترین ہے۔"
        ),
        processingTime = LocalizedText("6 – 12 weeks", "6 تا 12 ہفتے"),
        financialRequirement = LocalizedText("€1,091 / mo (€13,092 / yr)", "1,091 یورو ماہانہ (13,092 سالانہ)"),
        languageRequirement = LocalizedText("Basic A1 recommended", "بنیادی A1 تجویز کردہ"),
        visaFeeEur = 75,
        blockedAccountRequiredEur = 13092,
        eligibilityPoints = listOf(
            LocalizedText("Confirmed enrollment at an accredited language school (18+ hrs/week)", "منظور شدہ لینگویج اسکول میں داخلے کی تصدیق (18+ گھنٹے/ہفتہ)"),
            LocalizedText("Higher blocked account threshold (€1,091/month for 2025/2026 §16f)", "1,091 یورو ماہانہ کے حساب سے بلاکڈ اکاؤنٹ"),
            LocalizedText("Clear motivation explaining why you need to study German in Germany", "جرمنی میں کورس کرنے کی واضح وجہ"),
            LocalizedText("Comprehensive health & travel insurance for course duration", "کورس کی مدت کے لیے ہیلتھ اور ٹریول انشورنس")
        ),
        stages = listOf(
            VisaStageDef("choose_school", 1, LocalizedText("Select Accredited Intensive School", "منظور شدہ لینگویج اسکول منتخب کریں"),
                LocalizedText("Pick a school offering at least 18 classroom hours weekly (non-online).", "ایسا اسکول چنیں جو ہفتے میں 18 گھنٹے فزیکل کلاسز دے۔"),
                LocalizedText("1 – 2 weeks", "1 تا 2 ہفتے")),
            VisaStageDef("pay_tuition", 2, LocalizedText("Register & Pay Course Tuition", "داخلہ کروائیں اور کورس فیس ادا کریں"),
                LocalizedText("Request an official confirmation letter specifying dates, level, and paid amount.", "ادارہ سے تاریخ، لیول اور فیس رسید کا باضابطہ خط لیں۔"),
                LocalizedText("1 – 2 weeks", "1 تا 2 ہفتے")),
            VisaStageDef("financial_proof", 3, LocalizedText("Arrange Blocked Account (+10% Buffer)", "بلاکڈ اکاؤنٹ کا بندوبست کریں"),
                LocalizedText("Prepare €1,091/month for your full course duration (e.g., €6,546 for 6 months).", "مکمل کورس کے مہینوں کے مطابق رقم بلاک کروائیں۔"),
                LocalizedText("1 – 2 weeks", "1 تا 2 ہفتے")),
            VisaStageDef("embassy_apply", 4, LocalizedText("Embassy Appointment & Interview", "سفارتخانہ اپوائنٹمنٹ اور انٹرویو"),
                LocalizedText("Explain clearly how this course connects to your long-term education or career.", "انٹرویو میں واضح بتائیں کہ کورس کے بعد آپ کا کیا منصوبہ ہے۔"),
                LocalizedText("6 – 12 weeks", "6 تا 12 ہفتے"))
        ),
        checklist = listOf(
            VisaChecklistDef("passport", LocalizedText("Valid Passport", "درست پاسپورٹ"),
                LocalizedText("Valid for at least 3 months beyond course end.", "کورس ختم ہونے کے بعد کم از کم 3 ماہ کی میعاد۔"),
                LocalizedText("Carry copies of the bio page and any prior Schengen visas.", "پچھلے شینگن ویزوں کی کاپیاں بھی رکھیں۔")),
            VisaChecklistDef("school_confirmation", LocalizedText("Language School Registration & Receipt", "لینگویج اسکول داخلہ اور فیس رسید"),
                LocalizedText("States minimum 18 hours/week, course start/end, and level.", "ہفتے میں کم از کم 18 گھنٹے اور کورس کی تاریخیں درج ہوں۔"),
                LocalizedText("Evening/weekend-only courses are not eligible.", "شام یا ویک اینڈ کورسز قبول نہیں ہوتے۔")),
            VisaChecklistDef("blocked_account_16f", LocalizedText("Blocked Account (€1,091/mo)", "بلاکڈ اکاؤنٹ (1,091 یورو/ماہ)"),
                LocalizedText("Proof of financial coverage for the entire stay.", "پورے قیام کے اخراجات کا ثبوت۔"),
                LocalizedText("Note that §16f requires roughly 10% more than §16b.", "اس ویزا کی ماہانہ رقم اسٹوڈنٹ ویزا سے زیادہ ہے۔")),
            VisaChecklistDef("sop_study_plan", LocalizedText("Detailed Motivation Letter", "تفصیلی موٹیویشن لیٹر"),
                LocalizedText("Why intensive German in Germany rather than locally.", "مقامی کورس کے بجائے جرمنی میں کورس کی ضرورت واضح کریں۔"),
                LocalizedText("Attach any conditional university letters if applicable.", "یونیورسٹی کی مشروط آفر ہو تو ضرور منسلک کریں۔")),
        ),
        faqs = listOf(
            VisaFaqDef(
                LocalizedText("Can I work while on a Language Course Visa?", "کیا لینگویج کورس ویزا پر کام کی اجازت ہوتی ہے؟"),
                LocalizedText(
                    "Under the updated Skilled Immigration Act, pure language course visa holders may work up to 20 hours per week!",
                    "نئے قانون کے تحت اب لینگویج کورس ویزا ہولڈرز ہفتے میں 20 گھنٹے تک کام کر سکتے ہیں۔"
                )
            )
        )
    )
}
