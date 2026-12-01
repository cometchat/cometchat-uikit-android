package com.cometchat.uikit.compose.presentation.conversations.utils

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.models.CustomMessage
import com.cometchat.chat.models.User
import com.cometchat.uikit.core.constants.UIKitConstants
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A group call's preview names who started it once: no "You:" / "Name:" row prefix on top. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ConversationGroupCallPreviewTest {

    private lateinit var context: Context
    private lateinit var cometChat: MockedStatic<CometChat>

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        cometChat = Mockito.mockStatic(CometChat::class.java)
        val me = User().apply { uid = "me"; name = "Me" }
        cometChat.`when`<User?> { CometChat.getLoggedInUser() }.thenReturn(me)
    }

    @After
    fun tearDown() {
        cometChat.close()
    }

    private fun groupCall(senderUid: String, senderName: String): CustomMessage {
        val message = mock<CustomMessage>()
        whenever(message.type).thenReturn(UIKitConstants.MessageType.MEETING)
        whenever(message.category).thenReturn(CometChatConstants.CATEGORY_CUSTOM)
        whenever(message.receiverType).thenReturn(CometChatConstants.RECEIVER_TYPE_GROUP)
        whenever(message.sender).thenReturn(User().apply { uid = senderUid; name = senderName })
        return message
    }

    @Test
    fun callIStarted_hasNoRowPrefix_andSaysYouOnce() {
        val message = groupCall("me", "Me")
        assertEquals("", ConversationUtils.getMessagePrefix(context, message))
        assertEquals("You have Initiated a Group Call", ConversationUtils.getLastMessageText(context, message))
    }

    @Test
    fun callSomeoneElseStarted_namesThemOnce() {
        val message = groupCall("george", "George Alan")
        assertEquals("", ConversationUtils.getMessagePrefix(context, message))
        assertEquals("\u2068George Alan\u2069 has Initiated Group Call", ConversationUtils.getLastMessageText(context, message))
    }

    @Test
    fun aDeletedCall_keepsTheSenderPrefix() {
        val message = groupCall("george", "George Alan")
        whenever(message.deletedAt).thenReturn(1_700_000_000L)
        assertEquals("George Alan: ", ConversationUtils.getMessagePrefix(context, message))
    }
}
