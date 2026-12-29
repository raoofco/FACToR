package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppAccentPreset
import com.example.data.model.AppFontFamily
import com.example.data.model.AppFontSizePreset
import com.example.data.model.AppThemeMode
import com.example.data.model.FontScalePreset
import com.example.data.model.HeaderStyle
import com.example.data.model.InvoiceTemplate
import com.example.data.model.PaperSize
import com.example.data.model.PdfTheme
import com.example.data.model.RateSource
import com.example.data.model.RateState
import com.example.data.model.RoundingMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

data class StartupSnapshot(
    val themeMode: AppThemeMode,
    val accentPreset: AppAccentPreset?,
    val githubRepoUrl: String,
    val rateState: RateState,
    val template: InvoiceTemplate,
    val webDavUrl: String,
    val webDavUsername: String,
    val saveWebDavPassword: Boolean,
    val webDavPassword: String,
    val donateUrl: String,
    val splashScreenEnabled: Boolean
)

enum class BottomBarStyle(val label: String) {
    LINEAR("خطی"),
    TRIANGULAR("مثلثی"),
    SMILE("لبخند");

    companion object {
        fun fromName(raw: String?): BottomBarStyle =
            entries.firstOrNull { it.name == raw } ?: SMILE
    }
}

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "dollarfactor_prefs")

class SettingsStore(private val context: Context) {

    private object Keys {
        val APP_THEME_MODE = stringPreferencesKey("app_theme_mode")
        val APP_ACCENT_PRESET = stringPreferencesKey("app_accent_preset")
        val SERVICES_CATALOG_V2_SEEDED = booleanPreferencesKey("services_catalog_v2_seeded")
        val SERVICES_CATALOG_V3_SEEDED = booleanPreferencesKey("services_catalog_v3_seeded")
        val SERVICES_CATALOG_V4_SYNCED = booleanPreferencesKey("services_catalog_v4_synced")
        val GITHUB_REPO_URL = stringPreferencesKey("github_repo_url")
        val WEBDAV_URL = stringPreferencesKey("webdav_url")
        val WEBDAV_USERNAME = stringPreferencesKey("webdav_username")
        val WEBDAV_PASSWORD = stringPreferencesKey("webdav_password")
        val WEBDAV_SAVE_PASSWORD = booleanPreferencesKey("webdav_save_password")
        val DONATE_URL = stringPreferencesKey("donate_url")
        val PLUS_SPIN_ANIMATION = booleanPreferencesKey("pref_plus_spin_animation")
        val SWIPE_DISMISS_TOAST = booleanPreferencesKey("pref_swipe_dismiss_toast")
        val BOTTOM_BAR_FLOATING = booleanPreferencesKey("pref_bottom_bar_floating")
        val BOTTOM_BAR_STYLE = stringPreferencesKey("pref_bottom_bar_style")
        val TRIANGULAR_BOTTOM_BAR = booleanPreferencesKey("pref_triangular_bottom_bar")
        val LIQUID_GLASS_MAGNIFIER = booleanPreferencesKey("pref_liquid_glass_magnifier")
        val SPLASH_SCREEN_ENABLED = booleanPreferencesKey("pref_splash_screen_enabled")
        val APP_FONT_FAMILY = stringPreferencesKey("pref_app_font_family")
        val APP_FONT_SIZE = stringPreferencesKey("pref_app_font_size")
        val APP_FONT_BOLD = booleanPreferencesKey("pref_app_font_bold")
        val CUSTOM_CATEGORIES = stringPreferencesKey("pref_custom_categories_joined")
        val PUBLIC_CLEAN_V1 = booleanPreferencesKey("pref_public_clean_v1")

        val ACTIVE_RATE = longPreferencesKey("active_rate_toman")
        val RATE_SOURCE = stringPreferencesKey("rate_source")
        val TGJU_LAST_RATE = longPreferencesKey("tgju_last_rate")
        val TGJU_HIGH = longPreferencesKey("tgju_high")
        val TGJU_LOW = longPreferencesKey("tgju_low")
        val TGJU_CHANGE = longPreferencesKey("tgju_change")
        val TGJU_CHANGE_PERCENT = stringPreferencesKey("tgju_change_percent")
        val TGJU_UPDATED_TIME = stringPreferencesKey("tgju_updated_time")
        val TGJU_FETCHED_AT = longPreferencesKey("tgju_fetched_at")
        val AUTO_FETCH_ON_START = booleanPreferencesKey("auto_fetch_on_start")

        val BUSINESS_NAME = stringPreferencesKey("tpl_business_name")
        val SHOW_BUSINESS_NAME = booleanPreferencesKey("tpl_show_business_name")
        val SHOW_BUSINESS_LOGO = booleanPreferencesKey("tpl_show_business_logo")
        val BUSINESS_LOGO_PATH = stringPreferencesKey("tpl_business_logo_path")
        val BUSINESS_SUBTITLE = stringPreferencesKey("tpl_business_subtitle")
        val BUSINESS_PHONE = stringPreferencesKey("tpl_business_phone")
        val SHOW_BUSINESS_PHONE = booleanPreferencesKey("tpl_show_business_phone")
        val SHOW_PHONE_ICON = booleanPreferencesKey("tpl_show_phone_icon")
        val SHOW_SMS_ICON = booleanPreferencesKey("tpl_show_sms_icon")
        val SHOW_WHATSAPP_ICON = booleanPreferencesKey("tpl_show_whatsapp_icon")
        val SHOW_TELEGRAM_ICON = booleanPreferencesKey("tpl_show_telegram_icon")
        val SHOW_INSTAGRAM = booleanPreferencesKey("tpl_show_instagram")
        val INSTAGRAM_HANDLE = stringPreferencesKey("tpl_instagram_handle")
        val BUSINESS_ADDRESS = stringPreferencesKey("tpl_business_address")
        val ECONOMIC_CODE = stringPreferencesKey("tpl_economic_code")
        val INVOICE_PREFIX = stringPreferencesKey("tpl_invoice_prefix")
        val NEXT_INVOICE_NUMBER = intPreferencesKey("tpl_next_invoice_number")
        val FOOTER_NOTE = stringPreferencesKey("tpl_footer_note")
        val DEFAULT_PAPER_SIZE = stringPreferencesKey("tpl_paper_size")
        val ACCENT_COLOR_HEX = longPreferencesKey("tpl_accent_color")
        val HEADER_STYLE = stringPreferencesKey("tpl_header_style")
        val FONT_SCALE = stringPreferencesKey("tpl_font_scale")
        val PDF_THEME = stringPreferencesKey("tpl_pdf_theme")
        val SHOW_USD_PRICES = booleanPreferencesKey("tpl_show_usd_prices")
        val SHOW_USD_RATE = booleanPreferencesKey("tpl_show_usd_rate")
        val SHOW_DISCOUNT_TAX = booleanPreferencesKey("tpl_show_discount_tax")
        val SHOW_DESCRIPTIONS = booleanPreferencesKey("tpl_show_descriptions")
        val SHOW_SIGNATURE = booleanPreferencesKey("tpl_show_signature")
        val SHOW_BORDERS = booleanPreferencesKey("tpl_show_borders")
        val USE_PERSIAN_DIGITS = booleanPreferencesKey("tpl_use_persian_digits")
        val DEFAULT_TAX_PERCENT = doublePreferencesKey("tpl_default_tax_percent")
        val ROUNDING_MODE = stringPreferencesKey("tpl_rounding_mode")
    }

    val appThemeModeFlow: Flow<AppThemeMode> = context.dataStore.data.map { p ->
        AppThemeMode.fromName(p[Keys.APP_THEME_MODE] ?: AppThemeMode.REACT.name)
    }

    val appAccentPresetFlow: Flow<AppAccentPreset?> = context.dataStore.data.map { p ->
        AppAccentPreset.fromName(p[Keys.APP_ACCENT_PRESET]) ?: AppAccentPreset.YOUTUBE_RED
    }

    val catalogV2SeededFlow: Flow<Boolean> = context.dataStore.data.map { p ->
        p[Keys.SERVICES_CATALOG_V2_SEEDED] ?: false
    }

    val catalogV3SeededFlow: Flow<Boolean> = context.dataStore.data.map { p ->
        p[Keys.SERVICES_CATALOG_V3_SEEDED] ?: false
    }

    val githubRepoUrlFlow: Flow<String> = context.dataStore.data.map { p ->
        p[Keys.GITHUB_REPO_URL]?.takeIf { it.isNotBlank() }
            ?: com.example.data.backup.AppBackupManager.DEFAULT_GITHUB_REPO
    }

    val webDavUrlFlow: Flow<String> = context.dataStore.data.map { p -> p[Keys.WEBDAV_URL] ?: "" }
    val webDavUsernameFlow: Flow<String> = context.dataStore.data.map { p -> p[Keys.WEBDAV_USERNAME] ?: "" }
    val webDavSavePasswordFlow: Flow<Boolean> = context.dataStore.data.map { p -> p[Keys.WEBDAV_SAVE_PASSWORD] ?: false }
    val webDavPasswordFlow: Flow<String> = context.dataStore.data.map { p ->
        if (p[Keys.WEBDAV_SAVE_PASSWORD] == true) p[Keys.WEBDAV_PASSWORD] ?: "" else ""
    }
    val donateUrlFlow: Flow<String> = context.dataStore.data.map { p ->
        p[Keys.DONATE_URL]?.takeIf { it.isNotBlank() }
            ?: com.example.data.cloud.CloudAccountUiState.DEFAULT_DONATE_URL
    }
    val plusSpinAnimationFlow: Flow<Boolean> = context.dataStore.data.map { p ->
        p[Keys.PLUS_SPIN_ANIMATION] ?: true
    }
    val swipeDismissToastFlow: Flow<Boolean> = context.dataStore.data.map { p ->
        p[Keys.SWIPE_DISMISS_TOAST] ?: true
    }
    val bottomBarStyleFlow: Flow<BottomBarStyle> = context.dataStore.data.map { p ->
        val saved = p[Keys.BOTTOM_BAR_STYLE]
        when {
            !saved.isNullOrBlank() -> BottomBarStyle.fromName(saved)
            p[Keys.TRIANGULAR_BOTTOM_BAR] == true -> BottomBarStyle.TRIANGULAR
            else -> BottomBarStyle.SMILE
        }
    }
    val bottomBarFloatingFlow: Flow<Boolean> = context.dataStore.data.map { p ->
        val style = when {
            !p[Keys.BOTTOM_BAR_STYLE].isNullOrBlank() -> BottomBarStyle.fromName(p[Keys.BOTTOM_BAR_STYLE])
            p[Keys.TRIANGULAR_BOTTOM_BAR] == true -> BottomBarStyle.TRIANGULAR
            else -> BottomBarStyle.SMILE
        }
        if (style == BottomBarStyle.SMILE) true else (p[Keys.BOTTOM_BAR_FLOATING] ?: true)
    }
    val triangularBottomBarFlow: Flow<Boolean> = bottomBarStyleFlow.map { it == BottomBarStyle.TRIANGULAR }
    val liquidGlassMagnifierFlow: Flow<Boolean> = context.dataStore.data.map { p ->
        p[Keys.LIQUID_GLASS_MAGNIFIER] ?: true
    }
    val splashScreenEnabledFlow: Flow<Boolean> = context.dataStore.data.map { p ->
        p[Keys.SPLASH_SCREEN_ENABLED] ?: true
    }
    val appFontFamilyFlow: Flow<AppFontFamily> = context.dataStore.data.map { p ->
        AppFontFamily.fromName(p[Keys.APP_FONT_FAMILY])
    }
    val appFontSizePresetFlow: Flow<AppFontSizePreset> = context.dataStore.data.map { p ->
        AppFontSizePreset.fromName(p[Keys.APP_FONT_SIZE])
    }
    val appFontBoldFlow: Flow<Boolean> = context.dataStore.data.map { p ->
        p[Keys.APP_FONT_BOLD] ?: false
    }
    val customCategoriesFlow: Flow<List<String>> = context.dataStore.data.map { p ->
        p[Keys.CUSTOM_CATEGORIES]
            ?.split("\u001F")
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() && it != "همه" }
            ?.distinct()
            ?: emptyList()
    }

    suspend fun saveAppThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { p ->
            p[Keys.APP_THEME_MODE] = mode.name
        }
    }

    suspend fun saveAppAccentPreset(preset: AppAccentPreset?) {
        context.dataStore.edit { p ->
            if (preset == null) p.remove(Keys.APP_ACCENT_PRESET)
            else p[Keys.APP_ACCENT_PRESET] = preset.name
        }
    }

    suspend fun markCatalogV2Seeded() {
        context.dataStore.edit { p ->
            p[Keys.SERVICES_CATALOG_V2_SEEDED] = true
        }
    }

    val catalogV4SyncedFlow: Flow<Boolean> = context.dataStore.data.map { p ->
        p[Keys.SERVICES_CATALOG_V4_SYNCED] ?: false
    }

    suspend fun markCatalogV3Seeded() {
        context.dataStore.edit { p ->
            p[Keys.SERVICES_CATALOG_V3_SEEDED] = true
        }
    }

    val publicCleanV1Flow: Flow<Boolean> = context.dataStore.data.map { p ->
        p[Keys.PUBLIC_CLEAN_V1] ?: false
    }

    suspend fun markPublicCleanV1Done() {
        context.dataStore.edit { p ->
            p[Keys.PUBLIC_CLEAN_V1] = true
        }
    }

    suspend fun clearCustomCategories() {
        context.dataStore.edit { p ->
            p.remove(Keys.CUSTOM_CATEGORIES)
        }
    }

    suspend fun markCatalogV4Synced() {
        context.dataStore.edit { p ->
            p[Keys.SERVICES_CATALOG_V4_SYNCED] = true
        }
    }

    suspend fun saveGithubRepoUrl(url: String) {
        context.dataStore.edit { p ->
            p[Keys.GITHUB_REPO_URL] = url.trim().ifBlank {
                com.example.data.backup.AppBackupManager.DEFAULT_GITHUB_REPO
            }
        }
    }

    suspend fun saveWebDavConfig(url: String, username: String, password: String, savePassword: Boolean) {
        context.dataStore.edit { p ->
            p[Keys.WEBDAV_URL] = url.trim()
            p[Keys.WEBDAV_USERNAME] = username.trim()
            p[Keys.WEBDAV_SAVE_PASSWORD] = savePassword
            if (savePassword) {
                p[Keys.WEBDAV_PASSWORD] = password
            } else {
                p.remove(Keys.WEBDAV_PASSWORD)
            }
        }
    }

    suspend fun saveDonateUrl(url: String) {
        context.dataStore.edit { p ->
            p[Keys.DONATE_URL] = url.trim().ifBlank {
                com.example.data.cloud.CloudAccountUiState.DEFAULT_DONATE_URL
            }
        }
    }

    suspend fun setPlusSpinAnimationEnabled(enabled: Boolean) {
        context.dataStore.edit { p ->
            p[Keys.PLUS_SPIN_ANIMATION] = enabled
        }
    }

    suspend fun setSwipeDismissToastEnabled(enabled: Boolean) {
        context.dataStore.edit { p ->
            p[Keys.SWIPE_DISMISS_TOAST] = enabled
        }
    }

    suspend fun setBottomBarStyle(style: BottomBarStyle) {
        context.dataStore.edit { p ->
            p[Keys.BOTTOM_BAR_STYLE] = style.name
            p[Keys.TRIANGULAR_BOTTOM_BAR] = (style == BottomBarStyle.TRIANGULAR)
            if (style == BottomBarStyle.SMILE) {
                p[Keys.BOTTOM_BAR_FLOATING] = true
            }
        }
    }

    suspend fun setBottomBarFloating(floating: Boolean) {
        context.dataStore.edit { p ->
            val currentStyle = p[Keys.BOTTOM_BAR_STYLE]?.let(BottomBarStyle::fromName)
                ?: if (p[Keys.TRIANGULAR_BOTTOM_BAR] == true) BottomBarStyle.TRIANGULAR else BottomBarStyle.SMILE
            p[Keys.BOTTOM_BAR_FLOATING] = if (currentStyle == BottomBarStyle.SMILE) true else floating
        }
    }

    suspend fun setTriangularBottomBar(enabled: Boolean) {
        setBottomBarStyle(if (enabled) BottomBarStyle.TRIANGULAR else BottomBarStyle.LINEAR)
    }

    suspend fun setLiquidGlassMagnifier(enabled: Boolean) {
        context.dataStore.edit { p ->
            p[Keys.LIQUID_GLASS_MAGNIFIER] = enabled
        }
    }

    suspend fun setSplashScreenEnabled(enabled: Boolean) {
        context.dataStore.edit { p ->
            p[Keys.SPLASH_SCREEN_ENABLED] = enabled
        }
    }

    suspend fun saveAppFontFamily(family: AppFontFamily) {
        context.dataStore.edit { p ->
            p[Keys.APP_FONT_FAMILY] = family.name
        }
    }

    suspend fun saveAppFontSizePreset(preset: AppFontSizePreset) {
        context.dataStore.edit { p ->
            p[Keys.APP_FONT_SIZE] = preset.name
        }
    }

    suspend fun saveAppFontBold(enabled: Boolean) {
        context.dataStore.edit { p ->
            p[Keys.APP_FONT_BOLD] = enabled
        }
    }

    suspend fun saveCustomCategories(categories: List<String>) {
        val cleaned = categories.map { it.trim() }.filter { it.isNotBlank() && it != "همه" }.distinct()
        context.dataStore.edit { p ->
            if (cleaned.isEmpty()) p.remove(Keys.CUSTOM_CATEGORIES)
            else p[Keys.CUSTOM_CATEGORIES] = cleaned.joinToString("\u001F")
        }
    }

    private fun parseRateState(p: Preferences): RateState = RateState(
        activeRateToman = p[Keys.ACTIVE_RATE] ?: 82_000L,
        source = RateSource.fromName(p[Keys.RATE_SOURCE] ?: RateSource.MANUAL.name),
        tgjuLastRateToman = p[Keys.TGJU_LAST_RATE],
        tgjuHighToman = p[Keys.TGJU_HIGH],
        tgjuLowToman = p[Keys.TGJU_LOW],
        tgjuChangeToman = p[Keys.TGJU_CHANGE],
        tgjuChangePercent = p[Keys.TGJU_CHANGE_PERCENT],
        tgjuUpdatedTime = p[Keys.TGJU_UPDATED_TIME],
        tgjuFetchedAtMillis = p[Keys.TGJU_FETCHED_AT],
        autoFetchOnStart = p[Keys.AUTO_FETCH_ON_START] ?: true
    )

    private fun parseTemplate(p: Preferences): InvoiceTemplate {
        val default = InvoiceTemplate()
        return InvoiceTemplate(
            businessName = p[Keys.BUSINESS_NAME] ?: default.businessName,
            showBusinessName = p[Keys.SHOW_BUSINESS_NAME] ?: default.showBusinessName,
            showBusinessLogo = p[Keys.SHOW_BUSINESS_LOGO] ?: default.showBusinessLogo,
            businessLogoPath = p[Keys.BUSINESS_LOGO_PATH] ?: default.businessLogoPath,
            businessSubtitle = p[Keys.BUSINESS_SUBTITLE] ?: default.businessSubtitle,
            businessPhone = p[Keys.BUSINESS_PHONE] ?: default.businessPhone,
            showBusinessPhone = p[Keys.SHOW_BUSINESS_PHONE] ?: default.showBusinessPhone,
            showPhoneIcon = p[Keys.SHOW_PHONE_ICON] ?: default.showPhoneIcon,
            showSmsIcon = p[Keys.SHOW_SMS_ICON] ?: default.showSmsIcon,
            showWhatsappIcon = p[Keys.SHOW_WHATSAPP_ICON] ?: default.showWhatsappIcon,
            showTelegramIcon = p[Keys.SHOW_TELEGRAM_ICON] ?: default.showTelegramIcon,
            showInstagram = p[Keys.SHOW_INSTAGRAM] ?: default.showInstagram,
            instagramHandle = p[Keys.INSTAGRAM_HANDLE] ?: default.instagramHandle,
            businessAddress = p[Keys.BUSINESS_ADDRESS] ?: default.businessAddress,
            economicCode = p[Keys.ECONOMIC_CODE] ?: default.economicCode,
            invoicePrefix = p[Keys.INVOICE_PREFIX] ?: default.invoicePrefix,
            nextInvoiceNumber = p[Keys.NEXT_INVOICE_NUMBER] ?: default.nextInvoiceNumber,
            footerNote = p[Keys.FOOTER_NOTE] ?: default.footerNote,
            defaultPaperSize = PaperSize.fromName(p[Keys.DEFAULT_PAPER_SIZE] ?: default.defaultPaperSize.name),
            accentColorHex = p[Keys.ACCENT_COLOR_HEX] ?: default.accentColorHex,
            headerStyle = HeaderStyle.fromName(p[Keys.HEADER_STYLE] ?: default.headerStyle.name),
            fontScalePreset = FontScalePreset.fromName(p[Keys.FONT_SCALE] ?: default.fontScalePreset.name),
            pdfTheme = PdfTheme.fromName(p[Keys.PDF_THEME] ?: default.pdfTheme.name),
            showUsdPrices = p[Keys.SHOW_USD_PRICES] ?: default.showUsdPrices,
            showUsdRate = p[Keys.SHOW_USD_RATE] ?: default.showUsdRate,
            showDiscountAndTax = p[Keys.SHOW_DISCOUNT_TAX] ?: default.showDiscountAndTax,
            showItemDescriptions = p[Keys.SHOW_DESCRIPTIONS] ?: default.showItemDescriptions,
            showSignatureBox = p[Keys.SHOW_SIGNATURE] ?: default.showSignatureBox,
            showTableBorders = p[Keys.SHOW_BORDERS] ?: default.showTableBorders,
            usePersianDigits = p[Keys.USE_PERSIAN_DIGITS] ?: default.usePersianDigits,
            defaultTaxPercent = p[Keys.DEFAULT_TAX_PERCENT] ?: default.defaultTaxPercent,
            roundingMode = RoundingMode.fromName(p[Keys.ROUNDING_MODE] ?: default.roundingMode.name)
        )
    }

    suspend fun readStartupSnapshot(): StartupSnapshot {
        val p = context.dataStore.data.first()
        val savePass = p[Keys.WEBDAV_SAVE_PASSWORD] ?: false
        return StartupSnapshot(
            themeMode = AppThemeMode.fromName(p[Keys.APP_THEME_MODE] ?: AppThemeMode.REACT.name),
            accentPreset = AppAccentPreset.fromName(p[Keys.APP_ACCENT_PRESET]) ?: AppAccentPreset.YOUTUBE_RED,
            githubRepoUrl = p[Keys.GITHUB_REPO_URL]?.takeIf { it.isNotBlank() }
                ?: com.example.data.backup.AppBackupManager.DEFAULT_GITHUB_REPO,
            rateState = parseRateState(p),
            template = parseTemplate(p),
            webDavUrl = p[Keys.WEBDAV_URL] ?: "",
            webDavUsername = p[Keys.WEBDAV_USERNAME] ?: "",
            saveWebDavPassword = savePass,
            webDavPassword = if (savePass) p[Keys.WEBDAV_PASSWORD] ?: "" else "",
            donateUrl = p[Keys.DONATE_URL]?.takeIf { it.isNotBlank() }
                ?: com.example.data.cloud.CloudAccountUiState.DEFAULT_DONATE_URL,
            splashScreenEnabled = p[Keys.SPLASH_SCREEN_ENABLED] ?: true
        )
    }

    val rateStateFlow: Flow<RateState> = context.dataStore.data.map(::parseRateState)

    val templateFlow: Flow<InvoiceTemplate> = context.dataStore.data.map(::parseTemplate)

    suspend fun saveManualRate(rateToman: Long) {
        context.dataStore.edit { p ->
            p[Keys.ACTIVE_RATE] = rateToman.coerceAtLeast(1L)
            p[Keys.RATE_SOURCE] = RateSource.MANUAL.name
        }
    }

    suspend fun switchToTgjuRateIfAvailable() {
        context.dataStore.edit { p ->
            val lastTgju = p[Keys.TGJU_LAST_RATE]
            if (lastTgju != null && lastTgju > 0L) {
                p[Keys.ACTIVE_RATE] = lastTgju
                p[Keys.RATE_SOURCE] = RateSource.TGJU.name
            }
        }
    }

    suspend fun saveTgjuRate(
        rateToman: Long,
        highToman: Long?,
        lowToman: Long?,
        changeToman: Long?,
        changePercent: String?,
        updatedTime: String?
    ) {
        context.dataStore.edit { p ->
            p[Keys.ACTIVE_RATE] = rateToman
            p[Keys.RATE_SOURCE] = RateSource.TGJU.name
            p[Keys.TGJU_LAST_RATE] = rateToman
            highToman?.let { p[Keys.TGJU_HIGH] = it } ?: p.remove(Keys.TGJU_HIGH)
            lowToman?.let { p[Keys.TGJU_LOW] = it } ?: p.remove(Keys.TGJU_LOW)
            changeToman?.let { p[Keys.TGJU_CHANGE] = it } ?: p.remove(Keys.TGJU_CHANGE)
            changePercent?.let { p[Keys.TGJU_CHANGE_PERCENT] = it } ?: p.remove(Keys.TGJU_CHANGE_PERCENT)
            updatedTime?.let { p[Keys.TGJU_UPDATED_TIME] = it } ?: p.remove(Keys.TGJU_UPDATED_TIME)
            p[Keys.TGJU_FETCHED_AT] = System.currentTimeMillis()
        }
    }

    suspend fun setAutoFetchOnStart(enabled: Boolean) {
        context.dataStore.edit { p ->
            p[Keys.AUTO_FETCH_ON_START] = enabled
        }
    }

    suspend fun saveTemplate(template: InvoiceTemplate) {
        context.dataStore.edit { p ->
            p[Keys.BUSINESS_NAME] = template.businessName
            p[Keys.SHOW_BUSINESS_NAME] = template.showBusinessName
            p[Keys.SHOW_BUSINESS_LOGO] = template.showBusinessLogo
            p[Keys.BUSINESS_LOGO_PATH] = template.businessLogoPath
            p[Keys.BUSINESS_SUBTITLE] = template.businessSubtitle
            p[Keys.BUSINESS_PHONE] = template.businessPhone
            p[Keys.SHOW_BUSINESS_PHONE] = template.showBusinessPhone
            p[Keys.SHOW_PHONE_ICON] = template.showPhoneIcon
            p[Keys.SHOW_SMS_ICON] = template.showSmsIcon
            p[Keys.SHOW_WHATSAPP_ICON] = template.showWhatsappIcon
            p[Keys.SHOW_TELEGRAM_ICON] = template.showTelegramIcon
            p[Keys.SHOW_INSTAGRAM] = template.showInstagram
            p[Keys.INSTAGRAM_HANDLE] = template.instagramHandle
            p[Keys.BUSINESS_ADDRESS] = template.businessAddress
            p[Keys.ECONOMIC_CODE] = template.economicCode
            p[Keys.INVOICE_PREFIX] = template.invoicePrefix
            p[Keys.NEXT_INVOICE_NUMBER] = template.nextInvoiceNumber.coerceAtLeast(1)
            p[Keys.FOOTER_NOTE] = template.footerNote
            p[Keys.DEFAULT_PAPER_SIZE] = template.defaultPaperSize.name
            p[Keys.ACCENT_COLOR_HEX] = template.accentColorHex
            p[Keys.HEADER_STYLE] = template.headerStyle.name
            p[Keys.FONT_SCALE] = template.fontScalePreset.name
            p[Keys.PDF_THEME] = template.pdfTheme.name
            p[Keys.SHOW_USD_PRICES] = template.showUsdPrices
            p[Keys.SHOW_USD_RATE] = template.showUsdRate
            p[Keys.SHOW_DISCOUNT_TAX] = template.showDiscountAndTax
            p[Keys.SHOW_DESCRIPTIONS] = template.showItemDescriptions
            p[Keys.SHOW_SIGNATURE] = template.showSignatureBox
            p[Keys.SHOW_BORDERS] = template.showTableBorders
            p[Keys.USE_PERSIAN_DIGITS] = template.usePersianDigits
            p[Keys.DEFAULT_TAX_PERCENT] = template.defaultTaxPercent
            p[Keys.ROUNDING_MODE] = template.roundingMode.name
        }
    }

    suspend fun incrementInvoiceNumber() {
        context.dataStore.edit { p ->
            val current = p[Keys.NEXT_INVOICE_NUMBER] ?: 1001
            p[Keys.NEXT_INVOICE_NUMBER] = current + 1
        }
    }
}
