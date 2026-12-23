package com.example.medjai.ui

import android.annotation.SuppressLint
import android.opengl.GLSurfaceView
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.medjai.camera.IsometricCamera
import com.example.medjai.world.MedjaiRenderer
import com.example.medjai.world.RenderSceneSnapshot
import kotlin.math.hypot

@SuppressLint("ClickableViewAccessibility")
@Composable
fun MedjaiGLView(
    sceneSnapshot: RenderSceneSnapshot,
    camera: IsometricCamera,
    onWorldTap: (worldX: Float, worldZ: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnWorldTap by rememberUpdatedState(onWorldTap)

    val renderer = remember(camera) { MedjaiRenderer(camera) }

    LaunchedEffect(sceneSnapshot) {
        renderer.sceneSnapshot = sceneSnapshot
    }

    val glView = remember(context, renderer) {
        object : GLSurfaceView(context) {
            private var lastX = 0f
            private var lastY = 0f
            private var downX = 0f
            private var downY = 0f
            private var totalDrag = 0f
            private var isScaling = false

            private val scaleDetector = ScaleGestureDetector(
                context,
                object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                    override fun onScaleBegin(detector: ScaleGestureDetector): Boolean {
                        isScaling = true
                        return true
                    }

                    override fun onScale(detector: ScaleGestureDetector): Boolean {
                        camera.zoomByScale(detector.scaleFactor)
                        return true
                    }

                    override fun onScaleEnd(detector: ScaleGestureDetector) {
                        isScaling = false
                    }
                }
            )

            init {
                setEGLContextClientVersion(2)
                preserveEGLContextOnPause = true
                setRenderer(renderer)
                renderMode = RENDERMODE_CONTINUOUSLY
            }

            override fun onTouchEvent(event: MotionEvent): Boolean {
                scaleDetector.onTouchEvent(event)
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        lastX = event.x
                        lastY = event.y
                        downX = event.x
                        downY = event.y
                        totalDrag = 0f
                    }
                    MotionEvent.ACTION_MOVE -> {
                        if (!isScaling && event.pointerCount == 1) {
                            val dx = event.x - lastX
                            val dy = event.y - lastY
                            totalDrag += hypot(dx, dy)
                            camera.panByScreenDelta(dx, dy)
                            lastX = event.x
                            lastY = event.y
                        } else if (event.pointerCount >= 2) {
                            totalDrag = 999f
                        }
                    }
                    MotionEvent.ACTION_UP -> {
                        if (!isScaling && totalDrag < 18f) {
                            val hit = camera.screenToGround(downX, downY)
                            if (hit != null) {
                                currentOnWorldTap(hit[0], hit[1])
                            }
                        }
                        isScaling = false
                    }
                    MotionEvent.ACTION_POINTER_UP -> {
                        // Reset anchor to remaining finger so panning doesn't jump after pinch
                        val remainIdx = if (event.actionIndex == 0) 1 else 0
                        if (remainIdx < event.pointerCount) {
                            lastX = event.getX(remainIdx)
                            lastY = event.getY(remainIdx)
                        }
                    }
                }
                return true
            }
        }
    }

    DisposableEffect(lifecycleOwner, glView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glView.onResume()
                Lifecycle.Event.ON_PAUSE -> glView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            glView.onPause()
        }
    }

    AndroidView(
        factory = { glView },
        modifier = modifier
    )
}
