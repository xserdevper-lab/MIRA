package com.mira.android

import android.app.Application
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader

class MiraApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
    override fun onCreate() {
        super.onCreate()
        PDFBoxResourceLoader.init(applicationContext)
    }
}

