package com.vance.xin.my.chevrolet.entity

import android.graphics.drawable.Drawable


data class AppInfoEntity(
    val name: String,
    val packageName: String,
    val icon: Drawable,
    val activityName: String,
    val appVersionCode: Number,
    val appVersionName: String,
    val isEnable: Boolean,
    val installTime: Long,
) {
    override fun equals(other: Any?): Boolean {
        return when {
            other != null
                    && other is AppInfoEntity -> {
                other.packageName == packageName
                        && other.activityName == activityName
                        && other.name == name
                        && other.appVersionCode == appVersionCode
                        && other.appVersionName == appVersionName
            }

            else -> {
                false
            }
        }

    }

    override fun hashCode(): Int {
        var result = name.hashCode()
        result = 31 * result + packageName.hashCode()
        result = 31 * result + activityName.hashCode()
        return result
    }
}