package com.cometchat.uikit.compose.presentation.shared.layoutdirection

import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import com.cometchat.uikit.core.CometChatLayoutDirection
import com.cometchat.uikit.core.CometChatUIKit

/**
 * True inside any kit component's [CometChatDirectionRoot]. A nested kit component with no
 * setting of its own inherits the enclosing component's direction instead of the global one.
 */
internal val LocalCometChatComponentScope = staticCompositionLocalOf { false }

/**
 * The direction the enclosing kit component resolved, or `null` outside any kit component.
 * Compose `Dialog`, `Popup` and `ModalBottomSheet` compose their content in a new window and
 * provide their own [LocalLayoutDirection] from that window, so an overlay opened inside a
 * kit component re-applies this through [CometChatOverlayDirection].
 */
internal val LocalCometChatResolvedDirection = staticCompositionLocalOf<LayoutDirection?> { null }

/**
 * The resolution rule of ENG-41326, as a pure function so it can be table-tested:
 * the component's own setting → the nearest enclosing kit component → the global setting if
 * LTR/RTL → the app. [outer] is the direction already in the composition (the enclosing kit
 * component's when [enclosed], else the app's).
 */
internal fun resolveLayoutDirection(
    own: CometChatLayoutDirection?,
    enclosed: Boolean,
    global: CometChatLayoutDirection,
    outer: LayoutDirection
): LayoutDirection = when {
    own == CometChatLayoutDirection.LTR -> LayoutDirection.Ltr
    own == CometChatLayoutDirection.RTL -> LayoutDirection.Rtl
    enclosed -> outer
    global == CometChatLayoutDirection.LTR -> LayoutDirection.Ltr
    global == CometChatLayoutDirection.RTL -> LayoutDirection.Rtl
    else -> outer
}

/**
 * Root of every public kit composable: resolves the component's direction and provides it as
 * [LocalLayoutDirection], so everything inside mirrors with it (and `Dialog`, `Popup` and
 * `ModalBottomSheet` opened from inside copy it).
 *
 * The global value is read once, when the component enters the composition, which is what
 * makes [CometChatUIKit.setLayoutDirection] apply to components created afterwards without
 * re-laying out live ones.
 *
 * It also gives text without its own style (Text calls that fall back to [LocalTextStyle]) the
 * content direction, so every text reads in its own language's direction, like the kit's
 * typography does.
 *
 * @param layoutDirection the component's own setting; `null` or AUTO means inherit
 */
@Composable
internal fun CometChatDirectionRoot(
    layoutDirection: CometChatLayoutDirection?,
    content: @Composable () -> Unit
) {
    val global = remember { CometChatUIKit.getLayoutDirection() }
    val resolved = resolveLayoutDirection(
        own = layoutDirection,
        enclosed = LocalCometChatComponentScope.current,
        global = global,
        outer = LocalLayoutDirection.current
    )
    val textStyle = LocalTextStyle.current
    CompositionLocalProvider(
        LocalLayoutDirection provides resolved,
        LocalTextStyle provides
            if (textStyle.textDirection == TextDirection.Unspecified) textStyle.copy(textDirection = TextDirection.Content)
            else textStyle,
        LocalCometChatComponentScope provides true,
        LocalCometChatResolvedDirection provides resolved,
        content = content
    )
}

/**
 * The direction a base component (avatar, badge, date, receipts, list item, popup menu…) forces
 * when used on its own: the global setting if LTR/RTL, else `null` (keep [outer], the app's).
 * Inside a kit component it never forces anything; it follows that component.
 */
internal fun resolveBaseDirection(
    enclosed: Boolean,
    global: CometChatLayoutDirection
): LayoutDirection? = when {
    enclosed -> null
    global == CometChatLayoutDirection.LTR -> LayoutDirection.Ltr
    global == CometChatLayoutDirection.RTL -> LayoutDirection.Rtl
    else -> null
}

/**
 * Root of every public base composable, which has no direction setting of its own (RTL
 * developer-experience doc, D-RTL-2): inside a kit component it follows that component; on its
 * own it follows the global setting, and under AUTO the app. Overlays it opens
 * ([CometChatOverlayDirection]) take the same direction.
 *
 * The global value is read once, when the composable enters the composition, like
 * [CometChatDirectionRoot]. On its own it also gives unstyled text the content direction, as a
 * kit component's root does.
 */
@Composable
internal fun CometChatBaseDirection(content: @Composable () -> Unit) {
    val enclosed = LocalCometChatComponentScope.current
    if (enclosed) {
        content()
        return
    }
    val global = remember { CometChatUIKit.getLayoutDirection() }
    val resolved = resolveBaseDirection(enclosed = false, global = global) ?: LocalLayoutDirection.current
    val textStyle = LocalTextStyle.current
    CompositionLocalProvider(
        LocalLayoutDirection provides resolved,
        LocalTextStyle provides
            if (textStyle.textDirection == TextDirection.Unspecified) textStyle.copy(textDirection = TextDirection.Content)
            else textStyle,
        LocalCometChatResolvedDirection provides resolved,
        content = content
    )
}

/**
 * Wrap the content of a `Dialog`, `Popup` or `ModalBottomSheet` opened from inside a kit
 * component so it takes the opener's resolved direction rather than the new window's.
 * Outside any kit component it is a no-op.
 */
@Composable
internal fun CometChatOverlayDirection(content: @Composable () -> Unit) {
    val resolved = LocalCometChatResolvedDirection.current
    if (resolved == null) {
        content()
    } else {
        CompositionLocalProvider(LocalLayoutDirection provides resolved, content = content)
    }
}

/**
 * The kit's activities (image viewer, video viewer, call screens) take the opener's resolved
 * direction as an intent extra; without one they follow the global setting, and under AUTO
 * the app. Applied to the window's decor view, which the Compose root inherits as
 * [LocalLayoutDirection].
 */
internal object CometChatActivityDirection {

    public const val EXTRA_LAYOUT_DIRECTION: String = "cometchat_layout_direction"

    /** Call from `onCreate` after `super.onCreate`, before `setContent`. */
    public fun apply(activity: android.app.Activity) {
        val intent = activity.intent
        val direction = when {
            intent != null && intent.hasExtra(EXTRA_LAYOUT_DIRECTION) ->
                intent.getIntExtra(EXTRA_LAYOUT_DIRECTION, android.view.View.LAYOUT_DIRECTION_INHERIT)
            CometChatUIKit.getLayoutDirection() == CometChatLayoutDirection.LTR -> android.view.View.LAYOUT_DIRECTION_LTR
            CometChatUIKit.getLayoutDirection() == CometChatLayoutDirection.RTL -> android.view.View.LAYOUT_DIRECTION_RTL
            else -> return // AUTO and no extra: the app decides
        }
        activity.window.decorView.layoutDirection = direction
    }
}

/**
 * Audio and video players stay left-to-right in every language and under every kit direction
 * (ENG-41258, the storybook's `data-media-ltr`): play at the left, waveforms and seek bars
 * filling from the left. Wrap only the player row; the bubble or card around it keeps the
 * component's direction. Digits in durations still follow the locale.
 */
@Composable
internal fun CometChatMediaLtr(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr, content = content)
}

/**
 * Direction of [text]'s first strong character (its own language), or null when it has none
 * (digits, emoji). Blocks drawn around a paragraph, like a quote's stripe, follow this so they
 * sit at the start of the text rather than the start of the screen.
 */
internal fun textLayoutDirection(text: CharSequence): LayoutDirection? {
    for (codePoint in text.codePoints()) {
        when (Character.getDirectionality(codePoint)) {
            Character.DIRECTIONALITY_LEFT_TO_RIGHT -> return LayoutDirection.Ltr
            Character.DIRECTIONALITY_RIGHT_TO_LEFT,
            Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC -> return LayoutDirection.Rtl
        }
    }
    return null
}

/**
 * [TextAlign] that puts every line of [text] at the start of [layoutDirection], even when it
 * wraps. `TextAlign.Start` follows the paragraph's own direction (its first strong character),
 * so English that wraps in an RTL layout would hug the left; it needs `End` there. Use with
 * `wrapContentWidth(Alignment.Start)` for labels that sit at the layout's start whatever their
 * language (the box handles one line, this handles the wrapped lines).
 */
internal fun layoutStartTextAlign(text: CharSequence, layoutDirection: LayoutDirection): TextAlign {
    val own = textLayoutDirection(text) ?: return TextAlign.Start
    return if (own == layoutDirection) TextAlign.Start else TextAlign.End
}
