package com.thumbcurfew.app

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Watches which app is in front.
 *  - Instagram: covers the home feed (leaving the top bar and bottom tabs usable) and
 *    covers Reels, pressing Back once to leave them.
 *  - TikTok: covers the whole app with "Are you eating or working out?" and lets the
 *    user turn the TikTok blocker off or close TikTok.
 */
class BlockerService : AccessibilityService() {

    private enum class Screen { NONE, IG_FEED, IG_REELS, TIKTOK }

    private val handler = Handler(Looper.getMainLooper())
    private var windowManager: WindowManager? = null
    private var overlay: View? = null
    private var overlayScreen = Screen.NONE
    private var overlayRect: Rect? = null
    private var lastBackAt = 0L
    private var evaluatePending = false

    private val evaluateRunnable = Runnable {
        evaluatePending = false
        evaluate()
    }

    override fun onServiceConnected() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString() ?: return
        if (pkg == packageName) return
        val watched = pkg == INSTAGRAM || pkg in TIKTOK
        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> schedule(60)
            else -> if (watched) schedule(150)
        }
    }

    private fun schedule(delayMs: Long) {
        if (evaluatePending) return
        evaluatePending = true
        handler.postDelayed(evaluateRunnable, delayMs)
    }

    private fun evaluate() {
        val root = rootInActiveWindow ?: return
        val pkg = root.packageName?.toString()
        when {
            pkg == INSTAGRAM && Prefs.instagramOn(this) -> evaluateInstagram(root)
            pkg in TIKTOK && Prefs.tiktokOn(this) -> show(Screen.TIKTOK, null)
            else -> hide()
        }
    }

    // ---------------------------------------------------------------- Instagram

    private fun evaluateInstagram(root: AccessibilityNodeInfo) {
        val screen = screenBounds()
        val tabTop = IG_TAB_IDS.mapNotNull { visibleBounds(root, it) }
            .map { it.top }
            .filter { it > screen.height() / 2 }
            .minOrNull() ?: screen.bottom

        if (IG_REELS_IDS.any { visibleBounds(root, it) != null }) {
            show(Screen.IG_REELS, Rect(0, 0, screen.width(), tabTop))
            val now = SystemClock.uptimeMillis()
            if (now - lastBackAt > BACK_COOLDOWN_MS) {
                lastBackAt = now
                performGlobalAction(GLOBAL_ACTION_BACK)
            }
            return
        }

        val header = visibleBounds(root, "main_feed_action_bar")
        val onHomeTab = isSelected(root, "feed_tab") &&
            IG_NOT_FEED_IDS.none { visibleBounds(root, it) != null }
        if (header != null || onHomeTab) {
            val top = header?.bottom ?: 0
            show(Screen.IG_FEED, Rect(0, top, screen.width(), tabTop))
            return
        }
        hide()
    }

    private fun nodes(root: AccessibilityNodeInfo, id: String): List<AccessibilityNodeInfo> =
        try {
            root.findAccessibilityNodeInfosByViewId("$INSTAGRAM:id/$id")
        } catch (e: RuntimeException) {
            emptyList()
        }

    private fun visibleBounds(root: AccessibilityNodeInfo, id: String): Rect? {
        for (node in nodes(root, id)) {
            if (!node.isVisibleToUser) continue
            val r = Rect()
            node.getBoundsInScreen(r)
            if (!r.isEmpty) return r
        }
        return null
    }

    private fun isSelected(root: AccessibilityNodeInfo, id: String): Boolean =
        nodes(root, id).any { it.isVisibleToUser && selectedWithin(it, 2) }

    private fun selectedWithin(node: AccessibilityNodeInfo, depth: Int): Boolean {
        if (node.isSelected) return true
        if (depth == 0) return false
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            if (selectedWithin(child, depth - 1)) return true
        }
        return false
    }

    // ---------------------------------------------------------------- Overlay

    private fun show(screen: Screen, rect: Rect?) {
        val wm = windowManager ?: return
        if (overlay != null && overlayScreen == screen) {
            if (rect != null && rect != overlayRect) {
                overlayRect = rect
                try {
                    wm.updateViewLayout(overlay, layoutParams(rect))
                } catch (_: RuntimeException) {
                }
            }
            return
        }
        hide()
        val view = when (screen) {
            Screen.IG_FEED -> OverlayViews.message(
                this, R.string.overlay_feed_title, R.string.overlay_feed_body,
                R.string.overlay_leave_instagram
            ) { goHome() }
            Screen.IG_REELS -> OverlayViews.message(
                this, R.string.overlay_reels_title, R.string.overlay_reels_body,
                R.string.overlay_back
            ) { performGlobalAction(GLOBAL_ACTION_BACK) }
            Screen.TIKTOK -> OverlayViews.tiktokQuestion(
                this,
                onYes = {
                    Prefs.setTiktok(this, false)
                    hide()
                },
                onNo = { goHome() }
            )
            Screen.NONE -> return
        }
        try {
            wm.addView(view, layoutParams(rect))
            overlay = view
            overlayScreen = screen
            overlayRect = rect
        } catch (_: RuntimeException) {
            overlay = null
            overlayScreen = Screen.NONE
        }
    }

    private fun hide() {
        val view = overlay ?: return
        overlay = null
        overlayScreen = Screen.NONE
        overlayRect = null
        try {
            windowManager?.removeViewImmediate(view)
        } catch (_: RuntimeException) {
        }
    }

    private fun goHome() {
        hide()
        performGlobalAction(GLOBAL_ACTION_HOME)
    }

    private fun layoutParams(rect: Rect?): WindowManager.LayoutParams {
        val full = rect == null
        return WindowManager.LayoutParams(
            if (full) WindowManager.LayoutParams.MATCH_PARENT else rect!!.width(),
            if (full) WindowManager.LayoutParams.MATCH_PARENT else rect!!.height(),
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = rect?.left ?: 0
            y = rect?.top ?: 0
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun screenBounds(): Rect {
        val wm = windowManager ?: return Rect(0, 0, 1080, 2400)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            wm.currentWindowMetrics.bounds
        } else {
            val size = android.graphics.Point()
            wm.defaultDisplay.getRealSize(size)
            Rect(0, 0, size.x, size.y)
        }
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        hide()
        super.onDestroy()
    }

    companion object {
        const val INSTAGRAM = "com.instagram.android"
        val TIKTOK = setOf(
            "com.zhiliaoapp.musically",
            "com.ss.android.ugc.trill",
            "com.zhiliaoapp.musically.go"
        )
        private const val BACK_COOLDOWN_MS = 1500L

        /** Views that exist only while a Reel is playing full screen. */
        private val IG_REELS_IDS = listOf(
            "clips_viewer_view_pager", "clips_view_pager", "root_clips_layout"
        )

        /** Bottom navigation tabs; the cover stops above them. */
        private val IG_TAB_IDS = listOf(
            "tab_bar", "feed_tab", "clips_tab", "search_tab", "direct_tab", "profile_tab"
        )

        /** Screens that can sit on top of the Home tab but aren't the feed (DMs, sub-pages). */
        private val IG_NOT_FEED_IDS = listOf(
            "action_bar_button_back", "direct_inbox_action_bar", "direct_thread_header",
            "message_composer_bar", "story_viewer_container", "reel_viewer_root"
        )
    }
}
