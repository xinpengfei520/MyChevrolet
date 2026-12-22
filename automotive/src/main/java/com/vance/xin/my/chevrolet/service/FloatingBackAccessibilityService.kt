package com.vance.xin.my.chevrolet.service

import android.accessibilityservice.AccessibilityService
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import com.vance.xin.my.chevrolet.R
import com.vance.xin.my.chevrolet.data.LauncherPrefs
import com.vance.xin.my.chevrolet.utils.LogUtils
import java.lang.ref.WeakReference
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * 全局悬浮返回圆点无障碍服务（适配 2024 款科鲁泽无系统返回键车机）
 *
 * 特性：
 * - 使用 TYPE_ACCESSIBILITY_OVERLAY 全局悬浮于所有第三方/系统应用之上，零事件监听开销；
 * - 单击即触发系统级全局返回（GLOBAL_ACTION_BACK），解决进入设置或第三方子页面后无法返回的痛点；
 * - 支持任意拖动，松手后自动吸附到屏幕左侧（避让 164px 原厂 Dock）或右侧边缘并持久化保存位置；
 * - 静置自动降低透明度，避免遮挡或分散驾驶注意力。
 */
class FloatingBackAccessibilityService : AccessibilityService() {

    private var windowManager: WindowManager? = null
    private var floatingView: FrameLayout? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var snapAnimator: ValueAnimator? = null

    private val prefs by lazy { LauncherPrefs(this) }
    private val mainHandler = Handler(Looper.getMainLooper())
    private val dimRunnable = Runnable {
        floatingView?.animate()?.alpha(IDLE_ALPHA)?.setDuration(250L)?.start()
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instanceRef = WeakReference(this)
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        LogUtils.d(TAG, "FloatingBackAccessibilityService connected")
        if (prefs.floatingBackEnabled) {
            attachOverlay()
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (floatingView != null) {
            clampAndUpdatePosition()
        }
    }

    override fun onUnbind(intent: android.content.Intent?): Boolean {
        detachOverlay()
        if (instanceRef?.get() === this) {
            instanceRef = null
        }
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        detachOverlay()
        if (instanceRef?.get() === this) {
            instanceRef = null
        }
        super.onDestroy()
    }

    fun setOverlayEnabled(enabled: Boolean) {
        mainHandler.post {
            if (enabled) {
                attachOverlay()
            } else {
                detachOverlay()
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun attachOverlay() {
        if (floatingView != null) return
        val wm = windowManager ?: return

        val dotSizePx = resources.getDimensionPixelSize(R.dimen.floating_back_size)
        val iconSizePx = resources.getDimensionPixelSize(R.dimen.floating_back_icon_size)
        val (containerW, containerH) = getOverlayContainerSize(dotSizePx)

        val defaultX = containerW - dotSizePx - edgeMarginPx()
        val defaultY = ((containerH - dotSizePx) / 2f).roundToInt()
        val savedX = prefs.floatingBackX
        val savedY = prefs.floatingBackY
        val initialX = if (savedX >= 0) savedX.coerceIn(edgeMarginPx(), defaultX) else defaultX
        val initialY = if (savedY >= 0) savedY.coerceIn(edgeMarginPx(), maxYPx(containerH, dotSizePx)) else defaultY

        val params = WindowManager.LayoutParams(
            dotSizePx,
            dotSizePx,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = initialX
            y = initialY
        }

        val container = FrameLayout(this).apply {
            setBackgroundResource(R.drawable.bg_floating_back_dot)
            elevation = dpToPx(8).toFloat()
            alpha = IDLE_ALPHA
            contentDescription = getString(R.string.floating_back_content_desc)
            isClickable = true
            isFocusable = false
        }

        val iconView = ImageView(this).apply {
            setImageResource(R.drawable.ic_back_arrow)
            scaleType = ImageView.ScaleType.FIT_CENTER
            layoutParams = FrameLayout.LayoutParams(iconSizePx, iconSizePx, Gravity.CENTER)
        }
        container.addView(iconView)

        val touchSlop = ViewConfiguration.get(this).scaledTouchSlop.coerceAtLeast(dpToPx(8))
        var downRawX = 0f
        var downRawY = 0f
        var startX = 0
        var startY = 0
        var dragging = false

        container.setOnTouchListener { v, event ->
            val currentParams = layoutParams ?: return@setOnTouchListener false
            val (curW, curH) = getOverlayContainerSize(dotSizePx)

            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    snapAnimator?.cancel()
                    mainHandler.removeCallbacks(dimRunnable)
                    v.animate().alpha(1.0f).scaleX(0.92f).scaleY(0.92f).setDuration(90L).start()
                    downRawX = event.rawX
                    downRawY = event.rawY
                    startX = currentParams.x
                    startY = currentParams.y
                    dragging = false
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - downRawX
                    val dy = event.rawY - downRawY
                    if (!dragging && hypot(dx.toDouble(), dy.toDouble()) > touchSlop) {
                        dragging = true
                    }
                    if (dragging) {
                        val maxX = curW - dotSizePx - edgeMarginPx()
                        currentParams.x = (startX + dx).roundToInt().coerceIn(edgeMarginPx(), maxX)
                        currentParams.y = (startY + dy).roundToInt()
                            .coerceIn(edgeMarginPx(), maxYPx(curH, dotSizePx))
                        runCatching { wm.updateViewLayout(v, currentParams) }
                    }
                    true
                }

                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120L).start()
                    scheduleDim()
                    if (dragging) {
                        snapToNearestSide(v, currentParams, curW, curH, dotSizePx)
                    } else if (event.actionMasked == MotionEvent.ACTION_UP) {
                        triggerGlobalBack(v)
                    }
                    true
                }

                else -> false
            }
        }

        runCatching {
            wm.addView(container, params)
            floatingView = container
            layoutParams = params
            LogUtils.d(TAG, "Floating back dot attached at ($initialX, $initialY), size=${dotSizePx}px")
        }.onFailure { err ->
            LogUtils.e(TAG, "Failed to attach floating back dot: ${err.message}")
        }
    }

    private fun triggerGlobalBack(view: View) {
        runCatching { view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY) }
        val ok = performGlobalAction(GLOBAL_ACTION_BACK)
        LogUtils.d(TAG, "Global back triggered: ok=$ok")
    }

    private fun snapToNearestSide(
        view: View,
        params: WindowManager.LayoutParams,
        containerW: Int,
        containerH: Int,
        dotSizePx: Int
    ) {
        val wm = windowManager ?: return
        val leftSnapX = edgeMarginPx()
        val rightSnapX = containerW - dotSizePx - edgeMarginPx()
        val centerX = params.x + dotSizePx / 2
        val targetX = if (centerX < containerW / 2) leftSnapX else rightSnapX
        val targetY = params.y.coerceIn(edgeMarginPx(), maxYPx(containerH, dotSizePx))

        snapAnimator?.cancel()
        val startX = params.x
        snapAnimator = ValueAnimator.ofInt(startX, targetX).apply {
            duration = 180L
            interpolator = DecelerateInterpolator()
            addUpdateListener { anim ->
                params.x = anim.animatedValue as Int
                params.y = targetY
                runCatching { wm.updateViewLayout(view, params) }
            }
            start()
        }
        prefs.floatingBackX = targetX
        prefs.floatingBackY = targetY
    }

    private fun clampAndUpdatePosition() {
        val wm = windowManager ?: return
        val view = floatingView ?: return
        val params = layoutParams ?: return
        val dotSizePx = params.width
        val (containerW, containerH) = getOverlayContainerSize(dotSizePx)
        params.x = params.x.coerceIn(edgeMarginPx(), containerW - dotSizePx - edgeMarginPx())
        params.y = params.y.coerceIn(edgeMarginPx(), maxYPx(containerH, dotSizePx))
        runCatching { wm.updateViewLayout(view, params) }
    }

    private fun detachOverlay() {
        snapAnimator?.cancel()
        snapAnimator = null
        mainHandler.removeCallbacks(dimRunnable)
        val view = floatingView ?: return
        floatingView = null
        layoutParams = null
        runCatching { windowManager?.removeViewImmediate(view) }
    }

    private fun scheduleDim() {
        mainHandler.removeCallbacks(dimRunnable)
        mainHandler.postDelayed(dimRunnable, IDLE_DIM_DELAY_MS)
    }

    /**
     * 获取 TYPE_ACCESSIBILITY_OVERLAY 可用内容区尺寸。
     * 在科鲁泽 1920x720 车机上，WindowManager 的 containing frame 已自动扣除左侧 164px Dock 与顶部 60px 状态栏
     * （对应 resources.displayMetrics 的 1756x660px），使用该尺寸可确保左右吸附与圆点边距零裁切。
     */
    private fun getOverlayContainerSize(dotSizePx: Int): Pair<Int, Int> {
        val dm = resources.displayMetrics
        val w = dm.widthPixels.coerceAtLeast(dotSizePx * 2)
        val h = dm.heightPixels.coerceAtLeast(dotSizePx * 2)
        return w to h
    }

    private fun maxYPx(containerH: Int, dotSizePx: Int): Int {
        return (containerH - dotSizePx - edgeMarginPx()).coerceAtLeast(edgeMarginPx())
    }

    private fun edgeMarginPx(): Int = dpToPx(12)

    private fun dpToPx(dp: Int): Int = (dp * resources.displayMetrics.density).roundToInt()

    companion object {
        private const val TAG = "FloatingBackService"
        private const val IDLE_ALPHA = 0.78f
        private const val IDLE_DIM_DELAY_MS = 1800L

        @Volatile
        private var instanceRef: WeakReference<FloatingBackAccessibilityService>? = null

        fun isServiceRunning(): Boolean = instanceRef?.get() != null

        fun setOverlayEnabledIfRunning(enabled: Boolean): Boolean {
            val service = instanceRef?.get() ?: return false
            service.setOverlayEnabled(enabled)
            return true
        }
    }
}
