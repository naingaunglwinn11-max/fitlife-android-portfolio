package com.fitlife.fitlife

import android.app.Application
import android.content.Context

class FitLifeApp : Application() {
    override fun onCreate() {
        super.onCreate()
        appContext = applicationContext
    }

    companion object {
        lateinit var appContext: Context
            private set
    }
}
