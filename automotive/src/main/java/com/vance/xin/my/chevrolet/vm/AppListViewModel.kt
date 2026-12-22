package com.vance.xin.my.chevrolet.vm

import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vance.xin.my.chevrolet.App
import com.vance.xin.my.chevrolet.R
import com.vance.xin.my.chevrolet.data.LauncherPrefs
import com.vance.xin.my.chevrolet.entity.AppInfoEntity
import com.vance.xin.my.chevrolet.utils.AppIconCache
import com.vance.xin.my.chevrolet.utils.LogUtils
import com.vance.xin.my.chevrolet.utils.OsUtils
import com.vance.xin.my.chevrolet.utils.SystemHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private const val TAG = "AppListViewModel"

data class AppListUiState(
    val isLoading: Boolean = true,
    val allApps: List<AppInfoEntity> = emptyList(),
    val visibleApps: List<AppInfoEntity> = emptyList(),
    val pinnedApps: List<AppInfoEntity> = emptyList(),
    val navShortcut: AppInfoEntity? = null,
    val linkShortcut: AppInfoEntity? = null,
    val defaultMusicApp: AppInfoEntity? = null,
    val pages: List<List<AppInfoEntity>> = listOf(emptyList()),
    val columns: Int = LauncherPrefs.DEFAULT_GRID_COLUMNS,
    val rows: Int = 2,
    val totalInstalledCount: Int = 0,
    val hiddenCount: Int = 0
)

class AppListViewModel : ViewModel() {

    private val prefs by lazy { LauncherPrefs(App.application) }
    private val mutex = Mutex()

    private var cachedAllApps: List<AppInfoEntity> = emptyList()

    private val _uiState = MutableStateFlow(AppListUiState())
    val uiState: StateFlow<AppListUiState> = _uiState.asStateFlow()

    @Suppress("DEPRECATION")
    fun getLocalAppList() {
        viewModelScope.launch(Dispatchers.IO) {
            mutex.withLock {
                val intent = Intent(Intent.ACTION_MAIN, null).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                }
                val pm = OsUtils.getPackageManager(App.application)
                val resolveInfoList = runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        pm?.queryIntentActivities(
                            intent,
                            PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
                        )
                    } else {
                        pm?.queryIntentActivities(intent, PackageManager.MATCH_ALL)
                    }
                }.getOrNull()

                val apps = resolveInfoList
                    ?.mapNotNull { info -> info?.toAppInfo(pm) }
                    ?.distinctBy { it.componentKey }
                    ?.sortedWith(compareBy<AppInfoEntity> { it.installTime }.thenBy { it.name })
                    .orEmpty()

                cachedAllApps = apps
                LogUtils.d(TAG, "getLocalAppList loaded=${apps.size}, iconCache=${AppIconCache.currentSizeBytes() / 1024}KB")
                emitComputedState()
            }
        }
    }

    /**
     * 偏好变更（置顶、隐藏、列数调整）后无需重新扫 PackageManager，直接内存重建分页模型
     */
    fun refreshLayoutFromPrefs() {
        viewModelScope.launch(Dispatchers.Default) {
            mutex.withLock {
                if (cachedAllApps.isNotEmpty()) {
                    emitComputedState()
                }
            }
        }
    }

    fun togglePin(packageName: String): Boolean {
        val nowPinned = prefs.togglePinned(packageName)
        refreshLayoutFromPrefs()
        return nowPinned
    }

    fun hideApp(packageName: String) {
        prefs.hidePackage(packageName)
        refreshLayoutFromPrefs()
    }

    fun setNavShortcutPackage(packageName: String) {
        prefs.navShortcutPackage = packageName
        refreshLayoutFromPrefs()
    }

    fun setLinkShortcutPackage(packageName: String) {
        prefs.linkShortcutPackage = packageName
        refreshLayoutFromPrefs()
    }

    private fun emitComputedState() {
        val hiddenSet = prefs.getHiddenPackages()
        val pinnedPkgs = prefs.getPinnedPackages()
        val pinnedSet = pinnedPkgs.toSet()
        val columns = prefs.gridColumns
        val rows = App.application.resources.getInteger(R.integer.app_grid_rows).coerceIn(2, 3)

        val visible = AppPaginationHelper.filterVisibleApps(cachedAllApps, hiddenSet)
            .map { it.copy(isPinned = pinnedSet.contains(it.packageName)) }

        val pinned = AppPaginationHelper.resolvePinnedApps(
            visibleApps = visible,
            userPinnedPackages = pinnedPkgs,
            maxCount = LauncherPrefs.MAX_PINNED
        )
        val navShortcut = CockpitShortcutResolver.resolveNavShortcut(cachedAllApps, prefs.navShortcutPackage)
        val linkShortcut = CockpitShortcutResolver.resolveLinkShortcut(cachedAllApps, prefs.linkShortcutPackage)
        val defaultMusic = CockpitShortcutResolver.resolveMusicApp(cachedAllApps)
        val pages = AppPaginationHelper.paginate(visible, columns = columns, rows = rows)

        _uiState.value = AppListUiState(
            isLoading = false,
            allApps = cachedAllApps,
            visibleApps = visible,
            pinnedApps = pinned,
            navShortcut = navShortcut,
            linkShortcut = linkShortcut,
            defaultMusicApp = defaultMusic,
            pages = pages,
            columns = columns,
            rows = rows,
            totalInstalledCount = cachedAllApps.size,
            hiddenCount = hiddenSet.size
        )
    }

    private fun ResolveInfo.toAppInfo(pm: PackageManager): AppInfoEntity? {
        val packName = activityInfo.packageName ?: return null
        if (packName == App.application.packageName) return null

        val activityName = activityInfo.name ?: return null
        val versionCode = pm.getVersionCodeCompat(packName)
        val versionName = pm.getVersionNameCompat(packName)
        val appName = runCatching { loadLabel(pm)?.toString() }.getOrNull().orEmpty().ifBlank { packName }
        val installTime = SystemHelper.getAppInstallTime(packName)

        // 图标在 IO 线程提前降采样到 96x96px 存入有界 LRU 缓存，避免主线程解码掉帧与大内存占用
        val componentKey = "$packName/$activityName"
        runCatching {
            val drawable = loadIcon(pm)
            if (drawable != null) {
                AppIconCache.putFromDrawable(componentKey, drawable)
            }
        }

        return AppInfoEntity(
            name = appName,
            packageName = packName,
            activityName = activityName,
            appVersionCode = versionCode,
            appVersionName = versionName,
            isEnable = true,
            installTime = installTime
        )
    }

    @Suppress("DEPRECATION")
    private fun PackageManager.getVersionCodeCompat(packageName: String): Long {
        return try {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                getPackageInfo(packageName, 0)
            }
            info.longVersionCode
        } catch (_: Exception) {
            0L
        }
    }

    @Suppress("DEPRECATION")
    private fun PackageManager.getVersionNameCompat(packageName: String): String {
        return try {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                getPackageInfo(packageName, 0)
            }
            info.versionName.orEmpty()
        } catch (_: Exception) {
            ""
        }
    }
}
