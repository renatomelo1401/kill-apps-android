package com.renato.matador

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class AppKillerService : AccessibilityService() {

    private var lastClickTime = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val now = System.currentTimeMillis()
        if (now - lastClickTime < 700L) return

        val root = rootInActiveWindow ?: return
        if (clickForceStopIfPresent(root)) {
            lastClickTime = now
        }
    }

    override fun onInterrupt() = Unit

    private fun clickForceStopIfPresent(node: AccessibilityNodeInfo): Boolean {
        val labels = listOf("Forçar parada", "Force stop", "Forçar interrupção", "OK")
        for (label in labels) {
            val matches = node.findAccessibilityNodeInfosByText(label) ?: continue
            for (target in matches) {
                val text = target.text?.toString()?.trim()
                if (label == "OK" && !text.equals("OK", ignoreCase = true)) continue
                if (target.isEnabled) {
                    val clickableNode = findClickableParent(target) ?: target
                    if (clickableNode.isClickable) {
                        clickableNode.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                        return true
                    }
                }
            }
        }
        for (i in 0 until node.childCount) {
            val child: AccessibilityNodeInfo? = node.getChild(i)
            if (child != null && clickForceStopIfPresent(child)) {
                return true
            }
        }
        return false
    }

    private fun findClickableParent(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
        var current = node
        while (current != null) {
            if (current.isClickable) return current
            current = current.parent
        }
        return null
    }
}
