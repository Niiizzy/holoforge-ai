package com.holoforge.ai.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import com.holoforge.ai.mainApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}
