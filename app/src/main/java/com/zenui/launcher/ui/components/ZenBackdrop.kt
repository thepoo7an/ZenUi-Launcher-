package com.zenui.launcher.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.zenui.launcher.R
import com.zenui.launcher.model.ZenWallpaper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@DrawableRes
fun wallpaperDrawableRes(wallpaper: ZenWallpaper): Int? = when (wallpaper) {
    ZenWallpaper.ASUS_HORIZON -> R.drawable.img_asus_zenui_wallpaper_1797421972943
    ZenWallpaper.INK_MOUNTAIN -> R.drawable.img_zen_wallpaper_dark_1797420958892
    ZenWallpaper.WASHI_BAMBOO -> R.drawable.img_zen_wallpaper_light_1797420959821
    ZenWallpaper.SAND_GARDEN -> R.drawable.img_zen_wallpaper_sand_1797420962574
    ZenWallpaper.PURE_CANVAS -> null
}

/**
 * Memory-safe, GPU-safe wallpaper decoder & LRU cache.
 *
 * Critical fix for Android 8 / xxhdpi GPUs (e.g. ASUS ZenFone 3 ZE520KL, Adreno 506 max 4096px):
 * - Disables density upscaling (`inScaled = false`) so 768x1376 wallpapers are NEVER blown up 3x
 *   into 2304x4128 (38MB) bitmaps that exceed the 4096px OpenGL texture limit and cause black-screen OOMs.
 * - Uses RGB_565 (~2.1 MB per full wallpaper, ~130 KB per Settings thumbnail).
 * - Decodes off the main thread and shares a single cached ImageBitmap across Home & Lock Screen.
 */
object WallpaperBitmapCache {
    private val fullCache = object : LruCache<Int, ImageBitmap>(2) {}
    private val thumbCache = object : LruCache<Int, ImageBitmap>(6) {}

    fun getCached(@DrawableRes resId: Int, thumbnail: Boolean): ImageBitmap? {
        return if (thumbnail) thumbCache.get(resId) else fullCache.get(resId)
    }

    suspend fun load(
        context: Context,
        @DrawableRes resId: Int,
        thumbnail: Boolean
    ): ImageBitmap? {
        getCached(resId, thumbnail)?.let { return it }

        return withContext(Dispatchers.IO) {
            getCached(resId, thumbnail)?.let { return@withContext it }
            runCatching {
                val opts = BitmapFactory.Options().apply {
                    inScaled = false
                    inPreferredConfig = Bitmap.Config.RGB_565
                    inSampleSize = if (thumbnail) 4 else 1
                }
                val bmp = BitmapFactory.decodeResource(context.resources, resId, opts)
                    ?: return@runCatching null
                val imageBitmap = bmp.asImageBitmap()
                if (thumbnail) {
                    thumbCache.put(resId, imageBitmap)
                } else {
                    fullCache.put(resId, imageBitmap)
                }
                imageBitmap
            }.getOrNull()
        }
    }
}

@Composable
fun rememberWallpaperBitmap(
    wallpaper: ZenWallpaper,
    thumbnail: Boolean = false
): ImageBitmap? {
    val context = LocalContext.current
    val drawableRes = wallpaperDrawableRes(wallpaper)
    var bitmap by remember(drawableRes, thumbnail) {
        mutableStateOf(
            drawableRes?.let { WallpaperBitmapCache.getCached(it, thumbnail) }
        )
    }

    LaunchedEffect(drawableRes, thumbnail) {
        if (drawableRes == null) {
            bitmap = null
        } else if (bitmap == null) {
            bitmap = WallpaperBitmapCache.load(context.applicationContext, drawableRes, thumbnail)
        }
    }

    return bitmap
}

@Composable
fun ZenBackdrop(
    wallpaper: ZenWallpaper,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
    dimStrength: Float = 0.24f
) {
    val bgColor = MaterialTheme.colorScheme.background
    val primaryTint = MaterialTheme.colorScheme.primary
    val drawableRes = wallpaperDrawableRes(wallpaper)
    val wallpaperBitmap = rememberWallpaperBitmap(wallpaper = wallpaper, thumbnail = false)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        if (drawableRes != null && wallpaperBitmap != null) {
            Image(
                bitmap = wallpaperBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            val topScrim = bgColor.copy(alpha = (dimStrength + 0.10f).coerceIn(0f, 0.90f))
            val midScrim = bgColor.copy(alpha = dimStrength.coerceIn(0f, 0.88f))
            val bottomScrim = bgColor.copy(alpha = (dimStrength + 0.20f).coerceIn(0f, 0.92f))
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to topScrim,
                            0.50f to midScrim,
                            1.0f to bottomScrim
                        )
                    )
            )
        } else {
            val glowAlpha = if (isDarkTheme) 0.20f else 0.14f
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
                                center = Offset(size.width * 0.78f, size.height * 0.22f),
                                radius = size.maxDimension * 0.75f
                            )
                        )
                    }
            )
        }
    }
}
