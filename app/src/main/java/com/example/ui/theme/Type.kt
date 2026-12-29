package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppFontFamily
import com.example.data.model.AppFontSizePreset

val VazirmatnFamily = FontFamily(
    Font(R.font.vazirmatn, FontWeight.Light),
    Font(R.font.vazirmatn, FontWeight.Normal),
    Font(R.font.vazirmatn, FontWeight.Medium),
    Font(R.font.vazirmatn, FontWeight.SemiBold),
    Font(R.font.vazirmatn, FontWeight.Bold),
    Font(R.font.vazirmatn, FontWeight.ExtraBold)
)

val LalezarFamily = FontFamily(
    Font(R.font.lalezar, FontWeight.Light),
    Font(R.font.lalezar, FontWeight.Normal),
    Font(R.font.lalezar, FontWeight.Medium),
    Font(R.font.lalezar, FontWeight.SemiBold),
    Font(R.font.lalezar, FontWeight.Bold),
    Font(R.font.lalezar, FontWeight.ExtraBold)
)

val AmiriFamily = FontFamily(
    Font(R.font.amiri, FontWeight.Light),
    Font(R.font.amiri, FontWeight.Normal),
    Font(R.font.amiri, FontWeight.Medium),
    Font(R.font.amiri, FontWeight.SemiBold),
    Font(R.font.amiri, FontWeight.Bold),
    Font(R.font.amiri, FontWeight.ExtraBold)
)

val ElMessiriFamily = FontFamily(
    Font(R.font.el_messiri, FontWeight.Light),
    Font(R.font.el_messiri, FontWeight.Normal),
    Font(R.font.el_messiri, FontWeight.Medium),
    Font(R.font.el_messiri, FontWeight.SemiBold),
    Font(R.font.el_messiri, FontWeight.Bold),
    Font(R.font.el_messiri, FontWeight.ExtraBold)
)

val MarheyFamily = FontFamily(
    Font(R.font.marhey, FontWeight.Light),
    Font(R.font.marhey, FontWeight.Normal),
    Font(R.font.marhey, FontWeight.Medium),
    Font(R.font.marhey, FontWeight.SemiBold),
    Font(R.font.marhey, FontWeight.Bold),
    Font(R.font.marhey, FontWeight.ExtraBold)
)

val ArefRuqaaFamily = FontFamily(
    Font(R.font.aref_ruqaa, FontWeight.Light),
    Font(R.font.aref_ruqaa, FontWeight.Normal),
    Font(R.font.aref_ruqaa, FontWeight.Medium),
    Font(R.font.aref_ruqaa, FontWeight.SemiBold),
    Font(R.font.aref_ruqaa, FontWeight.Bold),
    Font(R.font.aref_ruqaa, FontWeight.ExtraBold)
)

val UbuntuFamily = FontFamily(
    Font(R.font.ubuntu, FontWeight.Light),
    Font(R.font.ubuntu, FontWeight.Normal),
    Font(R.font.ubuntu, FontWeight.Medium),
    Font(R.font.ubuntu, FontWeight.SemiBold),
    Font(R.font.ubuntu, FontWeight.Bold),
    Font(R.font.ubuntu, FontWeight.ExtraBold)
)

fun fontFamilyForPreset(preset: AppFontFamily): FontFamily = when (preset) {
    AppFontFamily.VAZIRMATN -> VazirmatnFamily
    AppFontFamily.LALEZAR -> LalezarFamily
    AppFontFamily.AMIRI -> AmiriFamily
    AppFontFamily.EL_MESSIRI -> ElMessiriFamily
    AppFontFamily.MARHEY -> MarheyFamily
    AppFontFamily.AREF_RUQAA -> ArefRuqaaFamily
}

fun buildAppTypography(
    fontPreset: AppFontFamily = AppFontFamily.VAZIRMATN,
    sizePreset: AppFontSizePreset = AppFontSizePreset.NORMAL,
    boldEnabled: Boolean = false
): Typography {
    val activeFamily = fontFamilyForPreset(fontPreset)
    val s = sizePreset.factor
    fun w(base: FontWeight): FontWeight = if (!boldEnabled) base else when (base) {
        FontWeight.Light -> FontWeight.SemiBold
        FontWeight.Normal -> FontWeight.Bold
        FontWeight.Medium -> FontWeight.Bold
        FontWeight.SemiBold -> FontWeight.ExtraBold
        FontWeight.Bold -> FontWeight.ExtraBold
        else -> FontWeight.Black
    }

    return Typography(
        displayLarge = TextStyle(
            fontFamily = activeFamily,
            fontWeight = w(FontWeight.ExtraBold),
            fontSize = (36f * s).sp,
            lineHeight = (44f * s).sp,
            fontFeatureSettings = "tnum"
        ),
        displayMedium = TextStyle(
            fontFamily = activeFamily,
            fontWeight = w(FontWeight.Bold),
            fontSize = (28f * s).sp,
            lineHeight = (36f * s).sp,
            fontFeatureSettings = "tnum"
        ),
        headlineLarge = TextStyle(
            fontFamily = activeFamily,
            fontWeight = w(FontWeight.Bold),
            fontSize = (24f * s).sp,
            lineHeight = (32f * s).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = activeFamily,
            fontWeight = w(FontWeight.Bold),
            fontSize = (20f * s).sp,
            lineHeight = (28f * s).sp
        ),
        titleLarge = TextStyle(
            fontFamily = activeFamily,
            fontWeight = w(FontWeight.Bold),
            fontSize = (18f * s).sp,
            lineHeight = (26f * s).sp
        ),
        titleMedium = TextStyle(
            fontFamily = activeFamily,
            fontWeight = w(FontWeight.SemiBold),
            fontSize = (16f * s).sp,
            lineHeight = (24f * s).sp
        ),
        titleSmall = TextStyle(
            fontFamily = activeFamily,
            fontWeight = w(FontWeight.SemiBold),
            fontSize = (14f * s).sp,
            lineHeight = (20f * s).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = activeFamily,
            fontWeight = w(FontWeight.Normal),
            fontSize = (15f * s).sp,
            lineHeight = (23f * s).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = activeFamily,
            fontWeight = w(FontWeight.Normal),
            fontSize = (13f * s).sp,
            lineHeight = (20f * s).sp
        ),
        bodySmall = TextStyle(
            fontFamily = activeFamily,
            fontWeight = w(FontWeight.Normal),
            fontSize = (11f * s).sp,
            lineHeight = (16f * s).sp
        ),
        labelLarge = TextStyle(
            fontFamily = activeFamily,
            fontWeight = w(FontWeight.Bold),
            fontSize = (14f * s).sp,
            lineHeight = (20f * s).sp
        ),
        labelMedium = TextStyle(
            fontFamily = activeFamily,
            fontWeight = w(FontWeight.Medium),
            fontSize = (12f * s).sp,
            lineHeight = (16f * s).sp
        ),
        labelSmall = TextStyle(
            fontFamily = activeFamily,
            fontWeight = w(FontWeight.Medium),
            fontSize = (10f * s).sp,
            lineHeight = (14f * s).sp
        )
    )
}

/**
 * Paired default system-wide typography:
 * - Ubuntu for brand mark (FACToR), Latin tags, and crisp tabular numeric displays.
 * - Vazirmatn for Persian UI headings, body copy, labels, and action buttons.
 */
val AppTypography = buildAppTypography()
