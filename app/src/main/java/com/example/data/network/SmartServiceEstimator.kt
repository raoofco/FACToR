package com.example.data.network

import android.util.Log
import com.example.util.Formatters
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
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

data class OnlineCategoryResult(
    val category: String,
    val unit: String
)

sealed interface OnlineSuggestionOutcome {
    data class Success(val result: OnlineCategoryResult) : OnlineSuggestionOutcome
    data class OfflineOrError(val message: String) : OnlineSuggestionOutcome
}

/**
 * Purely online smart service classifier & web average price estimator:
 * - Zero offline hardcoded category or benchmark databases.
 * - Uses Firebase AI Logic (gemini-3.5-flash-lite with ThinkingLevel.MINIMAL) for fast,
 *   structured JSON Persian category & unit suggestion.
 * - Uses public Iranian web search snippets for live Toman price averages when reachable.
 */
class SmartServiceEstimator(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(9, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()
) {
    private val suggestionSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "category" to Schema.string(
                    description = "Concise Persian business category for the product or service, e.g. خدمات سالن زیبایی"
                ),
                "unit" to Schema.string(
                    description = "Short Persian billing unit, e.g. جلسه، عدد، متر، ساعت، پروژه، مورد"
                )
            )
        )
    }

    private val categoryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = suggestionSchema
                maxOutputTokens = 1024
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    suspend fun suggestCategoryAndUnitOnline(
        serviceName: String,
        existingCategories: List<String> = emptyList()
    ): OnlineSuggestionOutcome {
        val cleanName = serviceName.trim()
        if (cleanName.length < 2) {
            return OnlineSuggestionOutcome.OfflineOrError("نام آیتم کوتاه است")
        }

        val hintBlock = if (existingCategories.isNotEmpty()) {
            "دسته‌بندی‌های فعلی کاربر (فقط در صورت تطابق دقیق از آن‌ها استفاده کن وگرنه یک دسته فارسی جدید و دقیق بساز): " +
                existingCategories.take(30).joinToString("، ")
        } else {
            ""
        }

        val prompt = """
            یک دستیار طبقه‌بندی کالا و خدمات برای فاکتورنویسی فارسی هستی.
            نام آیتم: «$cleanName»
            $hintBlock
            یک نام دسته‌بندی فارسی کوتاه، دقیق و طبیعی (۲ تا ۴ کلمه، مثلاً برای «کاشت ناخن» بنویس «خدمات سالن زیبایی»، برای «نصب ویندوز» بنویس «خدمات کامپیوتر و نرم‌افزار») و یک واحد شمارش کوتاه فارسی (مثل جلسه، عدد، متر، ساعت، پروژه، مورد) برگردان.
        """.trimIndent()

        return try {
            val rawJson = withTimeout(ONLINE_TIMEOUT_MS) {
                val buffer = StringBuilder()
                categoryModel.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
            if (rawJson.isBlank()) {
                return OnlineSuggestionOutcome.OfflineOrError(OFFLINE_CATEGORY_MSG)
            }
            val parsed = JSONObject(rawJson)
            val category = parsed.optString("category").trim()
            val unit = parsed.optString("unit").trim().ifBlank { "مورد" }
            if (category.isBlank()) {
                OnlineSuggestionOutcome.OfflineOrError(OFFLINE_CATEGORY_MSG)
            } else {
                OnlineSuggestionOutcome.Success(OnlineCategoryResult(category = category, unit = unit))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Online category lookup timed out", e)
            OnlineSuggestionOutcome.OfflineOrError(OFFLINE_CATEGORY_MSG)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Online category lookup failed", e)
            OnlineSuggestionOutcome.OfflineOrError(OFFLINE_CATEGORY_MSG)
        }
    }

    /**
     * Searches public Iranian web snippets via DuckDuckGo HTML endpoint for Toman pricing
     * and averages valid price figures after trimming extreme outliers.
     * Returns null when offline or when no clear web prices are found.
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
            return@withContext null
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

        if (webPrices.isEmpty()) return@withContext null

        val sorted = webPrices.sorted()
        val trimmed = if (sorted.size >= 5) {
            sorted.subList(1, sorted.size - 1)
        } else sorted
        val avg = trimmed.average().toLong()
        PriceSuggestion(
            usdPrice = roundUsdHalf(avg.toDouble() / activeRateToman.toDouble()),
            avgToman = avg,
            minToman = trimmed.first(),
            maxToman = trimmed.last(),
            sampleCount = trimmed.size,
            sourceLabel = "میانگین ${Formatters.formatNumber(trimmed.size, false)} نتیجه واقعی وب ایران",
            fromWeb = true
        )
    }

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

        val millionRegex = Regex("""(\d+(?:[.,٫]\d{1,2})?)\s*میلیون\s*(?:تا\s*\d+(?:[.,٫]\d{1,2})?\s*میلیون\s*)?تومان""")
        millionRegex.findAll(text).forEach { m ->
            val raw = m.groupValues[1].replace('٫', '.').replace(',', '.')
            raw.toDoubleOrNull()?.let { v ->
                val toman = (v * 1_000_000.0).toLong()
                if (toman in 25_000L..120_000_000L) results.add(toman)
            }
        }

        val thousandRegex = Regex("""(\d{2,4})\s*هزار\s*تومان""")
        thousandRegex.findAll(text).forEach { m ->
            m.groupValues[1].toLongOrNull()?.let { v ->
                val toman = v * 1_000L
                if (toman in 25_000L..100_000_000L) results.add(toman)
            }
        }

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

    companion object {
        private const val TAG = "SmartServiceEstimator"
        private const val ONLINE_TIMEOUT_MS = 20_000L
        const val OFFLINE_CATEGORY_MSG = "اتصال اینترنت برقرار نیست؛ دسته‌بندی آنلاین دریافت نشد."
    }
}
