package com.example

import android.content.Context
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.CarColor
import androidx.car.app.model.CarIcon
import androidx.car.app.navigation.model.NavigationTemplate
import androidx.core.graphics.drawable.IconCompat
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WeatherCarTemplateTest {

    @Test
    fun `navigationTemplate with refresh actionStrip and Action_PAN builds cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val refreshIcon = CarIcon.Builder(
            IconCompat.createWithResource(context, R.drawable.ic_car_refresh)
        ).setTint(CarColor.DEFAULT).build()

        val actionStrip = ActionStrip.Builder()
            .addAction(Action.Builder().setIcon(refreshIcon).setOnClickListener {}.build())
            .build()

        val mapActionStrip = ActionStrip.Builder()
            .addAction(Action.PAN)
            .build()

        val template = NavigationTemplate.Builder()
            .setActionStrip(actionStrip)
            .setMapActionStrip(mapActionStrip)
            .setPanModeListener {}
            .build()

        assertNotNull(template)
    }

    @Test
    fun `navigationTemplate fallback text actionStrip builds cleanly`() {
        val actionStrip = ActionStrip.Builder()
            .addAction(Action.Builder().setTitle("Actualiser").setOnClickListener {}.build())
            .build()

        val mapActionStrip = ActionStrip.Builder()
            .addAction(Action.PAN)
            .build()

        val template = NavigationTemplate.Builder()
            .setActionStrip(actionStrip)
            .setMapActionStrip(mapActionStrip)
            .setPanModeListener {}
            .build()

        assertNotNull(template)
    }
}
