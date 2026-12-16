package com.liutao.calendar

import android.app.Application

class MyApplication: Application() {

    override fun onCreate() {
        super.onCreate()
        scheduleMidnightWidgetRefresh(this)
    }

}