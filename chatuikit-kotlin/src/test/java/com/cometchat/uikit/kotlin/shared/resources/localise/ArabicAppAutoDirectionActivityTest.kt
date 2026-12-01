package com.cometchat.uikit.kotlin.shared.resources.localise

import android.view.View
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.uikit.core.CometChatLayoutDirection
import com.cometchat.uikit.core.CometChatUIKit
import com.cometchat.uikit.kotlin.presentation.shared.mediaviewer.CometChatImageViewerActivity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.util.Locale

/**
 * ENG-41419 AC4: with the language no longer writing direction, an Arabic app under the kit's
 * AUTO setting must still show the kit's own activities right-to-left: under AUTO the
 * direction comes from the app's configuration (`ar` → RTL).
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "ar")
class ArabicAppAutoDirectionActivityTest {

    private lateinit var savedLocale: Locale
    private lateinit var savedDirection: CometChatLayoutDirection

    @Before
    fun setUp() {
        savedLocale = Locale.getDefault()
        savedDirection = CometChatUIKit.getLayoutDirection()
        CometChatUIKit.setLayoutDirection(CometChatLayoutDirection.AUTO)
    }

    @After
    fun tearDown() {
        Locale.setDefault(savedLocale)
        CometChatUIKit.setLayoutDirection(savedDirection)
    }

    @Test
    fun imageViewer_underAuto_inArabicApp_isRtl() {
        val intent = CometChatImageViewerActivity.createIntent(
            ApplicationProvider.getApplicationContext(),
            listOf("https://example.invalid/a.png"),
            listOf("image/png"),
            listOf("a.png")
        )
        ActivityScenario.launch<CometChatImageViewerActivity>(intent).use { scenario ->
            scenario.onActivity { activity ->
                assertEquals(
                    "precondition: the app configuration is Arabic",
                    "ar", activity.resources.configuration.locales[0].language
                )
                assertEquals(
                    "ENG-41419 AC4: under AUTO an Arabic app must render the image viewer RTL",
                    View.LAYOUT_DIRECTION_RTL, activity.window.decorView.layoutDirection
                )
            }
        }
    }
}
