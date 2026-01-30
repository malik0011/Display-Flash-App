package com.malikstudios.best.display.flash.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.core.app.NotificationCompat
import com.malikstudios.best.display.flash.app.MainActivity
import com.malikstudios.best.display.flash.app.R

class FlashOverlayService : Service() {

    private var overlayContainer: FrameLayout? = null
    private var flashView: View? = null
    private var windowManager: WindowManager? = null
    private var params: WindowManager.LayoutParams? = null

    companion object {
        const val ACTION_OVERLAY_REMOVED = "com.malikstudios.best.display.flash.OVERLAY_REMOVED"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(1, createNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        showOverlay()
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun showOverlay() {
        if (overlayContainer != null) return

        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val displayMetrics = resources.displayMetrics
        val screenWidth = displayMetrics.widthPixels
        val overlayHeight = (displayMetrics.heightPixels * 0.2f).toInt().coerceAtLeast(120)

        params = WindowManager.LayoutParams(
            screenWidth,
            overlayHeight,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 0
        }

        val container = FrameLayout(this)
        val flash = View(this).apply {
            setBackgroundColor(0xFFFFFFFF.toInt())
            alpha = 1f
        }
        flashView = flash

        val dragListener = OverlayDragListener(
            overlayView = container,
            getParams = { params },
            getWindowManager = { windowManager },
            overlayWidth = screenWidth,
            overlayHeight = overlayHeight,
            screenWidth = displayMetrics.widthPixels,
            screenHeight = displayMetrics.heightPixels
        )
        flash.setOnTouchListener(dragListener)

        val buttonBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(12), dp(12), dp(12), dp(12))
            gravity = Gravity.CENTER_VERTICAL
        }

        val reduceOpacityButton = Button(this).apply {
            text = "Reduce opacity (50%)"
            setOnClickListener {
                val current = flash.alpha
                flash.alpha = if (current < 0.75f) 1f else 0.5f
                text = if (flash.alpha < 0.75f) "Full opacity" else "Reduce opacity (50%)"
            }
        }
        val removeButton = Button(this).apply {
            text = "Remove overlay"
            setOnClickListener {
                stopSelf()
                sendBroadcast(Intent(ACTION_OVERLAY_REMOVED))
            }
        }

        buttonBar.addView(reduceOpacityButton)
        buttonBar.addView(removeButton)

        container.addView(flash, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
        container.addView(buttonBar, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.TOP
        })

        overlayContainer = container
        windowManager?.addView(container, params)
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "flash_channel",
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notification_channel_description)
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, "flash_channel")
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(getString(R.string.notification_text))
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        overlayContainer?.let {
            windowManager?.removeView(it)
        }
        overlayContainer = null
        flashView = null
        windowManager = null
        params = null
    }
}

/**
 * Touch listener to drag the overlay by pressing and holding on the white flash area.
 * Only the flash view uses this; button bar touches are unchanged.
 */
private class OverlayDragListener(
    private val overlayView: View,
    private val getParams: () -> WindowManager.LayoutParams?,
    private val getWindowManager: () -> WindowManager?,
    private val overlayWidth: Int,
    private val overlayHeight: Int,
    private val screenWidth: Int,
    private val screenHeight: Int
) : View.OnTouchListener {

    private var initialX = 0
    private var initialY = 0
    private var initialTouchX = 0f
    private var initialTouchY = 0f

    override fun onTouch(v: View, event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                val p = getParams() ?: return false
                initialX = p.x
                initialY = p.y
                initialTouchX = event.rawX
                initialTouchY = event.rawY
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val p = getParams() ?: return false
                var newX = initialX + (event.rawX - initialTouchX).toInt()
                var newY = initialY + (event.rawY - initialTouchY).toInt()
                newX = newX.coerceIn(0, (screenWidth - overlayWidth).coerceAtLeast(0))
                newY = newY.coerceIn(0, (screenHeight - overlayHeight).coerceAtLeast(0))
                p.x = newX
                p.y = newY
                getWindowManager()?.updateViewLayout(overlayView, p)
                return true
            }
        }
        return false
    }
}
