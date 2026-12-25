package com.example.data.network

import com.example.util.Formatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import kotlin.math.round

data class PriceSuggestion(
    val usdPrice: Double,
    val avgToman: Long,
    val minToman: Long,
    val maxToman: Long,
    val sampleCount: Int,
    val sourceLabel: String,
    val fromWeb: Boolean
)

/**
 * Smart on-device Persian/English category & unit classifier plus live Iranian web average
 * price estimator (via public DuckDuckGo HTML search snippets, with honest fallback to local
 * 1404/1405 Iranian market benchmarks when offline or when snippets contain no clear prices).
 */
class SmartServiceEstimator(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(9, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()
) {

    fun predictCategory(serviceName: String): String {
        val text = serviceName.lowercase().trim()
        if (text.isBlank()) return "عمومی"

        val scores = linkedMapOf(
            "کامپیوتر و نرم‌افزار" to scoreKeywords(
                text,
                listOf(
                    "ویندوز", "windows", "نرم افزار", "نرم‌افزار", "درایور", "آفیس", "office",
                    "ادوبی", "adobe", "فتوشاپ", "پریمیر", "ویروس", "بدافزار", "کندی", "سیستم",
                    "کامپیوتر", "لپ تاپ", "لپ‌تاپ", "کیس", "اسمبل", "هارد", "ssd", "فلش", "رم",
                    "پارتیشن", "بازیابی", "ریکاور", "شبکه", "مودم", "روتر", "لان", "lan", "wifi",
                    "چاپگر", "پرینتر", "ريموت", "ریموت", "نصب", "بوت", "آنتی ویروس", "لینوکس",
                    "مک", "mac", "برنامه", "کد", "سایت", "وب", "اندروید"
                )
            ),
            "برقکاری ساختمان" to scoreKeywords(
                text,
                listOf(
                    "برق", "سیم", "سیم‌کشی", "سیم کشی", "لوله", "لوله‌گذاری", "کلید", "پریز",
                    "فیوز", "مینیاتور", "محافظ", "لوستر", "چراغ", "هالوژن", "پنل", "سقفی",
                    "ریسه", "نور مخفی", "نورمخفی", "نورپردازی", "تابلو برق", "تابلوبرق",
                    "اتصال", "نوسان", "ارت", "نشتی", "آیفون", "سنسور", "تایمر", "هوشمند",
                    "لمسی", "کابل", "کنتور", "لاین", "پروژکتور", "فاز", "نول", "آمپر", "ساختمان"
                )
            ),
            "طراحی و نصب نئون" to scoreKeywords(
                text,
                listOf(
                    "نئون", "neon", "فلکس", "فلکسی", "پلکسی", "plexi", "لیزر", "برش لیزر",
                    "تابلو", "وکتور", "pvc", "پی وی سی", "اسپیسر", "دیمر", "آداپتور ۱۲",
                    "ترانس ۱۲", "۱۲ ولت", "12v", "ال ای دی نئون", "لایت باکس", "چلنیوم", "لحیم"
                )
            ),
            "خدمات استودیویی" to scoreKeywords(
                text,
                listOf(
                    "استودیو", "studio", "ضبط", "رکورد", "record", "وکال", "vocal", "صدا",
                    "میکس", "mix", "مستر", "master", "تیون", "tune", "اتوتیون", "کاندنسر",
                    "آهنگ", "تنظیم", "بیت", "beat", "ملودی", "درام", "پادکست", "podcast",
                    "نریشن", "گویندگی", "دوبله", "صداگذاری", "فولی", "ساند دیزاین", "سانددیزاین",
                    "افکت", "نویز", "اکو", "دی اس", "ترمیم صوت", "فایل صوتی", "موزیک", "موسیقی",
                    "ترک", "سنک"
                )
            )
        )

        val best = scores.maxByOrNull { it.value }
        return if (best != null && best.value > 0) best.key else "عمومی"
    }

    fun predictUnit(serviceName: String): String {
        val t = serviceName.lowercase().trim()
        return when {
            listOf("ساعت", "ضبط", "رکورد", "ریموت", "پشتیبانی", "مشاوره").any { t.contains(it) } -> "ساعت"
            listOf("متر", "سیم‌کشی", "سیم کشی", "ریسه", "فلکس", "پلکسی", "لیزر").any { t.contains(it) } -> "متر"
            listOf("ترک", "وکال", "میکس", "مستر", "کوک").any { t.contains(it) } -> "ترک"
            listOf("پادکست", "نریشن").any { t.contains(it) } -> "۵ دقیقه"
            listOf("کلید", "پریز", "فیوز", "آیفون", "سنسور", "لوستر", "چراغ").any { t.contains(it) } -> "عدد"
            listOf("هالوژن", "پنل").any { t.contains(it) } -> "نقطه"
            listOf("تابلو", "نصب تابلو").any { t.contains(it) } -> "تابلو"
            listOf("ویندوز", "لپ تاپ", "کیس", "اسمبل", "سیستم", "کامپیوتر").any { t.contains(it) } -> "دستگاه"
            listOf("طراحی", "وکتور").any { t.contains(it) } -> "طرح"
            listOf("پکیج", "آفیس", "نرم‌افزار").any { t.contains(it) } -> "پکیج"
            listOf("تنظیم", "آهنگ", "بیت", "شبکه", "صداگذاری").any { t.contains(it) } -> "پروژه"
            listOf("نویز", "ترمیم", "فایل").any { t.contains(it) } -> "فایل"
            else -> "مورد"
        }
    }

    private fun scoreKeywords(text: String, keywords: List<String>): Int {
        var score = 0
        for (kw in keywords) {
            if (text.contains(kw)) {
                score += if (kw.length >= 5) 3 else 2
            }
        }
        return score
    }

    /**
     * Local Iranian 1404/1405 market benchmark midpoint table (Toman),
     * used as an honest offline fallback when web search cannot reach snippets.
     */
    fun lookupLocalBenchmark(serviceName: String, activeRateToman: Long): PriceSuggestion? {
        val t = serviceName.lowercase().trim()
        if (t.length < 2 || activeRateToman <= 0L) return null
        val match = LOCAL_BENCHMARKS.firstOrNull { entry ->
            entry.keywords.any { t.contains(it) }
        } ?: return null
        val mid = (match.minToman + match.maxToman) / 2L
        return PriceSuggestion(
            usdPrice = roundUsdHalf(mid.toDouble() / activeRateToman.toDouble()),
            avgToman = mid,
            minToman = match.minToman,
            maxToman = match.maxToman,
            sampleCount = 1,
            sourceLabel = "برآورد نرخ بازار ایران (${match.label})",
            fromWeb = false
        )
    }

    /**
     * Searches public Iranian web snippets via DuckDuckGo HTML endpoint for Toman pricing
     * and averages valid price figures after trimming extreme outliers.
     */
    suspend fun searchIranianWebAveragePrice(
        serviceName: String,
        activeRateToman: Long
    ): PriceSuggestion? = withContext(Dispatchers.IO) {
        val cleanName = serviceName.trim()
        if (cleanName.length < 2 || activeRateToman <= 0L) return@withContext null

        val query = "قیمت $cleanName تومان"
        val encoded = try {
            URLEncoder.encode(query, "UTF-8")
        } catch (_: Exception) {
            return@withContext lookupLocalBenchmark(cleanName, activeRateToman)
        }

        val url = "https://html.duckduckgo.com/html/?q=$encoded"
        val request = Request.Builder()
            .url(url)
            .header(
                "User-Agent",
                "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
            )
            .header("Accept-Language", "fa-IR,fa;q=0.9,en-US;q=0.6")
            .build()

        val webPrices = try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) emptyList()
                else {
                    val html = response.body?.string().orEmpty()
                    extractTomanPrices(html)
                }
            }
        } catch (_: Exception) {
            emptyList()
        }

        if (webPrices.isNotEmpty()) {
            val sorted = webPrices.sorted()
            val trimmed = if (sorted.size >= 5) {
                sorted.subList(1, sorted.size - 1)
            } else sorted
            val avg = trimmed.average().toLong()
            return@withContext PriceSuggestion(
                usdPrice = roundUsdHalf(avg.toDouble() / activeRateToman.toDouble()),
                avgToman = avg,
                minToman = trimmed.first(),
                maxToman = trimmed.last(),
                sampleCount = trimmed.size,
                sourceLabel = "میانگین ${Formatters.formatNumber(trimmed.size, false)} نتیجه واقعی وب ایران",
                fromWeb = true
            )
        }

        lookupLocalBenchmark(cleanName, activeRateToman)
    }

    /**
     * Extracts realistic Toman service prices from raw HTML or plain-text snippets.
     * Supports Persian/Arabic digits, thousands separators, and "میلیون / هزار تومان" wording.
     */
    fun extractTomanPrices(rawHtml: String): List<Long> {
        val text = rawHtml
            .replace(Regex("<script[^>]*>[\\s\\S]*?</script>", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("<style[^>]*>[\\s\\S]*?</style>", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("<[^>]+>"), " ")
            .replace("&nbsp;", " ")
            .replace("&#160;", " ")
            .replace("&zwnj;", " ")
            .replace("‌", " ")
            .let { Formatters.toLatinDigits(it) }

        val results = mutableListOf<Long>()

        // Pattern 1: "2.5 میلیون تومان" or "1,5 میلیون تومان"
        val millionRegex = Regex("""(\d+(?:[.,٫]\d{1,2})?)\s*میلیون\s*(?:تا\s*\d+(?:[.,٫]\d{1,2})?\s*میلیون\s*)?تومان""")
        millionRegex.findAll(text).forEach { m ->
            val raw = m.groupValues[1].replace('٫', '.').replace(',', '.')
            raw.toDoubleOrNull()?.let { v ->
                val toman = (v * 1_000_000.0).toLong()
                if (toman in 25_000L..120_000_000L) results.add(toman)
            }
        }

        // Pattern 2: "850 هزار تومان"
        val thousandRegex = Regex("""(\d{2,4})\s*هزار\s*تومان""")
        thousandRegex.findAll(text).forEach { m ->
            m.groupValues[1].toLongOrNull()?.let { v ->
                val toman = v * 1_000L
                if (toman in 25_000L..100_000_000L) results.add(toman)
            }
        }

        // Pattern 3: explicit formatted Toman amounts like "850,000 تومان" or "1,250,000 تومان"
        val exactRegex = Regex("""(\d{1,3}(?:[.,،]\d{3}){1,3})\s*تومان""")
        exactRegex.findAll(text).forEach { m ->
            val digits = m.groupValues[1].filter { it.isDigit() }
            digits.toLongOrNull()?.let { toman ->
                if (toman in 25_000L..120_000_000L) results.add(toman)
            }
        }

        return results.distinct().take(24)
    }

    private fun roundUsdHalf(usd: Double): Double {
        if (usd <= 0.1) return 0.5
        return (round(usd * 2.0) / 2.0).coerceAtLeast(0.5)
    }

    private data class MarketBenchmark(
        val label: String,
        val keywords: List<String>,
        val minToman: Long,
        val maxToman: Long
    )

    companion object {
        private val LOCAL_BENCHMARKS = listOf(
            MarketBenchmark("نصب ویندوز", listOf("ویندوز"), 600_000L, 1_100_000L),
            MarketBenchmark("پکیج نرم‌افزاری", listOf("پکیج", "آفیس", "ادوبی", "فتوشاپ"), 600_000L, 1_000_000L),
            MarketBenchmark("پارتیشن‌بندی", listOf("پارتیشن"), 300_000L, 700_000L),
            MarketBenchmark("ویروس‌یابی و بهینه‌سازی", listOf("ویروس", "کندی", "بهینه‌سازی", "بهینه سازی"), 500_000L, 1_000_000L),
            MarketBenchmark("اسمبل کامپیوتر", listOf("اسمبل", "کیس"), 500_000L, 2_000_000L),
            MarketBenchmark("بازیابی اطلاعات", listOf("بازیابی", "ریکاور", "هارد", "فلش"), 1_500_000L, 2_800_000L),
            MarketBenchmark("پیکربندی شبکه", listOf("شبکه", "مودم", "روتر"), 700_000L, 1_500_000L),
            MarketBenchmark("کلید و پریز هوشمند", listOf("هوشمند", "لمسی"), 300_000L, 450_000L),
            MarketBenchmark("کلید و پریز", listOf("کلید", "پریز", "فیوز", "مینیاتور"), 100_000L, 150_000L),
            MarketBenchmark("هالوژن / پنل", listOf("هالوژن", "پنل"), 120_000L, 190_000L),
            MarketBenchmark("ریسه نور مخفی", listOf("ریسه", "نور مخفی", "نورمخفی"), 50_000L, 75_000L),
            MarketBenchmark("لوستر", listOf("لوستر"), 450_000L, 1_000_000L),
            MarketBenchmark("تابلو برق", listOf("تابلو برق", "تابلوبرق"), 2_200_000L, 4_500_000L),
            MarketBenchmark("سیم‌کشی ساختمان", listOf("سیم‌کشی", "سیم کشی", "لوله‌گذاری"), 700_000L, 1_000_000L),
            MarketBenchmark("آیفون تصویری", listOf("آیفون"), 800_000L, 1_800_000L),
            MarketBenchmark("نئون PVC اقتصادی", listOf("نئون", "pvc", "اقتصادی"), 890_000L, 1_150_000L),
            MarketBenchmark("نئون پلکسی", listOf("نئون", "پلکسی", "فلکس"), 1_300_000L, 2_800_000L),
            MarketBenchmark("طراحی وکتور نئون", listOf("وکتور", "طراحی نئون"), 350_000L, 650_000L),
            MarketBenchmark("آداپتور ۱۲ ولت", listOf("آداپتور", "ترانس"), 450_000L, 900_000L),
            MarketBenchmark("ضبط استودیو", listOf("ضبط", "رکورد"), 1_000_000L, 2_500_000L),
            MarketBenchmark("ادیت و کوک وکال", listOf("وکال", "تیون", "کوک"), 1_000_000L, 3_000_000L),
            MarketBenchmark("میکس و مستر حرفه‌ای", listOf("حرفه‌ای", "vip", "میکس"), 4_000_000L, 10_000_000L),
            MarketBenchmark("میکس و مستر اقتصادی", listOf("میکس", "مستر"), 2_500_000L, 4_000_000L),
            MarketBenchmark("تنظیم و بیت‌سازی", listOf("تنظیم", "بیت", "آهنگسازی"), 5_000_000L, 15_000_000L),
            MarketBenchmark("پادکست", listOf("پادکست", "نریشن"), 300_000L, 600_000L)
        )
    }
}
