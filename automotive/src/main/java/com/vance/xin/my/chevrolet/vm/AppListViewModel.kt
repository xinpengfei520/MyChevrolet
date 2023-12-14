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
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex


private const val TAG = "AppListViewModel"

class AppListViewModel : ViewModel() {

    private val _appInfoFlow = MutableSharedFlow<MutableList<AppInfoEntity>>()
    val appInfoFlow = _appInfoFlow.asSharedFlow()

    private val mutex = Mutex()

    @Suppress("DEPRECATION")
    fun getLocalAppList() {
        viewModelScope.launch(Dispatchers.IO) {
            mutex.lock()
            val intent = Intent(Intent.ACTION_MAIN, null)
            intent.addCategory(Intent.CATEGORY_LAUNCHER)

            val list = mutableListOf<AppInfoEntity>()
            val localListDeferred = async(Dispatchers.IO) {
                val pm = OsUtils.getPackageManager(App.application)
                val resolveInfoList = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm?.queryIntentActivities(
                        intent,
                        PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
                    )
                } else {
                    pm?.queryIntentActivities(intent, PackageManager.MATCH_ALL)
                }
                resolveInfoList?.mapNotNull { it?.toAppInfo(pm) }
            }
            localListDeferred.await()?.let {
                list.addAll(it)
            }
            list.sortBy { it.installTime }
            LogUtils.d(TAG, "getLocalAppList ${list.size}")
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


    @Suppress("DEPRECATION")
    private fun PackageManager.getVersionCode(packageName: String): Number {
        return try {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                getPackageInfo(packageName, 0)
            }
            info.longVersionCode
        } catch (e: Exception) {
            0
        }
    }

    @Suppress("DEPRECATION")
    private fun PackageManager.getVersionName(packageName: String): String {
        return try {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                getPackageInfo(packageName, 0)
            }
            info.versionName
        } catch (e: Exception) {
            ""
        }
    }

}