package dev.agentic.workspace.widget

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import dev.agentic.workspace.MainActivity
import java.io.File
import java.util.zip.ZipFile

/**
 * Pins a native home screen shortcut using the extracted Antigravity logo from
 * jetski-bundle.zip once downloaded (falling back to the app launcher icon).
 */
object AntigravityShortcutHelper {
    private const val SHORTCUT_ID = "antigravity_real_logo_shortcut"

    fun requestPinRealLogoShortcut(context: Context): Boolean {
        if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) return false
        val extractedBitmap = loadExtractedBundleLogo(context)
        val icon = when {
            extractedBitmap != null -> IconCompat.createWithAdaptiveBitmap(extractedBitmap)
            else -> {
                val fallback = loadFallbackLauncherBitmap(context) ?: return false
                IconCompat.createWithBitmap(fallback)
            }
        }
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_MAIN
            addCategory(Intent.CATEGORY_LAUNCHER)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val shortcut = ShortcutInfoCompat.Builder(context, SHORTCUT_ID)
            .setShortLabel("Antigravity")
            .setLongLabel("Antigravity")
            .setIcon(icon)
            .setIntent(launchIntent)
            .build()
        return ShortcutManagerCompat.requestPinShortcut(context, shortcut, null)
    }

    private fun loadExtractedBundleLogo(context: Context): Bitmap? {
        val extractedPng = File(context.filesDir, "extracted_antigravity_logo.png")
        if (extractedPng.exists() && extractedPng.isFile && extractedPng.length() > 100L) {
            val decoded = runCatching { BitmapFactory.decodeFile(extractedPng.absolutePath) }.getOrNull()
            if (decoded != null) return decoded
        }

        val bundleZip = File(context.filesDir, "jetski-bundle.zip")
        if (!bundleZip.exists() || !bundleZip.isFile) return null
        return runCatching {
            ZipFile(bundleZip).use { zip ->
                val candidate = zip.entries().asSequence()
                    .filter { !it.isDirectory }
                    .filter { entry ->
                        val lower = entry.name.lowercase()
                        lower.endsWith(".png") &&
                            !lower.endsWith("/dark.png") &&
                            !lower.endsWith("/light.png") && (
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
