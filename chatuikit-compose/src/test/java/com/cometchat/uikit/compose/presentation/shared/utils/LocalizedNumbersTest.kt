package com.cometchat.uikit.compose.presentation.shared.utils

import com.cometchat.uikit.compose.presentation.messagelist.ui.formatDateSeparator
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import com.cometchat.uikit.core.resources.localise.CometChatLocalize
import org.robolectric.annotation.Config
import java.util.Locale

/**
 * Storybook digits rule (digits.ts): counts, durations and dates use the language's own digits,
 * and the date chip carries no English punctuation.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class LocalizedNumbersTest {

    /** A context in a full language tag, e.g. Arabic (UAE), whose region normally uses Latin digits. */
    private fun inTag(tag: String): Context {
        val app = ApplicationProvider.getApplicationContext<Context>()
        val config = android.content.res.Configuration(app.resources.configuration).apply { setLocale(Locale.forLanguageTag(tag)) }
        return app.createConfigurationContext(config)
    }

    private fun inLanguage(language: String): Context =
        CometChatLocalize.createLocalizedContext(ApplicationProvider.getApplicationContext(), language)

    private lateinit var saved: Locale

    @Before
    fun save() { saved = Locale.getDefault() }

    @After
    fun restore() = Locale.setDefault(saved)

    @Test
    fun countsUseArabicIndicDigitsInArabic_evenWhenTheDefaultIsEnglish() {
        Locale.setDefault(Locale.US)
        assertEquals("١٢", 12.toLocalizedString(inLanguage("ar")))
    }

    @Test
    fun countsUseLatinDigitsInEnglish_evenWhenTheDefaultIsArabic() {
        Locale.setDefault(Locale("ar"))
        assertEquals("12", 12.toLocalizedString(inLanguage("en")))
    }

    @Test
    fun arabicAlwaysGetsArabicIndicDigits_evenWhereTheRegionUsesLatin() {
        // Hritika, 19 Nov: each language's own 0–9, whatever the device's number setting
        assertEquals("١٢", 12.toLocalizedString(inTag("ar-AE")))
    }

    @Test
    fun plusCount_keepsThePlusFirst_inArabicAndEnglish() {
        // ENG-57501: "+١" in Arabic (an LTR isolate stops RTL from showing "١+"), "+1" in English
        assertEquals("\u2066+١٢\u2069", 12.toPlusCount(inLanguage("ar")))
        assertEquals("\u2066+12\u2069", 12.toPlusCount(inLanguage("en")))
    }

    @Test
    fun hindiGetsDevanagariDigits() = assertEquals("१२", 12.toLocalizedString(inLanguage("hi")))

    @Test
    fun aLanguageTheKitIsNotTranslatedInto_keepsLatinDigits() {
        assertEquals("12", 12.toLocalizedString(inLanguage("fa")))
        assertEquals("12", 12.toLocalizedString(inLanguage("bn")))
    }

    @Test
    fun dateChipForOlderDays_hasNoEnglishComma() {
        Locale.setDefault(Locale("ar", "EG"))
        val tenDaysAgo = System.currentTimeMillis() / 1000 - 10 * 24 * 3600
        assertFalse(formatDateSeparator(tenDaysAgo).contains(","))
    }
}
