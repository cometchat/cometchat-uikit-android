package com.cometchat.uikit.core.viewmodel

import com.cometchat.uikit.core.resources.localise.CometChatLocalize
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.Locale

/**
 * #984 review: the recorders' "mm:ss" uses the app language's own digits (Arabic ٠–٩ even for a
 * Latin-numbering region such as ar-AE), like every other kit number, not the JVM default's.
 */
class RecorderTimeDigitsTest {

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
    fun arabic_usesArabicDigits_evenForALatinNumberingRegion() {
        Locale.setDefault(Locale.forLanguageTag("ar-AE"))
        val vm = CometChatMediaRecorderViewModel()

        assertEquals("٠١:٣٠", vm.formatTime(90_000L))
        assertEquals("٠٠:٠٠", vm.recordingTime.value)
    }

    @Test
    fun english_usesLatinDigits() {
        Locale.setDefault(Locale.ENGLISH)
        val vm = CometChatMediaRecorderViewModel()

        assertEquals("01:30", vm.formatTime(90_000L))
        assertEquals("00:00", vm.recordingTime.value)
    }
}
