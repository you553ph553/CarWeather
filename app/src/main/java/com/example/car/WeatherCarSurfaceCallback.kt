package com.example.car

import android.graphics.Rect
import androidx.car.app.SurfaceCallback
import androidx.car.app.SurfaceContainer

/**
 * Reusable [SurfaceCallback] compatible with rotary pan/zoom nudges and touch gestures
 * when rendering a weather map or surface inside MapWithContentTemplate / NavigationTemplate.
 */
class WeatherCarSurfaceCallback(
    private val onViewportChanged: (offsetX: Float, offsetY: Float, scale: Float) -> Unit = { _, _, _ -> },
    private val onTapAt: (x: Float, y: Float) -> Unit = { _, _ -> }
) : SurfaceCallback {

    private var offsetX = 0f
    private var offsetY = 0f
    private var zoomScale = 1f
    private var visibleArea: Rect? = null

    override fun onSurfaceAvailable(surfaceContainer: SurfaceContainer) {
        onViewportChanged(offsetX, offsetY, zoomScale)
    }

    override fun onVisibleAreaChanged(visibleArea: Rect) {
        this.visibleArea = visibleArea
    }

    override fun onStableAreaChanged(stableArea: Rect) {
        // Reserve stable area margins for rotary-focusable action strips and overlays.
    }

    override fun onScroll(distanceX: Float, distanceY: Float) {
        offsetX -= distanceX
        offsetY -= distanceY
        onViewportChanged(offsetX, offsetY, zoomScale)
    }

    override fun onFling(velocityX: Float, velocityY: Float) {
        offsetX += velocityX * 0.08f
        offsetY += velocityY * 0.08f
        onViewportChanged(offsetX, offsetY, zoomScale)
    }

    override fun onScale(focusX: Float, focusY: Float, scaleFactor: Float) {
        zoomScale = (zoomScale * scaleFactor).coerceIn(0.6f, 3.0f)
        onViewportChanged(offsetX, offsetY, zoomScale)
    }

    override fun onClick(x: Float, y: Float) {
        onTapAt(x, y)
    }

    override fun onSurfaceDestroyed(surfaceContainer: SurfaceContainer) {
        visibleArea = null
    }
}
