// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.theme

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import top.yukonga.miuix.kmp.utils.MiuixIndication
import top.yukonga.miuix.kmp.utils.MiuixOverscrollFactory

/**
 * The Miuix theme that provides color and text styles for the Miuix components.
 * This theme supports dynamic color schemes through the [ThemeController].
 *
 * @param controller The [ThemeController] that controls the current color scheme.
 * @param textStyles The text styles for the Miuix components.
 * @param content The content of the Miuix theme.
 */
@Composable
fun MiuixTheme(
    controller: ThemeController,
    textStyles: TextStyles = MiuixTheme.textStyles,
    content: @Composable () -> Unit,
) {
    val rawColors = controller.currentColors()
    val miuixColors = remember { rawColors.copy() }.apply { updateColorsFrom(rawColors) }
    val miuixTextStyles = remember { textStyles.copy() }.apply { updateTextStylesFrom(textStyles) }
    val miuixIndication = remember(miuixColors.onBackground) { MiuixIndication(color = miuixColors.onBackground) }
    CompositionLocalProvider(
        LocalColors provides miuixColors,
        LocalTextStyles provides miuixTextStyles,
        LocalIndication provides miuixIndication,
        LocalContentColor provides miuixColors.onBackground,
        LocalColorSchemeMode provides controller.colorSchemeMode,
        LocalAccessibility provides controller.accessibility,
        LocalOverscrollFactory provides MiuixOverscrollFactory,
    ) {
        content()
    }
}

/**
 * The Miuix theme that provides color and text styles for the Miuix components.
 * This theme uses the provided [colors] and [textStyles].
 *
 * @param colors The color scheme for the Miuix components.
 * @param textStyles The text styles for the Miuix components.
 * @param content The content of the Miuix theme.
 */
@Composable
fun MiuixTheme(
    colors: Colors = MiuixTheme.colorScheme,
    textStyles: TextStyles = MiuixTheme.textStyles,
    content: @Composable () -> Unit,
) {
    val miuixColors = remember { colors.copy() }.apply { updateColorsFrom(colors) }
    val miuixTextStyles = remember { textStyles.copy() }.apply { updateTextStylesFrom(textStyles) }
    val miuixIndication = remember(miuixColors.onBackground) { MiuixIndication(color = miuixColors.onBackground) }
    CompositionLocalProvider(
        LocalColors provides miuixColors,
        LocalTextStyles provides miuixTextStyles,
        LocalIndication provides miuixIndication,
        LocalOverscrollFactory provides MiuixOverscrollFactory,
    ) {
        content()
    }
}

object MiuixTheme {
    val colorScheme: Colors
        @Composable @ReadOnlyComposable
        get() = LocalColors.current

    val textStyles: TextStyles
        @Composable @ReadOnlyComposable
        get() = LocalTextStyles.current

    val colorSchemeMode: ColorSchemeMode?
        @Composable @ReadOnlyComposable
        get() = LocalColorSchemeMode.current

    val isDynamicColor: Boolean
        @Composable @ReadOnlyComposable
        get() = when (colorSchemeMode) {
            ColorSchemeMode.MonetSystem,
            ColorSchemeMode.MonetLight,
            ColorSchemeMode.MonetDark,
            -> true

            else -> false
        }

    val accessibility: AccessibilityOptions
        @Composable @ReadOnlyComposable
        get() = LocalAccessibility.current
}

/**
 * Independent visual accessibility options for Miuix components.
 *
 * @param showBorders Draws additional outlines on supported components.
 * @param enhanceContrast Uses higher-contrast theme colors and component foregrounds.
 * @param showStateIndicators Adds shape-based state cues to switches and disabled unchecked checkboxes.
 */
@Immutable
data class AccessibilityOptions(
    val showBorders: Boolean = false,
    val enhanceContrast: Boolean = false,
    val showStateIndicators: Boolean = false,
)

private val LocalAccessibility = staticCompositionLocalOf { AccessibilityOptions() }

@Composable
@ReadOnlyComposable
internal fun Color.orThemeOutline(): Color = if (this == Color.Unspecified) MiuixTheme.colorScheme.outline else this
