package com.zenui.launcher.ui.theme

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.Color
import com.zenui.launcher.model.ZenWallpaper
import com.zenui.launcher.ui.components.wallpaperDrawableRes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.max
import kotlin.math.min

data class DynamicMonetColors(
    val primaryDark: Color,
    val primaryContainerDark: Color,
    val secondaryDark: Color,
    val primaryLight: Color,
    val primaryContainerLight: Color,
    val secondaryLight: Color
)

/**
 * Lightweight Material You / Monet color extraction engine that works on Android 7/8+
 * (e.g., ASUS ZenFone 3 ZE520KL) by sampling a tiny downscaled wallpaper bitmap.
 */
object DynamicMonetExtractor {

    private val cache = ConcurrentHashMap<ZenWallpaper, DynamicMonetColors>()

    val fallback = DynamicMonetColors(
        primaryDark = ZenBlueDark,
        primaryContainerDark = ZenBlueContainerDark,
        secondaryDark = AsusAmberAccent,
        primaryLight = ZenBlueLight,
        primaryContainerLight = ZenBlueContainerLight,
        secondaryLight = AsusAmberAccent
    )

    suspend fun extractForWallpaper(
        context: Context,
        wallpaper: ZenWallpaper
    ): DynamicMonetColors {
        cache[wallpaper]?.let { return it }
        val drawableRes = wallpaperDrawableRes(wallpaper) ?: return fallback

        return withContext(Dispatchers.Default) {
            val extracted = runCatching {
                val opts = BitmapFactory.Options().apply {
                    inScaled = false
                    inSampleSize = 12
                    inPreferredConfig = android.graphics.Bitmap.Config.RGB_565
                }
                val bitmap = BitmapFactory.decodeResource(context.resources, drawableRes, opts)
                    ?: return@runCatching fallback

                try {
                    val width = bitmap.width
                    val height = bitmap.height
                    val pixels = IntArray(width * height)
                    bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

                    // 24 hue buckets (15° each), weighted by vibrancy (saturation * balanced luminance)
                    val hueScores = FloatArray(24)
                    val hueWeightedSum = FloatArray(24)
                    val satWeightedSum = FloatArray(24)
                    val hsv = FloatArray(3)

                    for (pixel in pixels) {
                        android.graphics.Color.colorToHSV(pixel, hsv)
                        val h = hsv[0]
                        val s = hsv[1]
                        val v = hsv[2]
                        if (v < 0.14f || v > 0.96f) continue
                        val vibrancy = (s * s) * (1f - kotlin.math.abs(v - 0.56f))
                        val weight = 0.08f + vibrancy * 4.5f
                        val bucket = ((h / 15f).toInt()).coerceIn(0, 23)
                        hueScores[bucket] += weight
                        hueWeightedSum[bucket] += h * weight
                        satWeightedSum[bucket] += s * weight
                    }

                    var bestBucket = 0
                    var bestScore = -1f
                    for (i in 0 until 24) {
                        if (hueScores[i] > bestScore) {
                            bestScore = hueScores[i]
                            bestBucket = i
                        }
                    }

                    if (bestScore <= 0.01f) return@runCatching fallback

                    val dominantHue = (hueWeightedSum[bestBucket] / bestScore).coerceIn(0f, 360f)
                    val avgSat = (satWeightedSum[bestBucket] / bestScore).coerceIn(0.28f, 0.88f)
                    val secondaryHue = (dominantHue + 42f) % 360f

                    DynamicMonetColors(
                        primaryDark = hsvToComposeColor(dominantHue, (avgSat * 0.86f).coerceIn(0.45f, 0.82f), 0.96f),
                        primaryContainerDark = hsvToComposeColor(dominantHue, (avgSat * 0.72f).coerceIn(0.38f, 0.72f), 0.28f),
                        secondaryDark = hsvToComposeColor(secondaryHue, 0.62f, 0.94f),
                        primaryLight = hsvToComposeColor(dominantHue, (avgSat * 0.95f).coerceIn(0.55f, 0.90f), 0.62f),
                        primaryContainerLight = hsvToComposeColor(dominantHue, 0.24f, 0.94f),
                        secondaryLight = hsvToComposeColor(secondaryHue, 0.68f, 0.54f)
                    )
                } finally {
                    bitmap.recycle()
                }
            }.getOrDefault(fallback)

            cache[wallpaper] = extracted
            extracted
        }
    }

    private fun hsvToComposeColor(h: Float, s: Float, v: Float): Color {
        val clampedH = ((h % 360f) + 360f) % 360f
        val clampedS = min(1f, max(0f, s))
        val clampedV = min(1f, max(0f, v))
        return Color(android.graphics.Color.HSVToColor(floatArrayOf(clampedH, clampedS, clampedV)))
    }
}
