package com.vance.xin.my.chevrolet.utils

import com.vance.xin.my.chevrolet.data.LauncherPrefs
import org.junit.Assert.assertEquals
import org.junit.Test

class LocaleHelperTest {

    @Test
    fun normalizesSupportedLanguageTagsAndVariants() {
        assertEquals(LauncherPrefs.LANG_SYSTEM, LocaleHelper.normalizeLanguageTag(""))
        assertEquals(LauncherPrefs.LANG_SYSTEM, LocaleHelper.normalizeLanguageTag("   "))
        assertEquals(LauncherPrefs.LANG_SYSTEM, LocaleHelper.normalizeLanguageTag(null))

        assertEquals(LauncherPrefs.LANG_EN, LocaleHelper.normalizeLanguageTag("en"))
        assertEquals(LauncherPrefs.LANG_EN, LocaleHelper.normalizeLanguageTag("en-US"))
        assertEquals(LauncherPrefs.LANG_EN, LocaleHelper.normalizeLanguageTag("en_GB"))

        assertEquals(LauncherPrefs.LANG_ZH_CN, LocaleHelper.normalizeLanguageTag("zh-CN"))
        assertEquals(LauncherPrefs.LANG_ZH_CN, LocaleHelper.normalizeLanguageTag("zh-Hans-CN"))
        assertEquals(LauncherPrefs.LANG_ZH_CN, LocaleHelper.normalizeLanguageTag("zh_CN"))

        assertEquals(LauncherPrefs.LANG_JA, LocaleHelper.normalizeLanguageTag("ja"))
        assertEquals(LauncherPrefs.LANG_JA, LocaleHelper.normalizeLanguageTag("ja-JP"))

        assertEquals(LauncherPrefs.LANG_KO, LocaleHelper.normalizeLanguageTag("ko"))
        assertEquals(LauncherPrefs.LANG_KO, LocaleHelper.normalizeLanguageTag("ko-KR"))

        // 未支持的语言安全回退到跟随系统
        assertEquals(LauncherPrefs.LANG_SYSTEM, LocaleHelper.normalizeLanguageTag("fr-FR"))
    }
}
