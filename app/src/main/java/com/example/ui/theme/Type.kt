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

val IbmPlexSansArabicFamily = FontFamily(
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Light),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Bold),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.ExtraBold)
)

val ReadexProFamily = FontFamily(
    Font(R.font.readex_pro, FontWeight.Light),
    Font(R.font.readex_pro, FontWeight.Normal),
    Font(R.font.readex_pro, FontWeight.Medium),
    Font(R.font.readex_pro, FontWeight.SemiBold),
    Font(R.font.readex_pro, FontWeight.Bold),
    Font(R.font.readex_pro, FontWeight.ExtraBold)
)

val NotoSansArabicFamily = FontFamily(
    Font(R.font.noto_sans_arabic, FontWeight.Light),
    Font(R.font.noto_sans_arabic, FontWeight.Normal),
    Font(R.font.noto_sans_arabic, FontWeight.Medium),
    Font(R.font.noto_sans_arabic, FontWeight.SemiBold),
    Font(R.font.noto_sans_arabic, FontWeight.Bold),
    Font(R.font.noto_sans_arabic, FontWeight.ExtraBold)
)

val NotoNaskhArabicFamily = FontFamily(
    Font(R.font.noto_naskh_arabic, FontWeight.Light),
    Font(R.font.noto_naskh_arabic, FontWeight.Normal),
    Font(R.font.noto_naskh_arabic, FontWeight.Medium),
    Font(R.font.noto_naskh_arabic, FontWeight.SemiBold),
    Font(R.font.noto_naskh_arabic, FontWeight.Bold),
    Font(R.font.noto_naskh_arabic, FontWeight.ExtraBold)
)

val RubikFamily = FontFamily(
    Font(R.font.rubik, FontWeight.Light),
    Font(R.font.rubik, FontWeight.Normal),
    Font(R.font.rubik, FontWeight.Medium),
    Font(R.font.rubik, FontWeight.SemiBold),
    Font(R.font.rubik, FontWeight.Bold),
    Font(R.font.rubik, FontWeight.ExtraBold)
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
    AppFontFamily.IBM_PLEX -> IbmPlexSansArabicFamily
    AppFontFamily.READEX_PRO -> ReadexProFamily
    AppFontFamily.NOTO_SANS -> NotoSansArabicFamily
    AppFontFamily.NOTO_NASKH -> NotoNaskhArabicFamily
    AppFontFamily.RUBIK -> RubikFamily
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
            fontFamily = UbuntuFamily,
            fontWeight = w(FontWeight.ExtraBold),
            fontSize = (36f * s).sp,
            lineHeight = (44f * s).sp,
            fontFeatureSettings = "tnum"
        ),
        displayMedium = TextStyle(
            fontFamily = UbuntuFamily,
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
