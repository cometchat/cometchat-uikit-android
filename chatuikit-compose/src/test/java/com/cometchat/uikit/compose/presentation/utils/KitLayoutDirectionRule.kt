package com.cometchat.uikit.compose.presentation.utils

import com.cometchat.uikit.core.CometChatLayoutDirection
import com.cometchat.uikit.core.CometChatUIKit
import org.junit.rules.ExternalResource

/**
 * Drives a screenshot test's right-to-left variant through the kit's own direction setting
 * (ENG-41259), so the baseline pins the path a host app actually uses:
 * `CometChatUIKit.setLayoutDirection(RTL)` → `CometChatDirectionRoot` at the composable's
 * root. The app's own `LocalLayoutDirection` stays left-to-right, in an English locale, which
 * is the "kit RTL inside an LTR app" case of ENG-41326.
 *
 * Call [set] **before `setContent`**: the root reads the global once, when the component
 * enters the composition, so a value set afterwards is ignored and the baseline silently
 * comes out left-to-right. The rule resets the global to [CometChatLayoutDirection.AUTO]
 * after every test, so one RTL variant cannot leak into the class's other baselines.
 *
 * This replaces the earlier harness that wrapped the content in
 * `LocalLayoutDirection provides Rtl`, which mirrored the tree but bypassed the kit — a
 * resolver regression would never have failed those baselines.
 */
class KitLayoutDirectionRule : ExternalResource() {

    /** Sets the kit-wide direction for the component about to be composed: RTL, or AUTO (follow the app). */
    fun set(rtl: Boolean) {
        CometChatUIKit.setLayoutDirection(
            if (rtl) CometChatLayoutDirection.RTL else CometChatLayoutDirection.AUTO
        )
    }

    override fun after() {
        CometChatUIKit.setLayoutDirection(CometChatLayoutDirection.AUTO)
    }
}
