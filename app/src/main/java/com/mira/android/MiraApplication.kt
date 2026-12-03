package com.mira.android

import android.app.Application

class MiraApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}

