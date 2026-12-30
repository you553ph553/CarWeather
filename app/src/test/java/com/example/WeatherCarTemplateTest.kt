package com.example

import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.CarColor
import androidx.car.app.model.CarIcon
import androidx.car.app.model.ItemList
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.Pane
import androidx.car.app.model.PaneTemplate
import androidx.car.app.model.ParkedOnlyOnClickListener
import androidx.car.app.model.Row
import androidx.car.app.model.SectionedItemList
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
    fun `paneTemplate rejects 3 text actions in actionStrip`() {
        val actionStrip = ActionStrip.Builder()
            .addAction(Action.Builder().setTitle("Villes").setOnClickListener {}.build())
            .addAction(Action.Builder().setTitle("Actualiser").setOnClickListener {}.build())
            .addAction(
                Action.Builder()
                    .setTitle("Mobile")
                    .setOnClickListener(ParkedOnlyOnClickListener.create {})
                    .build()
            )
            .build()

        val pane = Pane.Builder().setLoading(true).build()
        var thrown: Throwable? = null
        try {
            PaneTemplate.Builder(pane)
                .setTitle("Météo Auto")
                .setHeaderAction(Action.APP_ICON)
                .setActionStrip(actionStrip)
                .build()
        } catch (t: Throwable) {
            thrown = t
        }
        assertNotNull("Expected Car App Library to reject 3 text actions in PaneTemplate ActionStrip", thrown)
    }

    @Test
    fun `paneTemplate accepts icon refresh plus single titled action in actionStrip`() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val refreshIcon = CarIcon.Builder(
            IconCompat.createWithResource(context, R.drawable.ic_car_refresh)
        ).setTint(CarColor.DEFAULT).build()

        val actionStrip = ActionStrip.Builder()
            .addAction(Action.Builder().setIcon(refreshIcon).setOnClickListener {}.build())
            .addAction(
                Action.Builder()
                    .setTitle("Mobile")
                    .setOnClickListener(ParkedOnlyOnClickListener.create {})
                    .build()
            )
            .build()

        listOf(CarColor.BLUE, CarColor.YELLOW, CarColor.RED).forEach { color ->
            val pane = Pane.Builder()
                .addRow(Row.Builder().setTitle("18° • Ensoleillé").addText("Ressenti 17°").build())
                .addRow(Row.Builder().setTitle("Route : Optimale").addText("Bonne visibilité").build())
                .addRow(Row.Builder().setTitle("Vent 12 km/h NO • Pluie 0%").addText("Visibilité 10 km • UV 4").build())
                .addAction(
                    Action.Builder()
                        .setTitle("Prévisions")
                        .setBackgroundColor(color)
                        .setOnClickListener {}
                        .build()
                )
                .addAction(
                    Action.Builder()
                        .setTitle("Changer ville")
                        .setOnClickListener {}
                        .build()
                )
                .build()

            val template = PaneTemplate.Builder(pane)
                .setTitle("Paris")
                .setHeaderAction(Action.APP_ICON)
                .setActionStrip(actionStrip)
                .build()

            assertNotNull(template)
        }
    }

    @Test
    fun `paneTemplate accepts loading state with icon refresh and single titled action`() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val refreshIcon = CarIcon.Builder(
            IconCompat.createWithResource(context, R.drawable.ic_car_refresh)
        ).setTint(CarColor.DEFAULT).build()

        val actionStrip = ActionStrip.Builder()
            .addAction(Action.Builder().setIcon(refreshIcon).setOnClickListener {}.build())
            .addAction(
                Action.Builder()
                    .setTitle("Mobile")
                    .setOnClickListener(ParkedOnlyOnClickListener.create {})
                    .build()
            )
            .build()

        val template = PaneTemplate.Builder(Pane.Builder().setLoading(true).build())
            .setTitle("Météo Auto")
            .setHeaderAction(Action.APP_ICON)
            .setActionStrip(actionStrip)
            .build()

        assertNotNull(template)
    }

    @Test
    fun `listTemplate sectioned non-empty and loading state succeed`() {
        val list1 = ItemList.Builder()
            .addItem(Row.Builder().setTitle("Maint. — 18°").addText("Clair • Pluie 0%").setOnClickListener {}.build())
            .build()
        val list2 = ItemList.Builder()
            .addItem(Row.Builder().setTitle("Auj. — 10° / 20°").addText("Clair • Pluie 10%").setOnClickListener {}.build())
            .build()

        val sectioned = ListTemplate.Builder()
            .setTitle("Prévisions • Paris")
            .setHeaderAction(Action.BACK)
            .addSectionedList(SectionedItemList.create(list1, "Prochaines heures"))
            .addSectionedList(SectionedItemList.create(list2, "Prochains jours"))
            .build()
        assertNotNull(sectioned)

        val loading = ListTemplate.Builder()
            .setTitle("Lieux enregistrés")
            .setHeaderAction(Action.BACK)
            .setLoading(true)
            .build()
        assertNotNull(loading)
    }
}
