package com.malikstudios.best.display.flash.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.PorterDuff
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.core.app.NotificationCompat
import com.malikstudios.best.display.flash.app.MainActivity
import com.malikstudios.best.display.flash.app.R
import com.malikstudios.best.display.flash.app.data.SettingsPreferences

class FlashOverlayService : Service() {

    private var overlayContainer: FrameLayout? = null
    private var buttonBarOverlay: ViewGroup? = null
    private var flashView: View? = null
    private var windowManager: WindowManager? = null
    private var params: WindowManager.LayoutParams? = null
    private var buttonBarParams: WindowManager.LayoutParams? = null

    companion object {
        const val ACTION_OVERLAY_REMOVED = "com.malikstudios.best.display.flash.OVERLAY_REMOVED"
    }

    override fun onCreate() {
        super.onCreate()
        SettingsPreferences.init(this)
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
        val screenHeight = displayMetrics.heightPixels
        val isBlockLight = SettingsPreferences.getFlashType() == SettingsPreferences.FLASH_BLOCK_LIGHT

        val overlayWidth: Int
        val overlayHeight: Int
        val overlayGravity: Int
        val initialX: Int
        val initialY: Int

        if (isBlockLight) {
            overlayWidth = screenWidth
            overlayHeight = (screenHeight * 0.2f).toInt().coerceAtLeast(120)
            overlayGravity = Gravity.TOP or Gravity.START
            initialX = 0
            initialY = 0
        } else {
            overlayWidth = screenWidth
            overlayHeight = screenHeight
            overlayGravity = Gravity.TOP or Gravity.START
            initialX = 0
            initialY = 0
        }

        val flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED or
            if (isBlockLight) 0 else WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE

        params = WindowManager.LayoutParams(
            overlayWidth,
            overlayHeight,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            },
            flags,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = overlayGravity
            x = initialX
            y = initialY
        }

        val container = FrameLayout(this)
        val flashColorInt = SettingsPreferences.getFlashColorInt()

        val flash: View = if (isBlockLight) {
            View(this).apply {
                setBackgroundColor(flashColorInt)
                alpha = 1f
            }
        } else {
            EdgeGlowView(this, flashColorInt).apply {
                alpha = 1f
            }
        }
        flashView = flash

        if (isBlockLight) {
            val dragListener = OverlayDragListener(
                overlayView = container,
                getParams = { params },
                getWindowManager = { windowManager },
                overlayWidth = overlayWidth,
                overlayHeight = overlayHeight,
                screenWidth = screenWidth,
                screenHeight = screenHeight
            )
            flash.setOnTouchListener(dragListener)
        }

        val minOpacity = 0.1f
        val maxOpacity = 1f
        val opacityStep = 0.1f

        val iconSizeDp = 40
        val iconSizePx = dp(iconSizeDp)
        val buttonParams = LinearLayout.LayoutParams(iconSizePx, iconSizePx).apply {
            marginEnd = dp(8)
        }
        val iconGrey = Color.parseColor("#757575")

        val buttonBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(12), dp(12), dp(12), dp(12))
            gravity = Gravity.CENTER_VERTICAL
        }

        val decreaseOpacityButton = ImageButton(this).apply {
            setImageResource(R.drawable.ic_opacity_decrease)
            contentDescription = getString(R.string.overlay_btn_decrease_opacity)
            setBackgroundColor(Color.TRANSPARENT)
            setColorFilter(iconGrey, PorterDuff.Mode.SRC_IN)
            scaleType = ImageView.ScaleType.FIT_CENTER
            setPadding(dp(6), dp(6), dp(6), dp(6))
            setOnClickListener {
                flashView?.let { f ->
                    f.alpha = (f.alpha - opacityStep).coerceIn(minOpacity, maxOpacity)
                }
            }
        }
        val increaseOpacityButton = ImageButton(this).apply {
            setImageResource(R.drawable.ic_opacity_increase)
            contentDescription = getString(R.string.overlay_btn_increase_opacity)
            setBackgroundColor(Color.TRANSPARENT)
            setColorFilter(iconGrey, PorterDuff.Mode.SRC_IN)
            scaleType = ImageView.ScaleType.FIT_CENTER
            setPadding(dp(6), dp(6), dp(6), dp(6))
            setOnClickListener {
                flashView?.let { f ->
                    f.alpha = (f.alpha + opacityStep).coerceIn(minOpacity, maxOpacity)
                }
            }
        }
        val removeButton = ImageButton(this).apply {
            setImageResource(R.drawable.ic_overlay_remove)
            contentDescription = getString(R.string.overlay_btn_remove)
            setBackgroundColor(Color.TRANSPARENT)
            setColorFilter(iconGrey, PorterDuff.Mode.SRC_IN)
            scaleType = ImageView.ScaleType.FIT_CENTER
            setPadding(dp(6), dp(6), dp(6), dp(6))
            setOnClickListener {
                stopSelf()
                sendBroadcast(Intent(ACTION_OVERLAY_REMOVED))
            }
        }

        buttonBar.addView(decreaseOpacityButton, buttonParams)
        buttonBar.addView(increaseOpacityButton, buttonParams)
        buttonBar.addView(removeButton, LinearLayout.LayoutParams(iconSizePx, iconSizePx))

        val flashParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        container.addView(flash, flashParams)

        if (isBlockLight) {
            val barParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT).apply {
                gravity = Gravity.BOTTOM or Gravity.END
                setMargins(0, 0, dp(12), dp(12))
            }
            container.addView(buttonBar, barParams)
            overlayContainer = container
            windowManager?.addView(container, params)
        } else {
            overlayContainer = container
            windowManager?.addView(container, params)

            val barMarginPx = dp(12)
            buttonBarParams = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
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
                gravity = Gravity.BOTTOM or Gravity.END
                x = barMarginPx
                y = barMarginPx
            }
            val barWrapper = FrameLayout(this).apply {
                addView(buttonBar)
            }
            buttonBarOverlay = barWrapper
            windowManager?.addView(barWrapper, buttonBarParams)
        }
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
        buttonBarOverlay?.let {
            try {
                windowManager?.removeView(it)
            } catch (_: Exception) { }
        }
        buttonBarOverlay = null
        buttonBarParams = null
        overlayContainer?.let {
            try {
                windowManager?.removeView(it)
            } catch (_: Exception) { }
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
