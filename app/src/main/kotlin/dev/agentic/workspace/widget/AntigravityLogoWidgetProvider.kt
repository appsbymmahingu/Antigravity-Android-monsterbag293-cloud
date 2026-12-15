package dev.agentic.workspace.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.widget.RemoteViews
import dev.agentic.workspace.MainActivity
import dev.agentic.workspace.R
import java.io.File
import java.util.zip.ZipFile

/**
 * Optional 1x1 Home Screen App Widget that launches Antigravity Mobile.
 * Uses the bundled launcher icon until jetski-bundle.zip is present, then
 * dynamically loads the extracted Antigravity logo from the bundle at runtime.
 */
class AntigravityLogoWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun refreshAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, AntigravityLogoWidgetProvider::class.java)
            )
            for (id in ids) {
                updateWidget(context, manager, id)
            }
        }

        fun requestPinWidget(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            val manager = AppWidgetManager.getInstance(context)
            if (!manager.isRequestPinAppWidgetSupported) return false
            val provider = ComponentName(context, AntigravityLogoWidgetProvider::class.java)
            return manager.requestPinAppWidget(provider, null, null)
        }

        private fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_antigravity_logo)

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            val logoBitmap = loadExtractedBundleLogo(context) ?: loadFallbackLauncherBitmap(context)
            if (logoBitmap != null) {
                views.setImageViewBitmap(R.id.widget_logo_image, logoBitmap)
            } else {
                views.setImageViewResource(R.id.widget_logo_image, R.mipmap.ic_launcher)
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun loadExtractedBundleLogo(context: Context): Bitmap? {
            val bundleZip = File(context.filesDir, "jetski-bundle.zip")
            if (!bundleZip.exists() || !bundleZip.isFile) return null
            return runCatching {
                ZipFile(bundleZip).use { zip ->
                    val candidate = zip.entries().asSequence()
                        .filter { !it.isDirectory }
                        .filter { entry ->
                            val lower = entry.name.lowercase()
                            lower.endsWith(".png") && (
                                lower.contains("antigravity") ||
                                    lower.contains("jetski") ||
                                    lower.contains("logo") ||
                                    lower.contains("app-icon") ||
                                    lower.contains("favicon")
                                )
                        }
                        .sortedByDescending { entry ->
                            val lower = entry.name.lowercase()
                            var score = entry.size
                            if (lower.contains("antigravity")) score += 500_000
                            if (lower.contains("logo")) score += 200_000
                            score
                        }
                        .firstOrNull() ?: return@use null

                    zip.getInputStream(candidate).use { input ->
                        BitmapFactory.decodeStream(input)
                    }
                }
            }.getOrNull()
        }

        private fun loadFallbackLauncherBitmap(context: Context): Bitmap? {
            return runCatching {
                val drawable = context.packageManager.getApplicationIcon(context.packageName)
                if (drawable is BitmapDrawable && drawable.bitmap != null) {
                    return@runCatching drawable.bitmap
                }
                val size = 192
                val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                drawable.setBounds(0, 0, size, size)
                drawable.draw(canvas)
                bitmap
            }.getOrNull()
        }
    }
}
