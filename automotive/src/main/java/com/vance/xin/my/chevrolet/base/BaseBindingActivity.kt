package com.vance.xin.my.chevrolet.base

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.viewbinding.ViewBinding
import com.vance.xin.my.chevrolet.utils.ViewBindingUtil

/**
 * 泛型 ViewBinding Activity 基类
 *
 * 生命周期钩子严格按顺序调用：[initView] -> [initObserver] -> [initData]，
 * 避免视图尚未初始化时就触发 Flow 收集，同时避免子类重复订阅。
 */
abstract class BaseBindingActivity<VB : ViewBinding> : AppCompatActivity() {

    protected val TAG: String = this.javaClass.simpleName
    protected lateinit var mBinding: VB

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureSystemBars()
        mBinding = ViewBindingUtil.inflateWithGeneric(this, LayoutInflater.from(this))
        setContentView(mBinding.root)
        initView()
        initObserver()
        initData()
    }

    /** 子类按需覆盖初始化视图，先于 [initObserver] 执行 */
    protected open fun initView() {}

    abstract fun initObserver()
    abstract fun initData()

    /**
     * 是否启用沉浸式全屏（非全屏页面重写返回 false）
     * 兼容历史方法名：返回 true 表示启用沉浸式，返回 false 表示取消沉浸式。
     */
    open fun cancelFullScreen(): Boolean = true

    /**
     * 透明系统栏并保留 WindowInsets 回调，以便准确识别科鲁泽原厂左侧常驻 Dock 与右上状态栏。
     * 不再强制添加 FLAG_LAYOUT_NO_LIMITS，防止系统栏遮挡交互区域。
     */
    @Suppress("DEPRECATION")
    private fun configureSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        if (cancelFullScreen()) {
            applyImmersiveFlags()
        }
    }

    @Suppress("DEPRECATION")
    private fun applyImmersiveFlags() {
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        )
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus && cancelFullScreen()) {
            applyImmersiveFlags()
        }
    }

    private var lastClickTime: Long = 0

    protected fun isFastClick(delay: Long = 500L): Boolean {
        val time = System.currentTimeMillis()
        if (time - lastClickTime < delay) {
            return true
        }
        lastClickTime = time
        return false
    }
}
