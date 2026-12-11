package com.rohan.answerai

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.Toast
import androidx.core.app.NotificationCompat

/**
 * Floating Bubble — side corner wala gol icon.
 * Foreground service hai, isliye background me chalta rehta hai.
 * Drag karke kahin bhi rakh sakte ho. Tap pe:
 *   1) selected text mila to seedha AnswerActivity kholo
 *   2) nahi mila to chhota input box dikhao (type/paste karo, Ask dabao)
 */
class FloatingBubbleService : Service() {

    private lateinit var wm: WindowManager
    private var bubble: View? = null
    private var inputView: View? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startForegroundService()
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        showBubble()
    }

    private fun startForegroundService() {
        val channelId = "answer_ai_bubble"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(channelId, "Answer AI", NotificationManager.IMPORTANCE_LOW)
            (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(ch)
        }
        val notif: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Answer AI running")
            .setContentText("Bubble ON hai — tap karke kisi bhi question ka answer lo")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()
        startForeground(1, notif)
    }

    private fun overlayType(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else WindowManager.LayoutParams.TYPE_PHONE

    private fun showBubble() {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 0; y = 300   // right side, thoda neeche — shuruaati position
        }

        bubble = LayoutInflater.from(this).inflate(R.layout.view_bubble, null)
        bubble?.setOnTouchListener(object : View.OnTouchListener {
            private var downX = 0; private var downY = 0
            private var moved = false
            override fun onTouch(v: View, e: MotionEvent): Boolean {
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> { downX = e.rawX.toInt(); downY = e.rawY.toInt(); moved = false }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = e.rawX.toInt() - downX
                        val dy = e.rawY.toInt() - downY
                        if (kotlin.math.abs(dx) > 10 || kotlin.math.abs(dy) > 10) moved = true
                        params.x -= dx; params.y += dy
                        downX = e.rawX.toInt(); downY = e.rawY.toInt()
                        wm.updateViewLayout(bubble, params)
                    }
                    MotionEvent.ACTION_UP -> if (!moved) onBubbleTap()
                }
                return true
            }
        })
        wm.addView(bubble, params)
    }

    private fun onBubbleTap() {
        // 1) Pehle selected text try karo
        val selected = BubbleStore.lastSelectedText?.trim().orEmpty()
        if (selected.length > 3) {
            openAnswer(selected)
            return
        }
        // 2) Nahi mila to input box dikhao
        showInputBox()
    }

    private fun showInputBox() {
        if (inputView != null) return
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.CENTER }
        inputView = LayoutInflater.from(this).inflate(R.layout.view_bubble_input, null)
        val edit = inputView!!.findViewById<EditText>(R.id.etQuestion)
        // Screen ka text hint me dikhao, taaki user ko pata chale kya mila tha
        BubbleStore.lastScreenText?.take(200)?.let { edit.hint = "Type/paste question..." }
        inputView!!.findViewById<View>(R.id.btnAsk).setOnClickListener {
            val q = edit.text.toString().trim()
            if (q.isEmpty()) { Toast.makeText(this, "Question likho pehle", Toast.LENGTH_SHORT).show(); return@setOnClickListener }
            hideInputBox()
            openAnswer(q)
        }
        inputView!!.findViewById<View>(R.id.btnCancelInput).setOnClickListener { hideInputBox() }
        wm.addView(inputView, params)
    }

    private fun hideInputBox() {
        inputView?.let { wm.removeView(it); inputView = null }
    }

    private fun openAnswer(question: String) {
        val i = Intent(this, AnswerActivity::class.java).apply {
            putExtra("EXTRA_QUESTION", question)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivity(i)
    }

    override fun onDestroy() {
        super.onDestroy()
        bubble?.let { wm.removeView(it) }
        inputView?.let { wm.removeView(it) }
    }
}
