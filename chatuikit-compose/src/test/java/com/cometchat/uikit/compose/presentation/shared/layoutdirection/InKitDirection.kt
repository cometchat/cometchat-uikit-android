package com.cometchat.uikit.compose.presentation.shared.layoutdirection

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.cometchat.uikit.core.CometChatLayoutDirection

/**
 * Lays [content] out in [direction], the way a kit component around it would. Base components
 * (list items, popup menus) have no direction setting of their own; they follow their parent.
 */
@Composable
internal fun InKitDirection(direction: CometChatLayoutDirection?, content: @Composable () -> Unit) {
    val resolved = when (direction) {
        CometChatLayoutDirection.LTR -> LayoutDirection.Ltr
        CometChatLayoutDirection.RTL -> LayoutDirection.Rtl
        else -> LocalLayoutDirection.current
    }
    CompositionLocalProvider(LocalLayoutDirection provides resolved, content = content)
}
