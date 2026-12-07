package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.example.core.model.AmbientEffectLevel
import com.example.core.model.AnimationCurvePreset
import com.example.core.model.AnimationExtravaganceLevel
import com.example.core.model.AnimationSpeedPreset
import com.example.core.model.AppBackdropMode
import com.example.core.model.AppFontWeightPreset
import com.example.core.model.AppThemePolarity
import com.example.core.model.BottomBarStyle
import com.example.core.model.CardDensityMode
import com.example.core.model.CardSelectionEffect
import com.example.core.model.GlobalAccentPreset
import com.example.core.model.HeroBannerStyle
import com.example.core.model.LoadingAnimationStyle
import com.example.core.model.MotionProfile
import com.example.core.model.PageTransitionType
import com.example.core.model.RenderQualityProfile
import com.example.core.model.ResolvedPlayerSettings
import com.example.core.model.ResourcePowerMode
import com.example.core.model.SettingsPolicyResolver
import com.example.core.model.TactileFeedbackMode
import com.example.core.model.ThumbnailQualityMode
import com.example.core.model.TransitionStyle
import com.example.core.model.UserPlayerSettings
import com.example.core.model.WindowOpenStyle

@Immutable
data class LumaVisualConfig(
    val isLight: Boolean = false,
    val themePolarity: AppThemePolarity = AppThemePolarity.DARK,
    val accentColor: Color = GlacialCyan,
    val secondaryAccentColor: Color = GlacialIndigoGlow,
    val posterAccentColor: Color = GlacialCyan,
    val onAccentColor: Color = AbyssalObsidian,
    val canvasColor: Color = AbyssalObsidian,
    val canvasGradientStart: Color = Color(0xFF071722),
    val canvasGradientEnd: Color = Color(0xFF102D40),
    val glassSurfaceTint: Color = Color(0xFF141C2B),
    val dynamicSeedColor: Color = GlacialCyan,
    val inkPrimary: Color = InkPrimary,
    val inkSecondary: Color = InkSecondary,
    val inkTertiary: Color = InkTertiary,
    val emeraldAccent: Color = EmeraldHealthy,
    val amberAccent: Color = ProjectorAmber,
    val coralAccent: Color = CoralAlert,
    val subtleSurfaceFill: Color = Color(0x0FFFFFFF),
    val subtleBorderColor: Color = Color(0x16FFFFFF),
    val trackSubtle: Color = Color(0x1EFFFFFF),
    val backdropMode: AppBackdropMode = AppBackdropMode.DYNAMIC_OBSIDIAN,
    val backdropIntensity: Float = 0.68f,
    val enableDualPalette: Boolean = true,
    val glassBlurDp: Int = 18,
    val glassBlurIntensity: Float = 1.0f,
    val glassCardOpacity: Float = 0.84f,
    val glassBorderOpacity: Float = 0.24f,
    val glassBorderWidthDp: Float = 1.0f,
    val glassShadowIntensity: Float = 0.40f,
    val showGlassSpecularHighlight: Boolean = true,
    val glassSpecularIntensity: Float = 0.65f,
    val ambientGlowIntensity: Float = 0.45f,
    val haloOnlyOnSelected: Boolean = false,
    val posterCornerRadiusDp: Int = 20,
    val cardCornerRadiusDp: Int = 20,
    val buttonCornerRadiusDp: Int = 14,
    val windowCornerRadiusDp: Int = 22,
    val controlCornerRadiusDp: Int = 12,
    val fontWeightPreset: AppFontWeightPreset = AppFontWeightPreset.REGULAR,
    val showPosterProgressBars: Boolean = true,
    val showPosterBadges: Boolean = true,
    val motionProfile: MotionProfile = MotionProfile.FLUID_120HZ,
    val reduceMotion: Boolean = false,
    val animationSpeedPreset: AnimationSpeedPreset = AnimationSpeedPreset.NORMAL_240,
    val pageTransitionType: PageTransitionType = PageTransitionType.SLIDE,
    val transitionStyle: TransitionStyle = TransitionStyle.SILK_SLIDE,
    val animationCurve: AnimationCurvePreset = AnimationCurvePreset.EASE_OUT,
    val animationSpeedScale: Float = 1.0f,
    val cardSelectionEffect: CardSelectionEffect = CardSelectionEffect.GLOW_BORDER,
    val ambientEffectLevel: AmbientEffectLevel = AmbientEffectLevel.SUBTLE,
    val tactileFeedbackMode: TactileFeedbackMode = TactileFeedbackMode.VISUAL,
    val loadingAnimationStyle: LoadingAnimationStyle = LoadingAnimationStyle.CIRCULAR,
    val windowOpenStyle: WindowOpenStyle = WindowOpenStyle.SLIDE,
    val heroBannerStyle: HeroBannerStyle = HeroBannerStyle.IMMERSIVE,
    val bottomBarStyle: BottomBarStyle = BottomBarStyle.FLOATING_PILL,
    val cardDensity: CardDensityMode = CardDensityMode.BALANCED,
    val resourcePowerMode: ResourcePowerMode = ResourcePowerMode.BALANCED,
    val renderQualityProfile: RenderQualityProfile = RenderQualityProfile.AUTO,
    val effectiveRenderTier: RenderQualityProfile = RenderQualityProfile.HIGH,
    val enableMaxRenderMode: Boolean = false,
    val enableIconQualityEnhancement: Boolean = false,
    val enableGpuShaders: Boolean = true,
    val animationExtravagance: AnimationExtravaganceLevel = AnimationExtravaganceLevel.ELEGANT,
    val thumbnailQualityMode: ThumbnailQualityMode = ThumbnailQualityMode.ULTRA_1440P,
    val thermalStepDownReason: String? = null,
)

val LocalLumaVisualConfig: ProvidableCompositionLocal<LumaVisualConfig> =
    staticCompositionLocalOf { LumaVisualConfig() }

fun resolveAccentColor(
    preset: GlobalAccentPreset,
    dynamicPosterAccent: Color = GlacialCyan,
    isLight: Boolean = false,
): Color = DynamicColorEngine.resolveDualAccentPair(
    preset = preset,
    dynamicPosterAccent = dynamicPosterAccent,
    isLight = isLight,
).primary

val LumaCineShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun LumaCineTheme(
    settings: UserPlayerSettings = UserPlayerSettings(),
    dynamicPosterAccent: Color = GlacialCyan,
    resolvedOverride: ResolvedPlayerSettings? = null,
    content: @Composable () -> Unit,
) {
    val resolved = remember(settings, resolvedOverride) {
        resolvedOverride ?: SettingsPolicyResolver.resolve(settings)
    }
    val effective = resolved.effective
    val isLight = effective.themePolarity.isLight

    val dualPair = remember(
        effective.accentPreset,
        effective.secondaryAccentPreset,
        effective.enableDualPalette,
        dynamicPosterAccent,
        isLight,
    ) {
        DynamicColorEngine.resolveDualAccentPair(
            preset = effective.accentPreset,
            dynamicPosterAccent = dynamicPosterAccent,
            isLight = isLight,
            enableDualPalette = effective.enableDualPalette,
            secondaryPreset = effective.secondaryAccentPreset,
        )
    }
    val posterAccent = remember(effective.accentPreset, dynamicPosterAccent) {
        DynamicColorEngine.resolveDualAccentPair(
            preset = effective.accentPreset,
            dynamicPosterAccent = dynamicPosterAccent,
            isLight = false,
        ).primary
    }
    val resolvedAccent = dualPair.primary
    val onAccent = dualPair.onPrimary
    val canvasColor = remember(effective.backdropMode, dynamicPosterAccent, isLight) {
        DynamicColorEngine.resolveCanvasColor(effective.backdropMode, dynamicPosterAccent, isLight)
    }
    val presetGradientOverride = remember(effective.activeVisualPreset, effective.backdropMode) {
        if (effective.activeVisualPreset.backdropMode == effective.backdropMode) {
            effective.activeVisualPreset.gradientStartHex to effective.activeVisualPreset.gradientEndHex
        } else {
            null
        }
    }
    val canvasGradient = remember(effective.backdropMode, dynamicPosterAccent, isLight, presetGradientOverride) {
        DynamicColorEngine.resolveCanvasGradient(
            backdropMode = effective.backdropMode,
            dynamicSeed = dynamicPosterAccent,
            isLight = isLight,
            presetGradientOverride = presetGradientOverride,
        )
    }
    val glassSurfaceTint = remember(effective.backdropMode, dynamicPosterAccent, isLight) {
        DynamicColorEngine.resolveGlassSurfaceTint(effective.backdropMode, dynamicPosterAccent, isLight)
    }

    val colorScheme = remember(dualPair, canvasColor, glassSurfaceTint, effective.backdropMode, isLight) {
        if (isLight) {
            lightColorScheme(
                primary = resolvedAccent,
                onPrimary = onAccent,
                primaryContainer = resolvedAccent.copy(alpha = 0.14f),
                onPrimaryContainer = resolvedAccent,
                secondary = dualPair.secondaryGlow,
                onSecondary = Color.White,
                secondaryContainer = dualPair.secondaryGlow.copy(alpha = 0.14f),
                onSecondaryContainer = dualPair.secondaryGlow,
                background = canvasColor,
                onBackground = InkDarkPrimary,
                surface = PearlSurface,
                onSurface = InkDarkPrimary,
                surfaceVariant = PearlSurfaceElevated,
                onSurfaceVariant = InkDarkSecondary,
                outline = LightBorderSubtle,
                outlineVariant = LightBorderHairline,
                error = CoralLightMode,
                onError = Color.White,
            )
        } else {
            val surfaceHex = when (effective.backdropMode) {
                AppBackdropMode.AMOLED_PURE -> PureBlackAmoled
                AppBackdropMode.DEEP_SLATE -> FrostedCardSurface
                else -> glassSurfaceTint
            }
            darkColorScheme(
                primary = resolvedAccent,
                onPrimary = onAccent,
                primaryContainer = resolvedAccent.copy(alpha = 0.22f),
                onPrimaryContainer = resolvedAccent,
                secondary = dualPair.secondaryGlow,
                onSecondary = if (dualPair.secondaryGlow.luminance() > 0.44f) AbyssalObsidian else Color.White,
                secondaryContainer = dualPair.secondaryGlow.copy(alpha = 0.20f),
                onSecondaryContainer = dualPair.secondaryGlow,
                background = canvasColor,
                onBackground = InkPrimary,
                surface = surfaceHex,
                onSurface = InkPrimary,
                surfaceVariant = glassSurfaceTint,
                onSurfaceVariant = InkSecondary,
                outline = FrostedBorderLight,
                outlineVariant = FrostedBorderSubtle,
                error = CoralAlert,
                onError = AbyssalObsidian,
            )
        }
    }

    val typography = remember(effective.fontPreset, effective.uiTextScale, effective.fontWeightPreset) {
        buildLumaCineTypography(
            preset = effective.fontPreset,
            textScale = effective.uiTextScale,
            weightPreset = effective.fontWeightPreset,
        )
    }

    val shapes = remember(
        effective.controlCornerRadiusDp,
        effective.buttonCornerRadiusDp,
        effective.cardCornerRadiusDp,
        effective.windowCornerRadiusDp,
    ) {
        Shapes(
            extraSmall = RoundedCornerShape(effective.controlCornerRadiusDp.dp),
            small = RoundedCornerShape(effective.buttonCornerRadiusDp.dp),
            medium = RoundedCornerShape(effective.cardCornerRadiusDp.dp),
            large = RoundedCornerShape(effective.windowCornerRadiusDp.dp),
            extraLarge = RoundedCornerShape((effective.windowCornerRadiusDp + 6).coerceAtMost(36).dp),
        )
    }

    val visualConfig = remember(
        isLight,
        dualPair,
        posterAccent,
        canvasColor,
        canvasGradient,
        glassSurfaceTint,
        dynamicPosterAccent,
        effective,
        resolved.effectiveRenderTier,
        resolved.thermalStepDownReason,
    ) {
        LumaVisualConfig(
            isLight = isLight,
            themePolarity = effective.themePolarity,
            accentColor = resolvedAccent,
            secondaryAccentColor = dualPair.secondaryGlow,
            posterAccentColor = posterAccent,
            onAccentColor = onAccent,
            canvasColor = canvasColor,
            canvasGradientStart = canvasGradient.first,
            canvasGradientEnd = canvasGradient.second,
            glassSurfaceTint = glassSurfaceTint,
            dynamicSeedColor = dynamicPosterAccent,
            inkPrimary = if (isLight) InkDarkPrimary else InkPrimary,
            inkSecondary = if (isLight) InkDarkSecondary else InkSecondary,
            inkTertiary = if (isLight) InkDarkTertiary else InkTertiary,
            emeraldAccent = if (isLight) EmeraldLight else EmeraldHealthy,
            amberAccent = if (isLight) AmberLightMode else ProjectorAmber,
            coralAccent = if (isLight) CoralLightMode else CoralAlert,
            subtleSurfaceFill = if (isLight) Color(0x0E64748B) else Color(0x0DFFFFFF),
            subtleBorderColor = if (isLight) Color(0x2A94A3B8) else Color(0x14FFFFFF),
            trackSubtle = if (isLight) Color(0x2694A3B8) else Color(0x1EFFFFFF),
            backdropMode = effective.backdropMode,
            backdropIntensity = effective.backdropIntensity,
            enableDualPalette = effective.enableDualPalette,
            glassBlurDp = effective.glassBlurDp,
            glassBlurIntensity = effective.glassBlurIntensity,
            glassCardOpacity = effective.glassCardOpacity,
            glassBorderOpacity = effective.glassBorderOpacity,
            glassBorderWidthDp = effective.glassBorderWidthDp,
            glassShadowIntensity = effective.glassShadowIntensity,
            showGlassSpecularHighlight = effective.showGlassSpecularHighlight,
            glassSpecularIntensity = effective.glassSpecularIntensity,
            ambientGlowIntensity = effective.ambientGlowIntensity,
            haloOnlyOnSelected = effective.haloOnlyOnSelected,
            posterCornerRadiusDp = effective.posterCornerRadiusDp,
            cardCornerRadiusDp = effective.cardCornerRadiusDp,
            buttonCornerRadiusDp = effective.buttonCornerRadiusDp,
            windowCornerRadiusDp = effective.windowCornerRadiusDp,
            controlCornerRadiusDp = effective.controlCornerRadiusDp,
            fontWeightPreset = effective.fontWeightPreset,
            showPosterProgressBars = effective.showPosterProgressBars,
            showPosterBadges = effective.showPosterBadges,
            motionProfile = effective.motionProfile,
            reduceMotion = effective.reduceMotion,
            animationSpeedPreset = effective.animationSpeedPreset,
            pageTransitionType = effective.pageTransitionType,
            transitionStyle = effective.transitionStyle,
            animationCurve = effective.animationCurve,
            animationSpeedScale = effective.animationSpeedScale,
            cardSelectionEffect = effective.cardSelectionEffect,
            ambientEffectLevel = effective.ambientEffectLevel,
            tactileFeedbackMode = effective.tactileFeedbackMode,
            loadingAnimationStyle = effective.loadingAnimationStyle,
            windowOpenStyle = effective.windowOpenStyle,
            heroBannerStyle = effective.heroBannerStyle,
            bottomBarStyle = effective.bottomBarStyle,
            cardDensity = effective.cardDensity,
            resourcePowerMode = effective.resourcePowerMode,
            renderQualityProfile = effective.renderQualityProfile,
            effectiveRenderTier = resolved.effectiveRenderTier,
            enableMaxRenderMode = effective.enableMaxRenderMode,
            enableIconQualityEnhancement = effective.enableIconQualityEnhancement,
            enableGpuShaders = effective.enableGpuShaders,
            animationExtravagance = effective.animationExtravagance,
            thumbnailQualityMode = effective.thumbnailQualityMode,
            thermalStepDownReason = resolved.thermalStepDownReason,
        )
    }

    CompositionLocalProvider(LocalLumaVisualConfig provides visualConfig) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content,
        )
    }
}
