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

> **قريبًا:** لقطات الشاشة قيد الإضافة. المسار المخصص لها: [`docs/screenshots/`](docs/screenshots/).

<!--
عند توفر الصور، ضعها في docs/screenshots/ بنفس الأسماء التالية وأزل علامات التعليق:

<p align="center">
  <img src="docs/screenshots/01-calculator.png" width="22%" alt="شاشة حاسبة المواعيد" />
  <img src="docs/screenshots/02-result.png" width="22%" alt="نتيجة الاحتساب مع السند" />
  <img src="docs/screenshots/03-holidays.png" width="22%" alt="شاشة العطلات" />
  <img src="docs/screenshots/04-saved.png" width="22%" alt="المحفوظات" />
</p>
-->

### البناء والتشغيل

الكود في مجلد `app/`. افتح المشروع في **Android Studio** حديث، ثبّت Android SDK المطلوب، ثم:

```bash
./gradlew :app:assembleDebug
```

على ويندوز: `.\gradlew.bat :app:assembleDebug`

- الحد الأدنى للنظام: Android 7.0 (API 24).
- لا ترفع مفاتيح التوقيع أو الأسرار أو ملفات الإعداد المحلية إلى Git.
- خدمات التقويم الخارجية قد تحتاج إعدادًا منفصلًا (مفتاح API في `local.properties`).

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

Coming soon. Placeholder folder: [`docs/screenshots/`](docs/screenshots/).

### Build

Open the repo in a recent **Android Studio**, install the Android SDK, then run:

```bash
./gradlew :app:assembleDebug
```

Requires Android 7.0 (API 24) or later. Never commit signing keys, secrets or local configuration. Calendar-related services may need a separate API key in `local.properties`.

### Legal notice

**Meead is an aid to verification, not an authoritative statement of Egyptian law.** The validity of any period depends on current legislative text, transitional provisions, the procedural event, court practice and official public holidays. Missing or unverified articles stay visibly marked until checked against an official source.

### License

[MIT](LICENSE) © 2026 Mohamed Atef

### Author

[Mohamed Atef](https://github.com/matef-hub), Egyptian lawyer and legal-tech developer.
