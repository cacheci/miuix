// Copyright 2025, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.theme

import androidx.compose.runtime.Composable

@Composable
fun platformDynamicColors(dark: Boolean): Colors = platformDynamicColors(dark, enhanceContrast = false)

@Composable
internal expect fun platformDynamicColors(dark: Boolean, enhanceContrast: Boolean): Colors
