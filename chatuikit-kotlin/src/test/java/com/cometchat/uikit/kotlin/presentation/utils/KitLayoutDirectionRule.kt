package com.cometchat.uikit.kotlin.presentation.utils

import com.cometchat.uikit.core.CometChatLayoutDirection
import com.cometchat.uikit.core.CometChatUIKit
import org.junit.rules.ExternalResource

/**
 * Drives a screenshot test's right-to-left variant through the kit's own direction setting
 * (ENG-41259), so the baseline pins the path a host app actually uses:
 * `CometChatUIKit.setLayoutDirection(RTL)` → [CometChatLayoutDirectionDelegate] on the
 * component's root. The app itself stays left-to-right, in an English locale, which is the
 * "kit RTL inside an LTR app" case of ENG-41326.
 *
 * Call [set] **before the component is constructed**: the delegate captures the global
 * setting in its constructor, so a value set after `CometChatConversations(activity)` is
 * ignored, and the baseline silently comes out left-to-right. The rule resets the global to
 * [CometChatLayoutDirection.AUTO] after every test, so one RTL variant cannot leak into the
 * class's other baselines.
 *
 * This replaces the September harness that set `container.layoutDirection` directly, which
 * mirrored the view tree but bypassed the kit — a resolver regression would never have
 * failed those baselines. [RtlLayoutDirectionHarnessTest] still documents why the `ldrtl`
 * qualifier cannot be used instead.
 */
class KitLayoutDirectionRule : ExternalResource() {

    /** Sets the kit-wide direction for the component about to be created: RTL, or AUTO (follow the app). */
    fun set(rtl: Boolean) {
        CometChatUIKit.setLayoutDirection(
            if (rtl) CometChatLayoutDirection.RTL else CometChatLayoutDirection.AUTO
        )
    }

    override fun after() {
        CometChatUIKit.setLayoutDirection(CometChatLayoutDirection.AUTO)
    }
}
