package com.bwi.fmcgmob

import android.app.Application
import com.bwi.fmcgmob.di.AppGraph

class FmcgApplication : Application() {
    lateinit var appGraph: AppGraph
        private set

    override fun onCreate() {
        super.onCreate()
        appGraph = AppGraph(this)
    }
}
