<div dir="rtl" align="right">

# FACToR

<p align="center" dir="ltr">
  <strong>Smart Pricing. Professional Invoicing. Total Control.</strong>
  <br />
  مدیریت هوشمند قیمت‌گذاری و صدور فاکتور
</p>

<p align="center" dir="ltr">
  <img src="https://img.shields.io/badge/Status-Beta-orange?style=for-the-badge" alt="Beta status" />
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android platform" />
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin language" />
</p>

</div>

---

<div dir="rtl" align="right">

## درباره FACToR

FACToR یک اپلیکیشن اندرویدی برای مدیریت قیمت‌ها و صدور فاکتورهای حرفه‌ای است.
وقتی قیمت‌ها به‌طور مداوم تغییر می‌کنند، محاسبات دستی و فاکتورهای تکراری می‌توانند زمان‌بر و مستعد خطا باشند.

این پروژه با تمرکز بر سادگی، سرعت و انعطاف‌پذیری توسعه داده شده تا فرایند قیمت‌گذاری و تهیه سند برای مشتری را دقیق‌تر و سریع‌تر کند.
از محاسبه قیمت بر اساس نرخ ارز گرفته تا ساخت و خروجی گرفتن فاکتورهای اختصاصی، FACToR راهی ساده برای سازمان‌دهی این فرایندها ارائه می‌دهد.

## امکانات و قابلیت‌ها

| قابلیت | توضیحات |
|---|---|
| تبدیل هوشمند ارز | محاسبه قیمت آیتم‌ها بر اساس نرخ ارز |
| صدور فاکتور PDF | ساخت فاکتورهای حرفه‌ای و آماده چاپ |
| قالب‌های A4 و A5 | انتخاب قالب مناسب برای اندازه‌های رایج چاپ |
| شخصی‌سازی قالب | تنظیم ظاهر و اطلاعات فاکتور |
| استفاده بدون حساب کاربری | شروع سریع پروژه بدون ثبت‌نام الزامی |
| حریم خصوصی | استفاده از دسترسی‌های دستگاه به‌صورت محدود و هدفمند |

## فناوری‌های پروژه

| فناوری | کاربرد |
|---|---|
| Kotlin | زبان اصلی توسعه |
| Jetpack Compose | پیاده‌سازی رابط کاربری |
| Material 3 | مؤلفه‌ها و سیستم طراحی |
| Room | پایگاه داده محلی |
| DataStore | ذخیره‌سازی تنظیمات |
| Kotlin Coroutines | پردازش‌های ناهمزمان |
| Firebase | خدمات رایانش ابری و هویت کاربری |
| CameraX و ML Kit | پشتیبانی از امکانات دوربین و اسکن بارکد |

## وضعیت توسعه

نسخه فعلی در مرحله بتا قرار دارد. برخی قابلیت‌ها در حال تکمیل و ساختار پروژه ممکن است در به‌روزرسانی‌های بعدی تغییر کند.

</div>

## پلتفرم

<div dir="rtl" align="right">

در حال حاضر، توسعه FACToR بر اندروید تمرکز دارد.
نسخه حداقل پشتیبانی‌شده Android API 24 است.

</div>

## راه‌اندازی و توسعه

### پیش‌نیازها

- Android Studio با پشتیبانی از پروژه‌های Android Gradle Plugin جدید
- JDK 11
- Android SDK با API سطح 37
- Gradle 9.9.4 از طریق Wrapper پروژه

### دریافت سورس پروژه

```bash
git clone https://github.com/raoofco/FACToR.git
cd FACToR
```

پروژه را در Android Studio باز کنید و منتظر بمانید تا Gradle Sync تکمیل شود.

اگر برای توسعه اپ به Firebase نیاز دارید، در حال حاضر فایل `app/google-services.json` در پروژه وجود دارد و می‌توانید برای اجرای نمونه‌های وابسته از آن استفاده کنید.
برای قابلیت هوش مصنوعی، متغیر محیطی `GEMINI_API_KEY` را در فایل `.env` تنظیم کنید. برای قالب استاندارد از `.env.example` کمک بگیرید.

### ساخت نسخه Debug

**Windows:**

```powershell
.\gradlew.bat assembleDebug
```

**Linux و macOS:**

```bash
./gradlew assembleDebug
```

فایل APK ساخته‌شده در مسیر زیر قرار می‌گیرد:

```text
app/build/outputs/apk/debug/
```

### امضا و ساخت نسخه Release

برای ساخت نسخه release، کلید امضا و اطلاعات زیر باید به‌صورت امن به محیط اجرا یا ابزار اندروید ارائه شوند:

- `KEYSTORE_PATH`
- `STORE_PASSWORD`
- `KEY_PASSWORD`

نام کلید امضا در تنظیمات پروژه روی `upload` تنظیم شده است.

پس از تنظیم این متغیرها، می‌توانید از Android Studio یا فرمان زیر استفاده کنید:

```bash
./gradlew assembleRelease
```

فایل خروجی release در مسیر زیر ساخته می‌شود:

```text
app/build/outputs/apk/release/
```

---

<div dir="rtl" align="right">

## نقشه راه توسعه

پروژه در حال توسعه است و این موارد ممکن است با تکمیل قابلیت‌ها به‌روزرسانی شوند:

- [x] ایجاد مخزن عمومی پروژه
- [x] راه‌اندازی زیرساخت اولیه توسعه
- [ ] تکمیل و بهبود تجربه کاربری
- [ ] تکمیل امکانات قیمت‌گذاری
- [ ] بهبود سیستم طراحی و شخصی‌سازی فاکتور
- [ ] تکمیل مدیریت آیتم‌ها
- [ ] بهبود فرایند خروجی و مدیریت اسناد

## مشارکت در توسعه

ایده‌ها، پیشنهادها، گزارش مشکلات و مشارکت‌ها به رشد FACToR کمک می‌کنند.

- [گزارش مشکل یا ثبت پیشنهاد](https://github.com/raoofco/FACToR/issues)
- [مشاهده مخزن پروژه](https://github.com/raoofco/FACToR)

برای مشارکت، ابتدا یک issue باز کنید تا محل کار و دامنه تغییر قبل از شروع پیاده‌سازی مشخص شود.

## حمایت از پروژه

اگر FACToR برای شما مفید است، با دادن ستاره ⭐ به مخزن از ادامه توسعه آن حمایت کنید.

</div>

---

<p align="center" dir="ltr">
  <strong>FACToR — Make Every Number Count.</strong>
  <br />
  <sub>Built with passion. Designed for precision. 🚀</sub>
</p>
