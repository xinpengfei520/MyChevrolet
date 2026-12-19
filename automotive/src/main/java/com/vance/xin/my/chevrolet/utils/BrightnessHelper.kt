package com.vance.xin.my.chevrolet.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.view.Window

/**
 * 车机屏幕亮度调节工具
 *
 * 匹配 2024 款科鲁泽工程模式亮度区间（10 ~ 255）：
 * - 已授予 WRITE_SETTINGS 权限时直接写入系统全局亮度，所有页面同步生效；
 * - 未授权时自动回退为当前 Window 亮度调节，保证滑块即时可见不报错。
 */
object BrightnessHelper {

    const val MIN_BRIGHTNESS = 10
    const val MAX_BRIGHTNESS = 255

    fun canWriteSystemSettings(context: Context): Boolean {
        return runCatching { Settings.System.canWrite(context) }.getOrDefault(false)
    }

    fun getCurrentBrightness(context: Context): Int {
        return runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS)
                .coerceIn(MIN_BRIGHTNESS, MAX_BRIGHTNESS)
        }.getOrDefault(180)
    }

    /**
     * @return true 表示写入了系统全局亮度；false 表示仅作用于当前窗口（需授权 WRITE_SETTINGS）
     */
    fun applyBrightness(context: Context, window: Window, value: Int): Boolean {
        val clamped = value.coerceIn(MIN_BRIGHTNESS, MAX_BRIGHTNESS)
        if (canWriteSystemSettings(context)) {
            val wroteSystem = runCatching {
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS_MODE,
                    Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
                )
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS,
                    clamped
                )
            }.getOrDefault(false)
            if (wroteSystem) {
                // 还原窗口覆盖值，跟随系统亮度
                val lp = window.attributes
                if (lp.screenBrightness >= 0f) {
                    lp.screenBrightness = -1f
                    window.attributes = lp
                }
                return true
            }
        }

        // 未授权全局设置时平滑回退到窗口亮度
        val lp = window.attributes
        lp.screenBrightness = (clamped / MAX_BRIGHTNESS.toFloat()).coerceIn(0.05f, 1.0f)
        window.attributes = lp
        return false
    }

    fun buildWriteSettingsIntent(context: Context): Intent {
        return Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
}
