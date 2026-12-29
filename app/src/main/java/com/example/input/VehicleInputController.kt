package com.example.input

import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Normalized hardware input commands shared across rotary controllers (e.g. Skoda Swing 3 jog dial),
 * D-pad nudges, ENTER/SELECT validation, BACK, and steering-wheel media keys.
 */
enum class VehicleCommand {
    ROTATE_CW,
    ROTATE_CCW,
    DPAD_UP,
    DPAD_DOWN,
    DPAD_LEFT,
    DPAD_RIGHT,
    SELECT,
    BACK,
    NAV_NEXT,
    NAV_PREVIOUS,
    MEDIA_PLAY_PAUSE,
    MEDIA_PLAY,
    MEDIA_PAUSE,
    MEDIA_NEXT,
    MEDIA_PREVIOUS
}

/**
 * Diagnostic entry shown inside the optional on-screen Debug HUD so developers can verify
 * every physical input event received from the head unit or steering wheel.
 */
data class InputDebugEvent(
    val id: Long,
    val timeText: String,
    val eventType: String,
    val source: String,
    val code: String,
    val value: String,
    val mappedCommand: String
)

/**
 * Pure, testable normalizer converting Android KeyEvent and MotionEvent inputs into
 * canonical [VehicleCommand] actions compatible with all Android Auto vehicles.
 */
object VehicleInputNormalizer {

    fun mapKeyCode(keyCode: Int): VehicleCommand? = when (keyCode) {
        KeyEvent.KEYCODE_DPAD_UP -> VehicleCommand.DPAD_UP
        KeyEvent.KEYCODE_DPAD_DOWN -> VehicleCommand.DPAD_DOWN
        KeyEvent.KEYCODE_DPAD_LEFT -> VehicleCommand.DPAD_LEFT
        KeyEvent.KEYCODE_DPAD_RIGHT -> VehicleCommand.DPAD_RIGHT
        KeyEvent.KEYCODE_DPAD_CENTER,
        KeyEvent.KEYCODE_ENTER,
        KeyEvent.KEYCODE_NUMPAD_ENTER -> VehicleCommand.SELECT
        KeyEvent.KEYCODE_BACK,
        KeyEvent.KEYCODE_ESCAPE -> VehicleCommand.BACK
        KeyEvent.KEYCODE_NAVIGATE_NEXT -> VehicleCommand.NAV_NEXT
        KeyEvent.KEYCODE_NAVIGATE_PREVIOUS -> VehicleCommand.NAV_PREVIOUS
        KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> VehicleCommand.MEDIA_PLAY_PAUSE
        KeyEvent.KEYCODE_MEDIA_PLAY -> VehicleCommand.MEDIA_PLAY
        KeyEvent.KEYCODE_MEDIA_PAUSE -> VehicleCommand.MEDIA_PAUSE
        KeyEvent.KEYCODE_MEDIA_NEXT -> VehicleCommand.MEDIA_NEXT
        KeyEvent.KEYCODE_MEDIA_PREVIOUS -> VehicleCommand.MEDIA_PREVIOUS
        else -> null
    }

    /**
     * Converts rotary scroll deltas into clockwise/counter-clockwise commands.
     * Supports AXIS_SCROLL (Android rotary standard), AXIS_VSCROLL, and AXIS_HSCROLL.
     */
    fun mapScrollDelta(
        axisScroll: Float,
        axisVScroll: Float,
        axisHScroll: Float
    ): Pair<VehicleCommand?, Float> {
        val delta = when {
            axisScroll != 0f -> axisScroll
            axisVScroll != 0f -> axisVScroll
            axisHScroll != 0f -> axisHScroll
            else -> 0f
        }
        val cmd = when {
            delta > 0f -> VehicleCommand.ROTATE_CW
            delta < 0f -> VehicleCommand.ROTATE_CCW
            else -> null
        }
        return cmd to delta
    }

    fun sourceToLabel(source: Int): String = buildList {
        if ((source and InputDevice.SOURCE_ROTARY_ENCODER) == InputDevice.SOURCE_ROTARY_ENCODER) add("ROTARY")
        if ((source and InputDevice.SOURCE_DPAD) == InputDevice.SOURCE_DPAD) add("DPAD")
        if ((source and InputDevice.SOURCE_KEYBOARD) == InputDevice.SOURCE_KEYBOARD) add("KEYBOARD")
        if ((source and InputDevice.SOURCE_CLASS_POINTER) == InputDevice.SOURCE_CLASS_POINTER) add("POINTER")
        if ((source and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK) add("JOYSTICK")
    }.joinToString("|").ifEmpty { "0x${source.toString(16)}" }

    fun createDebugEvent(
        id: Long,
        eventType: String,
        source: String,
        code: String,
        value: String,
        command: VehicleCommand?
    ): InputDebugEvent {
        val timeFmt = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)
        return InputDebugEvent(
            id = id,
            timeText = timeFmt.format(Date()),
            eventType = eventType,
            source = source,
            code = code,
            value = value,
            mappedCommand = command?.name ?: "IGNORED"
        )
    }

    fun fromKeyEvent(id: Long, event: KeyEvent): Pair<VehicleCommand?, InputDebugEvent> {
        val command = mapKeyCode(event.keyCode)
        val actionLabel = when (event.action) {
            KeyEvent.ACTION_DOWN -> "DOWN"
            KeyEvent.ACTION_UP -> "UP"
            else -> "ACT_${event.action}"
        }
        val debug = createDebugEvent(
            id = id,
            eventType = "KEY_$actionLabel",
            source = sourceToLabel(event.source),
            code = KeyEvent.keyCodeToString(event.keyCode),
            value = "repeat=${event.repeatCount}",
            command = command
        )
        return command to debug
    }

    fun fromMotionEvent(id: Long, event: MotionEvent): Pair<VehicleCommand?, InputDebugEvent> {
        val isScroll = event.actionMasked == MotionEvent.ACTION_SCROLL
        val axisScroll = event.getAxisValue(MotionEvent.AXIS_SCROLL)
        val axisVScroll = event.getAxisValue(MotionEvent.AXIS_VSCROLL)
        val axisHScroll = event.getAxisValue(MotionEvent.AXIS_HSCROLL)
        val (command, delta) = if (isScroll) {
            mapScrollDelta(axisScroll, axisVScroll, axisHScroll)
        } else {
            null to 0f
        }
        val actionLabel = when (event.actionMasked) {
            MotionEvent.ACTION_SCROLL -> "ACTION_SCROLL"
            MotionEvent.ACTION_MOVE -> "ACTION_MOVE"
            else -> "MOTION_${event.actionMasked}"
        }
        val debug = createDebugEvent(
            id = id,
            eventType = actionLabel,
            source = sourceToLabel(event.source),
            code = if (axisScroll != 0f) "AXIS_SCROLL" else if (axisVScroll != 0f) "AXIS_VSCROLL" else "AXIS_HSCROLL",
            value = String.format(Locale.US, "%.2f", delta),
            command = command
        )
        return command to debug
    }
}
