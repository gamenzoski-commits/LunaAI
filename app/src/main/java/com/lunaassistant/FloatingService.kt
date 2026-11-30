package com.lunaassistant

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale
import kotlin.concurrent.thread

class FloatingService : Service(), TextToSpeech.OnInitListener {
    private lateinit var wm: WindowManager
    private var bubble: View? = null
    private var panel: View? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var expanded = false
    private val channelId = "luna_assistant"

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        val notification: Notification = if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(this, channelId)
                .setContentTitle("Luna AI está activa")
                .setContentText("Toca la burbuja para conversar")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this).setContentTitle("Luna AI está activa")
                .setSmallIcon(android.R.drawable.ic_dialog_info).build()
        }
        startForeground(7, notification)
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        tts = TextToSpeech(this, this)
        showBubble()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(channelId, "Luna AI", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun overlayParams(width: Int, height: Int): WindowManager.LayoutParams {
        return WindowManager.LayoutParams(
            width, height,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START; x = 24; y = 180 }
    }

    private fun showBubble() {
        if (bubble != null) return
        val b = TextView(this).apply {
            text = "☾"
            textSize = 28f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(86, 91, 180))
            elevation = 12f
            setOnClickListener { togglePanel() }
            setOnTouchListener(object : View.OnTouchListener {
                var startX = 0; var startY = 0; var touchX = 0f; var touchY = 0f
                override fun onTouch(v: View, event: MotionEvent): Boolean {
                    val lp = v.layoutParams as WindowManager.LayoutParams
                    when (event.action) {
                        MotionEvent.ACTION_DOWN -> {
                            startX = lp.x; startY = lp.y; touchX = event.rawX; touchY = event.rawY
                            return false
                        }
                        MotionEvent.ACTION_MOVE -> {
                            lp.x = startX + (event.rawX - touchX).toInt()
                            lp.y = startY + (event.rawY - touchY).toInt()
                            wm.updateViewLayout(v, lp)
                            return true
                        }
                    }
                    return false
                }
            })
        }
        bubble = b
        wm.addView(b, overlayParams( sixtyDp(), sixtyDp()))
    }

    private fun sixtyDp(): Int = (60 * resources.displayMetrics.density).toInt()

    private fun togglePanel() {
        if (expanded) { removePanel(); return }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 18)
            setBackgroundColor(Color.rgb(26, 32, 54))
        }
        val heading = TextView(this).apply {
            text = "🌙 Luna AI     ×"
            textSize = 20f
            setTextColor(Color.WHITE)
            setOnClickListener { removePanel() }
        }
        val conversation = TextView(this).apply {
            text = "¡Hola! Soy Luna. La conexión con la IA se configura en el servidor. 💜"
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(0, 16, 0, 16)
        }
        val input = EditText(this).apply { hint = "Escríbele a Luna…"; setTextColor(Color.WHITE); setHintTextColor(Color.LTGRAY) }
        val send = Button(this).apply {
            text = "Enviar"
            setOnClickListener {
                val message = input.text.toString().trim()
                if (message.isNotEmpty()) {
                    conversation.text = "Tú: $message\n\nLuna: Para activar mi IA real, configura el servidor seguro indicado en README.md."
                    input.setText("")
                    speak("Para activar mi inteligencia artificial, configura el servidor seguro.")
                }
            }
        }
        container.addView(heading)
        container.addView(conversation)
        container.addView(input)
        container.addView(send)
        panel = container
        val params = overlayParams((300 * resources.displayMetrics.density).toInt(), WindowManager.LayoutParams.WRAP_CONTENT)
        params.flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        params.x = 16; params.y = 260
        wm.addView(container, params)
        expanded = true
    }

    private fun removePanel() {
        panel?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        panel = null
        expanded = false
    }

    private fun speak(text: String) {
        if (ttsReady) tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "luna_reply")
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            ttsReady = true
            tts?.language = Locale("es", "ES")
            tts?.setSpeechRate(0.95f)
        }
    }

    override fun onDestroy() {
        removePanel()
        bubble?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        bubble = null
        tts?.stop(); tts?.shutdown()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
