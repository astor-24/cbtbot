package com.crypax.cbtbot

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class CbtAccessibilityService : AccessibilityService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var lastQuestion: String = ""
    private var busy = false

    override fun onServiceConnected() {
        super.onServiceConnected()
        Prefs.init(this)
        val info = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                    AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                    AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS or
                    AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
            notificationTimeout = 300
        }
        serviceInfo = info
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (!Prefs.autoAnswer) return
        if (busy) return
        val root = rootInActiveWindow ?: return
        scope.launch { processScreen(root) }
    }

    private suspend fun processScreen(root: AccessibilityNodeInfo) {
        busy = true
        try {
            delay(Prefs.delayMs)
            val texts = collectTexts(root)
            if (texts.isEmpty()) return

            val question = buildQuestion(texts) ?: return
            if (question == lastQuestion) return
            lastQuestion = question

            val answer = AiEngine.answer(question) ?: return
            val letter = Regex("[A-E]").find(answer)?.value ?: return

            tryTapOption(root, letter)
        } finally {
            busy = false
        }
    }

    private fun collectTexts(root: AccessibilityNodeInfo): List<String> {
        val out = mutableListOf<String>()
        fun walk(n: AccessibilityNodeInfo?) {
            if (n == null) return
            val t = n.text?.toString()?.trim()
            if (!t.isNullOrEmpty() && t.length in 2..500) out.add(t)
            for (i in 0 until n.childCount) walk(n.getChild(i))
        }
        walk(root)
        return out.distinct()
    }

    private fun buildQuestion(texts: List<String>): String? {
        val body = texts.joinToString("\n")
        if (body.length < 20) return null
        val optCount = texts.count { Regex("^[A-E][\\.\\)\\s]").containsMatchIn(it) }
        if (optCount < 2) return null
        return "Soal ujian:\n$body\n\nPilih jawaban benar, balas satu huruf A/B/C/D/E."
    }

    private fun tryTapOption(root: AccessibilityNodeInfo, letter: String): Boolean {
        val regex = Regex("^$letter[\\.\\)\\s]", RegexOption.IGNORE_CASE)
        var found: AccessibilityNodeInfo? = null

        fun walk(n: AccessibilityNodeInfo?) {
            if (n == null || found != null) return
            val t = n.text?.toString()?.trim() ?: ""
            if (regex.containsMatchIn(t)) {
                found = n
                return
            }
            for (i in 0 until n.childCount) walk(n.getChild(i))
        }
        walk(root)

        var target = found
        while (target != null && !target.isClickable) target = target.parent
        return target?.performAction(AccessibilityNodeInfo.ACTION_CLICK) ?: false
    }

    override fun onInterrupt() {}
}
