package com.cometchat.uikit.compose.presentation.shared.messagebubble

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.models.CustomMessage
import com.cometchat.chat.models.User
import com.cometchat.uikit.compose.presentation.shared.messagebubble.ui.CometChatMeetCallBubble
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.core.constants.UIKitConstants
import org.json.JSONObject
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config

/** The call bubble title comes from the kit's strings, so it reads in the app's language. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class MeetCallBubbleTitleTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var cometChat: MockedStatic<CometChat>

    @Before
    fun setup() {
        cometChat = Mockito.mockStatic(CometChat::class.java)
        cometChat.`when`<User?> { CometChat.getLoggedInUser() }.thenReturn(User().apply { uid = "me" })
    }

    @After
    fun tearDown() {
        cometChat.close()
    }

    private fun videoCall(): CustomMessage {
        val message = mock<CustomMessage>()
        whenever(message.id).thenReturn(1L)
        whenever(message.sentAt).thenReturn(1_735_689_600L)
        whenever(message.sender).thenReturn(User().apply { uid = "george" })
        whenever(message.customData).thenReturn(
            JSONObject().put("callType", CometChatConstants.CALL_TYPE_VIDEO).put("sessionID", "s1")
        )
        return message
    }

    private fun show() {
        composeRule.setContent {
            CometChatTheme {
                CometChatMeetCallBubble(message = videoCall(), alignment = UIKitConstants.MessageBubbleAlignment.LEFT)
            }
        }
    }

    @Test
    fun englishTitle() {
        show()
        composeRule.onNodeWithText("Video Call").assertExists()
    }

    @Test
    @Config(qualifiers = "ar")
    fun arabicTitle() {
        show()
        composeRule.onNodeWithText("مكالمة فيديو").assertExists()
    }
}
