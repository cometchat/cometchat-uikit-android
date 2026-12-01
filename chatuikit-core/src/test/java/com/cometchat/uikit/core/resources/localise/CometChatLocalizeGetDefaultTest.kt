package com.cometchat.uikit.core.resources.localise

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.Locale

/**
 * ENG-57443: [CometChatLocalize.getDefault] follows `Locale.getDefault()` unless a locale was set
 * with [CometChatLocalize.setLocale], and never writes `Locale.getDefault()` back.
 */
class CometChatLocalizeGetDefaultTest {

    private lateinit var savedDefault: Locale

    @Before
    fun setUp() {
        savedDefault = Locale.getDefault()
        CometChatLocalize.resetToDefault()
    }

    @After
    fun tearDown() {
        CometChatLocalize.resetToDefault()
        Locale.setDefault(savedDefault)
    }

    @Test
    fun getDefault_followsJvmDefaultAfterLanguageSwitch() {
        Locale.setDefault(Locale.ENGLISH)
        assertEquals("en", CometChatLocalize.getDefault().language)

        Locale.setDefault(Locale("ar"))

        assertEquals("ar", CometChatLocalize.getDefault().language)
    }

    @Test
    fun getDefault_doesNotResetJvmDefault() {
        Locale.setDefault(Locale.ENGLISH)
        CometChatLocalize.getDefault()
        Locale.setDefault(Locale("ar"))

        CometChatLocalize.getDefault()

        assertEquals("ar", Locale.getDefault().language)
    }

    @Test
    fun getDefault_explicitLocaleWins() {
        CometChatLocalize::class.java.getDeclaredField("locale")
            .apply { isAccessible = true }
            .set(CometChatLocalize, Locale("fr"))
        Locale.setDefault(Locale("ar"))

        assertEquals("fr", CometChatLocalize.getDefault().language)
        assertEquals("ar", Locale.getDefault().language)
    }

    // Hritika, 19 Nov: each language's own 0–9, whatever the region or device asks for

    @Test
    fun getDefault_givesArabicDigits_evenForAnArabicRegionThatUsesLatin() {
        Locale.setDefault(Locale.forLanguageTag("ar-AE"))
        val time = java.text.SimpleDateFormat("h:mm", CometChatLocalize.getDefault())
            .apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }
            .format(java.util.Date(0L + (2 * 60 + 39) * 60_000L))
        assertEquals("٢:٣٩", time)
    }

    @Test
    fun getDefault_givesLatinDigitsInEnglish() {
        Locale.setDefault(Locale.US)
        assertEquals("12", String.format(CometChatLocalize.getDefault(), "%d", 12))
    }

    @Test
    fun getDefault_aLegacyLocaleThatIsNotBcp47_keepsItsLanguage_insteadOfThrowing() {
        // Locale.Builder.setLocale rejects the one-letter "X" variant (IllformedLocaleException).
        Locale.setDefault(Locale("de", "DE", "X"))

        val locale = CometChatLocalize.getDefault()

        assertEquals("de", locale.language)
        assertEquals("12", String.format(locale, "%d", 12))
    }
}
