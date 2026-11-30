package com.lunaassistant

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
        }
        layout.addView(TextView(this).apply {
            text = "🌙 LUNA AI\n\nTu asistente flotante"
            textSize = 26f
            gravity = Gravity.CENTER
        })
        layout.addView(TextView(this).apply {
            text = "\nAndroid 15 compatible · Proyecto inicial\n\nActiva el permiso para mostrar la burbuja sobre otras apps."
            textSize = 16f
            gravity = Gravity.CENTER
        })
        val permission = Button(this).apply {
            text = "Conceder permiso de superposición"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(intent)
                } else startAssistant()
            }
        }
        layout.addView(permission)
        layout.addView(Button(this).apply {
            text = "Activar Luna"
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) startAssistant()
                else Toast.makeText(this@MainActivity, "Primero concede el permiso de superposición.", Toast.LENGTH_LONG).show()
            }
        })
        layout.addView(Button(this).apply {
            text = "Detener Luna"
            setOnClickListener { stopService(Intent(this@MainActivity, FloatingService::class.java)) }
        })
        setContentView(layout)
    }

    override fun onResume() {
        super.onResume()
    }

    private fun startAssistant() {
        val intent = Intent(this, FloatingService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent) else startService(intent)
        Toast.makeText(this, "Luna está activa. Busca su burbuja en la pantalla.", Toast.LENGTH_LONG).show()
    }
}
