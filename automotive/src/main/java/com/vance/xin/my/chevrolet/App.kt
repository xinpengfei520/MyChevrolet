package com.vance.xin.my.chevrolet

import android.app.Application

open class App : Application() {

    companion object {
        lateinit var application: Application
    }

    override fun onCreate() {
        super.onCreate()
        application = this
    }
}