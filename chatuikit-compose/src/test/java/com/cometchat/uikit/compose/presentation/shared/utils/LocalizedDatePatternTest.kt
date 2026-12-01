package com.cometchat.uikit.compose.presentation.shared.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** ENG-41256: the kit's date patterns write the comma the way the language does. */
class LocalizedDatePatternTest {

    @Test
    fun arabicPersianAndUrdu_useTheArabicComma() {
        listOf("ar", "fa", "ur").forEach {
            assertEquals(it, "d MMM، yyyy", localizedDatePattern("d MMM, yyyy", Locale(it)))
        }
    }

    @Test
    fun otherLanguages_keepTheLatinComma() {
        listOf(Locale.US, Locale.FRENCH, Locale("hi"), Locale("tr")).forEach {
            assertEquals(it.toString(), "d MMM, yyyy", localizedDatePattern("d MMM, yyyy", it))
        }
    }

    @Test
    fun aFormattedArabicDate_hasNoLatinComma() {
        val ar = Locale("ar")
        val format = SimpleDateFormat(localizedDatePattern("dd/M/yyyy, h:mm a", ar), ar).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val text = format.format(Date(1_735_689_600_000L))
        assertFalse("'$text' has a Latin comma", text.contains(","))
        assertEquals("'$text' has the Arabic comma", true, text.contains("،"))
    }
}
