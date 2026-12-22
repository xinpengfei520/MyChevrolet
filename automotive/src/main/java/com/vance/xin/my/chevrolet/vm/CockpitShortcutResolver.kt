package com.vance.xin.my.chevrolet.vm

import com.vance.xin.my.chevrolet.entity.AppInfoEntity
import java.util.Locale

/**
 * 左侧 CarPlay 大磁贴（导航 / 互联）与默认音乐应用的智能匹配器（纯 Kotlin 逻辑，便于单元测试）
 */
object CockpitShortcutResolver {

    private val NAV_PRIORITY = listOf(
        "com.autonavi.amapauto",
        "com.autonavi.minimap",
        "com.baidu.navi",
        "com.baidu.BaiduMap",
        "com.tencent.map",
        "com.google.android.apps.maps"
    )

    private val LINK_PRIORITY = listOf(
        "com.njda.carplay",
        "com.njda.hicar",
        "com.njda.carlife",
        "com.baidu.carlife",
        "com.jsbd.btactivity",
        "com.android.car.dialer"
    )

    private val MUSIC_PRIORITY = listOf(
        "cn.kuwo.kwmusiccar",
        "com.tencent.qqmusiccar",
        "com.netease.cloudmusic.iot",
        "com.jsbd.multimedia",
        "com.android.car.media",
        "com.android.music"
    )

    fun resolveNavShortcut(allApps: List<AppInfoEntity>, customPackage: String): AppInfoEntity? {
        return resolveByOverrideOrPriority(
            allApps = allApps,
            customPackage = customPackage,
            exactPackages = NAV_PRIORITY,
            keywords = listOf("amap", "navi", "map", "导航", "地图")
        )
    }

    fun resolveLinkShortcut(allApps: List<AppInfoEntity>, customPackage: String): AppInfoEntity? {
        return resolveByOverrideOrPriority(
            allApps = allApps,
            customPackage = customPackage,
            exactPackages = LINK_PRIORITY,
            keywords = listOf("carplay", "hicar", "carlife", "carlink", "互联", "电话", "dialer")
        )
    }

    fun resolveMusicApp(allApps: List<AppInfoEntity>, activeSourcePackage: String = ""): AppInfoEntity? {
        if (activeSourcePackage.isNotBlank()) {
            allApps.firstOrNull { it.packageName == activeSourcePackage }?.let { return it }
        }
        return resolveByOverrideOrPriority(
            allApps = allApps,
            customPackage = "",
            exactPackages = MUSIC_PRIORITY,
            keywords = listOf("music", "kuwo", "multimedia", "radio", "音乐", "多媒体", "电台")
        )
    }

    private fun resolveByOverrideOrPriority(
        allApps: List<AppInfoEntity>,
        customPackage: String,
        exactPackages: List<String>,
        keywords: List<String>
    ): AppInfoEntity? {
        if (allApps.isEmpty()) return null
        if (customPackage.isNotBlank()) {
            allApps.firstOrNull { it.packageName == customPackage }?.let { return it }
        }
        for (pkg in exactPackages) {
            allApps.firstOrNull { it.packageName == pkg }?.let { return it }
        }
        for (kw in keywords) {
            allApps.firstOrNull { app ->
                app.packageName.lowercase(Locale.US).contains(kw) ||
                    app.name.lowercase(Locale.US).contains(kw)
            }?.let { return it }
        }
        return null
    }
}
