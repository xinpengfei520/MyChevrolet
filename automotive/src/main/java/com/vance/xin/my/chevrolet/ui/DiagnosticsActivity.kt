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
import com.vance.xin.my.chevrolet.media.MediaCockpitController
import com.vance.xin.my.chevrolet.service.FloatingBackAccessibilityService
import com.vance.xin.my.chevrolet.utils.AppIconCache
import com.vance.xin.my.chevrolet.utils.BrightnessHelper
import com.vance.xin.my.chevrolet.utils.LocaleHelper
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
            Toast.makeText(this, getString(R.string.toast_report_copied), Toast.LENGTH_SHORT).show()
        }

        mBinding.btnExportReport.onThrottledClick(600L) {
            if (latestReportText.isBlank()) return@onThrottledClick
            lifecycleScope.launch {
                val result = withContext(Dispatchers.IO) {
                    MonzaDiagnosticsCollector.exportReport(this@DiagnosticsActivity, latestReportText)
                }
                result.onSuccess { file ->
                    mBinding.tvExportStatus.text = getString(R.string.diag_export_done, file.absolutePath)
                    Toast.makeText(
                        this@DiagnosticsActivity,
                        getString(R.string.toast_report_exported, file.name),
                        Toast.LENGTH_LONG
                    ).show()
                }.onFailure { err ->
                    Toast.makeText(
                        this@DiagnosticsActivity,
                        getString(R.string.toast_report_export_failed, err.message.orEmpty()),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun setupSettingsControls() {
        setupLanguageControls()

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

        mBinding.switchFloatingBack.isChecked = prefs.floatingBackEnabled
        mBinding.switchFloatingBack.setOnCheckedChangeListener { _, isChecked ->
            prefs.floatingBackEnabled = isChecked
            val applied = FloatingBackAccessibilityService.setOverlayEnabledIfRunning(isChecked)
            if (isChecked && !applied) {
                Toast.makeText(this, getString(R.string.toast_floating_back_enable_tip), Toast.LENGTH_LONG).show()
                runCatching {
                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
        }

        mBinding.btnGrantMediaAccess.onThrottledClick(400L) {
            if (MediaCockpitController.isNotificationListenerEnabled(this)) {
                Toast.makeText(this, getString(R.string.toast_media_access_granted), Toast.LENGTH_SHORT).show()
            } else {
                runCatching {
                    startActivity(
                        Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }.onFailure {
                    Toast.makeText(this, getString(R.string.toast_media_access_adb_tip), Toast.LENGTH_LONG).show()
                }
            }
        }

        updateHiddenCountButton()
        mBinding.btnRestoreHidden.onThrottledClick(300L) {
            prefs.clearHiddenPackages()
            updateHiddenCountButton()
            Toast.makeText(this, getString(R.string.toast_hidden_restored), Toast.LENGTH_SHORT).show()
        }

        mBinding.btnSetDefaultHome.onThrottledClick(400L) {
            val opened = runCatching {
                startActivity(Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }.isSuccess
            if (!opened) {
                runCatching {
                    startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }.onFailure {
                    Toast.makeText(this, getString(R.string.toast_home_adb_tip), Toast.LENGTH_LONG).show()
                }
            }
        }

        mBinding.btnGrantBrightness.onThrottledClick(400L) {
            if (BrightnessHelper.canWriteSystemSettings(this)) {
                Toast.makeText(this, getString(R.string.toast_brightness_granted), Toast.LENGTH_SHORT).show()
            } else {
                runCatching {
                    startActivity(BrightnessHelper.buildWriteSettingsIntent(this))
                }.onFailure {
                    Toast.makeText(this, getString(R.string.toast_brightness_adb_tip), Toast.LENGTH_LONG).show()
                }
            }
        }

        mBinding.btnOpenSystemSettings.onThrottledClick(400L) {
            runCatching {
                startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }.onFailure {
                Toast.makeText(this, getString(R.string.toast_settings_unavailable), Toast.LENGTH_LONG).show()
            }
        }

        mBinding.btnClearCache.onThrottledClick(400L) {
            AppIconCache.clear()
            Toast.makeText(this, getString(R.string.toast_cache_cleared), Toast.LENGTH_SHORT).show()
            runProbeScan()
        }
    }

    private fun setupLanguageControls() {
        val buttons = listOf(
            mBinding.btnLangSystem to LauncherPrefs.LANG_SYSTEM,
            mBinding.btnLangEn to LauncherPrefs.LANG_EN,
            mBinding.btnLangZh to LauncherPrefs.LANG_ZH_CN,
            mBinding.btnLangJa to LauncherPrefs.LANG_JA,
            mBinding.btnLangKo to LauncherPrefs.LANG_KO
        )
        val currentTag = LocaleHelper.getCurrentSelectedTag(this)
        updateLanguageButtons(buttons, currentTag)

        buttons.forEach { (button, tag) ->
            button.onThrottledClick(300L) {
                if (LocaleHelper.getCurrentSelectedTag(this) == tag) return@onThrottledClick
                updateLanguageButtons(buttons, tag)
                LocaleHelper.setAppLanguage(this, tag)
            }
        }
    }

    private fun updateLanguageButtons(
        buttons: List<Pair<android.widget.TextView, String>>,
        selectedTag: String
    ) {
        val goldText = ContextCompat.getColor(this, R.color.chevy_gold)
        val primaryText = ContextCompat.getColor(this, R.color.cockpit_text_primary)
        buttons.forEach { (button, tag) ->
            val selected = tag == selectedTag
            button.setBackgroundResource(
                if (selected) R.drawable.bg_cockpit_pill_gold else R.drawable.bg_cockpit_pill
            )
            button.setTextColor(if (selected) goldText else primaryText)
        }
    }

    private fun updateDockPaddingLabel(dp: Int) {
        val autoText = if (prefs.autoSystemLeftInset) {
            getString(R.string.diag_dock_inset_auto, insetLeftPx)
        } else {
            getString(R.string.diag_dock_inset_manual)
        }
        mBinding.tvDockPaddingValue.text = getString(R.string.diag_dock_padding_value, dp, autoText)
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
        mBinding.btnRestoreHidden.text = getString(R.string.diag_restore_hidden, count)
    }

    private fun runProbeScan() {
        mBinding.tvDiagSummary.text = getString(R.string.diag_scanning_summary)
        mBinding.tvProbeReport.text = getString(R.string.diag_scanning_body)
        lifecycleScope.launch {
            val report = withContext(Dispatchers.IO) {
                MonzaDiagnosticsCollector.collect(
                    context = this@DiagnosticsActivity,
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
