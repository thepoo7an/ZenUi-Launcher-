package com.zenui.launcher.data

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale
import com.zenui.launcher.model.AppCategory
import com.zenui.launcher.model.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext

class InstalledAppsRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager

    private val iconCache = java.util.concurrent.ConcurrentHashMap<String, ImageBitmap>()

    suspend fun loadLaunchableApps(forceReloadIcons: Boolean = false): List<InstalledApp> = withContext(Dispatchers.IO) {
        if (forceReloadIcons) {
            iconCache.clear()
        }
        val launcherIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                launcherIntent,
                PackageManager.ResolveInfoFlags.of(0L)
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(launcherIntent, 0)
        }

        val ownPackage = context.packageName
        val seenPackages = HashSet<String>()

        val result = resolveInfos
            .asSequence()
            .filter { info ->
                val pkg = info.activityInfo.packageName
                pkg != ownPackage && seenPackages.add(pkg)
            }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val activity = info.activityInfo.name
                val label = info.loadLabel(packageManager)?.toString()?.trim().orEmpty()
                    .ifEmpty { pkg.substringAfterLast('.') }
                val iconBitmap = iconCache[pkg] ?: runCatching {
                    drawableToScaledImageBitmap(info.loadIcon(packageManager))
                }.getOrNull()?.also { iconCache[pkg] = it }
                val category = detectCategory(info.activityInfo.applicationInfo, pkg, label)

                InstalledApp(
                    packageName = pkg,
                    activityName = activity,
                    originalLabel = label,
                    category = category,
                    icon = iconBitmap
                )
            }
            .sortedBy { it.originalLabel.lowercase() }
            .toList()

        // Evict icons of uninstalled packages so cache never grows unbounded
        iconCache.keys.retainAll(seenPackages)
        result
    }

    private fun detectCategory(
        appInfo: ApplicationInfo?,
        pkg: String,
        label: String
    ): AppCategory {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && appInfo != null) {
            when (appInfo.category) {
                ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
                ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.COMMUNICATION
                ApplicationInfo.CATEGORY_AUDIO,
                ApplicationInfo.CATEGORY_VIDEO,
                ApplicationInfo.CATEGORY_IMAGE -> return AppCategory.MEDIA
                ApplicationInfo.CATEGORY_MAPS,
                ApplicationInfo.CATEGORY_NEWS,
                ApplicationInfo.CATEGORY_PRODUCTIVITY,
                ApplicationInfo.CATEGORY_ACCESSIBILITY,
                ApplicationInfo.CATEGORY_UNDEFINED -> Unit
                else -> Unit
            }
        }
        val lower = "$pkg $label".lowercase()
        return when {
            lower.contains("phone") || lower.contains("dialer") ||
                lower.contains("message") || lower.contains("sms") ||
                lower.contains("mail") || lower.contains("chat") ||
                lower.contains("contact") || lower.contains("whatsapp") ||
                lower.contains("telegram") -> AppCategory.COMMUNICATION

            lower.contains("camera") || lower.contains("photo") ||
                lower.contains("gallery") || lower.contains("music") ||
                lower.contains("video") || lower.contains("youtube") ||
                lower.contains("spotify") -> AppCategory.MEDIA

            lower.contains("game") || lower.contains("play.games") -> AppCategory.GAMES

            else -> AppCategory.TOOLS
        }
    }

    fun observePackageChanges(): Flow<Unit> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val pkg = intent?.data?.schemeSpecificPart
                if (pkg != null) {
                    iconCache.remove(pkg)
                }
                trySend(Unit)
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(receiver, filter)
        }
        awaitClose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    fun launchApp(app: InstalledApp): Boolean {
        val launchIntent = packageManager.getLaunchIntentForPackage(app.packageName)
            ?: Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(app.packageName, app.activityName)
            }
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(launchIntent)
            true
        }.getOrDefault(false)
    }

    fun openAppInfo(packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openHomeLauncherSettings() {
        val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val started = runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)

        if (!started) {
            val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(fallback) }
        }
    }

    /**
     * Scales app icons to a uniform 80x80px bitmap (~25KB each) to keep RAM usage minimal
     * and scrolling 60fps on 3GB RAM devices (e.g. ASUS ZenFone 3 ZE520KL).
     */
    private fun drawableToScaledImageBitmap(drawable: Drawable): ImageBitmap {
        val targetSize = 80
        if (drawable is BitmapDrawable) {
            val src = drawable.bitmap
            if (src != null && !src.isRecycled && src.width > 0 && src.height > 0) {
                if (src.width <= targetSize && src.height <= targetSize) {
                    return src.asImageBitmap()
                }
                return src.scale(targetSize, targetSize).asImageBitmap()
            }
        }
        val bitmap = createBitmap(targetSize, targetSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap.asImageBitmap()
    }
}
