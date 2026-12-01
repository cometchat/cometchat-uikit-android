package com.cometchat.uikit.compose.presentation.shared.utils

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.util.TimeZone

/** The file bubble subtitle reads like the storybook: sent date • size, in the kit's language. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class FileSubtitleTest {

    private val sep16 = 1_789_560_000L // 16 Sep 2026, 12:00 UTC
    private lateinit var savedZone: TimeZone

    @Before fun utc() { savedZone = TimeZone.getDefault(); TimeZone.setDefault(TimeZone.getTimeZone("UTC")) }
    @After fun restore() = TimeZone.setDefault(savedZone)

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Test
    fun english_dateThenSize() =
        assertEquals("16 Sep, 2026 • 200 KB", fileSubtitle(context, sep16, 200L * 1024))

    @Test
    @Config(qualifiers = "ar")
    fun arabic_dateThenSize_inArabicDigitsAndUnits() =
        assertEquals("١٦ سبتمبر ٢٠٢٦ • ٢٠٠ كيلوبايت", fileSubtitle(context, sep16, 200L * 1024))

    @Test
    fun noSentTime_showsTheSizeOnly() =
        assertEquals("1.5 MB", fileSubtitle(context, 0L, 1536L * 1024))

    @Test
    @Config(qualifiers = "ar")
    fun arabic_fractionalSize_usesTheArabicDecimalSeparator() =
        assertEquals("١٫٥ ميغابايت", localizedFileSize(context, 1536L * 1024))

    @Test
    fun zeroBytes() = assertEquals("0 B", localizedFileSize(context, 0L))
}
