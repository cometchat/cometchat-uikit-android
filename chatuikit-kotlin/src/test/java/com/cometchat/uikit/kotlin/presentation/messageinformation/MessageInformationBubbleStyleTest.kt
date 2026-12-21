package com.cometchat.uikit.kotlin.presentation.messageinformation

import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.models.User
import com.cometchat.uikit.core.testutils.MockFactory
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.messageinformation.style.CometChatMessageInformationStyle
import com.cometchat.uikit.kotlin.presentation.messageinformation.ui.CometChatMessageInformation
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.CometChatMessageBubbleStyle
import com.cometchat.uikit.kotlin.presentation.shared.messagebubble.textbubble.CometChatTextBubbleStyle
import com.google.android.material.card.MaterialCardView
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
 * Views: the message information bubble takes the outgoing bubble style, and the list resolves
 * a fallback bubble style (the list's outgoing style) that never replaces the info style.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class MessageInformationBubbleStyleTest {

    private companion object {
        const val YELLOW = 0xFFFFD600.toInt()
    }

    private lateinit var cometChat: MockedStatic<CometChat>

    @Before
    fun stubLoggedInUser() {
        val me = MockFactory.createUser(uid = "me", name = "Me")
        cometChat = Mockito.mockStatic(CometChat::class.java)
        cometChat.`when`<User?> { CometChat.getLoggedInUser() }.thenReturn(me)
    }

    @After fun closeStatic() = cometChat.close()

    private fun withComponent(block: (Context, CometChatMessageInformation) -> Unit) {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            val c = CometChatMessageInformation(activity)
            activity.setContentView(c)
            ShadowLooper.idleMainLooper()
            block(activity, c)
            ShadowLooper.idleMainLooper()
        }
        scenario.close()
    }

    private fun yellowOutgoing(context: Context): CometChatMessageBubbleStyle =
        CometChatMessageBubbleStyle.outgoing(context).copy(
            textBubbleStyle = CometChatTextBubbleStyle.outgoing(context).copy(backgroundColor = YELLOW)
        )

    /** The colour the information bubble's card is painted with. */
    private fun View.cardColor(): Int = findCard(this)!!.cardBackgroundColor.defaultColor

    private fun findCard(v: View): MaterialCardView? {
        if (v is MaterialCardView && v.id == R.id.message_bubble) return v
        if (v is ViewGroup) for (i in 0 until v.childCount) findCard(v.getChildAt(i))?.let { return it }
        return null
    }

    @Test
    fun info_codeSetMessageBubbleStyle_isApplied() = withComponent { context, c ->
        c.setStyle(CometChatMessageInformationStyle.default(context).copy(messageBubbleStyle = yellowOutgoing(context)))
        c.setMessage(MockFactory.createTextMessage(text = "hello"))
        assertEquals(YELLOW, c.cardColor())
    }

    @Test
    fun info_setStyleAfterMessage_rebinds() = withComponent { context, c ->
        c.setMessage(MockFactory.createTextMessage(text = "hello"))
        c.setStyle(CometChatMessageInformationStyle.default(context).copy(messageBubbleStyle = yellowOutgoing(context)))
        assertEquals(YELLOW, c.cardColor())
    }

    @Test
    fun info_noBubbleStyle_unchanged() = withComponent { context, c ->
        c.setStyle(CometChatMessageInformationStyle.default(context))
        c.setMessage(MockFactory.createTextMessage(text = "hello"))
        assertEquals(CometChatMessageBubbleStyle.outgoing(context).backgroundColor, c.cardColor())
    }

    @Test
    fun info_fallbackBubbleStyle_isApplied() = withComponent { context, c ->
        val before = c.getBackgroundHighlightColor()
        c.setFallbackMessageBubbleStyle(yellowOutgoing(context))
        c.setMessage(MockFactory.createTextMessage(text = "hello"))
        assertEquals(YELLOW, c.cardColor())
        assertEquals(before, c.getBackgroundHighlightColor())
    }

    @Test
    fun info_ownBubbleStyle_beatsFallback() = withComponent { context, c ->
        val other = CometChatMessageBubbleStyle.outgoing(context).copy(
            textBubbleStyle = CometChatTextBubbleStyle.outgoing(context).copy(backgroundColor = 0xFF123456.toInt())
        )
        c.setStyle(CometChatMessageInformationStyle.default(context).copy(messageBubbleStyle = yellowOutgoing(context)))
        c.setFallbackMessageBubbleStyle(other)
        c.setMessage(MockFactory.createTextMessage(text = "hello"))
        assertEquals(YELLOW, c.cardColor())
    }

    @Test
    fun info_fallbackAfterMessage_rebinds() = withComponent { context, c ->
        c.setMessage(MockFactory.createTextMessage(text = "hello"))
        c.setFallbackMessageBubbleStyle(yellowOutgoing(context))
        assertEquals(YELLOW, c.cardColor())
    }
}
