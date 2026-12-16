package com.zenui.launcher.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.zenui.launcher.model.ZenThemeMode

private val ObsidianColorScheme = darkColorScheme(
    primary = ObsidianJade,
    onPrimary = ObsidianOnJade,
    primaryContainer = ObsidianJadeContainer,
    onPrimaryContainer = ObsidianIvory,
    secondary = ObsidianAmber,
    onSecondary = ObsidianBg,
    secondaryContainer = ObsidianSurfaceHigh,
    onSecondaryContainer = ObsidianIvory,
    background = ObsidianBg,
    onBackground = ObsidianIvory,
    surface = ObsidianSurface,
    onSurface = ObsidianIvory,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = ObsidianMuted,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutline,
    error = ZenErrorDark,
    onError = ObsidianBg
)

private val WashiColorScheme = lightColorScheme(
    primary = WashiMoss,
    onPrimary = WashiOnMoss,
    primaryContainer = WashiMossContainer,
    onPrimaryContainer = WashiInk,
    secondary = WashiOchre,
    onSecondary = WashiOnMoss,
    secondaryContainer = WashiSurfaceHigh,
    onSecondaryContainer = WashiInk,
    background = WashiBg,
    onBackground = WashiInk,
    surface = WashiSurface,
    onSurface = WashiInk,
    surfaceVariant = WashiSurfaceHigh,
    onSurfaceVariant = WashiPebble,
    outline = WashiOutline,
    outlineVariant = WashiOutline,
    error = ZenErrorLight,
    onError = WashiOnMoss
)

private val CedarColorScheme = darkColorScheme(
    primary = CedarCeladon,
    onPrimary = CedarOnCeladon,
    primaryContainer = CedarContainer,
    onPrimaryContainer = CedarCream,
    secondary = CedarGold,
    onSecondary = CedarBg,
    secondaryContainer = CedarSurfaceHigh,
    onSecondaryContainer = CedarCream,
    background = CedarBg,
    onBackground = CedarCream,
    surface = CedarSurface,
    onSurface = CedarCream,
    surfaceVariant = CedarSurfaceHigh,
    onSurfaceVariant = CedarMuted,
    outline = CedarOutline,
    outlineVariant = CedarOutline,
    error = ZenErrorDark,
    onError = CedarBg
)

val ZenShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun isZenDarkTheme(themeMode: ZenThemeMode): Boolean {
    val systemDark = isSystemInDarkTheme()
    return when (themeMode) {
        ZenThemeMode.OBSIDIAN, ZenThemeMode.CEDAR -> true
        ZenThemeMode.WASHI -> false
        ZenThemeMode.DYNAMIC -> systemDark
    }
}

@Composable
fun ZenUILauncherTheme(
    themeMode: ZenThemeMode = ZenThemeMode.OBSIDIAN,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()

    val colorScheme = when (themeMode) {
        ZenThemeMode.OBSIDIAN -> ObsidianColorScheme
        ZenThemeMode.WASHI -> WashiColorScheme
        ZenThemeMode.CEDAR -> CedarColorScheme
        ZenThemeMode.DYNAMIC -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (systemDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else {
                if (systemDark) ObsidianColorScheme else WashiColorScheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ZenTypography,
        shapes = ZenShapes,
        content = content
    )
}
