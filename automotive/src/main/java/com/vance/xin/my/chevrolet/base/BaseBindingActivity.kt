package com.vance.xin.my.chevrolet.base

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.viewbinding.ViewBinding
import com.vance.xin.my.chevrolet.R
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
     * 对齐 2024 科鲁泽原厂桌面（com.jsbd.launcher）窗口标志：
     * 让系统在顶部 60px 状态栏区域原生绘制深色座舱背景（#090D16）并清晰显示白色时间/4G 图标，
     * 同时自动避让左侧 164px 原厂常驻 Dock，避免全屏标志在定制 CarSystemUI 上产生顶部白条。
     */
    @Suppress("DEPRECATION")
    private fun configureSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, true)
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
        val cockpitDark = ContextCompat.getColor(this, R.color.cockpit_bg_start)
        window.statusBarColor = cockpitDark
        window.navigationBarColor = cockpitDark
        window.decorView.systemUiVisibility = 0
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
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
