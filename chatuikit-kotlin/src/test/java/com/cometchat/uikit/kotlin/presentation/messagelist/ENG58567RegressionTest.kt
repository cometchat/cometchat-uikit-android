package com.cometchat.uikit.kotlin.presentation.messagelist

import android.app.Dialog
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.cometchat.chat.constants.CometChatConstants
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.core.ReactionsRequest
import com.cometchat.chat.models.BaseMessage
import com.cometchat.chat.models.Reaction
import com.cometchat.chat.models.ReactionCount
import com.cometchat.chat.models.TextMessage
import com.cometchat.chat.models.User
import com.cometchat.uikit.core.domain.repository.MessageListRepository
import com.cometchat.uikit.core.domain.repository.ReactionListRepository
import com.cometchat.uikit.core.factory.CometChatReactionListViewModelFactory
import com.cometchat.uikit.core.testutils.MockFactory
import com.cometchat.uikit.core.viewmodel.CometChatMessageListViewModel
import com.cometchat.uikit.core.viewmodel.CometChatReactionListViewModel
import com.cometchat.uikit.kotlin.R
import com.cometchat.uikit.kotlin.presentation.emojikeyboard.ui.CometChatEmojiKeyboard
import com.cometchat.uikit.kotlin.presentation.messagelist.ui.CometChatMessageList
import com.cometchat.uikit.kotlin.presentation.reactionlist.ui.CometChatReactionList
import com.cometchat.uikit.kotlin.presentation.shared.reaction.CometChatMessageReaction
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog

/**
 * ENG-58567 (Views): a message with more than 4 distinct reactions shows 4 chips and a "+N"
 * chip. With no custom callback, tapping "+N" must open the reaction list bottom sheet on the
 * "All" tab, not the emoji keyboard.
 *
 * Run: ./gradlew :chatuikit-kotlin:testDebugUnitTest --tests "*ENG58567RegressionTest"
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w400dp-h800dp-xxhdpi")
class ENG58567RegressionTest {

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

    private fun messageListViewModel(): CometChatMessageListViewModel {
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

    private fun idle() = shadowOf(Looper.getMainLooper()).idle()

    private fun <T : View> findFirst(root: View, type: Class<T>): T? {
        if (type.isInstance(root)) return type.cast(root)
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) findFirst(root.getChildAt(i), type)?.let { return it }
        }
        return null
    }

    private class Screen(val activity: AppCompatActivity, val list: CometChatMessageList)

    /** A message list showing one message with 6 reactions; the emoji keyboard needs an AppCompatActivity. */
    private fun screen(): Screen {
        val controller = Robolectric.buildActivity(AppCompatActivity::class.java)
        val activity = controller.get()
        activity.setTheme(R.style.CometChatTheme_DayNight)
        controller.setup()
        // The sheet's CometChatReactionList takes its view model from the activity's store; seed it
        // with one backed by local data (the default one calls ReactionsRequest -> ApiConnection).
        ViewModelProvider(
            activity,
            CometChatReactionListViewModelFactory(LocalReactions(emojis), enableListeners = false)
        )[CometChatReactionListViewModel::class.java]

        val list = CometChatMessageList(activity)
        activity.setContentView(list)
        list.setViewModel(messageListViewModel())
        idle()
        list.measure(
            View.MeasureSpec.makeMeasureSpec(1200, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(2400, View.MeasureSpec.EXACTLY)
        )
        list.layout(0, 0, 1200, 2400)
        idle()
        return Screen(activity, list)
    }

    /** Taps the "+N" chip: the last chip in the reactions footer of the rendered row. */
    private fun tapOverflowChip(screen: Screen) {
        val footer = findFirst(screen.list, CometChatMessageReaction::class.java)
        assertNotNull("precondition: the message row renders a reactions footer", footer)
        val chips = footer!!.findViewById<ViewGroup>(R.id.parent_view)
        assertTrue(
            "precondition: the footer shows 4 chips and a \"+N\" chip, was ${chips.childCount}",
            chips.childCount == 5
        )
        assertTrue("precondition: the \"+N\" chip is clickable", chips.getChildAt(4).performClick())
        idle()
    }

    private fun shownReactionList(): CometChatReactionList? =
        ShadowDialog.getShownDialogs()
            .filter(Dialog::isShowing)
            .firstNotNullOfOrNull { d -> d.window?.decorView?.let { findFirst(it, CometChatReactionList::class.java) } }

    @Test
    fun overflowChip_default_opensReactionListOnAllTab_notEmojiKeyboard() {
        val screen = screen()

        tapOverflowChip(screen)

        val emojiKeyboard = screen.activity.supportFragmentManager.fragments
            .filterIsInstance<CometChatEmojiKeyboard>()
            .firstOrNull()
        val reactionList = shownReactionList()
        assertNotNull(
            "ENG-58567: tapping the \"+2\" reactions chip did not open the reaction list bottom sheet " +
                "(emoji keyboard opened instead: ${emojiKeyboard != null})",
            reactionList
        )
        assertTrue(
            "ENG-58567: the reaction list opened from \"+2\" is not on the \"All\" tab " +
                "(selected: ${reactionList!!.getSelectedReaction()})",
            reactionList.getSelectedReaction() == null || reactionList.getSelectedReaction() == "All"
        )
        assertNull("ENG-58567: tapping the \"+2\" reactions chip opened the emoji keyboard", emojiKeyboard)
    }
}
