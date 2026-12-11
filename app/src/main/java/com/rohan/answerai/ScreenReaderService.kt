package com.rohan.answerai

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Accessibility Service — bubble ko screen ka text dene ke liye.
 * Sirf text wale nodes padhta hai. Password field (isPassword) kabhi nahi padhta.
 * User ko Settings > Accessibility me khud ON karna padta hai, app zabardasti ON nahi kar sakti.
 */
class ScreenReaderService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val root = rootInActiveWindow ?: return
        // Selected text pehle, nahi to screen ka visible text
        BubbleStore.lastSelectedText = findSelectedText(root)
        BubbleStore.lastScreenText = collectText(root, StringBuilder(), 0)
    }

    private fun findSelectedText(node: AccessibilityNodeInfo?): String? {
        if (node == null) return null
        // EditText / selectable node me selection ho to wahi lo
        if (node.text != null && node.isSelected) return node.text.toString()
        for (i in 0 until node.childCount) {
            findSelectedText(node.getChild(i))?.let { return it }
        }
        return null
    }

    private fun collectText(node: AccessibilityNodeInfo?, out: StringBuilder, depth: Int): String {
        if (node == null || depth > 12) return out.toString()
        if (node.isPassword) return out.toString() // password kabhi nahi
        node.text?.let {
            val t = it.toString().trim()
            if (t.length > 1 && out.length < 4000) out.append(t).append("\n")
        }
        for (i in 0 until node.childCount) collectText(node.getChild(i), out, depth + 1)
        return out.toString()
    }

    override fun onInterrupt() {}
}
