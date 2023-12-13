package com.vance.xin.my.chevrolet.utils

import android.util.Log
import com.vance.xin.my.chevrolet.BuildConfig

object LogUtils {

    private val DEBUG = BuildConfig.DEBUG

    fun v(tag: String, message: String) {
        if (!DEBUG) return
        Log.v(tag, message)
    }

    fun d(tag: String, message: String) {
        if (!DEBUG) return
        Log.d(tag, message)
    }

    fun w(tag: String, message: String) {
        if (!DEBUG) return
        Log.w(tag, message)
    }

    fun i(tag: String, message: String) {
        if (!DEBUG) return
        Log.i(tag, message)
    }

    fun e(tag: String, message: String) {
        if (!DEBUG) return
        Log.e(tag, message)
    }


}