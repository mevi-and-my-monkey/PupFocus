package com.mevi.pupfocus

import android.app.Activity
import android.app.Application
import android.os.Bundle
import java.lang.ref.WeakReference

/** Recuerda qué pantalla está abierta, para las ventanas del teléfono que van encima. */
class PantallaALaVista : Application.ActivityLifecycleCallbacks {
    private var actividad = WeakReference<Activity>(null)

    val actual: Activity? get() = actividad.get()

    override fun onActivityResumed(activity: Activity) {
        actividad = WeakReference(activity)
    }

    override fun onActivityDestroyed(activity: Activity) {
        if (actual === activity) actividad.clear()
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
}
