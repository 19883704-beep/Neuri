package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.model.AppFontPreset
import com.example.core.model.AppFontWeightPreset

val SpaceGroteskFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Light),
    Font(R.font.space_grotesk, FontWeight.Normal),
    Font(R.font.space_grotesk, FontWeight.Medium),
    Font(R.font.space_grotesk, FontWeight.SemiBold),
    Font(R.font.space_grotesk, FontWeight.Bold),
)

val PlusJakartaSansFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Light),
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
)

val OutfitFamily = FontFamily(
    Font(R.font.outfit, FontWeight.Light),
    Font(R.font.outfit, FontWeight.Normal),
    Font(R.font.outfit, FontWeight.Medium),
    Font(R.font.outfit, FontWeight.SemiBold),
    Font(R.font.outfit, FontWeight.Bold),
)

val InterFamily = FontFamily(
    Font(R.font.inter, FontWeight.Light),
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold),
    Font(R.font.inter, FontWeight.Bold),
)

val JetBrainsMonoFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Light),
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono, FontWeight.Bold),
)

fun buildLumaCineTypography(
    preset: AppFontPreset = AppFontPreset.SPACE_INTER,
    textScale: Float = 1.0f,
    weightPreset: AppFontWeightPreset = AppFontWeightPreset.REGULAR,
): Typography {
    val s = textScale.coerceIn(0.85f, 1.20f)
    val (displayFamily, bodyFamily, monoFamily) = when (preset) {
        AppFontPreset.SPACE_INTER -> Triple(SpaceGroteskFamily, InterFamily, JetBrainsMonoFamily)
        AppFontPreset.INTER -> Triple(InterFamily, InterFamily, JetBrainsMonoFamily)
        AppFontPreset.OUTFIT -> Triple(OutfitFamily, OutfitFamily, JetBrainsMonoFamily)
        AppFontPreset.SPACE_GROTESK -> Triple(SpaceGroteskFamily, SpaceGroteskFamily, JetBrainsMonoFamily)
        AppFontPreset.JETBRAINS_MONO -> Triple(JetBrainsMonoFamily, JetBrainsMonoFamily, JetBrainsMonoFamily)
    }

    val (displayWeight, headingWeight, bodyWeight, labelWeight) = when (weightPreset) {
        AppFontWeightPreset.LIGHT -> Quad(FontWeight.SemiBold, FontWeight.Medium, FontWeight.Light, FontWeight.Normal)
        AppFontWeightPreset.REGULAR -> Quad(FontWeight.Bold, FontWeight.SemiBold, FontWeight.Normal, FontWeight.Medium)
        AppFontWeightPreset.MEDIUM -> Quad(FontWeight.Bold, FontWeight.SemiBold, FontWeight.Medium, FontWeight.SemiBold)
        AppFontWeightPreset.SEMIBOLD -> Quad(FontWeight.Bold, FontWeight.Bold, FontWeight.Medium, FontWeight.SemiBold)
    }

    return Typography(
        displaySmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = displayWeight,
            fontSize = (30f * s).sp,
            lineHeight = (36f * s).sp,
            letterSpacing = (-0.5).sp,
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = headingWeight,
            fontSize = (24f * s).sp,
            lineHeight = (30f * s).sp,
            letterSpacing = (-0.3).sp,
        ),
        headlineSmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = headingWeight,
            fontSize = (20f * s).sp,
            lineHeight = (26f * s).sp,
            letterSpacing = (-0.2).sp,
        ),
        titleLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = headingWeight,
            fontSize = (18f * s).sp,
            lineHeight = (24f * s).sp,
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = headingWeight,
            fontSize = (16f * s).sp,
            lineHeight = (22f * s).sp,
        ),
        titleSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = labelWeight,
            fontSize = (14f * s).sp,
            lineHeight = (20f * s).sp,
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = bodyWeight,
            fontSize = (15f * s).sp,
            lineHeight = (22f * s).sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = bodyWeight,
            fontSize = (13f * s).sp,
            lineHeight = (19f * s).sp,
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = bodyWeight,
            fontSize = (12f * s).sp,
            lineHeight = (17f * s).sp,
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = labelWeight,
            fontSize = (13f * s).sp,
            lineHeight = (18f * s).sp,
            letterSpacing = 0.2.sp,
        ),
        labelMedium = TextStyle(
            fontFamily = monoFamily,
            fontWeight = labelWeight,
            fontSize = (11f * s).sp,
            lineHeight = (16f * s).sp,
            letterSpacing = 0.4.sp,
        ),
        labelSmall = TextStyle(
            fontFamily = monoFamily,
            fontWeight = bodyWeight,
            fontSize = (10f * s).sp,
            lineHeight = (14f * s).sp,
            letterSpacing = 0.4.sp,
        ),
    )
}

private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)

val LumaCineTypography = buildLumaCineTypography()
