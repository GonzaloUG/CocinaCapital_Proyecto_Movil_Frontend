package com.duoc.cocinacapital

import android.app.Application
import com.duoc.cocinacapital.di.AppContainer

// Clase Application (declarada en AndroidManifest.xml con android:name)
class CocinaCapitalApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
