package com.example.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.example.R
import com.example.core.model.AmbientEffectLevel
import com.example.core.model.AppBackdropMode
import com.example.core.model.CardSelectionEffect
import com.example.core.model.MotionProfile
import com.example.ui.theme.LocalLumaVisualConfig
import com.example.ui.theme.LumaTransitions

/**
 * Dynamic ambient background layer that renders:
 * 1) Native GPU vertical/diagonal gradient for all 10 backdrop modes
 * 2) >2K high-res procedural artwork textures for textured modes modulated by backdropIntensity
 * 3) Dual-accent ambient glow halos (automatically paused when lifecycle is paused/stopped or reduceMotion is active)
 */
@Composable
fun DynamicAmbientBackdrop(
    accentColor: Color,
    blurIntensity: Float,
    modifier: Modifier = Modifier,
) {
    val visualConfig = LocalLumaVisualConfig.current
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val isLifecycleActive = lifecycleState.isAtLeast(Lifecycle.State.STARTED)

    val gradStart by animateColorAsState(
        targetValue = visualConfig.canvasGradientStart,
        animationSpec = LumaTransitions.colorSpec(visualConfig, baseMs = 340),
        label = "ambient_canvas_start",
    )
    val gradEnd by animateColorAsState(
        targetValue = visualConfig.canvasGradientEnd,
        animationSpec = LumaTransitions.colorSpec(visualConfig, baseMs = 340),
        label = "ambient_canvas_end",
    )

    val textureRes = when (visualConfig.backdropMode) {
        AppBackdropMode.DARK_GALAXY -> R.drawable.img_backdrop_galaxy_1796644634259
        AppBackdropMode.NIGHT_OCEAN -> R.drawable.img_backdrop_ocean_1796644634442
        AppBackdropMode.MIDNIGHT_FOREST -> R.drawable.img_backdrop_forest_1796644634535
        AppBackdropMode.FRACTURED_GRAPHITE -> R.drawable.img_backdrop_graphite_1796644634541
        AppBackdropMode.NIGHT_NEBULA -> R.drawable.img_backdrop_nebula_1796644635430
        else -> null
    }

    val effectiveGlow = if (visualConfig.haloOnlyOnSelected ||
        visualConfig.ambientEffectLevel == AmbientEffectLevel.OFF ||
        visualConfig.backdropMode == AppBackdropMode.AMOLED_PURE
    ) {
        0f
    } else {
        (visualConfig.ambientGlowIntensity * visualConfig.ambientEffectLevel.multiplier).coerceIn(0f, 1.5f)
    }

    val animatedAccent by animateColorAsState(
        targetValue = accentColor,
        animationSpec = LumaTransitions.colorSpec(visualConfig, baseMs = 340),
        label = "ambient_accent",
    )
    val animatedSecondaryGlow by animateColorAsState(
        targetValue = visualConfig.secondaryAccentColor,
        animationSpec = LumaTransitions.colorSpec(visualConfig, baseMs = 340),
        label = "ambient_secondary_glow",
    )

    val shouldAnimateDrift = isLifecycleActive &&
        !visualConfig.reduceMotion &&
        visualConfig.motionProfile != MotionProfile.INSTANT &&
        visualConfig.ambientEffectLevel == AmbientEffectLevel.INTENSE &&
        effectiveGlow > 0.05f

    val driftFactor = if (shouldAnimateDrift) {
        val infinite = rememberInfiniteTransition(label = "ambient_drift")
        val drift by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 9000),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "ambient_drift_phase",
        )
        drift
    } else {
        0.5f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(gradStart, gradEnd),
                    start = Offset.Zero,
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                ),
            ),
    ) {
        if (textureRes != null) {
            val textureAlpha = (0.18f + visualConfig.backdropIntensity * 0.62f).coerceIn(0.14f, 0.85f)
            Image(
                painter = painterResource(id = textureRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = if (visualConfig.isLight) textureAlpha * 0.35f else textureAlpha,
                modifier = Modifier.fillMaxSize(),
            )
            // Legibility veil modulated inversely by backdropIntensity
            val veilAlpha = if (visualConfig.isLight) {
                (0.76f - visualConfig.backdropIntensity * 0.25f).coerceIn(0.45f, 0.82f)
            } else {
                (0.72f - visualConfig.backdropIntensity * 0.44f).coerceIn(0.22f, 0.78f)
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                gradStart.copy(alpha = veilAlpha * 0.85f),
                                gradEnd.copy(alpha = veilAlpha),
                            ),
                        ),
                    ),
            )
        }

        if (effectiveGlow > 0.01f) {
            val effectiveBlur = minOf(blurIntensity, visualConfig.glassBlurIntensity).coerceIn(0.2f, 1.4f)
            val blurRadiusPx = 90f * effectiveBlur
            val isObsidianDynamic = visualConfig.backdropMode == AppBackdropMode.DYNAMIC_OBSIDIAN
            val primaryGlowAlpha = ((when {
                visualConfig.isLight -> 0.22f
                isObsidianDynamic -> 0.42f
                else -> 0.34f
            }) * effectiveGlow).coerceIn(0f, 0.72f)
            val secondaryGlowAlpha = ((if (visualConfig.isLight) 0.14f else 0.18f) * effectiveGlow).coerceIn(0f, 0.46f)
            val companionGlowAlpha = ((if (visualConfig.isLight) 0.11f else 0.15f) * effectiveGlow).coerceIn(0f, 0.36f)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && effectiveBlur > 0.25f) {
                            renderEffect = RenderEffect
                                .createBlurEffect(blurRadiusPx, blurRadiusPx, Shader.TileMode.CLAMP)
                                .asComposeRenderEffect()
                        }
                    }
                    .drawBehind {
                        val c1x = size.width * (0.20f + driftFactor * 0.08f)
                        val c1y = size.height * (0.12f + driftFactor * 0.04f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    animatedAccent.copy(alpha = primaryGlowAlpha),
                                    visualConfig.accentColor.copy(alpha = secondaryGlowAlpha),
                                    Color.Transparent,
                                ),
                                center = Offset(c1x, c1y),
                                radius = size.maxDimension * 0.72f,
                            ),
                            radius = size.maxDimension * 0.72f,
                            center = Offset(c1x, c1y),
                        )
                        val c2x = size.width * (0.86f - driftFactor * 0.06f)
                        val c2y = size.height * (0.78f - driftFactor * 0.05f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    animatedSecondaryGlow.copy(alpha = companionGlowAlpha),
                                    animatedAccent.copy(alpha = secondaryGlowAlpha * 0.80f),
                                    Color.Transparent,
                                ),
                                center = Offset(c2x, c2y),
                                radius = size.maxDimension * 0.65f,
                            ),
                            radius = size.maxDimension * 0.65f,
                            center = Offset(c2x, c2y),
                        )
                    },
            )
        }
    }
}

/**
 * High-craft translucent or matte glass surface honoring live user opacity (up to 100% matte),
 * border width & brightness, shadow elevation, specular highlight intensity, curvature, and selection glow.
 */
@Composable
fun FrostedGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    containerAlpha: Float = 0.62f,
    tintColor: Color? = null,
    borderThickness: Dp? = null,
    isSelected: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val visualConfig = LocalLumaVisualConfig.current
    val isLight = visualConfig.isLight
    val resolvedShape = shape ?: RoundedCornerShape(visualConfig.cardCornerRadiusDp.dp)
    val resolvedBorderWidth = borderThickness ?: visualConfig.glassBorderWidthDp.dp

    val effectiveTint = tintColor ?: visualConfig.glassSurfaceTint
    val baseSurfaceTint = if (isSelected && visualConfig.cardSelectionEffect == CardSelectionEffect.COLOR_SHIFT) {
        androidx.compose.ui.graphics.lerp(effectiveTint, visualConfig.accentColor, if (isLight) 0.22f else 0.30f)
    } else {
        effectiveTint
    }

    val effectiveAlpha = if (visualConfig.glassCardOpacity >= 0.99f) {
        1.0f
    } else if (isLight) {
        val t = ((visualConfig.glassCardOpacity - 0.30f) / 0.70f).coerceIn(0f, 1f)
        (0.52f + t * 0.46f).coerceIn(0.48f, 1.0f)
    } else {
        val scale = (visualConfig.glassCardOpacity / 0.84f).coerceIn(0.45f, 1.35f)
        (containerAlpha * scale).coerceIn(0.24f, 0.98f)
    }

    val baseBorderAlpha = visualConfig.glassBorderOpacity.coerceIn(0f, 0.50f)
    val borderAlpha = if (isSelected && visualConfig.cardSelectionEffect == CardSelectionEffect.GLOW_BORDER) {
        maxOf(baseBorderAlpha, 0.65f)
    } else {
        baseBorderAlpha
    }

    val borderBrush = if (isSelected) {
        Brush.linearGradient(
            colors = listOf(
                visualConfig.accentColor.copy(alpha = 0.90f),
                visualConfig.secondaryAccentColor.copy(alpha = 0.72f),
            ),
        )
    } else if (isLight) {
        val whiteRimAlpha = (borderAlpha * 2.0f).coerceIn(0f, 0.90f)
        val coolIceRimAlpha = (borderAlpha * 0.78f).coerceIn(0f, 0.34f)
        val accentRimAlpha = (borderAlpha * 1.05f).coerceIn(0f, 0.46f)
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = whiteRimAlpha),
                Color(0xFFCBD5E1).copy(alpha = coolIceRimAlpha),
                visualConfig.accentColor.copy(alpha = accentRimAlpha),
            ),
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = borderAlpha),
                Color.White.copy(alpha = borderAlpha * 0.35f),
                visualConfig.accentColor.copy(alpha = borderAlpha * 0.55f),
            ),
        )
    }

    val specularIntensity = if (visualConfig.showGlassSpecularHighlight) {
        visualConfig.glassSpecularIntensity.coerceIn(0f, 1f)
    } else {
        0f
    }

    val surfaceModifier = if (specularIntensity > 0.02f) {
        Modifier.background(
            brush = if (isLight) {
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.56f * specularIntensity),
                        Color.Transparent,
                    ),
                )
            } else {
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.08f * specularIntensity),
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.14f * specularIntensity),
                    ),
                )
            },
        )
    } else {
        Modifier
    }

    val selectionScale by animateFloatAsState(
        targetValue = if (isSelected && visualConfig.cardSelectionEffect == CardSelectionEffect.SCALE) 1.035f else 1.0f,
        animationSpec = LumaTransitions.floatSpec(visualConfig, baseMs = 180),
        label = "card_selection_scale",
    )

    val shadowElevation = (visualConfig.glassShadowIntensity * if (isSelected) 12f else 8f).dp
    val showBorder = (resolvedBorderWidth > 0.dp && borderAlpha > 0.01f) || isSelected

    Surface(
        modifier = modifier.graphicsLayer {
            scaleX = selectionScale
            scaleY = selectionScale
        },
        shape = resolvedShape,
        color = baseSurfaceTint.copy(alpha = effectiveAlpha),
        border = if (showBorder) {
            BorderStroke(
                width = if (isSelected) maxOf(resolvedBorderWidth, 1.5.dp) else resolvedBorderWidth,
                brush = borderBrush,
            )
        } else null,
        shadowElevation = shadowElevation,
        tonalElevation = 0.dp,
    ) {
        Box(
            modifier = surfaceModifier,
            content = content,
        )
    }
}

/**
 * Scroll-reactive circular floating back button anchored top-left.
 */
@Composable
fun FloatingCircularBackButton(
    visible: Boolean,
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    testTag: String = "floating_back_button",
) {
    val visualConfig = LocalLumaVisualConfig.current
    val density = LocalDensity.current
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = LumaTransitions.floatSpec(
            config = visualConfig,
            baseMs = 240,
            dampingRatio = 0.78f,
            stiffness = 460f,
        ),
        label = "floating_back_morph",
    )

    if (progress <= 0.01f && !visible) return

    val travelPx = with(density) { 10.dp.toPx() }
    val scale = 0.70f + (0.30f * progress)
    val baseAlpha = when {
        visualConfig.isLight -> maxOf(0.88f, visualConfig.glassCardOpacity)
        visualConfig.backdropMode == AppBackdropMode.AMOLED_PURE -> 0.90f
        else -> maxOf(0.76f, visualConfig.glassCardOpacity)
    }

    FrostedGlassSurface(
        modifier = modifier
            .size(48.dp)
            .graphicsLayer {
                alpha = progress.coerceIn(0f, 1f)
                scaleX = scale
                scaleY = scale
                translationY = (1f - progress) * -travelPx
            }
            .lumaSpecularSheen(
                accentColor = visualConfig.accentColor,
                cornerRadius = 24.dp,
            ),
        shape = CircleShape,
        containerAlpha = baseAlpha,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .clickable(enabled = visible, onClick = onClick)
                .testTag(testTag),
            contentAlignment = Alignment.Center,
        ) {
            LumaEnhancedIcon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = contentDescription,
                tint = visualConfig.inkPrimary,
            )
        }
    }
}
