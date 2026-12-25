package com.example

import com.example.data.model.RoundingMode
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
    fun starterServices_coversAllFourRequestedCategories() {
        val items = com.example.data.local.AppDatabase.starterServices()
        val categories = items.map { it.category }.toSet()
        assertEquals(
            setOf("کامپیوتر و نرم‌افزار", "برقکاری ساختمان", "طراحی و نصب نئون", "خدمات استودیویی"),
            categories
        )
        org.junit.Assert.assertTrue(items.size >= 20)
        org.junit.Assert.assertTrue(items.all { it.usdPrice > 0.0 && it.name.isNotBlank() && it.unit.isNotBlank() })
    }

    @Test
    fun appThemes_defineThreeDistinctPalettesWithExactBinancePrimary() {
        val binance = com.example.ui.theme.paletteForMode(com.example.data.model.AppThemeMode.BINANCE)
        val glass = com.example.ui.theme.paletteForMode(com.example.data.model.AppThemeMode.IPHONE_GLASS)
        val flclash = com.example.ui.theme.paletteForMode(com.example.data.model.AppThemeMode.FLCLASH)

        assertEquals(androidx.compose.ui.graphics.Color(0xFFFCD535), binance.primary)
        assertEquals(androidx.compose.ui.graphics.Color(0xFF181A20), binance.background)
        assertEquals(androidx.compose.ui.graphics.Color(0xFF1E2329), binance.surface)
        org.junit.Assert.assertTrue(glass.isGlass && glass.showAmbientOrbs)
        org.junit.Assert.assertFalse(binance.showAmbientOrbs)
        org.junit.Assert.assertFalse(flclash.showAmbientOrbs)
        org.junit.Assert.assertEquals(
            3,
            setOf(binance.primary, glass.primary, flclash.primary).size
        )
    }
}

