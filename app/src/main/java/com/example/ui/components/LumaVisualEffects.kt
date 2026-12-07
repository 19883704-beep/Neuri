package com.example.ui.components

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.example.core.model.AnimationExtravaganceLevel
import com.example.core.model.AppBackdropMode
import com.example.core.model.LoadingAnimationStyle
import com.example.core.model.MotionProfile
import com.example.ui.theme.LocalLumaVisualConfig
import com.example.ui.theme.LumaTransitions
import kotlinx.coroutines.delay

/**
 * AGSL unsharp-mask clarity & high-DPI micro-contrast shader (Android 13+ / API 33+).
 * Samples orthogonal neighbors at sub-texel offsets to sharpen vector icon silhouettes
 * without clipping alpha or introducing halos.
 */
private const val ICON_SHARPEN_AGSL = """
    uniform shader content;
    uniform float amount;
    half4 main(float2 coord) {
        half4 center = content.eval(coord);
        if (center.a <= 0.01) return center;
        half4 left   = content.eval(coord + float2(-1.1, 0.0));
        half4 right  = content.eval(coord + float2(1.1, 0.0));
        half4 up     = content.eval(coord + float2(0.0, -1.1));
        half4 down   = content.eval(coord + float2(0.0, 1.1));
        half4 blur = (left + right + up + down) * 0.25;
        half3 highFreq = center.rgb - blur.rgb;
        half3 crisp = clamp(center.rgb + highFreq * amount, 0.0, 1.0);
        return half4(crisp, center.a);
    }
"""

/**
 * Applies post-processing clarity and micro-contrast enhancement to vector icons and small glyphs
 * when `enableIconQualityEnhancement` or `enableMaxRenderMode` is active.
 */
fun Modifier.lumaIconPostProcess(
    enabled: Boolean? = null,
    isMaxMode: Boolean? = null,
    enableGpuShaders: Boolean? = null,
): Modifier = composed {
    val visualConfig = LocalLumaVisualConfig.current
    val active = enabled ?: (visualConfig.enableIconQualityEnhancement || visualConfig.enableMaxRenderMode)
    if (!active) return@composed this

    val maxMode = isMaxMode ?: visualConfig.enableMaxRenderMode
    val shadersOn = enableGpuShaders ?: visualConfig.enableGpuShaders
    val sharpenAmount = if (maxMode) 0.62f else 0.38f

    val agslEffect = remember(active, maxMode, shadersOn) {
        if (shadersOn && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching {
                val shader = RuntimeShader(ICON_SHARPEN_AGSL)
                shader.setFloatUniform("amount", sharpenAmount)
                RenderEffect.createRuntimeShaderEffect(shader, "content").asComposeRenderEffect()
            }.getOrNull()
        } else {
            null
        }
    }

    this
        .graphicsLayer {
            compositingStrategy = CompositingStrategy.Offscreen
            if (agslEffect != null) {
                renderEffect = agslEffect
            }
        }
        .drawWithContent {
            drawContent()
            if (maxMode) {
                // Subtle specular micro-edge luminance on flagship >2K panels
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.09f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.34f, size.height * 0.28f),
                        radius = size.maxDimension * 0.72f,
                    ),
                    blendMode = BlendMode.SrcAtop,
                )
            }
        }
}

@Composable
fun LumaEnhancedIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    forceEnhance: Boolean? = null,
) {
    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.lumaIconPostProcess(enabled = forceEnhance),
    )
}

/**
 * Animated diagonal specular sheen beam for primary CTAs, Hero actions, and Modo Máximo surfaces.
 * Automatically disables itself in MINIMAL / SUBTLE extravagance, INSTANT motion, reduceMotion, or when lifecycle is paused.
 */
fun Modifier.lumaSpecularSheen(
    accentColor: Color,
    cornerRadius: Dp = 14.dp,
    enabled: Boolean? = null,
): Modifier = composed {
    val visualConfig = LocalLumaVisualConfig.current
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val shouldRun = (enabled ?: true) &&
        lifecycleState.isAtLeast(Lifecycle.State.STARTED) &&
        !visualConfig.reduceMotion &&
        visualConfig.enableGpuShaders &&
        visualConfig.showGlassSpecularHighlight &&
        visualConfig.motionProfile != MotionProfile.INSTANT &&
        visualConfig.animationExtravagance == AnimationExtravaganceLevel.EXTRAVAGANT

    if (!shouldRun) return@composed this

    val durationMs = (3200f / visualConfig.animationSpeedScale.coerceIn(0.5f, 1.8f))
        .toInt()
        .coerceIn(1800, 5200)

    val transition = rememberInfiniteTransition(label = "luma_specular_sheen")
    val sweep by transition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sheen_progress",
    )

    this.drawWithContent {
        drawContent()
        val beamStartX = size.width * sweep - size.height * 0.45f
        val beamEndX = beamStartX + size.width * 0.42f
        val radiusPx = cornerRadius.toPx()
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = if (visualConfig.enableMaxRenderMode) 0.22f else 0.14f),
                    accentColor.copy(alpha = 0.12f),
                    Color.Transparent,
                ),
                start = Offset(beamStartX, 0f),
                end = Offset(beamEndX, size.height),
            ),
            cornerRadius = CornerRadius(radiusPx, radiusPx),
        )
    }
}

/**
 * Staggered entrance reveal for poster cards and summary tiles.
 * Respects `AnimationExtravaganceLevel` and `MotionProfile`, and caps delay at index 8
 * so deep scrolling never stalls.
 */
fun Modifier.lumaStaggeredEntrance(
    index: Int,
): Modifier = composed {
    val visualConfig = LocalLumaVisualConfig.current
    val shouldAnimate = visualConfig.motionProfile != MotionProfile.INSTANT &&
        visualConfig.animationExtravagance.ordinal >= AnimationExtravaganceLevel.ELEGANT.ordinal

    if (!shouldAnimate) return@composed this

    val cappedIndex = index.coerceIn(0, 8)
    val progress = remember { Animatable(0f) }

    LaunchedEffect(cappedIndex) {
        if (cappedIndex > 0) {
            delay(cappedIndex * 24L)
        }
        progress.animateTo(
            targetValue = 1f,
            animationSpec = LumaTransitions.floatSpec(
                config = visualConfig,
                baseMs = 260,
                dampingRatio = if (visualConfig.animationExtravagance == AnimationExtravaganceLevel.EXTRAVAGANT) 0.72f else 0.84f,
                stiffness = 380f,
            ),
        )
    }

    val p = progress.value
    val startScale = if (visualConfig.animationExtravagance == AnimationExtravaganceLevel.EXTRAVAGANT) 0.93f else 0.97f
    val startOffset = if (visualConfig.animationExtravagance == AnimationExtravaganceLevel.EXTRAVAGANT) 22f else 10f

    this.graphicsLayer {
        alpha = p.coerceIn(0f, 1f)
        val s = startScale + (1f - startScale) * p
        scaleX = s
        scaleY = s
        translationY = (1f - p) * startOffset
    }
}

/**
 * Real-time GPU backdrop blur modifier for modal/overlay background layers (Android 12+ / API 31+).
 * Automatically turns off in AMOLED_PURE, BATTERY_SAVER, LOW tier, or when GPU shaders are disabled.
 */
fun Modifier.lumaLiveOverlayBlur(
    active: Boolean,
    radiusPx: Float = 26f,
): Modifier = composed {
    val visualConfig = LocalLumaVisualConfig.current
    val allowed = active &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        visualConfig.enableGpuShaders &&
        visualConfig.backdropMode != AppBackdropMode.AMOLED_PURE &&
        visualConfig.animationExtravagance.ordinal >= AnimationExtravaganceLevel.ELEGANT.ordinal

    if (!allowed) return@composed this

    val clampedRadius = (radiusPx * visualConfig.glassBlurIntensity).coerceIn(6f, 44f)
    this.graphicsLayer {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            renderEffect = RenderEffect
                .createBlurEffect(clampedRadius, clampedRadius, Shader.TileMode.CLAMP)
                .asComposeRenderEffect()
        }
    }
}

/**
 * Animated odometer/vertical roll text for live stats counters and hardware telemetry.
 */
@Composable
fun AnimatedOdometerText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
    maxLines: Int = 1,
) {
    val visualConfig = LocalLumaVisualConfig.current
    val useOdometer = visualConfig.motionProfile != MotionProfile.INSTANT &&
        visualConfig.animationExtravagance.ordinal >= AnimationExtravaganceLevel.ELEGANT.ordinal

    if (!useOdometer) {
        Text(
            text = text,
            modifier = modifier,
            color = color,
            style = style,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
        )
        return
    }

    AnimatedContent(
        targetState = text,
        transitionSpec = {
            val dur = if (visualConfig.animationExtravagance == AnimationExtravaganceLevel.EXTRAVAGANT) 240 else 170
            (fadeIn(tween(dur)) + slideInVertically(spring(dampingRatio = 0.82f)) { it / 3 }) togetherWith
                (fadeOut(tween(dur / 2)) + slideOutVertically(tween(dur)) { -it / 3 })
        },
        label = "odometer_text",
        modifier = modifier,
    ) { value ->
        Text(
            text = value,
            color = color,
            style = style,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun LumaLoadingIndicator(
    modifier: Modifier = Modifier,
    color: Color = LocalLumaVisualConfig.current.accentColor,
) {
    val visualConfig = LocalLumaVisualConfig.current
    when (visualConfig.loadingAnimationStyle) {
        LoadingAnimationStyle.NONE -> Unit
        LoadingAnimationStyle.CIRCULAR -> {
            CircularProgressIndicator(
                color = color,
                strokeWidth = 2.5.dp,
                modifier = modifier.size(22.dp),
            )
        }
        LoadingAnimationStyle.LINES -> {
            LinearProgressIndicator(
                color = color,
                trackColor = visualConfig.trackSubtle,
                modifier = modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(4.dp)),
            )
        }
        LoadingAnimationStyle.SKELETON -> {
            val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
            val alpha = if (lifecycleState.isAtLeast(Lifecycle.State.STARTED) && !visualConfig.reduceMotion) {
                val inf = rememberInfiniteTransition(label = "skeleton_pulse")
                val pulse by inf.animateFloat(
                    initialValue = 0.25f,
                    targetValue = 0.65f,
                    animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
                    label = "skeleton_alpha",
                )
                pulse
            } else {
                0.35f
            }
            Row(
                modifier = modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(visualConfig.controlCornerRadiusDp.dp))
                        .background(color.copy(alpha = alpha)),
                )
                Box(
                    modifier = Modifier
                        .weight(0.55f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(visualConfig.controlCornerRadiusDp.dp))
                        .background(visualConfig.secondaryAccentColor.copy(alpha = alpha * 0.75f)),
                )
            }
        }
    }
}

