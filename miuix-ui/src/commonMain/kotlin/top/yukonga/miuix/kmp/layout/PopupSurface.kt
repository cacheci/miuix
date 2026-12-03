// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.layout

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.squircle.addSquircleRect
import top.yukonga.miuix.kmp.squircle.isSquircleEnabled
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.orThemeOutline

private val PopupBorderWidth = 1.dp

@Composable
internal fun resolvePopupBorder(width: Dp?, color: Color): PopupBorder? {
    val resolvedWidth = width ?: if (MiuixTheme.accessibility.showBorders) PopupBorderWidth else return null
    return if (resolvedWidth > 0.dp) PopupBorder(resolvedWidth, color.orThemeOutline()) else null
}

internal data class PopupBorder(val width: Dp, val color: Color)

@Composable
internal fun Modifier.popupSurface(
    color: Color,
    cornerRadius: Dp,
    border: PopupBorder?,
    openBottom: Boolean = false,
): Modifier {
    if (border == null) {
        return if (openBottom) {
            squircleSurface(color, cornerRadius, cornerRadius, 0.dp, 0.dp)
        } else {
            squircleSurface(color, cornerRadius)
        }
    }

    val squircleEnabled = isSquircleEnabled()
    return drawWithCache {
        val rounded = Path().apply {
            addSquircleRect(size.width, size.height, cornerRadius.toPx(), squircleEnabled = squircleEnabled)
        }
        val outline = if (openBottom) {
            val lowerHalf = Path().apply {
                // Extend the sides past the clip so the sheet has no bottom stroke.
                addRect(Rect(0f, size.height / 2f, size.width, size.height + 2 * border.width.toPx()))
            }
            Path.combine(PathOperation.Union, rounded, lowerHalf)
        } else {
            rounded
        }
        onDrawWithContent {
            if (openBottom) {
                clipRect { this@onDrawWithContent.drawPopupSurface(outline, color, border) }
            } else {
                drawPopupSurface(outline, color, border)
            }
        }
    }
}

internal fun ContentDrawScope.drawPopupSurface(
    outline: Path,
    color: Color,
    border: PopupBorder?,
    clipContent: Boolean = true,
) {
    drawPath(outline, color)
    if (clipContent) {
        clipPath(outline) { this@drawPopupSurface.drawContent() }
    } else {
        drawContent()
    }
    if (border != null) {
        // The clip keeps the outline inside the same shape as the fill.
        clipPath(outline) {
            drawPath(outline, border.color, style = Stroke(width = 2 * border.width.toPx()))
        }
    }
}
