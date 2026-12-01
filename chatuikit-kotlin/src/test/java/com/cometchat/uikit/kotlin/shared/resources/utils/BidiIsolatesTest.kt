package com.cometchat.uikit.kotlin.shared.resources.utils

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.models.Action
import com.cometchat.chat.models.Conversation
import com.cometchat.chat.models.CustomMessage
import com.cometchat.chat.models.Group
import com.cometchat.chat.models.TypingIndicator
import com.cometchat.chat.models.User
import com.cometchat.uikit.core.constants.UIKitConstants
import com.cometchat.uikit.core.domain.usecase.GetGroupUseCase
import com.cometchat.uikit.core.domain.usecase.GetUserUseCase
import com.cometchat.uikit.core.viewmodel.CometChatMessageHeaderViewModel
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.conversations.ui.CometChatConversationListItem
import com.cometchat.uikit.kotlin.presentation.conversations.utils.ConversationUtils
import com.cometchat.uikit.kotlin.presentation.conversations.utils.TypingIndicator as RowTyping
import com.cometchat.uikit.kotlin.presentation.messageheader.ui.CometChatMessageHeader
import com.cometchat.uikit.kotlin.presentation.shared.typingindicator.CometChatTypingIndicator
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.spy
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

/**
 * ENG-57188: a name or number the kit inserts into its own translated sentence sits inside
 * Unicode isolates (FSI U+2068 … PDI U+2069), so a Latin name doesn't scramble an Arabic
 * sentence. Text from the SDK or server, the word "You" and the row's "Name:" prefix are
 * never wrapped.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class BidiIsolatesTest {

    private companion object {
        const val FSI = "\u2068"
        const val PDI = "\u2069"
        const val NAME = "George Alan"
    }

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
        val text = ConversationUtils.getLastMessageText(context, groupCall("me", "Me"))
        assertEquals("You have Initiated a Group Call", text)
    }

    @Test
    fun groupCallPreview_hasNoIsolatedRowPrefix() {
        assertEquals("", ConversationUtils.getMessagePrefix(context, groupCall("george", NAME)))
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
        val message = mock<com.cometchat.chat.models.TextMessage>()
        whenever(message.sender).thenReturn(User().apply { uid = "george"; name = NAME })
        whenever(message.receiverType).thenReturn(CometChatConstants.RECEIVER_TYPE_GROUP)
        val prefix = ConversationUtils.getMessagePrefix(context, message)
        assertFalse("prefix must stay unwrapped, got '$prefix'", prefix.contains(FSI) || prefix.contains(PDI))
    }

    // ── typing indicator component ─────────────────────────────────────────

    private fun typing(name: String?, receiverType: String = CometChatConstants.RECEIVER_TYPE_GROUP): TypingIndicator {
        val sender = mock<User>()
        whenever(sender.uid).thenReturn("george")
        whenever(sender.name).thenReturn(name)
        val indicator = mock<TypingIndicator>()
        whenever(indicator.sender).thenReturn(sender)
        whenever(indicator.receiverId).thenReturn("g1")
        whenever(indicator.receiverType).thenReturn(receiverType)
        return indicator
    }

    @Test
    fun typingIndicator_isolatesTheTypistsName() {
        val view = CometChatTypingIndicator(context)
        view.setIsGroupConversation(true)
        view.setTypingIndicator(typing(NAME))
        assertEquals("$FSI$NAME$PDI is typing…", view.text.toString())
    }

    @Test
    @Config(qualifiers = "ar")
    fun typingIndicator_arabic_isolatesTheLatinName() {
        val view = CometChatTypingIndicator(ApplicationProvider.getApplicationContext())
        view.setIsGroupConversation(true)
        view.setTypingIndicator(typing(NAME))
        assertEquals("$FSI$NAME$PDI يكتب…", view.text.toString())
    }

    // ── hosted views: message header and conversation row ──────────────────

    private fun View.visibleText(): String {
        ShadowLooper.idleMainLooper()
        val out = StringBuilder()
        fun walk(v: View) {
            if (v.visibility != View.VISIBLE) return
            if (v is TextView) out.append(v.text).append('\n')
            if (v is ViewGroup) for (i in 0 until v.childCount) walk(v.getChildAt(i))
        }
        walk(this)
        return out.toString()
    }

    private fun <T : View> hosted(make: (ComponentActivity) -> T, block: (T) -> Unit) {
        val scenario = ActivityScenario.launch(ComponentActivity::class.java)
        scenario.onActivity { activity ->
            activity.setTheme(R.style.CometChatTheme_DayNight)
            val view = make(activity)
            activity.setContentView(view)
            ShadowLooper.idleMainLooper()
            block(view)
        }
        scenario.close()
    }

    private fun group(count: Int): Group {
        val group = mock<Group>()
        whenever(group.guid).thenReturn("g1")
        whenever(group.name).thenReturn("Design team")
        whenever(group.groupType).thenReturn(CometChatConstants.GROUP_TYPE_PUBLIC)
        whenever(group.membersCount).thenReturn(count)
        return group
    }

    @Test
    fun messageHeader_isolatesTheMemberCount() = hosted({ CometChatMessageHeader(it) }) { header ->
        header.setGroup(group(12))
        val text = header.visibleText()
        assertTrue("got '$text'", text.contains("${FSI}12$PDI Members"))
    }

    @Test
    fun messageHeader_isolatesTheTypistsName() = hosted({ CometChatMessageHeader(it) }) { header ->
        val vm = spy(
            CometChatMessageHeaderViewModel(
                getUserUseCase = mock<GetUserUseCase>(),
                getGroupUseCase = mock<GetGroupUseCase>(),
                enableListeners = false
            )
        )
        doReturn(MutableStateFlow<TypingIndicator?>(typing(NAME))).whenever(vm).typingIndicator
        header.setGroup(group(12))
        header.setViewModel(vm)
        val text = header.visibleText()
        assertTrue("got '$text'", text.contains("$FSI$NAME$PDI is typing…"))
    }

    private fun groupConversation(): Conversation {
        val conversation = mock<Conversation>()
        whenever(conversation.conversationId).thenReturn("group_g1")
        whenever(conversation.conversationType).thenReturn(UIKitConstants.ConversationType.GROUPS)
        val g = group(12)
        whenever(conversation.conversationWith).thenReturn(g)
        return conversation
    }

    @Test
    fun conversationRow_isolatesTheTypistsName() = hosted({ CometChatConversationListItem(it) }) { row ->
        row.setConversation(groupConversation())
        row.setTypingIndicator(RowTyping(listOf(User().apply { uid = "george"; name = NAME })))
        val text = row.visibleText()
        assertTrue("got '$text'", text.contains("$FSI$NAME$PDI is typing…"))
    }

    @Test
    fun conversationRow_isolatesTheTypistCount() = hosted({ CometChatConversationListItem(it) }) { row ->
        val typists = (1..3).map { i -> User().apply { uid = "u$i"; name = "User $i" } }
        row.setConversation(groupConversation())
        row.setTypingIndicator(RowTyping(typists))
        val text = row.visibleText()
        assertTrue("got '$text'", text.contains("${FSI}3$PDI people are typing…"))
    }
}
