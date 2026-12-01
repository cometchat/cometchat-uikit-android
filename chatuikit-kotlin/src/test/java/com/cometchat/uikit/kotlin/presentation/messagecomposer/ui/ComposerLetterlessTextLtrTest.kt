package com.cometchat.uikit.kotlin.presentation.messagecomposer.ui

import android.text.Layout
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.core.SettingsRepo
import com.cometchat.uikit.kotlin.R
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

/**
 * ENG-58494 (QA RTL_029): while typing "1+2=3" in an RTL chat the composer showed "3=1+2". Text
 * with no letters now reads left to right; text with a letter follows its first letter, and an
 * empty field keeps the layout direction so the cursor still starts on the right.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ComposerLetterlessTextLtrTest {

    private lateinit var cometChatMock: MockedStatic<CometChat>
    private lateinit var settingsRepoMock: MockedStatic<SettingsRepo>

    @Before
    fun setUp() {
        // The composer's ViewModel registers SDK listeners on construction.
        cometChatMock = Mockito.mockStatic(CometChat::class.java)
        settingsRepoMock = Mockito.mockStatic(SettingsRepo::class.java)
    }

    @After
    fun tearDown() {
        cometChatMock.close()
        settingsRepoMock.close()
    }

    /** Puts a composer in an RTL container, types [text], lays it out, hands the field over. */
    private fun typeInRtl(text: String, check: (EditText) -> Unit) {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            val container = FrameLayout(activity).apply { layoutDirection = View.LAYOUT_DIRECTION_RTL }
            activity.setContentView(container)
            val composer = CometChatMessageComposer(activity)
            container.addView(composer, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            val field = composer.findViewById<EditText>(R.id.etMessageInput)
            field.setText(text)
            ShadowLooper.idleMainLooper()
            container.measure(
                View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            )
            container.layout(0, 0, 1080, container.measuredHeight)
            check(field)
        }
        scenario.close()
    }

    @Test
    fun digitsAndSymbolsOnly_inAnRtlChat_readLeftToRight() = typeInRtl("1+2=3") { field ->
        assertEquals("1+2=3", field.text.toString())
        assertEquals(View.TEXT_DIRECTION_FIRST_STRONG_LTR, field.textDirection)
        assertEquals(Layout.DIR_LEFT_TO_RIGHT, field.layout.getParagraphDirection(0))
    }

    @Test
    fun arabicText_inAnRtlChat_staysRightToLeft() = typeInRtl("مرحبا 1+2") { field ->
        assertEquals(Layout.DIR_RIGHT_TO_LEFT, field.layout.getParagraphDirection(0))
    }

    @Test
    fun englishText_inAnRtlChat_staysLeftToRight() = typeInRtl("Hello 1+2") { field ->
        assertEquals(Layout.DIR_LEFT_TO_RIGHT, field.layout.getParagraphDirection(0))
    }

    @Test
    fun emptyField_inAnRtlChat_keepsTheLayoutDirection() = typeInRtl("1+2=3") { field ->
        field.setText("")
        ShadowLooper.idleMainLooper()
        assertEquals(View.TEXT_DIRECTION_FIRST_STRONG, field.textDirection)
    }
}
