<div align="center">

<img src="assets/readme-cover.svg" alt="ميعاد - Meead" width="100%" />

# ميعاد | Meead

### مساعدك في مراجعة المواعيد القانونية المصرية
**Your assistant for reviewing Egyptian legal deadlines**

تطبيق أندرويد للمحامين، مكتوب بـ Kotlin و Jetpack Compose

![Platform](https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white)
![Min SDK](https://img.shields.io/badge/minSdk-24-blue)
![License](https://img.shields.io/badge/license-MIT-green)

[العربية](#العربية) · [English](#english)

</div>

---

## العربية

### فكرة التطبيق

**ميعاد** يساعد المحامين على احتساب ومراجعة المواعيد الإجرائية في ضوء القواعد القانونية والعطلات الرسمية. التطبيق لا يكتفي بإظهار التاريخ النهائي، بل يعرض الطريق الكامل للوصول إليه: الواقعة، القاعدة، عدد الأيام، أثر العطلات، ثم السند القانوني، حتى تقدر تراجع كل خطوة بنفسك.

### المميزات

- **مكتبة قواعد قانونية عربية**: لكل قاعدة السند القانوني وملاحظات توضيحية.
- **احتساب بالأيام**: المواعيد بالأيام فقط، بدون مواعيد بالساعات.
- **سلسلة احتساب قابلة للمراجعة**: الواقعة المنشئة، القاعدة المطبقة، تعديلات التقويم، ثم التاريخ الناتج.
- **العطلات**: مراجعة أثر العطلات الرسمية والامتداد على الميعاد.
- **حالة "تحتاج مراجعة"**: أي نص أو سند غير مكتمل يظل ظاهرًا بعلامة واضحة حتى تتم مراجعته.
- **مراجع قانونية قابلة للتعديل**.
- **المحفوظات**: حفظ الحسابات محليًا على الجهاز.
- **النسخ الاحتياطي** للبيانات.

```mermaid
flowchart LR
    A["تاريخ الواقعة"] --> B["القاعدة القانونية"]
    B --> C["عدد الأيام"]
    C --> D["مراجعة العطلات والامتداد"]
    D --> E["التاريخ الناتج + السند"]
    E --> F["مراجعة المحامي"]
```

### لقطات من التطبيق

<p align="center">
  <img src="docs/screenshots/home.png" width="23%" alt="الشاشة الرئيسية" />
  <img src="docs/screenshots/calculator.png" width="23%" alt="حاسبة المواعيد" />
  <img src="docs/screenshots/result.png" width="23%" alt="اختيار الإجراء وبيانات الحساب" />
  <img src="docs/screenshots/holidays.png" width="23%" alt="العطلات" />
</p>
<p align="center">
  <img src="docs/screenshots/saved.png" width="23%" alt="المحفوظات" />
  <img src="docs/screenshots/guide.png" width="23%" alt="دليل القواعد" />
  <img src="docs/screenshots/about.png" width="23%" alt="عن البرنامج" />
</p>

<p align="center"><sub>لقطات حقيقية من نسخة debug على محاكي أندرويد، بالبيانات الافتراضية فقط. الرئيسية · الحاسبة · اختيار الإجراء · العطلات · المحفوظات · الدليل · عن البرنامج</sub></p>

### البناء والتشغيل

الكود في مجلد `app/`. افتح المشروع في **Android Studio** حديث، ثبّت Android SDK المطلوب، ثم:

```bash
./gradlew :app:assembleDebug
```

على ويندوز: `.\gradlew.bat :app:assembleDebug`

- الحد الأدنى للنظام: Android 7.0 (API 24).
- لا ترفع مفاتيح التوقيع أو الأسرار أو ملفات الإعداد المحلية إلى Git.
- يحمّل التطبيق [تقويم العطلات الرسمي](docs/egypt-holiday-calendar.md) من هذا المستودع ويحتفظ بنسخة للعمل دون اتصال.

### تنبيه قانوني مهم

**هذا التطبيق أداة مساعدة للمراجعة، وليس مرجعًا رسميًا للقانون المصري.** صحة أي ميعاد تتوقف على النص التشريعي الحالي والأحكام الانتقالية والواقعة الإجرائية وأحكام المحاكم والعطلات الرسمية. أي مادة ناقصة أو غير مراجعة تبقى ظاهرة بعلامة "تحتاج مراجعة" حتى يتم التحقق منها من مصدر رسمي. راجع النتيجة دائمًا قبل الاعتماد عليها.

### الخصوصية

مسودة سياسة الخصوصية: [`PRIVACY_POLICY_DRAFT.md`](PRIVACY_POLICY_DRAFT.md) (مسودة، لم تعتمد بعد).

### المطور

**محمد عاطف** ([@matef-hub](https://github.com/matef-hub)): محامٍ مصري ومطور برمجيات قانونية.

---

## English

### What it is

**Meead** (ميعاد) is an **Android-first** app that helps Egyptian lawyers calculate and review procedural deadlines. It does not just show a final date. It shows the whole chain: the triggering event, the rule, the number of days, holiday effects and the legal basis, so each step can be checked.

### Features

- Arabic legal-rule library, each rule with its citation and explanatory notes.
- Day-based calculations only; no hourly or sub-day deadlines.
- Reviewable chain: starting event, rule, calendar adjustments, resulting date.
- Holiday and extension review.
- A distinct **needs verification** state when text or legal authority is incomplete.
- Editable legal references.
- Saved calculations stored locally on the device, plus backup.

### Screenshots

See the gallery above: real captures of home, calculator, holidays, saved deadlines, rules guide and about. Files live in [`docs/screenshots/`](docs/screenshots/).

### Build

Open the repo in a recent **Android Studio**, install the Android SDK, then run:

```bash
./gradlew :app:assembleDebug
```

Requires Android 7.0 (API 24) or later. Never commit signing keys, secrets or local configuration. The app loads the [official holiday calendar](docs/egypt-holiday-calendar.md) from this repository and keeps a copy for offline use.

### Legal notice

**Meead is an aid to verification, not an authoritative statement of Egyptian law.** The validity of any period depends on current legislative text, transitional provisions, the procedural event, court practice and official public holidays. Missing or unverified articles stay visibly marked until checked against an official source.

### License

[MIT](LICENSE) © 2026 Mohamed Atef

### Author

[Mohamed Atef](https://github.com/matef-hub), Egyptian lawyer and legal-tech developer.
