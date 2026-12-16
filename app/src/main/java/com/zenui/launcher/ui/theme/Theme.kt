package com.zenui.launcher.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.zenui.launcher.model.ZenAccentPalette
import com.zenui.launcher.model.ZenIconShape
import com.zenui.launcher.model.ZenThemeStyle
import com.zenui.launcher.model.ZenWallpaper

val ZenShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

fun zenIconShape(iconShape: ZenIconShape): Shape = when (iconShape) {
    ZenIconShape.SQUIRCLE -> RoundedCornerShape(24)
    ZenIconShape.CIRCLE -> CircleShape
    ZenIconShape.ROUNDED -> RoundedCornerShape(16)
    ZenIconShape.TEARDROP -> RoundedCornerShape(
        topStartPercent = 50,
        topEndPercent = 50,
        bottomEndPercent = 16,
        bottomStartPercent = 50
    )
}

@Composable
fun isZenDarkTheme(themeStyle: ZenThemeStyle): Boolean {
    val systemDark = isSystemInDarkTheme()
    return when (themeStyle) {
        ZenThemeStyle.DARK -> true
        ZenThemeStyle.LIGHT -> false
        ZenThemeStyle.SYSTEM -> systemDark
    }
}

@Composable
fun ZenUILauncherTheme(
    themeStyle: ZenThemeStyle = ZenThemeStyle.DARK,
    accentPalette: ZenAccentPalette = ZenAccentPalette.WALLPAPER_MONET,
    wallpaper: ZenWallpaper = ZenWallpaper.ASUS_HORIZON,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val darkTheme = isZenDarkTheme(themeStyle)

    var monetColors by remember { mutableStateOf(DynamicMonetExtractor.fallback) }
    LaunchedEffect(wallpaper, accentPalette) {
        if (accentPalette == ZenAccentPalette.WALLPAPER_MONET ||
            (accentPalette == ZenAccentPalette.SYSTEM_DYNAMIC && Build.VERSION.SDK_INT < Build.VERSION_CODES.S)
        ) {
            monetColors = DynamicMonetExtractor.extractForWallpaper(context, wallpaper)
        }
    }

    val colorScheme = if (accentPalette == ZenAccentPalette.SYSTEM_DYNAMIC &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    ) {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else if (darkTheme) {
        val (primary, container, secondary) = when (accentPalette) {
            ZenAccentPalette.WALLPAPER_MONET, ZenAccentPalette.SYSTEM_DYNAMIC ->
                Triple(monetColors.primaryDark, monetColors.primaryContainerDark, monetColors.secondaryDark)
            ZenAccentPalette.ZEN_BLUE -> Triple(ZenBlueDark, ZenBlueContainerDark, AsusAmberAccent)
            ZenAccentPalette.GLACIER_CYAN -> Triple(GlacierCyanDark, GlacierContainerDark, AsusAmberAccent)
            ZenAccentPalette.AURORA_IRIS -> Triple(AuroraIrisDark, AuroraContainerDark, AsusAmberAccent)
            ZenAccentPalette.EMERALD_MINT -> Triple(EmeraldMintDark, EmeraldContainerDark, AsusAmberAccent)
            ZenAccentPalette.ROG_CRIMSON -> Triple(RogCrimsonDark, RogContainerDark, AsusAmberAccent)
        }
        darkColorScheme(
            primary = primary,
            onPrimary = Color(0xFF061326),
            primaryContainer = container,
            onPrimaryContainer = AsusDarkOnSurface,
            secondary = secondary,
            onSecondary = AsusDarkBg,
            secondaryContainer = AsusDarkSurfaceHigh,
            onSecondaryContainer = AsusDarkOnSurface,
            background = AsusDarkBg,
            onBackground = AsusDarkOnSurface,
            surface = AsusDarkSurface,
            onSurface = AsusDarkOnSurface,
            surfaceVariant = AsusDarkSurfaceHigh,
            onSurfaceVariant = AsusDarkMuted,
            outline = AsusDarkOutline,
            outlineVariant = AsusDarkOutline,
            error = AsusErrorDark,
            onError = AsusDarkBg
        )
    } else {
        val (primary, container, secondary) = when (accentPalette) {
            ZenAccentPalette.WALLPAPER_MONET, ZenAccentPalette.SYSTEM_DYNAMIC ->
                Triple(monetColors.primaryLight, monetColors.primaryContainerLight, monetColors.secondaryLight)
            ZenAccentPalette.ZEN_BLUE -> Triple(ZenBlueLight, ZenBlueContainerLight, AsusAmberAccent)
            ZenAccentPalette.GLACIER_CYAN -> Triple(GlacierCyanLight, GlacierContainerLight, AsusAmberAccent)
            ZenAccentPalette.AURORA_IRIS -> Triple(AuroraIrisLight, AuroraContainerLight, AsusAmberAccent)
            ZenAccentPalette.EMERALD_MINT -> Triple(EmeraldMintLight, EmeraldContainerLight, AsusAmberAccent)
            ZenAccentPalette.ROG_CRIMSON -> Triple(RogCrimsonLight, RogContainerLight, AsusAmberAccent)
        }
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = container,
            onPrimaryContainer = AsusLightOnSurface,
            secondary = secondary,
            onSecondary = AsusLightOnSurface,
            secondaryContainer = AsusLightSurfaceHigh,
            onSecondaryContainer = AsusLightOnSurface,
            background = AsusLightBg,
            onBackground = AsusLightOnSurface,
            surface = AsusLightSurface,
            onSurface = AsusLightOnSurface,
            surfaceVariant = AsusLightSurfaceHigh,
            onSurfaceVariant = AsusLightMuted,
            outline = AsusLightOutline,
            outlineVariant = AsusLightOutline,
            error = AsusErrorLight,
            onError = Color.White
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ZenTypography,
        shapes = ZenShapes,
        content = content
    )
}
