package com.example.ui.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.model.AmbientEffectLevel
import com.example.core.model.AnimationCurvePreset
import com.example.core.model.AnimationSpeedPreset
import com.example.core.model.AppBackdropMode
import com.example.core.model.AppFontPreset
import com.example.core.model.AppFontWeightPreset
import com.example.core.model.AppThemePolarity
import com.example.core.model.CardSelectionEffect
import com.example.core.model.GlobalAccentPreset
import com.example.core.model.LoadingAnimationStyle
import com.example.core.model.PageTransitionType
import com.example.core.model.SettingRuleKey
import com.example.core.model.TactileFeedbackMode
import com.example.core.model.WindowOpenStyle
import com.example.ui.theme.DynamicColorEngine
import com.example.ui.theme.LocalLumaVisualConfig

@Composable
internal fun AppearanceSubpage(
    state: LibraryUiState,
    viewModel: LibraryViewModel,
    onBack: () -> Unit,
) {
    val resolved = state.resolvedSettings
    val raw = resolved.raw
    val effective = resolved.effective
    val visualConfig = LocalLumaVisualConfig.current
    val accent = visualConfig.accentColor

    SubpageHeader(title = "Apariencia y estilos", onBack = onBack)

    AppearanceLivePreview(
        catalogTitles = state.catalogTitles,
        resolvedSettings = resolved,
    )

    VisualStyleCatalogSection(
        raw = raw,
        accent = accent,
        onApplyPreset = viewModel::applyVisualThemePreset,
        onToggleLockPolarity = viewModel::updateLockThemePolarityOnPreset,
        onToggleLockAccent = viewModel::updateLockAccentOnPreset,
        onToggleLockMotion = viewModel::updateLockMotionOnPreset,
    )

    // 2. Fondo y Color de Acento
    SettingsSectionCard(title = "Fondo y color de acento") {
        Text("Tema de interfaz", style = MaterialTheme.typography.bodySmall, color = visualConfig.inkSecondary)
        SegmentedOptionRow(
            options = AppThemePolarity.entries,
            selected = effective.themePolarity,
            labelOf = { it.label },
            onSelect = viewModel::updateThemePolarity,
            tagPrefix = "theme_polarity",
        )

        Text("Fondo independiente (10 lienzos)", style = MaterialTheme.typography.bodySmall, color = visualConfig.inkSecondary)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppBackdropMode.entries.forEach { mode ->
                val isSelected = raw.backdropMode == mode
                Surface(
                    modifier = Modifier
                        .width(126.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { viewModel.updateBackdropMode(mode) }
                        .testTag("backdrop_mode_${mode.name.lowercase()}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) accent.copy(alpha = 0.14f) else visualConfig.subtleSurfaceFill,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) accent else visualConfig.subtleBorderColor,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .sizeIn(minHeight = 28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(mode.gradientStartHex), Color(mode.gradientEndHex)),
                                    ),
                                )
                                .border(1.dp, visualConfig.subtleBorderColor, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.TopEnd,
                        ) {
                            if (mode.hasTexture) {
                                Text(
                                    text = ">2K",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                )
                            }
                        }
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (isSelected) accent else visualConfig.inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = mode.appearanceDesc,
                            style = MaterialTheme.typography.labelSmall,
                            color = visualConfig.inkTertiary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        SettingSliderRow(
            label = "Intensidad de textura y profundidad",
            valueText = "${(effective.backdropIntensity * 100).toInt()}%",
            value = raw.backdropIntensity,
            range = 0f..1f,
            accent = accent,
            onValueChange = viewModel::updateBackdropIntensity,
            testTag = "slider_backdrop_intensity",
        )

        Text("Color de acento principal", style = MaterialTheme.typography.bodySmall, color = visualConfig.inkSecondary)
        AccentColorRow(
            selected = raw.accentPreset,
            includeDynamic = true,
            dynamicSeed = visualConfig.dynamicSeedColor,
            isLight = visualConfig.isLight,
            onSelect = viewModel::updateAccentPreset,
            tagPrefix = "accent",
        )

        SettingSwitchRow(
            title = "Paleta dual armónica",
            subtitle = "Combina color principal en controles con un color secundario en reflejos y halos",
            checked = effective.enableDualPalette,
            accent = accent,
            onCheckedChange = viewModel::updateEnableDualPalette,
            testTag = "switch_dual_palette",
        )

        if (effective.enableDualPalette) {
            Text("Acento secundario (halos y reflejos)", style = MaterialTheme.typography.bodySmall, color = visualConfig.inkSecondary)
            AccentColorRow(
                selected = raw.secondaryAccentPreset,
                includeDynamic = false,
                dynamicSeed = visualConfig.dynamicSeedColor,
                isLight = visualConfig.isLight,
                onSelect = viewModel::updateSecondaryAccentPreset,
                tagPrefix = "secondary_accent",
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(visualConfig.buttonCornerRadiusDp.dp),
            color = accent.copy(alpha = 0.10f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.24f)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(accent, visualConfig.secondaryAccentColor)),
                        ),
                )
                Column(modifier = Modifier.weight(1f)) {
                    val secLabel = if (effective.enableDualPalette) {
                        " + ${raw.secondaryAccentPreset?.label ?: "Armónico"}"
                    } else {
                        " • Monocromo"
                    }
                    Text(
                        text = "${raw.accentPreset.label}$secLabel",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = visualConfig.inkPrimary,
                    )
                    Text(
                        text = raw.accentPreset.moodSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = visualConfig.inkSecondary,
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = visualConfig.secondaryAccentColor,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }

    // 3. Material de Cristal y Halo Ambiental
    SettingsSectionCard(title = "Material de cristal y halo ambiental") {
        SettingSliderRow(
            label = "Opacidad de superficies",
            valueText = if (effective.glassCardOpacity >= 0.99f) "100% (Mate)" else "${(effective.glassCardOpacity * 100).toInt()}%",
            value = raw.glassCardOpacity,
            range = 0.30f..1.0f,
            accent = accent,
            onValueChange = viewModel::updateGlassCardOpacity,
            testTag = "slider_glass_opacity",
        )
        SettingSliderRow(
            label = "Desenfoque de cristal",
            valueText = "${effective.glassBlurDp} dp",
            value = raw.glassBlurDp.toFloat(),
            range = 0f..24f,
            accent = accent,
            enabled = resolved.isEnabled(SettingRuleKey.GLASS_BLUR),
            ruleReason = resolved.reason(SettingRuleKey.GLASS_BLUR),
            onValueChange = { viewModel.updateGlassBlurDp(it.toInt()) },
            testTag = "slider_glass_blur",
        )
        SettingSliderRow(
            label = "Brillo de bordes",
            valueText = "${(effective.glassBorderOpacity * 100).toInt()}%",
            value = raw.glassBorderOpacity,
            range = 0f..0.50f,
            accent = accent,
            onValueChange = viewModel::updateGlassBorderOpacity,
            testTag = "slider_glass_border",
        )
        SettingSliderRow(
            label = "Grosor de bordes",
            valueText = "${String.format(java.util.Locale.US, "%.1f", effective.glassBorderWidthDp)} dp",
            value = raw.glassBorderWidthDp,
            range = 0f..2.0f,
            accent = accent,
            onValueChange = viewModel::updateGlassBorderWidthDp,
            testTag = "slider_glass_border_width",
        )
        SettingSliderRow(
            label = "Intensidad de sombras",
            valueText = "${(effective.glassShadowIntensity * 100).toInt()}%",
            value = raw.glassShadowIntensity,
            range = 0f..1f,
            accent = accent,
            onValueChange = viewModel::updateGlassShadowIntensity,
            testTag = "slider_glass_shadows",
        )
        SettingSliderRow(
            label = "Reflejo especular",
            valueText = "${(effective.glassSpecularIntensity * 100).toInt()}%",
            value = raw.glassSpecularIntensity,
            range = 0f..1f,
            accent = accent,
            onValueChange = viewModel::updateGlassSpecularIntensity,
            testTag = "slider_specular_intensity",
        )
        SettingSliderRow(
            label = "Resplandor ambiental (Halo)",
            valueText = "${(effective.ambientGlowIntensity * 100).toInt()}%",
            value = raw.ambientGlowIntensity,
            range = 0f..1.4f,
            accent = accent,
            enabled = resolved.isEnabled(SettingRuleKey.AMBIENT_GLOW),
            ruleReason = resolved.reason(SettingRuleKey.AMBIENT_GLOW),
            onValueChange = viewModel::updateAmbientGlowIntensity,
            testTag = "slider_ambient_glow",
        )
        SettingSwitchRow(
            title = "Halo solo en elementos seleccionados",
            subtitle = "Conserva el fondo oscuro y enciende el resplandor únicamente en tarjetas activas",
            checked = effective.haloOnlyOnSelected,
            accent = accent,
            onCheckedChange = viewModel::updateHaloOnlyOnSelected,
            testTag = "switch_halo_selected_only",
        )
    }

    // 4. Curvatura y Geometría
    SettingsSectionCard(title = "Curvatura y geometría") {
        Text("Preajustes rápidos de esquinas", style = MaterialTheme.typography.bodySmall, color = visualConfig.inkSecondary)
        SegmentedOptionRow(
            options = listOf(8, 12, 16, 20, 24),
            selected = raw.cardCornerRadiusDp,
            labelOf = { "$it dp" },
            onSelect = viewModel::updateAllCornerRadiiPreset,
            tagPrefix = "corner_preset",
        )
        SettingSliderRow(
            label = "Tarjetas y pósters",
            valueText = "${effective.cardCornerRadiusDp} dp",
            value = raw.cardCornerRadiusDp.toFloat(),
            range = 6f..28f,
            accent = accent,
            onValueChange = { viewModel.updateCardCornerRadiusDp(it.toInt()) },
            testTag = "slider_card_radius",
        )
        SettingSliderRow(
            label = "Botones",
            valueText = "${effective.buttonCornerRadiusDp} dp",
            value = raw.buttonCornerRadiusDp.toFloat(),
            range = 4f..28f,
            accent = accent,
            onValueChange = { viewModel.updateButtonCornerRadiusDp(it.toInt()) },
            testTag = "slider_button_radius",
        )
        SettingSliderRow(
            label = "Ventanas y paneles",
            valueText = "${effective.windowCornerRadiusDp} dp",
            value = raw.windowCornerRadiusDp.toFloat(),
            range = 8f..32f,
            accent = accent,
            onValueChange = { viewModel.updateWindowCornerRadiusDp(it.toInt()) },
            testTag = "slider_window_radius",
        )
        SettingSliderRow(
            label = "Controles e indicadores",
            valueText = "${effective.controlCornerRadiusDp} dp",
            value = raw.controlCornerRadiusDp.toFloat(),
            range = 4f..24f,
            accent = accent,
            onValueChange = { viewModel.updateControlCornerRadiusDp(it.toInt()) },
            testTag = "slider_control_radius",
        )
    }

    // 5. Tipografía
    SettingsSectionCard(title = "Tipografía") {
        Text("Familia tipográfica", style = MaterialTheme.typography.bodySmall, color = visualConfig.inkSecondary)
        SegmentedOptionRow(
            options = AppFontPreset.entries,
            selected = raw.fontPreset,
            labelOf = { it.label },
            onSelect = viewModel::updateFontPreset,
            tagPrefix = "font_preset",
        )
        Text("Grosor del texto", style = MaterialTheme.typography.bodySmall, color = visualConfig.inkSecondary)
        SegmentedOptionRow(
            options = AppFontWeightPreset.entries,
            selected = raw.fontWeightPreset,
            labelOf = { it.label },
            onSelect = viewModel::updateFontWeightPreset,
            tagPrefix = "font_weight",
        )
        SettingSliderRow(
            label = "Tamaño de texto",
            valueText = "${(effective.uiTextScale * 100).toInt()}%",
            value = raw.uiTextScale,
            range = 0.85f..1.20f,
            accent = accent,
            onValueChange = viewModel::updateUiTextScale,
            testTag = "slider_ui_text_scale",
        )
    }

    // 6. Animaciones y Transiciones Independientes
    SettingsSectionCard(title = "Animaciones y transiciones") {
        SettingSwitchRow(
            title = "Reducir movimiento",
            subtitle = "Suaviza desplazamientos y pausa efectos ambientales continuos",
            checked = effective.reduceMotion,
            accent = accent,
            onCheckedChange = viewModel::updateReduceMotion,
            testTag = "switch_reduce_motion",
        )

        Text("Velocidad", style = MaterialTheme.typography.bodySmall, color = visualConfig.inkSecondary)
        SegmentedOptionRow(
            options = AnimationSpeedPreset.entries,
            selected = raw.animationSpeedPreset,
            labelOf = { "${it.label} (${it.durationMs}ms)" },
            onSelect = viewModel::updateAnimationSpeedPreset,
            enabled = resolved.isEnabled(SettingRuleKey.ANIMATION_SPEED),
            ruleReason = resolved.reason(SettingRuleKey.ANIMATION_SPEED),
            tagPrefix = "anim_speed_preset",
        )

        Text("Transición de páginas", style = MaterialTheme.typography.bodySmall, color = visualConfig.inkSecondary)
        SegmentedOptionRow(
            options = PageTransitionType.entries,
            selected = effective.pageTransitionType,
            labelOf = { it.label },
            onSelect = viewModel::updatePageTransitionType,
            tagPrefix = "page_transition",
        )

        Text("Efecto al seleccionar tarjeta", style = MaterialTheme.typography.bodySmall, color = visualConfig.inkSecondary)
        SegmentedOptionRow(
            options = CardSelectionEffect.entries,
            selected = effective.cardSelectionEffect,
            labelOf = { it.label },
            onSelect = viewModel::updateCardSelectionEffect,
            tagPrefix = "card_selection_effect",
        )

        Text("Efectos ambientales de fondo", style = MaterialTheme.typography.bodySmall, color = visualConfig.inkSecondary)
        SegmentedOptionRow(
            options = AmbientEffectLevel.entries,
            selected = effective.ambientEffectLevel,
            labelOf = { it.label },
            onSelect = viewModel::updateAmbientEffectLevel,
            tagPrefix = "ambient_effect_level",
        )

        Text("Curva de movimiento", style = MaterialTheme.typography.bodySmall, color = visualConfig.inkSecondary)
        SegmentedOptionRow(
            options = AnimationCurvePreset.entries,
            selected = raw.animationCurve,
            labelOf = { it.label },
            onSelect = viewModel::updateAnimationCurve,
            enabled = resolved.isEnabled(SettingRuleKey.ANIMATION_CURVE),
            ruleReason = resolved.reason(SettingRuleKey.ANIMATION_CURVE),
            tagPrefix = "animation_curve",
        )

        Text("Respuesta táctil", style = MaterialTheme.typography.bodySmall, color = visualConfig.inkSecondary)
        SegmentedOptionRow(
            options = TactileFeedbackMode.entries,
            selected = effective.tactileFeedbackMode,
            labelOf = { it.label },
            onSelect = viewModel::updateTactileFeedbackMode,
            tagPrefix = "tactile_feedback",
        )

        Text("Animación de carga", style = MaterialTheme.typography.bodySmall, color = visualConfig.inkSecondary)
        SegmentedOptionRow(
            options = LoadingAnimationStyle.entries,
            selected = effective.loadingAnimationStyle,
            labelOf = { it.label },
            onSelect = viewModel::updateLoadingAnimationStyle,
            tagPrefix = "loading_anim_style",
        )

        Text("Apertura de ventanas", style = MaterialTheme.typography.bodySmall, color = visualConfig.inkSecondary)
        SegmentedOptionRow(
            options = WindowOpenStyle.entries,
            selected = effective.windowOpenStyle,
            labelOf = { it.label },
            onSelect = viewModel::updateWindowOpenStyle,
            tagPrefix = "window_open_style",
        )
    }

    OutlinedButton(
        onClick = viewModel::resetAppearanceToDefaults,
        border = BorderStroke(1.dp, visualConfig.subtleBorderColor),
        modifier = Modifier
            .fillMaxWidth()
            .sizeIn(minHeight = 48.dp)
            .testTag("reset_appearance_defaults_button"),
    ) {
        Icon(
            imageVector = Icons.Rounded.RestartAlt,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Restaurar solo apariencia por defecto",
            color = accent,
        )
    }
}

@Composable
private fun AccentColorRow(
    selected: GlobalAccentPreset?,
    includeDynamic: Boolean,
    dynamicSeed: Color,
    isLight: Boolean,
    onSelect: (GlobalAccentPreset) -> Unit,
    tagPrefix: String,
) {
    val visualConfig = LocalLumaVisualConfig.current
    val items = if (includeDynamic) {
        GlobalAccentPreset.entries
    } else {
        GlobalAccentPreset.entries.filter { it != GlobalAccentPreset.DYNAMIC_POSTER }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items.forEach { preset ->
            val dualPair = DynamicColorEngine.resolveDualAccentPair(
                preset = preset,
                dynamicPosterAccent = dynamicSeed,
                isLight = isLight,
            )
            val isSelected = selected == preset
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .sizeIn(minWidth = 60.dp, minHeight = 62.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (isSelected) dualPair.primary.copy(alpha = 0.12f) else Color.Transparent,
                    )
                    .clickable { onSelect(preset) }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("${tagPrefix}_${preset.name.lowercase()}"),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (preset == GlobalAccentPreset.DYNAMIC_POSTER) {
                                Brush.sweepGradient(
                                    listOf(
                                        dualPair.primary,
                                        dualPair.secondaryGlow,
                                        visualConfig.amberAccent,
                                        dualPair.primary,
                                    ),
                                )
                            } else {
                                Brush.linearGradient(listOf(dualPair.primary, dualPair.secondaryGlow))
                            },
                        )
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) visualConfig.inkPrimary else visualConfig.subtleBorderColor,
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = dualPair.onPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Text(
                    text = preset.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    ),
                    color = if (isSelected) visualConfig.inkPrimary else visualConfig.inkSecondary,
                    maxLines = 1,
                )
            }
        }
    }
}
