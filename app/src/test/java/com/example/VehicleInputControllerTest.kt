package com.example

import android.view.InputDevice
import android.view.KeyEvent
import com.example.input.VehicleCommand
import com.example.input.VehicleInputNormalizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VehicleInputControllerTest {

    @Test
    fun `maps rotary AXIS_SCROLL positive to ROTATE_CW`() {
        val (cmd, delta) = VehicleInputNormalizer.mapScrollDelta(
            axisScroll = 1.0f,
            axisVScroll = 0f,
            axisHScroll = 0f
        )
        assertEquals(VehicleCommand.ROTATE_CW, cmd)
        assertEquals(1.0f, delta, 0.001f)
    }

    @Test
    fun `maps rotary AXIS_VSCROLL negative to ROTATE_CCW`() {
        val (cmd, delta) = VehicleInputNormalizer.mapScrollDelta(
            axisScroll = 0f,
            axisVScroll = -1.5f,
            axisHScroll = 0f
        )
        assertEquals(VehicleCommand.ROTATE_CCW, cmd)
        assertEquals(-1.5f, delta, 0.001f)
    }

    @Test
    fun `maps rotary AXIS_HSCROLL positive to ROTATE_CW`() {
        val (cmd, _) = VehicleInputNormalizer.mapScrollDelta(
            axisScroll = 0f,
            axisVScroll = 0f,
            axisHScroll = 0.5f
        )
        assertEquals(VehicleCommand.ROTATE_CW, cmd)
    }

    @Test
    fun `ignores zero scroll delta`() {
        val (cmd, delta) = VehicleInputNormalizer.mapScrollDelta(0f, 0f, 0f)
        assertNull(cmd)
        assertEquals(0f, delta, 0.001f)
    }

    @Test
    fun `maps dpad and validation keys accurately`() {
        assertEquals(VehicleCommand.DPAD_UP, VehicleInputNormalizer.mapKeyCode(KeyEvent.KEYCODE_DPAD_UP))
        assertEquals(VehicleCommand.DPAD_DOWN, VehicleInputNormalizer.mapKeyCode(KeyEvent.KEYCODE_DPAD_DOWN))
        assertEquals(VehicleCommand.DPAD_LEFT, VehicleInputNormalizer.mapKeyCode(KeyEvent.KEYCODE_DPAD_LEFT))
        assertEquals(VehicleCommand.DPAD_RIGHT, VehicleInputNormalizer.mapKeyCode(KeyEvent.KEYCODE_DPAD_RIGHT))
        assertEquals(VehicleCommand.SELECT, VehicleInputNormalizer.mapKeyCode(KeyEvent.KEYCODE_DPAD_CENTER))
        assertEquals(VehicleCommand.SELECT, VehicleInputNormalizer.mapKeyCode(KeyEvent.KEYCODE_ENTER))
        assertEquals(VehicleCommand.SELECT, VehicleInputNormalizer.mapKeyCode(KeyEvent.KEYCODE_NUMPAD_ENTER))
        assertEquals(VehicleCommand.BACK, VehicleInputNormalizer.mapKeyCode(KeyEvent.KEYCODE_BACK))
        assertEquals(VehicleCommand.NAV_NEXT, VehicleInputNormalizer.mapKeyCode(KeyEvent.KEYCODE_NAVIGATE_NEXT))
        assertEquals(VehicleCommand.NAV_PREVIOUS, VehicleInputNormalizer.mapKeyCode(KeyEvent.KEYCODE_NAVIGATE_PREVIOUS))
    }

    @Test
    fun `maps steering wheel media keys`() {
        assertEquals(VehicleCommand.MEDIA_PLAY_PAUSE, VehicleInputNormalizer.mapKeyCode(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE))
        assertEquals(VehicleCommand.MEDIA_PLAY, VehicleInputNormalizer.mapKeyCode(KeyEvent.KEYCODE_MEDIA_PLAY))
        assertEquals(VehicleCommand.MEDIA_PAUSE, VehicleInputNormalizer.mapKeyCode(KeyEvent.KEYCODE_MEDIA_PAUSE))
        assertEquals(VehicleCommand.MEDIA_NEXT, VehicleInputNormalizer.mapKeyCode(KeyEvent.KEYCODE_MEDIA_NEXT))
        assertEquals(VehicleCommand.MEDIA_PREVIOUS, VehicleInputNormalizer.mapKeyCode(KeyEvent.KEYCODE_MEDIA_PREVIOUS))
    }

    @Test
    fun `formats rotary encoder source label`() {
        val label = VehicleInputNormalizer.sourceToLabel(InputDevice.SOURCE_ROTARY_ENCODER)
        assertEquals("ROTARY", label)
    }
}
