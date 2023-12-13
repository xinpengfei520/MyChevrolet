package com.vance.xin.my.chevrolet.ext

import android.animation.Animator
import android.animation.ObjectAnimator
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isGone

/**
 * ViewExt
 * @author Vance :)
 * @date 2022/8/29
 */
fun View?.removeSelf() {
    this ?: return
    val parent = parent as? ViewGroup ?: return
    parent.removeView(this)
}

// Reverse addition
fun View?.addTo(parent: ViewGroup?) {
    this ?: return
    parent ?: return
    parent.addView(this)
}

// Null-safe extension
fun ViewGroup?.addView(view: View?) {
    this ?: return
    view ?: return
    addView(view)
}

fun View.visibleOrGone(any: Any?) {
    visibility = if (any == null) {
        View.GONE
    } else {
        if (any is Collection<*> && any.isEmpty()) {
            View.GONE
        } else {
            View.VISIBLE
        }
        if (any is String && any.isEmpty()) {
            View.GONE
        } else {
            View.VISIBLE
        }
        if (any is Int && any == 0) {
            View.GONE
        } else {
            View.VISIBLE
        }
    }
}

/**
 * 当所有的参数都不为空时，显示view，否则隐藏view
 */
fun View.visibleOrGone(vararg text: String?) {
    var hasEmptyValue = false
    text.forEach {
        if (it.isNullOrEmpty()) {
            hasEmptyValue = true
            return@forEach
        }
    }

    visibility = if (hasEmptyValue) {
        View.GONE
    } else {
        View.VISIBLE
    }
}

fun View.visible() {
    visibility = View.VISIBLE
}

fun View.invisible() {
    visibility = View.INVISIBLE
}

fun View.gone() {
    visibility = View.GONE
}

internal fun View.toggleGone() {
    this.isGone = !this.isGone
}

/**
 * 显示或者隐藏view，isShow:是否显示 是就 VISIBLE
 * invisibleMode： 是否是invisible 模式，如果是，不显示时则INVISIBLE，如果不是，则 GONE
 */
fun View.toggleShow(isShow: Boolean, invisibleMode: Boolean = false) {
    visibility = when {
        isShow -> {
            View.VISIBLE
        }

        invisibleMode -> {
            View.INVISIBLE
        }

        else -> {
            View.GONE
        }
    }
}

/**
 * 使用 ObjectAnimator 的平移动画实现 View 展开、收起
 */
fun View.toggleWithTranslateAnimation(
    isShow: Boolean,
    onEnd: ((isShow: Boolean) -> Unit)? = null,
    animDuration: Long = 200
) {
    val scrollY = height.toFloat()
    var isNewShow = isShow
    if (isShow) {
        ObjectAnimator.ofFloat(this, "translationY", 0f, scrollY)
            .apply {
                duration = animDuration
                onAnimationEnd {
                    isNewShow = !isNewShow
                    onEnd?.invoke(isNewShow)
                }
                start()
            }
    } else {
        ObjectAnimator.ofFloat(this, "translationY", scrollY, 0f)
            .apply {
                duration = animDuration
                onAnimationEnd {
                    isNewShow = !isNewShow
                    onEnd?.invoke(isNewShow)
                }
                start()
            }
    }
}

fun View.onThrottledClick(
    throttleDelay: Long = 500L,
    onClick: (View) -> Unit
) {
    setOnClickListener {
        onClick(this)
        isClickable = false
        postDelayed({ isClickable = true }, throttleDelay)
    }
}

fun ObjectAnimator.onAnimationEnd(onEnd: () -> Unit) {
    this.addListener(object : Animator.AnimatorListener {
        override fun onAnimationStart(p0: Animator) {

        }

        override fun onAnimationEnd(p0: Animator) {
            onEnd.invoke()
        }

        override fun onAnimationCancel(p0: Animator) {

        }

        override fun onAnimationRepeat(p0: Animator) {

        }
    })
}