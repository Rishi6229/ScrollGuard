package com.example.scrollguard

import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.PixelFormat
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent

class ScrollGuardAccessibilityService : AccessibilityService() {

    companion object {
        private const val TAG = "ScrollGuard"

        // TODO: hardcode a couple of real package names to test against, e.g.
        // Instagram = "com.instagram.android", YouTube = "com.google.android.youtube".
        // (Phase 2 replaces this with a user-configurable list — don't build that UI yet.)
        private val GUARDED_PACKAGES = setOf<String>(
            // TODO
            "com.android.chrome",
            "com.android.settings"
        )
    }

    // TODO: a place to remember the overlay so we don't add a second one on top of an
    // existing one, and so we have something to hand to removeView() later. What type
    // should this be? (Hint: think about what addView()/removeView() actually take.)
    private var overlayView: View? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        // TODO: log that the service connected (Log.d(TAG, ...)) so you have a way to
        Log.d(TAG , "the application is live");
        // confirm from Logcat that Android actually started your service after you
        // enable it in Settings — this is your first checkpoint, before anything else works.
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // TODO:
        // 1. Bail out early if `event` is null or if event.eventType is not
        if(event == null){
            return
        }

        //    AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED (we only subscribed to this
        //    type in the XML config, but it's good practice not to assume).
        // 2. Read the foreground package name off the event.
        if(GUARDED_PACKAGES.contains(event.packageName)){
            Log.d(TAG, "Restricted application detected: ${event.packageName}")
            // TODO: call showOverlay() here now that it exists below.
        }
        // 3. Check whether it's in GUARDED_PACKAGES.
        // 4. If it matches, Log.d(TAG, ...) something you can spot in Logcat —
        //    that's the checkpoint for this step. No overlay yet, no time tracking yet.
    }

    override fun onInterrupt() {
        // Intentionally empty: we're not providing accessibility feedback that
        // could be interrupted (that's what this callback is for — e.g. a screen
        // reader mid-speech). Required override since it's abstract on the base class.
    }

    private fun showOverlay() {
        // TODO:
        // 1. Bail out early if `overlayView != null` — we don't want to stack a second
        //    overlay on top of one that's already showing.
        // 2. Get the WindowManager system service: getSystemService(WINDOW_SERVICE) as WindowManager
        //    (this works from a Service context, unlike from a plain object — Service
        //    extends Context, which is what makes getSystemService available at all).
        // 3. Build a WindowManager.LayoutParams. Things to set and think about *why*:
        //      - width/height: MATCH_PARENT for both (full screen).
        //      - type: WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY — the type
        //        that requires SYSTEM_ALERT_WINDOW and lets a view float above other apps.
        //      - flags: at minimum you want this window focusable (so it can intercept
        //        the back button — see step 5) and NOT to dim/resize what's behind it.
        //        Look at WindowManager.LayoutParams.FLAG_* constants and figure out which
        //        combination gets you "focusable, full-screen, opaque."
        //      - format: PixelFormat.OPAQUE is fine since this will be a solid color.
        // 4. Create the actual View. For this checkpoint, keep it dumb: a plain `View`
        //    (not even a layout) with setBackgroundColor(Color.RED) is enough to prove
        //    the mechanism works. Don't build the breathing exercise UI yet.
        // 5. Consume the back button so it can't dismiss the overlay: the View class has
        //    a way to intercept key events before they're dispatched further — look at
        //    `setOnKeyListener` and check for KeyEvent.KEYCODE_BACK, returning true to
        //    mean "handled, don't propagate."
        // 6. windowManager.addView(view, params), then store the view in `overlayView`.
        //
        // Known limitation, not a bug: this can block the back button but Android will
        // never let any app block the Home button/gesture — that's intentional OS design.
    }

    private fun hideOverlay() {
        // TODO:
        // 1. Bail out early if `overlayView == null` — nothing to remove.
        // 2. Get the WindowManager the same way as in showOverlay().
        // 3. windowManager.removeView(overlayView), then set `overlayView = null`.
        //
        // You won't have a caller for this yet in Phase 1 — that's expected. The grace
        // window / auto-dismiss-after-N-seconds logic that calls this comes later. For
        // now it's fine for this to exist unused, just so the mechanism exists to test
        // manually (e.g. temporarily call it from a debug trigger) if you want to confirm
        // removal works too.
    }
}
