package com.vance.xin.my.chevrolet.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.SeekBar
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.vance.xin.my.chevrolet.R
import com.vance.xin.my.chevrolet.base.BaseBindingActivity
import com.vance.xin.my.chevrolet.data.LauncherPrefs
import com.vance.xin.my.chevrolet.databinding.ActivityDiagnosticsBinding
import com.vance.xin.my.chevrolet.diagnostics.MonzaDiagnosticsCollector
import com.vance.xin.my.chevrolet.ext.onThrottledClick
import com.vance.xin.my.chevrolet.utils.AppIconCache
import com.vance.xin.my.chevrolet.utils.BrightnessHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 车机实机探测与双联屏设置页面
 *
 * 用于在 2024 款科鲁泽车机上：
 * 1. 一键采集屏幕/双联屏 Display、WindowInsets、3GB 内存水位、VHAL/Vendor 属性与原厂包名；
 * 2. 导出报告到应用外部存储目录，方便通过 adb pull 或文件管理器带回做第二阶段深度适配；
 * 3. 实时调整原厂左侧常驻 Dock 安全留白、网格列数、默认桌面与亮度权限。
 */
class DiagnosticsActivity : BaseBindingActivity<ActivityDiagnosticsBinding>() {

    private val prefs by lazy { LauncherPrefs(this) }
    private var latestReportText: String = ""

    private var insetLeftPx = 0
    private var insetTopPx = 0
    private var insetRightPx = 0
    private var insetBottomPx = 0

    override fun initView() {
        insetLeftPx = intent.getIntExtra(EXTRA_INSET_LEFT, 0)
        insetTopPx = intent.getIntExtra(EXTRA_INSET_TOP, 0)
        insetRightPx = intent.getIntExtra(EXTRA_INSET_RIGHT, 0)
        insetBottomPx = intent.getIntExtra(EXTRA_INSET_BOTTOM, 0)

        setupInsets()
        setupSettingsControls()
        setupTopBarActions()
    }

    override fun initObserver() = Unit

    override fun initData() {
        runProbeScan()
    }

    private fun setupInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(mBinding.diagRootContainer) { view, insets ->
            val sysBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            if (sysBars.left > 0) insetLeftPx = sysBars.left
            if (sysBars.top > 0) insetTopPx = sysBars.top
            if (sysBars.right > 0) insetRightPx = sysBars.right
            if (sysBars.bottom > 0) insetBottomPx = sysBars.bottom

            val base = (16 * resources.displayMetrics.density).toInt()
            val extraLeft = (prefs.leftDockExtraPaddingDp * resources.displayMetrics.density).toInt()
            val sysLeft = if (prefs.autoSystemLeftInset) sysBars.left else 0
            view.setPadding(
                base + sysLeft + extraLeft,
                base + sysBars.top,
                base + sysBars.right,
                base + sysBars.bottom
            )
            insets
        }
    }

    private fun setupTopBarActions() {
        mBinding.btnBack.onThrottledClick(300L) { finish() }

        mBinding.btnRescan.onThrottledClick(600L) {
            runProbeScan()
        }

        mBinding.btnCopyReport.onThrottledClick(400L) {
            if (latestReportText.isBlank()) return@onThrottledClick
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("monza_probe_report", latestReportText))
            Toast.makeText(this, "已复制完整探测报告到剪贴板", Toast.LENGTH_SHORT).show()
        }

        mBinding.btnExportReport.onThrottledClick(600L) {
            if (latestReportText.isBlank()) return@onThrottledClick
            lifecycleScope.launch {
                val result = withContext(Dispatchers.IO) {
                    MonzaDiagnosticsCollector.exportReport(this@DiagnosticsActivity, latestReportText)
                }
                result.onSuccess { file ->
                    mBinding.tvExportStatus.text = "已导出报告：${file.absolutePath}"
                    Toast.makeText(this@DiagnosticsActivity, "已导出至 ${file.name}", Toast.LENGTH_LONG).show()
                }.onFailure { err ->
                    Toast.makeText(this@DiagnosticsActivity, "导出失败: ${err.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun setupSettingsControls() {
        val currentDockDp = prefs.leftDockExtraPaddingDp
        mBinding.seekLeftDockPadding.progress = currentDockDp
        updateDockPaddingLabel(currentDockDp)

        mBinding.seekLeftDockPadding.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                updateDockPaddingLabel(progress)
                if (fromUser) {
                    prefs.leftDockExtraPaddingDp = progress
                    ViewCompat.requestApplyInsets(mBinding.diagRootContainer)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        })

        mBinding.switchAutoInset.isChecked = prefs.autoSystemLeftInset
        mBinding.switchAutoInset.setOnCheckedChangeListener { _, isChecked ->
            prefs.autoSystemLeftInset = isChecked
            updateDockPaddingLabel(prefs.leftDockExtraPaddingDp)
            ViewCompat.requestApplyInsets(mBinding.diagRootContainer)
        }

        updateColumnButtons(prefs.gridColumns)
        mBinding.btnCols4.onThrottledClick(250L) {
            prefs.gridColumns = 4
            updateColumnButtons(4)
        }
        mBinding.btnCols5.onThrottledClick(250L) {
            prefs.gridColumns = 5
            updateColumnButtons(5)
        }

        mBinding.switchGearOverlay.isChecked = prefs.showGearOverlay
        mBinding.switchGearOverlay.setOnCheckedChangeListener { _, isChecked ->
            prefs.showGearOverlay = isChecked
        }

        updateHiddenCountButton()
        mBinding.btnRestoreHidden.onThrottledClick(300L) {
            prefs.clearHiddenPackages()
            updateHiddenCountButton()
            Toast.makeText(this, "已恢复全部隐藏应用", Toast.LENGTH_SHORT).show()
        }

        mBinding.btnSetDefaultHome.onThrottledClick(400L) {
            val opened = runCatching {
                startActivity(Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }.isSuccess
            if (!opened) {
                runCatching {
                    startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }.onFailure {
                    Toast.makeText(this, "请通过 scripts/monza_adb_tune.sh set-home 设置默认桌面", Toast.LENGTH_LONG).show()
                }
            }
        }

        mBinding.btnGrantBrightness.onThrottledClick(400L) {
            if (BrightnessHelper.canWriteSystemSettings(this)) {
                Toast.makeText(this, "已获得系统全局亮度调节权限", Toast.LENGTH_SHORT).show()
            } else {
                runCatching {
                    startActivity(BrightnessHelper.buildWriteSettingsIntent(this))
                }.onFailure {
                    Toast.makeText(this, "可使用 ADB 授权：scripts/monza_adb_tune.sh grant", Toast.LENGTH_LONG).show()
                }
            }
        }

        mBinding.btnOpenSystemSettings.onThrottledClick(400L) {
            runCatching {
                startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }.onFailure {
                Toast.makeText(this, "无法直接打开系统设置，可通过 *#111#* 原生设置入口进入", Toast.LENGTH_LONG).show()
            }
        }

        mBinding.btnClearCache.onThrottledClick(400L) {
            AppIconCache.clear()
            Toast.makeText(this, "已释放桌面图标内存缓存", Toast.LENGTH_SHORT).show()
            runProbeScan()
        }
    }

    private fun updateDockPaddingLabel(dp: Int) {
        val autoText = if (prefs.autoSystemLeftInset) "叠加系统 Insets(${insetLeftPx}px)" else "仅手动留白"
        mBinding.tvDockPaddingValue.text = "当前额外留白: $dp dp（$autoText）"
    }

    private fun updateColumnButtons(columns: Int) {
        val goldText = ContextCompat.getColor(this, R.color.chevy_gold)
        val primaryText = ContextCompat.getColor(this, R.color.cockpit_text_primary)
        if (columns == 4) {
            mBinding.btnCols4.setBackgroundResource(R.drawable.bg_cockpit_pill_gold)
            mBinding.btnCols4.setTextColor(goldText)
            mBinding.btnCols5.setBackgroundResource(R.drawable.bg_cockpit_pill)
            mBinding.btnCols5.setTextColor(primaryText)
        } else {
            mBinding.btnCols5.setBackgroundResource(R.drawable.bg_cockpit_pill_gold)
            mBinding.btnCols5.setTextColor(goldText)
            mBinding.btnCols4.setBackgroundResource(R.drawable.bg_cockpit_pill)
            mBinding.btnCols4.setTextColor(primaryText)
        }
    }

    private fun updateHiddenCountButton() {
        val count = prefs.getHiddenPackages().size
        mBinding.btnRestoreHidden.text = "恢复已隐藏应用 ($count)"
    }

    private fun runProbeScan() {
        mBinding.tvDiagSummary.text = "正在扫描硬件、双联屏与 VHAL 属性..."
        mBinding.tvProbeReport.text = "正在采集，请稍候..."
        lifecycleScope.launch {
            val report = withContext(Dispatchers.IO) {
                MonzaDiagnosticsCollector.collect(
                    context = applicationContext,
                    carController = null,
                    insetLeftPx = insetLeftPx,
                    insetTopPx = insetTopPx,
                    insetRightPx = insetRightPx,
                    insetBottomPx = insetBottomPx
                )
            }
            latestReportText = report.fullText
            mBinding.tvDiagSummary.text = report.summaryLine
            mBinding.tvProbeReport.text = report.fullText
        }
    }

    companion object {
        const val EXTRA_INSET_LEFT = "extra_inset_left"
        const val EXTRA_INSET_TOP = "extra_inset_top"
        const val EXTRA_INSET_RIGHT = "extra_inset_right"
        const val EXTRA_INSET_BOTTOM = "extra_inset_bottom"
    }
}
