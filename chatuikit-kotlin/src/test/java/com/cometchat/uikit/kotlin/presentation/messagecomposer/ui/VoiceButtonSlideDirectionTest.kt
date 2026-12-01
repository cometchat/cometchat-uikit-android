package com.cometchat.uikit.kotlin.presentation.messagecomposer.ui

import android.view.View
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.models.User
import com.cometchat.uikit.kotlin.R
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

/**
 * ENG-41257: the composer's voice button sits at the composer's end and slides in from, and out
 * to, that edge: the right in LTR, the left in RTL.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class VoiceButtonSlideDirectionTest {

    private lateinit var cometChat: MockedStatic<CometChat>

    @Before
    fun stubLoggedInUser() {
        cometChat = Mockito.mockStatic(CometChat::class.java)
        cometChat.`when`<User?> { CometChat.getLoggedInUser() }.thenReturn(User().apply { uid = "me"; name = "Me" })
    }

    @After
    fun closeStatic() = cometChat.close()

    private fun composerIn(direction: Int, check: (CometChatMessageComposer) -> Unit) {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            val host = FrameLayout(activity).apply { layoutDirection = direction }
            val composer = CometChatMessageComposer(activity)
            host.addView(composer)
            activity.setContentView(host)
            ShadowLooper.idleMainLooper()
            check(composer)
        }
        scenario.close()
    }

    @Test
    fun ltr_slidesFromAndToTheRight() = composerIn(View.LAYOUT_DIRECTION_LTR) { composer ->
        assertEquals(R.anim.cometchat_slide_in_right, composer.voiceButtonSlideIn())
        assertEquals(R.anim.cometchat_slide_out_right, composer.voiceButtonSlideOut())
    }

    @Test
    fun rtl_slidesFromAndToTheLeft() = composerIn(View.LAYOUT_DIRECTION_RTL) { composer ->
        assertEquals(R.anim.cometchat_slide_in_left, composer.voiceButtonSlideIn())
        assertEquals(R.anim.cometchat_slide_out_left, composer.voiceButtonSlideOut())
    }
}
