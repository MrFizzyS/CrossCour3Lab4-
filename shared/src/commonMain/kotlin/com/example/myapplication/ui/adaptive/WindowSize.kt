package com.example.myapplication.ui.adaptive

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.window.core.layout.WindowSizeClass

enum class WidthClass { Compact, Medium, Expanded }
enum class HeightClass { Compact, Medium, Expanded }

data class WindowSize(val width: WidthClass, val height: HeightClass) {
    val isWide: Boolean get() = width != WidthClass.Compact
    val isShort: Boolean get() = height == HeightClass.Compact
}

@Composable
fun rememberWindowSize(): WindowSize {
    val sizeClass = currentWindowAdaptiveInfoV2().windowSizeClass

    val width = when {
        sizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) -> WidthClass.Expanded
        sizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) -> WidthClass.Medium
        else -> WidthClass.Compact
    }
    val height = when {
        sizeClass.isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_EXPANDED_LOWER_BOUND) -> HeightClass.Expanded
        sizeClass.isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND) -> HeightClass.Medium
        else -> HeightClass.Compact
    }
    return WindowSize(width, height)
}