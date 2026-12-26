package com.example.util

import com.example.data.model.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToLong

object Formatters {
    private val integerFormat = DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US))
    private val decimalFormat = DecimalFormat("#,##0.##", DecimalFormatSymbols(Locale.US))

    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun toPersianDigits(input: String): String = buildString(input.length) {
        for (ch in input) {
            if (ch in '0'..'9') {
                append(persianDigits[ch - '0'])
            } else {
                append(ch)
            }
        }
    }

    fun toLatinDigits(input: String): String = buildString(input.length) {
        for (ch in input) {
            when (ch) {
                in '۰'..'۹' -> append('0' + (ch - '۰'))
                in '٠'..'٩' -> append('0' + (ch - '٠'))
                else -> append(ch)
            }
        }
    }

    fun formatDigits(input: String, usePersian: Boolean): String =
        if (usePersian) toPersianDigits(input) else input

    fun sanitizeNumberInput(input: String, allowDecimal: Boolean = false): String {
        val sb = StringBuilder()
        var hasDot = false
        for (ch in input) {
            when {
                ch in '0'..'9' -> sb.append(ch)
                ch in '۰'..'۹' -> sb.append('0' + (ch - '۰'))
                ch in '٠'..'٩' -> sb.append('0' + (ch - '٠'))
                allowDecimal && (ch == '.' || ch == '٫' || ch == '/') && !hasDot -> {
                    sb.append('.')
                    hasDot = true
                }
            }
        }
        return sb.toString()
    }

    fun parseDouble(input: String): Double? {
        val clean = sanitizeNumberInput(input, allowDecimal = true)
        return clean.toDoubleOrNull()
    }

    fun parseLong(input: String): Long? {
        val clean = sanitizeNumberInput(input, allowDecimal = false)
        return clean.toLongOrNull()
    }

    fun formatToman(amount: Long, usePersian: Boolean = true, withUnit: Boolean = false): String {
        val formatted = integerFormat.format(amount)
        val localized = formatDigits(formatted, usePersian)
        return if (withUnit) "$localized تومان" else localized
    }

    fun formatUsd(amount: Double, usePersian: Boolean = false): String {
        val raw = if (amount % 1.0 == 0.0) {
            integerFormat.format(amount.toLong())
        } else {
            decimalFormat.format(amount)
        }
        return "$" + formatDigits(raw, usePersian)
    }

    private val inputUsdFormat = DecimalFormat("0.####", DecimalFormatSymbols(Locale.US))

    fun formatUsdForInput(amount: Double): String {
        if (amount <= 0.0 || amount.isNaN() || amount.isInfinite()) return ""
        return inputUsdFormat.format(amount)
    }

    fun formatNumber(value: Int, usePersian: Boolean = true): String =
        formatDigits(value.toString(), usePersian)

    fun formatPercent(value: Double, usePersian: Boolean = true): String {
        val raw = if (value % 1.0 == 0.0) value.toInt().toString() else decimalFormat.format(value)
        return formatDigits(raw, usePersian) + "٪"
    }

    fun convertUsdToToman(usd: Double, usdRateToman: Long, rounding: RoundingMode): Long {
        val raw = usd * usdRateToman.toDouble()
        return roundToman(raw.roundToLong(), rounding)
    }

    fun roundToman(amount: Long, rounding: RoundingMode): Long {
        val step = rounding.step
        if (step <= 1L) return amount
        return ((amount + step / 2L) / step) * step
    }

    /**
     * Rounds a price UP to the next multiple of 50,000 Toman.
     * Examples: 110,000 -> 150,000, 160,000 -> 200,000, 110 -> 50,000.
     */
    fun ceilToNoLoss50(amount: Long): Long {
        if (amount <= 0L) return 0L
        val step = 50_000L
        val rem = amount % step
        return if (rem == 0L) amount else amount + (step - rem)
    }

    /**
     * Rounds a final invoice payable amount UP to the next multiple of 10,000 Toman.
     */
    fun ceilTo10k(amount: Long): Long {
        if (amount <= 0L) return 0L
        val step = 10_000L
        val rem = amount % step
        return if (rem == 0L) amount else amount + (step - rem)
    }

    /**
     * Floors a discounted payable amount down to a multiple of 50,000 Toman in the customer's favor.
     * Only applies when the amount exceeds 50,000 Toman so small totals never drop to zero.
     */
    fun remainderTo50kCustomerFavor(amount: Long): Long {
        if (amount <= 50_000L) return 0L
        return amount % 50_000L
    }

    fun formatOffBadge(percent: Double): String {
        val clamped = percent.coerceIn(0.0, 99.9)
        val raw = if (clamped % 1.0 == 0.0 || kotlin.math.abs(clamped - clamped.roundToLong()) < 0.05) {
            clamped.roundToLong().toString()
        } else {
            decimalFormat.format((clamped * 10.0).roundToLong() / 10.0)
        }
        return "$raw% OFF"
    }

    fun relativeTimeFa(timestampMillis: Long?): String {
        if (timestampMillis == null) return "بروزرسانی نشده"
        val diffSec = ((System.currentTimeMillis() - timestampMillis) / 1000L).coerceAtLeast(0L)
        return when {
            diffSec < 60 -> "همین الان"
            diffSec < 3600 -> "${toPersianDigits((diffSec / 60).toString())} دقیقه پیش"
            diffSec < 86400 -> "${toPersianDigits((diffSec / 3600).toString())} ساعت پیش"
            else -> "${toPersianDigits((diffSec / 86400).toString())} روز پیش"
        }
    }
}

object PersianDateUtils {
    fun todayJalali(usePersianDigits: Boolean = true): String {
        val cal = Calendar.getInstance()
        val (jy, jm, jd) = gregorianToJalali(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
        val raw = String.format(Locale.US, "%04d/%02d/%02d", jy, jm, jd)
        return Formatters.formatDigits(raw, usePersianDigits)
    }

    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return Triple(jy, jm, jd)
    }
}
