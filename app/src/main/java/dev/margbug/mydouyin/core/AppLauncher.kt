package dev.margbug.mydouyin.core

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object AppLauncher {
    private val DOUYIN_PACKAGES = listOf(
        "com.ss.android.ugc.aweme",
        "com.ss.android.ugc.aweme.lite"
    )

    fun isInstalled(context: Context, pkg: String): Boolean {
        return runCatching {
            context.packageManager.getPackageInfo(pkg, 0)
            true
        }.getOrDefault(false)
    }

    fun findInstalledDouyinPackage(context: Context): String? =
        DOUYIN_PACKAGES.firstOrNull { isInstalled(context, it) }

    /**
     * Opens the official Douyin app's QR scanner (or launches the Douyin app if scanner URI is blocked).
     */
    fun launchDouyinScan(context: Context): Boolean {
        val pkg = findInstalledDouyinPackage(context)
        val scanIntent = Intent(Intent.ACTION_VIEW, Uri.parse("snssdk1128://qrcode")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (pkg != null) setPackage(pkg)
        }
        if (runCatching { context.startActivity(scanIntent); true }.getOrDefault(false)) {
            return true
        }
        if (pkg != null) {
            val launch = context.packageManager.getLaunchIntentForPackage(pkg)
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                return runCatching { context.startActivity(launch); true }.getOrDefault(false)
            }
        }
        return false
    }

    /**
     * Saves a QR/login bitmap into the device Pictures gallery (scoped MediaStore, no storage permission needed on API 29+).
     */
    fun saveBitmapToGallery(context: Context, bitmap: Bitmap, title: String = "MyDouyin_QR"): Boolean {
        return runCatching {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "${title}_${System.currentTimeMillis()}.png")
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/MyDouyin")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return false
            resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            } ?: return false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            true
        }.getOrDefault(false)
    }
}
