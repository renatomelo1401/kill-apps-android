package com.renato.matador

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 64)
        }

        val statusText = TextView(this).apply {
            text = "Ative o serviço de acessibilidade para o app conseguir clicar em Forçar parada."
            textSize = 16f
        }

        val btnAccessibility = Button(this).apply {
            text = "Abrir Acessibilidade"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val btnTestApp = Button(this).apply {
            text = "Testar na tela de info de app"
            setOnClickListener {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.parse("package:com.android.settings")
                }
                startActivity(intent)
            }
        }

        layout.addView(statusText)
        layout.addView(btnAccessibility)
        layout.addView(btnTestApp)
        setContentView(layout)
    }
}
