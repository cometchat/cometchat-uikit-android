package com.cometchat.uikit.compose.presentation.shared.utils

import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.models.Action
import com.cometchat.chat.models.Conversation
import com.cometchat.chat.models.CustomMessage
import com.cometchat.chat.models.Group
import com.cometchat.chat.models.TextMessage
import com.cometchat.chat.models.TypingIndicator
import com.cometchat.chat.models.User
import com.cometchat.uikit.compose.presentation.conversations.style.CometChatConversationListItemStyle
import com.cometchat.uikit.compose.presentation.conversations.ui.DefaultSubtitleView
import com.cometchat.uikit.compose.presentation.conversations.utils.ConversationUtils
import com.cometchat.uikit.compose.presentation.messageheader.ui.CometChatMessageHeader
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.domain.usecase.GetGroupUseCase
import com.cometchat.uikit.core.domain.usecase.GetUserUseCase
import com.cometchat.uikit.core.viewmodel.CometChatMessageHeaderViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.spy
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import com.cometchat.uikit.compose.presentation.conversations.utils.TypingIndicator as RowTyping

/**
 * ENG-57188: a name or number the kit inserts into its own translated sentence sits inside
 * Unicode isolates (FSI U+2068 … PDI U+2069), so a Latin name doesn't scramble an Arabic
 * sentence. Text from the SDK or server, the word "You" and the row's "Name:" prefix are
 * never wrapped.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BidiIsolatesTest {

    private companion object {
        const val FSI = "\u2068"
        const val PDI = "\u2069"
        const val NAME = "George Alan"
    }

    @get:Rule
    val composeRule = createComposeRule()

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

    // ── helper ──────────────────────────────────────────────────────────────

    @Test
    fun helper_wrapsTheValueInFsiAndPdi() {
        assertEquals("$FSI$NAME$PDI", NAME.bidiIsolated())
        assertEquals("${FSI}جورج$PDI", "جورج".bidiIsolated())
    }

    @Test
    fun helper_leavesNothingAroundNullOrEmpty() {
        assertEquals("", (null as String?).bidiIsolated())
        assertEquals("", "".bidiIsolated())
    }

    // ── conversation preview (ConversationUtils) ───────────────────────────

    private fun groupCall(senderUid: String, senderName: String): CustomMessage {
        val message = mock<CustomMessage>()
        whenever(message.type).thenReturn(UIKitConstants.MessageType.MEETING)
        whenever(message.category).thenReturn(CometChatConstants.CATEGORY_CUSTOM)
        whenever(message.receiverType).thenReturn(CometChatConstants.RECEIVER_TYPE_GROUP)
        whenever(message.sender).thenReturn(User().apply { uid = senderUid; name = senderName })
        return message
    }

    @Test
    fun groupCallPreview_isolatesTheCallersName() {
        assertEquals(
            "$FSI$NAME$PDI has Initiated Group Call",
            ConversationUtils.getLastMessageText(context, groupCall("george", NAME))
        )
    }

    @Test
    fun groupCallPreview_doesNotWrapTheTranslatedYou() {
        assertEquals("You have Initiated a Group Call", ConversationUtils.getLastMessageText(context, groupCall("me", "Me")))
    }

    @Test
    fun groupActionTextFromTheServer_isNeverWrapped() {
        val serverText = "$NAME added Sara Lee"
        val action = mock<Action>()
        whenever(action.action).thenReturn(CometChatConstants.ActionKeys.ACTION_TYPE_GROUP_MEMBER)
        whenever(action.message).thenReturn(serverText)
        whenever(action.actionBy).thenReturn(User().apply { uid = "george"; name = NAME })
        whenever(action.actionOn).thenReturn(User().apply { uid = "sara"; name = "Sara Lee" })
        val text = ConversationUtils.getLastMessageText(context, action)
        assertEquals(serverText, text)
        assertFalse(text.contains(FSI) || text.contains(PDI))
    }

    @Test
    fun conversationRowSenderPrefix_isNotWrapped() {
        val message = mock<TextMessage>()
        whenever(message.sender).thenReturn(User().apply { uid = "george"; name = NAME })
        whenever(message.receiverType).thenReturn(CometChatConstants.RECEIVER_TYPE_GROUP)
        val prefix = ConversationUtils.getMessagePrefix(context, message)
        assertFalse("prefix must stay unwrapped, got '$prefix'", prefix.contains(FSI) || prefix.contains(PDI))
    }

    // ── message header ─────────────────────────────────────────────────────

    private fun group(count: Int): Group {
        val group = mock<Group>()
        whenever(group.guid).thenReturn("g1")
        whenever(group.name).thenReturn("Design team")
        whenever(group.groupType).thenReturn(CometChatConstants.GROUP_TYPE_PUBLIC)
        whenever(group.membersCount).thenReturn(count)
        return group
    }

    private fun headerViewModel(): CometChatMessageHeaderViewModel = spy(
        CometChatMessageHeaderViewModel(
            getUserUseCase = mock<GetUserUseCase>(),
            getGroupUseCase = mock<GetGroupUseCase>(),
            enableListeners = false
        )
    )

    @Test
    fun messageHeader_isolatesTheMemberCount() {
        val g = group(12)
        composeRule.setContent {
            CometChatTheme { CometChatMessageHeader(group = g, messageHeaderViewModel = headerViewModel()) }
        }
        composeRule.onNodeWithText("${FSI}12$PDI Members", useUnmergedTree = true).assertExists()
    }

    @Test
    fun messageHeader_isolatesTheTypistsName_andShowsNoRawPlaceholder() {
        val sender = User().apply { uid = "george"; name = NAME }
        val indicator = mock<TypingIndicator>()
        whenever(indicator.sender).thenReturn(sender)
        whenever(indicator.receiverId).thenReturn("g1")
        whenever(indicator.receiverType).thenReturn(CometChatConstants.RECEIVER_TYPE_GROUP)
        val vm = headerViewModel()
        doReturn(MutableStateFlow<TypingIndicator?>(indicator)).whenever(vm).typingIndicator
        val g = group(12)
        composeRule.setContent {
            CometChatTheme { CometChatMessageHeader(group = g, messageHeaderViewModel = vm) }
        }
        // Before ENG-57188 this read "George Alan %1$s is typing…" in English.
        composeRule.onNodeWithText("$FSI$NAME$PDI is typing…", useUnmergedTree = true).assertExists()
    }

    // ── conversation row ───────────────────────────────────────────────────

    private fun groupConversation(): Conversation {
        val conversation = mock<Conversation>()
        whenever(conversation.conversationId).thenReturn("group_g1")
        whenever(conversation.conversationType).thenReturn(UIKitConstants.ConversationType.GROUPS)
        val g = group(12)
        whenever(conversation.conversationWith).thenReturn(g)
        return conversation
    }

    @Test
    fun conversationRow_isolatesTheTypistsName() {
        val conversation = groupConversation()
        val typing = RowTyping(typingUsers = listOf(User().apply { uid = "george"; name = NAME }), isTyping = true)
        composeRule.setContent {
            CometChatTheme {
                DefaultSubtitleView(
                    conversation = conversation,
                    hideReceipts = false,
                    typingIndicator = typing,
                    textFormatters = null,
                    style = CometChatConversationListItemStyle.default()
                )
            }
        }
        composeRule.onNodeWithText("$FSI$NAME$PDI is typing…", useUnmergedTree = true).assertExists()
    }

    @Test
    @Config(qualifiers = "ar")
    fun conversationRow_arabic_keepsTheTypistsName() {
        val conversation = groupConversation()
        val typing = RowTyping(typingUsers = listOf(User().apply { uid = "george"; name = NAME }), isTyping = true)
        composeRule.setContent {
            CometChatTheme {
                DefaultSubtitleView(
                    conversation = conversation,
                    hideReceipts = false,
                    typingIndicator = typing,
                    textFormatters = null,
                    style = CometChatConversationListItemStyle.default()
                )
            }
        }
        // Before ENG-57188 the Arabic row dropped the name ("يكتب…"): its translation has no %1$s.
        composeRule.onNodeWithText("$FSI$NAME$PDI يكتب…", useUnmergedTree = true).assertExists()
    }
}
