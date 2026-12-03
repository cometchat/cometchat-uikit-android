package com.cometchat.uikit.compose.presentation.messagelist

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
import com.cometchat.uikit.core.viewmodel.CometChatReactionListViewModel
import com.cometchat.uikit.core.testutils.MockFactory
import com.cometchat.uikit.core.viewmodel.CometChatMessageListViewModel
import org.junit.After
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
 * ENG-58567 (Compose): a message with more than 4 distinct reactions shows 4 chips and a "+N"
 * chip. Tapping "+N" must open the reaction list sheet on the "All" tab, not the emoji picker,
 * and must not run the add-reaction callback (`onAddMoreReactionsClick`).
 *
 * Run: ./gradlew :chatuikit-compose:testDebugUnitTest --tests "*ENG58567RegressionTest"
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class ENG58567RegressionTest {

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

    // Sent by the logged-in user, so the list marks nothing read.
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

    /** Reactors served locally, so the reaction list sheet never reaches the SDK's network layer. */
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

    private fun setList(onAddMoreReactionsClick: ((BaseMessage) -> Unit)? = null) {
        val vm = viewModel()
        // The sheet's CometChatReactionList takes its view model from the activity's store; seed it
        // with one backed by local data (the default one calls ReactionsRequest -> ApiConnection).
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
                )
            }
        }
        composeRule.waitForIdle()
    }

    private fun tapOverflowChip() {
        composeRule.onNodeWithText("+2", substring = true).performClick() // dev-v6 wraps the count in LRI…PDI
        composeRule.waitForIdle()
    }

    /** The reaction list sheet's first tab reads "All <total>" (ReactionHeaderTabs). */
    private fun reactionListAllTabShown(): Boolean =
        composeRule.onAllNodesWithText("All ${emojis.size}", useUnmergedTree = true)
            .fetchSemanticsNodes().isNotEmpty()

    @Test
    fun overflowChip_default_opensReactionListOnAllTab() {
        setList()
        assertTrue("precondition: the reaction list is not open before the tap", !reactionListAllTabShown())

        tapOverflowChip()

        assertTrue(
            "ENG-58567: tapping the \"+2\" reactions chip did not open the reaction list on the " +
                "\"All\" tab (it opens the emoji picker instead)",
            reactionListAllTabShown()
        )
    }

    @Test
    fun overflowChip_doesNotCallAddMoreReactionsCallback() {
        val addMoreCalls = mutableListOf<BaseMessage>()
        setList(onAddMoreReactionsClick = { addMoreCalls += it })

        tapOverflowChip()

        assertTrue(
            "ENG-58567: tapping the \"+2\" reactions chip called onAddMoreReactionsClick " +
                "(the add-reaction / emoji-picker callback) ${addMoreCalls.size} time(s); " +
                "it must open the reaction list instead",
            addMoreCalls.isEmpty()
        )
    }
}
