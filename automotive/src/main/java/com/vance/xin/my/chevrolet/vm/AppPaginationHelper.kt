package com.vance.xin.my.chevrolet.vm

import com.vance.xin.my.chevrolet.entity.AppInfoEntity

/**
 * 纯逻辑应用排序、置顶推荐与分页辅助器（无 Android 依赖，便于单元测试验证）
 */
object AppPaginationHelper {

    /** 未手动置顶时，按车机高频刚需（导航 / 音乐 / 电话互联 / 系统设置）自动推荐左侧快捷入口 */
    private val AUTO_PIN_KEYWORDS = listOf(
        listOf("amap", "autonavi", "baidumap", "navi", "map"),
        listOf("music", "kugou", "qqmusic", "netease", "cloudmusic", "kuwo", "spotify"),
        listOf("carplay", "carlife", "hicar", "carlink", "dialer", "phone", "btphone"),
        listOf("settings")
    )

    fun filterVisibleApps(
        allApps: List<AppInfoEntity>,
        hiddenPackages: Set<String>
    ): List<AppInfoEntity> {
        if (hiddenPackages.isEmpty()) return allApps
        return allApps.filterNot { hiddenPackages.contains(it.packageName) }
    }

    fun resolvePinnedApps(
        visibleApps: List<AppInfoEntity>,
        userPinnedPackages: List<String>,
        maxCount: Int = 4
    ): List<AppInfoEntity> {
        if (visibleApps.isEmpty() || maxCount <= 0) return emptyList()
        val byPkg = visibleApps.associateBy { it.packageName }

        if (userPinnedPackages.isNotEmpty()) {
            val resolved = userPinnedPackages.mapNotNull { byPkg[it] }.take(maxCount)
            if (resolved.isNotEmpty()) return resolved
        }

        // 未手动设置时按车机典型场景智能挑出最多 4 个快捷应用
        val picked = mutableListOf<AppInfoEntity>()
        val used = mutableSetOf<String>()
        for (group in AUTO_PIN_KEYWORDS) {
            if (picked.size >= maxCount) break
            val match = visibleApps.firstOrNull { app ->
                !used.contains(app.packageName) &&
                    group.any { kw -> app.packageName.lowercase().contains(kw) }
            }
            if (match != null) {
                picked.add(match)
                used.add(match.packageName)
            }
        }
        // 不足 4 个时用前几个可见应用补齐
        for (app in visibleApps) {
            if (picked.size >= maxCount) break
            if (used.add(app.packageName)) {
                picked.add(app)
            }
        }
        return picked
    }

    fun paginate(
        apps: List<AppInfoEntity>,
        columns: Int,
        rows: Int = 2
    ): List<List<AppInfoEntity>> {
        val pageSize = (columns.coerceAtLeast(1) * rows.coerceAtLeast(1))
        if (apps.isEmpty()) return listOf(emptyList())
        return apps.chunked(pageSize)
    }
}
