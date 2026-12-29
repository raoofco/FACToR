package com.example.data.backup

import com.example.data.model.AppThemeMode
import com.example.data.model.FontScalePreset
import com.example.data.model.HeaderStyle
import com.example.data.model.InvoiceTemplate
import com.example.data.model.PaperSize
import com.example.data.model.PdfTheme
import com.example.data.model.RateSource
import com.example.data.model.RateState
import com.example.data.model.RoundingMode
import com.example.data.model.ServiceEntity
import org.json.JSONArray
import org.json.JSONObject

data class ParsedBackup(
    val themeMode: AppThemeMode,
    val githubRepoUrl: String,
    val activeRateToman: Long,
    val rateSource: RateSource,
    val autoFetchOnStart: Boolean,
    val template: InvoiceTemplate,
    val services: List<ServiceEntity>
)

/**
 * Full JSON backup/restore serializer for categories, services, all template options,
 * app theme mode, active USD rate preferences, and GitHub update repo link.
 * Uses Android's built-in org.json so APK stays lightweight.
 */
object AppBackupManager {

    private const val SCHEMA_VERSION = 1

    fun exportJson(
        services: List<ServiceEntity>,
        template: InvoiceTemplate,
        themeMode: AppThemeMode,
        rateState: RateState,
        githubRepoUrl: String
    ): String {
        val root = JSONObject().apply {
            put("app", "FACToR")
            put("schemaVersion", SCHEMA_VERSION)
            put("exportedAtMillis", System.currentTimeMillis())
            put("appThemeMode", themeMode.name)
            put("githubRepoUrl", githubRepoUrl)

            put("rateSettings", JSONObject().apply {
                put("activeRateToman", rateState.activeRateToman)
                put("source", rateState.source.name)
                put("autoFetchOnStart", rateState.autoFetchOnStart)
            })

            put("template", JSONObject().apply {
                put("businessName", template.businessName)
                put("showBusinessName", template.showBusinessName)
                put("businessSubtitle", template.businessSubtitle)
                put("businessPhone", template.businessPhone)
                put("showBusinessPhone", template.showBusinessPhone)
                put("showPhoneIcon", template.showPhoneIcon)
                put("showSmsIcon", template.showSmsIcon)
                put("showWhatsappIcon", template.showWhatsappIcon)
                put("showTelegramIcon", template.showTelegramIcon)
                put("showInstagram", template.showInstagram)
                put("instagramHandle", template.instagramHandle)
                put("businessAddress", template.businessAddress)
                put("economicCode", template.economicCode)
                put("invoicePrefix", template.invoicePrefix)
                put("nextInvoiceNumber", template.nextInvoiceNumber)
                put("footerNote", template.footerNote)
                put("defaultPaperSize", template.defaultPaperSize.name)
                put("accentColorHex", template.accentColorHex)
                put("headerStyle", template.headerStyle.name)
                put("fontScalePreset", template.fontScalePreset.name)
                put("pdfTheme", template.pdfTheme.name)
                put("showUsdPrices", template.showUsdPrices)
                put("showUsdRate", template.showUsdRate)
                put("showDiscountAndTax", template.showDiscountAndTax)
                put("showItemDescriptions", template.showItemDescriptions)
                put("showSignatureBox", template.showSignatureBox)
                put("showTableBorders", template.showTableBorders)
                put("usePersianDigits", template.usePersianDigits)
                put("defaultTaxPercent", template.defaultTaxPercent)
                put("roundingMode", template.roundingMode.name)
            })

            val categoriesArr = JSONArray()
            services.map { it.category }.filter { it.isNotBlank() }.distinct().forEach {
                categoriesArr.put(it)
            }
            put("categories", categoriesArr)

            val servicesArr = JSONArray()
            services.forEach { s ->
                servicesArr.put(JSONObject().apply {
                    put("name", s.name)
                    put("usdPrice", s.usdPrice)
                    put("costUsdPrice", s.costUsdPrice)
                    put("unit", s.unit)
                    put("category", s.category)
                    put("description", s.description)
                    put("barcode", s.barcode)
                    put("isStarred", s.isStarred)
                    put("invoiceAddCount", s.invoiceAddCount)
                    put("sortOrder", s.sortOrder)
                })
            }
            put("services", servicesArr)
        }
        return root.toString(2)
    }

    fun importJson(rawJson: String): ParsedBackup? {
        return try {
            val root = JSONObject(rawJson)
            val themeMode = AppThemeMode.fromName(
                root.optString("appThemeMode", AppThemeMode.REACT.name)
            )
            val githubRepoUrl = root.optString("githubRepoUrl", DEFAULT_GITHUB_REPO)
                .ifBlank { DEFAULT_GITHUB_REPO }

            val rateObj = root.optJSONObject("rateSettings")
            val activeRate = rateObj?.optLong("activeRateToman", 82_000L)?.coerceAtLeast(1L) ?: 82_000L
            val rateSource = RateSource.fromName(
                rateObj?.optString("source", RateSource.MANUAL.name) ?: RateSource.MANUAL.name
            )
            val autoFetch = rateObj?.optBoolean("autoFetchOnStart", true) ?: true

            val defaults = InvoiceTemplate()
            val tObj = root.optJSONObject("template")
            val template = if (tObj != null) {
                InvoiceTemplate(
                    businessName = tObj.optString("businessName", defaults.businessName),
                    showBusinessName = tObj.optBoolean("showBusinessName", defaults.showBusinessName),
                    businessSubtitle = tObj.optString("businessSubtitle", defaults.businessSubtitle),
                    businessPhone = tObj.optString("businessPhone", defaults.businessPhone),
                    showBusinessPhone = tObj.optBoolean("showBusinessPhone", defaults.showBusinessPhone),
                    showPhoneIcon = tObj.optBoolean("showPhoneIcon", defaults.showPhoneIcon),
                    showSmsIcon = tObj.optBoolean("showSmsIcon", defaults.showSmsIcon),
                    showWhatsappIcon = tObj.optBoolean("showWhatsappIcon", defaults.showWhatsappIcon),
                    showTelegramIcon = tObj.optBoolean("showTelegramIcon", defaults.showTelegramIcon),
                    showInstagram = tObj.optBoolean("showInstagram", defaults.showInstagram),
                    instagramHandle = tObj.optString("instagramHandle", defaults.instagramHandle),
                    businessAddress = tObj.optString("businessAddress", defaults.businessAddress),
                    economicCode = tObj.optString("economicCode", defaults.economicCode),
                    invoicePrefix = tObj.optString("invoicePrefix", defaults.invoicePrefix),
                    nextInvoiceNumber = tObj.optInt("nextInvoiceNumber", defaults.nextInvoiceNumber).coerceAtLeast(1),
                    footerNote = tObj.optString("footerNote", defaults.footerNote),
                    defaultPaperSize = PaperSize.fromName(tObj.optString("defaultPaperSize", defaults.defaultPaperSize.name)),
                    accentColorHex = tObj.optLong("accentColorHex", defaults.accentColorHex),
                    headerStyle = HeaderStyle.fromName(tObj.optString("headerStyle", defaults.headerStyle.name)),
                    fontScalePreset = FontScalePreset.fromName(tObj.optString("fontScalePreset", defaults.fontScalePreset.name)),
                    pdfTheme = PdfTheme.fromName(tObj.optString("pdfTheme", defaults.pdfTheme.name)),
                    showUsdPrices = tObj.optBoolean("showUsdPrices", defaults.showUsdPrices),
                    showUsdRate = tObj.optBoolean("showUsdRate", defaults.showUsdRate),
                    showDiscountAndTax = tObj.optBoolean("showDiscountAndTax", defaults.showDiscountAndTax),
                    showItemDescriptions = tObj.optBoolean("showItemDescriptions", defaults.showItemDescriptions),
                    showSignatureBox = tObj.optBoolean("showSignatureBox", defaults.showSignatureBox),
                    showTableBorders = tObj.optBoolean("showTableBorders", defaults.showTableBorders),
                    usePersianDigits = tObj.optBoolean("usePersianDigits", defaults.usePersianDigits),
                    defaultTaxPercent = tObj.optDouble("defaultTaxPercent", defaults.defaultTaxPercent).coerceIn(0.0, 100.0),
                    roundingMode = RoundingMode.fromName(tObj.optString("roundingMode", defaults.roundingMode.name))
                )
            } else defaults

            val servicesArr = root.optJSONArray("services")
            val services = buildList {
                if (servicesArr != null) {
                    for (i in 0 until servicesArr.length()) {
                        val obj = servicesArr.optJSONObject(i) ?: continue
                        val name = obj.optString("name").trim()
                        val price = obj.optDouble("usdPrice", 0.0)
                        if (name.isBlank() || price <= 0.0 || price.isNaN()) continue
                        add(
                            ServiceEntity(
                                id = 0L,
                                name = name,
                                usdPrice = price,
                                unit = obj.optString("unit", "عدد").ifBlank { "عدد" },
                                category = obj.optString("category", "عمومی").ifBlank { "عمومی" },
                                description = obj.optString("description", ""),
                                barcode = obj.optString("barcode", ""),
                                isStarred = obj.optBoolean("isStarred", false),
                                invoiceAddCount = obj.optInt("invoiceAddCount", 0).coerceAtLeast(0),
                                sortOrder = obj.optInt("sortOrder", i),
                                costUsdPrice = obj.optDouble("costUsdPrice", 0.0).takeIf { !it.isNaN() && it >= 0.0 } ?: 0.0
                            )
                        )
                    }
                }
            }

            ParsedBackup(
                themeMode = themeMode,
                githubRepoUrl = githubRepoUrl,
                activeRateToman = activeRate,
                rateSource = rateSource,
                autoFetchOnStart = autoFetch,
                template = template,
                services = services
            )
        } catch (_: Exception) {
            null
        }
    }

    const val DEFAULT_GITHUB_REPO = "https://github.com/raoofco/FACToR"
}
