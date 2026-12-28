package com.ahmadx.autogamer

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.accessibilityservice.AccessibilityService.ScreenshotResult
import android.graphics.Bitmap
import android.graphics.Path
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Display
import android.view.accessibility.AccessibilityEvent
import java.util.concurrent.Executors

class GameAccessibilityService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private val executor = Executors.newSingleThreadExecutor()
    private var busy = false
    private var lastShotAt = 0L

    private val loop = object : Runnable {
        override fun run() {
            val enabled = getSharedPreferences("gamer", MODE_PRIVATE).getBoolean("enabled", false)
            if (enabled && !busy && Build.VERSION.SDK_INT >= 30) capture()
            handler.postDelayed(this, 1400L)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        handler.post(loop)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() { busy = false }

    private fun capture() {
        busy = true
        try {
            takeScreenshot(Display.DEFAULT_DISPLAY, executor, object : TakeScreenshotCallback {
                override fun onSuccess(result: ScreenshotResult) {
                    try {
                        val hardware = Bitmap.wrapHardwareBuffer(result.hardwareBuffer, result.colorSpace)
                        val bitmap = hardware?.copy(Bitmap.Config.ARGB_8888, false)
                        result.hardwareBuffer.close()
                        if (bitmap != null) {
                            analyze(bitmap)
                            bitmap.recycle()
                        } else busy = false
                    } catch (_: Exception) { busy = false }
                }
                override fun onFailure(errorCode: Int) { busy = false }
            })
        } catch (_: Exception) { busy = false }
    }

    private fun analyze(bitmap: Bitmap) {
        try {
            val bubbles = GameVision.detectBubbles(bitmap)
            val ballColor = GameVision.detectShooterColor(bitmap)
            val shot = if (ballColor != null) GameVision.chooseShot(bubbles, ballColor) else null
            val now = System.currentTimeMillis()
            if (shot != null && shot.confidence >= .18f && now - lastShotAt > 1800L &&
                getSharedPreferences("gamer", MODE_PRIVATE).getBoolean("enabled", false)) {
                // Only tap inside the lower playfield; no ad/UI coordinates are used.
                val x = (shot.x * bitmap.width).coerceIn(bitmap.width * .12f, bitmap.width * .88f)
                val y = (shot.y * bitmap.height).coerceIn(bitmap.height * .08f, bitmap.height * .36f)
                val path = Path().apply {
                    moveTo(bitmap.width * .5f, bitmap.height * .79f)
                    lineTo(x, y)
                }
                val gesture = GestureDescription.Builder()
                    .addStroke(GestureDescription.StrokeDescription(path, 0, 420))
                    .build()
                dispatchGesture(gesture, object : GestureResultCallback() {
                    override fun onCompleted(gestureDescription: GestureDescription?) {
                        lastShotAt = System.currentTimeMillis()
                        busy = false
                    }
                    override fun onCancelled(gestureDescription: GestureDescription?) { busy = false }
                }, null)
            } else busy = false
        } catch (_: Exception) { busy = false }
    }

    override fun onDestroy() {
        handler.removeCallbacks(loop)
        executor.shutdown()
        super.onDestroy()
    }
}
