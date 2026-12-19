package com.vance.xin.my.chevrolet.vm

import com.vance.xin.my.chevrolet.entity.AppInfoEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class AppPaginationHelperTest {

    private fun app(pkg: String, name: String = pkg): AppInfoEntity {
        return AppInfoEntity(
            name = name,
            packageName = pkg,
            activityName = "$pkg.MainActivity"
        )
    }

    @Test
    fun filtersHiddenPackagesCorrectly() {
        val apps = listOf(app("a"), app("b"), app("c"))
        val visible = AppPaginationHelper.filterVisibleApps(apps, setOf("b"))
        assertEquals(listOf("a", "c"), visible.map { it.packageName })
    }

    @Test
    fun resolvesAutoPinnedByAutomotivePriorityWhenUserHasNoPins() {
        val apps = listOf(
            app("com.demo.calendar", "日历"),
            app("com.android.settings", "设置"),
            app("com.tencent.qqmusiccar", "QQ音乐"),
            app("com.autonavi.amapauto", "高德地图"),
            app("com.sgm.carplay", "CarPlay")
        )
        val pinned = AppPaginationHelper.resolvePinnedApps(apps, emptyList(), maxCount = 4)
        assertEquals(
            listOf(
                "com.autonavi.amapauto",
                "com.tencent.qqmusiccar",
                "com.sgm.carplay",
                "com.android.settings"
            ),
            pinned.map { it.packageName }
        )
    }

    @Test
    fun respectsExplicitUserPinnedOrder() {
        val apps = listOf(app("p1"), app("p2"), app("p3"), app("p4"), app("p5"))
        val pinned = AppPaginationHelper.resolvePinnedApps(apps, listOf("p4", "p2"), maxCount = 4)
        assertEquals(listOf("p4", "p2"), pinned.map { it.packageName })
    }

    @Test
    fun paginatesAppsIntoFixedTwoRowPages() {
        val apps = (1..10).map { app("pkg.$it") }
        val pages4 = AppPaginationHelper.paginate(apps, columns = 4, rows = 2)
        assertEquals(2, pages4.size)
        assertEquals(8, pages4[0].size)
        assertEquals(2, pages4[1].size)

        val pages5 = AppPaginationHelper.paginate(apps, columns = 5, rows = 2)
        assertEquals(1, pages5.size)
        assertEquals(10, pages5[0].size)

        val emptyPages = AppPaginationHelper.paginate(emptyList(), columns = 4, rows = 2)
        assertEquals(1, emptyPages.size)
        assertEquals(0, emptyPages[0].size)
    }
}
