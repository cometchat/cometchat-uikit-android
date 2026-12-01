package com.cometchat.uikit.compose.presentation.shared.snackbar

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.ContextThemeWrapper
import android.view.View
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.delay

/**
 * Short messages from a kit composable (what the kit used to show with `Toast.makeText`), drawn
 * in Compose at the bottom of the window in the composable's resolved layout direction (RTL
 * developer-experience doc §1: toasts a component opens use its direction; a system toast can't).
 * Drawn in Compose rather than as a Material snackbar because a View only mirrors when the app
 * declares `supportsRtl`, which Compose apps don't need.
 *
 * Get one with [kitSnackbarHost], which also draws it.
 */
internal class KitSnackbar {

    internal class Message(val text: String, val long: Boolean)

    internal var message: Message? by mutableStateOf(null)

    /**
     * @param message Text to show; nothing is shown when it is null or blank. Replaces a message
     *   already on screen.
     * @param long `true` for the longer duration (was `Toast.LENGTH_LONG`).
     */
    fun show(message: CharSequence?, long: Boolean = false) {
        if (message.isNullOrBlank()) return
        this.message = Message(message.toString(), long)
    }
}

/**
 * Draws this composable's [KitSnackbar] and returns it. [bar] draws the message (tests swap it). Call once near the root of a kit
 * composable, inside its direction root, so the bar takes the composable's direction.
 */
@Composable
internal fun kitSnackbarHost(
    bar: @Composable (String) -> Unit = { KitSnackbarBar(it) }
): KitSnackbar {
    val snackbar = remember { KitSnackbar() }
    val shown = snackbar.message ?: return snackbar
    val direction = LocalLayoutDirection.current
    val bottomMargin = with(LocalDensity.current) { 32.dp.roundToPx() }
    LaunchedEffect(shown) {
        delay(if (shown.long) 3500L else 2000L)
        if (snackbar.message === shown) snackbar.message = null
    }
    Popup(
        popupPositionProvider = remember(bottomMargin) { WindowBottomCenter(bottomMargin) },
        properties = PopupProperties(focusable = false)
    ) {
        // A popup gets a window of its own; keep the composable's direction.
        CompositionLocalProvider(LocalLayoutDirection provides direction) {
            // The popup can't take focus, so a live region is what makes TalkBack read the
            // message out, as it did the toast (Material3's SnackbarHost does the same).
            Box(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
                bar(shown.text)
            }
        }
    }
    return snackbar
}

/** The bar itself: the theme's inverse colours, like a toast. */
@Composable
private fun KitSnackbarBar(text: String) {
    Text(
        text = text,
        style = CometChatTheme.typography.caption1Medium,
        color = CometChatTheme.colorScheme.backgroundColor1,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .widthIn(max = 480.dp)
            .background(CometChatTheme.colorScheme.textColorPrimary, RoundedCornerShape(8.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    )
}

/** Places the bar centred near the bottom of the window, where a toast or snackbar would be. */
private class WindowBottomCenter(private val bottomMargin: Int) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize
    ): IntOffset = IntOffset(
        (windowSize.width - popupContentSize.width) / 2,
        windowSize.height - popupContentSize.height - bottomMargin
    )
}

/**
 * Shows a short message from one of the kit's own activities (image viewer, video viewer) in a
 * snackbar in the direction its window took from the screen that opened it, or in [direction]
 * when the caller knows the kit's own. Falls back to a toast when the activity has no content view
 * yet.
 */
internal fun Activity.showKitSnackbar(message: CharSequence, direction: LayoutDirection? = null) {
    val content: View? = findViewById(android.R.id.content)
    val shown = content != null && content.isAttachedToWindow && runCatching {
        Snackbar.make(
            // Snackbar needs an AppCompat theme; a Compose host may not use one.
            ContextThemeWrapper(this, com.google.android.material.R.style.Theme_Material3_DayNight_NoActionBar),
            content,
            message,
            Snackbar.LENGTH_SHORT
        ).apply {
            view.layoutDirection = when (direction) {
                LayoutDirection.Rtl -> View.LAYOUT_DIRECTION_RTL
                LayoutDirection.Ltr -> View.LAYOUT_DIRECTION_LTR
                null -> window.decorView.layoutDirection
            }
        }.show()
    }.isSuccess
    if (!shown) Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

/**
 * [Activity.showKitSnackbar] for kit code that only holds a context (download helpers): the
 * snackbar goes on the activity behind [this], a toast when there is none.
 */
internal fun Context.showKitSnackbar(message: CharSequence, direction: LayoutDirection? = null) {
    val activity = findActivity()
    if (activity != null) {
        activity.showKitSnackbar(message, direction)
    } else {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
