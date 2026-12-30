package com.example.car

import androidx.activity.OnBackPressedCallback
import androidx.car.app.AppManager
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.CarColor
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
        val refreshIcon = runCatching {
            CarIcon.Builder(IconCompat.createWithResource(carContext, R.drawable.ic_car_refresh))
                .setTint(CarColor.DEFAULT)
                .build()
        }.getOrNull()

        val actionStripBuilder = ActionStrip.Builder()
        if (refreshIcon != null) {
            actionStripBuilder.addAction(
                Action.Builder()
                    .setIcon(refreshIcon)
                    .setOnClickListener { surfaceCallback.refreshWeather() }
                    .build()
            )
        } else {
            actionStripBuilder.addAction(
                Action.Builder()
                    .setTitle("Actualiser")
                    .setOnClickListener { surfaceCallback.refreshWeather() }
                    .build()
            )
        }

        val mapActionStrip = ActionStrip.Builder()
            .addAction(Action.PAN)
            .build()

        return NavigationTemplate.Builder()
            .setActionStrip(actionStripBuilder.build())
            .setMapActionStrip(mapActionStrip)
            .setPanModeListener { isInPanMode ->
                surfaceCallback.setPanMode(isInPanMode)
            }
            .build()
    }
}
