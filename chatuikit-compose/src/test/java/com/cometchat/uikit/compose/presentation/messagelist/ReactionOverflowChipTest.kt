package com.cometchat.uikit.compose.presentation.messagelist

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.lifecycle.ViewModelProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.core.ReactionsRequest
import com.cometchat.chat.models.BaseMessage
import com.cometchat.chat.models.Reaction
import com.cometchat.chat.models.ReactionCount
import com.cometchat.chat.models.TextMessage
import com.cometchat.chat.models.User
import com.cometchat.uikit.compose.presentation.messagelist.ui.CometChatMessageList
import com.cometchat.uikit.compose.theme.CometChatTheme
import com.cometchat.uikit.core.domain.repository.MessageListRepository
import com.cometchat.uikit.core.domain.repository.ReactionListRepository
import com.cometchat.uikit.core.factory.CometChatReactionListViewModelFactory
import com.cometchat.uikit.core.testutils.MockFactory
import com.cometchat.uikit.core.viewmodel.CometChatMessageListViewModel
import com.cometchat.uikit.core.viewmodel.CometChatReactionListViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.robolectric.annotation.Config

/**
 * ENG-58567 (Compose): the "+N" chip has its own path to the reaction list, while the
 * add-reaction button and long-press keep their behaviour.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class ReactionOverflowChipTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var cometChat: MockedStatic<CometChat>

    private val emojis = listOf("👍", "❤️", "😂", "😮", "😢", "🙏")

    @Before
    fun mockStatic() {
        val me = MockFactory.createUser(uid = "me", name = "Me")
        cometChat = Mockito.mockStatic(CometChat::class.java)
        cometChat.`when`<User?> { CometChat.getLoggedInUser() }.thenReturn(me)
        cometChat.`when`<Boolean> { CometChat.isOfflineEnabled() }.thenReturn(false)
    }

    @After
    fun closeStatic() = cometChat.close()

    private fun messageWithSixReactions(): BaseMessage =
        TextMessage("u1", "six reactions", CometChatConstants.RECEIVER_TYPE_USER).apply {
            id = 1L
            sender = MockFactory.createUser(uid = "me", name = "Me")
            sentAt = 1_700_000_001L
            reactions = emojis.map { e ->
                ReactionCount().apply {
                    reaction = e
                    count = 1
                    reactedByMe = false
                }
            }
        }

    private fun viewModel(): CometChatMessageListViewModel {
        val repository: MessageListRepository = mock {
            onBlocking { fetchPreviousMessages() }.thenReturn(Result.success(emptyList()))
            on { hasMorePreviousMessages() }.thenReturn(false)
            onBlocking { markAsRead(any()) }.thenReturn(Result.success(Unit))
            onBlocking { markAsDelivered(any()) }.thenReturn(Result.success(Unit))
        }
        return CometChatMessageListViewModel(repository = repository, enableListeners = false).apply {
            addItems(listOf(messageWithSixReactions()))
        }
    }

    private class LocalReactions(private val emojis: List<String>) : ReactionListRepository {
        override suspend fun fetchReactions(request: ReactionsRequest): Result<List<Reaction>> =
            Result.success(emojis.map { e ->
                Reaction().apply {
                    reaction = e
                    uid = "peer"
                    reactedBy = User("peer", "Peer")
                    messageId = 1L
                }
            })

        override suspend fun removeReaction(messageId: Long, emoji: String): Result<BaseMessage> =
            Result.failure(UnsupportedOperationException())
    }

    private fun setList(
        onAddMoreReactionsClick: ((BaseMessage) -> Unit)? = null,
        onReactionOverflowClick: ((BaseMessage) -> Unit)? = null,
    ) {
        val vm = viewModel()
        ViewModelProvider(
            composeRule.activity,
            CometChatReactionListViewModelFactory(LocalReactions(emojis), enableListeners = false)
        )[CometChatReactionListViewModel::class.java]
        composeRule.setContent {
            CometChatTheme {
                CometChatMessageList(
                    viewModel = vm,
                    user = MockFactory.createUser(uid = "u1", name = "Alice"),
                    autoFetch = false,
                    disableReceipt = true,
                    onAddMoreReactionsClick = onAddMoreReactionsClick,
                    onReactionOverflowClick = onReactionOverflowClick,
                )
            }
        }
        composeRule.waitForIdle()
    }

    /** Reaction list tabs carry "<label>, <n> reactions" as content description. */
    private fun tabSelected(label: String, count: Int): Boolean =
        composeRule.onAllNodes(
            hasContentDescription("$label, $count reactions") and isSelected(),
            useUnmergedTree = true
        ).fetchSemanticsNodes().isNotEmpty()

    private fun reactionListShown(): Boolean =
        composeRule.onAllNodes(hasContentDescription("All, ${emojis.size} reactions"), useUnmergedTree = true)
            .fetchSemanticsNodes().isNotEmpty()

    // AC3: "+N" opens the reaction list with the "All" tab selected.
    @Test
    fun overflowChip_opensReactionListWithAllTabSelected() {
        setList()

        composeRule.onNodeWithText("+2", substring = true).performClick() // dev-v6 wraps the count in LRI…PDI
        composeRule.waitForIdle()

        assertTrue("\"All\" tab is selected after tapping \"+2\"", tabSelected("All", emojis.size))
    }

    // A custom onReactionOverflowClick replaces what "+N" does: it is called with the message,
    // the reaction list stays closed, and onAddMoreReactionsClick is not involved.
    @Test
    fun overflowChip_customHandlerReplacesDefault() {
        val overflowCalls = mutableListOf<BaseMessage>()
        val addMoreCalls = mutableListOf<BaseMessage>()
        setList(
            onAddMoreReactionsClick = { addMoreCalls += it },
            onReactionOverflowClick = { overflowCalls += it },
        )

        composeRule.onNodeWithText("+2", substring = true).performClick()
        composeRule.waitForIdle()

        assertEquals("onReactionOverflowClick calls", 1, overflowCalls.size)
        assertEquals(1L, overflowCalls.single().id)
        assertTrue("onAddMoreReactionsClick must not fire for \"+N\"", addMoreCalls.isEmpty())
        assertTrue("reaction list must not open when a custom handler is set", !reactionListShown())
    }

    // AC4: the add-reaction button still calls onAddMoreReactionsClick and opens no reaction list.
    @Test
    fun addReactionButton_stillCallsAddMoreReactionsCallback() {
        val addMoreCalls = mutableListOf<BaseMessage>()
        setList(onAddMoreReactionsClick = { addMoreCalls += it })

        composeRule.onNodeWithContentDescription("Add reaction").performClick()
        composeRule.waitForIdle()

        assertEquals("onAddMoreReactionsClick calls", 1, addMoreCalls.size)
        assertEquals(1L, addMoreCalls.single().id)
        assertTrue("reaction list must not open from the add button", !reactionListShown())
    }

    // AC4 (default): with no custom callback the add-reaction button does not open the reaction list.
    @Test
    fun addReactionButton_default_doesNotOpenReactionList() {
        setList()

        composeRule.onNodeWithContentDescription("Add reaction").performClick()
        composeRule.waitForIdle()

        assertTrue("reaction list must not open from the add button", !reactionListShown())
    }

    // AC5: long-pressing a visible chip opens the reaction list on that emoji's tab.
    @Test
    fun longPressVisibleChip_opensReactionListOnThatEmoji() {
        setList()

        composeRule.onNodeWithText("👍 1").performTouchInput { longClick() }
        composeRule.waitForIdle()

        assertTrue("reaction list opened by long-press", reactionListShown())
        assertTrue("\"👍\" tab is selected after long-pressing 👍", tabSelected("👍", 1))
    }
}
