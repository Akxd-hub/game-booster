package com.example.data.system

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.data.model.InstalledAppInfo
import java.util.concurrent.ConcurrentHashMap

class InstalledAppsHelper(private val context: Context) {

  private val iconCache = ConcurrentHashMap<String, ImageBitmap>()

  fun queryLaunchableApps(): List<InstalledAppInfo> {
    val pm = context.packageManager
    val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      pm.queryIntentActivities(launcherIntent, PackageManager.ResolveInfoFlags.of(0))
    } else {
      @Suppress("DEPRECATION")
      pm.queryIntentActivities(launcherIntent, 0)
    }

    val seen = HashSet<String>()
    return resolved.mapNotNull { info ->
      val activityInfo = info.activityInfo ?: return@mapNotNull null
      val pkg = activityInfo.packageName ?: return@mapNotNull null
      if (pkg == context.packageName || !seen.add(pkg)) return@mapNotNull null
      val appInfo = activityInfo.applicationInfo
      val label = info.loadLabel(pm).toString().ifBlank { pkg }
      val isGame = isLikelyGame(appInfo, pkg)
      val category = categoryName(appInfo, isGame)
      InstalledAppInfo(
        packageName = pkg,
        label = label,
        isLikelyGame = isGame,
        categoryLabel = category,
      )
    }.sortedWith(
      compareByDescending<InstalledAppInfo> { it.isLikelyGame }
        .thenBy { it.label.lowercase() }
    )
  }

  private fun isLikelyGame(appInfo: ApplicationInfo, packageName: String): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
      appInfo.category == ApplicationInfo.CATEGORY_GAME
    ) {
      return true
    }
    @Suppress("DEPRECATION")
    if ((appInfo.flags and ApplicationInfo.FLAG_IS_GAME) != 0) {
      return true
    }
    val lower = packageName.lowercase()
    return lower.contains(".game") || lower.contains("gaming") || lower.contains("arcade")
  }

  private fun categoryName(appInfo: ApplicationInfo, isGame: Boolean): String {
    if (isGame) return "GAME"
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      return when (appInfo.category) {
        ApplicationInfo.CATEGORY_SOCIAL -> "SOCIAL"
        ApplicationInfo.CATEGORY_VIDEO -> "VIDEO"
        ApplicationInfo.CATEGORY_AUDIO -> "AUDIO"
        ApplicationInfo.CATEGORY_PRODUCTIVITY -> "UTIL"
        else -> "APP"
      }
    }
    return "APP"
  }

  fun loadAppIcon(packageName: String): ImageBitmap? {
    iconCache[packageName]?.let { return it }
    return runCatching {
      val drawable = context.packageManager.getApplicationIcon(packageName)
      drawableToBitmap(drawable).asImageBitmap().also { iconCache[packageName] = it }
    }.getOrNull()
  }

  fun launchApp(packageName: String): Boolean {
    val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    return runCatching {
      context.startActivity(intent)
      true
    }.getOrDefault(false)
  }

  private fun drawableToBitmap(drawable: Drawable): Bitmap {
    if (drawable is BitmapDrawable && drawable.bitmap != null) {
      return drawable.bitmap
    }
    val size = 96
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bitmap
  }
}
