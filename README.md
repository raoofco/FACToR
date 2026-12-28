<div dir="ltr" align="center">

# FACToR

**Smart Invoicing, Live USD-to-Toman Pricing & Inventory App for Android**

`Version 0.1.1` · `Package: com.hexxow.factor` · `Android (Kotlin + Jetpack Compose)` · `RTL First`

</div>

<br/>

<div dir="rtl">

**FACToR (فاکتور)** یک اپلیکیشن مدرن، سبک و سریع برای مدیریت آیتم‌ها، قیمت‌گذاری لحظه‌ای بر اساس نرخ دلار و صدور فاکتورهای حرفه‌ای PDF و تصویری با طراحی کاملاً راست‌به‌چپ (RTL) و رابط کاربری اختصاصی Material 3 است.

این برنامه با تمرکز بر **سرعت بالا، عملکرد روان ۶۰/۱۲۰ فریم بر ثانیه، تجربه کاربری لمسی طبیعی و زیبایی بصری** ساخته شده تا فروشندگان، فروشگاه‌ها و کسب‌وکارها بتوانند در چند ثانیه فاکتور دقیق، به‌روز و برند‌شده صادر کنند.

</div>

---

<div dir="rtl">

## نقاط قوت و ویژگی‌های کلیدی

### ۱. نرخ لحظه‌ای دلار و قیمت‌گذاری دوطرفه
- دریافت خودکار نرخ لحظه‌ای دلار از **TGJU** با امکان ثبت **نرخ دستی (Override)** در شرایط آفلاین یا قیمت‌گذاری اختصاصی.
- تبدیل دوطرفه و آنی **دلار ↔ تومان** هنگام ثبت یا ویرایش آیتم‌ها و محاسبه خودکار مبلغ نهایی فاکتورها.
- نمایش همیشگی نرخ فعال دلار در هدر صفحه‌ها برای جلوگیری از خطا در قیمت‌گذاری.

### ۲. صدور فاکتور حرفه‌ای (PDF و تصویر) با پیش‌نمایش زنده
- ساخت خروجی‌های یکدست و استاندارد در اندازه‌های **A4** و **A5** هم به صورت **PDF** و هم به صورت **تصویر** آماده اشتراک‌گذاری.
- **پیش‌نمایش زنده فاکتور** در تنظیمات قالب همراه با انیمیشن شناور نرم روی GPU بدون لگ و افت فریم.
- **شماره‌گذاری خودکار** فاکتورها، پشتیبانی از **تخفیف و مالیات**، اطلاعات کامل فروشگاه، لوگو و برندینگ اختصاصی.

### ۳. مدیریت پیشرفته آیتم‌ها
- صفحه‌ی بازطراحی‌شده با دسترسی سریع به دسته‌بندی‌ها، جستجوی تمام‌عرض و تک‌خطی و نوار عملیات لمسی راحت.
- امکان **نشانه‌گذاری (ستاره/علاقه‌مندی)**، **کپی سریع (Duplicate)**، ویرایش و حذف آیتم‌ها.
- **مرتب‌سازی هوشمند**، مدیریت دسته‌بندی‌های سفارشی و اسکنر **بارکد و QR Code**.
- برآورد هوشمند قیمت و دسته‌بندی با کمک **Firebase AI Logic** (آنلاین).

### ۴. رابط کاربری سریع، زیبا و روان
- ۵ تم اختصاصی و سبک: **Binance**، **Soft Glass**، **Flutter**، **Rust** و **React**.
- دو حالت ناوبری پایین صفحه (**خطی** و **مثلثی**) همراه با ذره‌بین شیشه‌ای (**Liquid Glass Magnifier**) و انتقال کشویی نرم در **هر دو حالت لمس مستقیم و سوایپ**.
- صفحه‌ی ورود (Splash) سریع با انیمیشن چرخش ۱٬۰۰۰ تومان به ۱ دلار.
- بهینه‌سازی‌شده برای کمترین مصرف حافظه و جلوگیری از بازرسم‌های اضافی (Recomposition) در حین اسکرول و جابه‌جایی بین تب‌ها.

### ۵. پشتیبان‌گیری منعطف و امنیت اطلاعات
- پشتیبان‌گیری و بازیابی **محلی** روی دستگاه.
- همگام‌سازی **ابری** از طریق **Google Sign-In / Firestore** و پشتیبانی از سرورهای **WebDAV**.
- درخواست **حداقل مجوزهای لازم** (Least-Privilege) برای حفظ حریم خصوصی کاربر.

### ۶. به‌روزرسانی درون‌برنامه‌ای از GitHub Releases
- بررسی خودکار نسخه‌ی جدیدتر مستقیماً از مخزن `raoofco/FACToR`.
- تشخیص خودکار لینک **دانلود مستقیم فایل APK** از بخش Assets در صفحه Release و ارائه لینک مستقیم صفحه Release در صورت نبود فایل نصبی.

</div>

---

<div dir="ltr">

## Tech Stack & Architecture

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose + Material Design 3
- **Architecture:** MVVM with `ViewModel`, `StateFlow`, and `collectAsStateWithLifecycle`
- **Local Storage:** Room Database + Jetpack DataStore
- **Cloud & Auth:** Firebase Firestore, Google Sign-In via Jetpack Credential Manager, Firebase AI Logic
- **Networking & Updates:** GitHub Releases API (direct `.apk` asset detection), TGJU live USD rate, WebDAV backup
- **PDF & Image Export:** Native Android rendering for uniform A4 / A5 output
- **Target Package:** `com.hexxow.factor` (`versionName = "0.1.1"`, `versionCode = 2`)

</div>

---

<div dir="rtl">

## راهنمای ساخت نسخه Release و امضای دیجیتال (Signing)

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

---

<div dir="rtl">

## تغییرات نسخه `0.1.1`

- روان‌سازی کامل جابه‌جایی کشویی بین تب‌ها در **هر دو حالت خطی و مثلثی** هنگام لمس مستقیم و پیش‌بارگذاری صفحات مجاور برای حذف پرش و لگ.
- رفع استاتر و افت فریم پیش‌نمایش شناور فاکتور در بخش تنظیمات با انتقال انیمیشن به لایه GPU و حذف بازرسم غیرضروری.
- بهینه‌سازی و Memoize کردن براش‌ها و شکل‌های تکراری در نوار پایین صفحه و سطوح برجسته.
- ارتقای بررسی آپدیت درون‌برنامه‌ای برای تشخیص خودکار لینک دانلود مستقیم فایل `.apk` از GitHub Releases.
- به‌روزرسانی اطلاعات سازنده در بخش تنظیمات به «سازنده و توسعه‌دهنده» و نمایش «2027» کنار نسخه `0.1.1`.
- بازنویسی و حرفه‌ای‌سازی مستندات `README.md` با جهت‌بندی استاندارد فارسی/انگلیسی.

</div>

---

<div dir="ltr" align="center">

**Creator & Developer:** raoofco (رئوف نصرتی) · **2027**  
**Repository:** [github.com/raoofco/FACToR](https://github.com/raoofco/FACToR)

</div>
