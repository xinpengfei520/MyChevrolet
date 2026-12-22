package com.vance.xin.my.chevrolet.utils

import android.content.Context
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.vance.xin.my.chevrolet.data.LauncherPrefs
import java.util.Locale

/**
 * 应用内多语言切换工具（兼容 Android 10 实车与 Android 13+ 系统）
 *
 * - Android 13+ (API 33+)：AppCompatDelegate 自动托管给系统 LocaleManager 持久化；
 * - Android 10 (API 29)：通过 [LauncherPrefs.appLanguageTag] 持久化并在 [com.vance.xin.my.chevrolet.App.onCreate] 恢复。
 */
object LocaleHelper {

    fun restoreSavedLocaleOnStartup(context: Context) {
        // Android 13+ 已由系统 LocaleManager 持久化应用语言，仅在 API < 33 时从本地配置恢复
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            val savedTag = normalizeLanguageTag(LauncherPrefs(context).appLanguageTag)
            applyToAppCompat(savedTag)
        }
    }

    fun setAppLanguage(context: Context, rawTag: String) {
        val normalized = normalizeLanguageTag(rawTag)
        LauncherPrefs(context).appLanguageTag = normalized
        applyToAppCompat(normalized)
    }

    fun getCurrentSelectedTag(context: Context): String {
        val appLocales = AppCompatDelegate.getApplicationLocales()
        if (!appLocales.isEmpty) {
            val primary = appLocales[0]?.toLanguageTag().orEmpty()
            return normalizeLanguageTag(primary)
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return normalizeLanguageTag(LauncherPrefs(context).appLanguageTag)
        }
        return LauncherPrefs.LANG_SYSTEM
    }

    private fun applyToAppCompat(normalizedTag: String) {
        val locales = if (normalizedTag.isEmpty()) {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(normalizedTag)
        }
        AppCompatDelegate.setApplicationLocales(locales)
    }

    /**
     * 将任意 BCP-47 / Locale 字符串归一化为本应用支持的 5 种选项之一
     */
    fun normalizeLanguageTag(rawTag: String?): String {
        val tag = rawTag.orEmpty().trim().replace('_', '-').lowercase(Locale.US)
        if (tag.isEmpty()) return LauncherPrefs.LANG_SYSTEM
        return when {
            tag.startsWith("zh") -> LauncherPrefs.LANG_ZH_CN
            tag.startsWith("ja") -> LauncherPrefs.LANG_JA
            tag.startsWith("ko") -> LauncherPrefs.LANG_KO
            tag.startsWith("en") -> LauncherPrefs.LANG_EN
            else -> LauncherPrefs.LANG_SYSTEM
        }
    }
}
