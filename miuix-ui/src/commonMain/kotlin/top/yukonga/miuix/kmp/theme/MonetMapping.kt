// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.materialkolor.hct.Hct

/**
 * A data class representing the Monet color roles.
 */
internal data class MonetRoles(
    val primary: Color,
    val onPrimary: Color,
    val primaryFixed: Color,
    val onPrimaryFixed: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val outline: Color,
    val outlineVariant: Color,
    val onSurfaceVariant: Color,
)

/** Composites a foreground color over a background color using alpha blending.
 *
 * @param fg The foreground color.
 * @param bg The background color.
 * @return The resulting color after compositing.
 */
private fun compositeOver(fg: Color, bg: Color): Color {
    val fa = fg.alpha
    val ba = bg.alpha
    val outA = fa + ba * (1f - fa)
    if (outA == 0f) return Color(0f, 0f, 0f, 0f)
    val r = (fg.red * fa + bg.red * ba * (1f - fa)) / outA
    val g = (fg.green * fa + bg.green * ba * (1f - fa)) / outA
    val b = (fg.blue * fa + bg.blue * ba * (1f - fa)) / outA
    return Color(r, g, b, outA)
}

/** Composites a foreground color over a background color and returns an opaque color.
 *
 * @param fg The foreground color.
 * @param bg The background color.
 * @return The resulting opaque color after compositing.
 */
private fun opaqueOver(fg: Color, bg: Color): Color {
    val c = compositeOver(fg, bg)
    return Color(c.red, c.green, c.blue, 1f)
}

/** Ensures that the foreground color is opaque over the background color.
 *
 * @param fg The foreground color.
 * @param bg The background color.
 * @return The resulting opaque color.
 */
private fun ensureOpaqueOver(fg: Color, bg: Color): Color = if (fg.alpha >= 1f) fg else opaqueOver(fg, bg)

/** Maps Monet color roles to MIUIX color scheme.
 *
 * This function flattens colors with alpha transparency over appropriate background colors
 * to ensure all colors in the resulting [Colors] are opaque.
 *
 * @param roles The Monet color roles.
 * @param dark Whether the color scheme is for dark mode.
 * @param enhanceContrast Whether to use high-contrast tones for foregrounds and outlines.
 * @return The mapped MIUIX [Colors].
 */
internal fun mapMd3RolesToMiuixColorsCommon(
    roles: MonetRoles,
    dark: Boolean,
    enhanceContrast: Boolean,
): Colors {
    val contrast = if (enhanceContrast) {
        val reference = if (dark) highContrastDarkColorScheme() else highContrastLightColorScheme()
        MonetContrastForegrounds(
            content = roles.onSurface.withToneOf(reference.onSurface),
            disabledContent = roles.onSurfaceVariant.withToneOf(reference.disabledOnSurface),
        )
    } else {
        null
    }
    val baseSurface = roles.surface
    val baseSurfaceContainerHigh = roles.surfaceContainerHigh
    val onSurfaceSecondaryOpaque = contrast?.content ?: ensureOpaqueOver(roles.onSurface.copy(alpha = 0.8f), baseSurface)
    val onSurfaceContainerHighOpaque = contrast?.content ?: ensureOpaqueOver(roles.onSurface.copy(alpha = 0.8f), baseSurfaceContainerHigh)
    val sliderBackground = ensureOpaqueOver(roles.primary.copy(alpha = 0.2f), baseSurface)
    val disabledPrimaryOpaque = if (enhanceContrast) {
        roles.surfaceContainerHigh
    } else {
        ensureOpaqueOver(roles.primary.copy(alpha = 0.38f), baseSurface)
    }
    val disabledOnPrimaryOpaque = contrast?.disabledContent ?: ensureOpaqueOver(roles.onPrimary.copy(alpha = 0.38f), disabledPrimaryOpaque)
    val disabledOnPrimaryButtonOpaque = contrast?.disabledContent ?: ensureOpaqueOver(roles.onPrimary.copy(alpha = 0.6f), disabledPrimaryOpaque)
    val disabledPrimarySliderOpaque = contrast?.disabledContent ?: ensureOpaqueOver(roles.primary.copy(alpha = 0.38f), baseSurface)
    val disabledSecondaryOpaque = if (enhanceContrast) {
        roles.surfaceContainerHighest
    } else {
        ensureOpaqueOver(roles.outlineVariant.copy(alpha = 0.5f), baseSurface)
    }
    val disabledOnSecondaryOpaque = contrast?.disabledContent ?: ensureOpaqueOver(roles.onSurface.copy(alpha = 0.38f), disabledSecondaryOpaque)
    val disabledSecondaryVariantOpaque = if (enhanceContrast) {
        roles.surfaceContainerHigh
    } else {
        ensureOpaqueOver(roles.surfaceContainerHigh.copy(alpha = 0.6f), baseSurface)
    }
    val disabledOnSecondaryVariantOpaque = contrast?.disabledContent ?: ensureOpaqueOver(roles.onSurface.copy(alpha = 0.38f), disabledSecondaryVariantOpaque)

    return Colors(
        primary = roles.primary,
        onPrimary = roles.onPrimary,
        primaryVariant = roles.primaryFixed,
        onPrimaryVariant = roles.onPrimaryFixed,
        error = roles.error,
        onError = roles.onError,
        errorContainer = roles.errorContainer,
        onErrorContainer = roles.onErrorContainer,
        disabledPrimary = disabledPrimaryOpaque,
        disabledOnPrimary = disabledOnPrimaryOpaque,
        disabledPrimaryButton = disabledPrimaryOpaque,
        disabledOnPrimaryButton = disabledOnPrimaryButtonOpaque,
        disabledPrimarySlider = disabledPrimarySliderOpaque,
        primaryContainer = roles.primaryContainer,
        onPrimaryContainer = roles.onPrimaryContainer,
        secondary = roles.outlineVariant,
        onSecondary = contrast?.content ?: roles.outline,
        secondaryVariant = roles.surfaceContainerHigh,
        onSecondaryVariant = contrast?.content ?: roles.onSurface,
        disabledSecondary = disabledSecondaryOpaque,
        disabledOnSecondary = disabledOnSecondaryOpaque,
        disabledSecondaryVariant = disabledSecondaryVariantOpaque,
        disabledOnSecondaryVariant = disabledOnSecondaryVariantOpaque,
        secondaryContainer = roles.secondaryContainer,
        onSecondaryContainer = contrast?.content ?: roles.onSecondaryContainer,
        secondaryContainerVariant = roles.surfaceContainerHighest,
        onSecondaryContainerVariant = contrast?.content ?: roles.onSurfaceVariant,
        tertiaryContainer = roles.tertiaryContainer,
        onTertiaryContainer = roles.onTertiaryContainer,
        tertiaryContainerVariant = roles.onTertiaryContainer,
        background = roles.background,
        onBackground = contrast?.content ?: roles.onBackground,
        onBackgroundVariant = contrast?.content ?: roles.primary,
        surface = roles.surface,
        onSurface = contrast?.content ?: roles.onSurface,
        surfaceVariant = roles.surfaceVariant,
        onSurfaceSecondary = onSurfaceSecondaryOpaque,
        onSurfaceVariantSummary = contrast?.content ?: roles.onSurfaceVariant,
        onSurfaceVariantActions = contrast?.content ?: roles.onSurfaceVariant,
        disabledOnSurface = contrast?.disabledContent ?: roles.onSurface,
        surfaceContainer = roles.surfaceContainer,
        onSurfaceContainer = contrast?.content ?: roles.onSurface,
        onSurfaceContainerVariant = contrast?.content ?: roles.onSurfaceVariant,
        surfaceContainerHigh = roles.surfaceContainerHigh,
        onSurfaceContainerHigh = onSurfaceContainerHighOpaque,
        surfaceContainerHighest = roles.surfaceContainerHighest,
        onSurfaceContainerHighest = contrast?.content ?: roles.onSurface,
        outline = contrast?.disabledContent ?: roles.outline,
        dividerLine = contrast?.disabledContent ?: roles.outlineVariant,
        windowDimming = if (dark) Color.Black.copy(alpha = 0.6f) else Color.Black.copy(alpha = 0.3f),
        sliderKeyPoint = roles.primary,
        sliderKeyPointForeground = roles.surfaceContainerHigh,
        sliderBackground = sliderBackground,
    )
}

private data class MonetContrastForegrounds(
    val content: Color,
    val disabledContent: Color,
)

private fun Color.withToneOf(reference: Color): Color {
    val source = Hct.fromInt(toArgb())
    val tone = Hct.fromInt(reference.toArgb()).tone
    return Color(Hct.from(source.hue, source.chroma, tone).toInt())
}
