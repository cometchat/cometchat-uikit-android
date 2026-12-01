package com.cometchat.uikit.compose.presentation.messagecomposer.ui

import androidx.compose.ui.text.style.TextDirection
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * ENG-58494 (QA RTL_029): while typing "1+2=3" in an RTL chat the composer showed "3=1+2". Text
 * with no letters now falls back to left to right, an empty field keeps the layout direction so
 * the cursor still starts on the right, and an explicit direction from the style is kept.
 */
class ComposerLetterlessTextLtrTest {

    @Test
    fun typedText_fallsBackToLeftToRight() {
        assertEquals(TextDirection.ContentOrLtr, composerInputTextDirection(TextDirection.Content, "1+2=3"))
        assertEquals(TextDirection.ContentOrLtr, composerInputTextDirection(TextDirection.Unspecified, "1+2=3"))
    }

    @Test
    fun emptyField_keepsTheLayoutDirection() {
        assertEquals(TextDirection.Content, composerInputTextDirection(TextDirection.Content, ""))
    }

    @Test
    fun explicitDirectionInTheStyle_isKept() {
        assertEquals(TextDirection.Rtl, composerInputTextDirection(TextDirection.Rtl, "1+2=3"))
        assertEquals(TextDirection.Ltr, composerInputTextDirection(TextDirection.Ltr, ""))
    }
}
