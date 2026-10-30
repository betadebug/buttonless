package com.buttonless.app

import android.app.Application
import com.buttonless.app.widget.VolumeObserverManager
import com.buttonless.app.widget.VolumeWidgetJobService

/**
 * Base Application class for Buttonless.
 * Initializes continuous volume monitoring for home screen widgets.
 */
class ButtonlessApp : Application() {

    override fun onCreate() {
        super.onCreate()
        VolumeObserverManager.startObserving(this)
        VolumeWidgetJobService.schedule(this)
    }
}
