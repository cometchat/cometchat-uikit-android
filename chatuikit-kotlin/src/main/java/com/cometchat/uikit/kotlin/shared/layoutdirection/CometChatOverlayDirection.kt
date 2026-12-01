package com.cometchat.uikit.kotlin.shared.layoutdirection

import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.view.View
import android.widget.PopupWindow
import com.cometchat.uikit.core.CometChatLayoutDirection
import com.cometchat.uikit.core.CometChatUIKit

/**
 * Overlays and windows take the opener's resolved direction (ENG-41326). A dialog, sheet or
 * popup gets a window of its own, which would otherwise follow the app's configuration and
 * ignore the kit's setting on the component that opened it.
 */

/** Gives this dialog's window the resolved direction of [host], the view that opens it. Call before `show()`. */
internal fun Dialog.copyLayoutDirectionFrom(host: View) {
    window?.decorView?.layoutDirection = host.overlayDirection()
}

/** Gives this popup's content the resolved direction of [host], the view it is anchored to. Call before showing. */
internal fun PopupWindow.copyLayoutDirectionFrom(host: View) {
    contentView?.layoutDirection = host.overlayDirection()
}

/**
 * For a kit dialog built without a host (an app showing it on its own): its window takes the
 * global setting when that is LTR/RTL, as a base component on its own does. Call from the
 * constructor, so a later [copyLayoutDirectionFrom] still wins.
 */
internal fun Dialog.applyGlobalLayoutDirection() {
    val direction = globalForcedDirection() ?: return
    window?.decorView?.layoutDirection = direction
}

/**
 * The direction an overlay opened from this view takes: the view's own resolved direction when
 * it is, or sits inside, a kit component; from an app view, the global setting if LTR/RTL, else
 * the view's (the app's).
 */
private fun View.overlayDirection(): Int {
    if (this is CometChatDirectedView || CometChatLayoutDirectionResolver.hasEnclosingKitComponent(this)) {
        return layoutDirection
    }
    return globalForcedDirection() ?: layoutDirection
}

private fun globalForcedDirection(): Int? = when (CometChatUIKit.getLayoutDirection()) {
    CometChatLayoutDirection.LTR -> View.LAYOUT_DIRECTION_LTR
    CometChatLayoutDirection.RTL -> View.LAYOUT_DIRECTION_RTL
    else -> null
}

/**
 * The kit's activities (image viewer, video viewer, call screens) take the opener's resolved
 * direction as an intent extra; without one they follow the global setting, and under AUTO
 * the app.
 */
internal object CometChatActivityDirection {

    public const val EXTRA_LAYOUT_DIRECTION: String = "cometchat_layout_direction"

    /** Carries [host]'s resolved direction on [intent]. */
    public fun putInto(intent: Intent, host: View): Intent =
        intent.putExtra(EXTRA_LAYOUT_DIRECTION, host.layoutDirection)

    /** Call from `onCreate` after `super.onCreate`, before the content is set. */
    public fun apply(activity: Activity) {
        val intent = activity.intent
        val direction = when {
            intent != null && intent.hasExtra(EXTRA_LAYOUT_DIRECTION) ->
                intent.getIntExtra(EXTRA_LAYOUT_DIRECTION, View.LAYOUT_DIRECTION_INHERIT)
            CometChatUIKit.getLayoutDirection() == CometChatLayoutDirection.LTR -> View.LAYOUT_DIRECTION_LTR
            CometChatUIKit.getLayoutDirection() == CometChatLayoutDirection.RTL -> View.LAYOUT_DIRECTION_RTL
            else -> return // AUTO and no extra: the app decides
        }
        activity.window.decorView.layoutDirection = direction
    }
}
