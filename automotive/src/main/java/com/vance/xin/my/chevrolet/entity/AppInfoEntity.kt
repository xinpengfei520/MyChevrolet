package com.vance.xin.my.chevrolet.entity

/**
 * 桌面应用信息实体（轻量化设计：不直接持有原始高分辨率 Drawable，图标统一交由 AppIconCache 降采样缓存）
 */
data class AppInfoEntity(
    val name: String,
    val packageName: String,
    val activityName: String,
    val appVersionCode: Long = 0L,
    val appVersionName: String = "",
    val isEnable: Boolean = true,
    val installTime: Long = 0L,
    val isPinned: Boolean = false
) {
    /** 唯一组件标识，同时作为图标缓存 key */
    val componentKey: String
        get() = "$packageName/$activityName"
}
