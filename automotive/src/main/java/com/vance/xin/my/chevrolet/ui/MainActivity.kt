package com.vance.xin.my.chevrolet.ui

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.provider.Settings
import android.view.View
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.vance.xin.my.chevrolet.R
import com.vance.xin.my.chevrolet.base.BaseBindingActivity
import com.vance.xin.my.chevrolet.data.LauncherPrefs
import com.vance.xin.my.chevrolet.databinding.ActivityMainBinding
import com.vance.xin.my.chevrolet.entity.AppInfoEntity
import com.vance.xin.my.chevrolet.ext.onThrottledClick
import com.vance.xin.my.chevrolet.media.MediaCockpitController
import com.vance.xin.my.chevrolet.media.MediaCockpitState
import com.vance.xin.my.chevrolet.utils.AppIconCache
import com.vance.xin.my.chevrolet.utils.BrightnessHelper
import com.vance.xin.my.chevrolet.utils.LogUtils
import com.vance.xin.my.chevrolet.vm.AppListViewModel
import com.vance.xin.my.chevrolet.vm.CockpitShortcutResolver
import kotlinx.coroutines.launch

/**
 * 2024 款雪佛兰科鲁泽双联屏 CarPlay 风格自定义车机桌面
 *
 * 核心特性：
 * - 左侧座舱控制栏：单行日期与大字时钟、音乐播放控制卡（实时歌名/封面 + 上一首/播放暂停/下一首）、
 *   高德地图与手机互联（CarPlay）超大盲操磁贴（长按可自定义）、大号易拖拽 10~255 屏幕亮度条
 * - 右侧横向分页应用网格（4×2 大图标 + 底部圆点指示器 + 长按详情/隐藏）
 * - 自动适配系统 WindowInsets 精准避让原厂左侧常驻 164px Dock 栏
 */
class MainActivity : BaseBindingActivity<ActivityMainBinding>() {

    private val viewModel by viewModels<AppListViewModel>()
    private val prefs by lazy { LauncherPrefs(this) }
    private lateinit var mediaController: MediaCockpitController
    private lateinit var pageAdapter: AppPageAdapter
    private lateinit var pageLayoutManager: LinearLayoutManager
    private val pagerSnapHelper = PagerSnapHelper()

    private var currentPageIndex = 0
    private var totalPageCount = 1

    private var allInstalledApps: List<AppInfoEntity> = emptyList()
    private var currentNavApp: AppInfoEntity? = null
    private var currentLinkApp: AppInfoEntity? = null
    private var currentDefaultMusicApp: AppInfoEntity? = null
    private var latestMediaState: MediaCockpitState = MediaCockpitState()

    // 记录实测系统栏 Insets（像素），传递给诊断页面以便精确标定原厂左侧 Dock 宽度
    private var lastInsetLeftPx = 0
    private var lastInsetTopPx = 0
    private var lastInsetRightPx = 0
    private var lastInsetBottomPx = 0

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
        mediaController = MediaCockpitController(applicationContext)

        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                allInstalledApps = state.allApps
                currentNavApp = state.navShortcut
                currentLinkApp = state.linkShortcut
                currentDefaultMusicApp = state.defaultMusicApp

                pageAdapter.submitPages(state.pages, state.columns, state.rows)
                totalPageCount = state.pages.size.coerceAtLeast(1)
                currentPageIndex = currentPageIndex.coerceIn(0, totalPageCount - 1)
                updatePageIndicators()
                renderShortcutTiles()
                renderMediaState(latestMediaState)
                mBinding.tvAppsTitle.text = getString(R.string.apps_title_count, state.visibleApps.size)
            }
        }

        lifecycleScope.launch {
            mediaController.mediaState.collect { mediaState ->
                latestMediaState = mediaState
                renderMediaState(mediaState)
            }
        }
    }

    override fun initData() {
        registerPackageReceiver()
        mediaController.start()
        viewModel.getLocalAppList()
    }

    override fun onResume() {
        super.onResume()
        // 从诊断/设置页返回时立即应用最新的左侧 Dock 留白、列数与隐藏应用设置
        applyDockSafePadding()
        syncBrightnessSlider()
        mediaController.start()
        viewModel.refreshLayoutFromPrefs()
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(packageChangeReceiver) }
        if (::mediaController.isInitialized) {
            mediaController.release()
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

        mBinding.btnBrightnessDown.setOnClickListener {
            stepBrightness(-BRIGHTNESS_STEP)
        }
        mBinding.btnBrightnessUp.setOnClickListener {
            stepBrightness(BRIGHTNESS_STEP)
        }
    }

    private fun stepBrightness(delta: Int) {
        val maxProgress = BrightnessHelper.MAX_BRIGHTNESS - BrightnessHelper.MIN_BRIGHTNESS
        val nextProgress = (mBinding.seekBrightness.progress + delta).coerceIn(0, maxProgress)
        mBinding.seekBrightness.progress = nextProgress
        val brightnessValue = BrightnessHelper.MIN_BRIGHTNESS + nextProgress
        val wroteSystem = BrightnessHelper.applyBrightness(this, window, brightnessValue)
        if (!wroteSystem) {
            Toast.makeText(
                this,
                getString(R.string.toast_brightness_window_only),
                Toast.LENGTH_SHORT
            ).show()
        }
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
            mediaController.refreshSessions()
            Toast.makeText(this, getString(R.string.toast_apps_refreshed), Toast.LENGTH_SHORT).show()
        }

        mBinding.btnDiagnostics.onThrottledClick(500L) {
            openDiagnostics()
        }

        // 媒体控制卡交互
        mBinding.mediaHeaderArea.onThrottledClick(400L) {
            openActiveMusicApp()
        }
        mBinding.btnMediaPrev.onThrottledClick(250L) {
            mediaController.skipPrevious()
        }
        mBinding.btnMediaPlayPause.onThrottledClick(250L) {
            mediaController.togglePlayPause()
        }
        mBinding.btnMediaNext.onThrottledClick(250L) {
            mediaController.skipNext()
        }

        // 双大磁贴交互：单击打开对应高频应用，长按可自定义替换为任意已安装应用
        mBinding.tileShortcutNav.onThrottledClick(400L) {
            val target = currentNavApp
            if (target != null) {
                launchApp(target)
            } else {
                showShortcutPickerDialog(isNavSlot = true)
            }
        }
        mBinding.tileShortcutNav.setOnLongClickListener {
            showShortcutPickerDialog(isNavSlot = true)
            true
        }

        mBinding.tileShortcutLink.onThrottledClick(400L) {
            val target = currentLinkApp
            if (target != null) {
                launchApp(target)
            } else {
                showShortcutPickerDialog(isNavSlot = false)
            }
        }
        mBinding.tileShortcutLink.setOnLongClickListener {
            showShortcutPickerDialog(isNavSlot = false)
            true
        }
    }

    private fun renderMediaState(state: MediaCockpitState) {
        val activeMusicApp = CockpitShortcutResolver.resolveMusicApp(
            allApps = allInstalledApps,
            activeSourcePackage = state.sourcePackage
        ) ?: currentDefaultMusicApp

        val titleText = when {
            state.title.isNotBlank() -> state.title
            state.isPlaying -> getString(R.string.media_playing_now)
            else -> activeMusicApp?.name ?: getString(R.string.media_idle_title)
        }
        val subtitleText = when {
            state.artist.isNotBlank() && state.sourceAppName.isNotBlank() ->
                "${state.artist} · ${state.sourceAppName}"
            state.artist.isNotBlank() -> state.artist
            state.sourceAppName.isNotBlank() -> state.sourceAppName
            state.isPlaying -> getString(R.string.media_playing_subtitle)
            else -> getString(R.string.media_idle_subtitle)
        }

        mBinding.tvMediaTitle.text = titleText
        mBinding.tvMediaSubtitle.text = subtitleText
        mBinding.ivMediaPlayPause.setImageResource(
            if (state.isPlaying) R.drawable.ic_media_pause else R.drawable.ic_media_play
        )

        if (state.albumArt != null) {
            mBinding.ivMediaCover.setImageBitmap(state.albumArt)
        } else if (activeMusicApp != null) {
            val iconBitmap = AppIconCache.get(activeMusicApp.componentKey)
                ?: AppIconCache.loadOrGet(
                    packageManager,
                    activeMusicApp.packageName,
                    activeMusicApp.activityName,
                    activeMusicApp.componentKey
                )
            if (iconBitmap != null) {
                mBinding.ivMediaCover.setImageBitmap(iconBitmap)
            } else {
                mBinding.ivMediaCover.setImageResource(R.drawable.ic_music_note)
            }
        } else {
            mBinding.ivMediaCover.setImageResource(R.drawable.ic_music_note)
        }
    }

    private fun renderShortcutTiles() {
        bindHeroTile(
            app = currentNavApp,
            iconView = mBinding.ivShortcutNavIcon,
            nameView = mBinding.tvShortcutNavName,
            fallbackName = getString(R.string.shortcut_nav_default)
        )
        bindHeroTile(
            app = currentLinkApp,
            iconView = mBinding.ivShortcutLinkIcon,
            nameView = mBinding.tvShortcutLinkName,
            fallbackName = getString(R.string.shortcut_link_default)
        )
    }

    private fun bindHeroTile(
        app: AppInfoEntity?,
        iconView: com.pichs.xwidget.roundview.XRoundImageView,
        nameView: android.widget.TextView,
        fallbackName: String
    ) {
        if (app == null) {
            nameView.text = fallbackName
            iconView.setImageResource(R.mipmap.ic_launcher)
            return
        }
        nameView.text = app.name
        val bitmap = AppIconCache.get(app.componentKey)
            ?: AppIconCache.loadOrGet(packageManager, app.packageName, app.activityName, app.componentKey)
        if (bitmap != null) {
            iconView.setImageBitmap(bitmap)
        } else {
            iconView.setImageResource(R.mipmap.ic_launcher)
        }
    }

    private fun openActiveMusicApp() {
        val activeSource = latestMediaState.sourcePackage
        val resolved = CockpitShortcutResolver.resolveMusicApp(allInstalledApps, activeSource)
            ?: currentDefaultMusicApp
        if (resolved != null) {
            launchApp(resolved)
            return
        }
        if (activeSource.isNotBlank()) {
            val fallback = packageManager.getLaunchIntentForPackage(activeSource)
            if (fallback != null) {
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { startActivity(fallback) }
                return
            }
        }
        Toast.makeText(this, getString(R.string.toast_music_app_not_found), Toast.LENGTH_SHORT).show()
    }

    private fun showShortcutPickerDialog(isNavSlot: Boolean) {
        if (allInstalledApps.isEmpty()) return
        val labels = allInstalledApps.map { it.name }.toTypedArray()
        val titleRes = if (isNavSlot) R.string.dialog_pick_nav_shortcut else R.string.dialog_pick_link_shortcut
        AlertDialog.Builder(this)
            .setTitle(titleRes)
            .setItems(labels) { _, which ->
                val picked = allInstalledApps.getOrNull(which) ?: return@setItems
                if (isNavSlot) {
                    viewModel.setNavShortcutPackage(picked.packageName)
                } else {
                    viewModel.setLinkShortcutPackage(picked.packageName)
                }
                Toast.makeText(
                    this,
                    getString(R.string.toast_shortcut_updated, picked.name),
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNeutralButton(R.string.dialog_reset_default) { _, _ ->
                if (isNavSlot) {
                    viewModel.setNavShortcutPackage("")
                } else {
                    viewModel.setLinkShortcutPackage("")
                }
            }
            .setNegativeButton(R.string.dialog_cancel, null)
            .show()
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

        val container = mBinding.pageIndicatorContainer
        container.removeAllViews()
        val dotSize = resources.getDimensionPixelSize(R.dimen.page_dot_size)
        val dotMargin = dpToPx(6)
        for (i in 0 until totalPageCount) {
            val dot = View(this).apply {
                val active = i == currentPageIndex
                setBackgroundResource(
                    if (active) R.drawable.bg_page_dot_active else R.drawable.bg_page_dot_inactive
                )
                layoutParams = LinearLayout.LayoutParams(
                    if (active) (dotSize * 2.5f).toInt() else dotSize,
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
        val items = arrayOf(
            getString(R.string.dialog_app_info),
            getString(R.string.dialog_hide_app)
        )
        AlertDialog.Builder(this)
            .setTitle("${app.name} (${app.packageName})")
            .setItems(items) { _, which ->
                when (which) {
                    0 -> {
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

                    1 -> {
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

    companion object {
        private const val BRIGHTNESS_STEP = 25
    }
}
