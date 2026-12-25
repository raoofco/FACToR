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
        assertEquals(150L, Formatters.ceilToNoLoss50(110L))
        assertEquals(200L, Formatters.ceilToNoLoss50(160L))
        assertEquals(150L, Formatters.ceilToNoLoss50(150L))
        assertEquals(150_000L, Formatters.ceilToNoLoss50(110_000L))
        assertEquals(200_000L, Formatters.ceilToNoLoss50(160_000L))
        assertEquals(0L, Formatters.ceilToNoLoss50(0L))
    }

    @Test
    fun formatOffBadge_formatsCleanPercent() {
        assertEquals("14% OFF", Formatters.formatOffBadge(14.0))
        assertEquals("20% OFF", Formatters.formatOffBadge(20.02))
        assertEquals("12.5% OFF", Formatters.formatOffBadge(12.5))
    }
}
