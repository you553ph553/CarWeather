package com.example.car

import android.app.Application
import android.app.Presentation
import android.content.Context
import android.graphics.Rect
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.DisplayMetrics
import android.view.InputDevice
import android.view.MotionEvent
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.OnBackPressedDispatcherOwner
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.car.app.CarContext
import androidx.car.app.CarToast
import androidx.car.app.SurfaceCallback
import androidx.car.app.SurfaceContainer
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.R
import com.example.ui.CarSurfaceInsets
import com.example.ui.MeteoAutoRootContent
import com.example.ui.viewmodel.ActiveModal
import com.example.ui.viewmodel.WeatherViewModel
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Renders the exact same Compose root UI ([MeteoAutoRootContent]) as [com.example.MainActivity]
 * onto Android Auto's car [android.view.Surface] using a [VirtualDisplay] + [Presentation] + [ComposeView].
 *
 * Bridges [onClick], [onScroll], and [onFling] from Android Auto (touch & pan mode) into synthetic
 * [MotionEvent]s dispatched directly to the hosted [ComposeView], and cleanly releases every display,
 * window, lifecycle, and ViewModel resource when the Surface is destroyed.
 */
class WeatherCarSurfaceCallback(
    private val carContext: CarContext
) : SurfaceCallback {

    private val mainHandler = Handler(Looper.getMainLooper())

    private var virtualDisplay: VirtualDisplay? = null
    private var presentation: Presentation? = null
    private var composeView: ComposeView? = null
    private var lifecycleOwner: CarComposeLifecycleOwner? = null
    private var activeViewModel: WeatherViewModel? = null

    private var surfaceWidth: Int = 0
    private var surfaceHeight: Int = 0
    private var visibleArea: Rect? = null
    private var stableArea: Rect? = null
    private val carSurfaceInsetsFlow = MutableStateFlow(CarSurfaceInsets())

    // Synthetic gesture tracking for onScroll / onFling forwarding into ComposeView
    private var isGestureActive: Boolean = false
    private var gestureDownTime: Long = 0L
    private var currentTouchX: Float = 0f
    private var currentTouchY: Float = 0f

    private val finishDragRunnable = Runnable {
        dispatchGestureUpIfActive()
    }

    override fun onSurfaceAvailable(surfaceContainer: SurfaceContainer) {
        runOnMain {
            val surface = surfaceContainer.surface ?: return@runOnMain
            val width = surfaceContainer.width
            val height = surfaceContainer.height
            if (width <= 0 || height <= 0) return@runOnMain

            val dpi = if (surfaceContainer.dpi > 0) {
                surfaceContainer.dpi
            } else {
                DisplayMetrics.DENSITY_MEDIUM
            }

            releaseLocked()

            surfaceWidth = width
            surfaceHeight = height

            val displayManager = carContext.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
            val display = displayManager.createVirtualDisplay(
                VIRTUAL_DISPLAY_NAME,
                width,
                height,
                dpi,
                surface,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_OWN_CONTENT_ONLY
            ) ?: return@runOnMain
            virtualDisplay = display

            val owner = CarComposeLifecycleOwner(carContext.onBackPressedDispatcher)
            owner.onCreate()
            lifecycleOwner = owner

            val app = carContext.applicationContext as Application
            val viewModel = ViewModelProvider(
                owner,
                ViewModelProvider.AndroidViewModelFactory.getInstance(app)
            )[WeatherViewModel::class.java]
            activeViewModel = viewModel

            val carPresentation = Presentation(
                carContext,
                display.display,
                R.style.Theme_MyApplication
            )

            val view = ComposeView(carPresentation.context).apply {
                setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
                setViewTreeLifecycleOwner(owner)
                setViewTreeViewModelStoreOwner(owner)
                setViewTreeSavedStateRegistryOwner(owner)
                setContent {
                    val surfaceInsets by carSurfaceInsetsFlow.collectAsStateWithLifecycle()
                    CompositionLocalProvider(LocalOnBackPressedDispatcherOwner provides owner) {
                        MeteoAutoRootContent(
                            weatherViewModel = viewModel,
                            forceLandscapeFullScreen = false,
                            isCarSplitViewHost = true,
                            carSurfaceInsets = surfaceInsets,
                            onRequestLocationPermission = {
                                CarToast.makeText(
                                    carContext,
                                    "Autorisez la localisation GPS sur le téléphone",
                                    CarToast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    }
                }
            }

            carPresentation.window?.decorView?.let { decor ->
                decor.setViewTreeLifecycleOwner(owner)
                decor.setViewTreeViewModelStoreOwner(owner)
                decor.setViewTreeSavedStateRegistryOwner(owner)
            }

            carPresentation.setContentView(view)
            carPresentation.show()
            owner.onResume()

            presentation = carPresentation
            composeView = view
        }
    }

    override fun onVisibleAreaChanged(visibleArea: Rect) {
        this.visibleArea = visibleArea
        updateSurfaceInsets()
    }

    override fun onStableAreaChanged(stableArea: Rect) {
        this.stableArea = stableArea
        if (this.visibleArea == null || this.visibleArea?.isEmpty == true) {
            updateSurfaceInsets()
        }
    }

    private fun updateSurfaceInsets() {
        val activeRect = visibleArea?.takeIf { !it.isEmpty } ?: stableArea?.takeIf { !it.isEmpty }
        if (activeRect == null || surfaceWidth <= 0 || surfaceHeight <= 0) {
            carSurfaceInsetsFlow.value = CarSurfaceInsets()
            return
        }
        carSurfaceInsetsFlow.value = CarSurfaceInsets.fromCarVisibleRect(
            surfaceWidth = surfaceWidth,
            surfaceHeight = surfaceHeight,
            visibleLeft = activeRect.left,
            visibleTop = activeRect.top,
            visibleRight = activeRect.right,
            visibleBottom = activeRect.bottom
        )
    }

    override fun onClick(x: Float, y: Float) {
        runOnMain {
            val view = composeView ?: return@runOnMain
            mainHandler.removeCallbacks(finishDragRunnable)
            dispatchGestureUpIfActive()

            val clampedX = clampX(x)
            val clampedY = clampY(y)
            val now = SystemClock.uptimeMillis()

            dispatchMotionEvent(view, MotionEvent.ACTION_DOWN, now, now, clampedX, clampedY)
            dispatchMotionEvent(view, MotionEvent.ACTION_UP, now, SystemClock.uptimeMillis(), clampedX, clampedY)
        }
    }

    override fun onScroll(distanceX: Float, distanceY: Float) {
        runOnMain {
            val view = composeView ?: return@runOnMain
            mainHandler.removeCallbacks(finishDragRunnable)

            val now = SystemClock.uptimeMillis()
            if (!isGestureActive) {
                isGestureActive = true
                gestureDownTime = now
                // Start drag inside the visible area (defaults to the center of the surface).
                currentTouchX = visibleArea?.takeIf { !it.isEmpty }?.exactCenterX() ?: (surfaceWidth / 2f)
                currentTouchY = visibleArea?.takeIf { !it.isEmpty }?.exactCenterY() ?: (surfaceHeight / 2f)
                dispatchMotionEvent(view, MotionEvent.ACTION_DOWN, gestureDownTime, now, currentTouchX, currentTouchY)
            }

            // Android Car App onScroll uses (prev - current), so finger motion is negated.
            currentTouchX = clampX(currentTouchX - distanceX)
            currentTouchY = clampY(currentTouchY - distanceY)
            dispatchMotionEvent(view, MotionEvent.ACTION_MOVE, gestureDownTime, now, currentTouchX, currentTouchY)

            // End synthetic drag cleanly if no subsequent scroll/fling arrives shortly.
            mainHandler.postDelayed(finishDragRunnable, SCROLL_IDLE_TIMEOUT_MS)
        }
    }

    override fun onFling(velocityX: Float, velocityY: Float) {
        runOnMain {
            val view = composeView ?: return@runOnMain
            mainHandler.removeCallbacks(finishDragRunnable)

            val now = SystemClock.uptimeMillis()
            if (!isGestureActive) {
                isGestureActive = true
                gestureDownTime = now - 16L
                currentTouchX = visibleArea?.takeIf { !it.isEmpty }?.exactCenterX() ?: (surfaceWidth / 2f)
                currentTouchY = visibleArea?.takeIf { !it.isEmpty }?.exactCenterY() ?: (surfaceHeight / 2f)
                dispatchMotionEvent(
                    view,
                    MotionEvent.ACTION_DOWN,
                    gestureDownTime,
                    gestureDownTime,
                    currentTouchX,
                    currentTouchY
                )
            }

            // Inject a short directional impulse so Compose VelocityTracker triggers a natural fling.
            val impulseX = (velocityX * FLING_IMPULSE_SECONDS).coerceIn(-MAX_FLING_STEP_PX, MAX_FLING_STEP_PX)
            val impulseY = (velocityY * FLING_IMPULSE_SECONDS).coerceIn(-MAX_FLING_STEP_PX, MAX_FLING_STEP_PX)
            val midTime = now
            val nextX = clampX(currentTouchX + impulseX)
            val nextY = clampY(currentTouchY + impulseY)
            dispatchMotionEvent(view, MotionEvent.ACTION_MOVE, gestureDownTime, midTime, nextX, nextY)
            dispatchMotionEvent(view, MotionEvent.ACTION_UP, gestureDownTime, midTime + 16L, nextX, nextY)

            isGestureActive = false
            currentTouchX = nextX
            currentTouchY = nextY
        }
    }

    override fun onScale(focusX: Float, focusY: Float, scaleFactor: Float) {
        // Weather layout uses scroll/pan navigation rather than pinch-zoom.
    }

    override fun onSurfaceDestroyed(surfaceContainer: SurfaceContainer) {
        runOnMain { releaseLocked() }
    }

    /**
     * Triggers a refresh on the shared [WeatherViewModel] hosted inside the Presentation.
     */
    fun refreshWeather() {
        runOnMain {
            activeViewModel?.refreshSelectedCity()
        }
    }

    /**
     * Opens the in-app Settings modal on the shared [WeatherViewModel] hosted inside the Presentation.
     */
    fun openSettings() {
        runOnMain {
            activeViewModel?.openModal(ActiveModal.SETTINGS)
        }
    }

    fun setPanMode(enabled: Boolean) {
        if (!enabled) {
            runOnMain {
                mainHandler.removeCallbacks(finishDragRunnable)
                dispatchGestureUpIfActive()
            }
        }
    }

    /**
     * Explicitly dismisses the [Presentation], releases the [VirtualDisplay], and destroys
     * the Compose [LifecycleOwner] and [ViewModelStore]. Safe to call multiple times.
     */
    fun release() {
        runOnMain { releaseLocked() }
    }

    private fun releaseLocked() {
        mainHandler.removeCallbacks(finishDragRunnable)
        dispatchGestureUpIfActive()

        lifecycleOwner?.onDestroy()
        lifecycleOwner = null
        activeViewModel = null
        composeView = null

        runCatching { presentation?.dismiss() }
        presentation = null

        runCatching { virtualDisplay?.release() }
        virtualDisplay = null

        visibleArea = null
        stableArea = null
        surfaceWidth = 0
        surfaceHeight = 0
        carSurfaceInsetsFlow.value = CarSurfaceInsets()
    }

    private fun dispatchGestureUpIfActive() {
        val view = composeView
        if (isGestureActive && view != null) {
            dispatchMotionEvent(
                view,
                MotionEvent.ACTION_UP,
                gestureDownTime,
                SystemClock.uptimeMillis(),
                currentTouchX,
                currentTouchY
            )
        }
        isGestureActive = false
    }

    private fun dispatchMotionEvent(
        view: ComposeView,
        action: Int,
        downTime: Long,
        eventTime: Long,
        x: Float,
        y: Float
    ) {
        val event = MotionEvent.obtain(downTime, eventTime, action, x, y, 0).apply {
            source = InputDevice.SOURCE_TOUCHSCREEN
        }
        try {
            view.dispatchTouchEvent(event)
        } finally {
            event.recycle()
        }
    }

    private fun clampX(x: Float): Float {
        if (surfaceWidth <= 0) return x
        return x.coerceIn(0f, (surfaceWidth - 1).toFloat())
    }

    private fun clampY(y: Float): Float {
        if (surfaceHeight <= 0) return y
        return y.coerceIn(0f, (surfaceHeight - 1).toFloat())
    }

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    /**
     * Bridges AndroidX Lifecycle, ViewModelStore, SavedStateRegistry, and BackPressedDispatcher
     * for the [ComposeView] hosted inside Android Auto's [Presentation].
     */
    private class CarComposeLifecycleOwner(
        override val onBackPressedDispatcher: OnBackPressedDispatcher
    ) : LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner, OnBackPressedDispatcherOwner {

        private val lifecycleRegistry = LifecycleRegistry(this)
        private val savedStateRegistryController = SavedStateRegistryController.create(this)
        override val viewModelStore: ViewModelStore = ViewModelStore()

        override val lifecycle: Lifecycle
            get() = lifecycleRegistry

        override val savedStateRegistry: SavedStateRegistry
            get() = savedStateRegistryController.savedStateRegistry

        fun onCreate() {
            savedStateRegistryController.performRestore(null)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        }

        fun onResume() {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }

        fun onDestroy() {
            if (lifecycleRegistry.currentState != Lifecycle.State.DESTROYED) {
                if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
                }
                if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
                }
                lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
            }
            viewModelStore.clear()
        }
    }

    companion object {
        private const val VIRTUAL_DISPLAY_NAME = "MeteoAutoCarDisplay"
        private const val SCROLL_IDLE_TIMEOUT_MS = 180L
        private const val FLING_IMPULSE_SECONDS = 0.05f
        private const val MAX_FLING_STEP_PX = 280f
    }
}
