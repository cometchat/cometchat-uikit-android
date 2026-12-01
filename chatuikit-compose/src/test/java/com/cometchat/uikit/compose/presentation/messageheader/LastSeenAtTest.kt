package com.cometchat.uikit.compose.presentation.messageheader

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.compose.presentation.messageheader.ui.formatLastSeen
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.util.Locale

/**
 * Last seen older than a day joins the date and time with a translated "at"
 * (the storybook reads "الساعة" in Arabic), never an English literal in the pattern.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class LastSeenAtTest {

    private val originalLocale = Locale.getDefault()
    private val threeDaysAgo = System.currentTimeMillis() - 3L * 24 * 60 * 60 * 1000

    @After
    fun restoreLocale() {
        Locale.setDefault(originalLocale)
    }

    @Test
    fun english_keepsAt() {
        Locale.setDefault(Locale.US)
        val text = formatLastSeen(ApplicationProvider.getApplicationContext(), threeDaysAgo)
        assertTrue(text, text.contains(" at "))
    }

    @Test
    @Config(qualifiers = "ar")
    fun arabic_usesTheTranslatedAt_andArabicDigits() {
        Locale.setDefault(Locale.forLanguageTag("ar-EG"))
        val text = formatLastSeen(ApplicationProvider.getApplicationContext(), threeDaysAgo)
        assertTrue(text, text.contains("الساعة"))
        assertFalse(text, text.contains(" at "))
        assertTrue(text, text.any { it in '٠'..'٩' })
    }
}
