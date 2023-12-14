package com.vance.xin.my.chevrolet.base

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.viewbinding.ViewBinding
import com.vance.xin.my.chevrolet.utils.StatusBar
import com.vance.xin.my.chevrolet.utils.ViewBindingUtil
import java.lang.reflect.ParameterizedType

/**
 * BaseBindingActivity
 */
abstract class BaseBindingActivity<VB : ViewBinding> : AppCompatActivity() {

    protected val TAG = this.javaClass.name
    protected lateinit var mBinding: VB
    private var isFullScreen = true
    private val tClass: Class<VB>
    init {
        val type = javaClass.genericSuperclass
        val types = (type as ParameterizedType).actualTypeArguments
        tClass = types[0] as Class<VB>
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        StatusBar().fitSystemBar(this)
        initFullScreen()
        mBinding = ViewBindingUtil.inflateWithGeneric(this, LayoutInflater.from(this))
        setContentView(mBinding.root)
        initObserver()
        initData()
    }
    abstract fun initObserver()
    abstract fun initData()

    //非全屏页面重写，将isFullScreen置为false
    open fun cancelFullScreen(): Boolean {
        return true
    }

    private fun initFullScreen() {
        if (!isFullScreen) {
            return
        }
        val params = window.attributes
        params.flags = params.flags or WindowManager.LayoutParams.FLAG_FULLSCREEN
        window.attributes = params
        window.addFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!isFullScreen) {
            return
        }
        if (hasFocus) {
            window.decorView.systemUiVisibility =
                (View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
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