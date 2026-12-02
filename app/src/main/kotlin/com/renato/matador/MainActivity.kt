package com.renato.matador

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }

        val btnPermissao = Button(this).apply {
            text = "1. Ativar Acessibilidade"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val btnMatar = Button(this).apply {
            text = "2. Fechar Todos os Apps"
            setOnClickListener {
                iniciarLimpeza()
            }
        }

        layout.addView(btnPermissao)
        layout.addView(btnMatar)
        setContentView(layout)
    }

    private fun iniciarLimpeza() {
        val pm = packageManager
        val instalados = pm.getInstalledApplications(0)
        val fila = mutableListOf<String>()

        for (app in instalados) {
            val ehSistema = (app.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            if (!ehSistema && app.packageName != packageName) {
                fila.add(app.packageName)
            }
        }

        if (fila.isEmpty()) {
            Toast.makeText(this, "Nenhum app de usuário encontrado.", Toast.LENGTH_SHORT).show()
            return
        }

        AppKillerService.filaDeApps.clear()
        AppKillerService.filaDeApps.addAll(fila)
        AppKillerService.rodando = true

        abrirProximoApp()
    }

    private fun abrirProximoApp() {
        val proximo = AppKillerService.filaDeApps.removeFirstOrNull() ?: return
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:$proximo")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivity(intent)
    }
}
