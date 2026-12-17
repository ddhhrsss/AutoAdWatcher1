package com.example.autoadwatcher

import android.accessibilityservice.AccessibilityService
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Notification
import android.content.Context
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class AdWatcherService : AccessibilityService() {

    private val prefs by lazy {
        getSharedPreferences("watcher", Context.MODE_PRIVATE)
    }

    private var lastClose = 0L
    private var lastAlert = 0L

    private val completion = listOf(
        "reward granted",
        "reward earned",
        "thanks for watching",
        "ad completed",
        "video completed",
        "reward received"
    )

    private val closeLabels = setOf(
        "close ad", "close", "dismiss", "done", "x", "×"
    )

    override fun onServiceConnected() {
        val channel = NotificationChannel(
            "watcher",
            "Ad Watcher",
            NotificationManager.IMPORTANCE_DEFAULT
        )

        getSystemService(
            NotificationManager::class.java
        ).createNotificationChannel(channel)
    }

    override fun onAccessibilityEvent(
        event: AccessibilityEvent?
    ) {
        if (!prefs.getBoolean("enabled", false)) return

        val pkg = event?.packageName?.toString() ?: return

        val selected = prefs.getStringSet(
            "selected_apps", emptySet()
        ) ?: emptySet()

        if (pkg !in selected) return

        val root = rootInActiveWindow ?: return

        try {
            if (root.packageName?.toString() != pkg) return

            val text = collectText(root).lowercase()
            val now = SystemClock.elapsedRealtime()

            val opportunity = listOf(
                "watch an ad",
                "watch ad",
                "watch a video",
                "watch video",
                "rewarded video"
            ).any { text.contains(it) }

            if (opportunity && now - lastAlert > 30000) {
                lastAlert = now
                alert("Rewarded ad opportunity detected")
            }

            if (completion.any { text.contains(it) }) {
                if (now - lastClose > 5000) {
                    if (closeCompletedAd(root)) {
                        lastClose = now
                        alert("Completed ad close requested")
                    }
                }
            }
        } finally {
            root.recycle()
        }
    }

    private fun collectText(
        node: AccessibilityNodeInfo
    ): String {
        if (!node.isVisibleToUser) return ""

        val result = StringBuilder()

        result.append(node.text ?: "")
        result.append(" ")
        result.append(node.contentDescription ?: "")

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            try {
                result.append(" ")
                result.append(collectText(child))
            } finally {
                child.recycle()
            }
        }

        return result.toString()
    }

    private fun closeCompletedAd(
        node: AccessibilityNodeInfo
    ): Boolean {
        if (!prefs.getBoolean("enabled", false)) return false

        val label = node.text?.toString()
            ?.trim()?.lowercase() ?: ""

        val description = node.contentDescription
            ?.toString()?.trim()?.lowercase() ?: ""

        if ((label in closeLabels ||
            description in closeLabels) &&
            node.isVisibleToUser &&
            node.isEnabled &&
            node.isClickable
        ) {
            return node.performAction(
                AccessibilityNodeInfo.ACTION_CLICK
            )
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue

            val clicked = try {
                closeCompletedAd(child)
            } finally {
                child.recycle()
            }

            if (clicked) return true
        }

        return false
    }

    private fun alert(message: String) {
        val notification = Notification.Builder(
            this, "watcher"
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Auto Ad Watcher")
            .setContentText(message)
            .setAutoCancel(true)
            .build()

        getSystemService(
            NotificationManager::class.java
        ).notify(1, notification)
    }

    override fun onInterrupt() {}
}
