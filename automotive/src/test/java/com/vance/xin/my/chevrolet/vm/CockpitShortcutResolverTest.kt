package com.vance.xin.my.chevrolet.vm

import com.vance.xin.my.chevrolet.entity.AppInfoEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CockpitShortcutResolverTest {

    private fun app(pkg: String, name: String = pkg): AppInfoEntity {
        return AppInfoEntity(
            name = name,
            packageName = pkg,
            activityName = "$pkg.MainActivity"
        )
    }

    @Test
    fun resolvesMonzaDefaultsForNavLinkAndMusic() {
        val monzaApps = listOf(
            app("com.jsbd.multimedia", "多媒体"),
            app("com.njda.hicar", "HiCar"),
            app("com.autonavi.amapauto", "高德地图"),
            app("com.njda.carplay", "Apple CarPlay"),
            app("cn.kuwo.kwmusiccar", "酷我音乐"),
            app("com.jsbd.btactivity", "电话")
        )

        assertEquals(
            "com.autonavi.amapauto",
            CockpitShortcutResolver.resolveNavShortcut(monzaApps, "")?.packageName
        )
        assertEquals(
            "com.njda.carplay",
            CockpitShortcutResolver.resolveLinkShortcut(monzaApps, "")?.packageName
        )
        assertEquals(
            "cn.kuwo.kwmusiccar",
            CockpitShortcutResolver.resolveMusicApp(monzaApps)?.packageName
        )
    }

    @Test
    fun respectsCustomUserShortcutOverrideAndActiveMediaSource() {
        val apps = listOf(
            app("com.autonavi.amapauto", "高德地图"),
            app("com.baidu.BaiduMap", "百度地图"),
            app("com.njda.carplay", "Apple CarPlay"),
            app("com.njda.hicar", "HiCar"),
            app("com.jsbd.multimedia", "多媒体"),
            app("cn.kuwo.kwmusiccar", "酷我音乐")
        )

        assertEquals(
            "com.baidu.BaiduMap",
            CockpitShortcutResolver.resolveNavShortcut(apps, "com.baidu.BaiduMap")?.packageName
        )
        assertEquals(
            "com.njda.hicar",
            CockpitShortcutResolver.resolveLinkShortcut(apps, "com.njda.hicar")?.packageName
        )
        assertEquals(
            "com.jsbd.multimedia",
            CockpitShortcutResolver.resolveMusicApp(apps, activeSourcePackage = "com.jsbd.multimedia")?.packageName
        )
    }

    @Test
    fun returnsNullSafelyWhenAppListIsEmpty() {
        assertNull(CockpitShortcutResolver.resolveNavShortcut(emptyList(), ""))
        assertNull(CockpitShortcutResolver.resolveLinkShortcut(emptyList(), ""))
        assertNull(CockpitShortcutResolver.resolveMusicApp(emptyList()))
    }
}
