<div align="center">

# 🧾 FACToR · فاکتور

### دلار تکون خورد؟ فاکتورت عقب نمی‌مونه.

![Version](https://img.shields.io/badge/version-0.1.1-F0B90B?style=for-the-badge)
![Android](https://img.shields.io/badge/Android-7.0+-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Compose-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![RTL](https://img.shields.io/badge/RTL-First-111111?style=for-the-badge)

**[⬇️ دانلود آخرین نسخه](https://github.com/raoofco/FACToR/releases/latest)**

</div>

<div dir="rtl">

**FACToR** قیمت دلاری رو با نرخ روز به تومان تبدیل می‌کنه و تو چند ثانیه یه فاکتور PDF یا تصویر با برند خودت تحویلت می‌ده. ساخته‌شده برای فروشنده‌ها، فریلنسرها و کسب‌وکارهایی که وقت ماشین‌حساب‌بازی ندارن.

---

## ⚡ چرا FACToR؟

- **💵 دلار زنده:** نرخ مستقیم از TGJU میاد. آفلاینی یا نرخ خودت رو داری؟ دستی بزن.
- **🔁 تبدیل دوطرفه:** دلار بنویس تومان بگیر، تومان بنویس دلار بگیر. آنی.
- **🔓 بدون لاگین اجباری:** نصب کن و فاکتور بزن. اکانت فقط برای بکاپ ابریه.
- **🔐 فقط دو مجوز:** اینترنت و دوربین (برای اسکنر).
- **🇮🇷 فارسی از ریشه:** راست‌به‌چپ واقعی، اعداد فارسی و فونت وزیرمتن.

## 🧾 فاکتوری که آبروداره

- خروجی **PDF و تصویر** در سایز **A4** و **A5**
- **پیش‌نمایش زنده** موقع شخصی‌سازی قالب
- لوگو، رنگ دلخواه، ۳ سبک سربرگ (مدرن، کلاسیک، مینیمال) و بافت کاغذ از کتان تا وینتیج
- نسخه‌ی **چاپی سفید** یا **دیجیتال مشکی**
- تخفیف، مالیات، شماره‌گذاری خودکار، کادر امضا و رُند کردن مبلغ

## 📦 مدیریت آیتم بدون اعصاب‌خردی

- دسته‌بندی سفارشی، جستجو، ستاره‌دار کردن و کپی سریع
- اسکنر **بارکد و QR**
- پیشنهاد هوشمند دسته‌بندی و قیمت با **AI** (آنلاین)

## 🎨 ظاهرش هم خفنه

- **۵ تم:** Binance، Liquid Glass، Flutter، Rust و React
- نوار پایین **خطی یا مثلثی** با ذره‌بین شیشه‌ای Liquid Glass
- اسپلش با چرخش ۱٬۰۰۰ تومان به ۱ دلار 😏
- انیمیشن‌های روی GPU و بهینه برای اسکرول روان

## ☁️ دیتات گم نمی‌شه

- بکاپ **محلی**، **Google / Firestore** یا سرور **WebDAV** خودت
- خبر آپدیت جدید و دانلود APK از داخل خود برنامه

---

## 🛠️ برای توسعه‌دهنده‌ها

</div>

<details>
<summary><b>🧱 Tech Stack & Architecture</b></summary>
<br/>

<div dir="ltr">

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose + Material Design 3
- **Architecture:** MVVM with `ViewModel`, `StateFlow`, and `collectAsStateWithLifecycle`
- **Local Storage:** Room Database + Jetpack DataStore
- **Cloud & Auth:** Firebase Firestore, Google Sign-In via Jetpack Credential Manager, Firebase AI Logic
- **Networking & Updates:** GitHub Releases API (direct `.apk` asset detection), TGJU live USD rate, WebDAV backup
- **PDF & Image Export:** Native Android rendering for uniform A4 / A5 output
- **Target Package:** `com.hexxow.factor` (`versionName = "0.1.1"`, `versionCode = 2`)

</div>

</details>

<details>
<summary><b>🔑 ساخت، امضا و انتشار نسخه Release</b></summary>
<br/>

<div dir="rtl">

برای اینکه آپدیت‌های بعدی برنامه بدون نیاز به حذف نسخه قبلی نصب شوند و هشدار امنیتی/ویروس‌یاب کمتری ایجاد شود، همیشه تمام نسخه‌های Release را با **یک کلید امضای ثابت (Keystore)** امضا کنید و هرگز فایل کلید را داخل مخزن GitHub قرار ندهید (پسوندهای `*.jks` و `*.keystore` در `.gitignore` مسدود شده‌اند).

</div>

<div dir="ltr">

### 1. Generate your personal upload keystore (one-time)

```bash
keytool -genkey -v \
  -keystore my-upload-key.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias factor-key
```

### 2. Print the SHA-1 / SHA-256 fingerprint for Firebase Google Sign-In

```bash
keytool -list -v \
  -keystore my-upload-key.jks \
  -alias factor-key
```

</div>

<div dir="rtl">

سپس اثر انگشت **SHA-1** و **SHA-256** خروجی گرفته‌شده را در کنسول **Firebase** برای اپلیکیشن `com.hexxow.factor` ثبت کنید تا ورود با Google Sign-In در نسخه Release بدون خطا کار کند.

</div>

<div dir="ltr">

### 3. Build a signed Release APK

1. Open the project in **Android Studio**.
2. Go to **Build → Generate Signed Bundle / APK → APK**.
3. Select `my-upload-key.jks`, enter your passwords and alias, and choose **release**.
4. Ensure `versionCode` is incremented on every release (currently `versionCode = 2`, `versionName = "0.1.1"`).

### 4. Publish on GitHub Releases for in-app updates

1. Push the latest commit to `https://github.com/raoofco/FACToR`.
2. Open **Releases → Draft a new release**.
3. Set the tag to `v0.1.1` (matching `versionName`).
4. Attach the signed `.apk` file under **Assets** (the in-app updater automatically detects the first `.apk` asset for one-tap download).
5. Publish the release.

</div>

<div dir="rtl">

پس از انتشار تگ `v0.1.1` همراه با فایل APK امضاشده در GitHub Releases، تمام کاربران نسخه‌های قبلی (از جمله `0.1 beta`) با بررسی آپدیت درون برنامه، گزینه **«دانلود مستقیم APK»** را دریافت خواهند کرد.

> **نکته مهم:** اگر نسخه قبلی با کلید Debug نصب شده باشد و نسخه جدید با کلید شخصی Release امضا شود، سیستم‌عامل اندروید برای حفظ امنیت تنها یک بار اجازه نصب روی نسخه قبلی را نمی‌دهد و لازم است نسخه Debug قبلی یک‌بار حذف شود. از آن پس، تمام آپدیت‌های بعدی که با همان کلید ثابت امضا شوند، کاملاً روان و بدون حذف اطلاعات نصب می‌شوند.

</div>

</details>

<details>
<summary><b>📝 تغییرات نسخه 0.1.1</b></summary>
<br/>

<div dir="rtl">

- روان‌سازی کامل جابه‌جایی کشویی بین تب‌ها در **هر دو حالت خطی و مثلثی** هنگام لمس مستقیم و پیش‌بارگذاری صفحات مجاور برای حذف پرش و لگ.
- رفع استاتر و افت فریم پیش‌نمایش شناور فاکتور در بخش تنظیمات با انتقال انیمیشن به لایه GPU و حذف بازرسم غیرضروری.
- بهینه‌سازی و Memoize کردن براش‌ها و شکل‌های تکراری در نوار پایین صفحه و سطوح برجسته.
- ارتقای بررسی آپدیت درون‌برنامه‌ای برای تشخیص خودکار لینک دانلود مستقیم فایل `.apk` از GitHub Releases.
- به‌روزرسانی اطلاعات سازنده در بخش تنظیمات به «سازنده و توسعه‌دهنده» و نمایش «2027» کنار نسخه `0.1.1`.
- بازنویسی و حرفه‌ای‌سازی مستندات `README.md` با جهت‌بندی استاندارد فارسی/انگلیسی.

</div>

</details>

---

<div align="center">

ساخته‌شده با ☕ توسط **رئوف نصرتی** ([raoofco](https://github.com/raoofco)) · 2027

⭐ اگه به کارت اومد، یه استار بده

</div>
