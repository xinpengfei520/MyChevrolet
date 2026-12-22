package com.vance.xin.my.chevrolet.ui

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.vance.xin.my.chevrolet.R
import com.vance.xin.my.chevrolet.base.BaseBindingActivity
import com.vance.xin.my.chevrolet.car.CarConnectionStatus
import com.vance.xin.my.chevrolet.car.CarVehicleController
import com.vance.xin.my.chevrolet.car.GearPosition
import com.vance.xin.my.chevrolet.car.VehicleState
import com.vance.xin.my.chevrolet.data.LauncherPrefs
import com.vance.xin.my.chevrolet.databinding.ActivityMainBinding
import com.vance.xin.my.chevrolet.databinding.ItemPinnedAppBinding
import com.vance.xin.my.chevrolet.diagnostics.MonzaDiagnosticsCollector
import com.vance.xin.my.chevrolet.entity.AppInfoEntity
import com.vance.xin.my.chevrolet.ext.gone
import com.vance.xin.my.chevrolet.ext.onThrottledClick
import com.vance.xin.my.chevrolet.ext.visible
import com.vance.xin.my.chevrolet.utils.AppIconCache
import com.vance.xin.my.chevrolet.utils.BrightnessHelper
import com.vance.xin.my.chevrolet.utils.LogUtils
import com.vance.xin.my.chevrolet.vm.AppListViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * 2024 款雪佛兰科鲁泽双联屏 CarPlay 风格自定义车机桌面
 *
 * 核心特性：
 * - 左侧座舱信息卡（时间、挡位、车速、3GB 内存监控、10~255 亮度调节、4 格快捷置顶）
 * - 右侧横向分页应用网格（支持左右滑页 + 按钮翻页 + 长按置顶/隐藏）
 * - 自动适配系统 WindowInsets 并支持手动微调原厂左侧常驻 Dock 避让留白
 * - 车控 API 全量空安全与权限异常隔离，内置实机探针入口
 */
class MainActivity : BaseBindingActivity<ActivityMainBinding>() {

    private val viewModel by viewModels<AppListViewModel>()
    private val prefs by lazy { LauncherPrefs(this) }
    private lateinit var carController: CarVehicleController
    private lateinit var pageAdapter: AppPageAdapter
    private lateinit var pageLayoutManager: LinearLayoutManager
    private val pagerSnapHelper = PagerSnapHelper()

    private var gearHideJob: Job? = null
    private var memoryMonitorJob: Job? = null
    private var currentPageIndex = 0
    private var totalPageCount = 1

    // 记录实测系统栏 Insets（像素），传递给诊断页面以便精确标定原厂左侧 Dock 宽度
    private var lastInsetLeftPx = 0
    private var lastInsetTopPx = 0
    private var lastInsetRightPx = 0
    private var lastInsetBottomPx = 0

    private val demoGearCycle = listOf(
        GearPosition.PARK,
        GearPosition.REVERSE,
        GearPosition.NEUTRAL,
        GearPosition.DRIVE
    )
    private var demoGearCursor = 0

    private val packageChangeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            LogUtils.d(TAG, "Package changed: ${intent?.action}, reloading app list")
            viewModel.getLocalAppList()
        }
    }

    override fun initView() {
        setupInsetsAndDockPadding()
        setupAppPager()
        setupBrightnessControls()
        setupClickActions()
    }

    override fun initObserver() {
        carController = CarVehicleController(applicationContext)

        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                pageAdapter.submitPages(state.pages, state.columns)
                totalPageCount = state.pages.size.coerceAtLeast(1)
                currentPageIndex = currentPageIndex.coerceIn(0, totalPageCount - 1)
                updatePageIndicators()
                renderPinnedApps(state.pinnedApps)
                mBinding.tvAppsTitle.text = getString(R.string.apps_title_count, state.visibleApps.size)
            }
        }

        lifecycleScope.launch {
            carController.vehicleState.collect { vehicleState ->
                renderVehicleState(vehicleState)
            }
        }

        lifecycleScope.launch {
            carController.gearShiftEvents.collect { gear ->
                if (prefs.showGearOverlay) {
                    showGearOverlay(gear, carController.vehicleState.value.isDemoMode)
                }
            }
        }
    }

    override fun initData() {
        registerPackageReceiver()
        carController.connect()
        viewModel.getLocalAppList()
    }

    override fun onResume() {
        super.onResume()
        // 从诊断/设置页返回时立即应用最新的左侧 Dock 留白、列数与隐藏应用设置
        applyDockSafePadding()
        syncBrightnessSlider()
        viewModel.refreshLayoutFromPrefs()
        startMemoryMonitor()
    }

    override fun onPause() {
        super.onPause()
        memoryMonitorJob?.cancel()
    }

    override fun onDestroy() {
        gearHideJob?.cancel()
        memoryMonitorJob?.cancel()
        runCatching { unregisterReceiver(packageChangeReceiver) }
        if (::carController.isInitialized) {
            carController.release()
        }
        super.onDestroy()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // 作为默认桌面（HOME），在第一页按返回键不退出；在其它页按返回键平滑回到首页
        if (currentPageIndex > 0) {
            scrollToPage(0)
        }
    }

    private fun setupInsetsAndDockPadding() {
        ViewCompat.setOnApplyWindowInsetsListener(mBinding.rootContainer) { _, insets ->
            val sysBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            lastInsetLeftPx = sysBars.left
            lastInsetTopPx = sysBars.top
            lastInsetRightPx = sysBars.right
            lastInsetBottomPx = sysBars.bottom
            applyDockSafePadding()
            insets
        }
        applyDockSafePadding()
    }

    private fun applyDockSafePadding() {
        val basePadding = dpToPx(16)
        val extraLeftDock = dpToPx(prefs.leftDockExtraPaddingDp)
        val sysLeft = if (prefs.autoSystemLeftInset) lastInsetLeftPx else 0
        val left = basePadding + sysLeft + extraLeftDock
        val top = basePadding + lastInsetTopPx
        val right = basePadding + lastInsetRightPx
        val bottom = basePadding + lastInsetBottomPx
        mBinding.contentContainer.setPadding(left, top, right, bottom)
    }

    private fun setupAppPager() {
        pageAdapter = AppPageAdapter(
            onAppClick = { launchApp(it) },
            onAppLongClick = { showAppActionDialog(it) }
        )
        pageLayoutManager = LinearLayoutManager(this, RecyclerView.HORIZONTAL, false)
        mBinding.rvAppPages.apply {
            layoutManager = pageLayoutManager
            adapter = pageAdapter
            setHasFixedSize(true)
            pagerSnapHelper.attachToRecyclerView(this)
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                    if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                        val snapView = pagerSnapHelper.findSnapView(pageLayoutManager) ?: return
                        val pos = pageLayoutManager.getPosition(snapView)
                        if (pos != RecyclerView.NO_POSITION && pos != currentPageIndex) {
                            currentPageIndex = pos
                            updatePageIndicators()
                        }
                    }
                }
            })
        }
    }

    private fun setupBrightnessControls() {
        syncBrightnessSlider()
        mBinding.seekBrightness.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val brightnessValue = BrightnessHelper.MIN_BRIGHTNESS + progress
                val percent = ((brightnessValue * 100f) / BrightnessHelper.MAX_BRIGHTNESS).toInt()
                    .coerceIn(4, 100)
                mBinding.tvBrightnessPercent.text = "$percent%"
                if (fromUser) {
                    BrightnessHelper.applyBrightness(this@MainActivity, window, brightnessValue)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                val value = BrightnessHelper.MIN_BRIGHTNESS + (seekBar?.progress ?: 0)
                val wroteSystem = BrightnessHelper.applyBrightness(this@MainActivity, window, value)
                if (!wroteSystem) {
                    Toast.makeText(
                        this@MainActivity,
                        getString(R.string.toast_brightness_window_only),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        })
    }

    private fun syncBrightnessSlider() {
        val current = BrightnessHelper.getCurrentBrightness(this)
        val progress = (current - BrightnessHelper.MIN_BRIGHTNESS)
            .coerceIn(0, BrightnessHelper.MAX_BRIGHTNESS - BrightnessHelper.MIN_BRIGHTNESS)
        mBinding.seekBrightness.progress = progress
        val percent = ((current * 100f) / BrightnessHelper.MAX_BRIGHTNESS).toInt().coerceIn(4, 100)
        mBinding.tvBrightnessPercent.text = "$percent%"
    }

    private fun setupClickActions() {
        mBinding.btnRefresh.onThrottledClick(600L) {
            viewModel.getLocalAppList()
            Toast.makeText(this, getString(R.string.toast_apps_refreshed), Toast.LENGTH_SHORT).show()
        }

        mBinding.btnDiagnostics.onThrottledClick(500L) {
            openDiagnostics()
        }

        mBinding.telemetryInfoArea.onThrottledClick(500L) {
            openDiagnostics()
        }

        // 点击挡位卡片：非连接态或调试时可循环演示 P/R/N/D 换挡浮层效果
        mBinding.gearTile.onThrottledClick(350L) {
            val nextGear = demoGearCycle[demoGearCursor % demoGearCycle.size]
            demoGearCursor++
            carController.simulateGearShift(nextGear)
        }

        mBinding.btnPrevPage.onThrottledClick(250L) {
            if (currentPageIndex > 0) {
                scrollToPage(currentPageIndex - 1)
            }
        }

        mBinding.btnNextPage.onThrottledClick(250L) {
            if (currentPageIndex < totalPageCount - 1) {
                scrollToPage(currentPageIndex + 1)
            }
        }
    }

    private fun openDiagnostics() {
        val intent = Intent(this, DiagnosticsActivity::class.java).apply {
            putExtra(DiagnosticsActivity.EXTRA_INSET_LEFT, lastInsetLeftPx)
            putExtra(DiagnosticsActivity.EXTRA_INSET_TOP, lastInsetTopPx)
            putExtra(DiagnosticsActivity.EXTRA_INSET_RIGHT, lastInsetRightPx)
            putExtra(DiagnosticsActivity.EXTRA_INSET_BOTTOM, lastInsetBottomPx)
        }
        startActivity(intent)
    }

    private fun scrollToPage(targetIndex: Int) {
        val clamped = targetIndex.coerceIn(0, totalPageCount - 1)
        currentPageIndex = clamped
        mBinding.rvAppPages.smoothScrollToPosition(clamped)
        updatePageIndicators()
    }

    private fun updatePageIndicators() {
        mBinding.tvPageInfo.text = "${currentPageIndex + 1} / $totalPageCount"
        mBinding.btnPrevPage.alpha = if (currentPageIndex > 0) 1.0f else 0.4f
        mBinding.btnNextPage.alpha = if (currentPageIndex < totalPageCount - 1) 1.0f else 0.4f

        val container = mBinding.pageIndicatorContainer
        container.removeAllViews()
        val dotSize = dpToPx(8)
        val dotMargin = dpToPx(4)
        for (i in 0 until totalPageCount) {
            val dot = View(this).apply {
                val active = i == currentPageIndex
                setBackgroundResource(
                    if (active) R.drawable.bg_page_dot_active else R.drawable.bg_page_dot_inactive
                )
                layoutParams = LinearLayout.LayoutParams(
                    if (active) dotSize * 2 else dotSize,
                    dotSize
                ).apply {
                    marginStart = dotMargin
                    marginEnd = dotMargin
                }
                setOnClickListener { scrollToPage(i) }
            }
            container.addView(dot)
        }
    }

    private fun renderPinnedApps(pinnedApps: List<AppInfoEntity>) {
        val container = mBinding.pinnedContainer
        container.removeAllViews()
        val inflater = LayoutInflater.from(this)

        if (pinnedApps.isEmpty()) {
            return
        }

        pinnedApps.forEach { app ->
            val itemBinding = ItemPinnedAppBinding.inflate(inflater, container, false)
            itemBinding.tvPinnedName.text = app.name
            val bitmap = AppIconCache.get(app.componentKey)
                ?: AppIconCache.loadOrGet(packageManager, app.packageName, app.activityName, app.componentKey)
            if (bitmap != null) {
                itemBinding.ivPinnedIcon.setImageBitmap(bitmap)
            } else {
                itemBinding.ivPinnedIcon.setImageResource(R.mipmap.ic_launcher)
            }
            itemBinding.root.onThrottledClick(400L) {
                launchApp(app)
            }
            itemBinding.root.setOnLongClickListener {
                showAppActionDialog(app)
                true
            }
            container.addView(itemBinding.root)
        }
    }

    private fun renderVehicleState(state: VehicleState) {
        val gearColor = ContextCompat.getColor(this, resolveGearColorRes(state.gear))
        val gearLabel = resolveGearLabel(state.gear)
        mBinding.tvGearCode.text = state.gear.shortLabel
        mBinding.tvGearCode.setTextColor(gearColor)
        mBinding.tvGearLabel.text = if (state.isDemoMode) {
            getString(R.string.gear_demo_suffix, gearLabel)
        } else {
            gearLabel
        }

        mBinding.tvSpeedValue.text = state.speedKmh?.let {
            String.format(Locale.US, "%.0f", it)
        } ?: "--"

        mBinding.tvCarStatus.text = when (state.connectionStatus) {
            CarConnectionStatus.CONNECTED -> getString(R.string.car_status_connected, state.subscribedProperties.size)
            CarConnectionStatus.PERMISSION_DENIED -> getString(R.string.car_status_permission_denied)
            CarConnectionStatus.UNAVAILABLE -> getString(R.string.car_status_unavailable)
            CarConnectionStatus.ERROR -> getString(R.string.car_status_error)
            CarConnectionStatus.CONNECTING -> getString(R.string.car_status_connecting)
        }
    }

    private fun showGearOverlay(gear: GearPosition, isDemo: Boolean) {
        val gearColor = ContextCompat.getColor(this, resolveGearColorRes(gear))
        mBinding.tvGearOverlayHint.text = getString(
            if (isDemo) R.string.gear_demo_hint else R.string.main_current_gear
        )
        mBinding.currentGearTextView.text = gear.shortLabel
        mBinding.currentGearTextView.setTextColor(gearColor)
        mBinding.tvGearOverlaySub.text = resolveGearLabel(gear)

        mBinding.gearOverlayContainer.visible()
        mBinding.gearOverlayContainer.alpha = 1f

        // 连续快速换挡时先取消上一次延时隐藏任务，防止提前隐藏新挡位提示
        gearHideJob?.cancel()
        gearHideJob = lifecycleScope.launch {
            delay(1400L)
            mBinding.gearOverlayContainer.gone()
        }
    }

    private fun resolveGearLabel(gear: GearPosition): String {
        return when (gear) {
            GearPosition.PARK -> getString(R.string.gear_park)
            GearPosition.REVERSE -> getString(R.string.gear_reverse)
            GearPosition.NEUTRAL -> getString(R.string.gear_neutral)
            GearPosition.DRIVE -> getString(R.string.gear_drive)
            GearPosition.UNKNOWN -> getString(R.string.gear_unknown)
            else -> getString(R.string.gear_numbered, gear.shortLabel)
        }
    }

    private fun resolveGearColorRes(gear: GearPosition): Int {
        return when (gear) {
            GearPosition.PARK -> R.color.gear_park
            GearPosition.REVERSE -> R.color.gear_reverse
            GearPosition.NEUTRAL -> R.color.gear_neutral
            GearPosition.DRIVE -> R.color.gear_drive
            GearPosition.UNKNOWN -> R.color.gear_unknown
            else -> R.color.chevy_gold
        }
    }

    private fun startMemoryMonitor() {
        memoryMonitorJob?.cancel()
        memoryMonitorJob = lifecycleScope.launch {
            while (isActive) {
                val mem = withContext(Dispatchers.IO) {
                    MonzaDiagnosticsCollector.captureMemorySnapshot(applicationContext)
                }
                mBinding.tvMemoryBadge.text = getString(
                    R.string.memory_badge_format,
                    mem.availMb.toInt(),
                    mem.totalMb.toInt(),
                    mem.appPssMb.toInt()
                )
                delay(10_000L)
            }
        }
    }

    private fun launchApp(app: AppInfoEntity) {
        runCatching {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(app.packageName, app.activityName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            startActivity(intent)
        }.onFailure { err ->
            LogUtils.e(TAG, "Failed to launch ${app.componentKey}: ${err.message}")
            // 回退尝试包名默认 launchIntent
            val fallback = packageManager.getLaunchIntentForPackage(app.packageName)
            if (fallback != null) {
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { startActivity(fallback) }
            } else {
                Toast.makeText(this, getString(R.string.toast_launch_failed, app.name), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showAppActionDialog(app: AppInfoEntity) {
        val pinAction = getString(if (app.isPinned) R.string.dialog_unpin_app else R.string.dialog_pin_app)
        val items = arrayOf(
            pinAction,
            getString(R.string.dialog_app_info),
            getString(R.string.dialog_hide_app)
        )
        AlertDialog.Builder(this)
            .setTitle("${app.name} (${app.packageName})")
            .setItems(items) { _, which ->
                when (which) {
                    0 -> {
                        val pinned = viewModel.togglePin(app.packageName)
                        Toast.makeText(
                            this,
                            getString(if (pinned) R.string.toast_pinned else R.string.toast_unpinned, app.name),
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    1 -> {
                        runCatching {
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.parse("package:${app.packageName}")
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            startActivity(intent)
                        }.onFailure {
                            Toast.makeText(this, getString(R.string.toast_app_details_unavailable), Toast.LENGTH_SHORT).show()
                        }
                    }

                    2 -> {
                        viewModel.hideApp(app.packageName)
                        Toast.makeText(
                            this,
                            getString(R.string.toast_hidden, app.name),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .setNegativeButton(R.string.dialog_cancel, null)
            .show()
    }

    private fun registerPackageReceiver() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        registerReceiver(packageChangeReceiver, filter)
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }
}
