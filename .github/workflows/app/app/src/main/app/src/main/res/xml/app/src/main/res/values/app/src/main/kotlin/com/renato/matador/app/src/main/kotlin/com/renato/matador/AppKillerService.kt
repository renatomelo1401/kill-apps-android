package com.renato.matador

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class AppKillerService : AccessibilityService() {

    companion object {
        val filaDeApps = ArrayDeque<String>()
        var rodando = false
    }

    private val handler = Handler(Looper.getMainLooper())
    private var aguardandoConfirmacao = false

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!rodando) return
        val root = rootInActiveWindow ?: return

        if (!aguardandoConfirmacao) {
            val botaoForcar = encontrarBotao(root, listOf("Forçar parada", "Force stop", "FORÇAR PARADA", "FORCE STOP"))
            if (botaoForcar != null) {
                if (botaoForcar.isEnabled) {
                    aguardandoConfirmacao = true
                    clicar(botaoForcar)
                } else {
                    avancarFila()
                }
            }
        } else {
            val botaoOk = encontrarBotao(root, listOf("OK", "Forçar parada", "Force stop", "FORÇAR PARADA"))
            if (botaoOk != null && botaoOk.isEnabled) {
                clicar(botaoOk)
                aguardandoConfirmacao = false
                handler.postDelayed({ avancarFila() }, 400)
            }
        }
    }

    private fun encontrarBotao(root: AccessibilityNodeInfo, textos: List<String>): AccessibilityNodeInfo? {
        for (texto in textos) {
            val nodes = root.findAccessibilityNodeInfosByText(texto)
            for (node in nodes) {
                if (node.isClickable) return node
                var parent = node.parent
                while (parent != null) {
                    if (parent.isClickable) return parent
                    parent = parent.parent
                }
            }
        }
        return null
    }

    private fun clicar(node: AccessibilityNodeInfo) {
        node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    private fun avancarFila() {
        aguardandoConfirmacao = false
        val proximo = filaDeApps.removeFirstOrNull()
        if (proximo != null) {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$proximo")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            startActivity(intent)
        } else {
            rodando = false
            performGlobalAction(GLOBAL_ACTION_BACK)
        }
    }

    override fun onInterrupt() {
        rodando = false
    }
}
