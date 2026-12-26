package com.example

import com.example.data.model.RoundingMode
import com.example.data.model.businessPhones
import com.example.data.network.TgjuRateFetcher
import com.example.util.Formatters
import com.example.util.PersianDateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleUnitTest {

    @Test
    fun convertUsdToToman_respectsRoundingModes() {
        val rate = 82_350L
        assertEquals(2_882_250L, Formatters.convertUsdToToman(35.0, rate, RoundingMode.NONE))
        assertEquals(2_882_000L, Formatters.convertUsdToToman(35.0, rate, RoundingMode.THOUSAND))
        assertEquals(2_880_000L, Formatters.convertUsdToToman(35.0, rate, RoundingMode.TEN_THOUSAND))
    }

    @Test
    fun parseNumberInput_handlesPersianAndArabicDigits() {
        assertEquals(82500L, Formatters.parseLong("۸۲,۵۰۰"))
        assertEquals(12.5, Formatters.parseDouble("۱۲٫۵") ?: 0.0, 0.001)
    }

    @Test
    fun gregorianToJalali_convertsKnownDatesCorrectly() {
        assertEquals(Triple(1404, 1, 1), PersianDateUtils.gregorianToJalali(2025, 3, 21))
        assertEquals(Triple(1405, 10, 3), PersianDateUtils.gregorianToJalali(2026, 12, 24))
    }

    @Test
    fun tgjuParser_parsesAjaxJsonRialToToman() {
        val sampleJson = """
            {
              "current": {
                "price_dollar_rl": {
                  "p": "825,000",
                  "h": "831,000",
                  "l": "819,000",
                  "d": "4,500",
                  "dp": "0.55",
                  "dt": "high",
                  "t": "14:22:10"
                }
              }
            }
        """.trimIndent()
        val quote = TgjuRateFetcher().parseAjaxJson(sampleJson)
        assertNotNull(quote)
        assertEquals(82_500L, quote?.rateToman)
        assertEquals(83_100L, quote?.highToman)
        assertEquals(81_900L, quote?.lowToman)
        assertEquals(450L, quote?.changeToman)
        assertEquals("+0.55%", quote?.changePercent)
        assertEquals("14:22:10", quote?.updatedTime)
    }

    @Test
    fun tgjuParser_parsesProfileHtmlFallback() {
        val html = """<span data-col="info.last_trade.PDrCotVal">840,500</span>"""
        val quote = TgjuRateFetcher().parseProfileHtml(html)
        assertNotNull(quote)
        assertEquals(84_050L, quote?.rateToman)
    }

    @Test
    fun ceilToNoLoss50_roundsUpCorrectly() {
        assertEquals(50_000L, Formatters.ceilToNoLoss50(110L))
        assertEquals(50_000L, Formatters.ceilToNoLoss50(50_000L))
        assertEquals(150_000L, Formatters.ceilToNoLoss50(110_000L))
        assertEquals(200_000L, Formatters.ceilToNoLoss50(160_000L))
        assertEquals(0L, Formatters.ceilToNoLoss50(0L))
    }

    @Test
    fun ceilTo10k_roundsUpCorrectly() {
        assertEquals(0L, Formatters.ceilTo10k(0L))
        assertEquals(10_000L, Formatters.ceilTo10k(1L))
        assertEquals(10_000L, Formatters.ceilTo10k(10_000L))
        assertEquals(120_000L, Formatters.ceilTo10k(110_500L))
        assertEquals(250_000L, Formatters.ceilTo10k(249_999L))
    }

    @Test
    fun remainderTo50kCustomerFavor_floorsAbove50kOnly() {
        assertEquals(10_000L, Formatters.remainderTo50kCustomerFavor(110_000L))
        assertEquals(30_000L, Formatters.remainderTo50kCustomerFavor(180_000L))
        assertEquals(0L, Formatters.remainderTo50kCustomerFavor(150_000L))
        assertEquals(0L, Formatters.remainderTo50kCustomerFavor(30_000L))
        assertEquals(0L, Formatters.remainderTo50kCustomerFavor(50_000L))
    }

    @Test
    fun formatOffBadge_formatsCleanPercent() {
        assertEquals("14% OFF", Formatters.formatOffBadge(14.0))
        assertEquals("20% OFF", Formatters.formatOffBadge(20.02))
        assertEquals("12.5% OFF", Formatters.formatOffBadge(12.5))
    }

    @Test
    fun starterServices_isEmptyForPublicRelease() {
        val items = com.example.data.local.AppDatabase.starterServices()
        org.junit.Assert.assertTrue(items.isEmpty())
    }

    @Test
    fun appThemes_defineFiveDistinctPalettesAndMigrateLegacyNames() {
        val binance = com.example.ui.theme.paletteForMode(com.example.data.model.AppThemeMode.BINANCE)
        val softGlass = com.example.ui.theme.paletteForMode(com.example.data.model.AppThemeMode.SOFT_GLASS)
        val flutter = com.example.ui.theme.paletteForMode(com.example.data.model.AppThemeMode.FLUTTER)
        val rust = com.example.ui.theme.paletteForMode(com.example.data.model.AppThemeMode.RUST)
        val react = com.example.ui.theme.paletteForMode(com.example.data.model.AppThemeMode.REACT)

        assertEquals(androidx.compose.ui.graphics.Color(0xFFFCD535), binance.primary)
        assertEquals(androidx.compose.ui.graphics.Color(0xFF181A20), binance.background)
        assertEquals(androidx.compose.ui.graphics.Color(0xFF1E2329), binance.surface)
        org.junit.Assert.assertTrue(softGlass.isGlass && softGlass.showAmbientOrbs)
        org.junit.Assert.assertFalse(binance.showAmbientOrbs)
        org.junit.Assert.assertFalse(flutter.showAmbientOrbs)
        org.junit.Assert.assertFalse(rust.showAmbientOrbs)
        org.junit.Assert.assertFalse(react.showAmbientOrbs)
        assertEquals(com.example.data.model.AppThemeMode.SOFT_GLASS, com.example.data.model.AppThemeMode.fromName("IPHONE_GLASS"))
        assertEquals(com.example.data.model.AppThemeMode.FLUTTER, com.example.data.model.AppThemeMode.fromName("FLCLASH"))
        assertEquals(androidx.compose.ui.graphics.Color(0xFFFCD535), flutter.primary)
        assertEquals(androidx.compose.ui.graphics.Color(0xFFFCD535), react.primary)
        assertEquals(
            5,
            setOf(binance.background, softGlass.background, flutter.background, rust.background, react.background).size
        )
    }

    @Test
    fun smartServiceEstimator_predictsCategoriesAndExtractsTomanPrices() {
        val estimator = com.example.data.network.SmartServiceEstimator()
        assertEquals("کامپیوتر و نرم‌افزار", estimator.predictCategory("نصب ویندوز ۱۱ و درایور"))
        assertEquals("برقکاری ساختمان", estimator.predictCategory("نصب لوستر و کلید هوشمند"))
        assertEquals("طراحی و نصب نئون", estimator.predictCategory("ساخت تابلو نئون فلکسی پلکسی"))
        assertEquals("استودیو و صدا", estimator.predictCategory("ضبط وکال و میکس مستر"))

        val sampleHtml = """
            <div>اجرت نصب ویندوز بین 600,000 تومان تا 1,100,000 تومان است</div>
            <p>همچنین برخی مراکز حدود 900 هزار تومان و پکیج کامل 1.5 میلیون تومان می‌گیرند</p>
        """.trimIndent()
        val prices = estimator.extractTomanPrices(sampleHtml)
        org.junit.Assert.assertTrue(prices.contains(600_000L))
        org.junit.Assert.assertTrue(prices.contains(1_100_000L))
        org.junit.Assert.assertTrue(prices.contains(900_000L))
        org.junit.Assert.assertTrue(prices.contains(1_500_000L))
    }

    @Test
    fun appBackupManager_roundTripsServicesAndSettings() {
        val services = listOf(
            com.example.data.model.ServiceEntity(name = "آیتم ۱", usdPrice = 10.0, unit = "مورد", category = "تست", barcode = "6260123456789"),
            com.example.data.model.ServiceEntity(name = "آیتم ۲", usdPrice = 25.5, unit = "ساعت", category = "تست"),
            com.example.data.model.ServiceEntity(name = "آیتم ۳", usdPrice = 5.0, unit = "عدد", category = "عمومی")
        )
        val tpl = com.example.data.model.InvoiceTemplate(
            businessName = "استودیو تست",
            showUsdRate = true,
            defaultPaperSize = com.example.data.model.PaperSize.A5
        )
        val rate = com.example.data.model.RateState(
            activeRateToman = 85_000L,
            source = com.example.data.model.RateSource.MANUAL,
            autoFetchOnStart = false
        )
        val json = com.example.data.backup.AppBackupManager.exportJson(
            services = services,
            template = tpl,
            themeMode = com.example.data.model.AppThemeMode.REACT,
            rateState = rate,
            githubRepoUrl = "https://github.com/raoofco/FACToR"
        )
        val parsed = com.example.data.backup.AppBackupManager.importJson(json)
        assertNotNull(parsed)
        assertEquals(com.example.data.model.AppThemeMode.REACT, parsed?.themeMode)
        assertEquals("استودیو تست", parsed?.template?.businessName)
        assertEquals(true, parsed?.template?.showUsdRate)
        assertEquals(com.example.data.model.PaperSize.A5, parsed?.template?.defaultPaperSize)
        assertEquals(85_000L, parsed?.activeRateToman)
        assertEquals(false, parsed?.autoFetchOnStart)
        assertEquals(3, parsed?.services?.size)
        assertEquals("6260123456789", parsed?.services?.firstOrNull()?.barcode)
        assertEquals("https://github.com/raoofco/FACToR", parsed?.githubRepoUrl)
    }

    @Test
    fun githubUpdateChecker_parsesSlugAndComparesSemver() {
        val checker = com.example.data.network.GithubUpdateChecker()
        assertEquals("raoofco" to "FACToR", checker.extractOwnerRepo("https://github.com/raoofco/FACToR"))
        assertEquals("raoofco" to "FACToR", checker.extractOwnerRepo("raoofco/FACToR.git"))
        org.junit.Assert.assertTrue(checker.isNewerVersion("v1.2.0", "1.0"))
        org.junit.Assert.assertTrue(checker.isNewerVersion("1.0.1", "1.0"))
        org.junit.Assert.assertFalse(checker.isNewerVersion("v1.0.0", "1.0"))
        org.junit.Assert.assertFalse(checker.isNewerVersion("0.9.9", "1.0"))
    }

    @Test
    fun invoiceExportHelper_mapsSliderParamsAndFormatsFileSize() {
        val (lowQ, lowScale) = com.example.pdf.InvoiceExportHelper.sliderToJpegParams(0f)
        val (midQ, midScale) = com.example.pdf.InvoiceExportHelper.sliderToJpegParams(0.65f)
        val (highQ, highScale) = com.example.pdf.InvoiceExportHelper.sliderToJpegParams(1f)

        org.junit.Assert.assertTrue(lowQ < midQ && midQ < highQ)
        org.junit.Assert.assertTrue(lowScale < 0.7f)
        assertEquals(1f, midScale, 0.001f)
        assertEquals(1f, highScale, 0.001f)

        assertEquals("512 B", com.example.pdf.InvoiceExportHelper.formatFileSize(512L, false))
        assertEquals("200 KB", com.example.pdf.InvoiceExportHelper.formatFileSize(200L * 1024L, false))
        assertEquals("1.50 MB", com.example.pdf.InvoiceExportHelper.formatFileSize((1.5 * 1024 * 1024).toLong(), false))
    }

    @Test
    fun invoiceTemplate_businessPhones_parsesMultipleLinesCleanly() {
        val tpl = com.example.data.model.InvoiceTemplate(businessPhone = " 0912-111-2222 \n\n 021-88001234 \n ")
        assertEquals(listOf("0912-111-2222", "021-88001234"), tpl.businessPhones())
        assertEquals(emptyList<String>(), com.example.data.model.InvoiceTemplate(businessPhone = "  \n ").businessPhones())
    }

    @Test
    fun formatUsdForInput_roundTripsTomanAccurately() {
        val rate = 82_000L
        assertEquals("", com.example.util.Formatters.formatUsdForInput(0.0))
        assertEquals("10", com.example.util.Formatters.formatUsdForInput(820_000.0 / rate))
        val back = com.example.util.Formatters.formatUsdForInput(1_000_000.0 / rate)
        val roundTripped = com.example.util.Formatters.convertUsdToToman(
            back.toDouble(),
            rate,
            com.example.data.model.RoundingMode.THOUSAND
        )
        assertEquals(1_000_000L, roundTripped)
    }
}


