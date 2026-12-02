package com.renato.matador

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class AppKillerService : AccessibilityService() {

    companion object {
        @Volatile
        var instance: AppKillerService? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val root = rootInActiveWindow ?: return
        clickForceStopIfPresent(root)
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        super.onDestroy()
        if (instance === this) {
            instance = null
        }
    }

    private fun clickForceStopIfPresent(node: AccessibilityNodeInfo) {
        val labels = listOf("Forçar parada", "Force stop", "Forçar interrupção")
        for (label in labels) {
            val matches = node.findAccessibilityNodeInfosByText(label)
            for (target in matches) {
                if (target.isEnabled) {
                    val clickableNode = findClickableParent(target) ?: target
                    if (clickableNode.isClickable) {
                        clickableNode.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                        return
                    }
                }
            }
        }
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { clickForceStopIfPresent(it) }
        }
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
