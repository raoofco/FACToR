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
        fun fromName(name: String): FontScalePreset = entries.firstOrNull { it.name == name } ?: NORMAL
    }
}

enum class RoundingMode(val label: String, val step: Long) {
    NONE("بدون رند", 1L),
    THOUSAND("رند ۱,۰۰۰", 1_000L),
    TEN_THOUSAND("رند ۱۰,۰۰۰", 10_000L);

    companion object {
        fun fromName(name: String): RoundingMode = entries.firstOrNull { it.name == name } ?: THOUSAND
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
    SOFT_GLASS("Liquid Glass", "شیشه مایع شفاف با عدسی ذره‌بین"),
    FLUTTER("Flutter", "مدرن سرمه‌ای فلاتر با اکسنت زرد"),
    RUST("Rust", "صنعتی زغالی و نارنجی مسی"),
    REACT("React", "تیره ذغالی React با اکسنت زرد");

    companion object {
        fun fromName(name: String): AppThemeMode = when (name) {
            "IPHONE_GLASS" -> SOFT_GLASS
            "FLCLASH" -> FLUTTER
            else -> entries.firstOrNull { it.name == name } ?: BINANCE
        }
    }
}

data class InvoiceAccentOption(
    val name: String,
    val hex: Long,
    val lightTintHex: Long
)

val InvoiceAccentPalette = listOf(
    InvoiceAccentOption("زرد طلایی", 0xFFD99B00, 0xFFFFF8E1),
    InvoiceAccentOption("مشکی کلاسیک", 0xFF18181B, 0xFFF4F4F5),
    InvoiceAccentOption("آبی نفتی", 0xFF0F4C81, 0xFFEFF6FF),
    InvoiceAccentOption("سبز زمردی", 0xFF047857, 0xFFECFDF5),
    InvoiceAccentOption("زرشکی", 0xFF9F1239, 0xFFFFF1F2),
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
    val businessName: String = "استودیو طراحی و فناوری",
    val showBusinessName: Boolean = true,
    val showBusinessLogo: Boolean = false,
    val businessLogoPath: String = "",
    val businessSubtitle: String = "محصولات دیجیتال، حضوری و فروشگاهی",
    val businessPhone: String = "۰۹۱۲-۰۰۰-۰۰۰۰",
    val showBusinessPhone: Boolean = true,
    val showPhoneIcon: Boolean = true,
    val showSmsIcon: Boolean = false,
    val showWhatsappIcon: Boolean = false,
    val showTelegramIcon: Boolean = false,
    val showInstagram: Boolean = false,
    val instagramHandle: String = "",
    val businessAddress: String = "تهران، خیابان ولیعصر",
    val economicCode: String = "",
    val invoicePrefix: String = "DF-",
    val nextInvoiceNumber: Int = 1001,
    val footerNote: String = "اعتبار این پیش‌فاکتور تا پایان امروز می‌باشد.",
    val defaultPaperSize: PaperSize = PaperSize.A4,
    val accentColorHex: Long = 0xFFD99B00,
    val headerStyle: HeaderStyle = HeaderStyle.MODERN,
    val fontScalePreset: FontScalePreset = FontScalePreset.NORMAL,
    val pdfTheme: PdfTheme = PdfTheme.PRINT_LIGHT,
    val showUsdPrices: Boolean = false,
    val showUsdRate: Boolean = false,
    val showDiscountAndTax: Boolean = true,
    val showItemDescriptions: Boolean = true,
    val showSignatureBox: Boolean = true,
    val showTableBorders: Boolean = true,
    val usePersianDigits: Boolean = true,
    val defaultTaxPercent: Double = 0.0,
    val roundingMode: RoundingMode = RoundingMode.THOUSAND
)

fun InvoiceTemplate.businessPhones(): List<String> =
    businessPhone
        .split('\n')
        .map { it.trim() }
        .filter { it.isNotBlank() }

