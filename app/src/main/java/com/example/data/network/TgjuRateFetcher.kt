package com.example.data.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class TgjuQuote(
    val rateToman: Long,
    val highToman: Long? = null,
    val lowToman: Long? = null,
    val changeToman: Long? = null,
    val changePercent: String? = null,
    val updatedTime: String? = null
)

sealed interface TgjuResult {
    data class Success(val quote: TgjuQuote) : TgjuResult
    data class Error(val message: String) : TgjuResult
}

/**
 * Fetches live USD/IRR free-market rate from tgju.org endpoints and converts Rials to Tomans (/10).
 * Tries lightweight JSON endpoints first, then falls back to HTML parsing of tgju.org pages.
 */
class TgjuRateFetcher {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val userAgent =
        "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

    suspend fun fetchUsdRate(): TgjuResult = withContext(Dispatchers.IO) {
        val jsonEndpoints = listOf(
            "https://call2.tgju.org/ajax.json",
            "https://call1.tgju.org/ajax.json"
        )

        for (url in jsonEndpoints) {
            try {
                val body = executeGet(url, accept = "application/json,text/plain,*/*")
                if (!body.isNullOrBlank()) {
                    parseAjaxJson(body)?.let { return@withContext TgjuResult.Success(it) }
                }
            } catch (_: Exception) {
                // Fall through to next endpoint
            }
        }

        // Fallback 1: dedicated dollar profile page
        try {
            val html = executeGet("https://www.tgju.org/profile/price_dollar_rl", accept = "text/html,*/*")
            if (!html.isNullOrBlank()) {
                parseProfileHtml(html)?.let { return@withContext TgjuResult.Success(it) }
            }
        } catch (_: Exception) {
            // Fall through
        }

        // Fallback 2: homepage market table
        try {
            val html = executeGet("https://www.tgju.org/", accept = "text/html,*/*")
            if (!html.isNullOrBlank()) {
                parseHomeHtml(html)?.let { return@withContext TgjuResult.Success(it) }
            }
        } catch (_: Exception) {
            // Fall through
        }

        TgjuResult.Error("دریافت نرخ از tgju.org ناموفق بود. اتصال اینترنت را بررسی کنید یا نرخ را دستی وارد نمایید.")
    }

    private fun executeGet(url: String, accept: String): String? {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", userAgent)
            .header("Accept", accept)
            .header("Accept-Language", "fa-IR,fa;q=0.9,en-US;q=0.8,en;q=0.7")
            .header("Cache-Control", "no-cache")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            return response.body?.string()
        }
    }

    internal fun parseAjaxJson(jsonString: String): TgjuQuote? {
        return try {
            val root = JSONObject(jsonString)
            val current = root.optJSONObject("current") ?: return null
            val dollar = current.optJSONObject("price_dollar_rl") ?: return null

            val rateRial = parseRialNumber(dollar.optString("p")) ?: return null
            if (rateRial < 10_000L) return null

            val highRial = parseRialNumber(dollar.optString("h"))
            val lowRial = parseRialNumber(dollar.optString("l"))
            val diffRial = parseRialNumber(dollar.optString("d"))
            val direction = dollar.optString("dt")
            val signedChangeToman = diffRial?.let { rial ->
                val t = rial / 10L
                if (direction.equals("low", ignoreCase = true)) -t else t
            }
            val pctRaw = dollar.optString("dp").takeIf { it.isNotBlank() && it != "0" }
            val pctFormatted = pctRaw?.let {
                if (direction.equals("low", ignoreCase = true)) "-$it%" else "+$it%"
            }
            val timeStr = dollar.optString("t").takeIf { it.isNotBlank() }

            TgjuQuote(
                rateToman = rateRial / 10L,
                highToman = highRial?.div(10L),
                lowToman = lowRial?.div(10L),
                changeToman = signedChangeToman,
                changePercent = pctFormatted,
                updatedTime = timeStr
            )
        } catch (_: Exception) {
            null
        }
    }

    internal fun parseProfileHtml(html: String): TgjuQuote? {
        val lastTradeRegex = Regex(
            """data-col=["']info\.last_trade\.PDrCotVal["'][^>]*>\s*([0-9,۰-۹٬]+)\s*<""",
            RegexOption.IGNORE_CASE
        )
        val match = lastTradeRegex.find(html) ?: return null
        val rateRial = parseRialNumber(match.groupValues[1]) ?: return null
        if (rateRial < 10_000L) return null

        val highRegex = Regex(
            """data-col=["']info\.high\.PDrCotVal["'][^>]*>\s*([0-9,۰-۹٬]+)\s*<""",
            RegexOption.IGNORE_CASE
        )
        val lowRegex = Regex(
            """data-col=["']info\.low\.PDrCotVal["'][^>]*>\s*([0-9,۰-۹٬]+)\s*<""",
            RegexOption.IGNORE_CASE
        )
        val highRial = highRegex.find(html)?.groupValues?.getOrNull(1)?.let(::parseRialNumber)
        val lowRial = lowRegex.find(html)?.groupValues?.getOrNull(1)?.let(::parseRialNumber)

        return TgjuQuote(
            rateToman = rateRial / 10L,
            highToman = highRial?.div(10L),
            lowToman = lowRial?.div(10L)
        )
    }

    internal fun parseHomeHtml(html: String): TgjuQuote? {
        val rowRegex = Regex(
            """data-market-row=["']price_dollar_rl["'][^>]*data-price=["']([0-9,]+)["']""",
            RegexOption.IGNORE_CASE
        )
        val directMatch = rowRegex.find(html)
        if (directMatch != null) {
            val rial = parseRialNumber(directMatch.groupValues[1])
            if (rial != null && rial >= 10_000L) {
                return TgjuQuote(rateToman = rial / 10L)
            }
        }

        val trRegex = Regex(
            """data-market-row=["']price_dollar_rl["'][\s\S]{0,600}?class=["'][^"']*nf[^"']*["'][^>]*>\s*([0-9,۰-۹٬]+)\s*<""",
            RegexOption.IGNORE_CASE
        )
        val trMatch = trRegex.find(html) ?: return null
        val rial = parseRialNumber(trMatch.groupValues[1]) ?: return null
        if (rial < 10_000L) return null
        return TgjuQuote(rateToman = rial / 10L)
    }

    private fun parseRialNumber(raw: String?): Long? {
        if (raw.isNullOrBlank()) return null
        val normalized = buildString {
            for (ch in raw) {
                when (ch) {
                    in '0'..'9' -> append(ch)
                    in '۰'..'۹' -> append(('0' + (ch - '۰')))
                    in '٠'..'٩' -> append(('0' + (ch - '٠')))
                }
            }
        }
        return normalized.toLongOrNull()
    }
}
