package com.example.a132dash

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import kotlin.math.abs

class FloatingDashboardService : Service() {
    private lateinit var windowManager: WindowManager
    private var bubble: View? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var downRawX = 0f
    private var downRawY = 0f
    private var startX = 0
    private var startY = 0
    private var dragged = false
    private val touchSlop by lazy { (8 * resources.displayMetrics.density).toInt() }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE).edit()
                .putBoolean("floating_return_enabled", false).apply()
            stopSelf()
            return START_NOT_STICKY
        }
        if (!android.provider.Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        showBubble()
        return START_STICKY
    }

    private fun showBubble() {
        if (bubble != null) return
        val density = resources.displayMetrics.density
        val size = (58 * density).toInt()
        val preferences = getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE)
        val screen = resources.displayMetrics
        val params = WindowManager.LayoutParams(
            size,
            size,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.LEFT
            x = preferences.getInt(KEY_X, screen.widthPixels - size - (18 * density).toInt()).coerceIn(0, (screen.widthPixels - size).coerceAtLeast(0))
            y = preferences.getInt(KEY_Y, screen.heightPixels / 3).coerceIn(0, (screen.heightPixels - size).coerceAtLeast(0))
        }
        layoutParams = params

        val view = FrameLayout(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(android.graphics.Color.rgb(20, 34, 45))
                setStroke((2 * density).toInt(), android.graphics.Color.rgb(0, 129, 229))
            }
            elevation = 10 * density
            contentDescription = "Return to 132 DASH"
            addView(
                TextView(this@FloatingDashboardService).apply {
                    text = "132"
                    setTextColor(android.graphics.Color.WHITE)
                    textSize = 15f
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                    gravity = Gravity.CENTER
                },
                FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
            )
        }
        view.setOnTouchListener { _, event -> handleTouch(event, params, size, screen.widthPixels, screen.heightPixels) }
        try {
            windowManager.addView(view, params)
            bubble = view
        } catch (_: Exception) {
            stopSelf()
        }
    }

    private fun handleTouch(
        event: MotionEvent,
        params: WindowManager.LayoutParams,
        size: Int,
        screenWidth: Int,
        screenHeight: Int
    ): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downRawX = event.rawX
                downRawY = event.rawY
                startX = params.x
                startY = params.y
                dragged = false
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val deltaX = event.rawX - downRawX
                val deltaY = event.rawY - downRawY
                if (abs(deltaX) > touchSlop || abs(deltaY) > touchSlop) dragged = true
                if (dragged) {
                    params.x = (startX + deltaX.toInt()).coerceIn(0, (screenWidth - size).coerceAtLeast(0))
                    params.y = (startY + deltaY.toInt()).coerceIn(0, (screenHeight - size).coerceAtLeast(0))
                    runCatching { windowManager.updateViewLayout(bubble, params) }
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (dragged) {
                    getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE).edit()
                        .putInt(KEY_X, params.x).putInt(KEY_Y, params.y).apply()
                } else {
                    startActivity(
                        Intent(this, MainActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    )
                    stopSelf()
                }
                return true
            }
            MotionEvent.ACTION_CANCEL -> return true
        }
        return true
    }

    private fun buildNotification(): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, FloatingDashboardService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("132 DASH floating button")
            .setContentText("Tap the floating button to return to your dashboard")
            .setContentIntent(openIntent)
            .addAction(0, "Turn off", stopIntent)
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Floating dashboard button", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        bubble?.let { view -> runCatching { windowManager.removeView(view) } }
        bubble = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val PREFERENCES_NAME = "dashboard_settings"
        const val ACTION_STOP = "com.example.a132dash.action.STOP_FLOATING_BUTTON"
        private const val CHANNEL_ID = "floating_dashboard"
        private const val NOTIFICATION_ID = 1320
        private const val KEY_X = "floating_x"
        private const val KEY_Y = "floating_y"
    }
}
