package com.example.car

import androidx.activity.OnBackPressedCallback
import androidx.car.app.AppManager
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.CarIcon
import androidx.car.app.model.Template
import androidx.car.app.navigation.model.NavigationTemplate
import androidx.core.graphics.drawable.IconCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.example.R

/**
 * Full-screen Android Auto [NavigationTemplate] host that attaches [WeatherCarSurfaceCallback]
 * so the exact same Compose UI as [com.example.MainActivity] is rendered directly on the car Surface
 * in full-screen landscape, with [Action.PAN] enabled for scrolling and fling gestures.
 */
class WeatherCarHomeScreen(carContext: CarContext) : Screen(carContext) {

    private val surfaceCallback = WeatherCarSurfaceCallback(carContext)

    init {
        carContext.onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (screenManager.stackSize > 1) {
                        screenManager.pop()
                    } else {
                        isEnabled = false
                        carContext.onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        )

        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onCreate(owner: LifecycleOwner) {
                runCatching {
                    carContext.getCarService(AppManager::class.java)
                        .setSurfaceCallback(surfaceCallback)
                }
            }

            override fun onDestroy(owner: LifecycleOwner) {
                runCatching {
                    carContext.getCarService(AppManager::class.java)
                        .setSurfaceCallback(null)
                }
                surfaceCallback.release()
            }
        })
    }

    override fun onGetTemplate(): Template {
        // NavigationTemplate requires at least 1 action in setActionStrip() and rejects custom
        // background colors. Replace Action.BACK with a single Settings gear icon that opens
        // the app's Settings overlay; the host auto-hides this strip after inactivity.
        val settingsAction = runCatching {
            val icon = CarIcon.Builder(
                IconCompat.createWithResource(carContext, R.drawable.ic_car_settings)
            ).build()
            Action.Builder()
                .setIcon(icon)
                .setOnClickListener { surfaceCallback.openSettings() }
                .build()
        }.getOrElse {
            Action.Builder()
                .setTitle("Réglages")
                .setOnClickListener { surfaceCallback.openSettings() }
                .build()
        }

        val actionStrip = ActionStrip.Builder()
            .addAction(settingsAction)
            .build()

        val mapActionStrip = ActionStrip.Builder()
            .addAction(Action.PAN)
            .build()

        return NavigationTemplate.Builder()
            .setActionStrip(actionStrip)
            .setMapActionStrip(mapActionStrip)
            .setPanModeListener { isInPanMode ->
                surfaceCallback.setPanMode(isInPanMode)
            }
            .build()
    }
}
