package com.vance.xin.my.chevrolet.utils

import android.content.ComponentName
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.LruCache

/**
 * 面向 3GB RAM 车机的轻量化应用图标缓存
 *
 * 将所有应用图标统一降采样渲染为固定 96x96 px (约 36KB/张)，
 * 总缓存严格限制在 4MB 以内（可容纳 100+ 图标），避免高分辨率 AdaptiveIcon 造成内存抖动。
 */
object AppIconCache {

    private const val ICON_SIZE_PX = 96
    private const val MAX_CACHE_BYTES = 4 * 1024 * 1024 // 4 MB 上限

    private val cache = object : LruCache<String, Bitmap>(MAX_CACHE_BYTES) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.allocationByteCount
    }

    fun get(key: String): Bitmap? = cache.get(key)

    fun loadOrGet(
        pm: PackageManager,
        packageName: String,
        activityName: String,
        key: String = "$packageName/$activityName"
    ): Bitmap? {
        cache.get(key)?.let { return it }
        val drawable = runCatching {
            pm.getActivityIcon(ComponentName(packageName, activityName))
        }.getOrElse {
            runCatching { pm.getApplicationIcon(packageName) }.getOrNull()
        } ?: return null

        val bitmap = drawableToScaledBitmap(drawable, ICON_SIZE_PX)
        cache.put(key, bitmap)
        return bitmap
    }

    fun putFromDrawable(key: String, drawable: Drawable): Bitmap {
        cache.get(key)?.let { return it }
        val bitmap = drawableToScaledBitmap(drawable, ICON_SIZE_PX)
        cache.put(key, bitmap)
        return bitmap
    }

    fun trimToHalf() {
        cache.trimToSize(MAX_CACHE_BYTES / 2)
    }

    fun clear() {
        cache.evictAll()
    }

    fun currentSizeBytes(): Int = cache.size()

    private fun drawableToScaledBitmap(drawable: Drawable, targetSizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            val src = drawable.bitmap
            if (src.width <= targetSizePx && src.height <= targetSizePx) {
                return src
            }
            return Bitmap.createScaledBitmap(src, targetSizePx, targetSizePx, true)
        }
        val bitmap = Bitmap.createBitmap(targetSizePx, targetSizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, targetSizePx, targetSizePx)
        drawable.draw(canvas)
        return bitmap
    }
}
