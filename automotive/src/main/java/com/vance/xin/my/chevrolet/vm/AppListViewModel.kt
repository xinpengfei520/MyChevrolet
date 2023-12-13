package com.vance.xin.my.chevrolet.vm

import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vance.xin.my.chevrolet.App
import com.vance.xin.my.chevrolet.entity.AppInfoEntity
import com.vance.xin.my.chevrolet.utils.LogUtils
import com.vance.xin.my.chevrolet.utils.OsUtils
import com.vance.xin.my.chevrolet.utils.SystemHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex


class AppListViewModel : ViewModel() {

    private val TAG = "AppListViewModel"

    // 显示的app列表数据
    private val _appInfoFlow = MutableStateFlow<MutableList<AppInfoEntity>>(mutableListOf())
    val appInfoFlow = _appInfoFlow.asStateFlow()

    private val mutex = Mutex()


    fun getLocalAppList() {
        LogUtils.d(TAG, "getLocalAppList")
        viewModelScope.launch(Dispatchers.IO) {
            mutex.lock()
            val start = System.currentTimeMillis()
            val intent = Intent(Intent.ACTION_MAIN, null)
            intent.addCategory(Intent.CATEGORY_LAUNCHER)
            val list = mutableListOf<AppInfoEntity>()
            val localListDeferred = async(Dispatchers.IO) {
                val pm = OsUtils.getPackageManager(App.application)
                val resolveInfoList = pm?.queryIntentActivities(intent, PackageManager.MATCH_ALL)
                resolveInfoList?.mapNotNull { it?.toAppInfo(pm) }
            }
            localListDeferred.await()?.let {
                list.addAll(it)
            }
            list.sortBy { it.installTime }
            LogUtils.d(
                TAG,
                "getLocalAppList ${list.size} 耗时 ${System.currentTimeMillis() - start}"
            )
            mutex.unlock()
            _appInfoFlow.emit(list)
        }
    }


    private fun ResolveInfo.toAppInfo(pm: PackageManager): AppInfoEntity? {
        val packName = activityInfo.packageName
        if (packName == App.application.packageName) return null

        val activityName = activityInfo.name
        val versionCode = pm.getVersionCode(packName)
        val versionName = pm.getVersionName(packName)
        val appName = loadLabel(pm).toString()
        val appIcon = loadIcon(pm)
        val installTime = SystemHelper.getAppInstallTime(packName)
        LogUtils.d(TAG, "toAppInfo $appName $packName $activityName $versionCode $versionName")

        return AppInfoEntity(
            name = appName,
            icon = appIcon,
            packageName = packName,
            activityName = activityName,
            appVersionCode = versionCode,
            appVersionName = versionName,
            isEnable = true,
            installTime = installTime
        )
    }


    private fun PackageManager.getVersionCode(packageName: String): Number {
        return try {
            val info = getPackageInfo(packageName, 0)
            info.longVersionCode
        } catch (e: Exception) {
            0
        }
    }

    private fun PackageManager.getVersionName(packageName: String): String {
        return try {
            val info = getPackageInfo(packageName, 0)
            info.versionName
        } catch (e: Exception) {
            ""
        }
    }

}