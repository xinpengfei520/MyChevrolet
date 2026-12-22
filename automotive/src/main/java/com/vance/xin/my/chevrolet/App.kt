package com.vance.xin.my.chevrolet

import android.app.Application
import android.content.ComponentCallbacks2
import com.vance.xin.my.chevrolet.utils.AppIconCache
import com.vance.xin.my.chevrolet.utils.LocaleHelper
import com.vance.xin.my.chevrolet.utils.LogUtils

open class App : Application() {

    companion object {
        private const val TAG = "App"
        lateinit var application: Application
    }

    override fun onCreate() {
        super.onCreate()
        application = this
        LocaleHelper.restoreSavedLocaleOnStartup(this)
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        // 科鲁泽车机总内存仅 3GB（系统常驻约 2.2GB），低内存信号下及时收缩图标缓存
        if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
            LogUtils.w(TAG, "onTrimMemory level=$level, evicting icon cache")
            AppIconCache.trimToHalf()
        }
        if (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
            AppIconCache.clear()
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        LogUtils.w(TAG, "onLowMemory, clearing icon cache")
        AppIconCache.clear()
    }
}
