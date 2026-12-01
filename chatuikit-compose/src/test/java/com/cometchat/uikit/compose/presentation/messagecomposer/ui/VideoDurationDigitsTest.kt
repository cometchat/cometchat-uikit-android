package com.cometchat.uikit.compose.presentation.messagecomposer.ui

import com.cometchat.uikit.compose.presentation.shared.utils.digitsLocale
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

/** The composer's video card writes its duration in the language's own digits (storybook "٠:١٢"). */
class VideoDurationDigitsTest {

    @Test
    fun arabic_usesArabicDigits_evenForALatinNumberingRegion() {
        assertEquals("٠:١٢", formatVideoDuration(12_000, digitsLocale(Locale.forLanguageTag("ar"))))
        assertEquals("٠:١٢", formatVideoDuration(12_000, digitsLocale(Locale.forLanguageTag("ar-AE"))))
    }

    @Test
    fun english_usesLatinDigits() {
        assertEquals("0:12", formatVideoDuration(12_000, digitsLocale(Locale.ENGLISH)))
        assertEquals("1:05", formatVideoDuration(65_000, digitsLocale(Locale.ENGLISH)))
    }

    @Test
    fun aKitLanguageWithAVariantThatIsNotBcp47_keepsItsDigits_insteadOfThrowing() {
        // Locale.Builder.setLocale rejects the one-letter "X" variant (IllformedLocaleException).
        assertEquals("٠:١٢", formatVideoDuration(12_000, digitsLocale(Locale("ar", "EG", "X"))))
        assertEquals("0:12", formatVideoDuration(12_000, digitsLocale(Locale("de", "DE", "X"))))
    }
}
