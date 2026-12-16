package com.zenui.launcher.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.zenui.launcher.R
import com.zenui.launcher.model.ZenWallpaper

@DrawableRes
fun wallpaperDrawableRes(wallpaper: ZenWallpaper): Int? = when (wallpaper) {
    ZenWallpaper.INK_MOUNTAIN -> R.drawable.img_zen_wallpaper_dark_1797420958892
    ZenWallpaper.WASHI_BAMBOO -> R.drawable.img_zen_wallpaper_light_1797420959821
    ZenWallpaper.SAND_GARDEN -> R.drawable.img_zen_wallpaper_sand_1797420962574
    ZenWallpaper.PURE_CANVAS -> null
}

@Composable
fun ZenBackdrop(
    wallpaper: ZenWallpaper,
    isDarkTheme: Boolean,
    dimStrength: Float = 0.42f,
    modifier: Modifier = Modifier
) {
    val bgColor = MaterialTheme.colorScheme.background
    val primaryTint = MaterialTheme.colorScheme.primary
    val drawableRes = wallpaperDrawableRes(wallpaper)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        if (drawableRes != null) {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Soft vertical readability veil so clock & apps stay crisp on any backdrop
            val topScrim = bgColor.copy(alpha = (dimStrength + 0.16f).coerceIn(0f, 0.92f))
            val midScrim = bgColor.copy(alpha = dimStrength.coerceIn(0f, 0.90f))
            val bottomScrim = bgColor.copy(alpha = (dimStrength + 0.24f).coerceIn(0f, 0.94f))
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to topScrim,
                            0.45f to midScrim,
                            1.0f to bottomScrim
                        )
                    )
            )
        } else {
            // Subtle atmospheric radial aura for Pure Canvas
            val glowAlpha = if (isDarkTheme) 0.10f else 0.08f
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    primaryTint.copy(alpha = glowAlpha),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.8f, size.height * 0.18f),
                                radius = size.maxDimension * 0.72f
                            )
                        )
                    }
            )
        }
    }
}
