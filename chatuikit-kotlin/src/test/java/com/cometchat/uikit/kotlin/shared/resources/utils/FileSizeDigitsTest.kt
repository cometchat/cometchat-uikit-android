package com.cometchat.uikit.kotlin.shared.resources.utils

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.Locale

/** #984 review: file sizes use the app language's own digits, like every other kit number. */
class FileSizeDigitsTest {

    private lateinit var savedDefault: Locale

    @Before
    fun setUp() {
        savedDefault = Locale.getDefault()
    }

    @After
    fun tearDown() = Locale.setDefault(savedDefault)

    @Test
    fun arabic_usesArabicDigits_evenForALatinNumberingRegion() {
        Locale.setDefault(Locale.forLanguageTag("ar-AE"))
        assertEquals("٢٠٠ KB", Utils.getFileSize(200L * 1024))
        assertEquals("٠ B", Utils.getFileSize(0L))
    }

    @Test
    fun english_usesLatinDigits() {
        Locale.setDefault(Locale.ENGLISH)
        assertEquals("200 KB", Utils.getFileSize(200L * 1024))
        assertEquals("1.5 MB", Utils.getFileSize(1_572_864L))
    }
}
