package com.example.data.model

enum class PaperSize(val label: String, val widthPt: Int, val heightPt: Int, val widthMm: Int, val heightMm: Int) {
    A4("A4", 595, 842, 210, 297),
    A5("A5", 420, 595, 148, 210);

    companion object {
        fun fromName(name: String): PaperSize = entries.firstOrNull { it.name == name } ?: A4
    }
}

enum class HeaderStyle(val label: String) {
    MODERN("مدرن"),
    CLASSIC("کلاسیک"),
    MINIMAL("مینیمال");

    companion object {
        fun fromName(name: String): HeaderStyle = entries.firstOrNull { it.name == name } ?: MODERN
    }
}

enum class FontScalePreset(val label: String, val factor: Float) {
    COMPACT("فشرده", 0.9f),
    NORMAL("معمولی", 1.0f),
    LARGE("درشت", 1.12f);

    companion object {
        fun fromName(name: String): FontScalePreset = entries.firstOrNull { it.name == name } ?: LARGE
    }
}

enum class RoundingMode(val label: String, val step: Long) {
    NONE("بدون رند", 1L),
    THOUSAND("رند ۱,۰۰۰", 1_000L),
    TEN_THOUSAND("رند ۱۰,۰۰۰", 10_000L);

    companion object {
        fun fromName(name: String): RoundingMode = entries.firstOrNull { it.name == name } ?: NONE
    }
}

enum class RateSource(val label: String) {
    TGJU("TGJU"),
    MANUAL("دستی");

    companion object {
        fun fromName(name: String): RateSource = entries.firstOrNull { it.name == name } ?: MANUAL
    }
}

enum class PdfTheme(val label: String) {
    PRINT_LIGHT("چاپی (سفید)"),
    OLED_DARK("دیجیتال (مشکی)");

    companion object {
        fun fromName(name: String): PdfTheme = entries.firstOrNull { it.name == name } ?: PRINT_LIGHT
    }
}

enum class AppThemeMode(val label: String, val subtitle: String) {
    BINANCE("Binance", "پالت دقیق اندروید بایننس"),
    SOFT_GLASS("Liquid Glass", "شیشه مایع نورانی با هاله آبی و بنفش"),
    FLUTTER("Flutter", "سرمه‌ای-آسمانی عمیق با لبه‌های گرد مدرن"),
    RUST("Rust", "صنعتی زغالی گرم و نارنجی مسی"),
    REACT("React", "خاکستری-سربی خنک با کنتراست واضح");

    companion object {
        fun fromName(name: String): AppThemeMode = when (name) {
            "IPHONE_GLASS" -> SOFT_GLASS
            "FLCLASH" -> FLUTTER
            else -> entries.firstOrNull { it.name == name } ?: REACT
        }
    }
}

enum class AppAccentPreset(
    val label: String,
    val primaryHex: Long,
    val endHex: Long,
    val secondaryHex: Long,
    val darkOnPrimary: Boolean
) {
    YELLOW("زرد", 0xFFFCD535, 0xFFF0B90B, 0xFFF0B90B, darkOnPrimary = true),
    RUST_ORANGE("نارنجی Rust", 0xFFF46623, 0xFFCE422B, 0xFFDEA584, darkOnPrimary = false),
    FLUXDOWN_BLUE("آبی FluxDown", 0xFF2F81F7, 0xFF1A5FD1, 0xFF79C0FF, darkOnPrimary = false),
    MATRIX_GREEN("سبز ماتریکسی", 0xFF00E676, 0xFF00B248, 0xFF69F0AE, darkOnPrimary = true),
    YOUTUBE_RED("قرمز YouTube", 0xFFFF0033, 0xFFCC0029, 0xFFFF6B81, darkOnPrimary = false),
    JASMINE_PURPLE("بنفش یاسمنی", 0xFFB388FF, 0xFF8B5CF6, 0xFFD6BCFA, darkOnPrimary = true);

    companion object {
        fun fromName(name: String?): AppAccentPreset? =
            if (name.isNullOrBlank()) null else entries.firstOrNull { it.name == name }
    }
}

enum class AppFontFamily(val label: String) {
    VAZIRMATN("وزیر"),
    IBM_PLEX("IBM Plex"),
    READEX_PRO("Readex Pro"),
    NOTO_SANS("Noto Sans"),
    NOTO_NASKH("Noto Naskh"),
    RUBIK("Rubik");

    companion object {
        fun fromName(name: String?): AppFontFamily =
            entries.firstOrNull { it.name == name } ?: VAZIRMATN
    }
}

enum class AppFontSizePreset(val label: String, val factor: Float) {
    EXTRA_SMALL("خیلی ریز", 0.85f),
    SMALL("ریز", 0.92f),
    NORMAL("نرمال", 1.0f),
    LARGE("درشت", 1.10f),
    EXTRA_LARGE("خیلی درشت", 1.20f);

    companion object {
        fun fromName(name: String?): AppFontSizePreset =
            entries.firstOrNull { it.name == name } ?: NORMAL
    }
}

data class InvoiceAccentOption(
    val name: String,
    val hex: Long,
    val lightTintHex: Long,
    val darkCheck: Boolean = false
)

val InvoiceAccentPalette = listOf(
    InvoiceAccentOption("زرد", 0xFFFCD535, 0xFFFFFBEB, darkCheck = true),
    InvoiceAccentOption("نارنجی Rust", 0xFFF46623, 0xFFFFF1EB, darkCheck = false),
    InvoiceAccentOption("آبی FluxDown", 0xFF2F81F7, 0xFFEFF6FF, darkCheck = false),
    InvoiceAccentOption("سبز ماتریکسی", 0xFF00E676, 0xFFECFDF5, darkCheck = true),
    InvoiceAccentOption("قرمز YouTube", 0xFFFF0033, 0xFFFFF1F2, darkCheck = false),
    InvoiceAccentOption("بنفش یاسمنی", 0xFFB388FF, 0xFFF5F3FF, darkCheck = true),
    InvoiceAccentOption("مشکی کلاسیک", 0xFF18181B, 0xFFF4F4F5, darkCheck = false),
)

data class RateState(
    val activeRateToman: Long = 82_000L,
    val source: RateSource = RateSource.MANUAL,
    val tgjuLastRateToman: Long? = null,
    val tgjuHighToman: Long? = null,
    val tgjuLowToman: Long? = null,
    val tgjuChangeToman: Long? = null,
    val tgjuChangePercent: String? = null,
    val tgjuUpdatedTime: String? = null,
    val tgjuFetchedAtMillis: Long? = null,
    val isRefreshing: Boolean = false,
    val lastError: String? = null,
    val autoFetchOnStart: Boolean = true
)

enum class PaperTexture(val label: String) {
    NONE("بدون تکسچر"),
    MODERN_MATTE("مدرن مات"),
    LINEN("کتان"),
    CLASSIC_CREAM("کرم کلاسیک"),
    VINTAGE("قدیمی وینتیج")
}

data class InvoiceTemplate(
    val businessName: String = "استودیو Hexxow Group",
    val showBusinessName: Boolean = true,
    val showBusinessLogo: Boolean = false,
    val businessLogoPath: String = "",
    val businessSubtitle: String = "محصولات دیجیتال، حضوری و فروشگاهی",
    val businessPhone: String = "09123456789",
    val showBusinessPhone: Boolean = true,
    val showPhoneIcon: Boolean = true,
    val showSmsIcon: Boolean = false,
    val showWhatsappIcon: Boolean = false,
    val showTelegramIcon: Boolean = false,
    val showInstagram: Boolean = true,
    val instagramHandle: String = "hexxow",
    val businessAddress: String = "آدرس فروشگاه",
    val economicCode: String = "",
    val invoicePrefix: String = "F-",
    val nextInvoiceNumber: Int = 1001,
    val footerNote: String = "اعتبار این پیش‌فاکتور تا پایان امروز می‌باشد.",
    val defaultPaperSize: PaperSize = PaperSize.A4,
    val accentColorHex: Long = 0xFFFCD535,
    val headerStyle: HeaderStyle = HeaderStyle.MODERN,
    val fontScalePreset: FontScalePreset = FontScalePreset.LARGE,
    val pdfTheme: PdfTheme = PdfTheme.PRINT_LIGHT,
    val showUsdPrices: Boolean = false,
    val showUsdRate: Boolean = false,
    val showDiscountAndTax: Boolean = true,
    val showItemDescriptions: Boolean = true,
    val showSignatureBox: Boolean = true,
    val showTableBorders: Boolean = true,
    val usePersianDigits: Boolean = true,
    val defaultTaxPercent: Double = 0.0,
    val roundingMode: RoundingMode = RoundingMode.NONE
)

fun InvoiceTemplate.businessPhones(): List<String> =
    businessPhone
        .split('\n')
        .map { it.trim() }
        .filter { it.isNotBlank() }

