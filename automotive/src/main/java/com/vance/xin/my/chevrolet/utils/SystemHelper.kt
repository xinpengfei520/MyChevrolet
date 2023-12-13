package com.vance.xin.my.chevrolet.utils

import android.annotation.SuppressLint
import android.app.admin.DevicePolicyManager
import android.location.LocationManager
import android.os.UserHandle
import com.vance.xin.my.chevrolet.App


object SystemHelper {

    private const val TAG = "SystemHelper"

    fun getAppIsEnable(pkg: String): Boolean {
        return runCatching {
            App.application.packageManager.getApplicationEnabledSetting(pkg)
        }.getOrElse { 0 } == 1
    }


    fun getAppInstallTime(packageName: String): Long {
        val packageManager = App.application.packageManager
        runCatching {
            val packageInfo = packageManager.getPackageInfo(packageName, 0)
            return packageInfo.firstInstallTime
        }
        return -1 // 包名未找到时返回 -1
    }


    fun setLocationEnabled(enabled: Boolean) {
        runCatching {
            val locationManager = App.application.getSystemService(LocationManager::class.java)
            val field = UserHandle::class.java.getDeclaredField("SYSTEM")
            field.isAccessible = true
            val method = LocationManager::class.java.getDeclaredMethod(
                "setLocationEnabledForUser",
                Boolean::class.javaPrimitiveType,
                UserHandle::class.java
            )
            method.invoke(locationManager, enabled, field.get(UserHandle::class.java))
            LogUtils.e(TAG, "setLocationEnabledForUser  success: $enabled")
        }
    }

    fun isLocationEnabled(): Boolean {
        runCatching {
            val locationManager = App.application.getSystemService(LocationManager::class.java)
            val field = UserHandle::class.java.getDeclaredField("SYSTEM")
            field.isAccessible = true
            val method = LocationManager::class.java.getDeclaredMethod(
                "isLocationEnabledForUser",
                UserHandle::class.java
            )
            return method.invoke(locationManager, field.get(UserHandle::class.java)) as? Boolean
                ?: false
        }

        return false
    }


    @SuppressLint("SoonBlockedPrivateApi")
    fun uninstallPackage(packageName: String) {
        kotlin.runCatching {
            val manager = App.application.getSystemService(DevicePolicyManager::class.java)
            val method = DevicePolicyManager::class.java.getDeclaredMethod(
                "uninstallPackageWithActiveAdmins",
                String::class.java
            )
            method.isAccessible = true
            method.invoke(manager, packageName)
        }.onSuccess {
            LogUtils.e(TAG, "uninstallPackage  success ")
        }
            .onFailure {
                LogUtils.e(TAG, "uninstallPackage  failure: ${it.message}")
            }
    }
}

