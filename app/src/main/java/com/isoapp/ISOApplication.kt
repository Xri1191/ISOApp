package com.isoapp

import android.app.Application
import com.isoapp.data.initializer.DefaultPartsInitializer
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class ISOApplication : Application() {
    @Inject
    lateinit var initializer: DefaultPartsInitializer

    override fun onCreate() {
        super.onCreate()
        initializer.initialize()
    }
}
