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
    fun `navigationTemplate with ic_car_refresh and Action_PAN builds cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val icon = CarIcon.Builder(
            IconCompat.createWithResource(context, R.drawable.ic_car_refresh)
        ).build()

        val actionStrip = ActionStrip.Builder()
            .addAction(
                Action.Builder()
                    .setIcon(icon)
                    .setOnClickListener {}
                    .build()
            )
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

    @Test
    fun `carSurfaceInsets computes exact coolwalk split view margins`() {
        val insets = com.example.ui.CarSurfaceInsets.fromVisibleRect(
            surfaceWidth = 1280,
            surfaceHeight = 720,
            visibleLeft = 100,
            visibleTop = 48,
            visibleRight = 820,
            visibleBottom = 680
        )
        org.junit.Assert.assertEquals(100, insets.leftPx)
        org.junit.Assert.assertEquals(48, insets.topPx)
        org.junit.Assert.assertEquals(460, insets.rightPx)
        org.junit.Assert.assertEquals(40, insets.bottomPx)
        org.junit.Assert.assertTrue(insets.hasInsets)

        val empty = com.example.ui.CarSurfaceInsets.fromVisibleRect(
            surfaceWidth = 1280,
            surfaceHeight = 720,
            visibleLeft = 0,
            visibleTop = 0,
            visibleRight = 1280,
            visibleBottom = 720
        )
        org.junit.Assert.assertFalse(empty.hasInsets)
    }

    @Test
    fun `carSurfaceInsets fromCarVisibleRect drops top actionStrip gap and keeps side margins`() {
        val insets = com.example.ui.CarSurfaceInsets.fromCarVisibleRect(
            surfaceWidth = 800,
            surfaceHeight = 404,
            visibleLeft = 16,
            visibleTop = 76,
            visibleRight = 784,
            visibleBottom = 396
        )
        org.junit.Assert.assertEquals(16, insets.leftPx)
        org.junit.Assert.assertEquals(0, insets.topPx)
        org.junit.Assert.assertEquals(16, insets.rightPx)
        org.junit.Assert.assertEquals(8, insets.bottomPx)
        org.junit.Assert.assertTrue(insets.hasInsets)
    }
}
