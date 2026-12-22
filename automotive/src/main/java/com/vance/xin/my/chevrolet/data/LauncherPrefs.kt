package com.vance.xin.my.chevrolet.data

import android.content.Context
import android.content.SharedPreferences

/**
 * 车机桌面本地偏好配置（SharedPreferences）
 * 用于持久化左侧原厂 Dock 避让留白、网格列数、置顶快捷应用、隐藏应用与换挡浮层开关。
 */
class LauncherPrefs(context: Context) {

    private val sp: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** 手动补充的左侧原厂 Dock 安全留白（dp）；当系统未上报 WindowInsets 时用于精确避让 */
    var leftDockExtraPaddingDp: Int
        get() = sp.getInt(KEY_LEFT_DOCK_DP, DEFAULT_LEFT_DOCK_DP)
        set(value) = sp.edit().putInt(KEY_LEFT_DOCK_DP, value.coerceIn(0, 200)).apply()

    /** 是否叠加系统上报的左侧 WindowInsets */
    var autoSystemLeftInset: Boolean
        get() = sp.getBoolean(KEY_AUTO_SYSTEM_LEFT_INSET, true)
        set(value) = sp.edit().putBoolean(KEY_AUTO_SYSTEM_LEFT_INSET, value).apply()

    /** 右侧应用区每行列数（支持 4 或 5，默认 4 列 × 2 行 = 每页 8 个大图标） */
    var gridColumns: Int
        get() = sp.getInt(KEY_GRID_COLUMNS, DEFAULT_GRID_COLUMNS).coerceIn(4, 5)
        set(value) = sp.edit().putInt(KEY_GRID_COLUMNS, value.coerceIn(4, 5)).apply()

    /** 换挡时是否弹出居中大字浮层 */
    var showGearOverlay: Boolean
        get() = sp.getBoolean(KEY_SHOW_GEAR_OVERLAY, true)
        set(value) = sp.edit().putBoolean(KEY_SHOW_GEAR_OVERLAY, value).apply()

    /** 是否显示全局悬浮返回圆点 */
    var floatingBackEnabled: Boolean
        get() = sp.getBoolean(KEY_FLOATING_BACK_ENABLED, true)
        set(value) = sp.edit().putBoolean(KEY_FLOATING_BACK_ENABLED, value).apply()

    /** 全局悬浮返回圆点记忆 X 坐标（像素，-1 表示默认吸附右侧） */
    var floatingBackX: Int
        get() = sp.getInt(KEY_FLOATING_BACK_X, -1)
        set(value) = sp.edit().putInt(KEY_FLOATING_BACK_X, value).apply()

    /** 全局悬浮返回圆点记忆 Y 坐标（像素，-1 表示默认垂直居中） */
    var floatingBackY: Int
        get() = sp.getInt(KEY_FLOATING_BACK_Y, -1)
        set(value) = sp.edit().putInt(KEY_FLOATING_BACK_Y, value).apply()

    /** 左侧快捷大磁贴 1（导航位）自定义包名，空字符串表示自动匹配高德/导航应用 */
    var navShortcutPackage: String
        get() = sp.getString(KEY_NAV_SHORTCUT_PKG, "").orEmpty()
        set(value) = sp.edit().putString(KEY_NAV_SHORTCUT_PKG, value.trim()).apply()

    /** 左侧快捷大磁贴 2（互联位）自定义包名，空字符串表示自动匹配 CarPlay / HiCar / CarLife / 电话 */
    var linkShortcutPackage: String
        get() = sp.getString(KEY_LINK_SHORTCUT_PKG, "").orEmpty()
        set(value) = sp.edit().putString(KEY_LINK_SHORTCUT_PKG, value.trim()).apply()

    /**
     * 应用内语言设置标签："" 表示跟随系统，其余支持 "en"、"zh-CN"、"ja"、"ko"
     * 主要用于 Android 10 (API 29) 实车冷启动恢复用户所选语言。
     */
    var appLanguageTag: String
        get() = sp.getString(KEY_APP_LANGUAGE_TAG, LANG_SYSTEM).orEmpty()
        set(value) = sp.edit().putString(KEY_APP_LANGUAGE_TAG, value).apply()

    /** 左侧快捷栏置顶应用包名（按顺序，最多 4 个） */
    fun getPinnedPackages(): List<String> {
        val raw = sp.getString(KEY_PINNED_PACKAGES, "").orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(MAX_PINNED)
    }

    fun setPinnedPackages(packages: List<String>) {
        val cleaned = packages.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(MAX_PINNED)
        sp.edit().putString(KEY_PINNED_PACKAGES, cleaned.joinToString(",")).apply()
    }

    fun togglePinned(packageName: String): Boolean {
        val current = getPinnedPackages().toMutableList()
        return if (current.contains(packageName)) {
            current.remove(packageName)
            setPinnedPackages(current)
            false
        } else {
            if (current.size >= MAX_PINNED) {
                current.removeAt(current.lastIndex)
            }
            current.add(0, packageName)
            setPinnedPackages(current)
            true
        }
    }

    /** 从桌面网格隐藏的应用包名集合 */
    fun getHiddenPackages(): Set<String> {
        return sp.getStringSet(KEY_HIDDEN_PACKAGES, emptySet())?.toSet().orEmpty()
    }

    fun hidePackage(packageName: String) {
        val updated = getHiddenPackages().toMutableSet()
        updated.add(packageName)
        sp.edit().putStringSet(KEY_HIDDEN_PACKAGES, updated).apply()
    }

    fun unhidePackage(packageName: String) {
        val updated = getHiddenPackages().toMutableSet()
        updated.remove(packageName)
        sp.edit().putStringSet(KEY_HIDDEN_PACKAGES, updated).apply()
    }

    fun clearHiddenPackages() {
        sp.edit().remove(KEY_HIDDEN_PACKAGES).apply()
    }

    companion object {
        private const val PREFS_NAME = "my_chevrolet_launcher_prefs"
        private const val KEY_LEFT_DOCK_DP = "left_dock_extra_padding_dp"
        private const val KEY_AUTO_SYSTEM_LEFT_INSET = "auto_system_left_inset"
        private const val KEY_GRID_COLUMNS = "grid_columns"
        private const val KEY_SHOW_GEAR_OVERLAY = "show_gear_overlay"
        private const val KEY_FLOATING_BACK_ENABLED = "floating_back_enabled"
        private const val KEY_FLOATING_BACK_X = "floating_back_x"
        private const val KEY_FLOATING_BACK_Y = "floating_back_y"
        private const val KEY_NAV_SHORTCUT_PKG = "nav_shortcut_pkg"
        private const val KEY_LINK_SHORTCUT_PKG = "link_shortcut_pkg"
        private const val KEY_APP_LANGUAGE_TAG = "app_language_tag"
        private const val KEY_PINNED_PACKAGES = "pinned_packages"
        private const val KEY_HIDDEN_PACKAGES = "hidden_packages"

        const val DEFAULT_LEFT_DOCK_DP = 0
        const val DEFAULT_GRID_COLUMNS = 4
        const val MAX_PINNED = 4

        const val LANG_SYSTEM = ""
        const val LANG_EN = "en"
        const val LANG_ZH_CN = "zh-CN"
        const val LANG_JA = "ja"
        const val LANG_KO = "ko"
    }
}
