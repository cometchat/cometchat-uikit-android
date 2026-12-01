package com.cometchat.uikit.kotlin.presentation.shared.snackbar

import android.view.View
import android.widget.Toast
import com.cometchat.uikit.kotlin.theme.cometchatThemedContext
import com.google.android.material.snackbar.Snackbar

/**
 * Shows a short message from a kit component in a snackbar that takes the component's resolved
 * layout direction (RTL developer-experience doc §1: toasts a component opens use its direction;
 * a system toast can't). Use it wherever the kit used `Toast.makeText`.
 *
 * Falls back to a toast when the component isn't in a window yet, since a snackbar needs one.
 *
 * @param message Text to show; nothing is shown when it is null or blank.
 * @param long `true` for the longer duration (was `Toast.LENGTH_LONG`).
 * @param aboveThis Pin the bar just above this view (for the composer) instead of the window bottom.
 */
internal fun View.showKitSnackbar(message: CharSequence?, long: Boolean = false, aboveThis: Boolean = false) {
    if (message.isNullOrBlank()) return
    val shown = isAttachedToWindow && runCatching {
        Snackbar.make(
            cometchatThemedContext(context),
            this,
            message,
            if (long) Snackbar.LENGTH_LONG else Snackbar.LENGTH_SHORT
        ).apply {
            view.layoutDirection = this@showKitSnackbar.layoutDirection
            if (aboveThis) anchorView = this@showKitSnackbar
        }.show()
    }.isSuccess
    if (!shown) Toast.makeText(context, message, if (long) Toast.LENGTH_LONG else Toast.LENGTH_SHORT).show()
}
