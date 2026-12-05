package com.ducthang.shop

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.Switch

class FloatingService : Service() {
    private lateinit var windowManager: WindowManager
    private var switchView: Switch? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        showFloatingSwitch()
    }

    private fun showFloatingSwitch() {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.END
        params.x = 50
        params.y = 300

        switchView = Switch(this).apply {
            text = " AIM"
            setTextColor(Color.WHITE)
            isChecked = AimEngine.enabled
            setOnCheckedChangeListener { _, isChecked ->
                AimEngine.enabled = isChecked
            }
        }
        windowManager.addView(switchView, params)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (switchView != null) windowManager.removeView(switchView)
    }
}
