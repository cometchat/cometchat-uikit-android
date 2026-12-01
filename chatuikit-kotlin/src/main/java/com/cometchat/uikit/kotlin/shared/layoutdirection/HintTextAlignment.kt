package com.cometchat.uikit.kotlin.shared.layoutdirection

import android.view.View
import android.widget.EditText

/**
 * An empty field aligns its hint to the field's start, so an English hint in an RTL screen sits
 * on the right next to the field's leading icon, as in the Compose kit and the storybook. The
 * hint keeps its own reading order ("Type your message..." with the dots at its end). Once
 * there is text the field goes back to gravity alignment, so each typed line still follows its
 * own language.
 *
 * Call once when the field is set up and again whenever its text changes.
 */
internal fun EditText.applyHintTextAlignment() {
    textAlignment = if (text.isNullOrEmpty()) View.TEXT_ALIGNMENT_VIEW_START else View.TEXT_ALIGNMENT_GRAVITY
}
