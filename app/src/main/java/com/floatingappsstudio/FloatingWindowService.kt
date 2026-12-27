package com.floatingappsstudio

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.*
import android.graphics.Color as AndroidColor

class FloatingWindowService : Service() {
    private lateinit var wm: WindowManager
    private val windows = mutableListOf<android.view.View>()

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        showWindow(intent?.getStringExtra("kind") ?: "Notes")
        return START_NOT_STICKY
    }

    private fun showWindow(kind: String) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(AndroidColor.WHITE)
            elevation = 18f
        }
        val header = LinearLayout(this).apply {
            setBackgroundColor(AndroidColor.rgb(70, 89, 216))
            setPadding(12, 8, 8, 8)
            gravity = Gravity.CENTER_VERTICAL
        }
        val title = TextView(this).apply {
            text = "  $kind"
            textSize = 16f
            setTextColor(AndroidColor.WHITE)
        }
        val close = Button(this).apply {
            text = "×"
            setOnClickListener { remove(root) }
        }
        header.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(close)
        root.addView(header)

        if (kind == "Notes") {
            val edit = EditText(this).apply {
                hint = "Write a note..."
                minLines = 5
                gravity = Gravity.TOP
                setPadding(12, 12, 12, 12)
            }
            root.addView(edit)
        } else {
            val display = TextView(this).apply {
                text = "0"
                textSize = 28f
                gravity = Gravity.END
                setPadding(12, 16, 12, 16)
            }
            root.addView(display)
            var current = ""
            val grid = GridLayout(this).apply { columnCount = 4 }
            listOf("7","8","9","÷","4","5","6","×","1","2","3","−","C","0","=","+").forEach { key ->
                val b = Button(this).apply {
                    text = key
                    setOnClickListener {
                        current = when (key) {
                            "C" -> ""
                            "=" -> "Calculator ready"
                            else -> current + key
                        }
                        display.text = current.ifBlank { "0" }
                    }
                }
                grid.addView(b, GridLayout.LayoutParams().apply {
                    width = 0
                    height = 54
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                })
            }
            root.addView(grid)
        }

        val params = WindowManager.LayoutParams(
            300, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 30 + windows.size * 18
            y = 120 + windows.size * 24
        }

        header.setOnTouchListener(object : android.view.View.OnTouchListener {
            var startX = 0
            var startY = 0
            var windowX = 0
            var windowY = 0
            override fun onTouch(v: android.view.View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = event.rawX.toInt()
                        startY = event.rawY.toInt()
                        windowX = params.x
                        windowY = params.y
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = windowX + event.rawX.toInt() - startX
                        params.y = windowY + event.rawY.toInt() - startY
                        wm.updateViewLayout(root, params)
                        return true
                    }
                }
                return true
            }
        })
        try {
            wm.addView(root, params)
            windows.add(root)
        } catch (_: Exception) {
            Toast.makeText(this, "Could not open floating window", Toast.LENGTH_SHORT).show()
        }
    }

    private fun remove(view: android.view.View) {
        try { wm.removeView(view) } catch (_: Exception) {}
        windows.remove(view)
        if (windows.isEmpty()) stopSelf()
    }

    override fun onDestroy() {
        windows.toList().forEach { try { wm.removeView(it) } catch (_: Exception) {} }
        windows.clear()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
