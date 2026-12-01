package com.cometchat.uikit.compose.presentation.conversations.utils

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.models.Action
import com.cometchat.chat.models.Conversation
import com.cometchat.chat.models.Group
import com.cometchat.chat.models.User
import com.cometchat.uikit.compose.presentation.search.ui.SearchConversationItem
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.core.utils.GroupActionText
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * ENG-57301: the conversation preview of a group-member action is core's [GroupActionText]
 * sentence. Every other action keeps the server text. The fixtures' server text ("SERVER TEXT")
 * differs from the built sentence, so a preview that still shows `action.message` fails.
 * The search conversation row reads the same preview, with no sender prefix (B3).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class ConversationGroupActionPreviewTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var context: Context
    private lateinit var cometChat: MockedStatic<CometChat>

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        cometChat = Mockito.mockStatic(CometChat::class.java)
        cometChat.`when`<User?> { CometChat.getLoggedInUser() }.thenReturn(User().apply { uid = "me"; name = "Me" })
    }

    @After
    fun tearDown() = cometChat.close()

    // ── B1: the 9 group-member cases, English ────────────────────────────

    @Test fun joined() = assertPreview("${A} joined", groupMember(CometChatConstants.ActionKeys.ACTION_JOINED))
    @Test fun left() = assertPreview("${A} left", groupMember(CometChatConstants.ActionKeys.ACTION_LEFT))
    @Test fun added() = assertPreview("${A} added ${M}", groupMember(CometChatConstants.ActionKeys.ACTION_MEMBER_ADDED))
    @Test fun kicked() = assertPreview("${A} removed ${M}", groupMember(CometChatConstants.ActionKeys.ACTION_KICKED))
    @Test fun banned() = assertPreview("${A} banned ${M}", groupMember(CometChatConstants.ActionKeys.ACTION_BANNED))
    @Test fun unbanned() = assertPreview("${A} unbanned ${M}", groupMember(CometChatConstants.ActionKeys.ACTION_UNBANNED))
    @Test fun madeAdmin() = assertPreview("${A} made ${M} admin", scope(CometChatConstants.SCOPE_ADMIN))
    @Test fun madeModerator() = assertPreview("${A} made ${M} moderator", scope(CometChatConstants.SCOPE_MODERATOR))
    @Test fun madeParticipant() = assertPreview("${A} made ${M} participant", scope(CometChatConstants.SCOPE_PARTICIPANT))

    // ── B1: everything else keeps the server text ────────────────────────

    @Test fun edited_keepsServerText() = assertPreview(
        SERVER, action(CometChatConstants.ActionKeys.ACTION_TYPE_MESSAGE, CometChatConstants.ActionKeys.ACTION_MESSAGE_EDITED)
    )

    @Test fun deleted_keepsServerText() = assertPreview(
        SERVER, action(CometChatConstants.ActionKeys.ACTION_TYPE_MESSAGE, CometChatConstants.ActionKeys.ACTION_MESSAGE_DELETED)
    )

    @Test fun nonGroupMemberType_keepsServerText() =
        assertPreview(SERVER, action("someOtherType", CometChatConstants.ActionKeys.ACTION_MEMBER_ADDED))

    @Test fun unknownAction_keepsServerText() = assertPreview(SERVER, groupMember("promoted"))

    // ── B4: Arabic, Latin names isolated ─────────────────────────────────

    @Test @Config(qualifiers = "ar") fun ar_joined() =
        assertPreview("${A} انضم", groupMember(CometChatConstants.ActionKeys.ACTION_JOINED))

    @Test @Config(qualifiers = "ar") fun ar_added() =
        assertPreview("${A} أضاف ${M}", groupMember(CometChatConstants.ActionKeys.ACTION_MEMBER_ADDED))

    @Test @Config(qualifiers = "ar") fun ar_madeAdmin() =
        assertPreview("${A} جعل ${M} مسؤولًا", scope(CometChatConstants.SCOPE_ADMIN))

    // ── B3: the search conversation row shows the same text, no prefix ───

    @Test fun searchConversationRow_showsThePreview() {
        val action = groupMember(CometChatConstants.ActionKeys.ACTION_MEMBER_ADDED)
        val conversation = Conversation("group_g1", CometChatConstants.CONVERSATION_TYPE_GROUP).apply {
            conversationWith = Group().apply { guid = "g1"; name = "Design Team"; groupType = CometChatConstants.GROUP_TYPE_PUBLIC }
            lastMessage = action.apply { sender = actionBy as User; receiver = conversationWith }
        }
        val expected = ConversationUtils.getLastMessageText(context, action)
        assertEquals("${A} added ${M}", expected)

        composeRule.setContent { CometChatTheme { SearchConversationItem(conversation = conversation, onClick = {}) } }
        composeRule.waitForIdle()

        // Exact match: the subtitle is the preview alone, not "John Smith: …".
        composeRule.onNodeWithText(expected, useUnmergedTree = true).assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithText(SERVER, substring = true, useUnmergedTree = true).fetchSemanticsNodes().size)
    }

    // ── helpers ──────────────────────────────────────────────────────────

    private fun assertPreview(expected: String, action: Action) {
        val preview = ConversationUtils.getLastMessageText(context, action)
        assertEquals(expected, preview)
        assertEquals(GroupActionText.build(context, action), preview)
    }

    private fun action(type: String, key: String, newScope: String? = null): Action = Action().apply {
        this.type = type
        this.action = key
        category = CometChatConstants.CATEGORY_ACTION
        receiverType = CometChatConstants.RECEIVER_TYPE_GROUP
        actionBy = User().apply { uid = "john"; name = ACTOR }
        actionOn = User().apply { uid = "maria"; name = TARGET }
        this.newScope = newScope
        message = SERVER
    }

    private fun groupMember(key: String) = action(CometChatConstants.ActionKeys.ACTION_TYPE_GROUP_MEMBER, key)

    private fun scope(newScope: String) = action(
        CometChatConstants.ActionKeys.ACTION_TYPE_GROUP_MEMBER, CometChatConstants.ActionKeys.ACTION_SCOPE_CHANGED, newScope
    )

    private companion object {
        const val SERVER = "SERVER TEXT"
        const val ACTOR = "John Smith"
        const val TARGET = "Maria Lopez"
        const val A = "\u2068$ACTOR\u2069"
        const val M = "\u2068$TARGET\u2069"
    }
}
